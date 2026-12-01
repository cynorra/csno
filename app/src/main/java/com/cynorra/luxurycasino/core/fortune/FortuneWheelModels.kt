package com.cynorra.luxurycasino.core.fortune

import androidx.compose.ui.graphics.Color
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGreen
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant

data class WheelSector(
    val id: Int,
    val rewardCoins: Int,
    val rewardXp: Long,
    val label: String,
    val color: Color
)

val WheelSectors = listOf(
    WheelSector(0, 1_000, 50, "1.000", CasinoSurfaceVariant),
    WheelSector(1, 2_500, 100, "2.500", CasinoGreen),
    WheelSector(2, 5_000, 200, "5.000", CasinoSurfaceVariant),
    WheelSector(3, 10_000, 400, "10.000", CardRed),
    WheelSector(4, 1_500, 75, "1.500", CasinoSurfaceVariant),
    WheelSector(5, 7_500, 300, "7.500", CasinoGreen),
    WheelSector(6, 25_000, 1_000, "★ 25K ★", CasinoGold),
    WheelSector(7, 3_000, 150, "3.000", CasinoSurfaceVariant)
)

data class FortuneWheelState(
    val isAvailableFree: Boolean = true,
    val remainingCooldownMs: Long = 0L,
    val paidSpinCost: Int = 2_000,
    val isSpinning: Boolean = false,
    val targetSector: WheelSector? = null,
    val wonSector: WheelSector? = null
)
