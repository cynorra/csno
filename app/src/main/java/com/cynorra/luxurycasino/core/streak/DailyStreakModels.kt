package com.cynorra.luxurycasino.core.streak

import com.cynorra.luxurycasino.core.ui.CasinoIcon

data class StreakReward(
    val day: Int,
    val coins: Int,
    val xp: Long,
    val icon: CasinoIcon
)

val StreakRewardsTable = listOf(
    StreakReward(1, 1_000, 50, CasinoIcon.COIN),
    StreakReward(2, 2_500, 100, CasinoIcon.COIN),
    StreakReward(3, 5_000, 200, CasinoIcon.COINS),
    StreakReward(4, 7_500, 300, CasinoIcon.COINS),
    StreakReward(5, 10_000, 500, CasinoIcon.GEM),
    StreakReward(6, 15_000, 750, CasinoIcon.GEM),
    StreakReward(7, 50_000, 5_000, CasinoIcon.CROWN)
)

data class DailyStreakState(
    val currentDay: Int = 1,
    val canClaimToday: Boolean = true,
    val lastClaimTimestamp: Long = 0L,
    val isStreakLost: Boolean = false
)
