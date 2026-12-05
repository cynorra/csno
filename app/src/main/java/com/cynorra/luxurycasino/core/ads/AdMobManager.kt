package com.cynorra.luxurycasino.core.ads

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * AdMob giriş noktası. SDK başlatması ana thread'i bloklamaması için arka planda yapılır
 * ve reklam yükleme işlemleri başlatma bittikten sonra tetiklenir.
 */
class AdMobManager(context: Context) {

    companion object {
        /** Ödüllü reklam için ödül (backend / Remote Config ile ezilebilir). */
        const val DEFAULT_REWARD_COINS = 10_000
        /** İki geçiş reklamı arasındaki minimum süre (kullanıcı deneyimi + politika). */
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var lastInterstitialShownAt = 0L

    private val _rewardedReady = MutableStateFlow(false)
    /** Ödüllü reklam gösterime hazır mı (UI butonu için). */
    val rewardedReady: StateFlow<Boolean> = _rewardedReady

    var rewardCoins: Int = DEFAULT_REWARD_COINS
    /** Remote Config ile ayarlanır; iki geçiş reklamı arası minimum süre (ms). */
    var interstitialMinIntervalMs: Long = 90_000L

    init {
        scope.launch {
            ConsentManager.canRequestAds.first { it }
            MobileAds.initialize(appContext) {}
            withContext(Dispatchers.Main) {
                loadInterstitialAd()
                loadRewardedAd()
            }
        }
    }

    fun loadInterstitialAd() {
        val unitId = AdIds.interstitial
        if (unitId.isBlank()) return
        InterstitialAd.load(
            appContext, unitId, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialAd = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { interstitialAd = null }
            }
        )
    }

    /** Sıklık sınırlı geçiş reklamı; hazır değilse / sınır dolmadıysa doğrudan [onAdClosed] çağrılır. */
    fun showInterstitialAd(activity: Activity, onAdClosed: () -> Unit) {
        val ad = interstitialAd
        val now = SystemClock.elapsedRealtime()
        if (ad == null || now - lastInterstitialShownAt < interstitialMinIntervalMs) {
            if (ad == null) loadInterstitialAd()
            onAdClosed()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                lastInterstitialShownAt = SystemClock.elapsedRealtime()
                loadInterstitialAd()
                onAdClosed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                loadInterstitialAd()
                onAdClosed()
            }
        }
        ad.show(activity)
    }

    fun loadRewardedAd() {
        RewardedAd.load(
            appContext, AdIds.rewarded, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    _rewardedReady.value = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    _rewardedReady.value = false
                }
            }
        )
    }

    /**
     * Ödül yalnızca kullanıcı reklamı gerçekten izlediğinde verilir (AdMob ödüllü reklam politikası).
     * Reklam hazır değilse [onNotReady] çağrılır ve ödül verilmez.
     */
    fun showRewardedAd(
        activity: Activity,
        onUserEarnedReward: (Int) -> Unit,
        onAdClosed: () -> Unit,
        onNotReady: () -> Unit = {}
    ) {
        val ad = rewardedAd
        if (ad == null) {
            loadRewardedAd()
            onNotReady()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _rewardedReady.value = false
                loadRewardedAd()
                onAdClosed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                _rewardedReady.value = false
                loadRewardedAd()
                onNotReady()
            }
        }
        ad.show(activity) { onUserEarnedReward(rewardCoins) }
    }
}
