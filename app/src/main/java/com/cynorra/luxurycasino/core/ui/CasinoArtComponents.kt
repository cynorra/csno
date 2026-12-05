package com.cynorra.luxurycasino.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cynorra.luxurycasino.ui.theme.CardBlack
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CardWhite
import com.cynorra.luxurycasino.ui.theme.CasinoAmber
import com.cynorra.luxurycasino.ui.theme.CasinoBackgroundDeep
import com.cynorra.luxurycasino.ui.theme.CasinoCrimson
import com.cynorra.luxurycasino.ui.theme.CasinoEmeraldGlow
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldDark
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoRoyalBlue
import com.cynorra.luxurycasino.ui.theme.CasinoViolet
import com.cynorra.luxurycasino.ui.theme.LocalCasinoPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CasinoArtType {
    BLACKJACK,
    ROULETTE,
    POKER,
    SLOTS,
    SOLITAIRE
}

/**
 * Bespoke minimalist vector artwork for each casino game card (replaces raw system emojis).
 */
@Composable
fun GameCardArtwork(
    type: CasinoArtType,
    modifier: Modifier = Modifier.size(64.dp)
) {
    when (type) {
        CasinoArtType.BLACKJACK -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cardW = size.width * 0.46f
                    val cardH = size.height * 0.66f
                    // Back tilted gold-trimmed card
                    rotate(degrees = -14f, pivot = Offset(size.width * 0.42f, size.height * 0.56f)) {
                        drawRoundRect(
                            brush = Brush.linearGradient(listOf(Color(0xFF143C2E), Color(0xFF0A2018))),
                            topLeft = Offset(size.width * 0.16f, size.height * 0.16f),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = CasinoGold.copy(alpha = 0.7f),
                            topLeft = Offset(size.width * 0.16f, size.height * 0.16f),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = Stroke(width = 2.5f)
                        )
                    }
                    // Front ivory Ace card
                    rotate(degrees = 10f, pivot = Offset(size.width * 0.58f, size.height * 0.52f)) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color.White, CardWhite)),
                            topLeft = Offset(size.width * 0.36f, size.height * 0.14f),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = CasinoGoldLight,
                            topLeft = Offset(size.width * 0.36f, size.height * 0.14f),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = Stroke(width = 2.5f)
                        )
                    }
                }
                Column(
                    modifier = Modifier.padding(start = 12.dp, top = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "A", color = CardBlack, fontSize = 14.sp, fontWeight = FontWeight.Black, lineHeight = 16.sp)
                    TintedGlyph(icon = CasinoIcon.SPADE, tint = CardBlack, size = 17.dp)
                }
            }
        }

        CasinoArtType.ROULETTE -> {
            Canvas(modifier = modifier) {
                val r = size.minDimension * 0.44f
                val c = center
                // Outer mahogany & gold rim
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF3E1818), Color(0xFF1B0A0A))),
                    radius = r,
                    center = c
                )
                drawCircle(
                    brush = Brush.sweepGradient(listOf(CasinoGold, CasinoGoldLight, CasinoGoldDark, CasinoGold)),
                    radius = r,
                    center = c,
                    style = Stroke(width = 5f)
                )
                // 12 precision red/black/green pockets
                val pocketR = r * 0.78f
                for (i in 0 until 12) {
                    val col = when {
                        i == 0 -> CasinoEmeraldGlow
                        i % 2 == 0 -> CasinoCrimson
                        else -> Color(0xFF1A1E22)
                    }
                    drawArc(
                        color = col,
                        startAngle = i * 30f,
                        sweepAngle = 30f,
                        useCenter = true,
                        topLeft = Offset(c.x - pocketR, c.y - pocketR),
                        size = Size(pocketR * 2, pocketR * 2)
                    )
                }
                // Inner golden turret & spokes
                drawCircle(color = Color(0xFF14181C), radius = r * 0.42f, center = c)
                drawCircle(color = CasinoGoldLight, radius = r * 0.42f, center = c, style = Stroke(2.5f))
                for (k in 0 until 4) {
                    val ang = k * (PI / 2.0) + PI / 4.0
                    drawLine(
                        color = CasinoGoldLight,
                        start = Offset(c.x - (r * 0.34f * cos(ang)).toFloat(), c.y - (r * 0.34f * sin(ang)).toFloat()),
                        end = Offset(c.x + (r * 0.34f * cos(ang)).toFloat(), c.y + (r * 0.34f * sin(ang)).toFloat()),
                        strokeWidth = 3f
                    )
                }
                drawCircle(color = CasinoGoldLight, radius = r * 0.14f, center = c)
                // Ivory roulette ball
                drawCircle(color = Color.White, radius = 4.5f, center = Offset(c.x + r * 0.58f, c.y - r * 0.25f))
            }
        }

        CasinoArtType.POKER -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cardW = size.width * 0.45f
                    val cardH = size.height * 0.65f
                    rotate(-12f, pivot = Offset(size.width * 0.38f, size.height * 0.55f)) {
                        drawRoundRect(
                            color = CardWhite,
                            topLeft = Offset(size.width * 0.15f, size.height * 0.16f),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = CasinoRoyalBlue,
                            topLeft = Offset(size.width * 0.15f, size.height * 0.16f),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = Stroke(2.5f)
                        )
                    }
                    rotate(12f, pivot = Offset(size.width * 0.62f, size.height * 0.55f)) {
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(size.width * 0.40f, size.height * 0.16f),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = CasinoGoldLight,
                            topLeft = Offset(size.width * 0.40f, size.height * 0.16f),
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = Stroke(2.5f)
                        )
                    }
                }
                Column(
                    modifier = Modifier.padding(start = 14.dp, top = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "K", color = CardRed, fontSize = 14.sp, fontWeight = FontWeight.Black, lineHeight = 16.sp)
                    TintedGlyph(icon = CasinoIcon.DIAMOND_SUIT, tint = CardRed, size = 17.dp)
                }
            }
        }

        CasinoArtType.SLOTS -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF3A2408), Color(0xFF1A1004))
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(CasinoGoldLight, CasinoAmber, CasinoGoldDark)),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "777",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    style = androidx.compose.ui.text.TextStyle(brush = GoldBrush)
                )
            }
        }

        CasinoArtType.SOLITAIRE -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cardW = size.width * 0.44f
                    val cardH = size.height * 0.60f
                    val offsets = listOf(
                        Offset(size.width * 0.14f, size.height * 0.12f) to CasinoViolet.copy(alpha = 0.45f),
                        Offset(size.width * 0.28f, size.height * 0.20f) to CasinoViolet.copy(alpha = 0.72f),
                        Offset(size.width * 0.42f, size.height * 0.28f) to CardWhite
                    )
                    offsets.forEach { (pt, fill) ->
                        drawRoundRect(
                            color = fill,
                            topLeft = pt,
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(9f, 9f)
                        )
                        drawRoundRect(
                            color = CasinoGoldLight.copy(alpha = 0.85f),
                            topLeft = pt,
                            size = Size(cardW, cardH),
                            cornerRadius = CornerRadius(9f, 9f),
                            style = Stroke(2f)
                        )
                    }
                }
                Column(
                    modifier = Modifier.padding(start = 16.dp, top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Q", color = CardRed, fontSize = 12.sp, fontWeight = FontWeight.Black, lineHeight = 14.sp)
                    TintedGlyph(icon = CasinoIcon.HEART, tint = CardRed, size = 15.dp)
                }
            }
        }
    }
}

