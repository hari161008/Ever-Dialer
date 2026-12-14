package com.coolappstore.everdialer.by.svhp

import androidx.compose.runtime.compositionLocalOf

/**
 * Identifies whether the current Activity window is running as the unified Ever Dialer app
 * ([NONE]) or as a standalone task/window for SMS ([SMS]) or Contacts ([CONTACTS]).
 */
enum class StandaloneAppMode {
    NONE,
    SMS,
    CONTACTS
}

val LocalStandaloneAppMode = compositionLocalOf { StandaloneAppMode.NONE }
