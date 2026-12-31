package com.coolappstore.everdialer.by.svhp.controller.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.ui.graphics.Color

/**
 * Persistence layer for the ongoing-call notification action buttons, shared between
 * Settings → Notifications and [com.coolappstore.everdialer.by.svhp.controller.CallService]
 * so any change made in Settings is reflected in the live notification.
 *
 * The standard notification action row holds at most [MAX_ACTIVE] buttons, so the
 * user picks and orders up to three of the buttons below.
 */
object NotificationButtonPrefs {

    const val ID_NOTES      = "notes"
    const val ID_MUTE       = "mute"
    const val ID_SPEAKER    = "speaker"
    const val ID_HOLD       = "hold"
    const val ID_BLUETOOTH  = "bluetooth"
    const val ID_HANGUP     = "hangup"
    const val ID_CALCULATOR = "calculator"

    /** Hard cap imposed by the standard notification action row. */
    const val MAX_ACTIVE = 3

    val SPECS: List<CallButtonSpec> = listOf(
        CallButtonSpec(ID_MUTE,       "Mute",       Icons.Default.MicOff,    Color(0xFFE53935)),
        CallButtonSpec(ID_SPEAKER,    "Speaker",    Icons.Default.VolumeUp,  Color(0xFF4CAF50)),
        CallButtonSpec(ID_HANGUP,     "Hang Up",    Icons.Default.CallEnd,   Color(0xFFD32F2F)),
        CallButtonSpec(ID_NOTES,      "Notes",      Icons.Default.EditNote,  Color(0xFF2196F3)),
        CallButtonSpec(ID_HOLD,       "Hold",       Icons.Default.Pause,     Color(0xFFFFA000)),
        CallButtonSpec(ID_BLUETOOTH,  "Bluetooth",  Icons.Default.Bluetooth, Color(0xFF3F51B5)),
        CallButtonSpec(ID_CALCULATOR, "Calculator", Icons.Default.Calculate, Color(0xFF00ACC1))
    )

    val ALL_IDS: List<String> = SPECS.map { it.id }

    const val DEFAULT_ORDER = "mute,speaker,hangup,notes,hold,bluetooth,calculator"
    // Fresh installs start with exactly MAX_ACTIVE buttons on (Mute, Speaker, Hang Up).
    const val DEFAULT_DISABLED = "notes,hold,bluetooth,calculator"

    fun specFor(id: String): CallButtonSpec? = SPECS.find { it.id == id }

    fun getOrder(prefs: PreferenceManager): List<String> {
        val raw = prefs.getString(PreferenceManager.KEY_NOTIF_BUTTONS_ORDER, DEFAULT_ORDER) ?: DEFAULT_ORDER
        val stored = raw.split(",").map { it.trim() }
            .filter { it.isNotEmpty() && it in ALL_IDS }
            .distinct()
        val order = stored + ALL_IDS.filter { it !in stored }
        if (prefs.contains(PreferenceManager.KEY_NOTIF_BUTTONS_ORDER) &&
            raw != order.joinToString(",")
        ) {
            prefs.setStringQuiet(PreferenceManager.KEY_NOTIF_BUTTONS_ORDER, order.joinToString(","))
        }
        return order
    }

    fun setOrder(prefs: PreferenceManager, order: List<String>) {
        val clean = order.filter { it in ALL_IDS }.distinct()
        val missing = ALL_IDS.filter { it !in clean }
        prefs.setString(PreferenceManager.KEY_NOTIF_BUTTONS_ORDER, (clean + missing).joinToString(","))
    }

    fun getDisabled(prefs: PreferenceManager): Set<String> {
        val raw = prefs.getString(PreferenceManager.KEY_NOTIF_BUTTONS_DISABLED, DEFAULT_DISABLED)
            ?: DEFAULT_DISABLED
        val order = getOrder(prefs)
        val storedDisabled = raw.split(",").map { it.trim() }
            .filter { it.isNotEmpty() && it in ALL_IDS }
            .toSet()
        val enabled = order.filter { it !in storedDisabled }
        val overflow = enabled.drop(MAX_ACTIVE).toSet()
        val disabled = order.filter { it in storedDisabled || it in overflow }.toSet()
        if (prefs.contains(PreferenceManager.KEY_NOTIF_BUTTONS_DISABLED) &&
            raw != disabled.joinToString(",")
        ) {
            prefs.setStringQuiet(
                PreferenceManager.KEY_NOTIF_BUTTONS_DISABLED,
                disabled.joinToString(",")
            )
        }
        return disabled
    }

    fun setDisabled(prefs: PreferenceManager, disabled: Set<String>) {
        val order = getOrder(prefs)
        val clean = disabled.filter { it in ALL_IDS }.toSet()
        val overflow = order.filter { it !in clean }.drop(MAX_ACTIVE).toSet()
        prefs.setString(
            PreferenceManager.KEY_NOTIF_BUTTONS_DISABLED,
            order.filter { it in clean || it in overflow }.joinToString(",")
        )
    }

    fun isEnabled(prefs: PreferenceManager, id: String): Boolean =
        id in ALL_IDS && id !in getDisabled(prefs)

    fun setEnabled(prefs: PreferenceManager, id: String, enabled: Boolean) {
        if (id !in ALL_IDS) return
        val current = getDisabled(prefs).toMutableSet()
        if (enabled) {
            if (id in current && ALL_IDS.count { it !in current } >= MAX_ACTIVE) return
            current.remove(id)
        } else {
            current.add(id)
        }
        setDisabled(prefs, current)
    }

    fun getActiveIds(prefs: PreferenceManager): List<String> {
        val disabled = getDisabled(prefs)
        return getOrder(prefs).filter { it !in disabled }.take(MAX_ACTIVE)
    }
}
