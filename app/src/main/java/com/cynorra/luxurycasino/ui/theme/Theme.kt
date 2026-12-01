package com.cynorra.luxurycasino.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CasinoGold,
    background = CasinoBackground,
    surface = CasinoSurface,
    onPrimary = CasinoBackground,
    onBackground = CardWhite,
    onSurface = CardWhite
)

@Composable
fun LuxuryCasinoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
