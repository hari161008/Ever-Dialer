package com.coolappstore.everdialer.by.svhp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import org.koin.core.context.GlobalContext

/**
 * Dispatcher for contact insert/edit intents ([Intent.ACTION_INSERT], [Intent.ACTION_EDIT]).
 * Routes into [ContactsActivity] when "Open Contacts as separate app" is enabled so picking
 * Ever Dialer from the system chooser stays inside the standalone Contacts task instead of
 * switching to [MainActivity].
 */
class ContactIntentEntryActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = runCatching { GlobalContext.get().get<PreferenceManager>() }
            .getOrElse { PreferenceManager(this) }
        val useSeparateContacts = prefs.getBoolean(
            PreferenceManager.KEY_CONTACTS_SEPARATE_APP,
            PreferenceManager.DEFAULT_CONTACTS_SEPARATE_APP
        )
        val targetClass = if (useSeparateContacts) {
            ContactsActivity::class.java
        } else {
            MainActivity::class.java
        }
        val forwardIntent = Intent(intent ?: Intent()).apply {
            setClass(this@ContactIntentEntryActivity, targetClass)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(forwardIntent)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}
