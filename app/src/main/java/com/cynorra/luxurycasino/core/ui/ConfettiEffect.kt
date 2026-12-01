package com.cynorra.luxurycasino.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import java.security.SecureRandom

private data class ConfettiParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var width: Float,
    var height: Float,
    var alpha: Float,
    val color: Color,
    var rotation: Float,
    var vRotation: Float
)

@Composable
fun ConfettiCelebration(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    particleCount: Int = 45
) {
    if (!isActive) return

    val random = remember { SecureRandom() }
    val colors = listOf(CasinoGold, CasinoGoldLight, CardRed, Color.White)

    var particles by remember(isActive) {
        mutableStateOf(
            List(particleCount) {
                ConfettiParticle(
                    x = random.nextFloat() * 1000f,
                    y = -random.nextFloat() * 200f,
                    vx = (random.nextFloat() - 0.5f) * 6f,
                    vy = random.nextFloat() * 8f + 5f,
                    width = random.nextFloat() * 10f + 8f,
                    height = random.nextFloat() * 14f + 8f,
                    alpha = 1f,
                    color = colors[random.nextInt(colors.size)],
                    rotation = random.nextFloat() * 360f,
                    vRotation = (random.nextFloat() - 0.5f) * 12f
                )
            }
        )
    }

    LaunchedEffect(isActive) {
        while (isActive) {
            withFrameNanos {
                particles = particles.mapNotNull { p ->
                    p.x += p.vx
                    p.y += p.vy
                    p.rotation += p.vRotation
                    p.alpha -= 0.007f

                    if (p.alpha > 0f) p else null
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { p ->
            drawRect(
                color = p.color.copy(alpha = p.alpha.coerceIn(0f, 1f)),
                topLeft = Offset(p.x.coerceIn(0f, size.width), p.y),
                size = Size(p.width, p.height)
            )
        }
    }
}
