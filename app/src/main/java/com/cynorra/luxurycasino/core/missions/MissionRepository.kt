package com.cynorra.luxurycasino.core.missions

import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.cynorra.luxurycasino.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.missionDataStore: DataStore<Preferences> by preferencesDataStore(name = "casino_missions_prefs")

enum class MissionType(val target: Int, val rewardCoins: Int, @StringRes val titleRes: Int) {
    PLAY_ROUNDS(10, 2_000, R.string.mission_play_rounds),
    WIN_ROUNDS(3, 3_000, R.string.mission_win_rounds),
    SLOT_SPINS(15, 2_500, R.string.mission_slot_spins),
    SPIN_WHEEL(1, 1_000, R.string.mission_spin_wheel)
}

data class MissionState(
    val type: MissionType,
    val progress: Int,
    val claimed: Boolean
) {
    val target: Int get() = type.target
    val completed: Boolean get() = progress >= type.target
    val claimable: Boolean get() = completed && !claimed
}

/** Günlük görevler: gün değişince ilerleme sıfırlanır. İlerleme DataStore'da tutulur. */
class MissionRepository private constructor(context: Context) {

    companion object {
        @Volatile private var instance: MissionRepository? = null
        fun get(context: Context): MissionRepository =
            instance ?: synchronized(this) { instance ?: MissionRepository(context.applicationContext).also { instance = it } }

        private val DAY_KEY = stringPreferencesKey("mission_day")
        private val CLAIMED_KEY = stringSetPreferencesKey("mission_claimed")
        private fun progressKey(t: MissionType) = intPreferencesKey("mission_progress_" + t.name)
        private fun today(): String = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    }

    private val store = context.missionDataStore

    val missionsFlow: Flow<List<MissionState>> = store.data.map { prefs ->
        val fresh = prefs[DAY_KEY] == today()
        val claimed = if (fresh) prefs[CLAIMED_KEY].orEmpty() else emptySet()
        MissionType.entries.map { t ->
            MissionState(
                type = t,
                progress = if (fresh) (prefs[progressKey(t)] ?: 0).coerceAtMost(t.target) else 0,
                claimed = t.name in claimed
            )
        }
    }

    suspend fun report(type: MissionType, amount: Int = 1) {
        store.edit { prefs ->
            resetIfNewDay(prefs)
            val k = progressKey(type)
            prefs[k] = ((prefs[k] ?: 0) + amount).coerceAtMost(type.target)
        }
    }

    /** Ödülü alınabilir görevi işaretler; ödül coin tutarını döndürür (alınamazsa 0). */
    suspend fun claim(type: MissionType): Int {
        var reward = 0
        store.edit { prefs ->
            resetIfNewDay(prefs)
            val claimed = prefs[CLAIMED_KEY].orEmpty()
            if (type.name !in claimed && (prefs[progressKey(type)] ?: 0) >= type.target) {
                prefs[CLAIMED_KEY] = claimed + type.name
                reward = type.rewardCoins
            }
        }
        return reward
    }

    private fun resetIfNewDay(prefs: androidx.datastore.preferences.core.MutablePreferences) {
        if (prefs[DAY_KEY] != today()) {
            MissionType.entries.forEach { prefs.remove(progressKey(it)) }
            prefs.remove(CLAIMED_KEY)
            prefs[DAY_KEY] = today()
        }
    }
}
