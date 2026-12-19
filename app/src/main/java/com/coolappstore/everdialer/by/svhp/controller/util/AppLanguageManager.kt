package com.coolappstore.everdialer.by.svhp.controller.util

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.text.TextUtilsCompat
import androidx.core.view.ViewCompat
import java.util.Locale

enum class LanguageCategory(val title: String) {
    DEFAULT("Default"),
    SOUTH_ASIA("South Asia"),
    EAST_SOUTHEAST_ASIA("East & Southeast Asia"),
    MIDDLE_EAST("Middle East"),
    EUROPE_AMERICAS("Europe & Americas")
}

data class AppLanguage(
    val code: String,
    val title: String,
    val nativeTitle: String,
    val subtitle: String,
    val category: LanguageCategory,
    val countries: List<String> = emptyList()
)

object AppLanguageManager {

    const val COUNTRY_ALL = "All"

    val SUPPORTED_LANGUAGES = listOf(
        AppLanguage(
            code = PreferenceManager.LANGUAGE_SYSTEM,
            title = "System default",
            nativeTitle = "System default",
            subtitle = "Follow system language setting",
            category = LanguageCategory.DEFAULT,
            countries = emptyList()
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_ENGLISH,
            title = "English",
            nativeTitle = "English",
            subtitle = "Default · United States / International",
            category = LanguageCategory.DEFAULT,
            countries = listOf("United States", "United Kingdom", "India", "Canada", "Australia", "Singapore", "Pakistan")
        ),
        // ── South Asia ──────────────────────────────────────────────────────
        AppLanguage(
            code = PreferenceManager.LANGUAGE_HINDI,
            title = "Hindi",
            nativeTitle = "हिन्दी",
            subtitle = "India",
            category = LanguageCategory.SOUTH_ASIA,
            countries = listOf("India")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_BENGALI,
            title = "Bengali",
            nativeTitle = "বাংলা",
            subtitle = "Bangladesh / India",
            category = LanguageCategory.SOUTH_ASIA,
            countries = listOf("Bangladesh", "India")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_MARATHI,
            title = "Marathi",
            nativeTitle = "मराठी",
            subtitle = "India",
            category = LanguageCategory.SOUTH_ASIA,
            countries = listOf("India")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_TELUGU,
            title = "Telugu",
            nativeTitle = "తెలుగు",
            subtitle = "India",
            category = LanguageCategory.SOUTH_ASIA,
            countries = listOf("India")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_TAMIL,
            title = "Tamil",
            nativeTitle = "தமிழ்",
            subtitle = "India / Sri Lanka / Singapore / Malaysia",
            category = LanguageCategory.SOUTH_ASIA,
            countries = listOf("India", "Sri Lanka", "Singapore", "Malaysia")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_URDU,
            title = "Urdu",
            nativeTitle = "اردو",
            subtitle = "Pakistan / India",
            category = LanguageCategory.SOUTH_ASIA,
            countries = listOf("Pakistan", "India")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_KANNADA,
            title = "Kannada",
            nativeTitle = "ಕನ್ನಡ",
            subtitle = "India",
            category = LanguageCategory.SOUTH_ASIA,
            countries = listOf("India")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_MALAYALAM,
            title = "Malayalam",
            nativeTitle = "മലയാളം",
            subtitle = "India",
            category = LanguageCategory.SOUTH_ASIA,
            countries = listOf("India")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_ODIA,
            title = "Odia",
            nativeTitle = "ଓଡ଼ିଆ",
            subtitle = "India",
            category = LanguageCategory.SOUTH_ASIA,
            countries = listOf("India")
        ),
        // ── East & Southeast Asia ───────────────────────────────────────────
        AppLanguage(
            code = PreferenceManager.LANGUAGE_CHINESE,
            title = "Chinese",
            nativeTitle = "简体中文",
            subtitle = "China / Singapore",
            category = LanguageCategory.EAST_SOUTHEAST_ASIA,
            countries = listOf("China", "Singapore")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_JAPANESE,
            title = "Japanese",
            nativeTitle = "日本語",
            subtitle = "Japan",
            category = LanguageCategory.EAST_SOUTHEAST_ASIA,
            countries = listOf("Japan")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_KOREAN,
            title = "Korean",
            nativeTitle = "한국어",
            subtitle = "South Korea",
            category = LanguageCategory.EAST_SOUTHEAST_ASIA,
            countries = listOf("South Korea")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_THAI,
            title = "Thai",
            nativeTitle = "ไทย",
            subtitle = "Thailand",
            category = LanguageCategory.EAST_SOUTHEAST_ASIA,
            countries = listOf("Thailand")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_VIETNAMESE,
            title = "Vietnamese",
            nativeTitle = "Tiếng Việt",
            subtitle = "Vietnam",
            category = LanguageCategory.EAST_SOUTHEAST_ASIA,
            countries = listOf("Vietnam")
        ),
        // ── Middle East ─────────────────────────────────────────────────────
        AppLanguage(
            code = PreferenceManager.LANGUAGE_ARABIC,
            title = "Arabic",
            nativeTitle = "العربية",
            subtitle = "Middle East / North Africa",
            category = LanguageCategory.MIDDLE_EAST,
            countries = listOf("Saudi Arabia", "UAE", "Egypt", "Iraq")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_PERSIAN,
            title = "Persian",
            nativeTitle = "فارسی",
            subtitle = "Iran / Afghanistan / Tajikistan",
            category = LanguageCategory.MIDDLE_EAST,
            countries = listOf("Iran")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_TURKISH,
            title = "Turkish",
            nativeTitle = "Türkçe",
            subtitle = "Turkey",
            category = LanguageCategory.MIDDLE_EAST,
            countries = listOf("Turkey")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_KURDISH,
            title = "Kurdish",
            nativeTitle = "Kurdî",
            subtitle = "Kurdistan / Middle East",
            category = LanguageCategory.MIDDLE_EAST,
            countries = listOf("Kurdistan", "Iraq", "Turkey")
        ),
        // ── Europe & Americas ───────────────────────────────────────────────
        AppLanguage(
            code = PreferenceManager.LANGUAGE_SPANISH,
            title = "Spanish",
            nativeTitle = "Español",
            subtitle = "Spain / Latin America",
            category = LanguageCategory.EUROPE_AMERICAS,
            countries = listOf("Spain", "Mexico", "United States")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_PORTUGUESE,
            title = "Portuguese",
            nativeTitle = "Português",
            subtitle = "Brazil / Portugal",
            category = LanguageCategory.EUROPE_AMERICAS,
            countries = listOf("Brazil", "Portugal")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_FRENCH,
            title = "French",
            nativeTitle = "Français",
            subtitle = "France / Francophonie",
            category = LanguageCategory.EUROPE_AMERICAS,
            countries = listOf("France", "Canada", "Belgium", "Switzerland")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_GERMAN,
            title = "German",
            nativeTitle = "Deutsch",
            subtitle = "Germany / Austria / Switzerland",
            category = LanguageCategory.EUROPE_AMERICAS,
            countries = listOf("Germany", "Austria", "Switzerland")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_DUTCH,
            title = "Dutch",
            nativeTitle = "Nederlands",
            subtitle = "Netherlands / Belgium",
            category = LanguageCategory.EUROPE_AMERICAS,
            countries = listOf("Netherlands", "Belgium")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_ITALIAN,
            title = "Italian",
            nativeTitle = "Italiano",
            subtitle = "Italy / Switzerland",
            category = LanguageCategory.EUROPE_AMERICAS,
            countries = listOf("Italy", "Switzerland")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_POLISH,
            title = "Polish",
            nativeTitle = "Polski",
            subtitle = "Poland",
            category = LanguageCategory.EUROPE_AMERICAS,
            countries = listOf("Poland")
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_RUSSIAN,
            title = "Russian",
            nativeTitle = "Русский",
            subtitle = "Russia / Eastern Europe",
            category = LanguageCategory.EUROPE_AMERICAS,
            countries = listOf("Russia")
        )
    )

