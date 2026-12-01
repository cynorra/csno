package com.cynorra.luxurycasino.core.streak

data class StreakReward(
    val day: Int,
    val coins: Int,
    val xp: Long,
    val icon: String
)

val StreakRewardsTable = listOf(
    StreakReward(1, 1_000, 50, "🪙"),
    StreakReward(2, 2_500, 100, "🪙"),
    StreakReward(3, 5_000, 200, "💰"),
    StreakReward(4, 7_500, 300, "💰"),
    StreakReward(5, 10_000, 500, "💎"),
    StreakReward(6, 15_000, 750, "💎"),
    StreakReward(7, 50_000, 5_000, "👑")
)

data class DailyStreakState(
    val currentDay: Int = 1,
    val canClaimToday: Boolean = true,
    val lastClaimTimestamp: Long = 0L,
    val isStreakLost: Boolean = false
)
