package com.cynorra.luxurycasino.ui.theme

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class CasinoThemeMode(val code: String) {
    GOLD_LUXURY("gold"),
    MONOCHROME_OBSIDIAN("mono"),
    EMERALD_GLASS("emerald");

    companion object {
        fun fromCode(code: String?): CasinoThemeMode =
            entries.firstOrNull { it.code == code } ?: GOLD_LUXURY
    }
}

@Immutable
data class CasinoPalette(
    val mode: CasinoThemeMode,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val particlePrimary: Color,
    val particleSecondary: Color,
    val primaryAccent: Color,
    val primaryAccentLight: Color,
    val onPrimaryAccent: Color,
    val modalBgTop: Color,
    val modalBgBottom: Color,
    val dockBgTop: Color,
    val dockBgBottom: Color,
    val heroAccent: Color
)

val GoldLuxuryPalette = CasinoPalette(
    mode = CasinoThemeMode.GOLD_LUXURY,
    bgTop = Color(0xFF040A0D),
    bgMid = Color(0xFF081415),
    bgBottom = Color(0xFF030709),
    orbPrimary = CasinoGold,
    orbSecondary = CasinoEmeraldGlow,
    particlePrimary = CasinoGoldLight,
    particleSecondary = CasinoEmeraldGlow,
    primaryAccent = Color(0xFFD8B056),
    primaryAccentLight = Color(0xFFEBD089),
    onPrimaryAccent = Color(0xFF0A0F10),
    modalBgTop = Color(0xFA142426),
    modalBgBottom = Color(0xFF070D0F),
    dockBgTop = Color(0xEE142124),
    dockBgBottom = Color(0xF50A1113),
    heroAccent = CasinoEmeraldGlow
)

/**
 * Inspired directly by cynorra/open-design/design-systems/luxury/DESIGN.md:
 * Pure #000000 obsidian surface + high-contrast #FAFAFA primary CTA + crisp #16A34A accents.
 */
val MonochromeObsidianPalette = CasinoPalette(
    mode = CasinoThemeMode.MONOCHROME_OBSIDIAN,
    bgTop = Color(0xFF000000),
    bgMid = Color(0xFF070709),
    bgBottom = Color(0xFF000000),
    orbPrimary = Color(0xFFFFFFFF),
    orbSecondary = Color(0xFF52525B),
    particlePrimary = Color(0xFFFAFAFA),
    particleSecondary = Color(0xFFA1A1AA),
    primaryAccent = Color(0xFFFAFAFA),
    primaryAccentLight = Color(0xFFFFFFFF),
    onPrimaryAccent = Color(0xFF000000),
    modalBgTop = Color(0xFA121214),
    modalBgBottom = Color(0xFF050506),
    dockBgTop = Color(0xF0111113),
    dockBgBottom = Color(0xF8060607),
    heroAccent = Color(0xFFE4E4E7)
)

val EmeraldGlassPalette = CasinoPalette(
    mode = CasinoThemeMode.EMERALD_GLASS,
    bgTop = Color(0xFF020D0A),
    bgMid = Color(0xFF052019),
    bgBottom = Color(0xFF020907),
    orbPrimary = Color(0xFF19B87E),
    orbSecondary = Color(0xFF0EA5E9),
    particlePrimary = Color(0xFF6EE7B7),
    particleSecondary = Color(0xFF34D399),
    primaryAccent = Color(0xFF10B981),
    primaryAccentLight = Color(0xFF34D399),
    onPrimaryAccent = Color(0xFF03150F),
    modalBgTop = Color(0xFA09241C),
    modalBgBottom = Color(0xFF04110D),
    dockBgTop = Color(0xEE08211A),
    dockBgBottom = Color(0xF504120E),
    heroAccent = Color(0xFF34D399)
)

val LocalCasinoPalette = staticCompositionLocalOf { GoldLuxuryPalette }

object CasinoThemeManager {
    private const val PREFS_NAME = "casino_theme_prefs"
    private const val KEY_THEME = "app_theme_mode"

    var currentMode by mutableStateOf(CasinoThemeMode.GOLD_LUXURY)
        private set

    fun init(context: Context) {
        val code = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME, CasinoThemeMode.GOLD_LUXURY.code)
        currentMode = CasinoThemeMode.fromCode(code)
    }

    fun setTheme(context: Context, mode: CasinoThemeMode) {
        currentMode = mode
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, mode.code)
            .apply()
    }

    fun paletteFor(mode: CasinoThemeMode): CasinoPalette = when (mode) {
        CasinoThemeMode.GOLD_LUXURY -> GoldLuxuryPalette
        CasinoThemeMode.MONOCHROME_OBSIDIAN -> MonochromeObsidianPalette
        CasinoThemeMode.EMERALD_GLASS -> EmeraldGlassPalette
    }
}
