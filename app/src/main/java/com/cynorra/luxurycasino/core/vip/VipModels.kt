package com.cynorra.luxurycasino.core.vip

enum class VipTier(
    val title: String,
    val minXp: Long,
    val badgeSymbol: String,
    val dailyBonusMultiplier: Double
) {
    BRONZE("Bronze VIP", 0L, "🥉", 1.0),
    SILVER("Silver VIP", 5_000L, "🥈", 1.25),
    GOLD("Gold VIP", 20_000L, "🥇", 1.5),
    PLATINUM("Platinum VIP", 60_000L, "🏆", 2.0),
    DIAMOND("Diamond VIP", 150_000L, "💎", 3.0),
    BLACK("Black Card Elite", 400_000L, "👑", 5.0);

    companion object {
        fun fromXp(xp: Long): VipTier {
            return entries.lastOrNull { xp >= it.minXp } ?: BRONZE
        }
    }
}

enum class AchievementId(
    val title: String,
    val description: String,
    val xpReward: Long,
    val icon: String
) {
    FIRST_HAND("İlk Heyecan", "İlk kart veya masa oyununu oyna", 500L, "🃏"),
    BLACKJACK_NATURAL("21 Kusursuz", "Doğal bir Blackjack eli yakala", 1_500L, "♠"),
    ROULETTE_STRAIGHT("Kaderin Çarkı", "Rulette tek sayı (Straight) bahsi tuttur", 3_000L, "⚙"),
    POKER_FULL_HOUSE("Kraliyet Masası", "Pokerde Ful veya daha yüksek bir el oluştur", 4_000L, "♦"),
    SLOT_JACKPOT("Büyük Vurgun", "Slot makinesinde 3 Elmas veya 3 Yedi yakala", 5_000L, "🎰"),
    HIGH_ROLLER("Milyoner Adayı", "Toplam bakiyede 100.000 jetona ulaş", 10_000L, "💰")
}

data class UserProfileState(
    val xp: Long = 0L,
    val tier: VipTier = VipTier.BRONZE,
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val totalRoundsPlayed: Int = 0,
    val nextTierProgress: Float = 0f
)
