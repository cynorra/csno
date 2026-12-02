package com.cynorra.luxurycasino.games.blackjack

import java.security.SecureRandom
import com.cynorra.luxurycasino.core.i18n.L10n

class BlackjackEngine {

    private val random = SecureRandom()

    private fun createDeck(): List<PlayingCard> {
        return Suit.entries.flatMap { suit ->
            Rank.entries.map { rank ->
                PlayingCard(suit, rank)
            }
        }.shuffled(random)
    }

    fun startRound(state: BlackjackState, bet: Int = state.currentBet): BlackjackState {
        if (state.status != RoundStatus.BETTING) return state
        if (bet <= 0 || bet > state.balance) return state

        val deck = createDeck().toMutableList()
        val playerCards = mutableListOf<PlayingCard>()
        val dealerCards = mutableListOf<PlayingCard>()

        repeat(2) {
            playerCards.add(deck.removeAt(0))
            dealerCards.add(deck.removeAt(0))
        }

        val playerHand = Hand(
            cards = playerCards,
            bet = bet
        )

        val initialState = state.copy(
            balance = state.balance - bet,
            currentBet = bet,
            playerHands = listOf(playerHand),
            activeHandIndex = 0,
            dealerCards = dealerCards,
            deck = deck,
            status = RoundStatus.PLAYER_TURN,
            results = emptyList(),
            message = L10n.trEn("SIRA SİZDE", "YOUR TURN")
        )

        if (playerHand.isBlackjack) {
            return finishRound(initialState)
        }

        return initialState
    }

    fun hit(state: BlackjackState): BlackjackState {
        if (!state.canHit || state.deck.isEmpty()) return state

        val hand = state.activeHand ?: return state
        val card = state.deck.first()

        val hands = state.playerHands.toMutableList()
        hands[state.activeHandIndex] = hand.copy(cards = hand.cards + card)

        val updated = state.copy(
            playerHands = hands,
            deck = state.deck.drop(1)
        )

        return if (hands[state.activeHandIndex].isBust || hands[state.activeHandIndex].score == 21) {
            completeActiveHand(updated)
        } else {
            updated.copy(message = L10n.trEn("HAMLENİZİ SEÇİN", "CHOOSE YOUR MOVE"))
        }
    }

    fun stand(state: BlackjackState): BlackjackState {
        if (!state.canHit) return state

        val hands = state.playerHands.toMutableList()
        val hand = hands[state.activeHandIndex]

        hands[state.activeHandIndex] = hand.copy(isStanding = true)

        return completeActiveHand(state.copy(playerHands = hands))
    }

    fun doubleDown(state: BlackjackState): BlackjackState {
        if (!state.canDouble || state.deck.isEmpty()) return state

        val hand = state.activeHand ?: return state

        val hands = state.playerHands.toMutableList()
        val newHand = hand.copy(
            cards = hand.cards + state.deck.first(),
            bet = hand.bet * 2,
            isDoubled = true,
            isStanding = true
        )

        hands[state.activeHandIndex] = newHand

        val updated = state.copy(
            balance = state.balance - hand.bet,
            playerHands = hands,
            deck = state.deck.drop(1)
        )

        return completeActiveHand(updated)
    }

    fun split(state: BlackjackState): BlackjackState {
        if (!state.canSplit) return state

        val original = state.activeHand ?: return state

        val firstHand = Hand(
            cards = listOf(original.cards[0], state.deck[0]),
            bet = original.bet,
            isSplitHand = true
        )

        val secondHand = Hand(
            cards = listOf(original.cards[1], state.deck[1]),
            bet = original.bet,
            isSplitHand = true
        )

        return state.copy(
            balance = state.balance - original.bet,
            playerHands = listOf(firstHand, secondHand),
            activeHandIndex = 0,
            deck = state.deck.drop(2),
            message = L10n.trEn("1. EL OYNANIYOR", "PLAYING HAND 1")
        )
    }

    private fun completeActiveHand(state: BlackjackState): BlackjackState {
        val nextIndex = (state.activeHandIndex + 1 until state.playerHands.size)
            .firstOrNull { index ->
                val hand = state.playerHands[index]
                !hand.isStanding && !hand.isBust
            }

        if (nextIndex != null) {
            return state.copy(
                activeHandIndex = nextIndex,
                message = L10n.trEn("${nextIndex + 1}. EL OYNANIYOR", "PLAYING HAND ${nextIndex + 1}")
            )
        }

        return finishRound(state)
    }

    private fun finishRound(state: BlackjackState): BlackjackState {
        val activeHands = state.playerHands.filter { !it.isBust }
        val dealerHasBlackjack = state.dealerCards.size == 2 && state.dealerScore == 21
        val dealerMustDraw = activeHands.isNotEmpty() && !dealerHasBlackjack

        var dealerCards = state.dealerCards
        var deck = state.deck

        if (dealerMustDraw) {
            while (Hand.calculateScore(dealerCards) < 17 && deck.isNotEmpty()) {
                dealerCards = dealerCards + deck.first()
                deck = deck.drop(1)
            }
        }

        val finalDealerScore = Hand.calculateScore(dealerCards)
        val finalDealerBust = finalDealerScore > 21
        var balance = state.balance

        val results = state.playerHands.map { hand ->
            val result = when {
                hand.isBust -> HandResult.LOSS
                hand.isBlackjack && dealerHasBlackjack -> HandResult.PUSH
                hand.isBlackjack -> HandResult.BLACKJACK
                dealerHasBlackjack -> HandResult.LOSS
                finalDealerBust -> HandResult.WIN
                hand.score > finalDealerScore -> HandResult.WIN
                hand.score < finalDealerScore -> HandResult.LOSS
                else -> HandResult.PUSH
            }

            when (result) {
                HandResult.BLACKJACK -> balance += hand.bet + (hand.bet * 3 / 2)
                HandResult.WIN -> balance += hand.bet * 2
                HandResult.PUSH -> balance += hand.bet
                HandResult.LOSS -> Unit
            }

            result
        }

        val message = when {
            results.all { it == HandResult.LOSS } -> L10n.trEn("KASA KAZANDI", "DEALER WINS")
            results.all { it == HandResult.PUSH } -> L10n.trEn("BERABERE (PUSH)", "PUSH (TIE)")
            results.any { it == HandResult.BLACKJACK } -> "BLACKJACK!"
            results.any { it == HandResult.WIN } -> "KAZANDINIZ!"
            else -> L10n.trEn("TUR BİTTİ", "ROUND OVER")
        }

        return state.copy(
            balance = balance,
            dealerCards = dealerCards,
            deck = deck,
            results = results,
            status = RoundStatus.FINISHED,
            message = message
        )
    }
}
