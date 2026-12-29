package com.coolappstore.everdialer.by.svhp.modal.repository

import android.content.ContentResolver
import android.content.Context
import android.os.Build
import android.provider.CallLog
import android.provider.ContactsContract
import android.telephony.SubscriptionManager
import com.coolappstore.everdialer.by.svhp.controller.util.ContactsHiderManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.normalizeNumberDigits
import com.coolappstore.everdialer.by.svhp.controller.util.numbersLikelyMatch
import com.coolappstore.everdialer.by.svhp.modal.`interface`.ICallLogRepository
import com.coolappstore.everdialer.by.svhp.modal.data.CallLogEntry

/**
 * Rebuilt from scratch to fix three separate classes of bugs that were all previously living in
 * this one class:
 *
 * 1. WRONG COUNTS ("1 missed call showing as 4"): some OEM/telecom stacks write more than one
 *    physical row into the CallLog provider for what is really a single call event (this is a
 *    known behavior on several devices, especially for missed/rejected/spam-screened calls where
 *    the telecom stack and the carrier's spam-check both log a row). The old code trusted every
 *    row in the provider as a distinct real call, so those duplicate rows got grouped together
 *    with the real call and inflated the on-screen count. This version explicitly recognizes and
 *    collapses exact-duplicate rows (same number + same type + same timestamp) before any
 *    grouping happens, so a duplicated single event can never masquerade as multiple calls.
 *
 * 2. SLOW LOADING: the old code resolved contact info number-by-number, issuing one
 *    PhoneLookup ContentResolver query per unique number, and for every number that query missed
 *    it ran a *second* query that linearly scanned the entire contacts phone table. On a call
 *    history with many unique numbers this was dozens-to-hundreds of extra IPC round trips and
 *    repeated full-table scans. This version reads the whole contacts phone table exactly once
 *    per refresh into an in-memory index (keyed by exact digits and by a last-7-digit suffix
 *    bucket) and then resolves every call log number as a plain in-memory map lookup.
 *
 * 3. MULTI-NUMBER CONTACTS: because the index above is built directly from every row of
 *    ContactsContract.CommonDataKinds.Phone (not from PhoneLookup's own fuzzy matching), every
 *    number saved against a contact - home, mobile, work, with or without a country code - is
 *    indexed independently, so a call from any one of a contact's saved numbers resolves to that
 *    contact correctly and consistently.
 */
