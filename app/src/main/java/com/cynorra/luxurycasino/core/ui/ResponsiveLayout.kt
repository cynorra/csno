package com.cynorra.luxurycasino.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ScreenSizeClass {
    SMALL_PHONE, // < 360dp
    PHONE,       // 360dp..599dp
    TABLET       // >= 600dp
}

@Immutable
data class ResponsiveMetrics(
    val sizeClass: ScreenSizeClass,
    val screenWidthDp: Int,
    val screenHeightDp: Int,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val cardSpacing: Dp,
    val maxContentWidth: Dp,
    val dialogMaxWidth: Dp,
    val lobbyColumns: Int,
    val fontScale: Float
) {
    val isSmallPhone: Boolean get() = sizeClass == ScreenSizeClass.SMALL_PHONE
    val isTablet: Boolean get() = sizeClass == ScreenSizeClass.TABLET
}

@Composable
fun rememberResponsiveMetrics(): ResponsiveMetrics {
    val config = LocalConfiguration.current
    val widthDp = config.screenWidthDp
    val heightDp = config.screenHeightDp

    return remember(widthDp, heightDp) {
        when {
            widthDp < 360 -> ResponsiveMetrics(
                sizeClass = ScreenSizeClass.SMALL_PHONE,
                screenWidthDp = widthDp,
                screenHeightDp = heightDp,
                horizontalPadding = 12.dp,
                verticalPadding = 10.dp,
                cardSpacing = 10.dp,
                maxContentWidth = 520.dp,
                dialogMaxWidth = 340.dp,
                lobbyColumns = 1,
                fontScale = 0.90f
            )
            widthDp < 600 -> ResponsiveMetrics(
                sizeClass = ScreenSizeClass.PHONE,
                screenWidthDp = widthDp,
                screenHeightDp = heightDp,
                horizontalPadding = 18.dp,
                verticalPadding = 14.dp,
                cardSpacing = 12.dp,
                maxContentWidth = 560.dp,
                dialogMaxWidth = 420.dp,
                lobbyColumns = 1,
                fontScale = 1.0f
            )
            else -> ResponsiveMetrics(
                sizeClass = ScreenSizeClass.TABLET,
                screenWidthDp = widthDp,
                screenHeightDp = heightDp,
                horizontalPadding = 28.dp,
                verticalPadding = 20.dp,
                cardSpacing = 16.dp,
                maxContentWidth = 760.dp,
                dialogMaxWidth = 520.dp,
                lobbyColumns = 2,
                fontScale = 1.12f
            )
        }
    }
}

/**
 * Centers content cleanly on tablets & foldables while keeping full-width ergonomics on phones.
 */
@Composable
fun ResponsiveScreenContainer(
    modifier: Modifier = Modifier,
    metrics: ResponsiveMetrics = rememberResponsiveMetrics(),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = metrics.maxContentWidth),
            content = content
        )
    }
}
