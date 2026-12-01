package com.cynorra.luxurycasino.core.store

data class CoinPackage(
    val id: String,
    val title: String,
    val coins: Int,
    val bonusCoins: Int = 0,
    val formattedPrice: String,
    val isBestValue: Boolean = false,
    val isPopular: Boolean = false,
    val icon: String = "💰"
) {
    val totalCoins: Int
        get() = coins + bonusCoins
}

val StoreCatalog = listOf(
    CoinPackage(
        id = "coins_pack_starter",
        title = "BAŞLANGIÇ ÇANTASI",
        coins = 50_000,
        bonusCoins = 0,
        formattedPrice = "₺29,99",
        icon = "🪙"
    ),
    CoinPackage(
        id = "coins_pack_pro",
        title = "VIP DESTEĞİ",
        coins = 150_000,
        bonusCoins = 25_000,
        formattedPrice = "₺79,99",
        isPopular = true,
        icon = "💰"
    ),
    CoinPackage(
        id = "coins_pack_high_roller",
        title = "HIGH ROLLER KASASI",
        coins = 500_000,
        bonusCoins = 150_000,
        formattedPrice = "₺199,99",
        icon = "💎"
    ),
    CoinPackage(
        id = "coins_pack_billionaire",
        title = "ELİTE BİLYONER ZULASI",
        coins = 2_000_000,
        bonusCoins = 1_000_000,
        formattedPrice = "₺499,99",
        isBestValue = true,
        icon = "👑"
    )
)