    val COUNTRY_FILTERS: List<String> by lazy {
        listOf(COUNTRY_ALL) + SUPPORTED_LANGUAGES
            .flatMap { it.countries }
            .distinct()
            .sorted()
    }

    fun formatDisplayName(lang: AppLanguage): String {
        return when (lang.code) {
            PreferenceManager.LANGUAGE_SYSTEM,
            PreferenceManager.LANGUAGE_ENGLISH -> lang.nativeTitle
            else -> "${lang.nativeTitle} (${lang.title})"
        }
    }

    fun languagesForCountry(country: String): List<AppLanguage> {
        if (country == COUNTRY_ALL) {
            return SUPPORTED_LANGUAGES.filter { it.category != LanguageCategory.DEFAULT }
        }
        return SUPPORTED_LANGUAGES.filter { country in it.countries }
    }

    fun getLanguageByCode(code: String): AppLanguage {
        return SUPPORTED_LANGUAGES.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: SUPPORTED_LANGUAGES.first { it.code == PreferenceManager.LANGUAGE_ENGLISH }
    }

    /**
     * Determines whether the given [langCode] requires Right-to-Left (RTL) layout.
     * When set to system default, checks the active system default locale.
     */
    fun isRtl(context: Context? = null, langCode: String): Boolean {
        return when (langCode.lowercase(Locale.ROOT)) {
            PreferenceManager.LANGUAGE_ARABIC,
            PreferenceManager.LANGUAGE_PERSIAN,
            PreferenceManager.LANGUAGE_URDU -> true
            PreferenceManager.LANGUAGE_SYSTEM -> {
                val locale = Locale.getDefault()
                TextUtilsCompat.getLayoutDirectionFromLocale(locale) == ViewCompat.LAYOUT_DIRECTION_RTL
            }
            else -> false
        }
    }

