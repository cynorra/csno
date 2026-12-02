package com.cynorra.luxurycasino.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Composable
fun LuxuryCasinoTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        CasinoThemeManager.init(context.applicationContext)
    }

    val palette = CasinoThemeManager.paletteFor(CasinoThemeManager.currentMode)
    val colorScheme = darkColorScheme(
        primary = palette.primaryAccent,
        onPrimary = palette.onPrimaryAccent,
        secondary = CasinoGreen,
        background = palette.bgTop,
        surface = palette.modalBgTop,
        surfaceVariant = CasinoSurfaceVariant,
        onBackground = Color.White,
        onSurface = Color.White
    )

    CompositionLocalProvider(LocalCasinoPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
