package com.cynorra.luxurycasino.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cynorra.luxurycasino.games.blackjack.Suit
import com.cynorra.luxurycasino.games.slot.SlotSymbol
import com.cynorra.luxurycasino.ui.theme.CardBlack
import com.cynorra.luxurycasino.ui.theme.CardRed
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldDark
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight

/**
 * Premium, tutarlı vektör ikon seti: emoji / unicode glif kullanılmaz.
 * Her ikon tek bir [ImageVector]'dır ve altın gradyanıyla boyanır.
 */
enum class CasinoIcon {
    SPADE, HEART, DIAMOND_SUIT, CLUB,
    CARDS, DICE, WHEEL, COIN, COINS, VAULT, BANK,
    GEM, CROWN, TROPHY, MEDAL, STAR, GIFT, VIDEO, SETTINGS, REPLAY, BELL;

    val vector: ImageVector
        get() = when (this) {
            SPADE -> SpadeVector
            HEART -> HeartVector
            DIAMOND_SUIT -> DiamondSuitVector
            CLUB -> ClubVector
            CARDS -> Icons.Rounded.Style
            DICE -> Icons.Rounded.Casino
            WHEEL -> Icons.Rounded.Album
            COIN -> Icons.Rounded.Paid
            COINS -> Icons.Rounded.Payments
            VAULT -> Icons.Rounded.Savings
            BANK -> Icons.Rounded.AccountBalance
            GEM -> Icons.Rounded.Diamond
            CROWN -> Icons.Rounded.WorkspacePremium
            TROPHY -> Icons.Rounded.EmojiEvents
            MEDAL -> Icons.Rounded.MilitaryTech
            STAR -> Icons.Rounded.Stars
            GIFT -> Icons.Rounded.CardGiftcard
            VIDEO -> Icons.Rounded.SmartDisplay
            SETTINGS -> Icons.Rounded.Settings
            REPLAY -> Icons.Rounded.Replay
            BELL -> Icons.Rounded.Notifications
        }
}

fun Suit.toCasinoIcon(): CasinoIcon = when (this) {
    Suit.HEARTS -> CasinoIcon.HEART
    Suit.DIAMONDS -> CasinoIcon.DIAMOND_SUIT
    Suit.CLUBS -> CasinoIcon.CLUB
    Suit.SPADES -> CasinoIcon.SPADE
}

// ---------------------------------------------------------------------------------------------
// Özel çizim iskambil takımı vektörleri (24x24 viewport)
// ---------------------------------------------------------------------------------------------

private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcToRelative(r, r, 0f, true, true, 2 * r, 0f)
    arcToRelative(r, r, 0f, true, true, -2 * r, 0f)
    close()
}

private fun suitVector(name: String, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) { block() }
    }.build()

val HeartVector: ImageVector = suitVector("Heart") {
    moveTo(12f, 21.2f)
    curveTo(11.6f, 20.9f, 3f, 14.4f, 3f, 8.6f)
    curveTo(3f, 5.6f, 5.2f, 3.5f, 7.9f, 3.5f)
    curveTo(9.6f, 3.5f, 11.1f, 4.4f, 12f, 5.8f)
    curveTo(12.9f, 4.4f, 14.4f, 3.5f, 16.1f, 3.5f)
    curveTo(18.8f, 3.5f, 21f, 5.6f, 21f, 8.6f)
    curveTo(21f, 14.4f, 12.4f, 20.9f, 12f, 21.2f)
    close()
}

val DiamondSuitVector: ImageVector = suitVector("DiamondSuit") {
    moveTo(12f, 2.2f)
    curveTo(13.2f, 4.6f, 18.6f, 9.6f, 20.4f, 12f)
    curveTo(18.6f, 14.4f, 13.2f, 19.4f, 12f, 21.8f)
    curveTo(10.8f, 19.4f, 5.4f, 14.4f, 3.6f, 12f)
    curveTo(5.4f, 9.6f, 10.8f, 4.6f, 12f, 2.2f)
    close()
}

val SpadeVector: ImageVector = suitVector("Spade") {
    moveTo(12f, 2f)
    curveTo(12.6f, 4.6f, 20f, 8.6f, 20f, 13.4f)
    curveTo(20f, 16f, 18f, 17.8f, 15.7f, 17.8f)
    curveTo(14.5f, 17.8f, 13.5f, 17.3f, 12.8f, 16.5f)
    curveTo(12.9f, 18.8f, 13.7f, 20.3f, 15.6f, 21.6f)
    lineTo(15.6f, 22f)
    lineTo(8.4f, 22f)
    lineTo(8.4f, 21.6f)
    curveTo(10.3f, 20.3f, 11.1f, 18.8f, 11.2f, 16.5f)
    curveTo(10.5f, 17.3f, 9.5f, 17.8f, 8.3f, 17.8f)
    curveTo(6f, 17.8f, 4f, 16f, 4f, 13.4f)
    curveTo(4f, 8.6f, 11.4f, 4.6f, 12f, 2f)
    close()
}

val ClubVector: ImageVector = suitVector("Club") {
    circle(12f, 7.2f, 4.3f)
    circle(6.9f, 14.2f, 4.3f)
    circle(17.1f, 14.2f, 4.3f)
    moveTo(12f, 11f)
    curveTo(12.1f, 16.2f, 11.6f, 19.6f, 9f, 22f)
    lineTo(15f, 22f)
    curveTo(12.4f, 19.6f, 11.9f, 16.2f, 12f, 11f)
    close()
}

// ---------------------------------------------------------------------------------------------
// Bileşenler
// ---------------------------------------------------------------------------------------------

val GoldBrush: Brush = Brush.linearGradient(listOf(CasinoGoldLight, CasinoGold, CasinoGoldDark))

