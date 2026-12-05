package com.cynorra.luxurycasino.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Typography
import com.cynorra.luxurycasino.R

/** Oyun hissi veren, okunaklı ekran fontu (Türkçe karakter destekli). */
val CasinoFontFamily = FontFamily(
    Font(R.font.rajdhani_semibold, FontWeight.Normal),
    Font(R.font.rajdhani_semibold, FontWeight.Medium),
    Font(R.font.rajdhani_semibold, FontWeight.SemiBold),
    Font(R.font.rajdhani_bold, FontWeight.Bold),
    Font(R.font.rajdhani_bold, FontWeight.ExtraBold),
    Font(R.font.rajdhani_bold, FontWeight.Black)
)

/** Rajdhani kondanse olduğundan küçük görünür; tüm sp değerleri bu oranla büyütülür. */
private const val FONT_BOOST = 1.14f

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
        val base = Typography()
        val typography = Typography(
            displayLarge = base.displayLarge.copy(fontFamily = CasinoFontFamily),
            displayMedium = base.displayMedium.copy(fontFamily = CasinoFontFamily),
            displaySmall = base.displaySmall.copy(fontFamily = CasinoFontFamily),
            headlineLarge = base.headlineLarge.copy(fontFamily = CasinoFontFamily),
            headlineMedium = base.headlineMedium.copy(fontFamily = CasinoFontFamily),
            headlineSmall = base.headlineSmall.copy(fontFamily = CasinoFontFamily),
            titleLarge = base.titleLarge.copy(fontFamily = CasinoFontFamily),
            titleMedium = base.titleMedium.copy(fontFamily = CasinoFontFamily),
            titleSmall = base.titleSmall.copy(fontFamily = CasinoFontFamily),
            bodyLarge = base.bodyLarge.copy(fontFamily = CasinoFontFamily),
            bodyMedium = base.bodyMedium.copy(fontFamily = CasinoFontFamily),
            bodySmall = base.bodySmall.copy(fontFamily = CasinoFontFamily),
            labelLarge = base.labelLarge.copy(fontFamily = CasinoFontFamily),
            labelMedium = base.labelMedium.copy(fontFamily = CasinoFontFamily),
            labelSmall = base.labelSmall.copy(fontFamily = CasinoFontFamily)
        )
        val d = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(d.density, d.fontScale * FONT_BOOST),
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = CasinoFontFamily)
        ) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = typography,
                content = content
            )
        }
    }
}
