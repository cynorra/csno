package com.cynorra.luxurycasino.core.streak

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

private val Context.streakDataStore: DataStore<Preferences> by preferencesDataStore(name = "casino_streak_prefs")

class DailyStreakRepository(private val context: Context) {

    companion object {
        private val CURRENT_DAY_KEY = intPreferencesKey("streak_current_day")
        private val LAST_CLAIM_TIME_KEY = longPreferencesKey("streak_last_claim_time")
        private const val MILLIS_IN_DAY = 24 * 60 * 60 * 1000L
    }

    val streakStateFlow: Flow<DailyStreakState> = context.streakDataStore.data.map { prefs ->
        val currentDay = prefs[CURRENT_DAY_KEY] ?: 1
        val lastClaimTime = prefs[LAST_CLAIM_TIME_KEY] ?: 0L
        val now = System.currentTimeMillis()

        if (lastClaimTime == 0L) {
            DailyStreakState(currentDay = 1, canClaimToday = true, lastClaimTimestamp = 0L)
        } else {
            val isSameDay = isSameCalendarDay(now, lastClaimTime)
            val diffDays = (now - lastClaimTime) / MILLIS_IN_DAY

            if (isSameDay) {
                DailyStreakState(currentDay = currentDay, canClaimToday = false, lastClaimTimestamp = lastClaimTime)
            } else if (diffDays <= 2) {
                DailyStreakState(currentDay = currentDay, canClaimToday = true, lastClaimTimestamp = lastClaimTime)
            } else {
                // 48 saatten uzun süre giriş yapılmadıysa seri bozuldu
                DailyStreakState(currentDay = 1, canClaimToday = true, lastClaimTimestamp = lastClaimTime, isStreakLost = true)
            }
        }
    }

    suspend fun claimReward(dayToClaim: Int) {
        context.streakDataStore.edit { prefs ->
            val nextDay = if (dayToClaim >= 7) 1 else dayToClaim + 1
            prefs[CURRENT_DAY_KEY] = nextDay
            prefs[LAST_CLAIM_TIME_KEY] = System.currentTimeMillis()
        }
    }

    /** (currentDay, lastClaimTimestamp) ham değerleri: bulut senkronu için. */
    val rawFlow: Flow<Pair<Int, Long>> = context.streakDataStore.data.map { prefs ->
        (prefs[CURRENT_DAY_KEY] ?: 1) to (prefs[LAST_CLAIM_TIME_KEY] ?: 0L)
    }

    suspend fun restore(day: Int, lastClaim: Long) {
        context.streakDataStore.edit { prefs ->
            prefs[CURRENT_DAY_KEY] = day.coerceIn(1, 7)
            prefs[LAST_CLAIM_TIME_KEY] = lastClaim
        }
    }

    private fun isSameCalendarDay(t1: Long, t2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}
