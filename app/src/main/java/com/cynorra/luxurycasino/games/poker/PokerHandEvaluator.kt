package com.cynorra.luxurycasino.games.poker

import com.cynorra.luxurycasino.games.blackjack.PlayingCard
import com.cynorra.luxurycasino.games.blackjack.Rank
import com.cynorra.luxurycasino.core.i18n.L10n

object PokerHandEvaluator {

    fun evaluate7Cards(cards: List<PlayingCard>): HandEvaluation {
        if (cards.size < 5) {
            return HandEvaluation(HandRank.HIGH_CARD, emptyList(), L10n.trEn("Yetersiz Kart", "Not Enough Cards"))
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
                HandEvaluation(HandRank.ROYAL_FLUSH, listOf(14), L10n.trEn("Floş Royal", "Royal Flush"))

            isFlush && isStraight ->
                HandEvaluation(HandRank.STRAIGHT_FLUSH, listOf(straightHigh), L10n.trEn("Floş ($straightHigh Yüksek)", "Straight Flush ($straightHigh High)"))

            countPairs[0].value == 4 ->
                HandEvaluation(HandRank.FOUR_OF_A_KIND, listOf(countPairs[0].key, countPairs[1].key), L10n.trEn("Kare (${countPairs[0].key})", "Four of a Kind (${countPairs[0].key})"))

            countPairs[0].value == 3 && countPairs[1].value == 2 ->
                HandEvaluation(HandRank.FULL_HOUSE, listOf(countPairs[0].key, countPairs[1].key), L10n.trEn("Ful (${countPairs[0].key} ve ${countPairs[1].key})", "Full House (${countPairs[0].key}s over ${countPairs[1].key}s)"))

            isFlush ->
                HandEvaluation(HandRank.FLUSH, values, L10n.trEn("Renk", "Flush"))

            isStraight ->
                HandEvaluation(HandRank.STRAIGHT, listOf(straightHigh), L10n.trEn("Kent ($straightHigh Yüksek)", "Straight ($straightHigh High)"))

            countPairs[0].value == 3 ->
                HandEvaluation(HandRank.THREE_OF_A_KIND, listOf(countPairs[0].key) + values.filter { it != countPairs[0].key }, L10n.trEn("Üçlü (${countPairs[0].key})", "Three of a Kind (${countPairs[0].key})"))

            countPairs[0].value == 2 && countPairs[1].value == 2 ->
                HandEvaluation(HandRank.TWO_PAIR, listOf(countPairs[0].key, countPairs[1].key) + values.filter { it != countPairs[0].key && it != countPairs[1].key }, L10n.trEn("Döper", "Two Pair"))

            countPairs[0].value == 2 ->
                HandEvaluation(HandRank.ONE_PAIR, listOf(countPairs[0].key) + values.filter { it != countPairs[0].key }, L10n.trEn("Per (${countPairs[0].key})", "One Pair (${countPairs[0].key})"))

            else ->
                HandEvaluation(HandRank.HIGH_CARD, values, L10n.trEn("Yüksek Kart", "High Card"))
        }
    }
}
