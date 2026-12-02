package com.cynorra.luxurycasino.core.vip

import com.cynorra.luxurycasino.core.i18n.L10n

enum class VipTier(
    private val trTitle: String,
    private val enTitle: String,
    val minXp: Long,
    val badgeSymbol: String,
    val dailyBonusMultiplier: Double
) {
    BRONZE("Bronz VIP", "Bronze VIP", 0L, "🥉", 1.0),
    SILVER("Gümüş VIP", "Silver VIP", 5_000L, "🥈", 1.25),
    GOLD("Altın VIP", "Gold VIP", 20_000L, "🥇", 1.5),
    PLATINUM("Platin VIP", "Platinum VIP", 60_000L, "🏆", 2.0),
    DIAMOND("Elmas VIP", "Diamond VIP", 150_000L, "💎", 3.0),
    BLACK("Black Card Elit", "Black Card Elite", 400_000L, "👑", 5.0);

    val title: String
        get() = L10n.trEn(trTitle, enTitle)

    companion object {
        fun fromXp(xp: Long): VipTier {
            return entries.lastOrNull { xp >= it.minXp } ?: BRONZE
        }
    }
}

enum class AchievementId(
    private val trTitle: String,
    private val enTitle: String,
    private val trDescription: String,
    private val enDescription: String,
    val xpReward: Long,
    val icon: String
) {
    FIRST_HAND(
        "İlk Heyecan",
        "First Hand",
        "İlk kart veya masa oyununu oyna",
        "Play your first card or table game",
        500L,
        "🃏"
    ),
    BLACKJACK_NATURAL(
        "Kusursuz 21",
        "Natural 21",
        "Doğal bir Blackjack eli yakala",
        "Hit a natural Blackjack hand",
        1_500L,
        "♠"
    ),
    ROULETTE_STRAIGHT(
        "Kaderin Çarkı",
        "Wheel of Fortune",
        "Rulette tek sayı (Straight) bahsi tuttur",
        "Win a straight-up single number bet in Roulette",
        3_000L,
        "🎡"
    ),
    POKER_FULL_HOUSE(
        "Kraliyet Masası",
        "Royal Table",
        "Pokerde Ful veya daha yüksek bir el oluştur",
        "Make a Full House or higher in Poker",
        4_000L,
        "♦"
    ),
    SLOT_JACKPOT(
        "Büyük Jackpot",
        "Grand Jackpot",
        "Slot makinesinde 3 Elmas veya 3 Yedi yakala",
        "Hit triple Diamonds or triple 7s in Slots",
        5_000L,
        "🎰"
    ),
    HIGH_ROLLER(
        "High Roller",
        "High Roller",
        "Toplam bakiyede 100.000 jetona ulaş",
        "Reach 100,000 coins in total balance",
        10_000L,
        "💰"
    );

    val title: String
        get() = L10n.trEn(trTitle, enTitle)

    val description: String
        get() = L10n.trEn(trDescription, enDescription)
}

data class UserProfileState(
    val xp: Long = 0L,
    val tier: VipTier = VipTier.BRONZE,
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val totalRoundsPlayed: Int = 0,
    val nextTierProgress: Float = 0f
)
