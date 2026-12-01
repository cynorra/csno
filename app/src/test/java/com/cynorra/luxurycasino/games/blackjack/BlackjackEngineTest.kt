package com.cynorra.luxurycasino.games.blackjack

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlackjackEngineTest {

    private fun card(rank: Rank): PlayingCard {
        return PlayingCard(
            suit = Suit.SPADES,
            rank = rank
        )
    }

    @Test
    fun `ace should count as eleven when possible`() {
        val hand = Hand(
            cards = listOf(
                card(Rank.ACE),
                card(Rank.SEVEN)
            )
        )
        assertEquals(18, hand.score)
    }

    @Test
    fun `ace should count as one when eleven causes bust`() {
        val hand = Hand(
            cards = listOf(
                card(Rank.ACE),
                card(Rank.NINE),
                card(Rank.FIVE)
            )
        )
        assertEquals(15, hand.score)
        assertFalse(hand.isBust)
    }

    @Test
    fun `multiple aces should be calculated correctly`() {
        val hand = Hand(
            cards = listOf(
                card(Rank.ACE),
                card(Rank.ACE),
                card(Rank.NINE)
            )
        )
        assertEquals(21, hand.score)
    }

    @Test
    fun `hand should be bust above twenty one`() {
        val hand = Hand(
            cards = listOf(
                card(Rank.KING),
                card(Rank.SEVEN),
                card(Rank.SIX)
            )
        )
        assertEquals(23, hand.score)
        assertTrue(hand.isBust)
    }

    @Test
    fun `two card twenty one should be blackjack`() {
        val hand = Hand(
            cards = listOf(
                card(Rank.ACE),
                card(Rank.KING)
            )
        )
        assertEquals(21, hand.score)
        assertTrue(hand.isBlackjack)
    }

    @Test
    fun `split hand twenty one should not be natural blackjack`() {
        val hand = Hand(
            cards = listOf(
                card(Rank.ACE),
                card(Rank.KING)
            ),
            isSplitHand = true
        )
        assertEquals(21, hand.score)
        assertFalse(hand.isBlackjack)
    }

    @Test
    fun `ten and six should total sixteen`() {
        val hand = Hand(
            cards = listOf(
                card(Rank.TEN),
                card(Rank.SIX)
            )
        )
        assertEquals(16, hand.score)
    }
}
