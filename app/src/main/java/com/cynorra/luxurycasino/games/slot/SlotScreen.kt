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
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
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

    // Her makara ayrı ayrı durur (soldan sağa)
    val reelSpinning = remember { mutableStateListOf(false, false, false) }
    LaunchedEffect(isSpinning) {
        if (isSpinning) {
            for (i in 0..2) reelSpinning[i] = true
            for (i in 0..2) {
                launch {
                    delay(SlotTiming.stopAt(i))
                    reelSpinning[i] = false
                }
            }
        } else {
            for (i in 0..2) reelSpinning[i] = false
        }
    }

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

                    com.cynorra.luxurycasino.core.ui.GoldGlyph(com.cynorra.luxurycasino.core.ui.CasinoIcon.DICE, size = 24.dp)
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

                        if (state.freeSpinsLeft > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.slot_free_spins_left, state.freeSpinsLeft),
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                modifier = Modifier
                                    .background(
                                        Brush.horizontalGradient(listOf(CasinoGoldLight, CasinoGold, CasinoGoldLight)),
                                        RoundedCornerShape(50)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                            )
                        }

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
                                SlotReel(
                                    symbols = state.grid[col],
                                    spinning = reelSpinning[col],
                                    winningRows = winningRowsFor(col, state.winningLines),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        com.cynorra.luxurycasino.core.ui.LiveMessage(
                            text = state.message,
                            highlight = state.totalWonAmount > 0,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Çip Seçimi
                if (!isSpinning && !state.autoSpin && state.freeSpinsLeft == 0) {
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

                // Çevirme + Otomatik
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.spin() },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        enabled = !isSpinning && !state.autoSpin && (state.freeSpinsLeft > 0 || state.balance >= state.betAmount),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CasinoGold,
                            contentColor = Color.Black,
                            disabledContainerColor = Color(0xFF29302B),
                            disabledContentColor = Color.Gray
                        )
                    ) {
                        Text(
                            text = when {
                                isSpinning -> stringResource(R.string.slot_spinning)
                                state.freeSpinsLeft > 0 -> stringResource(R.string.slot_free_spin)
                                else -> stringResource(R.string.slot_spin)
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            letterSpacing = 1.sp
                        )
                    }
                    Button(
                        onClick = { viewModel.toggleAuto() },
                        modifier = Modifier
                            .width(96.dp)
                            .height(52.dp),
                        enabled = state.freeSpinsLeft == 0 && (state.autoSpin || (!isSpinning && state.balance >= state.betAmount)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.autoSpin) CasinoGoldLight else CasinoSurface,
                            contentColor = if (state.autoSpin) Color.Black else CasinoGold,
                            disabledContainerColor = Color(0xFF29302B),
                            disabledContentColor = Color.Gray
                        )
                    ) {
                        Text(
                            text = stringResource(if (state.autoSpin) R.string.slot_auto_stop else R.string.slot_auto),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp
                        )
                    }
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
            com.cynorra.luxurycasino.core.ui.WinPopup(
                active = hasWon,
                amount = state.totalWonAmount,
                jackpot = state.winningLines.any { it.symbol == SlotSymbol.DIAMOND || it.symbol == SlotSymbol.SEVEN },
                modifier = Modifier.align(androidx.compose.ui.BiasAlignment(0f, 0.55f))
            )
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

/** Bu makaradaki kazanan satırlar: 0-2 yatay, 3 "\\" çapraz, 4 "/" çapraz. */
private fun winningRowsFor(col: Int, lines: List<WinningLine>): Set<Int> = lines.mapNotNull {
    when (it.lineIndex) {
        0, 1, 2 -> it.lineIndex
        3 -> col
        4 -> 2 - col
        else -> null
    }
}.toSet()
