package com.ghostmode.app.data

/** Whether Ghost Mode may unbind Samsung's IMS service when the carrier forces VoLTE back on (#7). */
enum class ImsUnbindPolicy {
    /** Unbind it from telephony instead of asking for a restart. */
    ALLOWED,

    /** The phone restarted while it was unbound: nothing is unbound until the user says who restarted it. */
    ASK,

    /** The user said the phone restarted by itself while unbound; "Try again" on the home screen takes it back. */
    BLOCKED,

    /** It restarted by itself again after "Try again" (#7): never unbind on this phone and stop offering to retry. */
    BLOCKED_FOR_GOOD;

    companion object {
        fun fromStorage(value: String?): ImsUnbindPolicy? = entries.firstOrNull { it.name == value }
    }
}

/** What the home screen tells after turning on on Samsung; only valid until the phone restarts. */
enum class RestartHint {
    NONE,

    /**
     * The carrier keeps VoLTE on and Samsung's IMS service stays bound, so calls may come through.
     * Nothing more is tried: a restart doesn't help since the IMS app is no longer disabled (#36).
     */
    VOLTE_FORCED,

    /** The IMS service was unbound instead of restarting; the user should check with a call. */
    CHECK_CALLS;

    companion object {
        fun fromStorage(value: String?): RestartHint =
            if (value == LEGACY_NEEDED) VOLTE_FORCED else entries.firstOrNull { it.name == value } ?: NONE

        /** Stored by 0.3.6 and earlier, when a restart with the IMS app disabled was the way out. */
        private const val LEGACY_NEEDED = "NEEDED"
    }
}

data class RestartAdvice(val hint: RestartHint, val bootCount: Int) {
    companion object {
        val NONE = RestartAdvice(RestartHint.NONE, AppliedSnapshot.BOOT_COUNT_UNKNOWN)
    }
}
