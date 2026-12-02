package com.cynorra.luxurycasino.games.solitaire

import com.cynorra.luxurycasino.games.blackjack.PlayingCard
import com.cynorra.luxurycasino.games.blackjack.Rank
import com.cynorra.luxurycasino.games.blackjack.Suit
import java.security.SecureRandom
import com.cynorra.luxurycasino.core.i18n.L10n

class SolitaireEngine {

    private val random = SecureRandom()

    private fun createDeck(): List<SolitaireCard> {
        return Suit.entries.flatMap { suit ->
            Rank.entries.map { rank ->
                SolitaireCard(PlayingCard(suit, rank), isFaceUp = false)
            }
        }.shuffled(random)
    }

    fun startNewGame(state: SolitaireState): SolitaireState {
        val deck = createDeck().toMutableList()
        val tableau = MutableList(7) { mutableListOf<SolitaireCard>() }

        // Klasik Solitaire dağıtımı (1'den 7'ye kadar artan kolonlar, son kartlar açık)
        for (i in 0 until 7) {
            for (j in 0..i) {
                val card = deck.removeAt(0)
                tableau[i].add(card.copy(isFaceUp = (j == i)))
            }
        }

        return state.copy(
            balance = state.balance - state.deckPrice,
            stock = deck,
            waste = emptyList(),
            foundations = List(4) { emptyList() },
            tableau = tableau,
            isGameActive = true,
            totalWonInRound = 0,
            message = L10n.trEn("KARTLARI TEMELLERE TAŞIYIN", "MOVE CARDS TO FOUNDATIONS")
        )
    }

    fun drawCard(state: SolitaireState): SolitaireState {
        val stock = state.stock.toMutableList()
        val waste = state.waste.toMutableList()

        if (stock.isEmpty()) {
            if (waste.isEmpty()) return state
            // Atık desteyi kapalı olarak stoğa geri çevir
            val recycled = waste.reversed().map { it.copy(isFaceUp = false) }
            return state.copy(stock = recycled, waste = emptyList())
        }

        val drawn = stock.removeAt(0).copy(isFaceUp = true)
        waste.add(drawn)

        return state.copy(stock = stock, waste = waste)
    }

    fun moveWasteToFoundation(state: SolitaireState): Pair<SolitaireState, Boolean> {
        val waste = state.waste.toMutableList()
        if (waste.isEmpty()) return Pair(state, false)

        val topCard = waste.last()
        val foundations = state.foundations.map { it.toMutableList() }

        for (i in 0 until 4) {
            if (canPlaceOnFoundation(topCard, foundations[i])) {
                foundations[i].add(topCard)
                waste.removeAt(waste.lastIndex)

                val newWon = state.totalWonInRound + state.rewardPerFoundationCard
                val newBalance = state.balance + state.rewardPerFoundationCard

                val updated = state.copy(
                    balance = newBalance,
                    waste = waste,
                    foundations = foundations,
                    totalWonInRound = newWon,
                    message = L10n.trEn("+${state.rewardPerFoundationCard} JETON KAZANILDI", "+${state.rewardPerFoundationCard} COINS WON")
                )
                return Pair(updated, true)
            }
        }
        return Pair(state, false)
    }

    fun moveTableauToFoundation(state: SolitaireState, colIndex: Int): Pair<SolitaireState, Boolean> {
        val col = state.tableau[colIndex].toMutableList()
        if (col.isEmpty()) return Pair(state, false)

        val card = col.last()
        if (!card.isFaceUp) return Pair(state, false)

        val foundations = state.foundations.map { it.toMutableList() }

        for (i in 0 until 4) {
            if (canPlaceOnFoundation(card, foundations[i])) {
                foundations[i].add(card)
                col.removeAt(col.lastIndex)

                // Alttaki kapalı kartı aç
                if (col.isNotEmpty() && !col.last().isFaceUp) {
                    val lastIdx = col.lastIndex
                    col[lastIdx] = col[lastIdx].copy(isFaceUp = true)
                }

                val newTableau = state.tableau.toMutableList()
                newTableau[colIndex] = col

                val newWon = state.totalWonInRound + state.rewardPerFoundationCard
                val newBalance = state.balance + state.rewardPerFoundationCard

                val updated = state.copy(
                    balance = newBalance,
                    tableau = newTableau,
                    foundations = foundations,
                    totalWonInRound = newWon,
                    message = L10n.trEn("+${state.rewardPerFoundationCard} JETON KAZANILDI", "+${state.rewardPerFoundationCard} COINS WON")
                )
                return Pair(updated, true)
            }
        }
        return Pair(state, false)
    }

    fun moveWasteToTableau(state: SolitaireState, targetColIndex: Int): Boolean {
        val waste = state.waste
        if (waste.isEmpty()) return false
        val card = waste.last()
        val targetCol = state.tableau[targetColIndex]

        return canPlaceOnTableau(card, targetCol)
    }

    fun applyWasteToTableau(state: SolitaireState, targetColIndex: Int): SolitaireState {
        val waste = state.waste.toMutableList()
        val card = waste.removeAt(waste.lastIndex)

        val targetCol = state.tableau[targetColIndex].toMutableList()
        targetCol.add(card)

        val newTableau = state.tableau.toMutableList()
        newTableau[targetColIndex] = targetCol

        return state.copy(waste = waste, tableau = newTableau)
    }

    private fun canPlaceOnFoundation(card: SolitaireCard, foundation: List<SolitaireCard>): Boolean {
        if (foundation.isEmpty()) {
            return card.card.rank == Rank.ACE
        }
        val top = foundation.last()
        return card.card.suit == top.card.suit && (card.card.rank.ordinal == top.card.rank.ordinal + 1)
    }

    private fun canPlaceOnTableau(card: SolitaireCard, col: List<SolitaireCard>): Boolean {
        if (col.isEmpty()) {
            return card.card.rank == Rank.KING
        }
        val top = col.last()
        if (!top.isFaceUp) return false
        val alternatingColor = card.isRed != top.isRed
        val descendingRank = top.card.rank.ordinal == card.card.rank.ordinal + 1
        return alternatingColor && descendingRank
    }
}
