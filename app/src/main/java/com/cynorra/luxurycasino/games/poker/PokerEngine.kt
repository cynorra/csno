package com.cynorra.luxurycasino.games.poker

import com.cynorra.luxurycasino.games.blackjack.PlayingCard
import com.cynorra.luxurycasino.games.blackjack.Rank
import com.cynorra.luxurycasino.games.blackjack.Suit
import java.security.SecureRandom
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.R

class PokerEngine {

    private val random = SecureRandom()

    private fun createDeck(): List<PlayingCard> {
        return Suit.entries.flatMap { suit ->
            Rank.entries.map { rank ->
                PlayingCard(suit, rank)
            }
        }.shuffled(random)
    }

    fun startNewHand(state: PokerState, blind: Int = state.bigBlind): PokerState {
        val userBlind = blind / 2
        val aiBlind = blind

        if (state.balance < userBlind) return state

        val deck = createDeck().toMutableList()

        val userCards = listOf(deck.removeAt(0), deck.removeAt(0))
        val aiCards = listOf(deck.removeAt(0), deck.removeAt(0))

        val initialPot = userBlind + aiBlind

        return state.copy(
            balance = state.balance - userBlind,
            user = PokerPlayer(name = "Siz", cards = userCards, currentBet = userBlind),
            ai = PokerPlayer(name = "VIP AI", cards = aiCards, currentBet = aiBlind),
            communityCards = emptyList(),
            deck = deck,
            pot = initialPot,
            currentCallAmount = aiBlind - userBlind,
            phase = PokerPhase.PRE_FLOP,
            message = L10n.str(R.string.pk_msg_your_turn_call_or_raise),
            winnerMessage = "",
            userEvaluation = null,
            aiEvaluation = null
        )
    }

    fun advanceToNextStreet(state: PokerState): PokerState {
        val deck = state.deck.toMutableList()
        val community = state.communityCards.toMutableList()

        return when (state.phase) {
            PokerPhase.PRE_FLOP -> {
                // Flop (3 kart)
                repeat(3) { community.add(deck.removeAt(0)) }
                val eval = PokerHandEvaluator.evaluate7Cards(state.user.cards + community)
                state.copy(
                    phase = PokerPhase.FLOP,
                    communityCards = community,
                    deck = deck,
                    currentCallAmount = 0,
                    userEvaluation = eval,
                    message = L10n.str(R.string.pk_msg_flop_dealt, eval.description)
                )
            }
            PokerPhase.FLOP -> {
                // Turn (1 kart)
                community.add(deck.removeAt(0))
                val eval = PokerHandEvaluator.evaluate7Cards(state.user.cards + community)
                state.copy(
                    phase = PokerPhase.TURN,
                    communityCards = community,
                    deck = deck,
                    currentCallAmount = 0,
                    userEvaluation = eval,
                    message = L10n.str(R.string.pk_msg_turn_dealt, eval.description)
                )
            }
            PokerPhase.TURN -> {
                // River (1 kart)
                community.add(deck.removeAt(0))
                val eval = PokerHandEvaluator.evaluate7Cards(state.user.cards + community)
                state.copy(
                    phase = PokerPhase.RIVER,
                    communityCards = community,
                    deck = deck,
                    currentCallAmount = 0,
                    userEvaluation = eval,
                    message = L10n.str(R.string.pk_msg_river_dealt, eval.description)
                )
            }
            PokerPhase.RIVER -> {
                resolveShowdown(state)
            }
            else -> state
        }
    }

    fun resolveShowdown(state: PokerState): PokerState {
        val userEval = PokerHandEvaluator.evaluate7Cards(state.user.cards + state.communityCards)
        val aiEval = PokerHandEvaluator.evaluate7Cards(state.ai.cards + state.communityCards)

        val comp = userEval.compareTo(aiEval)

        var newBalance = state.balance
        val winText: String

        if (comp > 0) {
            newBalance += state.pot
            winText = L10n.str(R.string.pk_msg_you_won, userEval.description, aiEval.description)
        } else if (comp < 0) {
            winText = L10n.str(R.string.pk_msg_dealer_wins, aiEval.description, userEval.description)
        } else {
            newBalance += state.pot / 2
            winText = L10n.str(R.string.pk_msg_split_pot, userEval.description)
        }

        return state.copy(
            balance = newBalance,
            phase = PokerPhase.SHOWDOWN,
            userEvaluation = userEval,
            aiEvaluation = aiEval,
            winnerMessage = winText,
            message = L10n.str(R.string.pk_msg_round_complete)
        )
    }

    fun aiDecision(state: PokerState): Pair<String, Int> {
        val aiEval = PokerHandEvaluator.evaluate7Cards(state.ai.cards + state.communityCards)
        val score = aiEval.rank.score

        return when {
            score >= HandRank.TWO_PAIR.score -> Pair("RAISE", state.bigBlind)
            score >= HandRank.ONE_PAIR.score -> Pair("CALL", state.currentCallAmount)
            state.currentCallAmount == 0 -> Pair("CHECK", 0)
            else -> {
                if (random.nextInt(100) < 65) Pair("CALL", state.currentCallAmount)
                else Pair("FOLD", 0)
            }
        }
    }
}