class CallLogRepository(
    private val context: Context,
    private val contentResolver: ContentResolver,
    private val prefs: PreferenceManager
) : ICallLogRepository {

    private data class ContactMatch(
        val contactId: Long,
        val name: String?,
        val photoUri: String?,
        // The saved number's own digits, kept so a suffix-bucket candidate can be re-verified
        // with the real numbersLikelyMatch rule (bucketing only guarantees the *last 7* digits
        // match - it does not by itself guarantee the full suffix-match rule holds when the two
        // numbers have different lengths beyond that).
        val savedDigits: String
    )

    private data class RawCall(
        val id: Long,
        val number: String,
        val digits: String,
        val cachedName: String?,
        val type: Int,
        val date: Long,
        val duration: Long,
        val simSlot: Int,
        val callIds: List<Long> = if (id > 0) listOf(id) else emptyList()
    )

    // The suffix length used to bucket saved numbers for fast lookup. Must match
    // numbersLikelyMatch's own trusted-suffix threshold so we never bucket (and therefore never
    // match) two numbers that numbersLikelyMatch itself wouldn't consider a match.
    private val suffixBucketLen = 7

    // Only the SIM-slot lookup is worth keeping across refreshes: PHONE_ACCOUNT_ID -> slot index
    // essentially never changes for the lifetime of the process, unlike contact data.
    private val simSlotCache = mutableMapOf<String, Int>()

    // Cache of the built "number -> contact" index (see buildContactIndex), kept across refreshes
    // and only rebuilt when the contacts table actually changes. With a large contact list (1000s
    // of contacts, each with 2-3 numbers) rebuilding this from scratch on *every* getCallLogs()
    // call - which can happen several times back-to-back right after a single call ends, on top
    // of the call-log ContentObserver and the screen's own onResume refresh - was a real source of
    // slowness that had nothing to do with the actual call log data. @Volatile since getCallLogs()
    // can be invoked from different coroutine dispatchers across refreshes.
    @Volatile private var cachedContactIndex: Pair<Map<String, ContactMatch>, Map<String, MutableList<ContactMatch>>>? = null
    @Volatile private var contactIndexDirty = true
    @Volatile private var lastBlockedCallLogs: List<CallLogEntry>? = null
    private var contactsObserverRegistered = false

    private val contactsObserver = object : android.database.ContentObserver(
        android.os.Handler(android.os.Looper.getMainLooper())
    ) {
        override fun onChange(selfChange: Boolean) {
            // A contact was added/edited/deleted/renamed - the cached index above is now stale,
            // so mark it dirty and let the next getCallLogs() pass rebuild it. We don't rebuild it
            // right here because onChange can fire in rapid bursts (e.g. a contact sync) and we
            // only want to pay the rebuild cost once, right before it's actually needed.
            contactIndexDirty = true
        }
    }

    init {
        ensureContactsObserver()
    }

    override fun invalidateContactIndex() {
        contactIndexDirty = true
        cachedContactIndex = null
    }

    private fun ensureContactsObserver() {
        if (!contactsObserverRegistered &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.READ_CONTACTS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            try {
                contentResolver.registerContentObserver(
                    ContactsContract.Contacts.CONTENT_URI, true, contactsObserver
                )
                contentResolver.registerContentObserver(
                    ContactsContract.Data.CONTENT_URI, true, contactsObserver
                )
                contactsObserverRegistered = true
            } catch (_: Exception) {}
        }
    }

    override fun getCallLogs(limit: Int?): List<CallLogEntry> = try {
        if (!com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager.isCallLogAccessAllowed(context)) {
            lastBlockedCallLogs = emptyList()
            emptyList()
        } else {
            val effectiveLimit = limit
            getCallLogsInternal(effectiveLimit)
        }
    } catch (_: SecurityException) {
        // READ_CALL_LOG / READ_CONTACTS not granted (e.g. right after a fresh install before
        // the user answers the permission prompt) - fail safe instead of crashing.
        emptyList()
    } catch (_: Exception) {
        emptyList()
    }

    override fun getBlockedCallLogs(): List<CallLogEntry> = try {
        if (!com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager.isCallLogAccessAllowed(context)) {
            emptyList()
        } else {
            lastBlockedCallLogs ?: run {
                getCallLogsInternal(limit = null)
                lastBlockedCallLogs ?: emptyList()
            }
        }
    } catch (_: SecurityException) {
        emptyList()
    } catch (_: Exception) {
        emptyList()
    }

    override fun getLatestCallDate(): Long? = try {
        val hasPermission = com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager.isCallLogAccessAllowed(context) &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.READ_CALL_LOG
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!hasPermission) null
        else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val queryArgs = android.os.Bundle().apply {
                putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, "${CallLog.Calls.DATE} DESC")
                putInt(ContentResolver.QUERY_ARG_LIMIT, 1)
            }
            contentResolver.query(
                android.provider.CallLog.Calls.CONTENT_URI,
                arrayOf(android.provider.CallLog.Calls.DATE),
                queryArgs,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getLong(0) else null
            }
        } else {
            contentResolver.query(
                android.provider.CallLog.Calls.CONTENT_URI,
                arrayOf(android.provider.CallLog.Calls.DATE),
                null,
                null,
                "${android.provider.CallLog.Calls.DATE} DESC LIMIT 1"
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getLong(0) else null
            }
        }
    } catch (_: Exception) {
        null
    }

    private fun getOrBuildContactIndex(): Pair<Map<String, ContactMatch>, Map<String, MutableList<ContactMatch>>> {
        ensureContactsObserver()
        val hasContactsPermission = androidx.core.content.ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.READ_CONTACTS
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        val existing = cachedContactIndex
        val canUseExisting = !contactIndexDirty && existing != null &&
            (!hasContactsPermission || existing.first.isNotEmpty())

        return if (canUseExisting) {
            existing
        } else {
            val built = buildContactIndex()
            if (hasContactsPermission) {
                cachedContactIndex = built
                contactIndexDirty = false
            } else {
                cachedContactIndex = null
                contactIndexDirty = true
            }
            built
        }
    }

    override fun getIndividualCallLogsForContact(
        contactId: String?,
        phoneNumbers: Collection<String>
    ): List<CallLogEntry> = try {
        if (!com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager.isCallLogAccessAllowed(context)) {
            emptyList()
        } else {
            val (exactIndex, suffixIndex) = getOrBuildContactIndex()
            val dedupedCalls = dedupeDuplicateProviderRows(readRawCallLogRows(limit = null))
            val hiddenIds = ContactsHiderManager.getHiddenIds(prefs)
            val cleanContactId = contactId?.takeIf { it.isNotBlank() && it != "null" }
            val targetNumbers = phoneNumbers.map { it.trim() }.filter { it.isNotEmpty() && it != "null" }

            dedupedCalls.mapNotNull { raw ->
                val match = resolveContact(raw.digits, exactIndex, suffixIndex)
                val matchId = match?.contactId?.toString()
                if (hiddenIds.isNotEmpty() && matchId != null && matchId in hiddenIds) {
                    return@mapNotNull null
                }
                val matchesContact = if (cleanContactId == null && targetNumbers.isEmpty()) {
                    true
                } else {
                    (cleanContactId != null && matchId == cleanContactId) ||
                        targetNumbers.any { target ->
                            com.coolappstore.everdialer.by.svhp.controller.util.numbersLikelyMatch(raw.number, target)
                        }
                }
                if (!matchesContact) return@mapNotNull null
                val displayName = match?.name?.takeIf { it.isNotBlank() } ?: raw.number
                CallLogEntry(
                    number = raw.number,
                    name = displayName,
                    type = raw.type,
                    date = raw.date,
                    duration = raw.duration,
                    photoUri = match?.photoUri,
                    contactId = matchId,
                    types = listOf(raw.type),
                    isCallerIdName = false,
                    simSlot = raw.simSlot,
                    callIds = raw.callIds,
                    dates = listOf(raw.date)
                )
            }
        }
    } catch (_: SecurityException) {
        emptyList()
    } catch (_: Exception) {
        emptyList()
    }

    private fun getCallLogsInternal(limit: Int? = null): List<CallLogEntry> {
        val (exactIndex, suffixIndex) = getOrBuildContactIndex()

        pruneAutoDeletedUnknownCalls(exactIndex, suffixIndex)
        com.coolappstore.everdialer.by.svhp.controller.util.MissedCallDurationStore.checkAutoReset(context, prefs)

        val rawCalls = readRawCallLogRows(limit)
        val zone = java.util.TimeZone.getDefault()
        val dedupedCalls = dedupeDuplicateProviderRows(rawCalls)

        val hiddenIds = ContactsHiderManager.getHiddenIds(prefs)
        val showBlockedInCallLogs = prefs.getBoolean(PreferenceManager.KEY_SHOW_BLOCKED_CALLS_IN_CALL_LOGS, false)

        val callLogs = mutableListOf<CallLogEntry>()
        val blockedLogs = if (limit == null) mutableListOf<CallLogEntry>() else null

        fun appendGroupedEntry(target: MutableList<CallLogEntry>, raw: RawCall, displayName: String, match: ContactMatch?) {
            val lastEntry = target.lastOrNull()
            val canMerge = raw.digits.isNotEmpty() &&
                lastEntry != null && lastEntry.number == raw.number && isSameCalendarDay(lastEntry.date, raw.date, zone)
            if (canMerge && lastEntry != null) {
                target[target.size - 1] = lastEntry.copy(
                    types = lastEntry.types + raw.type,
                    callIds = lastEntry.callIds + raw.callIds,
                    dates = lastEntry.dates + raw.date
                )
            } else {
                target.add(
                    CallLogEntry(
                        number = raw.number,
                        name = displayName,
                        type = raw.type,
                        date = raw.date,
                        duration = raw.duration,
                        photoUri = match?.photoUri,
                        contactId = match?.contactId?.toString(),
                        types = listOf(raw.type),
                        isCallerIdName = false,
                        simSlot = raw.simSlot,
                        callIds = raw.callIds,
                        dates = listOf(raw.date)
                    )
                )
            }
        }

        for (raw in dedupedCalls) {
            val isBlockedRow = raw.type == CallLog.Calls.BLOCKED_TYPE
            if (!showBlockedInCallLogs && isBlockedRow && blockedLogs == null) {
                continue
            }
            val match = resolveContact(raw.digits, exactIndex, suffixIndex)
            val contactIdStr = match?.contactId?.toString()
            if (hiddenIds.isNotEmpty() && contactIdStr != null && contactIdStr in hiddenIds) {
                continue
            }
            val resolvedMatchName = match?.name?.takeIf { it.isNotBlank() }
            val displayName = resolvedMatchName ?: raw.number

            if (isBlockedRow && blockedLogs != null) {
                appendGroupedEntry(blockedLogs, raw, displayName, match)
            }
            if (!showBlockedInCallLogs && isBlockedRow) {
                continue
            }
            appendGroupedEntry(callLogs, raw, displayName, match)
        }
        if (blockedLogs != null) {
            lastBlockedCallLogs = blockedLogs
        }

        val showThirdPartyLogs = prefs.getBoolean(PreferenceManager.KEY_SHOW_THIRD_PARTY_CALL_LOGS, false)
        if (showThirdPartyLogs) {
            val disabledApps = context.getSharedPreferences("rivo_prefs", Context.MODE_PRIVATE)
                .getStringSet(PreferenceManager.KEY_DISABLED_THIRD_PARTY_CALL_LOG_APPS, emptySet())
                ?: emptySet()
            val voipHints = com.coolappstore.everdialer.by.svhp.feature.AppFeatures.loadVoipCallLogHints(context)
            var addedAny = false
            for (hint in voipHints) {
                if (hint.packageName != null && hint.packageName in disabledApps) continue
                val alreadyInLog = callLogs.any { kotlin.math.abs(it.date - hint.timestamp) <= 60_000L }
                if (alreadyInLog) continue
                val num = hint.phoneNumber?.takeIf { it.isNotBlank() } ?: "Unknown"
                val digits = num.filter { it.isDigit() }
                val match = if (digits.isNotEmpty()) resolveContact(digits, exactIndex, suffixIndex) else null
                val displayLabel = when {
                    match?.name?.isNotBlank() == true && !hint.appName.isNullOrBlank() -> "${match.name} (${hint.appName})"
                    match?.name?.isNotBlank() == true -> match.name
                    !hint.callerName.isNullOrBlank() && !hint.appName.isNullOrBlank() -> "${hint.callerName} (${hint.appName})"
                    !hint.callerName.isNullOrBlank() -> hint.callerName
                    !hint.appName.isNullOrBlank() -> hint.appName
                    else -> num
                }
                val callType = if (hint.direction == "in") CallLog.Calls.INCOMING_TYPE else CallLog.Calls.OUTGOING_TYPE
                callLogs.add(
                    CallLogEntry(
                        number = num,
                        name = displayLabel,
                        type = callType,
                        date = hint.timestamp,
                        duration = 0L,
                        photoUri = match?.photoUri,
                        contactId = match?.contactId?.toString(),
                        types = listOf(callType),
                        isCallerIdName = match == null,
                        simSlot = -1,
                        callIds = emptyList(),
                        dates = listOf(hint.timestamp)
                    )
                )
                addedAny = true
            }
            if (addedAny) {
                callLogs.sortByDescending { it.date }
            }
        }

        val combineGroupCalls = prefs.getBoolean(PreferenceManager.KEY_COMBINE_GROUP_CALLS, true)
        if (!combineGroupCalls) {
            return callLogs
        }

        val multiRecords = com.coolappstore.everdialer.by.svhp.controller.call.MultiCallRecordStore.getAllRecords(context)
        return combineMultiCalls(callLogs, multiRecords, zone)
    }

    private fun isAnsweredCallEntry(entry: CallLogEntry): Boolean {
        return entry.type != CallLog.Calls.MISSED_TYPE &&
            entry.type != 5 /* CallLog.Calls.REJECTED_TYPE */ &&
            entry.type != CallLog.Calls.BLOCKED_TYPE &&
            entry.type != CallLog.Calls.VOICEMAIL_TYPE &&
            entry.duration > 0L
    }

    private fun combineMultiCalls(
        callLogs: List<CallLogEntry>,
        multiRecords: List<com.coolappstore.everdialer.by.svhp.controller.call.MultiCallRecord>,
        zone: java.util.TimeZone
    ): List<CallLogEntry> {
        if (callLogs.size < 2) return callLogs

        val result = mutableListOf<CallLogEntry>()
        val consumed = mutableSetOf<Int>()

        for (i in callLogs.indices) {
            if (i in consumed) continue
            val entryA = callLogs[i]
            if (!isAnsweredCallEntry(entryA)) {
                result.add(entryA)
                continue
            }
            var combinedEntry: CallLogEntry? = null

            for (j in (i + 1) until minOf(i + 10, callLogs.size)) {
                if (j in consumed) continue
                val entryB = callLogs[j]

                if (!isAnsweredCallEntry(entryB)) continue
                if (entryA.number == entryB.number) continue
                if (!isSameCalendarDay(entryA.date, entryB.date, zone)) continue

                // Check 1: MultiCallRecordStore
                val matchedRecord = multiRecords.firstOrNull { rec ->
                    val numMatch = (com.coolappstore.everdialer.by.svhp.controller.call.MultiCallRecordStore.numbersMatch(rec.number1, entryA.number) &&
                            com.coolappstore.everdialer.by.svhp.controller.call.MultiCallRecordStore.numbersMatch(rec.number2, entryB.number)) ||
                            (com.coolappstore.everdialer.by.svhp.controller.call.MultiCallRecordStore.numbersMatch(rec.number1, entryB.number) &&
                            com.coolappstore.everdialer.by.svhp.controller.call.MultiCallRecordStore.numbersMatch(rec.number2, entryA.number))
                    if (!numMatch) return@firstOrNull false
                    val recEnd = if (rec.endTime > 0L) rec.endTime else rec.startTime + 1_800_000L
                    (entryA.date in (rec.startTime - 600_000L)..(recEnd + 600_000L)) ||
                        (entryB.date in (rec.startTime - 600_000L)..(recEnd + 600_000L))
                }

                // Only combine into a conference/multi-call log entry when the calls were actually merged
                if (matchedRecord != null && matchedRecord.isMerged) {
                    consumed.add(j)
                    val isMerged = true
                    combinedEntry = entryA.copy(
                        duration = maxOf(entryA.duration, entryB.duration),
                        types = entryA.types + entryB.types,
                        callIds = (entryA.callIds + entryB.callIds).distinct(),
                        dates = (entryA.dates + entryB.dates).distinct(),
                        isMultiCall = true,
                        isMergedCall = isMerged,
                        secondNumber = entryB.number,
                        secondName = entryB.name,
                        secondContactId = entryB.contactId,
                        secondPhotoUri = entryB.photoUri
                    )
                    break
                }
            }

            if (combinedEntry != null) {
                result.add(combinedEntry)
            } else {
                result.add(entryA)
            }
        }
        return result
    }

    // ── Raw provider reads ──────────────────────────────────────────────────────

    private fun readRawCallLogRows(limit: Int? = null): List<RawCall> {
        val rows = mutableListOf<RawCall>()
        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.DURATION,
            CallLog.Calls.PHONE_ACCOUNT_ID
        )

        val blockedList = com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager.getBlockedList(context, prefs)
        val blockedNormalized = blockedList.map { it.replace(" ", "").replace("-", "").trim() }.filter { it.isNotEmpty() }
        val blockedSet = blockedNormalized.toHashSet()
        val missedDurationSnapshot = com.coolappstore.everdialer.by.svhp.controller.util.MissedCallDurationStore.getAllSnapshot(context)
        val autoResetIntervalMs = if (prefs.getBoolean(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_ENABLED, false)) {
            val value = prefs.getInt(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_VALUE, 24).coerceAtLeast(1)
            val unit = prefs.getString(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_UNIT, "hours") ?: "hours"
            if (unit == "days") value * 86400000L else value * 3600000L
        } else null
        val nowMs = System.currentTimeMillis()

        val cursor = if (limit != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val queryArgs = android.os.Bundle().apply {
                    putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, "${CallLog.Calls.DATE} DESC")
                    putInt(ContentResolver.QUERY_ARG_LIMIT, (limit * 2).coerceAtLeast(100))
                }
                contentResolver.query(
                    CallLog.Calls.CONTENT_URI,
                    projection,
                    queryArgs,
                    null
                )
            } catch (_: Throwable) {
                contentResolver.query(
                    CallLog.Calls.CONTENT_URI,
                    projection,
                    null,
                    null,
                    "${CallLog.Calls.DATE} DESC"
                )
            }
        } else {
            contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                "${CallLog.Calls.DATE} DESC"
            )
        }

        val voipHints = com.coolappstore.everdialer.by.svhp.feature.AppFeatures.loadVoipCallLogHints(context)

        cursor?.use { c ->
            val idIdx = c.getColumnIndex(CallLog.Calls._ID)
            val numberIdx = c.getColumnIndex(CallLog.Calls.NUMBER)
            val cachedNameIdx = c.getColumnIndex(CallLog.Calls.CACHED_NAME)
            val typeIdx = c.getColumnIndex(CallLog.Calls.TYPE)
            val dateIdx = c.getColumnIndex(CallLog.Calls.DATE)
            val durationIdx = c.getColumnIndex(CallLog.Calls.DURATION)
            val phoneAccountIdIdx = c.getColumnIndex(CallLog.Calls.PHONE_ACCOUNT_ID)

            while (c.moveToNext()) {
                if (limit != null && rows.size >= limit) {
                    break
                }
                val id = if (idIdx >= 0) c.getLong(idIdx) else 0L
                val rawNum = c.getString(numberIdx)?.takeIf { it.isNotBlank() }
                val rawCachedName = c.getString(cachedNameIdx)?.takeIf { it.isNotBlank() }
                val type = c.getInt(typeIdx)
                val date = c.getLong(dateIdx)
                var duration = c.getLong(durationIdx)

                val matchedVoipHint = if ((rawNum == null || rawNum.equals("Unknown", ignoreCase = true) || rawCachedName == null) && voipHints.isNotEmpty()) {
                    var bestHint: com.coolappstore.everdialer.by.svhp.feature.AppFeatures.VoipCallLogHint? = null
                    var bestDiff = Long.MAX_VALUE
                    for (hint in voipHints) {
                        val diff = kotlin.math.abs(hint.timestamp - date)
                        if (diff <= 120_000L && diff < bestDiff) {
                            bestDiff = diff
                            bestHint = hint
                        }
                    }
                    bestHint
                } else null

                val number = rawNum ?: matchedVoipHint?.phoneNumber?.takeIf { it.isNotBlank() } ?: "Unknown"
                val resolvedCachedName = rawCachedName
                    ?: matchedVoipHint?.let { hint ->
                        when {
                            !hint.callerName.isNullOrBlank() && !hint.appName.isNullOrBlank() -> "${hint.callerName} (${hint.appName})"
                            !hint.callerName.isNullOrBlank() -> hint.callerName
                            !hint.appName.isNullOrBlank() -> hint.appName
                            else -> null
                        }
                    }
                val phoneAccountId = if (phoneAccountIdIdx >= 0) c.getString(phoneAccountIdIdx) else null
                val simSlot = if (phoneAccountId.isNullOrBlank()) -1 else
                    simSlotCache.getOrPut(phoneAccountId) { getSimSlotForPhoneAccountId(phoneAccountId) }

                val digits = number.filter { it.isDigit() }
                val isBlockedNumber = if (blockedNormalized.isEmpty() || number.isBlank()) {
                    false
                } else {
                    val targetNum = buildString(number.length) {
                        for (ch in number) {
                            if (ch != ' ' && ch != '-' && !ch.isWhitespace()) append(ch)
                        }
                    }
                    targetNum.isNotEmpty() && (
                        targetNum in blockedSet ||
                        blockedNormalized.any { blocked -> targetNum.endsWith(blocked) || blocked.endsWith(targetNum) }
                    )
                }
                val effectiveType = if (type == CallLog.Calls.BLOCKED_TYPE || ((type == CallLog.Calls.MISSED_TYPE || type == 5 /* REJECTED */) && isBlockedNumber)) {
                    CallLog.Calls.BLOCKED_TYPE
                } else {
                    type
                }
                if ((effectiveType == CallLog.Calls.MISSED_TYPE || effectiveType == CallLog.Calls.BLOCKED_TYPE) && duration <= 0L) {
                    duration = com.coolappstore.everdialer.by.svhp.controller.util.MissedCallDurationStore.getDurationFast(
                        snapshot = missedDurationSnapshot,
                        digits10 = if (digits.length > 10) digits.substring(digits.length - 10) else digits,
                        dateMillis = date,
                        autoResetIntervalMs = autoResetIntervalMs,
                        nowMs = nowMs
                    )
                }

                rows.add(
                    RawCall(
                        id = id,
                        number = number,
                        digits = digits,
                        cachedName = resolvedCachedName,
                        type = effectiveType,
                        date = date,
                        duration = duration,
                        simSlot = simSlot,
                        callIds = if (id > 0) listOf(id) else emptyList()
                    )
                )
            }
        }
        return rows
    }

    /**
     * Collapses rows that the provider itself has logged more than once for what is really a
     * single call event. Some devices' telecom/telephony stacks (and some carriers' spam-check
     * integrations) write a second, essentially identical row for the same call - same number,
     * same type, same exact timestamp down to the millisecond. Two genuinely separate calls will
     * always differ in DATE (dialing/ringing takes real time between them), so requiring an exact
     * timestamp match to collapse rows never risks merging two real, distinct calls - it only
     * ever removes true duplicates. This is what previously caused a single real missed call to
     * be displayed as "4 missed calls".
     */
    private fun dedupeDuplicateProviderRows(rows: List<RawCall>): List<RawCall> {
        if (rows.isEmpty()) return rows
        val result = mutableListOf<RawCall>()
        for (row in rows) {
            val prev = result.lastOrNull()
            val isDuplicate = prev != null &&
                prev.digits == row.digits &&
                prev.type == row.type &&
                prev.date == row.date &&
                prev.duration == row.duration
            if (isDuplicate) {
                // Collapse duplicate provider rows, preserving all physical DB IDs
                result[result.size - 1] = prev.copy(callIds = prev.callIds + row.callIds)
            } else {
                result.add(row)
            }
        }
        return result
    }

    /** True if the two epoch-millis timestamps fall on the same calendar day (local timezone). */
    // No Calendar: getInstance() clones the TimeZone, and this runs ~10x per call log row.
    private fun isSameCalendarDay(t1: Long, t2: Long, zone: java.util.TimeZone): Boolean {
        fun localDay(t: Long) = (t + zone.getOffset(t)).floorDiv(DAY_MS)
        return localDay(t1) == localDay(t2)
    }

    private fun getSimSlotForPhoneAccountId(phoneAccountId: String): Int {
        return com.coolappstore.everdialer.by.svhp.controller.util.getSimSlotForPhoneAccountId(context, phoneAccountId)
    }

    // ── Contact index (built once per refresh, from a single query) ────────────

    /**
     * Reads every saved phone number for every contact exactly once and indexes it two ways:
     *  - by exact digit string, for an instant O(1) match on the common case
     *  - by its last [suffixBucketLen] digits, bucketed, so a contact saved with a country code
     *    (or a call log number recorded without one, or vice versa) still resolves in O(1)
     *    average time instead of a full linear scan.
     * A contact with multiple saved numbers (home/mobile/work) simply produces multiple index
     * entries all pointing at the same contactId/name/photo - so a call from any of them
     * resolves correctly.
     */
    private fun buildContactIndex(): Pair<Map<String, ContactMatch>, Map<String, MutableList<ContactMatch>>> {
        val exact = HashMap<String, ContactMatch>()
        val suffix = HashMap<String, MutableList<ContactMatch>>()

        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
            ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )

        try {
            contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection, null, null, null
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                val photoIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI)
                val numberIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                while (cursor.moveToNext()) {
                    val savedNumber = cursor.getString(numberIdx) ?: continue
                    val digits = normalizeNumberDigits(savedNumber).filter { it.isDigit() }
                    if (digits.isEmpty()) continue

                    val match = ContactMatch(
                        contactId = cursor.getLong(idIdx),
                        name = cursor.getString(nameIdx),
                        photoUri = cursor.getString(photoIdx),
                        savedDigits = digits
                    )

                    // Exact key: first contact to claim a given exact number wins - fine, since a
                    // genuine duplicate saved number across two different contacts is rare and
                    // ambiguous either way.
                    exact.putIfAbsent(digits, match)

                    if (digits.length >= suffixBucketLen) {
                        val key = digits.takeLast(suffixBucketLen)
                        suffix.getOrPut(key) { mutableListOf() }.add(match)
                    }
                }
            }
        } catch (_: Exception) {
            // READ_CONTACTS not granted, or provider unavailable - resolve nothing, fail safe.
        }

        // Also index backed up contacts so calls with them resolve to their contactId/name
        val backedUpMap = ContactsHiderManager.getBackedUpContacts(prefs)
        for ((idStr, contact) in backedUpMap) {
            val contactId = idStr.toLongOrNull() ?: 0L
            for (number in contact.phoneNumbers) {
                val digits = normalizeNumberDigits(number).filter { it.isDigit() }
                if (digits.isEmpty()) continue
                val match = ContactMatch(
                    contactId = contactId,
                    name = contact.name,
                    photoUri = contact.photoUri,
                    savedDigits = digits
                )
                exact.putIfAbsent(digits, match)
                if (digits.length >= suffixBucketLen) {
                    val key = digits.takeLast(suffixBucketLen)
                    suffix.getOrPut(key) { mutableListOf() }.add(match)
                }
            }
        }

        return exact to suffix
    }

    private fun resolveContact(
        digits: String,
        exactIndex: Map<String, ContactMatch>,
        suffixIndex: Map<String, MutableList<ContactMatch>>
    ): ContactMatch? {
        if (digits.isEmpty()) return null

        exactIndex[digits]?.let { return it }

        if (digits.length < suffixBucketLen) return null
        val bucket = suffixIndex[digits.takeLast(suffixBucketLen)] ?: return null

        // Bucketing only guarantees the last 7 digits match. Re-verify each candidate with the
        // real numbersLikelyMatch rule (using the candidate's own saved digit string) before
        // accepting it, so e.g. an 8-digit number can't wrongly match a 10-digit saved number
        // that merely happens to share the same last-7-digit bucket.
        for (candidate in bucket) {
            if (numbersLikelyMatch(digits, candidate.savedDigits)) return candidate
        }
        return null
    }

    /**
     * Deletes call log entries from numbers that aren't saved contacts, once they're older than
     * the configured "Auto Delete Unknown No in call log" threshold - but only entries whose call
     * date is at/after [PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_ENABLED_AT], i.e. from
     * *after* the feature was turned on. This is what guarantees existing call history is never
     * touched by turning the feature on: anything older than that timestamp is never considered
     * for deletion, no matter how old or how "unknown" it is.
     */
    private fun pruneAutoDeletedUnknownCalls(
        exactIndex: Map<String, ContactMatch>,
        suffixIndex: Map<String, MutableList<ContactMatch>>
    ) {
        if (!prefs.getBoolean(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_ENABLED, false)) return
        val enabledAt = prefs.getLong(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_ENABLED_AT, 0L)
        if (enabledAt <= 0L) return // safety: never prune anything unless we know exactly when this was turned on

        val amount = prefs.getInt(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_VALUE, 1).coerceAtLeast(1)
        val unit = prefs.getString(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_UNIT, "days") ?: "days"
        val thresholdMillis = amount.toLong() * if (unit == "hours") 3_600_000L else 86_400_000L
        val cutoff = System.currentTimeMillis() - thresholdMillis
        if (cutoff <= enabledAt) return // the threshold window hasn't elapsed yet since it was turned on

        try {
            contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.DATE),
                "${CallLog.Calls.DATE} >= ? AND ${CallLog.Calls.DATE} < ?",
                arrayOf(enabledAt.toString(), cutoff.toString()),
                null
            )?.use { cursor ->
                val numberIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER)
                val dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE)
                while (cursor.moveToNext()) {
                    val number = cursor.getString(numberIdx) ?: continue
                    val date = cursor.getLong(dateIdx)
                    val digits = number.filter { it.isDigit() }
                    val match = resolveContact(digits, exactIndex, suffixIndex)
                    if (match == null) {
                        try {
                            contentResolver.delete(
                                CallLog.Calls.CONTENT_URI,
                                "${CallLog.Calls.NUMBER} = ? AND ${CallLog.Calls.DATE} = ?",
                                arrayOf(number, date.toString())
                            )
                        } catch (_: Exception) {}
                    }
                }
            }
        } catch (_: Exception) {}
    }

    override fun deleteCallLog(entry: CallLogEntry): Boolean {
        return deleteCallLogs(listOf(entry))
    }

    override fun deleteCallLogs(entries: Collection<CallLogEntry>): Boolean {
        if (entries.isEmpty()) return true
        if (!com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager.isCallLogAccessAllowed(context)) return false
        return try {
            val allIds = entries.flatMap { it.callIds }.filter { it > 0 }.distinct()
            if (allIds.isNotEmpty()) {
                allIds.chunked(500).forEach { chunk ->
                    val inClause = chunk.joinToString(",")
                    contentResolver.delete(
                        CallLog.Calls.CONTENT_URI,
                        "${CallLog.Calls._ID} IN ($inClause)",
                        null
                    )
                }
            }

            // Also delete by number and dates as a guarantee / fallback for un-indexed rows
            for (entry in entries) {
                val targetDates = (entry.dates + entry.date).distinct()
                targetDates.chunked(100).forEach { dateChunk ->
                    val placeholders = dateChunk.map { "?" }.joinToString(",")
                    val args = (listOf(entry.number) + dateChunk.map { it.toString() }).toTypedArray()
                    contentResolver.delete(
                        CallLog.Calls.CONTENT_URI,
                        "${CallLog.Calls.NUMBER} = ? AND ${CallLog.Calls.DATE} IN ($placeholders)",
                        args
                    )
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}

private const val DAY_MS = 86_400_000L
