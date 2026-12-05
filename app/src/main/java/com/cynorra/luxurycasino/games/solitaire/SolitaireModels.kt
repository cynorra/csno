package com.cynorra.luxurycasino.games.solitaire

import com.cynorra.luxurycasino.games.blackjack.PlayingCard
import com.cynorra.luxurycasino.games.blackjack.Rank
import com.cynorra.luxurycasino.games.blackjack.Suit
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.R

data class SolitaireCard(
    val card: PlayingCard,
    val isFaceUp: Boolean = false
) {
    val isRed: Boolean
        get() = card.suit == Suit.HEARTS || card.suit == Suit.DIAMONDS
}

data class SolitaireState(
    val balance: Int = 25_000,
    val deckPrice: Int = 500,
    val rewardPerFoundationCard: Int = 100,
    val stock: List<SolitaireCard> = emptyList(),
    val waste: List<SolitaireCard> = emptyList(),
    // 4 Temel deste (Hearts, Diamonds, Clubs, Spades)
    val foundations: List<List<SolitaireCard>> = List(4) { emptyList() },
    // 7 Kolon
    val tableau: List<List<SolitaireCard>> = List(7) { emptyList() },
    val isGameActive: Boolean = false,
    val totalWonInRound: Int = 0,
    val message: String = L10n.str(R.string.so_msg_join_the_table_vegas_solitaire)
) {
    val foundationCardsCount: Int
        get() = foundations.sumOf { it.size }

    val isWon: Boolean
        get() = foundationCardsCount == 52
}
