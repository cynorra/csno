package com.cynorra.luxurycasino.games.slot

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.cynorra.luxurycasino.core.ui.SlotSymbolArt
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoSurface

private val CellSize = 56.dp
private val CellGap = 10.dp

/** Tek bir makara: dönerken akan sembol şeridi, durunca yaylı (bounce) oturma. */
@Composable
fun SlotReel(
    symbols: List<SlotSymbol>,
    spinning: Boolean,
    winningRows: Set<Int>,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val pitchPx = with(density) { (CellSize + CellGap).toPx() }
    val cycle = remember { SlotSymbol.entries.shuffled() }
    val periodPx = pitchPx * cycle.size

    val scroll = remember { Animatable(0f) }
    val settle = remember { Animatable(0f) } // 1 → 0: son semboller yukarıdan düşüp oturur
    var wasSpinning by remember { mutableStateOf(false) }

    LaunchedEffect(spinning) {
        if (spinning) {
            wasSpinning = true
            while (true) {
                scroll.snapTo(0f)
                scroll.animateTo(periodPx, tween(durationMillis = 520, easing = LinearEasing))
            }
        } else if (wasSpinning) {
            wasSpinning = false
            settle.snapTo(1f)
            settle.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
        }
    }

    Box(
        modifier = modifier
            .background(CasinoSurface, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp)
            .height(CellSize * 3 + CellGap * 2)
    ) {
        if (spinning) {
            // Akan şerit: iki tur sembol, graphicsLayer ile kaydırılır (recomposition yok), hafif bulanık alpha
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .wrapContentHeight(align = Alignment.Top, unbounded = true)
                    .graphicsLayer { translationY = scroll.value - periodPx; alpha = 0.78f },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(CellGap)
            ) {
                repeat(2) { cycle.forEach { s -> ReelCell(s, highlight = false) } }
                cycle.take(3).forEach { s -> ReelCell(s, highlight = false) }
            }
            // Üst/alt yumuşak solma → derinlik hissi
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        drawContent()
                        drawRect(Brush.verticalGradient(listOf(CasinoSurface, Color.Transparent, Color.Transparent, CasinoSurface)))
                    }
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer { translationY = -settle.value * pitchPx * 0.9f },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(CellGap)
            ) {
                symbols.forEachIndexed { row, s -> ReelCell(s, highlight = row in winningRows) }
            }
        }
    }
}

@Composable
private fun ReelCell(symbol: SlotSymbol, highlight: Boolean) {
    Box(
        modifier = Modifier
            .size(CellSize)
            .background(Color(0xFF1B231F), RoundedCornerShape(8.dp))
            .border(
                width = if (highlight) 2.dp else 1.dp,
                color = if (highlight) CasinoGold else CasinoGold.copy(alpha = 0.25f),
                shape = RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        SlotSymbolArt(symbol = symbol, size = 34.dp)
    }
}
