package com.cynorra.luxurycasino.games.roulette
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.R

enum class RouletteColor {
    RED,
    BLACK,
    GREEN
}

data class RoulettePocket(
    val number: Int,
    val color: RouletteColor
)

enum class BetType(val payoutMultiplier: Int, val label: String) {
    STRAIGHT(35, "Tek Sayı"),
    RED(1, "Kırmızı"),
    BLACK(1, "Siyah"),
    EVEN(1, "Çift"),
    ODD(1, "Tek"),
    LOW(1, "1-18"),
    HIGH(1, "19-36"),
    DOZEN_1(2, "1. 12 (1-12)"),
    DOZEN_2(2, "2. 12 (13-24)"),
    DOZEN_3(2, "3. 12 (25-36)")
}

data class ActiveBet(
    val type: BetType,
    val amount: Int,
    val targetNumber: Int? = null // Yalnızca STRAIGHT bahisler için
)

enum class RoulettePhase {
    BETTING,
    SPINNING,
    FINISHED
}

data class RouletteState(
    val balance: Int = 25_000,
    val selectedChip: Int = 500,
    val activeBets: List<ActiveBet> = emptyList(),
    val winningPocket: RoulettePocket? = null,
    val totalWonAmount: Int = 0,
    val phase: RoulettePhase = RoulettePhase.BETTING,
    val message: String = L10n.str(R.string.rl_msg_place_your_bets),
    val history: List<RoulettePocket> = emptyList()
) {
    val totalBet: Int
        get() = activeBets.sumOf { it.amount }
}
