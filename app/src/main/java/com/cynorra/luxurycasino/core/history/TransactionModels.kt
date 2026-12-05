package com.cynorra.luxurycasino.core.history

import com.cynorra.luxurycasino.core.ui.CasinoIcon
import androidx.annotation.StringRes
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.i18n.L10n

enum class GameCategory(
    @StringRes private val titleRes: Int,
    val icon: CasinoIcon
) {
    BLACKJACK(R.string.cat_blackjack, CasinoIcon.SPADE),
    ROULETTE(R.string.cat_roulette, CasinoIcon.WHEEL),
    POKER(R.string.cat_poker, CasinoIcon.DIAMOND_SUIT),
    SLOT(R.string.cat_slot, CasinoIcon.DICE),
    SOLITAIRE(R.string.cat_solitaire, CasinoIcon.CARDS),
    WHEEL(R.string.cat_wheel, CasinoIcon.WHEEL),
    BONUS(R.string.cat_bonus, CasinoIcon.COINS),
    SYSTEM(R.string.cat_system, CasinoIcon.BANK);

    val title: String
        get() = L10n.str(titleRes)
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
