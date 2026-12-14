package com.coolappstore.everdialer.by.svhp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import org.koin.core.context.GlobalContext

internal fun dispatchAppDrawerLaunch(
    entryActivity: Activity,
    separatePrefKey: String,
    defaultSeparate: Boolean,
    standaloneClass: Class<out MainActivity>,
    sectionExtraValue: String
) {
    val prefs = runCatching { GlobalContext.get().get<PreferenceManager>() }
        .getOrElse { PreferenceManager(entryActivity) }
    val useSeparateTask = prefs.getBoolean(separatePrefKey, defaultSeparate)
    val targetClass = if (useSeparateTask) standaloneClass else MainActivity::class.java
    val targetIntent = Intent(entryActivity, targetClass).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        putExtra(MainActivity.EXTRA_LAUNCH_ALIAS_SECTION, sectionExtraValue)
    }
    entryActivity.startActivity(targetIntent)
    entryActivity.finish()
    @Suppress("DEPRECATION")
    entryActivity.overridePendingTransition(0, 0)
}

/**
 * Trampoline entry point for all SMS App Drawer aliases so tapping the SMS icon
 * routes either into [SmsActivity] (separate task/Recents entry) or [MainActivity]
 * depending on [PreferenceManager.KEY_SMS_SEPARATE_APP].
 */
class SmsLauncherEntryActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dispatchAppDrawerLaunch(
            entryActivity = this,
            separatePrefKey = PreferenceManager.KEY_SMS_SEPARATE_APP,
            defaultSeparate = PreferenceManager.DEFAULT_SMS_SEPARATE_APP,
            standaloneClass = SmsActivity::class.java,
            sectionExtraValue = MainActivity.SECTION_SMS
        )
    }
}
