package com.cynorra.luxurycasino.core.store

import com.cynorra.luxurycasino.core.i18n.L10n

data class CoinPackage(
    val id: String,
    private val trTitle: String,
    private val enTitle: String,
    val coins: Int,
    val bonusCoins: Int = 0,
    private val trPrice: String,
    private val enPrice: String,
    val isBestValue: Boolean = false,
    val isPopular: Boolean = false,
    val icon: String = "💰"
) {
    val title: String
        get() = L10n.trEn(trTitle, enTitle)

    val formattedPrice: String
        get() = L10n.trEn(trPrice, enPrice)

    val totalCoins: Int
        get() = coins + bonusCoins
}

val StoreCatalog = listOf(
    CoinPackage(
        id = "coins_pack_starter",
        trTitle = "BAŞLANGIÇ PAKETİ",
        enTitle = "STARTER PACK",
        coins = 50_000,
        bonusCoins = 0,
        trPrice = "₺29,99",
        enPrice = "$0.99",
        icon = "🪙"
    ),
    CoinPackage(
        id = "coins_pack_pro",
        trTitle = "VIP DESTEK PAKETİ",
        enTitle = "VIP BOOST PACK",
        coins = 150_000,
        bonusCoins = 25_000,
        trPrice = "₺79,99",
        enPrice = "$2.99",
        isPopular = true,
        icon = "💰"
    ),
    CoinPackage(
        id = "coins_pack_high_roller",
        trTitle = "HIGH ROLLER KASASI",
        enTitle = "HIGH ROLLER VAULT",
        coins = 500_000,
        bonusCoins = 150_000,
        trPrice = "₺199,99",
        enPrice = "$6.99",
        icon = "💎"
    ),
    CoinPackage(
        id = "coins_pack_billionaire",
        trTitle = "ELİT MİLYARDER KASASI",
        enTitle = "ELITE BILLIONAIRE VAULT",
        coins = 2_000_000,
        bonusCoins = 1_000_000,
        trPrice = "₺499,99",
        enPrice = "$14.99",
        isBestValue = true,
        icon = "👑"
    )
)
