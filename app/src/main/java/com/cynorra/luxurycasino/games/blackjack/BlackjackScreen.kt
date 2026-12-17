package com.cynorra.luxurycasino.games.blackjack

import com.cynorra.luxurycasino.core.ui.CardFaceContent
import com.cynorra.luxurycasino.core.ui.CasinoIcon
import com.cynorra.luxurycasino.core.ui.GoldGlyph
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cynorra.luxurycasino.core.ui.CasinoChipView
import com.cynorra.luxurycasino.core.ui.ConfettiCelebration
import com.cynorra.luxurycasino.ui.theme.CardBlack
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CardWhite
import com.cynorra.luxurycasino.ui.theme.CasinoBackground
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGreen
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurface
import androidx.compose.ui.res.stringResource
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.ui.AnimatedCoinCounter
import com.cynorra.luxurycasino.core.ui.LuxuryGlassCard
import com.cynorra.luxurycasino.core.ui.LuxuryMetallicButton
import com.cynorra.luxurycasino.core.ui.LuxuryTableFelt

@Composable
fun BlackjackScreen(
    viewModel: BlackjackViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val game by viewModel.uiState.collectAsState()

    val isPlaying = game.status == RoundStatus.PLAYER_TURN
    val isFinished = game.status == RoundStatus.FINISHED
    val hasBigWin = isFinished && game.results.any { it == HandResult.BLACKJACK || it == HandResult.WIN }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onBack, enabled = !isPlaying) {
                        Text(
                            text = stringResource(R.string.btn_back),
                            color = CasinoGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Text(
                        text = stringResource(R.string.game_blackjack_short),
                        color = CasinoGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )

                    GoldGlyph(CasinoIcon.SPADE, size = 22.dp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bakiye Kartı (Glassmorphic)
                LuxuryGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    accentColor = CasinoGold,
                    shimmer = true
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                stringResource(R.string.total_balance),
                                color = CasinoMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            AnimatedCoinCounter(
                                amount = game.balance,
                                color = CasinoGold,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                suffix = stringResource(R.string.coins_suffix)
                            )
                        }
                        GoldGlyph(CasinoIcon.SPADE, size = 26.dp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Masa Alanı (Radial Velvet Felt + Gold Rail)
                LuxuryTableFelt(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.40f).dp)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        stringResource(R.string.bj_dealer),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        game.dealerCards.forEachIndexed { index, card ->
                            val hideCard = isPlaying && index == 1
                            PlayingCardView(card = card, hidden = hideCard)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val dealerVisibleScore = when {
                        game.dealerCards.isEmpty() -> "—"
                        isPlaying -> game.dealerCards.first().rank.value.toString()
                        else -> game.dealerScore.toString()
                    }

                    Text(
                        stringResource(R.string.bj_dealer_score, dealerVisibleScore),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(CasinoGold.copy(alpha = 0.35f))
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        stringResource(R.string.bj_player),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (game.playerHands.isEmpty()) {
                        Text(
                            stringResource(R.string.bj_start_prompt),
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 18.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            game.playerHands.forEachIndexed { index, hand ->
                                val isActive = index == game.activeHandIndex && isPlaying
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isActive) Color.White.copy(alpha = 0.12f)
                                            else Color.Black.copy(alpha = 0.18f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            width = if (isActive) 1.dp else 0.dp,
                                            color = if (isActive) CasinoGold else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            stringResource(R.string.bj_hand_format, index + 1),
                                            color = if (isActive) CasinoGold else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            stringResource(R.string.coins_amount_format, hand.bet),
                                            color = Color.White,
                                            fontSize = 11.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        hand.cards.forEach { card ->
                                            PlayingCardView(card = card)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        stringResource(R.string.bj_score_format, hand.score),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isFinished) {
                        ResultPanel(results = game.results, message = game.message)
                    } else {
                        com.cynorra.luxurycasino.core.ui.LiveMessage(
                            text = game.message.uppercase(),
                            highlight = false,
                            fontSize = 14.sp
                        )
                    }
                }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Çip Bahis Seçimi
                if (game.status == RoundStatus.BETTING) {
                    Text(
                        stringResource(R.string.bj_select_chip),
                        color = CasinoMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(100, 250, 500, 1000, 2500).forEach { amount ->
                            CasinoChipView(
                                amount = amount,
                                isSelected = game.currentBet == amount,
                                enabled = amount <= game.balance,
                                onClick = { viewModel.setBet(amount) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    CasinoButton(
                        text = stringResource(R.string.bj_deal_format, game.currentBet),
                        enabled = game.currentBet > 0 && game.currentBet <= game.balance,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        viewModel.deal()
                    }
                }

                if (isPlaying) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CasinoButton(
                            text = stringResource(R.string.bj_hit),
                            modifier = Modifier.weight(1f),
                            enabled = game.canHit
                        ) {
                            viewModel.hit()
                        }

                        CasinoButton(
                            text = stringResource(R.string.bj_stand),
                            modifier = Modifier.weight(1f),
                            enabled = true
                        ) {
                            viewModel.stand()
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CasinoButton(
                            text = stringResource(R.string.bj_double),
                            modifier = Modifier.weight(1f),
                            enabled = game.canDouble
                        ) {
                            viewModel.doubleDown()
                        }

                        CasinoButton(
                            text = stringResource(R.string.bj_split),
                            modifier = Modifier.weight(1f),
                            enabled = game.canSplit
                        ) {
                            viewModel.split()
                        }
                    }
                }

                if (isFinished) {
                    CasinoButton(
                        text = stringResource(R.string.bj_play_again),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        viewModel.resetRound()
                    }
                }
            }

            // Büyük kazanç konfetisi
            ConfettiCelebration(isActive = hasBigWin)
            val bjProfit = game.playerHands.zip(game.results).sumOf { (h, r) ->
                when (r) {
                    HandResult.BLACKJACK -> h.bet * 3 / 2
                    HandResult.WIN -> h.bet
                    else -> 0
                }
            }
            com.cynorra.luxurycasino.core.ui.WinPopup(
                active = hasBigWin,
                amount = bjProfit,
                jackpot = game.results.any { it == HandResult.BLACKJACK },
                modifier = Modifier.align(androidx.compose.ui.BiasAlignment(0f, 0.25f))
            )
        }
    }
}

@Composable
private fun PlayingCardView(
    card: PlayingCard,
    hidden: Boolean = false
) {
    var visible by remember(card) { mutableStateOf(false) }

    LaunchedEffect(card) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.75f)
    ) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 76.dp)
                .background(
                    if (hidden) CasinoSurface else CardWhite,
                    RoundedCornerShape(8.dp)
                )
                .border(
                    1.dp,
                    if (hidden) CasinoGold else Color.LightGray,
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (hidden) {
                GoldGlyph(CasinoIcon.SPADE, size = 26.dp)
            } else {
                val isRed = card.suit == Suit.HEARTS || card.suit == Suit.DIAMONDS
                Text(
                    text = "${card.rank.label}\n${card.suit.symbol}",
                    color = if (isRed) CardRed else CardBlack,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun ResultPanel(
    results: List<HandResult>,
    message: String
) {
    val resultColor = when {
        results.any { it == HandResult.BLACKJACK || it == HandResult.WIN } -> CasinoGold
        results.all { it == HandResult.LOSS } -> CardRed
        else -> Color.White
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CasinoSurface, RoundedCornerShape(12.dp))
            .border(1.dp, CasinoGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message.uppercase(),
            color = resultColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(6.dp))

        results.forEachIndexed { index, result ->
            val resultLabel = when (result) {
                HandResult.BLACKJACK -> stringResource(R.string.bj_result_blackjack)
                HandResult.WIN -> stringResource(R.string.bj_result_win)
                HandResult.LOSS -> stringResource(R.string.bj_result_loss)
                HandResult.PUSH -> stringResource(R.string.bj_result_push)
            }
            Text(
                text = stringResource(R.string.bj_hand_result_format, index + 1, resultLabel),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun CasinoButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    LuxuryMetallicButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        height = 48.dp
    )
}
