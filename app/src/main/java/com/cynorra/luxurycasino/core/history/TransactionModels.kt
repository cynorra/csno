package com.cynorra.luxurycasino.core.history

import com.cynorra.luxurycasino.core.i18n.L10n

enum class GameCategory(
    private val trTitle: String,
    private val enTitle: String,
    val icon: String
) {
    BLACKJACK("Blackjack", "Blackjack", "♠"),
    ROULETTE("Avrupa Ruleti", "European Roulette", "🎡"),
    POKER("Texas Hold'em", "Texas Hold'em", "♦"),
    SLOT("VIP 777 Slots", "VIP 777 Slots", "🎰"),
    SOLITAIRE("Vegas Solitaire", "Vegas Solitaire", "🃏"),
    WHEEL("Şans Çarkı", "Fortune Wheel", "🎡"),
    BONUS("Kasa Bonusu", "Vault Bonus", "💰"),
    SYSTEM("Sistem", "System", "🏛");

    val title: String
        get() = L10n.trEn(trTitle, enTitle)
}

enum class TransactionType {
    WIN,
    LOSS,
    BET,
    BONUS
}

data class CasinoTransaction(
    val id: String,
    val category: GameCategory,
    val type: TransactionType,
    val amount: Int,
    val resultingBalance: Int,
    val timestamp: Long,
    val description: String
)
