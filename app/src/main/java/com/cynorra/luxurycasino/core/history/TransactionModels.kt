package com.cynorra.luxurycasino.core.history

enum class GameCategory(val title: String, val icon: String) {
    BLACKJACK("Blackjack", "♠"),
    ROULETTE("Avrupa Ruleti", "⚙"),
    POKER("Texas Hold'em", "♦"),
    SLOT("VIP 777 Slots", "🎰"),
    SOLITAIRE("Vegas Solitaire", "🂠"),
    WHEEL("Şans Çarkı", "🎡"),
    BONUS("Kasa Bonusu", "💰"),
    SYSTEM("Sistem", "🏛")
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
