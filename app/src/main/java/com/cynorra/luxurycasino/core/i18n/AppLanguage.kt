package com.cynorra.luxurycasino.core.i18n

import android.content.Context
import androidx.annotation.StringRes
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
        L10n.onLanguageChanged()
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
    @Volatile
    private var appContext: Context? = null
    private val localizedCache = HashMap<String, Context>()

    /** Must be called once (MainActivity.onCreate) so engines/ViewModels can resolve string resources. */
    fun init(context: Context) {
        appContext = context.applicationContext
        onLanguageChanged()
    }

    /** Drops cached localized contexts after a runtime language switch. */
    fun onLanguageChanged() {
        synchronized(localizedCache) { localizedCache.clear() }
    }

    /**
     * Resolves a string resource in the active app language without needing a Compose/Activity context.
     * Returns an empty string in pure-JVM unit tests where no Context was registered.
     */
    fun str(@StringRes id: Int, vararg args: Any?): String {
        val base = appContext ?: return ""
        val code = if (isTurkish()) "tr" else "en"
        val ctx = synchronized(localizedCache) {
            localizedCache.getOrPut(code) {
                val cfg = Configuration(base.resources.configuration)
                cfg.setLocale(Locale(code))
                base.createConfigurationContext(cfg)
            }
        }
        val localeFor = ctx.resources.configuration.locales[0]
        val formatted = args.map { a -> if (a is Int || a is Long) java.text.NumberFormat.getIntegerInstance(localeFor).format(a) else a }
        return ctx.getString(id, *formatted.toTypedArray())
    }

    fun isTurkish(): Boolean = when (AppLocaleManager.currentLanguage()) {
        AppLanguage.TURKISH -> true
        AppLanguage.ENGLISH -> false
        AppLanguage.SYSTEM -> Locale.getDefault().language.equals("tr", ignoreCase = true)
    }

    /** Locale-aware grouped integer (50,000 / 50.000). */
    fun number(value: Number): String = java.text.NumberFormat.getIntegerInstance(Locale.getDefault()).format(value)

    /** Argument that is itself a string resource (resolved in the language active at display time). */
    class ResArg(@StringRes val id: Int)

    private const val REF_PREFIX = "res:"
    private const val SEP = '\u001F'

    /**
     * Language-independent token for persisted texts (e.g. transaction history). Store this instead of
     * the localized string, then call [resolve] at display time so a language switch re-translates old entries.
     */
    fun ref(@StringRes id: Int, vararg args: Any?): String {
        val res = appContext?.resources ?: return ""
        val encoded = args.joinToString("") { a ->
            SEP + when (a) {
                is ResArg -> "@" + res.getResourceEntryName(a.id)
                is Int, is Long -> "i:$a"
                else -> "s:$a"
            }
        }
        return REF_PREFIX + res.getResourceEntryName(id) + encoded
    }

    /** Resolves a [ref] token in the active language; legacy plain-text values are returned unchanged. */
    fun resolve(stored: String): String {
        if (!stored.startsWith(REF_PREFIX)) return stored
        val ctx = appContext ?: return stored
        val parts = stored.removePrefix(REF_PREFIX).split(SEP)
        val id = ctx.resources.getIdentifier(parts[0], "string", ctx.packageName)
        if (id == 0) return stored
        val args = parts.drop(1).map { a ->
            when {
                a.startsWith("@") -> str(ctx.resources.getIdentifier(a.substring(1), "string", ctx.packageName))
                a.startsWith("i:") -> a.substring(2).toLongOrNull() ?: 0L
                else -> a.removePrefix("s:")
            }
        }
        return str(id, *args.toTypedArray())
    }

    fun trEn(tr: String, en: String): String = if (isTurkish()) tr else en
}
