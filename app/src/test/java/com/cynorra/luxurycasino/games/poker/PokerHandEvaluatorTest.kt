package com.cynorra.luxurycasino.games.poker

import com.cynorra.luxurycasino.games.blackjack.PlayingCard
import com.cynorra.luxurycasino.games.blackjack.Rank
import com.cynorra.luxurycasino.games.blackjack.Suit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PokerHandEvaluatorTest {

    private fun card(suit: Suit, rank: Rank) = PlayingCard(suit, rank)

    @Test
    fun `royal flush should score highest`() {
        val cards = listOf(
            card(Suit.SPADES, Rank.ACE),
            card(Suit.SPADES, Rank.KING),
            card(Suit.SPADES, Rank.QUEEN),
            card(Suit.SPADES, Rank.JACK),
            card(Suit.SPADES, Rank.TEN),
            card(Suit.HEARTS, Rank.TWO),
            card(Suit.CLUBS, Rank.FIVE)
        )
        val eval = PokerHandEvaluator.evaluate7Cards(cards)
        assertEquals(HandRank.ROYAL_FLUSH, eval.rank)
    }

    @Test
    fun `full house should beat flush`() {
        val fullHouseCards = listOf(
            card(Suit.SPADES, Rank.KING),
            card(Suit.HEARTS, Rank.KING),
            card(Suit.CLUBS, Rank.KING),
            card(Suit.DIAMONDS, Rank.FOUR),
            card(Suit.SPADES, Rank.FOUR),
            card(Suit.HEARTS, Rank.TWO),
            card(Suit.CLUBS, Rank.NINE)
        )

        val flushCards = listOf(
            card(Suit.HEARTS, Rank.ACE),
            card(Suit.HEARTS, Rank.JACK),
            card(Suit.HEARTS, Rank.EIGHT),
            card(Suit.HEARTS, Rank.SIX),
            card(Suit.HEARTS, Rank.THREE),
            card(Suit.SPADES, Rank.KING),
            card(Suit.CLUBS, Rank.TEN)
        )

        val fhEval = PokerHandEvaluator.evaluate7Cards(fullHouseCards)
        val flushEval = PokerHandEvaluator.evaluate7Cards(flushCards)

        assertEquals(HandRank.FULL_HOUSE, fhEval.rank)
        assertEquals(HandRank.FLUSH, flushEval.rank)
        assertTrue(fhEval > flushEval)
    }

    @Test
    fun `ace low straight should be detected`() {
        val cards = listOf(
            card(Suit.SPADES, Rank.ACE),
            card(Suit.HEARTS, Rank.TWO),
            card(Suit.CLUBS, Rank.THREE),
            card(Suit.DIAMONDS, Rank.FOUR),
            card(Suit.SPADES, Rank.FIVE),
            card(Suit.HEARTS, Rank.KING),
            card(Suit.CLUBS, Rank.QUEEN)
        )
        val eval = PokerHandEvaluator.evaluate7Cards(cards)
        assertEquals(HandRank.STRAIGHT, eval.rank)
        assertEquals(5, eval.tieBreakers[0])
    }
}
