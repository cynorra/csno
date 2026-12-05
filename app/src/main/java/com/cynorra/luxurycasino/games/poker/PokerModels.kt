package com.cynorra.luxurycasino.games.poker

import com.cynorra.luxurycasino.games.blackjack.PlayingCard
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.R

enum class HandRank(val score: Int, val label: String) {
    HIGH_CARD(1, "Yüksek Kart"),
    ONE_PAIR(2, "Per (Pair)"),
    TWO_PAIR(3, "Döper (Two Pair)"),
    THREE_OF_A_KIND(4, "Üçlü (Set)"),
    STRAIGHT(5, "Kent (Straight)"),
    FLUSH(6, "Renk (Flush)"),
    FULL_HOUSE(7, "Ful (Full House)"),
    FOUR_OF_A_KIND(8, "Kare (Four of a Kind)"),
    STRAIGHT_FLUSH(9, "Floş (Straight Flush)"),
    ROYAL_FLUSH(10, "Floş Royal (Royal Flush)")
}

data class HandEvaluation(
    val rank: HandRank,
    val tieBreakers: List<Int>,
    val description: String
) : Comparable<HandEvaluation> {
    override fun compareTo(other: HandEvaluation): Int {
        if (this.rank.score != other.rank.score) {
            return this.rank.score.compareTo(other.rank.score)
        }
        for (i in 0 until minOf(this.tieBreakers.size, other.tieBreakers.size)) {
            val diff = this.tieBreakers[i].compareTo(other.tieBreakers[i])
            if (diff != 0) return diff
        }
        return 0
    }
}

enum class PokerPhase {
    ANTE,
    PRE_FLOP,
    FLOP,
    TURN,
    RIVER,
    SHOWDOWN
}

data class PokerPlayer(
    val name: String,
    val cards: List<PlayingCard> = emptyList(),
    val currentBet: Int = 0,
    val isFolded: Boolean = false
)

data class PokerState(
    val balance: Int = 25_000,
    val user: PokerPlayer = PokerPlayer(name = L10n.str(R.string.pk_msg_you)),
    val ai: PokerPlayer = PokerPlayer(name = L10n.str(R.string.pk_msg_dealer_vip_ai)),
    val communityCards: List<PlayingCard> = emptyList(),
    val deck: List<PlayingCard> = emptyList(),
    val pot: Int = 0,
    val currentCallAmount: Int = 0,
    val smallBlind: Int = 250,
    val bigBlind: Int = 500,
    val phase: PokerPhase = PokerPhase.ANTE,
    val message: String = L10n.str(R.string.pk_msg_join_the_table),
    val winnerMessage: String = "",
    val userEvaluation: HandEvaluation? = null,
    val aiEvaluation: HandEvaluation? = null
)
