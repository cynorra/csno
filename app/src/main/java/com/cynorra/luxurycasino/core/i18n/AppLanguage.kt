package com.cynorra.luxurycasino.core.i18n

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

enum class AppLanguage(val code: String) {
    SYSTEM("system"),
    TURKISH("tr"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

object AppLocaleManager {
    private const val PREFS_NAME = "casino_locale_prefs"
    private const val KEY_LANGUAGE = "app_language"

    @Volatile
    private var cachedLanguage: AppLanguage = AppLanguage.SYSTEM

    fun currentLanguage(): AppLanguage = cachedLanguage

    fun getSavedLanguage(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lang = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.SYSTEM.code))
        cachedLanguage = lang
        return lang
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        cachedLanguage = language
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language.code)
            .apply()
        applyDefaultLocale(language)
    }

    fun wrapContext(base: Context): Context {
        val lang = getSavedLanguage(base)
        val targetLocale = resolveLocale(lang, base)
        Locale.setDefault(targetLocale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(targetLocale)
        return base.createConfigurationContext(config)
    }

    private fun applyDefaultLocale(lang: AppLanguage) {
        val locale = when (lang) {
            AppLanguage.TURKISH -> Locale("tr", "TR")
            AppLanguage.ENGLISH -> Locale("en", "US")
            AppLanguage.SYSTEM -> Locale.getDefault()
        }
        Locale.setDefault(locale)
    }

    private fun resolveLocale(lang: AppLanguage, context: Context): Locale {
        return when (lang) {
            AppLanguage.TURKISH -> Locale("tr", "TR")
            AppLanguage.ENGLISH -> Locale("en", "US")
            AppLanguage.SYSTEM -> {
                val sysLocale = context.resources.configuration.locales[0]
                if (sysLocale.language.equals("tr", ignoreCase = true)) {
                    Locale("tr", "TR")
                } else {
                    Locale("en", "US")
                }
            }
        }
    }
}

/**
 * Pure-JVM safe bilingual text selector for game engines, models, and ViewModels.
 * Automatically follows the active app/device Locale without requiring Android Context.
 */
object L10n {
    fun isTurkish(): Boolean = when (AppLocaleManager.currentLanguage()) {
        AppLanguage.TURKISH -> true
        AppLanguage.ENGLISH -> false
        AppLanguage.SYSTEM -> Locale.getDefault().language.equals("tr", ignoreCase = true)
    }

    fun trEn(tr: String, en: String): String = if (isTurkish()) tr else en
}
