package com.cynorra.luxurycasino.games.slot
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.R

enum class SlotSymbol(val multiplier3x: Int) {
    CHERRY(3),
    LEMON(5),
    ORANGE(8),
    PLUM(12),
    BELL(20),
    BAR(40),
    SEVEN(100),
    DIAMOND(250)
}

enum class SlotPhase {
    IDLE,
    SPINNING,
    FINISHED
}

data class WinningLine(
    val lineIndex: Int, // 0: Üst yatay, 1: Orta yatay, 2: Alt yatay, 3: Çapraz \ , 4: Çapraz /
    val symbol: SlotSymbol,
    val winAmount: Int
)

data class SlotState(
    val balance: Int = 25_000,
    val betAmount: Int = 500,
    // 3x3 Izgara (3 sütun / makara, her birinde 3 satır)
    val grid: List<List<SlotSymbol>> = listOf(
        listOf(SlotSymbol.SEVEN, SlotSymbol.BELL, SlotSymbol.CHERRY),
        listOf(SlotSymbol.SEVEN, SlotSymbol.BAR, SlotSymbol.LEMON),
        listOf(SlotSymbol.SEVEN, SlotSymbol.DIAMOND, SlotSymbol.ORANGE)
    ),
    val phase: SlotPhase = SlotPhase.IDLE,
    val winningLines: List<WinningLine> = emptyList(),
    val totalWonAmount: Int = 0,
    val freeSpinsLeft: Int = 0,
    val autoSpin: Boolean = false,
    val message: String = L10n.str(R.string.sl_msg_select_bet_spin)
)

/** Makara dönüş zamanlaması: makaralar soldan sağa sırayla durur. */
object SlotTiming {
    const val BONUS_FREE_SPINS = 5
    const val BONUS_SCATTER_COUNT = 3 // ekranda toplam 3+ ZİL → bonus
    const val NEXT_SPIN_DELAY_MS = 2300L
    const val REEL_STOP_BASE_MS = 1300L
    const val REEL_STOP_STEP_MS = 550L
    const val TOTAL_MS = 2750L
    fun stopAt(reel: Int): Long = REEL_STOP_BASE_MS + reel * REEL_STOP_STEP_MS
}
