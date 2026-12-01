package com.cynorra.luxurycasino.games.solitaire

import com.cynorra.luxurycasino.games.blackjack.PlayingCard
import com.cynorra.luxurycasino.games.blackjack.Rank
import com.cynorra.luxurycasino.games.blackjack.Suit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SolitaireEngineTest {

    private val engine = SolitaireEngine()

    @Test
    fun `start game should distribute 28 cards across 7 tableau columns`() {
        val initialState = SolitaireState()
        val started = engine.startNewGame(initialState)

        val totalTableauCards = started.tableau.sumOf { it.size }
        assertEquals(28, totalTableauCards) // 1+2+3+4+5+6+7 = 28
        assertEquals(24, started.stock.size) // 52 - 28 = 24
        assertTrue(started.waste.isEmpty())
        assertTrue(started.isGameActive)
        assertEquals(24_500, started.balance) // 25,000 - 500 deckPrice
    }

    @Test
    fun `drawing from stock should put card face up into waste`() {
        val state = SolitaireState(
            stock = listOf(
                SolitaireCard(PlayingCard(Suit.HEARTS, Rank.TEN), isFaceUp = false)
            ),
            isGameActive = true
        )

        val updated = engine.drawCard(state)

        assertTrue(updated.stock.isEmpty())
        assertEquals(1, updated.waste.size)
        assertTrue(updated.waste.first().isFaceUp)
        assertEquals(Rank.TEN, updated.waste.first().card.rank)
    }

    @Test
    fun `ace from waste should be valid for empty foundation and award coins`() {
        val aceCard = SolitaireCard(PlayingCard(Suit.SPADES, Rank.ACE), isFaceUp = true)
        val state = SolitaireState(
            balance = 10_000,
            waste = listOf(aceCard),
            foundations = List(4) { emptyList() },
            isGameActive = true
        )

        val (updatedState, success) = engine.moveWasteToFoundation(state)

        assertTrue(success)
        assertTrue(updatedState.waste.isEmpty())
        assertEquals(1, updatedState.foundations[0].size)
        assertEquals(10_100, updatedState.balance) // +100 jeton kazanç
        assertEquals(100, updatedState.totalWonInRound)
    }
}
