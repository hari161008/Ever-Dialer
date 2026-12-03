package com.supernova.networkswitch.util

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.core.text.TextUtilsCompat
import androidx.core.view.ViewCompat
import com.topjohnwu.superuser.Shell
import java.util.Locale

object Utils {
    fun isRootGranted(): Boolean {
        Shell.getShell()
        return Shell.isAppGrantedRoot() == true
    }

    fun getAppLanguage(context: Context): String {
        return try {
            context.getSharedPreferences("rivo_prefs", Context.MODE_PRIVATE)
                .getString("app_language", "system") ?: "system"
        } catch (_: Throwable) {
            "system"
        }
    }

    fun resolveLocale(langCode: String): Locale {
        if (langCode == "system" || langCode.isBlank()) {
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

    fun isRtl(langCode: String): Boolean {
        return when (langCode.lowercase(Locale.ROOT)) {
            "ar", "fa" -> true
            "system" -> TextUtilsCompat.getLayoutDirectionFromLocale(resolveLocale(langCode)) == ViewCompat.LAYOUT_DIRECTION_RTL
            else -> false
        }
    }

    fun localizedResources(context: Context, langCode: String = getAppLanguage(context)): Resources {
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

    fun wrapContext(baseContext: Context): Context {
        val langCode = getAppLanguage(baseContext)
        val locale = resolveLocale(langCode)
        try {
            Locale.setDefault(locale)
        } catch (_: Throwable) {}
        if (langCode == "system" || langCode.isBlank()) {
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
}
