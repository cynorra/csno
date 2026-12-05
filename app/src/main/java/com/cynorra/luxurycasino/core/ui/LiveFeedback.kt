package com.cynorra.luxurycasino.core.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.i18n.L10n
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldDark
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import kotlinx.coroutines.delay

/**
 * Durum mesajı: metin değiştikçe yumuşakça kayarak/solarak yer değiştirir, kazançta altın gradyan ve
 * kısa bir "pop" alır. Sürekli hareket yok → göz yormaz.
 */
@Composable
fun LiveMessage(
    text: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    fontSize: TextUnit = 14.sp
) {
    AnimatedContent(
        targetState = text to highlight,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = {
            (slideInVertically(tween(260)) { it / 2 } + fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = tween(260))) togetherWith
                (slideOutVertically(tween(160)) { -it / 2 } + fadeOut(tween(140)))
        },
        label = "live_message"
    ) { (msg, hot) ->
        val pop = remember(msg) { Animatable(if (hot) 0.86f else 1f) }
        LaunchedEffect(msg) {
            if (hot) pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = msg,
                modifier = Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value },
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = Color.White,
                style = if (hot) TextStyle(
                    brush = Brush.horizontalGradient(listOf(CasinoGoldLight, CasinoGold, CasinoGoldLight)),
                    fontSize = fontSize, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center
                ) else TextStyle(color = Color.White, fontSize = fontSize, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            )
        }
    }
}

/**
 * Kazanç pop-up'ı: ortada beliren kısa süreli kart, tutar sayarak artar, ~2.4 sn sonra kendiliğinden kapanır.
 * Dokunmayı engellemez (oyun akışı kesilmez).
 */
@Composable
fun WinPopup(
    active: Boolean,
    amount: Int,
    modifier: Modifier = Modifier,
    jackpot: Boolean = false
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(active, amount) {
        if (active && amount > 0) {
            visible = true
            delay(2400)
            visible = false
        } else {
            visible = false
        }
    }
    val shown by animateIntAsState(
        targetValue = if (visible) amount else 0,
        animationSpec = tween(900),
        label = "win_count"
    )

    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.7f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)),
            exit = fadeOut(tween(260)) + scaleOut(targetScale = 0.92f, animationSpec = tween(260))
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(listOf(Color(0xE61B1608), Color(0xE60B0903))),
                        RoundedCornerShape(24.dp)
                    )
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(CasinoGoldLight, CasinoGold, CasinoGoldDark)),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 30.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                GoldGlyph(icon = if (jackpot) CasinoIcon.GEM else CasinoIcon.TROPHY, size = if (jackpot) 40.dp else 32.dp)
                Text(
                    text = stringResource(if (jackpot) R.string.popup_jackpot_title else R.string.popup_win_title),
                    color = CasinoGoldLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "+" + L10n.number(shown),
                    fontSize = if (jackpot) 34.sp else 28.sp,
                    fontWeight = FontWeight.Black,
                    style = TextStyle(
                        brush = Brush.verticalGradient(listOf(CasinoGoldLight, CasinoGold)),
                        fontSize = if (jackpot) 34.sp else 28.sp,
                        fontWeight = FontWeight.Black
                    )
                )
                Text(
                    text = stringResource(R.string.coins_suffix),
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.alpha(0.9f).padding(top = 0.dp)
                )
            }
        }
    }
}
