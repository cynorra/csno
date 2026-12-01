package com.cynorra.luxurycasino.games.lobby

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cynorra.luxurycasino.core.fortune.FortuneWheelDialog
import com.cynorra.luxurycasino.core.history.TransactionHistoryDialog
import com.cynorra.luxurycasino.core.settings.SettingsDialog
import com.cynorra.luxurycasino.core.store.CoinStoreDialog
import com.cynorra.luxurycasino.core.streak.DailyStreakDialog
import com.cynorra.luxurycasino.core.vip.VipProfileDialog
import com.cynorra.luxurycasino.ui.theme.CasinoBackground
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurface
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant

@Composable
fun LobbyScreen(
    viewModel: LobbyViewModel = viewModel(),
    adMobManager: com.cynorra.luxurycasino.core.ads.AdMobManager? = null,
    onNavigateToBlackjack: () -> Unit,
    onNavigateToRoulette: () -> Unit,
    onNavigateToPoker: () -> Unit,
    onNavigateToSlot: () -> Unit,
    onNavigateToSolitaire: () -> Unit
) {
    val balance by viewModel.balance.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val fortuneState by viewModel.fortuneState.collectAsState()
    val streakState by viewModel.streakState.collectAsState()
    val soundEnabled by viewModel.soundEnabled.collectAsState()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsState()

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showVipDialog by remember { mutableStateOf(false) }
    var showWheelDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showStreakDialog by remember { mutableStateOf(false) }
    var showStoreDialog by remember { mutableStateOf(false) }

    LaunchedEffect(balance) {
        viewModel.checkBalanceAchievements(balance)
    }

    if (showSettingsDialog) {
        SettingsDialog(
            soundEnabled = soundEnabled,
            hapticsEnabled = hapticsEnabled,
            onSoundToggle = { viewModel.setSoundEnabled(it) },
            onHapticsToggle = { viewModel.setHapticsEnabled(it) },
            onResetWallet = {
                viewModel.resetBalance()
                showSettingsDialog = false
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showVipDialog) {
        VipProfileDialog(
            profile = profile,
            onDismiss = { showVipDialog = false }
        )
    }

    if (showWheelDialog) {
        FortuneWheelDialog(
            isFree = fortuneState.isAvailableFree,
            cooldownMs = fortuneState.remainingCooldownMs,
            balance = balance,
            cost = fortuneState.paidSpinCost,
            onSpinComplete = { sector ->
                viewModel.applyWheelReward(sector, fortuneState.isAvailableFree)
            },
            onDismiss = { showWheelDialog = false }
        )
    }

    if (showHistoryDialog) {
        TransactionHistoryDialog(
            transactions = transactions,
            onDismiss = { showHistoryDialog = false }
        )
    }

    if (showStreakDialog) {
        DailyStreakDialog(
            streakState = streakState,
            onClaim = { reward ->
                viewModel.claimStreakReward(reward)
                showStreakDialog = false
            },
            onDismiss = { showStreakDialog = false }
        )
    }

    if (showStoreDialog && adMobManager != null) {
        CoinStoreDialog(
            adMobManager = adMobManager,
            onWatchAdReward = { coins ->
                viewModel.claimAdReward(coins)
                showStoreDialog = false
            },
            onPurchasePackage = { pack ->
                viewModel.purchaseCoinPackage(pack)
                showStoreDialog = false
            },
            onDismiss = { showStoreDialog = false }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CasinoBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LUXURY CASINO",
                        color = CasinoGold,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "VIP OYUN SALONU",
                        color = CasinoMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Günlük Seri (Hediye)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(CasinoSurface, RoundedCornerShape(10.dp))
                            .border(
                                width = if (streakState.canClaimToday) 1.5.dp else 1.dp,
                                color = if (streakState.canClaimToday) CasinoGold else Color.DarkGray,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { showStreakDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎁", fontSize = 17.sp)
                    }

                    // Kasa Defteri
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(CasinoSurface, RoundedCornerShape(10.dp))
                            .border(1.dp, CasinoGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable { showHistoryDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📜", fontSize = 16.sp)
                    }

                    // Şans Çarkı
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(CasinoSurface, RoundedCornerShape(10.dp))
                            .border(
                                width = if (fortuneState.isAvailableFree) 1.5.dp else 1.dp,
                                color = if (fortuneState.isAvailableFree) CasinoGold else Color.DarkGray,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { showWheelDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎡", fontSize = 16.sp)
                    }

                    // VIP Rozeti
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .background(CasinoSurface, RoundedCornerShape(10.dp))
                            .border(1.dp, CasinoGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable { showVipDialog = true }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${profile.tier.badgeSymbol} ${profile.tier.title}",
                            color = CasinoGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Ayarlar
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(CasinoSurface, RoundedCornerShape(10.dp))
                            .border(1.dp, CasinoGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable { showSettingsDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⚙", color = CasinoGold, fontSize = 16.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bakiye & Mağaza Kartı
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CasinoSurface, RoundedCornerShape(16.dp))
                    .border(1.dp, CasinoGold.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "KASA BAKİYENİZ",
                        color = CasinoMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "$balance JETON",
                        color = CasinoGold,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (balance < 1000) {
                        val bonusAmount = (5_000 * profile.tier.dailyBonusMultiplier).toInt()
                        Button(
                            onClick = { viewModel.claimDailyBonus() },
                            colors = ButtonDefaults.buttonColors(containerColor = CasinoGold),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("+${bonusAmount / 1000}K AL", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    // Mağaza Butonu (+)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(CasinoGold, RoundedCornerShape(8.dp))
                            .clickable { showStoreDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = Color.Black, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "OYUN MASALARI & MAKİNELER",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 1. Blackjack
            GameCard(
                title = "BLACKJACK CLASSIC",
                subtitle = "3:2 Ödeme • Çift El Split",
                icon = "🂡",
                badge = "MASA AÇIK",
                onClick = onNavigateToBlackjack
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Rulet
            GameCard(
                title = "AVRUPA RULETİ",
                subtitle = "Tek Sıfır Masası • Klasik Çark",
                icon = "⚙",
                badge = "MASA AÇIK",
                onClick = onNavigateToRoulette
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Texas Hold'em
            GameCard(
                title = "TEXAS HOLD'EM",
                subtitle = "Heads-Up vs VIP AI • Masalar",
                icon = "♦",
                badge = "MASA AÇIK",
                onClick = onNavigateToPoker
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4. 777 Slot
            GameCard(
                title = "VIP 777 SLOTS",
                subtitle = "3x3 Makaralar • 250x Jackpot",
                icon = "🎰",
                badge = "MASA AÇIK",
                onClick = onNavigateToSlot
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Vegas Solitaire
            GameCard(
                title = "VEGAS SOLITAIRE",
                subtitle = "Vegas Kurallı • Kart Başına 100 Jeton",
                icon = "🂠",
                badge = "MASA AÇIK",
                onClick = onNavigateToSolitaire
            )
        }
    }
}

@Composable
private fun GameCard(
    title: String,
    subtitle: String,
    icon: String,
    badge: String,
    enabled: Boolean = true,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (enabled) CasinoSurface else CasinoSurfaceVariant.copy(alpha = 0.4f),
                RoundedCornerShape(14.dp)
            )
            .border(
                1.dp,
                if (enabled) CasinoGold.copy(alpha = 0.35f) else Color.Transparent,
                RoundedCornerShape(14.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(CasinoBackground, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 22.sp)
        }

        Spacer(modifier = Modifier.size(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = if (enabled) Color.White else Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                subtitle,
                color = CasinoMuted,
                fontSize = 11.sp
            )
        }

        Box(
            modifier = Modifier
                .background(
                    if (enabled) CasinoGold.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.3f),
                    RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                badge,
                color = if (enabled) CasinoGold else Color.Gray,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
