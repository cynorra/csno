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
    val color: Color
) {
    /** Locale-aware compact label (e.g. 1.500 / 1,500 / 25K) so no number is hard-coded as text. */
    val label: String
        get() = if (rewardCoins >= 20_000) "${rewardCoins / 1000}K"
        else java.text.NumberFormat.getIntegerInstance(java.util.Locale.getDefault()).format(rewardCoins)
}

val WheelSectors = listOf(
    WheelSector(0, 1_000, 50, CasinoSurfaceVariant),
    WheelSector(1, 2_500, 100, CasinoGreen),
    WheelSector(2, 5_000, 200, CasinoSurfaceVariant),
    WheelSector(3, 10_000, 400, CardRed),
    WheelSector(4, 1_500, 75, CasinoSurfaceVariant),
    WheelSector(5, 7_500, 300, CasinoGreen),
    WheelSector(6, 25_000, 1_000, CasinoGold),
    WheelSector(7, 3_000, 150, CasinoSurfaceVariant)
)

data class FortuneWheelState(
    val isAvailableFree: Boolean = true,
    val remainingCooldownMs: Long = 0L,
    val paidSpinCost: Int = 2_000,
    val isSpinning: Boolean = false,
    val targetSector: WheelSector? = null,
    val wonSector: WheelSector? = null
)
