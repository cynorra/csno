package com.cynorra.luxurycasino.games.solitaire

import com.cynorra.luxurycasino.core.ui.CardFaceContent
import com.cynorra.luxurycasino.core.ui.CasinoIcon
import com.cynorra.luxurycasino.core.ui.GoldGlyph
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cynorra.luxurycasino.core.ui.ConfettiCelebration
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

@Composable
fun SolitaireScreen(
    viewModel: SolitaireViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val isJackpotWin = state.isWon || state.totalWonInRound >= 3_000

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onBack, enabled = !state.isGameActive) {
                        Text(stringResource(R.string.btn_back), color = CasinoGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Text(
                        text = stringResource(R.string.game_solitaire_title),
                        color = CasinoGold,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )

                    Text("🂠", fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bakiye ve Skor Kartı
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CasinoSurface, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.balance_short), color = CasinoMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.coins_amount_format, state.balance), color = CasinoGold, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.solitaire_foundation), color = CasinoMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.solitaire_foundation_progress, state.foundationCardsCount), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(stringResource(R.string.solitaire_round_win), color = CasinoMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.solitaire_round_win_format, state.totalWonInRound), color = Color.Green, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Solitaire Yeşil Masa Alanı
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CasinoGreen, RoundedCornerShape(18.dp))
                        .border(2.dp, CasinoGold.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .padding(10.dp)
                ) {
                    // ÜST SIRA: Stock & Waste (Solda) / Foundations (Sağda)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Stock & Waste Alanı
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Çekme Destesi (Stock)
                            Box(
                                modifier = Modifier
                                    .size(width = 44.dp, height = 62.dp)
                                    .background(if (state.stock.isNotEmpty()) CasinoSurface else Color.Transparent, RoundedCornerShape(6.dp))
                                    .border(1.dp, CasinoGold.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                    .clickable { viewModel.drawCard() },
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.stock.isNotEmpty()) {
                                    GoldGlyph(CasinoIcon.SPADE, size = 18.dp)
                                } else {
                                    GoldGlyph(CasinoIcon.REPLAY, size = 18.dp)
                                }
                            }

                            // Atık Destesi (Waste)
                            val topWaste = state.waste.lastOrNull()
                            if (topWaste != null) {
                                Box(modifier = Modifier.clickable { viewModel.onWasteCardClick() }) {
                                    SolitaireCardBox(card = topWaste)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(width = 44.dp, height = 62.dp)
                                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                )
                            }
                        }

                        // 4 Temel (Foundations: Kupa, Karo, Sinek, Maça As Temelleri)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            state.foundations.forEach { foundation ->
                                val top = foundation.lastOrNull()
                                if (top != null) {
                                    SolitaireCardBox(card = top)
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 44.dp, height = 62.dp)
                                            .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                            .border(1.dp, CasinoGold.copy(alpha = 0.3f), RoundedCornerShape(6.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("A", color = CasinoGold.copy(alpha = 0.45f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ALT SIRA: 7 Kolonluk Tableau
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        state.tableau.forEachIndexed { colIdx, col ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.onTableauCardClick(colIdx) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (col.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 42.dp, height = 60.dp)
                                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                    )
                                } else {
                                    Box(modifier = Modifier.height((60 + (col.size - 1) * 14).dp)) {
                                        col.forEachIndexed { cardIdx, card ->
                                            Box(modifier = Modifier.offset(y = (cardIdx * 14).dp)) {
                                                SolitaireCardBox(card = card)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bilgilendirme Mesajı
                com.cynorra.luxurycasino.core.ui.LiveMessage(
                    text = state.message,
                    highlight = state.totalWonInRound > 0,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Masa Butonları
                if (!state.isGameActive) {
                    Button(
                        onClick = { viewModel.startNewGame() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        enabled = state.balance >= state.deckPrice,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CasinoGold,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(stringResource(R.string.solitaire_buy_deck, state.deckPrice), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                } else {
                    Button(
                        onClick = { viewModel.surrenderGame() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CasinoSurfaceVariant)
                    ) {
                        Text(stringResource(R.string.solitaire_end_round), color = CardRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Büyük kazanç veya oyunu bitirme konfetisi
            ConfettiCelebration(isActive = isJackpotWin)
            com.cynorra.luxurycasino.core.ui.WinPopup(
                active = isJackpotWin,
                amount = state.totalWonInRound,
                jackpot = false,
                modifier = Modifier.align(androidx.compose.ui.BiasAlignment(0f, 0.25f))
            )
        }
    }
}

@Composable
private fun SolitaireCardBox(card: SolitaireCard) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + scaleIn(initialScale = 0.85f)
    ) {
        Box(
            modifier = Modifier
                .size(width = 42.dp, height = 60.dp)
                .background(if (card.isFaceUp) CardWhite else CasinoSurface, RoundedCornerShape(6.dp))
                .border(1.dp, if (card.isFaceUp) Color.LightGray else CasinoGold, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (!card.isFaceUp) {
                GoldGlyph(CasinoIcon.SPADE, size = 16.dp)
            } else {
                val color = if (card.isRed) CardRed else CardBlack
                Text(
                    text = "${card.card.rank.label}\n${card.card.suit.symbol}",
                    color = color,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp
                )
            }
        }
    }
}
