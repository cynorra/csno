package com.cynorra.luxurycasino.games.slot

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cynorra.luxurycasino.core.ui.CasinoChipView
import com.cynorra.luxurycasino.core.ui.ConfettiCelebration
import com.cynorra.luxurycasino.ui.theme.CasinoBackground
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoSurface
import com.cynorra.luxurycasino.ui.theme.CasinoSurfaceVariant
import androidx.compose.ui.res.stringResource
import com.cynorra.luxurycasino.R
import androidx.compose.foundation.layout.width

@Composable
fun SlotScreen(
    viewModel: SlotViewModel = viewModel(),
    onBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val isSpinning = state.phase == SlotPhase.SPINNING
    val hasWon = state.phase == SlotPhase.FINISHED && state.totalWonAmount > 0

    val transition = rememberInfiniteTransition(label = "ReelSpinTransition")
    val spinOffset by transition.animateFloat(
        initialValue = -30f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(120, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ReelJitter"
    )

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
                    TextButton(onClick = onBack, enabled = !isSpinning) {
                        Text(stringResource(R.string.btn_back), color = CasinoGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Text(
                        text = stringResource(R.string.game_slot_title),
                        color = CasinoGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )

                    Text("🎰", fontSize = 22.sp)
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
                        Text(stringResource(R.string.balance_short), color = CasinoMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.coins_amount_format, state.balance), color = CasinoGold, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(stringResource(R.string.slot_total_bet), color = CasinoMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.coins_amount_format, state.betAmount), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Slot Kasası
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF261D0C), CasinoSurfaceVariant, Color(0xFF161108))
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .border(3.dp, CasinoGold, RoundedCornerShape(24.dp))
                        .padding(16.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.slot_grand_jackpot),
                            color = CasinoGoldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // 3x3 Makaralar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0A0E0C), RoundedCornerShape(16.dp))
                                .border(2.dp, CasinoGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (col in 0..2) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(CasinoSurface, RoundedCornerShape(10.dp))
                                        .padding(vertical = 8.dp)
                                        .offset(y = if (isSpinning) (spinOffset * ((col % 2) * 2 - 1)).dp else 0.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    for (row in 0..2) {
                                        val symbol = state.grid[col][row]
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .background(Color(0xFF1B231F), RoundedCornerShape(8.dp))
                                                .border(1.dp, CasinoGold.copy(alpha = 0.25f), RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            com.cynorra.luxurycasino.core.ui.SlotSymbolArt(symbol = symbol, size = 34.dp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = state.message,
                            color = if (state.totalWonAmount > 0) CasinoGold else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Çip Seçimi
                if (!isSpinning) {
                    Text(stringResource(R.string.bj_select_chip), color = CasinoMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(100, 250, 500, 1000, 2500).forEach { bet ->
                            CasinoChipView(
                                amount = bet,
                                isSelected = state.betAmount == bet,
                                enabled = bet <= state.balance,
                                onClick = { viewModel.setBet(bet) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Çevirme Butonu
                Button(
                    onClick = { viewModel.spin() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !isSpinning && state.balance >= state.betAmount,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CasinoGold,
                        contentColor = Color.Black,
                        disabledContainerColor = Color(0xFF29302B),
                        disabledContentColor = Color.Gray
                    )
                ) {
                    Text(
                        text = if (isSpinning) stringResource(R.string.slot_spinning) else stringResource(R.string.slot_spin),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Paytable
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CasinoSurface, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(stringResource(R.string.slot_payout_header), color = CasinoGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    val rows = SlotSymbol.entries.sortedByDescending { it.multiplier3x }.chunked(2)
                    rows.forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            pair.forEach { sym ->
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    com.cynorra.luxurycasino.core.ui.SlotSymbolArt(symbol = sym, size = 24.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.slot_paytable_row, stringResource(slotSymbolName(sym)), sym.multiplier3x),
                                        color = Color.White,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Kazanç Konfetisi
            ConfettiCelebration(isActive = hasWon)
        }
    }
}

@androidx.annotation.StringRes
private fun slotSymbolName(symbol: SlotSymbol): Int = when (symbol) {
    SlotSymbol.CHERRY -> R.string.slot_sym_cherry
    SlotSymbol.LEMON -> R.string.slot_sym_lemon
    SlotSymbol.ORANGE -> R.string.slot_sym_orange
    SlotSymbol.PLUM -> R.string.slot_sym_plum
    SlotSymbol.BELL -> R.string.slot_sym_bell
    SlotSymbol.BAR -> R.string.slot_sym_bar
    SlotSymbol.SEVEN -> R.string.slot_sym_seven
    SlotSymbol.DIAMOND -> R.string.slot_sym_diamond
}
