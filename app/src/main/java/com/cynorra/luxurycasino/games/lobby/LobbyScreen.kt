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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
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
import com.cynorra.luxurycasino.core.ui.CasinoArtType
import com.cynorra.luxurycasino.core.ui.DockActionItem
import com.cynorra.luxurycasino.core.ui.GameCardArtwork
import com.cynorra.luxurycasino.core.ui.LuxuryAmbientBackground
import com.cynorra.luxurycasino.core.ui.LuxuryBottomDock
import com.cynorra.luxurycasino.core.ui.LuxuryGlassCard
import com.cynorra.luxurycasino.core.ui.LuxuryMetallicButton
import com.cynorra.luxurycasino.core.ui.LuxuryStaggeredEntrance
import com.cynorra.luxurycasino.core.ui.ResponsiveScreenContainer
import com.cynorra.luxurycasino.core.ui.bouncyClickable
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
import com.cynorra.luxurycasino.ui.theme.LocalCasinoPalette
import com.cynorra.luxurycasino.ui.theme.LocalCasinoPalette

private data class ShowcaseGameItem(
    val title: String,
    val subtitle: String,
    val artType: CasinoArtType,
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
    val palette = LocalCasinoPalette.current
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
    var showMissionsDialog by remember { mutableStateOf(false) }
    var showLeaderboardDialog by remember { mutableStateOf(false) }
    val missions by viewModel.missions.collectAsState()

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

    if (showMissionsDialog) {
        com.cynorra.luxurycasino.core.missions.MissionsDialog(
            missions = missions,
            onClaim = { viewModel.claimMission(it) },
            onDismiss = { showMissionsDialog = false }
        )
    }

    if (showLeaderboardDialog) {
        com.cynorra.luxurycasino.core.leaderboard.LeaderboardDialog(onDismiss = { showLeaderboardDialog = false })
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

    val gridGames = listOf(
        ShowcaseGameItem(
            title = stringResource(R.string.game_roulette_title),
            subtitle = stringResource(R.string.game_roulette_sub),
            artType = CasinoArtType.ROULETTE,
            accentColor = CasinoCrimson,
            onClick = onNavigateToRoulette
        ),
        ShowcaseGameItem(
            title = stringResource(R.string.game_poker_title),
            subtitle = stringResource(R.string.game_poker_sub),
            artType = CasinoArtType.POKER,
            accentColor = CasinoRoyalBlue,
            onClick = onNavigateToPoker
        ),
        ShowcaseGameItem(
            title = stringResource(R.string.game_slot_title),
            subtitle = stringResource(R.string.game_slot_sub),
            artType = CasinoArtType.SLOTS,
            accentColor = CasinoAmber,
            shimmer = true,
            onClick = onNavigateToSlot
        ),
        ShowcaseGameItem(
            title = stringResource(R.string.game_solitaire_title),
            subtitle = stringResource(R.string.game_solitaire_sub),
            artType = CasinoArtType.SOLITAIRE,
            accentColor = CasinoViolet,
            onClick = onNavigateToSolitaire
        )
    )

    val dockItems = listOf(
        DockActionItem(
            icon = Icons.Rounded.CardGiftcard,
            label = stringResource(R.string.dock_streak),
            badgeDot = streakState.canClaimToday,
            onClick = { showStreakDialog = true }
        ),
        DockActionItem(
            icon = Icons.Rounded.Casino,
            label = stringResource(R.string.dock_wheel),
            badgeDot = fortuneState.isAvailableFree,
            onClick = { showWheelDialog = true }
        ),
        DockActionItem(
            icon = Icons.Rounded.Checklist,
            label = stringResource(R.string.dock_missions),
            badgeDot = missions.any { it.claimable },
            onClick = { showMissionsDialog = true }
        ),
        DockActionItem(
            icon = Icons.Rounded.Leaderboard,
            label = stringResource(R.string.dock_ranking),
            onClick = { showLeaderboardDialog = true }
        ),
        DockActionItem(
            icon = Icons.Rounded.WorkspacePremium,
            label = stringResource(R.string.dock_vip),
            onClick = { showVipDialog = true }
        )
    )

    LuxuryAmbientBackground(modifier = Modifier.fillMaxSize()) {
        ResponsiveScreenContainer(metrics = metrics) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.horizontalPadding, vertical = 12.dp)
            ) {
                // Clean, Airy Top Bar (Wordmark + Balance Pill + Settings Icon)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            color = palette.primaryAccentLight,
                            fontSize = (20f * metrics.fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = stringResource(R.string.profile_tier_xp_format, profile.tier.title, profile.xp),
                            color = CasinoMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Compact Glowing Balance Pill
                        Row(
                            modifier = Modifier
                                .bouncyClickable { showStoreDialog = true }
                                .clip(RoundedCornerShape(50))
                                .background(CasinoGlassSurface)
                                .border(1.dp, CasinoGold.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = CasinoGoldLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            AnimatedCoinCounter(
                                amount = balance,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(CasinoGoldLight, CasinoGold))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = CasinoBackgroundDeep,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        // Ledger (işlem geçmişi) kısayolu
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .bouncyClickable { showHistoryDialog = true }
                                .clip(CircleShape)
                                .background(CasinoGlassSurface)
                                .border(1.dp, CasinoGold.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = stringResource(R.string.dock_history),
                                tint = CasinoGoldLight,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Crisp Vector Settings Button
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .bouncyClickable { showSettingsDialog = true }
                                .clip(CircleShape)
                                .background(CasinoGlassSurface)
                                .border(1.dp, CasinoGold.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.settings_title),
                                tint = CasinoGoldLight,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main Scrollable Showcase Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Low balance quick bonus banner
                    if (balance < 1000) {
                        val bonusAmount = (5_000 * profile.tier.dailyBonusMultiplier).toInt()
                        LuxuryMetallicButton(
                            text = stringResource(R.string.claim_bonus_dynamic, bonusAmount / 1000),
                            onClick = { viewModel.claimDailyBonus() },
                            height = 44.dp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Featured Hero Showcase Card — Blackjack Classic
                    LuxuryStaggeredEntrance(index = 0) {
                        LuxuryGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp,
                            accentColor = palette.heroAccent,
                            shimmer = true,
                            onClick = onNavigateToBlackjack
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(CasinoEmeraldGlow.copy(alpha = 0.22f))
                                            .border(
                                                1.dp,
                                                CasinoEmeraldGlow.copy(alpha = 0.55f),
                                                RoundedCornerShape(50)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.featured_badge),
                                            color = CasinoGoldLight,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = stringResource(R.string.game_blackjack_title),
                                        color = Color.White,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.4.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.game_blackjack_sub),
                                        color = CasinoMuted,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    LuxuryMetallicButton(
                                        text = stringResource(R.string.btn_play_now),
                                        onClick = onNavigateToBlackjack,
                                        height = 40.dp,
                                        cornerRadius = 50.dp,
                                        modifier = Modifier.width(136.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                GameCardArtwork(
                                    type = CasinoArtType.BLACKJACK,
                                    modifier = Modifier.size(92.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Responsive Visual Luxury Game Grid (2x2 on phones, 4-across on wide tablets)
                    val gridColumns = if (metrics.screenWidthDp >= 840) 4 else 2
                    val tileHeight = when {
                        metrics.isSmallPhone -> 148.dp
                        metrics.isTablet -> 182.dp
                        else -> 166.dp
                    }
                    val rows = gridGames.chunked(gridColumns)
                    rows.forEachIndexed { rIdx, pair ->
                        LuxuryStaggeredEntrance(index = rIdx + 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(metrics.cardSpacing)
                            ) {
                                pair.forEach { item ->
                                    ShowcaseTileCard(
                                        item = item,
                                        tileHeight = tileHeight,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        if (rIdx < rows.lastIndex) {
                            Spacer(modifier = Modifier.height(metrics.cardSpacing))
                        }
                    }

                    // Sponsorlu native-advanced reklam kartı (yüklenmezse yer kaplamaz)
                    Spacer(modifier = Modifier.height(metrics.cardSpacing))
                    com.cynorra.luxurycasino.core.ads.NativeAdCard()

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.lobby_footer_disclaimer),
                        color = CasinoMuted.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Ergonomic Floating Glass Bottom Dock (right under thumb)
                LuxuryBottomDock(items = dockItems)
            }
        }
    }
}

@Composable
private fun ShowcaseTileCard(
    item: ShowcaseGameItem,
    tileHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    LuxuryGlassCard(
        modifier = modifier.height(tileHeight),
        cornerRadius = 22.dp,
        accentColor = item.accentColor,
        shimmer = item.shimmer,
        onClick = item.onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                GameCardArtwork(
                    type = item.artType,
                    modifier = Modifier.size((tileHeight.value * 0.42f).dp)
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(item.accentColor)
                )
            }

            Column {
                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.subtitle,
                    color = CasinoMuted,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
