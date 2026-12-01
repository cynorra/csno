package com.cynorra.luxurycasino.games.slot

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotEngineTest {

    private val engine = SlotEngine()

    @Test
    fun `middle horizontal line with three sevens should pay 100x`() {
        val grid = listOf(
            listOf(SlotSymbol.CHERRY, SlotSymbol.SEVEN, SlotSymbol.LEMON),
            listOf(SlotSymbol.BELL, SlotSymbol.SEVEN, SlotSymbol.ORANGE),
            listOf(SlotSymbol.BAR, SlotSymbol.SEVEN, SlotSymbol.PLUM)
        )

        val betPerLine = 100
        val (winningLines, totalWon) = engine.evaluateLines(grid, betPerLine)

        assertEquals(1, winningLines.size)
        assertEquals(1, winningLines[0].lineIndex) // Orta yatay çizgi
        assertEquals(SlotSymbol.SEVEN, winningLines[0].symbol)
        assertEquals(10_000, totalWon) // 100 * 100x = 10,000
    }

    @Test
    fun `diagonal match with diamonds should trigger jackpot pay`() {
        val grid = listOf(
            listOf(SlotSymbol.DIAMOND, SlotSymbol.CHERRY, SlotSymbol.LEMON),
            listOf(SlotSymbol.BELL, SlotSymbol.DIAMOND, SlotSymbol.ORANGE),
            listOf(SlotSymbol.BAR, SlotSymbol.PLUM, SlotSymbol.DIAMOND)
        )

        val betPerLine = 200
        val (winningLines, totalWon) = engine.evaluateLines(grid, betPerLine)

        assertEquals(1, winningLines.size)
        assertEquals(3, winningLines[0].lineIndex) // Çapraz (\) çizgi
        assertEquals(SlotSymbol.DIAMOND, winningLines[0].symbol)
        assertEquals(50_000, totalWon) // 200 * 250x = 50,000
    }

    @Test
    fun `no matches should return zero winning lines`() {
        val grid = listOf(
            listOf(SlotSymbol.CHERRY, SlotSymbol.LEMON, SlotSymbol.ORANGE),
            listOf(SlotSymbol.PLUM, SlotSymbol.BELL, SlotSymbol.BAR),
            listOf(SlotSymbol.SEVEN, SlotSymbol.DIAMOND, SlotSymbol.CHERRY)
        )

        val (winningLines, totalWon) = engine.evaluateLines(grid, 100)

        assertTrue(winningLines.isEmpty())
        assertEquals(0, totalWon)
    }
}
