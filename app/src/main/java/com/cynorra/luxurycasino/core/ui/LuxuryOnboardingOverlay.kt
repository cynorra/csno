package com.cynorra.luxurycasino.core.ui

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.ui.theme.CasinoAmber
import com.cynorra.luxurycasino.ui.theme.CasinoBackgroundDeep
import com.cynorra.luxurycasino.ui.theme.CasinoCrimson
import com.cynorra.luxurycasino.ui.theme.CasinoEmeraldGlow
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import kotlinx.coroutines.launch

private data class OnboardingPage(
    @StringRes val badgeRes: Int,
    val icon: CasinoIcon,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val accent: Color
)

private val onboardingPages = listOf(
    OnboardingPage(
        badgeRes = R.string.onboarding_page1_badge,
        icon = CasinoIcon.SPADE,
        titleRes = R.string.onboarding_page1_title,
        subtitleRes = R.string.onboarding_page1_sub,
        accent = CasinoEmeraldGlow
    ),
    OnboardingPage(
        badgeRes = R.string.onboarding_page2_badge,
        icon = CasinoIcon.WHEEL,
        titleRes = R.string.onboarding_page2_title,
        subtitleRes = R.string.onboarding_page2_sub,
        accent = CasinoAmber
    ),
    OnboardingPage(
        badgeRes = R.string.onboarding_page3_badge,
        icon = CasinoIcon.GEM,
        titleRes = R.string.onboarding_page3_title,
        subtitleRes = R.string.onboarding_page3_sub,
        accent = CasinoCrimson
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LuxuryOnboardingOverlay(
    onFinish: () -> Unit
) {
    val metrics = rememberResponsiveMetrics()
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()

    val infinite = rememberInfiniteTransition(label = "onboarding_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblem_pulse"
    )

    LuxuryAmbientBackground(modifier = Modifier.fillMaxSize()) {
        ResponsiveScreenContainer(metrics = metrics) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.horizontalPadding, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.lobby_title),
                        color = CasinoGold,
                        fontSize = (13f * metrics.fontScale).sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    Box(
                        modifier = Modifier
                            .bouncyClickable(onClick = onFinish)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.btn_skip),
                            color = CasinoMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIndex ->
                    val page = onboardingPages[pageIndex]
                    val emblemSize = if (metrics.isSmallPhone) 110.dp else 136.dp
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(emblemSize)
                                .graphicsLayer {
                                    scaleX = pulse
                                    scaleY = pulse
                                }
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            page.accent.copy(alpha = 0.32f),
                                            CasinoGold.copy(alpha = 0.12f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .border(
                                    width = 1.5.dp,
                                    brush = Brush.linearGradient(
                                        listOf(CasinoGoldLight, page.accent, CasinoGold)
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            GoldGlyph(icon = page.icon, size = if (metrics.isSmallPhone) 48.dp else 60.dp)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(page.accent.copy(alpha = 0.16f))
                                .border(1.dp, page.accent.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .padding(horizontal = 14.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = stringResource(page.badgeRes),
                                color = CasinoGoldLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.4.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = stringResource(page.titleRes),
                            color = Color.White,
                            fontSize = (26f * metrics.fontScale).sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stringResource(page.subtitleRes),
                            color = CasinoMuted,
                            fontSize = (14f * metrics.fontScale).sp,
                            lineHeight = (22f * metrics.fontScale).sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(onboardingPages.size) { index ->
                        val selected = pagerState.currentPage == index
                        val width by animateDpAsState(
                            targetValue = if (selected) 28.dp else 8.dp,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "dot_width"
                        )
                        val color by animateColorAsState(
                            targetValue = if (selected) CasinoGold else Color.White.copy(alpha = 0.25f),
                            label = "dot_color"
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                val isLast = pagerState.currentPage == onboardingPages.lastIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .bouncyClickable {
                            if (isLast) {
                                onFinish()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(CasinoGold, CasinoGoldLight, CasinoGold)
                            )
                        )
                        .goldShimmer(durationMillis = 2200, alpha = 0.35f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(if (isLast) R.string.btn_enter_lounge else R.string.btn_continue),
                        color = CasinoBackgroundDeep,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                }
            }
        }
    }
}
