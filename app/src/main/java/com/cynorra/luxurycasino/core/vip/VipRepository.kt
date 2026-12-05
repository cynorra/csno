package com.cynorra.luxurycasino.core.vip

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vipDataStore: DataStore<Preferences> by preferencesDataStore(name = "casino_vip_prefs")

class VipRepository(private val context: Context) {

    companion object {
        private val XP_KEY = longPreferencesKey("user_total_xp")
        private val ROUNDS_COUNT_KEY = intPreferencesKey("total_rounds_played")
        private val ACHIEVEMENTS_KEY = stringSetPreferencesKey("unlocked_achievements")
    }

    val userProfileFlow: Flow<UserProfileState> = context.vipDataStore.data.map { prefs ->
        val xp = prefs[XP_KEY] ?: 0L
        val rounds = prefs[ROUNDS_COUNT_KEY] ?: 0
        val rawAchievements = prefs[ACHIEVEMENTS_KEY] ?: emptySet()

        val unlocked = rawAchievements.mapNotNull { name ->
            try { AchievementId.valueOf(name) } catch (_: Exception) { null }
        }.toSet()

        val tier = VipTier.fromXp(xp)
        val nextTier = VipTier.entries.getOrNull(tier.ordinal + 1)

        val progress = if (nextTier != null) {
            val tierRange = (nextTier.minXp - tier.minXp).toFloat()
            val currentInTier = (xp - tier.minXp).toFloat()
            (currentInTier / tierRange).coerceIn(0f, 1f)
        } else {
            1f
        }

        UserProfileState(
            xp = xp,
            tier = tier,
            unlockedAchievements = unlocked,
            totalRoundsPlayed = rounds,
            nextTierProgress = progress
        )
    }

    suspend fun addXp(amount: Long) {
        if (amount <= 0) return
        context.vipDataStore.edit { prefs ->
            val current = prefs[XP_KEY] ?: 0L
            prefs[XP_KEY] = current + amount
        }
    }

    suspend fun incrementRoundsPlayed() {
        context.vipDataStore.edit { prefs ->
            val current = prefs[ROUNDS_COUNT_KEY] ?: 0
            prefs[ROUNDS_COUNT_KEY] = current + 1
        }
        com.cynorra.luxurycasino.core.missions.MissionRepository.get(context)
            .report(com.cynorra.luxurycasino.core.missions.MissionType.PLAY_ROUNDS)
    }

    suspend fun unlockAchievement(id: AchievementId): Boolean {
        var newlyUnlocked = false
        context.vipDataStore.edit { prefs ->
            val current = prefs[ACHIEVEMENTS_KEY] ?: emptySet()
            if (!current.contains(id.name)) {
                prefs[ACHIEVEMENTS_KEY] = current + id.name
                val currentXp = prefs[XP_KEY] ?: 0L
                prefs[XP_KEY] = currentXp + id.xpReward
                newlyUnlocked = true
            }
        }
        return newlyUnlocked
    }

    /** Bulut senkronu için ham durum (cloud restore). */
    suspend fun restore(xp: Long, rounds: Int, achievements: Set<String>) {
        context.vipDataStore.edit { prefs ->
            prefs[XP_KEY] = xp.coerceAtLeast(0L)
            prefs[ROUNDS_COUNT_KEY] = rounds.coerceAtLeast(0)
            prefs[ACHIEVEMENTS_KEY] = achievements
        }
    }
}
