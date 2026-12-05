package com.cynorra.luxurycasino.games.blackjack
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.R

enum class Suit(val symbol: String) {
    HEARTS("♥"),
    DIAMONDS("♦"),
    CLUBS("♣"),
    SPADES("♠")
}

enum class Rank(val label: String, val value: Int) {
    TWO("2", 2),
    THREE("3", 3),
    FOUR("4", 4),
    FIVE("5", 5),
    SIX("6", 6),
    SEVEN("7", 7),
    EIGHT("8", 8),
    NINE("9", 9),
    TEN("10", 10),
    JACK("J", 10),
    QUEEN("Q", 10),
    KING("K", 10),
    ACE("A", 11)
}

data class PlayingCard(
    val suit: Suit,
    val rank: Rank
) {
    val display: String
        get() = "${rank.label}${suit.symbol}"
}

data class Hand(
    val cards: List<PlayingCard> = emptyList(),
    val bet: Int = 0,
    val isStanding: Boolean = false,
    val isDoubled: Boolean = false,
    val isSplitHand: Boolean = false
) {
    val score: Int
        get() = calculateScore(cards)

    val isBust: Boolean
        get() = score > 21

    val isBlackjack: Boolean
        get() = !isSplitHand && cards.size == 2 && score == 21

    companion object {
        fun calculateScore(cards: List<PlayingCard>): Int {
            var total = cards.sumOf { it.rank.value }
            var aces = cards.count { it.rank == Rank.ACE }

            while (total > 21 && aces > 0) {
                total -= 10
                aces--
            }

            return total
        }
    }
}

enum class RoundStatus {
    BETTING,
    PLAYER_TURN,
    DEALER_TURN,
    FINISHED
}

enum class HandResult {
    BLACKJACK,
    WIN,
    LOSS,
    PUSH
}

data class BlackjackState(
    val balance: Int = 25_000,
    val currentBet: Int = 500,
    val playerHands: List<Hand> = emptyList(),
    val activeHandIndex: Int = 0,
    val dealerCards: List<PlayingCard> = emptyList(),
    val deck: List<PlayingCard> = emptyList(),
    val status: RoundStatus = RoundStatus.BETTING,
    val results: List<HandResult> = emptyList(),
    val message: String = L10n.str(R.string.bj_msg_place_your_bet)
) {
    val activeHand: Hand?
        get() = playerHands.getOrNull(activeHandIndex)

    val dealerScore: Int
        get() = Hand.calculateScore(dealerCards)

    val playerScore: Int
        get() = activeHand?.score ?: 0

    val canHit: Boolean
        get() = status == RoundStatus.PLAYER_TURN &&
            activeHand?.let { !it.isStanding && !it.isBust } == true

    val canDouble: Boolean
        get() = canHit &&
            activeHand?.let {
                it.cards.size == 2 && !it.isDoubled && balance >= it.bet
            } == true

    val canSplit: Boolean
        get() {
            val hand = activeHand ?: return false
            return status == RoundStatus.PLAYER_TURN &&
                playerHands.size == 1 &&
                hand.cards.size == 2 &&
                hand.cards[0].rank.value == hand.cards[1].rank.value &&
                balance >= hand.bet &&
                deck.size >= 2
        }
}
