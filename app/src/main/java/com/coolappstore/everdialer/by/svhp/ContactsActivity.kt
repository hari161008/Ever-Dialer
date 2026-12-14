package com.coolappstore.everdialer.by.svhp

/**
 * Standalone Activity task for Ever Contacts with its own Android Recents entry,
 * hidden bottom navigation bar, and Contacts-only search filtering.
 */
class ContactsActivity : MainActivity() {
    override val standaloneMode: StandaloneAppMode
        get() = StandaloneAppMode.CONTACTS
}
