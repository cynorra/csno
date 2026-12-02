package com.cynorra.luxurycasino.games.slot
import com.cynorra.luxurycasino.core.i18n.L10n

enum class SlotSymbol(val label: String, val icon: String, val multiplier3x: Int) {
    CHERRY("Kiraz", "🍒", 3),
    LEMON("Limon", "🍋", 5),
    ORANGE("Portakal", "🍊", 8),
    PLUM("Erik", "🍇", 12),
    BELL("Çan", "🔔", 20),
    BAR("BAR", "🍫", 40),
    SEVEN("777", "7️⃣", 100),
    DIAMOND("Elmas", "💎", 250)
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
    val message: String = L10n.trEn("BAHİS SEÇİP ÇEVİRİN", "SELECT BET & SPIN")
)
