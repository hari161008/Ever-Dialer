package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.Context
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import java.io.File

/**
 * Central manager for Stranger Mode (secondary decoy/guest mode).
 *
 * When Stranger Mode is active, existing contacts, call logs, favourites, notes,
 * and SMS conversations are hidden (except contacts explicitly allowed via
 * "Show specific contacts only" or items created/dialed during Stranger Mode).
 */
object StrangerModeManager {

    fun isActive(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_MODE_ACTIVE, false)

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
        val type = getMainCredentialType(prefs)
        if (type.isEmpty()) return false
        return getStrangerCredentialValue(prefs, type).isNotEmpty()
    }

    fun enterStrangerMode(prefs: PreferenceManager) {
        prefs.setBoolean(PreferenceManager.KEY_STRANGER_MODE_ACTIVE, true)
        if (prefs.getLong(PreferenceManager.KEY_STRANGER_SESSION_START_TS, 0L) == 0L) {
            prefs.setLong(PreferenceManager.KEY_STRANGER_SESSION_START_TS, System.currentTimeMillis())
        }
    }

    fun exitStrangerMode(prefs: PreferenceManager) {
        prefs.setBoolean(PreferenceManager.KEY_STRANGER_MODE_ACTIVE, false)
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

    fun isMaskCallerNamesEnabled(prefs: PreferenceManager): Boolean =
        prefs.getBoolean(PreferenceManager.KEY_STRANGER_MASK_CALLER_NAMES, false)

    fun getExitCode(prefs: PreferenceManager): String =
        prefs.getString(PreferenceManager.KEY_STRANGER_EXIT_CODE, "") ?: ""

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
        if (isHideHiddenContactsEnabled(prefs)) {
            val hiddenIds = ContactsHiderManager.getHiddenIds(prefs)
            if (contact.id in hiddenIds) return false
        }
        if (contact.id in getAllowedContactIds(prefs)) return true
        if (contact.id in getCreatedContactIds(prefs)) return true
        return false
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
        val sessionStart = getSessionStartTs(prefs)
        val norm = normalizeNumber(entry.number)
        val isAllowedContact = (entry.contactId != null && entry.contactId in allowedContactIds) ||
            (norm.isNotEmpty() && norm in allowedNumbers)

        val filteredEntry = if (isAllowedContact) {
            entry
        } else if (entry.dates.isNotEmpty() && sessionStart > 0L) {
            val keptIndices = entry.dates.indices.filter { idx -> entry.dates[idx] >= sessionStart }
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
