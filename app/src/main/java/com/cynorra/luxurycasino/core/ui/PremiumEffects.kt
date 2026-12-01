package com.cynorra.luxurycasino.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.ui.theme.CasinoBackground
import com.cynorra.luxurycasino.ui.theme.CasinoBackgroundDeep
import com.cynorra.luxurycasino.ui.theme.CasinoEmeraldGlow
import com.cynorra.luxurycasino.ui.theme.CasinoGlassSurface
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldDark
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 2027+ Ambient Luxury Aurora Background:
 * Living, slow-breathing emerald & champagne-gold radial mesh orbs over deep obsidian velvet.
 */
@Composable
fun LuxuryAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "ambient_aurora")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CasinoBackgroundDeep, CasinoBackground, Color(0xFF071311))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top-right champagne gold orb
            val goldCenter = Offset(
                x = w * (0.82f + 0.08f * cos(phase)),
                y = h * (0.14f + 0.05f * sin(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CasinoGold.copy(alpha = 0.16f),
                        CasinoGoldDark.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = goldCenter,
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = goldCenter
            )

            // Mid-left emerald aurora orb
            val emeraldCenter = Offset(
                x = w * (0.15f + 0.09f * sin(phase * 0.8f)),
                y = h * (0.52f + 0.06f * cos(phase * 0.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CasinoEmeraldGlow.copy(alpha = 0.14f),
                        Color(0xFF0A3A2A).copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = emeraldCenter,
                    radius = w * 0.82f
                ),
                radius = w * 0.82f,
                center = emeraldCenter
            )

            // Bottom champagne glow
            val bottomCenter = Offset(
                x = w * (0.55f + 0.1f * cos(phase * 1.2f)),
                y = h * 0.92f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CasinoGoldLight.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = bottomCenter,
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = bottomCenter
            )
        }

        content()
    }
}

/**
 * Spring-physics tactile bounce click modifier (120fps native Compose Spring).
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    onClick: () -> Unit
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncy_scale"
    )
    val interactionSource = remember { MutableInteractionSource() }

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            while (true) {
                awaitPointerEventScope {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * Diagonal metallic champagne-gold shimmer sweep (Shimmer / Cult UI style).
 */
fun Modifier.goldShimmer(
    enabled: Boolean = true,
    durationMillis: Int = 2600,
    alpha: Float = 0.22f
): Modifier = composed {
    if (!enabled) return@composed this
    val transition = rememberInfiniteTransition(label = "gold_shimmer")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_progress"
    )

    this.drawWithContent {
        drawContent()
        val width = size.width
        val height = size.height
        val startX = width * progress
        val brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                CasinoGoldLight.copy(alpha = alpha),
                Color.White.copy(alpha = alpha * 0.8f),
                CasinoGold.copy(alpha = alpha * 0.6f),
                Color.Transparent
            ),
            start = Offset(startX - width * 0.35f, 0f),
            end = Offset(startX + width * 0.35f, height)
        )
        drawRect(brush = brush)
    }
}

/**
 * Frosted glassmorphic luxury card with directional specular gold border.
 */
@Composable
fun LuxuryGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    accentColor: Color = CasinoGold,
    shimmer: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .let { if (onClick != null) it.bouncyClickable(onClick = onClick) else it }
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    CasinoGlassSurface,
                    accentColor.copy(alpha = 0.08f),
                    Color(0xE60B1214)
                )
            )
        )
        .goldShimmer(enabled = shimmer, alpha = 0.16f)
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.65f),
                    Color.White.copy(alpha = 0.14f),
                    accentColor.copy(alpha = 0.25f)
                )
            ),
            shape = shape
        )

    Box(modifier = baseModifier, content = content)
}

/**
 * Smooth rolling integer counter for coins/balance with subtle gold glow.
 */
@Composable
fun AnimatedCoinCounter(
    amount: Int,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    fontSize: TextUnit = 32.sp,
    fontWeight: FontWeight = FontWeight.Black,
    suffix: String = ""
) {
    val animatedValue by animateIntAsState(
        targetValue = amount,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "coin_counter"
    )
    val formatted = remember(animatedValue) {
        String.format("%,d", animatedValue).replace(',', '.')
    }

    Text(
        text = if (suffix.isNotEmpty()) "$formatted $suffix" else formatted,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        modifier = modifier
    )
}

/**
 * Spring-animated Luxury Popup Surface with top gold specular highlight bar.
 */
@Composable
fun LuxuryModalSurface(
    modifier: Modifier = Modifier,
    accentColor: Color = CasinoGold,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            initialScale = 0.88f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(animationSpec = tween(220))
    ) {
        val metrics = rememberResponsiveMetrics()
        val shape = RoundedCornerShape(24.dp)
        Box(
            modifier = modifier
                .widthIn(max = metrics.dialogMaxWidth)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xF5131E21),
                            Color(0xFA0B1114)
                        )
                    )
                )
                .border(
                    width = 1.25.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.85f),
                            Color.White.copy(alpha = 0.18f),
                            accentColor.copy(alpha = 0.35f)
                        )
                    ),
                    shape = shape
                )
        ) {
            // Subtle top specular highlight bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                accentColor.copy(alpha = 0.9f),
                                Color.White.copy(alpha = 0.7f),
                                accentColor.copy(alpha = 0.9f),
                                Color.Transparent
                            )
                        )
                    )
            )
            content()
        }
    }
}

/**
 * Native GPU-accelerated Bankroll Sparkline Chart (inspired by MPAndroidChart / WilliamChart).
 * Visualizes balance progression with a glowing champagne-gold curve and emerald/gold area fill.
 */
@Composable
fun BankrollSparklineChart(
    balances: List<Int>,
    modifier: Modifier = Modifier,
    lineColor: Color = CasinoGold
) {
    if (balances.size < 2) return

    val minVal = remember(balances) { balances.minOrNull() ?: 0 }
    val maxVal = remember(balances) { balances.maxOrNull() ?: 1 }
    val span = remember(minVal, maxVal) { (maxVal - minVal).coerceAtLeast(1) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xAA091012))
            .border(1.dp, lineColor.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.chart_bankroll_title),
                color = CasinoMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = stringResource(
                    R.string.chart_peak_format,
                    String.format("%,d", maxVal).replace(',', '.')
                ),
                color = CasinoGoldLight,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
        ) {
            val w = size.width
            val h = size.height
            val padY = 10f
            val usableH = (h - padY * 2f).coerceAtLeast(1f)
            val stepX = w / (balances.size - 1).coerceAtLeast(1)

            val points = balances.mapIndexed { i, v ->
                val norm = (v - minVal).toFloat() / span.toFloat()
                Offset(
                    x = i * stepX,
                    y = h - padY - (norm * usableH)
                )
            }

            // Subtle horizontal grid lines
            for (g in 0..2) {
                val gy = padY + (usableH * g / 2f)
                drawLine(
                    color = Color.White.copy(alpha = 0.06f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1f
                )
            }

            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, h)
                lineTo(points.first().x, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.34f),
                        CasinoEmeraldGlow.copy(alpha = 0.08f),
                        Color.Transparent
                    )
                )
            )

            // Outer glow stroke
            drawPath(
                path = linePath,
                color = lineColor.copy(alpha = 0.25f),
                style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Crisp metallic stroke
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(CasinoEmeraldGlow, lineColor, CasinoGoldLight)),
                style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Latest balance glowing dot
            val last = points.last()
            drawCircle(color = CasinoGoldLight.copy(alpha = 0.3f), radius = 10f, center = last)
            drawCircle(color = Color.White, radius = 4.5f, center = last)
        }
    }
}