/** Altın gradyan dolgulu ikon (emoji yerine). */
@Composable
fun GoldGlyph(
    icon: CasinoIcon,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    brush: Brush = GoldBrush
) {
    Icon(
        imageVector = icon.vector,
        contentDescription = null,
        tint = Color.Unspecified,
        modifier = modifier
            .size(size)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithCache {
                onDrawWithContent {
                    drawContent()
                    drawRect(brush = brush, blendMode = BlendMode.SrcIn)
                }
            }
    )
}

/** Tek renkli ikon (kart takımları vb.). */
@Composable
fun TintedGlyph(
    icon: CasinoIcon,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Icon(imageVector = icon.vector, contentDescription = null, tint = tint, modifier = modifier.size(size))
}

/** Cam efektli madalyon içinde altın ikon: rozet / kategori / ödül ikonları. */
@Composable
fun IconMedallion(
    icon: CasinoIcon,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    accent: Color = CasinoGold,
    iconBrush: Brush = GoldBrush
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(listOf(accent.copy(alpha = 0.28f), accent.copy(alpha = 0.06f)))
            )
            .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        GoldGlyph(icon = icon, size = size * 0.56f, brush = iconBrush)
    }
}

fun suitColor(suit: Suit): Color =
    if (suit == Suit.HEARTS || suit == Suit.DIAMONDS) CardRed else CardBlack

/** Slot makarası sembolü: emoji yerine çizilmiş vektör sanat. */
@Composable
fun SlotSymbolArt(symbol: SlotSymbol, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    when (symbol) {
        SlotSymbol.DIAMOND -> GoldGlyph(
            icon = CasinoIcon.GEM, modifier = modifier, size = size,
            brush = Brush.linearGradient(listOf(Color(0xFFB8F4FF), Color(0xFF38BDF8), Color(0xFF0E7490)))
        )
        SlotSymbol.BELL -> GoldGlyph(icon = CasinoIcon.BELL, modifier = modifier, size = size)
        SlotSymbol.SEVEN -> Text(
            text = "7",
            modifier = modifier,
            fontSize = (size.value * 0.95f).sp,
            fontWeight = FontWeight.Black,
            style = androidx.compose.ui.text.TextStyle(brush = Brush.verticalGradient(listOf(Color(0xFFFF6B6B), CardRed, Color(0xFF7F1D1D))))
        )
        SlotSymbol.BAR -> Box(
            modifier = modifier
                .size(width = size, height = size * 0.56f)
                .background(Brush.verticalGradient(listOf(CasinoGoldLight, CasinoGoldDark)), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("BAR", color = Color(0xFF1B1405), fontSize = (size.value * 0.30f).sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        }
        SlotSymbol.CHERRY -> FruitCanvas(modifier, size) { s ->
            val r = s.width * 0.19f
            drawLine(Color(0xFF3F8F3F), Offset(s.width * 0.3f, s.height * 0.62f), Offset(s.width * 0.55f, s.height * 0.16f), strokeWidth = s.width * 0.05f, cap = StrokeCap.Round)
            drawLine(Color(0xFF3F8F3F), Offset(s.width * 0.7f, s.height * 0.66f), Offset(s.width * 0.55f, s.height * 0.16f), strokeWidth = s.width * 0.05f, cap = StrokeCap.Round)
            for (c in listOf(Offset(s.width * 0.3f, s.height * 0.7f), Offset(s.width * 0.7f, s.height * 0.74f))) {
                drawCircle(Brush.radialGradient(listOf(Color(0xFFFF6B6B), CardRed, Color(0xFF7F1D1D)), center = c - Offset(r * 0.3f, r * 0.3f), radius = r * 1.6f), r, c)
            }
        }
        SlotSymbol.LEMON -> FruitCanvas(modifier, size) { s ->
            drawOval(Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFACC15), Color(0xFFCA8A04))), Offset(s.width * 0.1f, s.height * 0.24f), Size(s.width * 0.8f, s.height * 0.52f))
        }
        SlotSymbol.ORANGE -> FruitCanvas(modifier, size) { s ->
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFB566), Color(0xFFF97316), Color(0xFFC2410C))), s.width * 0.36f, center = Offset(s.width / 2, s.height * 0.54f))
            drawOval(Color(0xFF3F8F3F), Offset(s.width * 0.46f, s.height * 0.1f), Size(s.width * 0.24f, s.height * 0.14f))
        }
        SlotSymbol.PLUM -> FruitCanvas(modifier, size) { s ->
            drawCircle(Brush.radialGradient(listOf(Color(0xFFC4B5FD), Color(0xFF7C3AED), Color(0xFF3B0764))), s.width * 0.34f, center = Offset(s.width / 2, s.height * 0.56f))
            drawOval(Color(0xFF3F8F3F), Offset(s.width * 0.48f, s.height * 0.12f), Size(s.width * 0.22f, s.height * 0.13f))
        }
    }
}

@Composable
private fun FruitCanvas(
    modifier: Modifier,
    size: Dp,
    draw: androidx.compose.ui.graphics.drawscope.DrawScope.(Size) -> Unit
) {
    Canvas(modifier = modifier.size(size)) { draw(this.size) }
}

/** Kart yüzü içeriği: değer + vektör takım ikonu (metin glifi yok). */
@Composable
fun CardFaceContent(rank: String, suit: Suit, modifier: Modifier = Modifier, rankSize: Float = 17f) {
    val color = suitColor(suit)
    androidx.compose.foundation.layout.Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy((-1).dp)
    ) {
        Text(text = rank, color = color, fontSize = rankSize.sp, fontWeight = FontWeight.ExtraBold, lineHeight = (rankSize + 2).sp)
        TintedGlyph(icon = suit.toCasinoIcon(), tint = color, size = (rankSize * 1.05f).dp)
    }
}
