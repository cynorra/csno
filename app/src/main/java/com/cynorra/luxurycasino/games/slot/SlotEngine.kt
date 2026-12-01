package com.cynorra.luxurycasino.games.slot

import java.security.SecureRandom

class SlotEngine {

    private val random = SecureRandom()

    // Olasılık ağırlıkları (Düşük semboller daha sık, Jackpot elmas daha nadir)
    private val weightedReel: List<SlotSymbol> = buildList {
        repeat(24) { add(SlotSymbol.CHERRY) }
        repeat(18) { add(SlotSymbol.LEMON) }
        repeat(14) { add(SlotSymbol.ORANGE) }
        repeat(10) { add(SlotSymbol.PLUM) }
        repeat(7) { add(SlotSymbol.BELL) }
        repeat(4) { add(SlotSymbol.BAR) }
        repeat(2) { add(SlotSymbol.SEVEN) }
        repeat(1) { add(SlotSymbol.DIAMOND) }
    }

    fun spinReels(): List<List<SlotSymbol>> {
        // 3 sütun üret (Her sütunda 3 sembol)
        return List(3) {
            List(3) {
                weightedReel[random.nextInt(weightedReel.size)]
            }
        }
    }

    fun evaluateLines(grid: List<List<SlotSymbol>>, betPerLine: Int): Pair<List<WinningLine>, Int> {
        val winningLines = mutableListOf<WinningLine>()
        var totalWon = 0

        // 5 standart kazanç çizgisi:
        // Çizgi 0: Üst Yatay (Satır 0)
        checkLine(0, grid[0][0], grid[1][0], grid[2][0], betPerLine)?.let { winningLines.add(it) }
        // Çizgi 1: Orta Yatay (Satır 1)
        checkLine(1, grid[0][1], grid[1][1], grid[2][1], betPerLine)?.let { winningLines.add(it) }
        // Çizgi 2: Alt Yatay (Satır 2)
        checkLine(2, grid[0][2], grid[1][2], grid[2][2], betPerLine)?.let { winningLines.add(it) }
        // Çizgi 3: Ana Çapraz (\)
        checkLine(3, grid[0][0], grid[1][1], grid[2][2], betPerLine)?.let { winningLines.add(it) }
        // Çizgi 4: Ters Çapraz (/)
        checkLine(4, grid[0][2], grid[1][1], grid[2][0], betPerLine)?.let { winningLines.add(it) }

        totalWon = winningLines.sumOf { it.winAmount }
        return Pair(winningLines, totalWon)
    }

    private fun checkLine(
        lineIndex: Int,
        s1: SlotSymbol,
        s2: SlotSymbol,
        s3: SlotSymbol,
        betPerLine: Int
    ): WinningLine? {
        return if (s1 == s2 && s2 == s3) {
            val win = betPerLine * s1.multiplier3x
            WinningLine(lineIndex = lineIndex, symbol = s1, winAmount = win)
        } else {
            null
        }
    }
}
