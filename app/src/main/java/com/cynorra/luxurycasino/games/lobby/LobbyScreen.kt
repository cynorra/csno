package com.cynorra.luxurycasino.games.lobby

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.fortune.FortuneWheelDialog
import com.cynorra.luxurycasino.core.history.TransactionHistoryDialog
import com.cynorra.luxurycasino.core.settings.SettingsDialog
import com.cynorra.luxurycasino.core.store.CoinStoreDialog
import com.cynorra.luxurycasino.core.streak.DailyStreakDialog
import com.cynorra.luxurycasino.core.ui.AnimatedCoinCounter
import com.cynorra.luxurycasino.core.ui.LuxuryAmbientBackground
import com.cynorra.luxurycasino.core.ui.LuxuryGlassCard
import com.cynorra.luxurycasino.core.ui.LuxuryStaggeredEntrance
import com.cynorra.luxurycasino.core.ui.ResponsiveScreenContainer
import com.cynorra.luxurycasino.core.ui.bouncyClickable
import com.cynorra.luxurycasino.core.ui.goldShimmer
import com.cynorra.luxurycasino.core.ui.rememberResponsiveMetrics
import com.cynorra.luxurycasino.core.vip.VipProfileDialog
import com.cynorra.luxurycasino.ui.theme.CasinoAmber
import com.cynorra.luxurycasino.ui.theme.CasinoBackgroundDeep
import com.cynorra.luxurycasino.ui.theme.CasinoCrimson
import com.cynorra.luxurycasino.ui.theme.CasinoEmeraldGlow
import com.cynorra.luxurycasino.ui.theme.CasinoGlassSurface
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoRoyalBlue
import com.cynorra.luxurycasino.ui.theme.CasinoViolet

