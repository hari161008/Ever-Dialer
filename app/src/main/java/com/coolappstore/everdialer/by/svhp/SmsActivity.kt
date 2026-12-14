package com.coolappstore.everdialer.by.svhp

/**
 * Standalone Activity task for Ever SMS with its own Android Recents entry,
 * hidden bottom navigation bar, and SMS-only search filtering.
 */
class SmsActivity : MainActivity() {
    override val standaloneMode: StandaloneAppMode
        get() = StandaloneAppMode.SMS
}
