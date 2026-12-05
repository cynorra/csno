package com.cynorra.luxurycasino.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.shadow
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
import com.cynorra.luxurycasino.ui.theme.CasinoBackgroundDeep
import com.cynorra.luxurycasino.ui.theme.CasinoEmeraldGlow
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldDark
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.LocalCasinoPalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class GoldMote(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val radius: Float,
    val alpha: Float,
    val isEmerald: Boolean
)

/**
 * 2027+ Ambient Luxury Velvet & Floating Gold Dust Background:
 * Deep obsidian-emerald radial spotlight, breathing aurora orbs, and drifting bokeh gold motes.
 */
@Composable
fun LuxuryAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalCasinoPalette.current
    val infinite = rememberInfiniteTransition(label = "ambient_aurora")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mote_drift"
    )

    val motes = remember {
        List(26) { i ->
            val seed = (i * 37 + 13) % 100
            GoldMote(
                xFrac = ((i * 29 + 7) % 96 + 2) / 100f,
                yOffset = (seed % 100) / 100f,
                speed = 0.55f + (i % 5) * 0.18f,
                radius = 1.8f + (i % 4) * 1.15f,
                alpha = 0.16f + (i % 4) * 0.08f,
                isEmerald = i % 5 == 0
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.bgTop,
                        palette.bgMid,
                        palette.bgBottom
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val goldCenter = Offset(
                x = w * (0.84f + 0.08f * cos(phase)),
                y = h * (0.11f + 0.04f * sin(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.20f),
                        palette.orbPrimary.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = goldCenter,
                    radius = w * 0.80f
                ),
                radius = w * 0.80f,
                center = goldCenter
            )

            val emeraldCenter = Offset(
                x = w * (0.12f + 0.09f * sin(phase * 0.8f)),
                y = h * (0.48f + 0.06f * cos(phase * 0.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbSecondary.copy(alpha = 0.18f),
                        palette.orbSecondary.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = emeraldCenter,
                    radius = w * 0.88f
                ),
                radius = w * 0.88f,
                center = emeraldCenter
            )

            val bottomCenter = Offset(
                x = w * (0.60f + 0.12f * cos(phase * 1.1f)),
                y = h * 0.90f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.primaryAccentLight.copy(alpha = 0.13f),
                        Color.Transparent
                    ),
                    center = bottomCenter,
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = bottomCenter
            )

            motes.forEach { m ->
                val progress = (m.yOffset - drift * m.speed + 2f) % 1f
                val sway = sin((phase + m.yOffset * 6.28f).toDouble()).toFloat() * 14f
                val cx = w * m.xFrac + sway
                val cy = h * progress
                val twinkle = 0.55f + 0.45f * sin((phase * 2f + m.xFrac * 12f).toDouble()).toFloat()
                val baseColor = if (m.isEmerald) palette.particleSecondary else palette.particlePrimary
                val a = (m.alpha * twinkle).coerceIn(0.04f, 0.50f)
                drawCircle(
                    color = baseColor.copy(alpha = a * 0.35f),
                    radius = m.radius * 2.8f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = baseColor.copy(alpha = a),
                    radius = m.radius,
                    center = Offset(cx, cy)
                )
            }
        }

        content()
    }
}

/**
 * Staggered spring entrance animation for cards & list items.
 */
@Composable
fun LuxuryStaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index * 55L).coerceAtMost(350L))
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "stagger_alpha"
    )
    val offsetY by animateDpAsState(
        targetValue = if (visible) 0.dp else 22.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "stagger_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.95f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "stagger_scale"
    )

    Box(
        modifier = modifier
            .offset(y = offsetY)
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
            }
    ) {
        content()
    }
}

/**
 * Spring-physics tactile bounce click modifier (120fps native Compose Spring).
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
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
 * Diagonal metallic champagne-gold shimmer sweep.
 */
fun Modifier.goldShimmer(
    enabled: Boolean = true,
    durationMillis: Int = 2500,
    alpha: Float = 0.24f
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
                Color.White.copy(alpha = alpha * 0.85f),
                CasinoGold.copy(alpha = alpha * 0.6f),
                Color.Transparent
            ),
            start = Offset(startX - width * 0.32f, 0f),
            end = Offset(startX + width * 0.32f, height)
        )
        drawRect(brush = brush)
    }
}

