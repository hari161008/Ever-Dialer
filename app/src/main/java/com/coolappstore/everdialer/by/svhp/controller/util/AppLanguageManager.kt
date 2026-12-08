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

data class AppLanguage(
    val code: String,
    val title: String,
    val nativeTitle: String,
    val subtitle: String
)

object AppLanguageManager {

    val SUPPORTED_LANGUAGES = listOf(
        AppLanguage(
            code = PreferenceManager.LANGUAGE_ENGLISH,
            title = "English",
            nativeTitle = "English",
            subtitle = "Default · United States / International"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_SYSTEM,
            title = "System default",
            nativeTitle = "System default",
            subtitle = "Follow system language setting"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_ARABIC,
            title = "Arabic",
            nativeTitle = "العربية",
            subtitle = "Middle East / North Africa"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_BENGALI,
            title = "Bengali",
            nativeTitle = "বাংলা",
            subtitle = "Bangladesh / India"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_CHINESE,
            title = "Chinese",
            nativeTitle = "简体中文",
            subtitle = "China / Singapore"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_DUTCH,
            title = "Dutch",
            nativeTitle = "Nederlands",
            subtitle = "Netherlands / Belgium"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_FRENCH,
            title = "French",
            nativeTitle = "Français",
            subtitle = "France / Francophonie"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_GERMAN,
            title = "German",
            nativeTitle = "Deutsch",
            subtitle = "Germany / Austria / Switzerland"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_HINDI,
            title = "Hindi",
            nativeTitle = "हिन्दी",
            subtitle = "India"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_ITALIAN,
            title = "Italian",
            nativeTitle = "Italiano",
            subtitle = "Italy / Switzerland"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_JAPANESE,
            title = "Japanese",
            nativeTitle = "日本語",
            subtitle = "Japan"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_KANNADA,
            title = "Kannada",
            nativeTitle = "ಕನ್ನಡ",
            subtitle = "India"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_KOREAN,
            title = "Korean",
            nativeTitle = "한국어",
            subtitle = "South Korea"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_KURDISH,
            title = "Kurdish",
            nativeTitle = "Kurdî",
            subtitle = "Kurdistan / Middle East"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_MALAYALAM,
            title = "Malayalam",
            nativeTitle = "മലയാളം",
            subtitle = "India"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_MARATHI,
            title = "Marathi",
            nativeTitle = "मराठी",
            subtitle = "India"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_ODIA,
            title = "Odia",
            nativeTitle = "ଓଡ଼ିଆ",
            subtitle = "India"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_PORTUGUESE,
            title = "Portuguese",
            nativeTitle = "Português",
            subtitle = "Brazil / Portugal"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_RUSSIAN,
            title = "Russian",
            nativeTitle = "Русский",
            subtitle = "Russia / Eastern Europe"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_SPANISH,
            title = "Spanish",
            nativeTitle = "Español",
            subtitle = "Spain / Latin America"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_TAMIL,
            title = "Tamil",
            nativeTitle = "தமிழ்",
            subtitle = "India / Sri Lanka / Singapore / Malaysia"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_TELUGU,
            title = "Telugu",
            nativeTitle = "తెలుగు",
            subtitle = "India"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_THAI,
            title = "Thai",
            nativeTitle = "ไทย",
            subtitle = "Thailand"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_TURKISH,
            title = "Turkish",
            nativeTitle = "Türkçe",
            subtitle = "Turkey"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_URDU,
            title = "Urdu",
            nativeTitle = "اردو",
            subtitle = "Pakistan / India"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_VIETNAMESE,
            title = "Vietnamese",
            nativeTitle = "Tiếng Việt",
            subtitle = "Vietnam"
        )
    )

    fun getLanguageByCode(code: String): AppLanguage {
        return SUPPORTED_LANGUAGES.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: SUPPORTED_LANGUAGES.first()
    }

    /**
     * Determines whether the given [langCode] requires Right-to-Left (RTL) layout.
     * When set to system default, checks the active system default locale.
     */
    fun isRtl(context: Context? = null, langCode: String): Boolean {
        return when (langCode.lowercase(Locale.ROOT)) {
            PreferenceManager.LANGUAGE_ARABIC,
            PreferenceManager.LANGUAGE_URDU -> true
            PreferenceManager.LANGUAGE_SYSTEM -> {
                val locale = Locale.getDefault()
                TextUtilsCompat.getLayoutDirectionFromLocale(locale) == ViewCompat.LAYOUT_DIRECTION_RTL
            }
            else -> false
        }
    }

    /**
     * Wraps a base [Context] with the configuration for [langCode].
     * Useful in [Activity.attachBaseContext].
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
     * Applies the desired app language across both Android OS level (Android 13+ LocaleManager
     * and AppCompatDelegate) and the current Activity/Context.
     */
    fun applyLocale(context: Context, langCode: String, recreateActivity: Boolean = true) {
        try {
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
        } catch (_: Throwable) {}

        if (recreateActivity && context is Activity) {
            try {
                context.recreate()
            } catch (_: Throwable) {}
        }
    }
}