private data class LobbyGameItem(
    val title: String,
    val subtitle: String,
    val icon: String,
    val badge: String,
    val accentColor: Color,
    val shimmer: Boolean = false,
    val onClick: () -> Unit
)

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
    val metrics = rememberResponsiveMetrics()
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

    val games = listOf(
        LobbyGameItem(
            title = stringResource(R.string.game_blackjack_title),
            subtitle = stringResource(R.string.game_blackjack_sub),
            icon = "♠",
            badge = stringResource(R.string.badge_open),
            accentColor = CasinoEmeraldGlow,
            onClick = onNavigateToBlackjack
        ),
        LobbyGameItem(
            title = stringResource(R.string.game_roulette_title),
            subtitle = stringResource(R.string.game_roulette_sub),
            icon = "🎡",
            badge = stringResource(R.string.badge_open),
            accentColor = CasinoCrimson,
            onClick = onNavigateToRoulette
        ),
        LobbyGameItem(
            title = stringResource(R.string.game_poker_title),
            subtitle = stringResource(R.string.game_poker_sub),
            icon = "♦️",
            badge = stringResource(R.string.badge_open),
            accentColor = CasinoRoyalBlue,
            onClick = onNavigateToPoker
        ),
        LobbyGameItem(
            title = stringResource(R.string.game_slot_title),
            subtitle = stringResource(R.string.game_slot_sub),
            icon = "🎰",
            badge = stringResource(R.string.badge_jackpot),
            accentColor = CasinoAmber,
            shimmer = true,
            onClick = onNavigateToSlot
        ),
        LobbyGameItem(
            title = stringResource(R.string.game_solitaire_title),
            subtitle = stringResource(R.string.game_solitaire_sub),
            icon = "🃏",
            badge = stringResource(R.string.badge_open),
            accentColor = CasinoViolet,
            onClick = onNavigateToSolitaire
        )
    )

    LuxuryAmbientBackground(modifier = Modifier.fillMaxSize()) {
        ResponsiveScreenContainer(metrics = metrics) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.horizontalPadding, vertical = metrics.verticalPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Responsive Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.lobby_title),
                            color = CasinoGoldLight,
                            fontSize = (20f * metrics.fontScale).sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.lobby_subtitle),
                            color = CasinoMuted,
                            fontSize = (10f * metrics.fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(if (metrics.isSmallPhone) 5.dp else 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val iconBtnSize = if (metrics.isSmallPhone) 36.dp else 40.dp
                        GlassActionIconButton(
                            icon = "🎁",
                            size = iconBtnSize,
                            highlight = streakState.canClaimToday,
                            onClick = { showStreakDialog = true }
                        )
                        GlassActionIconButton(
                            icon = "📜",
                            size = iconBtnSize,
                            highlight = false,
                            onClick = { showHistoryDialog = true }
                        )
                        GlassActionIconButton(
                            icon = "🎡",
                            size = iconBtnSize,
                            highlight = fortuneState.isAvailableFree,
                            onClick = { showWheelDialog = true }
                        )
                        GlassActionIconButton(
                            icon = "⚙",
                            size = iconBtnSize,
                            highlight = false,
                            onClick = { showSettingsDialog = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Hero Vault Balance & VIP Card
                LuxuryStaggeredEntrance(index = 0) {
                LuxuryGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    accentColor = CasinoGold,
                    shimmer = true
                ) {
                    Column(modifier = Modifier.padding(if (metrics.isSmallPhone) 14.dp else 20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.balance_label),
                                    color = CasinoMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.4.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                AnimatedCoinCounter(
                                    amount = balance,
                                    color = CasinoGoldLight,
                                    fontSize = (26f * metrics.fontScale).sp,
                                    fontWeight = FontWeight.Black,
                                    suffix = stringResource(R.string.coins_suffix)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (balance < 1000) {
                                    val bonusAmount = (5_000 * profile.tier.dailyBonusMultiplier).toInt()
                                    Box(
                                        modifier = Modifier
                                            .bouncyClickable { viewModel.claimDailyBonus() }
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(CasinoEmeraldGlow, Color(0xFF0E8A5E))
                                                )
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.claim_bonus_dynamic, bonusAmount / 1000),
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .bouncyClickable { showStoreDialog = true }
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(
                                            Brush.linearGradient(listOf(CasinoGoldLight, CasinoGold))
                                        )
                                        .goldShimmer(durationMillis = 2000, alpha = 0.35f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+",
                                        color = CasinoBackgroundDeep,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bouncyClickable { showVipDialog = true }
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.32f))
                                .border(1.dp, CasinoGold.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.vip_tier_label, profile.tier.badgeSymbol, profile.tier.title),
                                color = CasinoGoldLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = stringResource(R.string.xp_arrow_format, profile.xp.toInt()),
                                color = CasinoMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.tables_header),
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = stringResource(R.string.tables_active_count),
                        color = CasinoEmeraldGlow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Responsive Grid: 1 column on phones, 2 columns on tablets/foldables
                val rows = games.chunked(metrics.lobbyColumns)
                rows.forEachIndexed { rowIndex, rowItems ->
                    LuxuryStaggeredEntrance(index = rowIndex + 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(metrics.cardSpacing)
                        ) {
                            rowItems.forEach { item ->
                                LuxuryGameCard(
                                    item = item,
                                    compact = metrics.isSmallPhone,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size < metrics.lobbyColumns) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    if (rowIndex < rows.lastIndex) {
                        Spacer(modifier = Modifier.height(metrics.cardSpacing))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GlassActionIconButton(
    icon: String,
    size: androidx.compose.ui.unit.Dp,
    highlight: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(size)
            .bouncyClickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(CasinoGlassSurface)
                .goldShimmer(enabled = highlight, durationMillis = 1900, alpha = 0.28f)
                .border(
                    width = if (highlight) 1.4.dp else 1.dp,
                    color = if (highlight) CasinoGoldLight else CasinoGold.copy(alpha = 0.3f),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, color = CasinoGoldLight, fontSize = 17.sp)
        }

        if (highlight) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(CasinoEmeraldGlow)
                    .border(1.dp, CasinoBackgroundDeep, CircleShape)
            )
        }
    }
}

@Composable
private fun LuxuryGameCard(
    item: LobbyGameItem,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    LuxuryGlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        accentColor = item.accentColor,
        shimmer = item.shimmer,
        onClick = item.onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = if (compact) 12.dp else 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 44.dp else 50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                item.accentColor.copy(alpha = 0.30f),
                                Color(0xCC060C0E)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = item.accentColor.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(item.icon, color = CasinoGoldLight, fontSize = if (compact) 22.sp else 26.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 13.sp else 14.sp,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    color = CasinoMuted,
                    fontSize = if (compact) 10.sp else 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(item.accentColor.copy(alpha = 0.16f))
                    .border(1.dp, item.accentColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Text(
                    text = item.badge,
                    color = CasinoGoldLight,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}
