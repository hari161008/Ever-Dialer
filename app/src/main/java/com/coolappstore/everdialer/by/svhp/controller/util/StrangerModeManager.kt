package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.Context
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class StrangerActivityLog(
    val timestamp: Long,
    val type: String,
    val title: String,
    val detail: String = ""
)

/**
 * Central manager for Stranger Mode (secondary decoy/guest mode).
 *
 * When Stranger Mode is active, existing contacts, call logs, favourites, notes,
 * and SMS conversations are hidden (except contacts explicitly allowed via
 * "Show specific contacts only" or items created/dialed during Stranger Mode).
 */
object StrangerModeManager {

    fun isEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_ENABLED, true)

    fun setEnabled(prefs: PreferenceManager, enabled: Boolean) {
        prefs.setBoolean(PreferenceManager.KEY_STRANGER_ENABLED, enabled)
        if (!enabled) {
            exitStrangerMode(prefs)
        }
    }

    fun isActive(prefs: PreferenceManager): Boolean =
        isEnabled(prefs) && prefs.getBoolean(PreferenceManager.KEY_STRANGER_MODE_ACTIVE, false)

    /**
     * Resolves the active main credential type ("pin", "password", "pattern", or "").
     * When main auth is "system" (biometrics), resolves its backup credential type.
     */
    fun getMainCredentialType(prefs: PreferenceManager): String {
        val type = prefs.getString(PreferenceManager.KEY_BIOMETRICS_TYPE, "") ?: ""
        if (type.isEmpty()) return ""
        return if (type == "system") {
            prefs.getBiometricsBackupType()
        } else {
            type
        }
    }

    fun isMainAuthConfigured(prefs: PreferenceManager): Boolean =
        getMainCredentialType(prefs).isNotEmpty()

    fun getMainCredentialValue(prefs: PreferenceManager, type: String = getMainCredentialType(prefs)): String =
        when (type) {
            "pin" -> prefs.getString(PreferenceManager.KEY_BIOMETRICS_PIN, "") ?: ""
            "password" -> prefs.getString(PreferenceManager.KEY_BIOMETRICS_PASSWORD, "") ?: ""
            "pattern" -> prefs.getString(PreferenceManager.KEY_BIOMETRICS_PATTERN, "") ?: ""
            else -> ""
        }

    fun getStrangerCredentialValue(prefs: PreferenceManager, type: String = getMainCredentialType(prefs)): String =
        when (type) {
            "pin" -> prefs.getString(PreferenceManager.KEY_STRANGER_PIN, "") ?: ""
            "password" -> prefs.getString(PreferenceManager.KEY_STRANGER_PASSWORD, "") ?: ""
            "pattern" -> prefs.getString(PreferenceManager.KEY_STRANGER_PATTERN, "") ?: ""
            else -> ""
        }

    fun setStrangerCredentialValue(prefs: PreferenceManager, type: String, value: String) {
        when (type) {
            "pin" -> prefs.setString(PreferenceManager.KEY_STRANGER_PIN, value)
            "password" -> prefs.setString(PreferenceManager.KEY_STRANGER_PASSWORD, value)
            "pattern" -> prefs.setString(PreferenceManager.KEY_STRANGER_PATTERN, value)
        }
    }

    fun clearStrangerCredentials(prefs: PreferenceManager) {
        prefs.setString(PreferenceManager.KEY_STRANGER_PIN, "")
        prefs.setString(PreferenceManager.KEY_STRANGER_PASSWORD, "")
        prefs.setString(PreferenceManager.KEY_STRANGER_PATTERN, "")
    }

    fun isConfigured(prefs: PreferenceManager): Boolean {
        if (getEnterCode(prefs).isNotEmpty()) return true
        val type = getMainCredentialType(prefs)
        if (type.isEmpty()) return false
        return getStrangerCredentialValue(prefs, type).isNotEmpty()
    }

    fun enterStrangerMode(prefs: PreferenceManager) {
        if (!isEnabled(prefs)) return
        val wasActive = isActive(prefs)
        prefs.setBoolean(PreferenceManager.KEY_STRANGER_MODE_ACTIVE, true)
        if (prefs.getLong(PreferenceManager.KEY_STRANGER_SESSION_START_TS, 0L) == 0L) {
            prefs.setLong(PreferenceManager.KEY_STRANGER_SESSION_START_TS, System.currentTimeMillis())
        }
        if (!wasActive) {
            recordActivity(prefs, "session", "Entered Stranger Mode")
        }
    }

    fun exitStrangerMode(prefs: PreferenceManager) {
        val wasActive = isActive(prefs)
        prefs.setBoolean(PreferenceManager.KEY_STRANGER_MODE_ACTIVE, false)
        if (wasActive) {
            recordActivity(prefs, "session", "Exited Stranger Mode")
        }
    }

    fun isEraseOnCloseEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_ERASE_ON_CLOSE, false)

    fun shouldReauthEveryOpen(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_REAUTH_EVERY_OPEN, false)

    fun isHideCallLogsEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_HIDE_CALL_LOGS, true)

    fun isHideFavouritesEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_HIDE_FAVOURITES, true)

    fun isHideNotesEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_HIDE_NOTES, true)

    fun isHideHiddenContactsEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_HIDE_HIDDEN_CONTACTS, true)

    fun isHideInSettingsEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_HIDE_IN_SETTINGS, true)

    fun isHideSmsEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_HIDE_SMS, true)

    fun isHideExistingChatMessagesEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_HIDE_EXISTING_CHAT_MESSAGES, true)

    fun isHideRecorderEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_HIDE_RECORDER, false)

    fun isHideSettingsIconEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_HIDE_SETTINGS_ICON, false)

    fun isFakeDeleteEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_FAKE_DELETE, true)

    fun isMaskCallerNamesEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_MASK_CALLER_NAMES, false)

    fun getExitCode(prefs: PreferenceManager): String =
        prefs.getString(PreferenceManager.KEY_STRANGER_EXIT_CODE, "") ?: ""

    fun getEnterCode(prefs: PreferenceManager): String =
        prefs.getString(PreferenceManager.KEY_STRANGER_ENTER_CODE, "") ?: ""

    fun isRequireAuthOnExit(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_REQUIRE_AUTH_ON_EXIT, false)

    fun getAllowedContactIds(prefs: PreferenceManager): Set<String> {
        val raw = prefs.getString(PreferenceManager.KEY_STRANGER_ALLOWED_CONTACT_IDS, "") ?: ""
        return if (raw.isBlank()) emptySet() else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun setAllowedContactIds(prefs: PreferenceManager, ids: Set<String>) {
        prefs.setString(PreferenceManager.KEY_STRANGER_ALLOWED_CONTACT_IDS, ids.joinToString(","))
    }

    fun getCreatedContactIds(prefs: PreferenceManager): Set<String> {
        val raw = prefs.getString(PreferenceManager.KEY_STRANGER_CREATED_CONTACT_IDS, "") ?: ""
        return if (raw.isBlank()) emptySet() else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun recordCreatedContactId(prefs: PreferenceManager, contactId: String) {
        if (contactId.isBlank()) return
        val current = getCreatedContactIds(prefs).toMutableSet()
        if (current.add(contactId)) {
            prefs.setString(PreferenceManager.KEY_STRANGER_CREATED_CONTACT_IDS, current.joinToString(","))
        }
    }

    fun normalizeNumber(number: String): String =
        number.filter { it.isDigit() }.takeLast(10)

    fun getCreatedNumbers(prefs: PreferenceManager): Set<String> {
        val raw = prefs.getString(PreferenceManager.KEY_STRANGER_CREATED_NUMBERS, "") ?: ""
        return if (raw.isBlank()) emptySet() else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun recordCreatedNumber(prefs: PreferenceManager, number: String) {
        val norm = normalizeNumber(number)
        if (norm.isEmpty()) return
        val current = getCreatedNumbers(prefs).toMutableSet()
        if (current.add(norm)) {
            prefs.setString(PreferenceManager.KEY_STRANGER_CREATED_NUMBERS, current.joinToString(","))
        }
    }

    fun getStrangerFavouriteIds(prefs: PreferenceManager): Set<String> {
        val raw = prefs.getString(PreferenceManager.KEY_STRANGER_FAVOURITE_IDS, "") ?: ""
        return if (raw.isBlank()) emptySet() else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun setStrangerFavouriteIds(prefs: PreferenceManager, ids: Set<String>) {
        prefs.setString(PreferenceManager.KEY_STRANGER_FAVOURITE_IDS, ids.joinToString(","))
    }

    fun toggleStrangerFavourite(prefs: PreferenceManager, contactId: String): Boolean {
        val current = getStrangerFavouriteIds(prefs).toMutableSet()
        val added = if (contactId in current) {
            current.remove(contactId)
            false
        } else {
            current.add(contactId)
            true
        }
        setStrangerFavouriteIds(prefs, current)
        return added
    }

    fun getSessionStartTs(prefs: PreferenceManager): Long =
        prefs.getLong(PreferenceManager.KEY_STRANGER_SESSION_START_TS, 0L)

    fun eraseStrangerSessionData(context: Context, prefs: PreferenceManager) {
        prefs.setLong(
            PreferenceManager.KEY_STRANGER_SESSION_START_TS,
            if (isActive(prefs)) System.currentTimeMillis() else 0L
        )
        prefs.setString(PreferenceManager.KEY_STRANGER_CREATED_CONTACT_IDS, "")
        prefs.setString(PreferenceManager.KEY_STRANGER_CREATED_NUMBERS, "")
        prefs.setString(PreferenceManager.KEY_STRANGER_FAVOURITE_IDS, "")
        prefs.setString(PreferenceManager.KEY_STRANGER_FAKE_DELETED_CALL_KEYS, "")
        prefs.setString(PreferenceManager.KEY_STRANGER_FAKE_DELETED_CONTACT_IDS, "")
        prefs.setString(PreferenceManager.KEY_STRANGER_FAKE_DELETED_SMS_THREADS, "")
        prefs.setString(PreferenceManager.KEY_STRANGER_FAKE_DELETED_SMS_MSGS, "")
        prefs.setString(PreferenceManager.KEY_STRANGER_CREATED_SMS_THREADS, "")
        try {
            val strangerNotesDir = File(context.getExternalFilesDir(null), "StrangerNotes")
            if (strangerNotesDir.exists()) {
                strangerNotesDir.listFiles()?.forEach { it.delete() }
            }
            NoteManager.onNotesChanged?.invoke()
        } catch (_: Throwable) {}
    }

    fun isContactVisible(prefs: PreferenceManager, contact: Contact): Boolean {
        if (!isActive(prefs)) return true
        if (contact.id in getFakeDeletedContactIds(prefs)) return false
        if (isHideHiddenContactsEnabled(prefs)) {
            val hiddenIds = ContactsHiderManager.getHiddenIds(prefs)
            if (contact.id in hiddenIds) return false
        }
        if (contact.id in getAllowedContactIds(prefs)) return true
        if (contact.id in getCreatedContactIds(prefs)) return true
        return false
    }

    // ── Fake Delete Helpers ──────────────────────────────────────────────────

    private fun readStringSet(prefs: PreferenceManager, key: String): Set<String> {
        val raw = prefs.getString(key, "") ?: ""
        return if (raw.isBlank()) emptySet() else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    private fun addToStringSet(prefs: PreferenceManager, key: String, items: Collection<String>) {
        if (items.isEmpty()) return
        val current = readStringSet(prefs, key).toMutableSet()
        if (current.addAll(items.filter { it.isNotBlank() })) {
            prefs.setString(key, current.joinToString(","))
        }
    }

    fun getFakeDeletedCallKeys(prefs: PreferenceManager): Set<String> =
        readStringSet(prefs, PreferenceManager.KEY_STRANGER_FAKE_DELETED_CALL_KEYS)

    fun addFakeDeletedCallKeys(prefs: PreferenceManager, keys: Collection<String>) =
        addToStringSet(prefs, PreferenceManager.KEY_STRANGER_FAKE_DELETED_CALL_KEYS, keys)

    fun getFakeDeletedContactIds(prefs: PreferenceManager): Set<String> =
        readStringSet(prefs, PreferenceManager.KEY_STRANGER_FAKE_DELETED_CONTACT_IDS)

    fun addFakeDeletedContactId(prefs: PreferenceManager, contactId: String) =
        addToStringSet(prefs, PreferenceManager.KEY_STRANGER_FAKE_DELETED_CONTACT_IDS, listOf(contactId))

    fun getFakeDeletedSmsThreadIds(prefs: PreferenceManager): Set<Long> =
        readStringSet(prefs, PreferenceManager.KEY_STRANGER_FAKE_DELETED_SMS_THREADS).mapNotNull { it.toLongOrNull() }.toSet()

    fun addFakeDeletedSmsThreadIds(prefs: PreferenceManager, threadIds: Collection<Long>) =
        addToStringSet(prefs, PreferenceManager.KEY_STRANGER_FAKE_DELETED_SMS_THREADS, threadIds.map { it.toString() })

    fun getFakeDeletedSmsMessageKeys(prefs: PreferenceManager): Set<String> =
        readStringSet(prefs, PreferenceManager.KEY_STRANGER_FAKE_DELETED_SMS_MSGS)

    fun addFakeDeletedSmsMessageKeys(prefs: PreferenceManager, keys: Collection<Pair<Long, Boolean>>) =
        addToStringSet(prefs, PreferenceManager.KEY_STRANGER_FAKE_DELETED_SMS_MSGS, keys.map { "${it.first}|${it.second}" })

    fun getCreatedSmsThreadIds(prefs: PreferenceManager): Set<Long> =
        readStringSet(prefs, PreferenceManager.KEY_STRANGER_CREATED_SMS_THREADS).mapNotNull { it.toLongOrNull() }.toSet()

    fun recordCreatedSmsThreadId(prefs: PreferenceManager, threadId: Long) {
        if (threadId > 0L) {
            addToStringSet(prefs, PreferenceManager.KEY_STRANGER_CREATED_SMS_THREADS, listOf(threadId.toString()))
        }
    }

    // ── Activity Logs ────────────────────────────────────────────────────────

    fun recordActivity(prefs: PreferenceManager, type: String, title: String, detail: String = "") {
        try {
            val raw = prefs.getString(PreferenceManager.KEY_STRANGER_ACTIVITY_LOGS, "[]") ?: "[]"
            val arr = try { JSONArray(raw) } catch (_: Throwable) { JSONArray() }
            val obj = JSONObject().apply {
                put("ts", System.currentTimeMillis())
                put("type", type)
                put("title", title)
                put("detail", detail)
            }
            val newArr = JSONArray()
            newArr.put(obj)
            val limit = minOf(arr.length(), 199)
            for (i in 0 until limit) {
                newArr.put(arr.get(i))
            }
            prefs.setString(PreferenceManager.KEY_STRANGER_ACTIVITY_LOGS, newArr.toString())
        } catch (_: Throwable) {}
    }

    fun getActivityLogs(prefs: PreferenceManager): List<StrangerActivityLog> {
        return try {
            val raw = prefs.getString(PreferenceManager.KEY_STRANGER_ACTIVITY_LOGS, "[]") ?: "[]"
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        StrangerActivityLog(
                            timestamp = o.optLong("ts", 0L),
                            type = o.optString("type", "info"),
                            title = o.optString("title", ""),
                            detail = o.optString("detail", "")
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun clearActivityLogs(prefs: PreferenceManager) {
        prefs.setString(PreferenceManager.KEY_STRANGER_ACTIVITY_LOGS, "[]")
    }

    fun isCallLogVisible(
        prefs: PreferenceManager,
        number: String,
        timestamp: Long,
        allowedNumbers: Set<String> = emptySet()
    ): Boolean {
        if (!isActive(prefs) || !isHideCallLogsEnabled(prefs)) return true
        val sessionStart = getSessionStartTs(prefs)
        if (sessionStart > 0L && timestamp >= sessionStart) return true
        val norm = normalizeNumber(number)
        if (norm.isNotEmpty() && norm in allowedNumbers) return true
        return false
    }

    fun sanitizeCallLogForStranger(
        prefs: PreferenceManager,
        entry: com.coolappstore.everdialer.by.svhp.modal.data.CallLogEntry,
        allowedContactIds: Set<String>,
        allowedNumbers: Set<String>
    ): com.coolappstore.everdialer.by.svhp.modal.data.CallLogEntry? {
        if (!isActive(prefs) || !isHideCallLogsEnabled(prefs)) return entry
        val fakeDeletedKeys = getFakeDeletedCallKeys(prefs)
        if ("${entry.number}|${entry.date}" in fakeDeletedKeys) return null

        val sessionStart = getSessionStartTs(prefs)
        val norm = normalizeNumber(entry.number)
        val isAllowedContact = (entry.contactId != null && entry.contactId in allowedContactIds) ||
            (norm.isNotEmpty() && norm in allowedNumbers)

        val filteredEntry = if (isAllowedContact) {
            if (entry.dates.isNotEmpty()) {
                val keptIndices = entry.dates.indices.filter { idx -> "${entry.number}|${entry.dates[idx]}" !in fakeDeletedKeys }
                if (keptIndices.isEmpty()) return null
                val newDates = keptIndices.map { entry.dates[it] }
                val newTypes = if (entry.types.size == entry.dates.size) keptIndices.map { entry.types[it] } else entry.types.take(keptIndices.size)
                val newCallIds = if (entry.callIds.size == entry.dates.size) keptIndices.map { entry.callIds[it] } else entry.callIds.take(keptIndices.size)
                entry.copy(date = newDates.firstOrNull() ?: entry.date, type = newTypes.firstOrNull() ?: entry.type, dates = newDates, types = newTypes, callIds = newCallIds)
            } else entry
        } else if (entry.dates.isNotEmpty() && sessionStart > 0L) {
            val keptIndices = entry.dates.indices.filter { idx ->
                entry.dates[idx] >= sessionStart && "${entry.number}|${entry.dates[idx]}" !in fakeDeletedKeys
            }
            if (keptIndices.isEmpty()) return null
            val newDates = keptIndices.map { entry.dates[it] }
            val newTypes = if (entry.types.size == entry.dates.size) keptIndices.map { entry.types[it] } else entry.types.take(keptIndices.size)
            val newCallIds = if (entry.callIds.size == entry.dates.size) keptIndices.map { entry.callIds[it] } else entry.callIds.take(keptIndices.size)
            entry.copy(
                date = newDates.firstOrNull() ?: entry.date,
                type = newTypes.firstOrNull() ?: entry.type,
                dates = newDates,
                types = newTypes,
                callIds = newCallIds
            )
        } else {
            if (sessionStart <= 0L || entry.date < sessionStart) return null
            entry
        }

        val createdIds = getCreatedContactIds(prefs)
        val showContactDetails = isAllowedContact ||
            (filteredEntry.contactId != null && filteredEntry.contactId in createdIds)

        val norm2 = filteredEntry.secondNumber?.let { normalizeNumber(it) } ?: ""
        val showSecondDetails = (filteredEntry.secondContactId != null &&
            (filteredEntry.secondContactId in allowedContactIds || filteredEntry.secondContactId in createdIds)) ||
            (norm2.isNotEmpty() && norm2 in allowedNumbers)

        return filteredEntry.copy(
            name = if (showContactDetails) filteredEntry.name else null,
            photoUri = if (showContactDetails) filteredEntry.photoUri else null,
            contactId = if (showContactDetails) filteredEntry.contactId else null,
            isCallerIdName = if (showContactDetails) filteredEntry.isCallerIdName else false,
            secondName = if (showSecondDetails) filteredEntry.secondName else null,
            secondPhotoUri = if (showSecondDetails) filteredEntry.secondPhotoUri else null,
            secondContactId = if (showSecondDetails) filteredEntry.secondContactId else null
        )
    }

    fun isFavouriteVisible(prefs: PreferenceManager, contact: Contact): Boolean {
        if (!isActive(prefs) || !isHideFavouritesEnabled(prefs)) return contact.isFavorite
        if (contact.id in getStrangerFavouriteIds(prefs)) return true
        return contact.isFavorite && contact.id in getAllowedContactIds(prefs)
    }

    fun getAllowedNumbersFromContacts(prefs: PreferenceManager, contacts: List<Contact>): Set<String> {
        val allowedIds = getAllowedContactIds(prefs)
        if (allowedIds.isEmpty()) return emptySet()
        return contacts.asSequence()
            .filter { it.id in allowedIds }
            .flatMap { it.phoneNumbers.asSequence() }
            .map { normalizeNumber(it) }
            .filter { it.isNotEmpty() }
            .toSet()
    }
}
