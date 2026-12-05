package com.cynorra.luxurycasino.games.roulette

import com.cynorra.luxurycasino.core.ui.CardFaceContent
import com.cynorra.luxurycasino.core.ui.CasinoIcon
import com.cynorra.luxurycasino.core.ui.GoldGlyph
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cynorra.luxurycasino.core.ui.CasinoChipView
import com.cynorra.luxurycasino.core.ui.ConfettiCelebration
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
import com.cynorra.luxurycasino.core.ui.rouletteStopAngle
import com.cynorra.luxurycasino.core.ui.RouletteWheelFace
import androidx.compose.foundation.Canvas

@Composable
fun RouletteScreen(
    viewModel: RouletteViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val isSpinning = state.phase == RoulettePhase.SPINNING
    val isFinished = state.phase == RoulettePhase.FINISHED
    val hasWon = isFinished && state.totalWonAmount > 0

    // Çark dönüş açısı
    val rotationAngle by animateFloatAsState(
        targetValue = if (isSpinning || isFinished) 1800f + rouletteStopAngle(state.winningPocket?.number ?: 0) else 0f,
        animationSpec = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
        label = "WheelRotation"
    )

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
                    TextButton(onClick = onBack, enabled = !isSpinning) {
                        Text(stringResource(R.string.btn_back), color = CasinoGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Text(
                        text = stringResource(R.string.game_roulette_title),
                        color = CasinoGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )

                    GoldGlyph(CasinoIcon.SETTINGS, size = 22.dp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bakiye & Bahis Paneli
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
                        Text(stringResource(R.string.roulette_table_bet), color = CasinoMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.coins_amount_format, state.totalBet), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Çark & Kazanan Numara
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .background(CasinoSurface, RoundedCornerShape(20.dp))
                        .border(1.dp, CasinoGold.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(136.dp)
                            .rotate(rotationAngle)
                    ) {
                        RouletteWheelFace()
                    }
                    // Sabit ibre (üstte)
                    Canvas(
                        modifier = Modifier
                            .size(14.dp)
                            .align(Alignment.TopCenter)
                            .padding(top = 2.dp)
                    ) {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2f, size.height); close()
                        }
                        drawPath(path, CasinoGold)
                    }

                    if (state.winningPocket != null && (isFinished || isSpinning)) {
                        val p = state.winningPocket!!
                        val bg = when (p.color) {
                            RouletteColor.RED -> CardRed
                            RouletteColor.BLACK -> Color(0xFF1E1E1E)
                            RouletteColor.GREEN -> CasinoGreen
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(bg, CircleShape)
                                .border(2.dp, CasinoGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = p.number.toString(),
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                com.cynorra.luxurycasino.core.ui.LiveMessage(
                    text = state.message,
                    highlight = state.totalWonAmount > 0,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Çip Seçimi
                if (state.phase == RoulettePhase.BETTING) {
                    Text(stringResource(R.string.roulette_select_chip), color = CasinoMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(100, 250, 500, 1000, 2500).forEach { chip ->
                            CasinoChipView(
                                amount = chip,
                                isSelected = state.selectedChip == chip,
                                enabled = chip <= state.balance,
                                onClick = { viewModel.selectChip(chip) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 0-36 Sayı Izgarası (Straight Up - 35:1)
                    Text(stringResource(R.string.roulette_straight_bets), color = CasinoGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))

                    RouletteNumbersGrid(
                        onNumberSelected = { num ->
                            viewModel.placeBet(BetType.STRAIGHT, num)
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Dış Bahisler (Renk, Tek/Çift, Düzineler)
                    Text(stringResource(R.string.roulette_outside_bets), color = CasinoGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TableBetButton(stringResource(R.string.roulette_red), CardRed, Modifier.weight(1f)) { viewModel.placeBet(BetType.RED) }
                            TableBetButton(stringResource(R.string.roulette_black), Color(0xFF222624), Modifier.weight(1f)) { viewModel.placeBet(BetType.BLACK) }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TableBetButton(stringResource(R.string.roulette_even), CasinoSurfaceVariant, Modifier.weight(1f)) { viewModel.placeBet(BetType.EVEN) }
                            TableBetButton(stringResource(R.string.roulette_odd), CasinoSurfaceVariant, Modifier.weight(1f)) { viewModel.placeBet(BetType.ODD) }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TableBetButton("1 - 18", CasinoSurfaceVariant, Modifier.weight(1f)) { viewModel.placeBet(BetType.LOW) }
                            TableBetButton("19 - 36", CasinoSurfaceVariant, Modifier.weight(1f)) { viewModel.placeBet(BetType.HIGH) }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TableBetButton("1. 12 (2:1)", CasinoSurfaceVariant, Modifier.weight(1f)) { viewModel.placeBet(BetType.DOZEN_1) }
                            TableBetButton("2. 12 (2:1)", CasinoSurfaceVariant, Modifier.weight(1f)) { viewModel.placeBet(BetType.DOZEN_2) }
                            TableBetButton("3. 12 (2:1)", CasinoSurfaceVariant, Modifier.weight(1f)) { viewModel.placeBet(BetType.DOZEN_3) }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.clearBets() },
                            modifier = Modifier.weight(1f).height(46.dp),
                            enabled = state.activeBets.isNotEmpty(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CasinoSurfaceVariant)
                        ) {
                            Text(stringResource(R.string.roulette_clear), color = CardWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Button(
                            onClick = { viewModel.spin() },
                            modifier = Modifier.weight(2f).height(46.dp),
                            enabled = state.activeBets.isNotEmpty(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CasinoGold,
                                contentColor = Color.Black
                            )
                        ) {
                            Text(stringResource(R.string.roulette_spin_format, state.totalBet), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                }

                if (isFinished) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { viewModel.resetRound() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CasinoGold,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(stringResource(R.string.roulette_new_bet), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }

            ConfettiCelebration(isActive = hasWon)
            com.cynorra.luxurycasino.core.ui.WinPopup(
                active = hasWon,
                amount = state.totalWonAmount,
                jackpot = false,
                modifier = Modifier.align(androidx.compose.ui.BiasAlignment(0f, 0.25f))
            )
        }
    }
}

@Composable
private fun RouletteNumbersGrid(onNumberSelected: (Int) -> Unit) {
    val redNumbers = setOf(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CasinoSurface, RoundedCornerShape(10.dp))
            .border(1.dp, CasinoGold.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // 0 Numarası (Tek Yeşil Blok)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(CasinoGreen, RoundedCornerShape(6.dp))
                .clickable { onNumberSelected(0) },
            contentAlignment = Alignment.Center
        ) {
            Text("0", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        }

        // 1-36 arası sayılar (3x12 Izgara)
        for (row in 0..11) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (col in 1..3) {
                    val num = row * 3 + col
                    val isRed = redNumbers.contains(num)
                    val bg = if (isRed) CardRed else Color(0xFF222624)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .background(bg, RoundedCornerShape(4.dp))
                            .border(0.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .clickable { onNumberSelected(num) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            num.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TableBetButton(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .background(color, RoundedCornerShape(8.dp))
            .border(1.dp, CasinoGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}