/**
 * Luminous frosted glassmorphic luxury card with rich directional accent glow,
 * top specular glass reflection, and spring-physics press.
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
        .shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = accentColor.copy(alpha = 0.35f),
            spotColor = accentColor.copy(alpha = 0.45f)
        )
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.20f),
                    Color(0xE8101C20),
                    Color(0xF20A1215),
                    accentColor.copy(alpha = 0.10f)
                )
            )
        )
        .goldShimmer(enabled = shimmer, alpha = 0.20f)
        .border(
            width = 1.25.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.85f),
                    Color.White.copy(alpha = 0.22f),
                    accentColor.copy(alpha = 0.30f)
                )
            ),
            shape = shape
        )

    Box(modifier = baseModifier) {
        // Subtle top glass specular reflection edge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.42f),
                            accentColor.copy(alpha = 0.65f),
                            Color.Transparent
                        )
                    )
                )
        )
        content()
    }
}

/**
 * Clean, modern 2027 luxury primary CTA button with crisp champagne-gold fill,
 * subtle top rim highlight, and spring-physics press (zero muddy gradients or text washout).
 */
@Composable
fun LuxuryMetallicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shimmer: Boolean = false,
    height: Dp = 48.dp,
    cornerRadius: Dp = 14.dp
) {
    val palette = LocalCasinoPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .bouncyClickable(enabled = enabled, pressedScale = 0.97f, onClick = onClick)
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.primaryAccentLight,
                            palette.primaryAccent
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF232D30), Color(0xFF1A2225)))
                }
            )
            .goldShimmer(enabled = enabled && shimmer, durationMillis = 2800, alpha = 0.14f)
            .border(
                width = 1.dp,
                color = if (enabled) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) palette.onPrimaryAccent else Color(0xFF6B787B),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
            maxLines = 1
        )
    }
}

/**
 * Sleek frosted-glass secondary button for dismiss/cancel/secondary actions.
 */
@Composable
fun LuxurySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    accentColor: Color = CasinoGold
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .bouncyClickable(enabled = enabled, pressedScale = 0.97f, onClick = onClick)
            .clip(shape)
            .background(Color(0xCC121E21))
            .border(
                width = 1.dp,
                color = if (enabled) accentColor.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) Color.White.copy(alpha = 0.92f) else Color(0xFF6B787B),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp,
            maxLines = 1
        )
    }
}

/**
 * Smooth rolling integer counter for coins/balance.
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
        String.format(java.util.Locale.getDefault(), "%,d", animatedValue)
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
 * Spring-animated Luxury Popup Surface with radial obsidian-emerald velvet depth,
 * luminous gold rim, and top specular spotlight beam.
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
            initialScale = 0.84f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(animationSpec = tween(220))
    ) {
        val palette = LocalCasinoPalette.current
        val effectiveAccent = if (accentColor == CasinoGold) palette.primaryAccent else accentColor
        val metrics = rememberResponsiveMetrics()
        val shape = RoundedCornerShape(26.dp)
        Box(
            modifier = modifier
                .widthIn(max = metrics.dialogMaxWidth)
                .shadow(
                    elevation = 24.dp,
                    shape = shape,
                    ambientColor = effectiveAccent.copy(alpha = 0.35f),
                    spotColor = effectiveAccent.copy(alpha = 0.5f)
                )
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.modalBgTop,
                            palette.modalBgBottom
                        )
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            palette.primaryAccentLight.copy(alpha = 0.90f),
                            effectiveAccent.copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.16f),
                            effectiveAccent.copy(alpha = 0.50f)
                        )
                    ),
                    shape = shape
                )
        ) {
            // Top ambient light beam
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                accentColor.copy(alpha = 0.9f),
                                Color.White.copy(alpha = 0.85f),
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
 * Native GPU-accelerated Bankroll Sparkline Chart.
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
            .background(Color(0xBB071012))
            .border(1.dp, lineColor.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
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
                    String.format(java.util.Locale.getDefault(), "%,d", maxVal)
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
                        lineColor.copy(alpha = 0.36f),
                        CasinoEmeraldGlow.copy(alpha = 0.10f),
                        Color.Transparent
                    )
                )
            )

            drawPath(
                path = linePath,
                color = lineColor.copy(alpha = 0.28f),
                style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(CasinoEmeraldGlow, lineColor, CasinoGoldLight)),
                style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            val last = points.last()
            drawCircle(color = CasinoGoldLight.copy(alpha = 0.35f), radius = 10f, center = last)
            drawCircle(color = Color.White, radius = 4.5f, center = last)
        }
    }
}
