package com.cynorra.luxurycasino.games.roulette

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouletteEngineTest {

    private val engine = RouletteEngine()

    @Test
    fun `wheel must contain exactly 37 pockets with correct zero color`() {
        assertEquals(37, engine.wheelOrder.size)
        val zeroPocket = engine.wheelOrder.first { it.number == 0 }
        assertEquals(RouletteColor.GREEN, zeroPocket.color)
    }

    @Test
    fun `straight up bet on winning number should pay 35 to 1 plus stake`() {
        val winningPocket = RoulettePocket(17, RouletteColor.BLACK)
        val bets = listOf(
            ActiveBet(type = BetType.STRAIGHT, amount = 100, targetNumber = 17)
        )

        val totalReturn = engine.calculateWinnings(winningPocket, bets)
        // 100 ana para + (100 * 35) kazanç = 3.600
        assertEquals(3_600, totalReturn)
    }

    @Test
    fun `red bet should double return on red outcome and zero on black`() {
        val redPocket = RoulettePocket(32, RouletteColor.RED)
        val bets = listOf(
            ActiveBet(type = BetType.RED, amount = 500)
        )

        val won = engine.calculateWinnings(redPocket, bets)
        assertEquals(1_000, won) // 500 * 2 = 1.000

        val blackPocket = RoulettePocket(15, RouletteColor.BLACK)
        val lost = engine.calculateWinnings(blackPocket, bets)
        assertEquals(0, lost)
    }

    @Test
    fun `zero pocket should lose even and odd bets`() {
        val zeroPocket = RoulettePocket(0, RouletteColor.GREEN)
        val bets = listOf(
            ActiveBet(type = BetType.EVEN, amount = 200),
            ActiveBet(type = BetType.ODD, amount = 200)
        )

        val totalWon = engine.calculateWinnings(zeroPocket, bets)
        assertEquals(0, totalWon)
    }

    @Test
    fun `dozen bet should pay 2 to 1 plus stake`() {
        val pocketInFirstDozen = RoulettePocket(7, RouletteColor.RED)
        val bets = listOf(
            ActiveBet(type = BetType.DOZEN_1, amount = 300)
        )

        val totalReturn = engine.calculateWinnings(pocketInFirstDozen, bets)
        // 300 ana para + (300 * 2) kazanç = 900
        assertEquals(900, totalReturn)
    }
}
