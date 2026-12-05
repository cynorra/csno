package com.cynorra.luxurycasino.games.poker

import com.cynorra.luxurycasino.core.ui.CardFaceContent
import com.cynorra.luxurycasino.core.ui.CasinoIcon
import com.cynorra.luxurycasino.core.ui.GoldGlyph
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.cynorra.luxurycasino.games.blackjack.PlayingCard
import com.cynorra.luxurycasino.games.blackjack.Suit
import com.cynorra.luxurycasino.ui.theme.CardBlack
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CardWhite
import com.cynorra.luxurycasino.ui.theme.CasinoBackground
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGreen
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurface
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant
import androidx.compose.ui.res.stringResource
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.ui.theme.CasinoGoldDark
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import androidx.compose.foundation.layout.heightIn

@Composable
fun PokerScreen(
    viewModel: PokerViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val isHandActive = state.phase != PokerPhase.ANTE && state.phase != PokerPhase.SHOWDOWN
    val isShowdown = state.phase == PokerPhase.SHOWDOWN
    val userWon = isShowdown && (
        state.winnerMessage.contains("KAZANDINIZ", ignoreCase = true) ||
            state.winnerMessage.contains("YOU WON", ignoreCase = true)
        )

    var selectedRaiseChip by remember { mutableStateOf(500) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onBack, enabled = !isHandActive) {
                        Text(stringResource(R.string.btn_back), color = CasinoGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Text(
                        text = stringResource(R.string.game_poker_title),
                        color = CasinoGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )

                    GoldGlyph(CasinoIcon.DIAMOND_SUIT, size = 22.dp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bakiye ve Pot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CasinoSurface, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.balance_short), color = CasinoMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.coins_amount_format, state.balance), color = CasinoGold, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(stringResource(R.string.poker_table_pot), color = CasinoMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.coins_amount_format, state.pot), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Masa Alanı
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.40f).dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0xFF15855A), Color(0xFF0A3B26))),
                            RoundedCornerShape(22.dp)
                        )
                        .border(
                            2.dp,
                            androidx.compose.ui.graphics.Brush.linearGradient(listOf(CasinoGoldLight, CasinoGold, CasinoGoldDark)),
                            RoundedCornerShape(22.dp)
                        )
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    // AI / Rakip Eli
                    Text(
                        stringResource(R.string.poker_ai_opponent),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (state.ai.cards.isEmpty()) {
                            repeat(2) { PokerCardPlaceholder() }
                        } else {
                            state.ai.cards.forEach { card ->
                                PokerCardView(card = card, hidden = !isShowdown)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Ortadaki Pot Çip Görseli
                    if (state.pot > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                                .border(1.dp, CasinoGold.copy(alpha = 0.4f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("🪙", fontSize = 13.sp)
                            Text(
                                stringResource(R.string.poker_pot_format, state.pot),
                                color = CasinoGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Ortak Kartlar (Community Cards)
                    Text(
                        stringResource(R.string.poker_community_cards),
                        color = CasinoGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 0 until 5) {
                            val card = state.communityCards.getOrNull(i)
                            if (card != null) {
                                PokerCardView(card = card)
                            } else {
                                PokerCardPlaceholder()
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Oyuncu Eli
                    Text(
                        stringResource(R.string.poker_your_hand),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (state.user.cards.isEmpty()) {
                            repeat(2) { PokerCardPlaceholder() }
                        } else {
                            state.user.cards.forEach { card ->
                                PokerCardView(card = card)
                            }
                        }
                    }

                    if (state.userEvaluation != null && isHandActive) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            state.userEvaluation!!.description,
                            color = CasinoGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mesaj Alanı
                if (isShowdown) {
                    Text(
                        text = state.winnerMessage,
                        color = CasinoGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = state.message,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Masaya Oturma (Ante)
                if (state.phase == PokerPhase.ANTE) {
                    Button(
                        onClick = { viewModel.startHand() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CasinoGold,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(
                            stringResource(R.string.poker_sit_table, state.bigBlind),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Oyun Aksiyon Butonları
                if (isHandActive) {
                    // Raise Çip Seçici
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(250, 500, 1000, 2500).forEach { amount ->
                            CasinoChipView(
                                amount = amount,
                                isSelected = selectedRaiseChip == amount,
                                enabled = amount <= state.balance,
                                onClick = { selectedRaiseChip = amount }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.fold() },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CasinoSurfaceVariant)
                        ) {
                            Text(stringResource(R.string.poker_fold), color = CardRed, fontWeight = FontWeight.Bold)
                        }

                        val callText = if (state.currentCallAmount > 0) stringResource(R.string.poker_call_format, state.currentCallAmount) else stringResource(R.string.poker_check)
                        Button(
                            onClick = { viewModel.checkOrCall() },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CasinoGold,
                                contentColor = Color.Black
                            )
                        ) {
                            Text(callText, fontWeight = FontWeight.ExtraBold)
                        }

                        Button(
                            onClick = { viewModel.raise(selectedRaiseChip) },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(46.dp),
                            enabled = state.balance >= (state.currentCallAmount + selectedRaiseChip),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CasinoGold,
                                contentColor = Color.Black
                            )
                        ) {
                            Text(stringResource(R.string.poker_raise_format, selectedRaiseChip), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }
                    }
                }

                if (isShowdown) {
                    Button(
                        onClick = { viewModel.resetRound() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CasinoGold,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(stringResource(R.string.poker_new_hand), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }

            // Oyuncu kazandıysa konfeti patlaması
            ConfettiCelebration(isActive = userWon)
        }
    }
}

@Composable
private fun PokerCardView(card: PlayingCard, hidden: Boolean = false) {
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 70.dp)
            .background(if (hidden) CasinoSurface else CardWhite, RoundedCornerShape(6.dp))
            .border(1.dp, if (hidden) CasinoGold else Color.LightGray, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (hidden) {
            GoldGlyph(CasinoIcon.SPADE, size = 22.dp)
        } else {
            val isRed = card.suit == Suit.HEARTS || card.suit == Suit.DIAMONDS
            Text(
                text = "${card.rank.label}\n${card.suit.symbol}",
                color = if (isRed) CardRed else CardBlack,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun PokerCardPlaceholder() {
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 70.dp)
            .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
    )
}
