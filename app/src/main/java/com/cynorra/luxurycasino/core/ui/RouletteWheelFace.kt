package com.cynorra.luxurycasino.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CasinoBackgroundDeep
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldDark
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoGreen
import kotlin.math.cos
import kotlin.math.sin

/** Gerçek Avrupa ruleti cep sırası (saat yönünde, 0 en üstte). */
val EuropeanWheelOrder = intArrayOf(
    0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10, 5, 24, 16, 33, 1,
    20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26
)
private val RedNumbers = setOf(1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36)
private const val PocketCount = 37
const val PocketStepDegrees = 360f / PocketCount

/** [number] kazandığında çarkın hangi açıyla (saat yönü) durması gerektiği: cep en üstte kalır. */
fun rouletteStopAngle(number: Int): Float {
    val idx = EuropeanWheelOrder.indexOf(number).coerceAtLeast(0)
    return (360f - idx * PocketStepDegrees) % 360f
}

/** Çizilmiş (resim/emoji değil) ruleti çarkı: 37 cep, altın çerçeve, merkez göbek. */
@Composable
fun RouletteWheelFace(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val c = center
        val r = size.minDimension / 2f
        val rimW = r * 0.07f
        val outer = r - rimW / 2f
        val pocketOuter = r - rimW
        val pocketInner = r * 0.62f

        // Gövde
        drawCircle(Brush.radialGradient(listOf(Color(0xFF3B2A12), Color(0xFF140D05)), center = c, radius = r), r, c)

        // Cepler (üstten başlayıp saat yönünde)
        for (i in 0 until PocketCount) {
            val n = EuropeanWheelOrder[i]
            val color = when {
                n == 0 -> CasinoGreen
                n in RedNumbers -> CardRed
                else -> Color(0xFF15181B)
            }
            val start = -90f + i * PocketStepDegrees - PocketStepDegrees / 2f
            val path = Path().apply {
                arcTo(androidx.compose.ui.geometry.Rect(c.x - pocketOuter, c.y - pocketOuter, c.x + pocketOuter, c.y + pocketOuter), start, PocketStepDegrees, true)
                arcTo(androidx.compose.ui.geometry.Rect(c.x - pocketInner, c.y - pocketInner, c.x + pocketInner, c.y + pocketInner), start + PocketStepDegrees, -PocketStepDegrees, false)
                close()
            }
            drawPath(path, color)
            drawPath(path, CasinoGold.copy(alpha = 0.55f), style = Stroke(width = r * 0.008f))
        }

        // İç halka + koni
        drawCircle(Brush.radialGradient(listOf(Color(0xFF2A1F0C), Color(0xFF0B0803)), center = c, radius = pocketInner), pocketInner, c)
        drawCircle(CasinoGold.copy(alpha = 0.6f), pocketInner, c, style = Stroke(width = r * 0.012f))
        drawCircle(CasinoGold.copy(alpha = 0.35f), r * 0.40f, c, style = Stroke(width = r * 0.008f))

        // Merkez göbek: dört kollu altın turnike
        rotate(45f, c) {
            for (k in 0 until 4) {
                rotate(k * 90f, c) {
                    drawLine(CasinoGoldLight, c, Offset(c.x, c.y - r * 0.34f), strokeWidth = r * 0.03f)
                    drawCircle(CasinoGoldLight, r * 0.035f, Offset(c.x, c.y - r * 0.34f))
                }
            }
        }
        drawCircle(Brush.linearGradient(listOf(CasinoGoldLight, CasinoGold, CasinoGoldDark)), r * 0.10f, c)

        // Dış altın çerçeve
        drawCircle(Brush.linearGradient(listOf(CasinoGoldLight, CasinoGold, CasinoGoldDark)), outer, c, style = Stroke(width = rimW))
    }
}
