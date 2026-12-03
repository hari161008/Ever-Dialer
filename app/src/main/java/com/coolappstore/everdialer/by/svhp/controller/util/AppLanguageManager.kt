package com.coolappstore.everdialer.by.svhp.controller.util

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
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
            code = PreferenceManager.LANGUAGE_SYSTEM,
            title = "System default",
            nativeTitle = "System default",
            subtitle = "Follow system language setting"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_ENGLISH,
            title = "English",
            nativeTitle = "English",
            subtitle = "United States / International"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_ARABIC,
            title = "Arabic",
            nativeTitle = "العربية",
            subtitle = "Middle East / North Africa"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_FARSI,
            title = "Farsi",
            nativeTitle = "فارسی",
            subtitle = "Iran"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_HINDI,
            title = "Hindi",
            nativeTitle = "हिन्दी",
            subtitle = "India"
        ),
        AppLanguage(
            code = PreferenceManager.LANGUAGE_TAMIL,
            title = "Tamil",
            nativeTitle = "தமிழ்",
            subtitle = "India / Sri Lanka / Singapore / Malaysia"
        )
    )

    fun getLanguageByCode(code: String): AppLanguage {
        return SUPPORTED_LANGUAGES.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: SUPPORTED_LANGUAGES.first()
    }

    fun resolveLocale(langCode: String): Locale {
        if (langCode == PreferenceManager.LANGUAGE_SYSTEM || langCode.isBlank()) {
            return try {
                val sysLocales = Resources.getSystem().configuration.locales
                if (!sysLocales.isEmpty) sysLocales[0] else Locale.getDefault()
            } catch (_: Throwable) {
                Locale.getDefault()
            }
        }
        return try {
            Locale.forLanguageTag(langCode)
        } catch (_: Throwable) {
            Locale.getDefault()
        }
    }

    fun localizedResources(context: Context, langCode: String): Resources {
        val locale = resolveLocale(langCode)
        return try {
            val config = Configuration(context.resources.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            context.createConfigurationContext(config).resources
        } catch (_: Throwable) {
            context.resources
        }
    }

    /**
     * Determines whether the given [langCode] requires Right-to-Left (RTL) layout.
     * When set to system default, checks the active system default locale.
     */
    fun isRtl(context: Context? = null, langCode: String): Boolean {
        return when (langCode.lowercase(Locale.ROOT)) {
            PreferenceManager.LANGUAGE_ARABIC -> true
            PreferenceManager.LANGUAGE_FARSI -> true
            PreferenceManager.LANGUAGE_SYSTEM -> {
                val locale = resolveLocale(langCode)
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
        AppStrings.currentLanguage = langCode
        val locale = resolveLocale(langCode)
        try {
            Locale.setDefault(locale)
        } catch (_: Throwable) {}
        if (langCode == PreferenceManager.LANGUAGE_SYSTEM || langCode.isBlank()) {
            return baseContext
        }
        return try {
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
        AppStrings.currentLanguage = langCode
        val locale = resolveLocale(langCode)
        try {
            Locale.setDefault(locale)
        } catch (_: Throwable) {}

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