/**
 * Rich radial spotlight casino felt table with mahogany & gold rail border.
 */
@Composable
fun LuxuryTableFelt(
    modifier: Modifier = Modifier,
    feltCenterColor: Color = Color(0xFF106849),
    feltEdgeColor: Color = Color(0xFF062C1E),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = Color.Black,
                spotColor = CasinoGold.copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(
                Brush.radialGradient(
                    colors = listOf(feltCenterColor, feltEdgeColor, Color(0xFF041C13))
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        CasinoGoldLight.copy(alpha = 0.85f),
                        CasinoGoldDark.copy(alpha = 0.55f),
                        CasinoGold.copy(alpha = 0.75f)
                    )
                ),
                shape = shape
            )
    ) {
        // Subtle inner rail hairline
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .border(
                    width = 0.8.dp,
                    color = CasinoGoldLight.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(20.dp)
                )
        )
        content()
    }
}

data class DockActionItem(
    val icon: ImageVector,
    val label: String,
    val badgeDot: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Ergonomic Floating Frosted-Glass Bottom Navigation Dock (thumb-friendly 2027+ UX).
 */
@Composable
fun LuxuryBottomDock(
    items: List<DockActionItem>,
    modifier: Modifier = Modifier
) {
    val palette = LocalCasinoPalette.current
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = Color.Black,
                spotColor = palette.primaryAccent.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.dockBgTop, palette.dockBgBottom)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        palette.primaryAccent.copy(alpha = 0.35f),
                        palette.primaryAccentLight.copy(alpha = 0.65f),
                        palette.primaryAccent.copy(alpha = 0.35f)
                    )
                ),
                shape = shape
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .bouncyClickable(onClick = item.onClick)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (item.badgeDot) CasinoGoldLight else Color.White.copy(alpha = 0.82f),
                            modifier = Modifier.size(22.dp)
                        )
                        if (item.badgeDot) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(CasinoEmeraldGlow)
                                    .border(1.dp, CasinoBackgroundDeep, CircleShape)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        color = if (item.badgeDot) CasinoGoldLight else CasinoMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
