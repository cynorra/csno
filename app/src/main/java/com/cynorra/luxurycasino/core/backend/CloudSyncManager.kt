package com.cynorra.luxurycasino.core.backend

import android.content.Context
import com.cynorra.luxurycasino.BuildConfig
import com.cynorra.luxurycasino.core.fortune.FortuneWheelRepository
import com.cynorra.luxurycasino.core.history.TransactionRepository
import com.cynorra.luxurycasino.core.streak.DailyStreakRepository
import com.cynorra.luxurycasino.core.vip.VipRepository
import com.cynorra.luxurycasino.core.wallet.WalletRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

enum class SyncStatus { DISABLED, CONNECTING, SYNCED, OFFLINE }

/**
 * Firebase back-end: anonim Auth + Firestore `users/{uid}`.
 * Yerel DataStore her zaman gerçek kaynaktır (çevrimdışı çalışır); değişiklikler debounce ile buluta itilir,
 * bulutta daha yeni bir kopya varsa (ör. yerel veri silindiyse) açılışta geri yüklenir.
 */
class CloudSyncManager private constructor(context: Context) {

    companion object {
        @Volatile private var instance: CloudSyncManager? = null
        fun get(context: Context): CloudSyncManager =
            instance ?: synchronized(this) { instance ?: CloudSyncManager(context).also { instance = it } }
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null

    private val wallet = WalletRepository(appContext)
    private val vip = VipRepository(appContext)
    private val streak = DailyStreakRepository(appContext)
    private val fortune = FortuneWheelRepository(appContext)
    private val history = TransactionRepository(appContext)

    private val _status = MutableStateFlow(SyncStatus.CONNECTING)
    val status: StateFlow<SyncStatus> = _status

    private val _userId = MutableStateFlow<String?>(null)
    val userId: StateFlow<String?> = _userId

    fun start() {
        if (job?.isActive == true) return
        // google-services.json yoksa (ör. fork/CI) Firebase başlatılamaz: uygulama sadece yerel çalışır.
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            _status.value = SyncStatus.DISABLED
            return
        }
        job = scope.launch {
            runCatching {
                val auth = FirebaseAuth.getInstance()
                val uid = auth.currentUser?.uid ?: auth.signInAnonymously().await().user?.uid
                    ?: error("anonymous sign-in returned no user")
                _userId.value = uid
                val doc = FirebaseFirestore.getInstance().collection("users").document(uid)

                restoreIfRemoteNewer(doc)
                _status.value = SyncStatus.SYNCED
                pushOnChange(doc)
            }.onFailure {
                android.util.Log.w("CloudSync", "sync failed: " + it.javaClass.simpleName + ": " + it.message)
                runCatching { com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance().recordException(it) }
                _status.value = SyncStatus.OFFLINE
            }
        }
    }

    private suspend fun localSnapshot(): CloudSnapshot {
        val profile = vip.userProfileFlow.first()
        val (day, lastClaim) = streak.rawFlow.first()
        return CloudSnapshot(
            balance = wallet.balanceFlow.first(),
            xp = profile.xp,
            rounds = profile.totalRoundsPlayed,
            achievements = profile.unlockedAchievements.map { it.name }.toSet(),
            streakDay = day,
            streakLastClaim = lastClaim,
            wheelLastSpin = fortune.lastSpinTimestampFlow.first(),
            transactions = history.transactionsFlow.first(),
            updatedAt = System.currentTimeMillis()
        )
    }

    private suspend fun restoreIfRemoteNewer(doc: com.google.firebase.firestore.DocumentReference) {
        val remote = doc.get().await().data?.let { CloudSnapshot.fromMap(it) } ?: return
        val local = localSnapshot()
        // Yerel ilerleme bulutla en az eşitse dokunma; bulut belirgin şekilde ilerideyse geri yükle.
        val remoteAhead = remote.xp > local.xp || (remote.xp == local.xp && remote.updatedAt > local.updatedAt && local.balance == WalletRepository.INITIAL_BALANCE)
        if (!remoteAhead) return
        wallet.updateBalance(remote.balance)
        vip.restore(remote.xp, remote.rounds, remote.achievements)
        streak.restore(remote.streakDay, remote.streakLastClaim)
        if (remote.wheelLastSpin > 0) fortune.recordSpin(remote.wheelLastSpin)
        if (remote.transactions.isNotEmpty()) history.replaceAll(remote.transactions)
    }

    @OptIn(FlowPreview::class)
    private suspend fun pushOnChange(doc: com.google.firebase.firestore.DocumentReference) {
        combine(
            wallet.balanceFlow,
            vip.userProfileFlow,
            streak.rawFlow,
            fortune.lastSpinTimestampFlow,
            history.transactionsFlow
        ) { _, _, _, _, _ -> Unit }
            .debounce(3_000)
            .collect {
                runCatching {
                    val snap = localSnapshot()
                    doc.set(snap.toMap(BuildConfig.VERSION_NAME), SetOptions.merge()).await()
                    _userId.value?.let { com.cynorra.luxurycasino.core.leaderboard.LeaderboardRepository.publish(it, snap.balance, snap.xp) }
                    _status.value = SyncStatus.SYNCED
                }.onFailure {
                    android.util.Log.w("CloudSync", "push failed: " + it.javaClass.simpleName + ": " + it.message)
                    _status.value = SyncStatus.OFFLINE
                }
            }
    }
}
