package com.cynorra.luxurycasino.games.poker

import com.cynorra.luxurycasino.games.blackjack.PlayingCard
import com.cynorra.luxurycasino.games.blackjack.Rank
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.R

object PokerHandEvaluator {

    fun evaluate7Cards(cards: List<PlayingCard>): HandEvaluation {
        if (cards.size < 5) {
            return HandEvaluation(HandRank.HIGH_CARD, emptyList(), L10n.str(R.string.pk_msg_not_enough_cards))
        }

        val combinations = generate5CardCombinations(cards)
        return combinations.map { evaluate5Cards(it) }.maxOrNull()
            ?: HandEvaluation(HandRank.HIGH_CARD, emptyList(), "Hata")
    }

    private fun generate5CardCombinations(cards: List<PlayingCard>): List<List<PlayingCard>> {
        val result = mutableListOf<List<PlayingCard>>()
        val n = cards.size
        for (i in 0 until n - 4) {
            for (j in i + 1 until n - 3) {
                for (k in j + 1 until n - 2) {
                    for (l in k + 1 until n - 1) {
                        for (m in l + 1 until n) {
                            result.add(listOf(cards[i], cards[j], cards[k], cards[l], cards[m]))
                        }
                    }
                }
            }
        }
        return result
    }

    private fun rankValue(rank: Rank): Int = when (rank) {
        Rank.TWO -> 2
        Rank.THREE -> 3
        Rank.FOUR -> 4
        Rank.FIVE -> 5
        Rank.SIX -> 6
        Rank.SEVEN -> 7
        Rank.EIGHT -> 8
        Rank.NINE -> 9
        Rank.TEN -> 10
        Rank.JACK -> 11
        Rank.QUEEN -> 12
        Rank.KING -> 13
        Rank.ACE -> 14
    }

    private fun evaluate5Cards(cards: List<PlayingCard>): HandEvaluation {
        val sortedCards = cards.sortedByDescending { rankValue(it.rank) }
        val values = sortedCards.map { rankValue(it.rank) }
        val suits = sortedCards.map { it.suit }

        val isFlush = suits.distinct().size == 1

        val isStraightStandard = values[0] - values[1] == 1 &&
            values[1] - values[2] == 1 &&
            values[2] - values[3] == 1 &&
            values[3] - values[4] == 1

        // As düşük kent (A-2-3-4-5)
        val isLowStraight = values == listOf(14, 5, 4, 3, 2)
        val isStraight = isStraightStandard || isLowStraight

        val straightHigh = if (isLowStraight) 5 else values[0]

        val counts = values.groupingBy { it }.eachCount()
        val countPairs = counts.entries.sortedWith(
            compareByDescending<Map.Entry<Int, Int>> { it.value }.thenByDescending { it.key }
        )

        return when {
            isFlush && isStraightStandard && straightHigh == 14 ->
                HandEvaluation(HandRank.ROYAL_FLUSH, listOf(14), L10n.str(R.string.pk_msg_royal_flush))

            isFlush && isStraight ->
                HandEvaluation(HandRank.STRAIGHT_FLUSH, listOf(straightHigh), L10n.str(R.string.pk_msg_straight_flush_high, straightHigh))

            countPairs[0].value == 4 ->
                HandEvaluation(HandRank.FOUR_OF_A_KIND, listOf(countPairs[0].key, countPairs[1].key), L10n.str(R.string.pk_msg_four_of_a_kind, countPairs[0].key))

            countPairs[0].value == 3 && countPairs[1].value == 2 ->
                HandEvaluation(HandRank.FULL_HOUSE, listOf(countPairs[0].key, countPairs[1].key), L10n.str(R.string.pk_msg_full_house_s_over_s, countPairs[0].key, countPairs[1].key))

            isFlush ->
                HandEvaluation(HandRank.FLUSH, values, L10n.str(R.string.pk_msg_flush))

            isStraight ->
                HandEvaluation(HandRank.STRAIGHT, listOf(straightHigh), L10n.str(R.string.pk_msg_straight_high, straightHigh))

            countPairs[0].value == 3 ->
                HandEvaluation(HandRank.THREE_OF_A_KIND, listOf(countPairs[0].key) + values.filter { it != countPairs[0].key }, L10n.str(R.string.pk_msg_three_of_a_kind, countPairs[0].key))

            countPairs[0].value == 2 && countPairs[1].value == 2 ->
                HandEvaluation(HandRank.TWO_PAIR, listOf(countPairs[0].key, countPairs[1].key) + values.filter { it != countPairs[0].key && it != countPairs[1].key }, L10n.str(R.string.pk_msg_two_pair))

            countPairs[0].value == 2 ->
                HandEvaluation(HandRank.ONE_PAIR, listOf(countPairs[0].key) + values.filter { it != countPairs[0].key }, L10n.str(R.string.pk_msg_one_pair, countPairs[0].key))

            else ->
                HandEvaluation(HandRank.HIGH_CARD, values, L10n.str(R.string.pk_msg_high_card))
        }
    }
}
