package com.cynorra.luxurycasino.core.vip

import com.cynorra.luxurycasino.core.ui.CasinoIcon
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.i18n.L10n

enum class VipTier(
    @StringRes private val titleRes: Int,
    val minXp: Long,
    val badgeIcon: CasinoIcon,
    val badgeColor: Color,
    val dailyBonusMultiplier: Double
) {
    BRONZE(R.string.vip_tier_bronze, 0L, CasinoIcon.MEDAL, Color(0xFFCD7F32), 1.0),
    SILVER(R.string.vip_tier_silver, 5_000L, CasinoIcon.MEDAL, Color(0xFFC9D1D9), 1.25),
    GOLD(R.string.vip_tier_gold, 20_000L, CasinoIcon.MEDAL, Color(0xFFFFD36B), 1.5),
    PLATINUM(R.string.vip_tier_platinum, 60_000L, CasinoIcon.TROPHY, Color(0xFFE5E4E2), 2.0),
    DIAMOND(R.string.vip_tier_diamond, 150_000L, CasinoIcon.GEM, Color(0xFF7FE7FF), 3.0),
    BLACK(R.string.vip_tier_black, 400_000L, CasinoIcon.CROWN, Color(0xFFF5D98B), 5.0);

    val title: String
        get() = L10n.str(titleRes)

    companion object {
        fun fromXp(xp: Long): VipTier {
            return entries.lastOrNull { xp >= it.minXp } ?: BRONZE
        }
    }
}

enum class AchievementId(
    @StringRes private val titleRes: Int,
    @StringRes private val descriptionRes: Int,
    val xpReward: Long,
    val icon: CasinoIcon
) {
    FIRST_HAND(
        R.string.ach_first_hand_title,
        R.string.ach_first_hand_desc,
        500L,
        CasinoIcon.CARDS
    ),
    BLACKJACK_NATURAL(
        R.string.ach_blackjack_natural_title,
        R.string.ach_blackjack_natural_desc,
        1_500L,
        CasinoIcon.SPADE
    ),
    ROULETTE_STRAIGHT(
        R.string.ach_roulette_straight_title,
        R.string.ach_roulette_straight_desc,
        3_000L,
        CasinoIcon.WHEEL
    ),
    POKER_FULL_HOUSE(
        R.string.ach_poker_full_house_title,
        R.string.ach_poker_full_house_desc,
        4_000L,
        CasinoIcon.DIAMOND_SUIT
    ),
    SLOT_JACKPOT(
        R.string.ach_slot_jackpot_title,
        R.string.ach_slot_jackpot_desc,
        5_000L,
        CasinoIcon.DICE
    ),
    HIGH_ROLLER(
        R.string.ach_high_roller_title,
        R.string.ach_high_roller_desc,
        10_000L,
        CasinoIcon.COINS
    );

    val title: String
        get() = L10n.str(titleRes)

    val description: String
        get() = L10n.str(descriptionRes)
}

data class UserProfileState(
    val xp: Long = 0L,
    val tier: VipTier = VipTier.BRONZE,
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val totalRoundsPlayed: Int = 0,
    val nextTierProgress: Float = 0f
)
