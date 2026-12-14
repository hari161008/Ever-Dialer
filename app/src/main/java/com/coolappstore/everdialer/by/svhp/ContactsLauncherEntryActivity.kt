package com.coolappstore.everdialer.by.svhp

import android.app.Activity
import android.os.Bundle
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager

/**
 * Trampoline entry point for all Contacts App Drawer aliases so tapping the Contacts icon
 * routes either into [ContactsActivity] (separate task/Recents entry) or [MainActivity]
 * depending on [PreferenceManager.KEY_CONTACTS_SEPARATE_APP].
 */
class ContactsLauncherEntryActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dispatchAppDrawerLaunch(
            entryActivity = this,
            separatePrefKey = PreferenceManager.KEY_CONTACTS_SEPARATE_APP,
            defaultSeparate = PreferenceManager.DEFAULT_CONTACTS_SEPARATE_APP,
            standaloneClass = ContactsActivity::class.java,
            sectionExtraValue = MainActivity.SECTION_CONTACTS
        )
    }
}
