package com.cynorra.luxurycasino.core.store

import com.cynorra.luxurycasino.core.ui.CasinoIcon
import androidx.annotation.StringRes
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.i18n.L10n

data class CoinPackage(
    val id: String,
    @StringRes val titleRes: Int,
    val coins: Int,
    val bonusCoins: Int = 0,
    @StringRes private val priceRes: Int,
    val isBestValue: Boolean = false,
    val isPopular: Boolean = false,
    val icon: CasinoIcon = CasinoIcon.COINS
) {
    val title: String
        get() = L10n.str(titleRes)

    val formattedPrice: String
        get() = L10n.str(priceRes)

    val totalCoins: Int
        get() = coins + bonusCoins
}

val StoreCatalog = listOf(
    CoinPackage(
        id = "coins_pack_starter",
        titleRes = R.string.pack_starter,
        coins = 50_000,
        bonusCoins = 0,
        priceRes = R.string.price_starter,
        icon = CasinoIcon.COIN
    ),
    CoinPackage(
        id = "coins_pack_pro",
        titleRes = R.string.pack_pro,
        coins = 150_000,
        bonusCoins = 25_000,
        priceRes = R.string.price_pro,
        isPopular = true,
        icon = CasinoIcon.COINS
    ),
    CoinPackage(
        id = "coins_pack_high_roller",
        titleRes = R.string.pack_high_roller,
        coins = 500_000,
        bonusCoins = 150_000,
        priceRes = R.string.price_high_roller,
        icon = CasinoIcon.GEM
    ),
    CoinPackage(
        id = "coins_pack_billionaire",
        titleRes = R.string.pack_billionaire,
        coins = 2_000_000,
        bonusCoins = 1_000_000,
        priceRes = R.string.price_billionaire,
        isBestValue = true,
        icon = CasinoIcon.CROWN
    )
)

/** Play Billing bağlanana kadar gerçek para paketleri gizli kalır (kod hazır, bayrak açılınca görünür). */
const val STORE_PURCHASES_ENABLED = false
