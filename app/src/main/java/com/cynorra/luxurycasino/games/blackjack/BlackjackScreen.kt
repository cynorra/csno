package com.cynorra.luxurycasino.games.blackjack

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
        color = CasinoBackground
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
                            text = "‹ LOBİ",
                            color = CasinoGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Text(
                        text = "BLACKJACK",
                        color = CasinoGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )

                    Text("♠", color = CasinoGold, fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bakiye Kartı
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CasinoSurface, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "TOPLAM BAKİYE",
                            color = CasinoMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${game.balance} JETON",
                            color = CasinoGold,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text("◆", color = CasinoGold, fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Masa Alanı
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CasinoGreen, RoundedCornerShape(22.dp))
                        .border(2.dp, CasinoGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "KURPİYER",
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
                        "KASA SKOR: $dealerVisibleScore",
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
                        "OYUNCU",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (game.playerHands.isEmpty()) {
                        Text(
                            "BAŞLAMAK İÇİN ÇİP SEÇİP DAĞITIN",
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
                                            "EL ${index + 1}",
                                            color = if (isActive) CasinoGold else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            "${hand.bet} JETON",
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
                                        "SKOR: ${hand.score}",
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
                        Text(
                            text = game.message.uppercase(),
                            color = CasinoGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Çip Bahis Seçimi
                if (game.status == RoundStatus.BETTING) {
                    Text(
                        "BAHİS ÇİPİNİ BELİRLEYİN",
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
                        text = "KARTLARI DAĞIT (${game.currentBet} JETON)",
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
                            text = "KART ÇEK (HIT)",
                            modifier = Modifier.weight(1f),
                            enabled = game.canHit
                        ) {
                            viewModel.hit()
                        }

                        CasinoButton(
                            text = "DUR (STAND)",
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
                            text = "İKİYE KATLA",
                            modifier = Modifier.weight(1f),
                            enabled = game.canDouble
                        ) {
                            viewModel.doubleDown()
                        }

                        CasinoButton(
                            text = "BÖL (SPLIT)",
                            modifier = Modifier.weight(1f),
                            enabled = game.canSplit
                        ) {
                            viewModel.split()
                        }
                    }
                }

                if (isFinished) {
                    CasinoButton(
                        text = "YENİDEN OYNA",
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        viewModel.resetRound()
                    }
                }
            }

            // Büyük kazanç konfetisi
            ConfettiCelebration(isActive = hasBigWin)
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
                Text(
                    "♠",
                    color = CasinoGold,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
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
            Text(
                text = "EL ${index + 1}: ${result.name}",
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
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CasinoGold,
            contentColor = Color(0xFF101510),
            disabledContainerColor = Color(0xFF222B26),
            disabledContentColor = Color.Gray
        )
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            letterSpacing = 1.sp
        )
    }
}