    /**
     * Builds a minimal [Configuration] containing only locale and layout-direction overrides for
     * [Activity.applyOverrideConfiguration]. Using an empty [Configuration] avoids freezing
     * orientation/screen-size fields across rotation changes (unlike `createConfigurationContext`).
     */
    fun buildLocaleOverrideConfiguration(langCode: String): Configuration? {
        if (langCode == PreferenceManager.LANGUAGE_SYSTEM || langCode.isBlank()) {
            return null
        }
        return try {
            val locale = Locale.forLanguageTag(langCode)
            Locale.setDefault(locale)
            Configuration().apply {
                setLocale(locale)
                setLayoutDirection(locale)
            }
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Wraps a non-Activity [Context] with the configuration for [langCode].
     */
    fun wrapContext(baseContext: Context, langCode: String): Context {
        if (langCode == PreferenceManager.LANGUAGE_SYSTEM || langCode.isBlank()) {
            return baseContext
        }
        return try {
            val locale = Locale.forLanguageTag(langCode)
            Locale.setDefault(locale)
            val config = Configuration(baseContext.resources.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            baseContext.createConfigurationContext(config)
        } catch (_: Throwable) {
            baseContext
        }
    }

    /**
     * Maps a system [Locale] (e.g. "hi-IN", "zh-Hans-CN", "pt-BR") to one of the
     * supported language codes in [SUPPORTED_LANGUAGES].
     */
    fun mapOsLocaleToSupportedCode(locale: Locale): String {
        val tag = locale.toLanguageTag()
        SUPPORTED_LANGUAGES.firstOrNull {
            it.code != PreferenceManager.LANGUAGE_SYSTEM && it.code.equals(tag, ignoreCase = true)
        }?.let { return it.code }

        val lang = locale.language.lowercase(Locale.ROOT)
        if (lang == "zh") return PreferenceManager.LANGUAGE_CHINESE
        SUPPORTED_LANGUAGES.firstOrNull {
            it.code != PreferenceManager.LANGUAGE_SYSTEM && it.code.equals(lang, ignoreCase = true)
        }?.let { return it.code }

        return PreferenceManager.LANGUAGE_SYSTEM
    }

    /**
     * Reads the per-app language configured in Android 13+ System Settings -> App Info.
     * Returns `null` on Android 12 and below where System App Info per-app language does not apply.
     */
    fun getSystemAppLocaleCode(context: Context): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        return try {
            val locales = context.getSystemService(LocaleManager::class.java)?.applicationLocales
                ?: return null
            if (locales.isEmpty) {
                PreferenceManager.LANGUAGE_SYSTEM
            } else {
                mapOsLocaleToSupportedCode(locales.get(0))
            }
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Synchronizes external changes made in Android System Settings -> App info -> Language
     * into [PreferenceManager] so OS selections are never overwritten by stale local prefs.
     * Returns `true` if the effective language changed.
     */
    fun syncWithSystemAppLocale(
        context: Context,
        prefs: PreferenceManager = PreferenceManager(context)
    ): Boolean {
        val osCode = getSystemAppLocaleCode(context) ?: return false
        val previousPref = prefs.getAppLanguage()
        val lastSynced = prefs.getString(PreferenceManager.KEY_LAST_SYNCED_SYSTEM_LOCALE, null)

        val nextCode: String? = when {
            lastSynced == null -> {
                if (osCode != PreferenceManager.LANGUAGE_SYSTEM) osCode else null
            }
            !osCode.equals(lastSynced, ignoreCase = true) -> osCode
            else -> null
        }

        if (nextCode != null) {
            prefs.setString(PreferenceManager.KEY_LAST_SYNCED_SYSTEM_LOCALE, osCode)
            if (!nextCode.equals(previousPref, ignoreCase = true)) {
                prefs.setAppLanguage(nextCode)
                return true
            }
        }
        return false
    }

    /**
     * Applies the desired app language across both Android OS level (Android 13+ LocaleManager
     * and AppCompatDelegate) and the current Activity/Context.
     */
    fun applyLocale(context: Context, langCode: String, recreateActivity: Boolean = true) {
        try {
            val prefs = PreferenceManager(context)
            AppStrings.currentLanguage = langCode
            if (langCode == PreferenceManager.LANGUAGE_SYSTEM) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    try {
                        context.getSystemService(LocaleManager::class.java)?.applicationLocales =
                            LocaleList.getEmptyLocaleList()
                    } catch (_: Throwable) {}
                }
            } else {
                val locale = Locale.forLanguageTag(langCode)
                Locale.setDefault(locale)
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langCode))
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    try {
                        context.getSystemService(LocaleManager::class.java)?.applicationLocales =
                            LocaleList.forLanguageTags(langCode)
                    } catch (_: Throwable) {}
                }
            }
            prefs.setString(PreferenceManager.KEY_LAST_SYNCED_SYSTEM_LOCALE, langCode)
        } catch (_: Throwable) {}

        if (recreateActivity && context is Activity) {
            try {
                context.recreate()
            } catch (_: Throwable) {}
        }
    }
}
