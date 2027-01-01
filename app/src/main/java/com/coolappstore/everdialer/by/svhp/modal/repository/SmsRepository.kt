package com.coolappstore.everdialer.by.svhp.modal.repository

import android.Manifest
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.provider.Telephony
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsAttachmentInput
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsPduBuilder
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsPrepResult
import com.coolappstore.everdialer.by.svhp.controller.sms.SmsEventBus
import com.coolappstore.everdialer.by.svhp.controller.sms.SmsStatusReceiver
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.SmsCache
import com.coolappstore.everdialer.by.svhp.view.components.ChatVoicePlayer
import com.coolappstore.everdialer.by.svhp.modal.data.MmsPart
import com.coolappstore.everdialer.by.svhp.modal.data.SmsConversation
import com.coolappstore.everdialer.by.svhp.modal.data.SmsMessage
import com.coolappstore.everdialer.by.svhp.modal.`interface`.ISmsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

class SmsRepository(
    private val context: Context,
    private val contentResolver: ContentResolver
) : ISmsRepository {

    companion object {
        private val CONVERSATIONS_URI = Uri.parse("content://mms-sms/conversations?simple=true")
        private val CANONICAL_ADDRESSES_URI = Uri.parse("content://mms-sms/canonical-addresses")
        private val MMS_PART_URI = Uri.parse("content://mms/part")
        private const val PDU_HEADER_FROM = 137
        private const val PDU_HEADER_TO = 151
        private val NON_DIGIT_PLUS_REGEX = Regex("[^0-9+]")
        private val statusRequestCodeCounter = AtomicInteger(1000)
    }

    // In-memory cache for contact resolution: phone number -> (displayName, photoUri)
    // Caches both positive matches and negative lookups (null, null) to eliminate repeated IPC queries
    private val NO_CONTACT = Pair<String?, String?>(null, null)
    private val contactLookupCache = ConcurrentHashMap<String, Pair<String?, String?>>()
    private val threadAddressCache = ConcurrentHashMap<Long, String>()
    private val mmsAddressCache = ConcurrentHashMap<Long, String>()
    private val sendSmsMutex = Mutex()
    private var lastSentTimestampMs = 0L
    private val localFallbackSentMessages = ConcurrentHashMap<Long, MutableList<SmsMessage>>()
    private val fallbackIdCounter = AtomicInteger(1)

    private var contactsObserverRegistered = false
    private val contactsObserver = object : android.database.ContentObserver(
        android.os.Handler(android.os.Looper.getMainLooper())
    ) {
        override fun onChange(selfChange: Boolean) {
            contactLookupCache.clear()
        }
    }

    private fun ensureContactObserver() {
        if (!contactsObserverRegistered) {
            try {
                contentResolver.registerContentObserver(
                    ContactsContract.Contacts.CONTENT_URI,
                    true,
                    contactsObserver
                )
                contactsObserverRegistered = true
            } catch (_: Throwable) {}
        }
    }

    private fun ensureContactCache() {
        ensureContactObserver()
        if (contactLookupCache.isNotEmpty()) return
        try {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.PHOTO_URI
            )
            contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                val numCol = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val nameCol = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val photoCol = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)
                while (cursor.moveToNext()) {
                    val rawNum = if (numCol >= 0) cursor.getString(numCol) else null
                    val name = if (nameCol >= 0) cursor.getString(nameCol) else null
                    val photo = if (photoCol >= 0) cursor.getString(photoCol) else null
                    if (!rawNum.isNullOrBlank() && !name.isNullOrBlank()) {
                        val pair = Pair<String?, String?>(name, photo)
                        contactLookupCache[rawNum] = pair
                        val normalized = rawNum.replace("[^0-9+]".toRegex(), "")
                        if (normalized.isNotBlank()) {
                            contactLookupCache[normalized] = pair
                            if (normalized.length >= 7) {
                                contactLookupCache[normalized.takeLast(7)] = pair
                            }
                        }
                    }
                }
            }
        } catch (_: Throwable) {}
    }

    private fun hasReadSmsPermission(): Boolean =
        com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager.isSmsAccessAllowed(context) &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED

    private fun hasSendSmsPermission(): Boolean =
        com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager.isSmsAccessAllowed(context) &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

    /**
     * Map all canonical recipient IDs to their raw phone numbers/addresses.
     */
    private fun getCanonicalAddresses(): Map<Long, String> {
        val map = mutableMapOf<Long, String>()
        try {
            contentResolver.query(
                CANONICAL_ADDRESSES_URI,
                arrayOf("_id", "address"),
                null,
                null,
                null
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex("_id")
                val addrIdx = cursor.getColumnIndex("address")
                while (cursor.moveToNext()) {
                    if (idIdx >= 0 && addrIdx >= 0) {
                        val id = cursor.getLong(idIdx)
                        val address = cursor.getString(addrIdx) ?: ""
                        map[id] = address
                    }
                }
            }
        } catch (_: Throwable) {
            // Permission or provider unavailable
        }
        return map
    }

    override suspend fun getConversations(): List<SmsConversation> = withContext(Dispatchers.IO) {
        if (!hasReadSmsPermission()) return@withContext emptyList()
        ensureContactCache()

        val canonicalMap = getCanonicalAddresses()
        val result = mutableListOf<SmsConversation>()

        try {
            val projection = arrayOf(
                Telephony.Threads._ID,
                Telephony.Threads.DATE,
                Telephony.Threads.MESSAGE_COUNT,
                Telephony.Threads.RECIPIENT_IDS,
                Telephony.Threads.SNIPPET,
                Telephony.Threads.READ,
                Telephony.Threads.TYPE
            )

            contentResolver.query(
                CONVERSATIONS_URI,
                projection,
                null,
                null,
                "${Telephony.Threads.DATE} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndex(Telephony.Threads._ID)
                val dateCol = cursor.getColumnIndex(Telephony.Threads.DATE)
                val msgCountCol = cursor.getColumnIndex(Telephony.Threads.MESSAGE_COUNT)
                val recipientIdsCol = cursor.getColumnIndex(Telephony.Threads.RECIPIENT_IDS)
                val snippetCol = cursor.getColumnIndex(Telephony.Threads.SNIPPET)
                val readCol = cursor.getColumnIndex(Telephony.Threads.READ)

                while (cursor.moveToNext()) {
                    val threadId = if (idCol >= 0) cursor.getLong(idCol) else continue
                    val msgCount = if (msgCountCol >= 0) cursor.getInt(msgCountCol) else 1
                    if (msgCount <= 0) continue
                    var date = if (dateCol >= 0) cursor.getLong(dateCol) else 0L
                    // Normalise timestamp: MMS dates in seconds vs SMS in ms
                    if (date > 0 && date < 1000000000000L) {
                        date *= 1000L
                    }

                    val rawRecipientIds = if (recipientIdsCol >= 0) cursor.getString(recipientIdsCol) ?: "" else ""
                    val recipientIds = rawRecipientIds.split(" ")
                        .mapNotNull { it.trim().toLongOrNull() }

                    val addresses = recipientIds.mapNotNull { canonicalMap[it] }.filter { it.isNotBlank() }
                    var primaryAddress = addresses.firstOrNull() ?: ""

                    // If canonical address table didn't have the address, resolve from latest SMS/MMS in this thread
                    if (primaryAddress.isBlank()) {
                        primaryAddress = resolveAddressForThread(threadId)
                    } else {
                        threadAddressCache[threadId] = primaryAddress
                    }

                    val isRead = if (readCol >= 0) cursor.getInt(readCol) == 1 else true
                    val snippet = if (snippetCol >= 0) cursor.getString(snippetCol) ?: "" else ""

                    // Resolve contact details (and all participants for group MMS)
                    val contactInfo = resolveContact(primaryAddress)
                    val resolvedName = resolveGroupDisplayName(addresses, contactInfo?.first)
                    val unreadCount = if (!isRead) 1 else 0

                    result.add(
                        SmsConversation(
                            threadId = threadId,
                            address = primaryAddress,
                            contactName = resolvedName,
                            photoUri = contactInfo?.second,
                            snippet = snippet,
                            date = date,
                            unreadCount = unreadCount,
                            isRead = isRead,
                            recipientIds = recipientIds,
                            allAddresses = addresses
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            // Fallback for custom ROMs where mms-sms/conversations?simple=true is restricted
            return@withContext fallbackGetConversations()
        }

        if (result.isEmpty()) {
            return@withContext fallbackGetConversations()
        }

        fillMissingSnippets(result)
        result.filter { it.address.isNotBlank() || it.snippet.isNotBlank() }
    }

    override suspend fun getConversationsPaged(limit: Int?): List<SmsConversation> = withContext(Dispatchers.IO) {
        if (!hasReadSmsPermission()) return@withContext emptyList()
        ensureContactCacheFast()

        val canonicalMap = getCanonicalAddresses()
        val result = ArrayList<SmsConversation>(limit ?: 64)
        val unresolvedIndices = ArrayList<Int>()
        val unresolvedThreadIds = ArrayList<Long>()

        try {
            val projection = arrayOf(
                Telephony.Threads._ID,
                Telephony.Threads.DATE,
                Telephony.Threads.MESSAGE_COUNT,
                Telephony.Threads.RECIPIENT_IDS,
                Telephony.Threads.SNIPPET,
                Telephony.Threads.READ,
                Telephony.Threads.TYPE
            )

            val cursor = if (limit != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    val args = android.os.Bundle().apply {
                        putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, "${Telephony.Threads.DATE} DESC")
                        putInt(ContentResolver.QUERY_ARG_LIMIT, limit)
                    }
                    contentResolver.query(CONVERSATIONS_URI, projection, args, null)
                } catch (_: Throwable) {
                    contentResolver.query(CONVERSATIONS_URI, projection, null, null, "${Telephony.Threads.DATE} DESC")
                }
            } else {
                contentResolver.query(CONVERSATIONS_URI, projection, null, null, "${Telephony.Threads.DATE} DESC")
            }

            cursor?.use { c ->
                val idCol = c.getColumnIndex(Telephony.Threads._ID)
                val dateCol = c.getColumnIndex(Telephony.Threads.DATE)
                val msgCountCol = c.getColumnIndex(Telephony.Threads.MESSAGE_COUNT)
                val recipientIdsCol = c.getColumnIndex(Telephony.Threads.RECIPIENT_IDS)
                val snippetCol = c.getColumnIndex(Telephony.Threads.SNIPPET)
                val readCol = c.getColumnIndex(Telephony.Threads.READ)

                while (c.moveToNext()) {
                    if (limit != null && result.size >= limit) break
                    val threadId = if (idCol >= 0) c.getLong(idCol) else continue
                    val msgCount = if (msgCountCol >= 0) c.getInt(msgCountCol) else 1
                    if (msgCount <= 0) continue
                    var date = if (dateCol >= 0) c.getLong(dateCol) else 0L
                    if (date > 0 && date < 1000000000000L) {
                        date *= 1000L
                    }

                    val rawRecipientIds = if (recipientIdsCol >= 0) c.getString(recipientIdsCol) ?: "" else ""
                    val recipientIds = if (rawRecipientIds.isBlank()) emptyList() else {
                        rawRecipientIds.split(" ").mapNotNull { it.trim().toLongOrNull() }
                    }

                    val addresses = recipientIds.mapNotNull { canonicalMap[it] }.filter { it.isNotBlank() }
                    val primaryAddress = addresses.firstOrNull() ?: ""
                    val isRead = if (readCol >= 0) c.getInt(readCol) == 1 else true
                    val snippet = if (snippetCol >= 0) c.getString(snippetCol) ?: "" else ""

                    if (primaryAddress.isBlank()) {
                        val cachedAddr = threadAddressCache[threadId]
                        if (!cachedAddr.isNullOrBlank()) {
                            val contactInfo = resolveContactFast(cachedAddr)
                            result.add(
                                SmsConversation(
                                    threadId = threadId,
                                    address = cachedAddr,
                                    contactName = contactInfo?.first,
                                    photoUri = contactInfo?.second,
                                    snippet = snippet,
                                    date = date,
                                    unreadCount = if (!isRead) 1 else 0,
                                    isRead = isRead,
                                    recipientIds = recipientIds,
                                    allAddresses = listOf(cachedAddr)
                                )
                            )
                        } else {
                            unresolvedIndices.add(result.size)
                            unresolvedThreadIds.add(threadId)
                            result.add(
                                SmsConversation(
                                    threadId = threadId,
                                    address = "",
                                    contactName = null,
                                    photoUri = null,
                                    snippet = snippet,
                                    date = date,
                                    unreadCount = if (!isRead) 1 else 0,
                                    isRead = isRead,
                                    recipientIds = recipientIds,
                                    allAddresses = emptyList()
                                )
                            )
                        }
                    } else {
                        threadAddressCache[threadId] = primaryAddress
                        val contactInfo = resolveContactFast(primaryAddress)
                        val resolvedName = resolveGroupDisplayName(addresses, contactInfo?.first)
                        result.add(
                            SmsConversation(
                                threadId = threadId,
                                address = primaryAddress,
                                contactName = resolvedName,
                                photoUri = contactInfo?.second,
                                snippet = snippet,
                                date = date,
                                unreadCount = if (!isRead) 1 else 0,
                                isRead = isRead,
                                recipientIds = recipientIds,
                                allAddresses = addresses
                            )
                        )
                    }
                }
            }

            if (unresolvedThreadIds.isNotEmpty()) {
                val batchAddresses = resolveAddressesBatch(unresolvedThreadIds)
                for (i in unresolvedIndices.indices) {
                    val idx = unresolvedIndices[i]
                    val tid = unresolvedThreadIds[i]
                    val addr = batchAddresses[tid] ?: continue
                    val contactInfo = resolveContactFast(addr)
                    result[idx] = result[idx].copy(
                        address = addr,
                        contactName = contactInfo?.first,
                        photoUri = contactInfo?.second,
                        allAddresses = listOf(addr)
                    )
                }
            }
        } catch (_: Throwable) {
            return@withContext fallbackGetConversationsPaged(limit)
        }

        if (result.isEmpty()) {
            return@withContext fallbackGetConversationsPaged(limit)
        }

        fillMissingSnippets(result)
        result.filter { it.address.isNotBlank() || it.snippet.isNotBlank() }
    }

    private fun ensureContactCacheFast() {
        ensureContactObserver()
        if (contactLookupCache.isNotEmpty()) return
        try {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.PHOTO_URI
            )
            contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                val numCol = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val nameCol = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val photoCol = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)
                while (cursor.moveToNext()) {
                    val rawNum = if (numCol >= 0) cursor.getString(numCol) else null
                    val name = if (nameCol >= 0) cursor.getString(nameCol) else null
                    val photo = if (photoCol >= 0) cursor.getString(photoCol) else null
                    if (!rawNum.isNullOrBlank() && !name.isNullOrBlank()) {
                        val pair = Pair<String?, String?>(name, photo)
                        contactLookupCache[rawNum] = pair
                        val normalized = NON_DIGIT_PLUS_REGEX.replace(rawNum, "")
                        if (normalized.isNotBlank()) {
                            contactLookupCache[normalized] = pair
                            if (normalized.length >= 7) {
                                contactLookupCache[normalized.takeLast(7)] = pair
                            }
                        }
                    }
                }
            }
        } catch (_: Throwable) {}
    }

    private fun resolveGroupDisplayName(addresses: List<String>, primaryName: String?): String? {
        if (addresses.size <= 1) return primaryName
        val names = addresses.map { addr ->
            resolveContactFast(addr)?.first?.takeIf { it.isNotBlank() } ?: addr
        }.distinct()
        return names.joinToString(", ").takeIf { it.isNotBlank() } ?: primaryName
    }

    private fun resolveContactFast(phoneNumber: String): Pair<String, String?>? {
        if (phoneNumber.isBlank()) return null
        contactLookupCache[phoneNumber]?.let {
            return if (it.first != null) Pair(it.first!!, it.second) else null
        }
        if (phoneNumber.any { it.isLetter() }) {
            contactLookupCache[phoneNumber] = NO_CONTACT
            return null
        }
        val normalized = NON_DIGIT_PLUS_REGEX.replace(phoneNumber, "")
        if (normalized.isNotBlank()) {
            contactLookupCache[normalized]?.let {
                return if (it.first != null) Pair(it.first!!, it.second) else null
            }
            if (normalized.length >= 7) {
                contactLookupCache[normalized.takeLast(7)]?.let {
                    return if (it.first != null) Pair(it.first!!, it.second) else null
                }
            }
        }
        return resolveContact(phoneNumber)
    }

    private fun resolveAddressesBatch(threadIds: List<Long>): Map<Long, String> {
        val resolved = HashMap<Long, String>(threadIds.size)
        for (chunk in threadIds.chunked(200)) {
            try {
                val inClause = chunk.joinToString(",")
                contentResolver.query(
                    Telephony.Sms.CONTENT_URI,
                    arrayOf(Telephony.Sms.THREAD_ID, Telephony.Sms.ADDRESS),
                    "${Telephony.Sms.THREAD_ID} IN ($inClause)",
                    null,
                    "${Telephony.Sms.DATE} DESC"
                )?.use { cursor ->
                    val tidIdx = cursor.getColumnIndex(Telephony.Sms.THREAD_ID)
                    val addrIdx = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                    while (cursor.moveToNext()) {
                        val tid = cursor.getLong(tidIdx)
                        if (!resolved.containsKey(tid)) {
                            val addr = cursor.getString(addrIdx) ?: ""
                            if (addr.isNotBlank()) {
                                resolved[tid] = addr
                                threadAddressCache[tid] = addr
                            }
                        }
                    }
                }
            } catch (_: Throwable) {}
        }
        return resolved
    }

    private fun fallbackGetConversationsPaged(limit: Int?): List<SmsConversation> {
        val conversationsMap = LinkedHashMap<Long, SmsConversation>()
        try {
            val projection = arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.THREAD_ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.READ
            )
            contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                projection,
                null,
                null,
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                val threadIdCol = cursor.getColumnIndex(Telephony.Sms.THREAD_ID)
                val addressCol = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyCol = cursor.getColumnIndex(Telephony.Sms.BODY)
                val dateCol = cursor.getColumnIndex(Telephony.Sms.DATE)
                val readCol = cursor.getColumnIndex(Telephony.Sms.READ)
                while (cursor.moveToNext()) {
                    val threadId = cursor.getLong(threadIdCol)
                    if (!conversationsMap.containsKey(threadId)) {
                        if (limit != null && conversationsMap.size >= limit) break
                        val address = cursor.getString(addressCol) ?: ""
                        val body = cursor.getString(bodyCol) ?: ""
                        val date = cursor.getLong(dateCol)
                        val read = cursor.getInt(readCol)
                        val contact = resolveContactFast(address)
                        conversationsMap[threadId] = SmsConversation(
                            threadId = threadId,
                            address = address,
                            contactName = contact?.first,
                            photoUri = contact?.second,
                            snippet = body,
                            date = date,
                            unreadCount = if (read == 0) 1 else 0,
                            isRead = read == 1
                        )
                    }
                }
            }
        } catch (_: Throwable) {}
        return conversationsMap.values.sortedByDescending { it.date }
    }

    /**
     * Fallback method using Telephony.Sms directly if simple=true is empty or restricted.
     */
    private fun fallbackGetConversations(): List<SmsConversation> {
        val conversationsMap = mutableMapOf<Long, SmsConversation>()
        try {
            val projection = arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.THREAD_ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.READ
            )

            contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                projection,
                null,
                null,
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                val threadIdCol = cursor.getColumnIndex(Telephony.Sms.THREAD_ID)
                val addressCol = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyCol = cursor.getColumnIndex(Telephony.Sms.BODY)
                val dateCol = cursor.getColumnIndex(Telephony.Sms.DATE)
                val readCol = cursor.getColumnIndex(Telephony.Sms.READ)

                while (cursor.moveToNext()) {
                    val threadId = cursor.getLong(threadIdCol)
                    if (!conversationsMap.containsKey(threadId)) {
                        val address = cursor.getString(addressCol) ?: ""
                        val body = cursor.getString(bodyCol) ?: ""
                        val date = cursor.getLong(dateCol)
                        val read = cursor.getInt(readCol)
                        val contact = resolveContact(address)

                        conversationsMap[threadId] = SmsConversation(
                            threadId = threadId,
                            address = address,
                            contactName = contact?.first,
                            photoUri = contact?.second,
                            snippet = body,
                            date = date,
                            unreadCount = if (read == 0) 1 else 0,
                            isRead = read == 1
                        )
                    }
                }
            }
        } catch (_: Throwable) {
            // Ignore
        }
        return conversationsMap.values.sortedByDescending { it.date }
    }

    private fun resolveAddressForThread(threadId: Long): String {
        threadAddressCache[threadId]?.let { return it }
        try {
            contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                arrayOf(Telephony.Sms.ADDRESS),
                "${Telephony.Sms.THREAD_ID} = ?",
                arrayOf(threadId.toString()),
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val addr = cursor.getString(0) ?: ""
                    if (addr.isNotBlank()) {
                        threadAddressCache[threadId] = addr
                        return addr
                    }
                }
            }
        } catch (_: Throwable) {}
        return ""
    }

    /**
     * Resolves actual message snippets for conversations where [Telephony.Threads.SNIPPET] is blank
     * (common on certain OEMs, restored threads, or MMS/RCS threads).
     */
    private fun fillMissingSnippets(conversations: MutableList<SmsConversation>) {
        val missingIndices = ArrayList<Int>()
        for (i in conversations.indices) {
            if (conversations[i].snippet.isBlank() && conversations[i].threadId > 0L) {
                missingIndices.add(i)
            }
        }
        if (missingIndices.isEmpty()) return

        for (idx in missingIndices) {
            val conv = conversations[idx]
            val tid = conv.threadId
            val smsLatest = queryLatestSmsSnippetForThread(tid)
            val mmsLatest = queryLatestMmsForThread(tid)

            var resolvedSnippet = ""
            if (mmsLatest != null && (smsLatest == null || mmsLatest.second >= smsLatest.second)) {
                val (mmsId, _, subject) = mmsLatest
                resolvedSnippet = subject?.takeIf { it.isNotBlank() } ?: run {
                    val parts = getMmsPartsBatch(listOf(mmsId))[mmsId].orEmpty()
                    val textPart = parts.firstOrNull { it.contentType == "text/plain" && !it.text.isNullOrBlank() }?.text
                    when {
                        !textPart.isNullOrBlank() -> textPart
                        parts.any { it.isImage } -> "📷 Photo"
                        parts.any { it.isVideo } -> "🎥 Video"
                        parts.any { it.isAudio } -> "🎵 Audio"
                        smsLatest != null && smsLatest.first.isNotBlank() -> smsLatest.first
                        parts.isNotEmpty() -> "MMS"
                        else -> ""
                    }
                }
            } else if (smsLatest != null && smsLatest.first.isNotBlank()) {
                resolvedSnippet = smsLatest.first
            }

            if (resolvedSnippet.isNotBlank()) {
                conversations[idx] = conv.copy(snippet = resolvedSnippet)
            }
        }
    }

    private fun queryLatestSmsSnippetForThread(threadId: Long): Pair<String, Long>? {
        fun queryOne(selection: String): Pair<String, Long>? {
            try {
                val projection = arrayOf(Telephony.Sms.BODY, Telephony.Sms.DATE)
                val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    try {
                        val args = android.os.Bundle().apply {
                            putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                            putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, arrayOf(threadId.toString()))
                            putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, "${Telephony.Sms.DATE} DESC")
                            putInt(ContentResolver.QUERY_ARG_LIMIT, 1)
                        }
                        contentResolver.query(Telephony.Sms.CONTENT_URI, projection, args, null)
                    } catch (_: Throwable) {
                        contentResolver.query(
                            Telephony.Sms.CONTENT_URI,
                            projection,
                            selection,
                            arrayOf(threadId.toString()),
                            "${Telephony.Sms.DATE} DESC"
                        )
                    }
                } else {
                    contentResolver.query(
                        Telephony.Sms.CONTENT_URI,
                        projection,
                        selection,
                        arrayOf(threadId.toString()),
                        "${Telephony.Sms.DATE} DESC"
                    )
                }
                cursor?.use { c ->
                    if (c.moveToFirst()) {
                        val body = c.getString(0) ?: ""
                        val date = c.getLong(1)
                        return Pair(body, date)
                    }
                }
            } catch (_: Throwable) {}
            return null
        }

        val latest = queryOne("${Telephony.Sms.THREAD_ID} = ?")
        if (latest != null && latest.first.isNotBlank()) return latest
        return queryOne("${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.BODY} IS NOT NULL AND ${Telephony.Sms.BODY} != ''")
            ?: latest
    }

    private fun queryLatestMmsForThread(threadId: Long): Triple<Long, Long, String?>? {
        try {
            val projection = arrayOf(Telephony.Mms._ID, Telephony.Mms.DATE, Telephony.Mms.SUBJECT)
            val selection = "${Telephony.Mms.THREAD_ID} = ?"
            val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    val args = android.os.Bundle().apply {
                        putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                        putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, arrayOf(threadId.toString()))
                        putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, "${Telephony.Mms.DATE} DESC")
                        putInt(ContentResolver.QUERY_ARG_LIMIT, 1)
                    }
                    contentResolver.query(Telephony.Mms.CONTENT_URI, projection, args, null)
                } catch (_: Throwable) {
                    contentResolver.query(
                        Telephony.Mms.CONTENT_URI,
                        projection,
                        selection,
                        arrayOf(threadId.toString()),
                        "${Telephony.Mms.DATE} DESC"
                    )
                }
            } else {
                contentResolver.query(
                    Telephony.Mms.CONTENT_URI,
                    projection,
                    selection,
                    arrayOf(threadId.toString()),
                    "${Telephony.Mms.DATE} DESC"
                )
            }
            cursor?.use { c ->
                if (c.moveToFirst()) {
                    val mmsId = c.getLong(0)
                    var date = c.getLong(1)
                    if (date in 1..999999999999L) date *= 1000L
                    val subject = c.getString(2)
                    return Triple(mmsId, date, subject)
                }
            }
        } catch (_: Throwable) {}
        return null
    }

    override suspend fun getMessagesForThreadRecent(threadId: Long, limit: Int): List<SmsMessage> = withContext(Dispatchers.IO) {
        fetchMessagesForThreadInternal(threadId, limit.coerceAtLeast(1))
    }

    override suspend fun getMessagesForThread(threadId: Long): List<SmsMessage> = withContext(Dispatchers.IO) {
        fetchMessagesForThreadInternal(threadId, null)
    }

    private fun fetchMessagesForThreadInternal(threadId: Long, limit: Int?): List<SmsMessage> {
        if (!hasReadSmsPermission()) return emptyList()

        val messages = ArrayList<SmsMessage>(limit ?: 128)
        val sortOrder = if (limit != null) "${Telephony.Sms.DATE} DESC" else "${Telephony.Sms.DATE} ASC"

        // 1. Fetch SMS messages for thread
        try {
            val projection = arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.THREAD_ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.TYPE,
                Telephony.Sms.READ,
                Telephony.Sms.STATUS,
                Telephony.Sms.SUBSCRIPTION_ID
            )

            val cursor = if (limit != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    val args = android.os.Bundle().apply {
                        putString(ContentResolver.QUERY_ARG_SQL_SELECTION, "${Telephony.Sms.THREAD_ID} = ?")
                        putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, arrayOf(threadId.toString()))
                        putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, sortOrder)
                        putInt(ContentResolver.QUERY_ARG_LIMIT, limit)
                    }
                    contentResolver.query(Telephony.Sms.CONTENT_URI, projection, args, null)
                } catch (_: Throwable) {
                    contentResolver.query(
                        Telephony.Sms.CONTENT_URI,
                        projection,
                        "${Telephony.Sms.THREAD_ID} = ?",
                        arrayOf(threadId.toString()),
                        sortOrder
                    )
                }
            } else {
                contentResolver.query(
                    Telephony.Sms.CONTENT_URI,
                    projection,
                    "${Telephony.Sms.THREAD_ID} = ?",
                    arrayOf(threadId.toString()),
                    sortOrder
                )
            }

            cursor?.use { c ->
                val idCol = c.getColumnIndex(Telephony.Sms._ID)
                val threadCol = c.getColumnIndex(Telephony.Sms.THREAD_ID)
                val addrCol = c.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyCol = c.getColumnIndex(Telephony.Sms.BODY)
                val dateCol = c.getColumnIndex(Telephony.Sms.DATE)
                val typeCol = c.getColumnIndex(Telephony.Sms.TYPE)
                val readCol = c.getColumnIndex(Telephony.Sms.READ)
                val statusCol = c.getColumnIndex(Telephony.Sms.STATUS)
                val subIdCol = c.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID)

                var count = 0
                while (c.moveToNext()) {
                    if (limit != null && count >= limit) break
                    count++
                    val subId = if (subIdCol >= 0 && !c.isNull(subIdCol)) c.getInt(subIdCol) else null
                    messages.add(
                        SmsMessage(
                            id = c.getLong(idCol),
                            threadId = c.getLong(threadCol),
                            address = c.getString(addrCol) ?: "",
                            body = c.getString(bodyCol) ?: "",
                            date = c.getLong(dateCol),
                            type = c.getInt(typeCol),
                            isRead = c.getInt(readCol) == 1,
                            isMms = false,
                            deliveryStatus = if (statusCol >= 0) c.getInt(statusCol) else -1,
                            subId = subId
                        )
                    )
                }
            }
        } catch (_: Throwable) {}

        // 2. Fetch MMS messages for thread (metadata first, then batch parts)
        data class RawMms(
            val id: Long,
            val threadId: Long,
            val date: Long,
            val msgType: Int,
            val isRead: Boolean,
            val subject: String?,
            val subId: Int?
        )
        val rawMmsList = ArrayList<RawMms>()
        try {
            val mmsProjection = arrayOf(
                Telephony.Mms._ID,
                Telephony.Mms.THREAD_ID,
                Telephony.Mms.DATE,
                Telephony.Mms.MESSAGE_BOX,
                Telephony.Mms.READ,
                Telephony.Mms.SUBJECT,
                Telephony.Mms.SUBSCRIPTION_ID
            )
            val mmsSortOrder = if (limit != null) "${Telephony.Mms.DATE} DESC" else "${Telephony.Mms.DATE} ASC"

            val cursor = if (limit != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    val args = android.os.Bundle().apply {
                        putString(ContentResolver.QUERY_ARG_SQL_SELECTION, "${Telephony.Mms.THREAD_ID} = ?")
                        putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, arrayOf(threadId.toString()))
                        putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, mmsSortOrder)
                        putInt(ContentResolver.QUERY_ARG_LIMIT, limit)
                    }
                    contentResolver.query(Telephony.Mms.CONTENT_URI, mmsProjection, args, null)
                } catch (_: Throwable) {
                    contentResolver.query(
                        Telephony.Mms.CONTENT_URI,
                        mmsProjection,
                        "${Telephony.Mms.THREAD_ID} = ?",
                        arrayOf(threadId.toString()),
                        mmsSortOrder
                    )
                }
            } else {
                contentResolver.query(
                    Telephony.Mms.CONTENT_URI,
                    mmsProjection,
                    "${Telephony.Mms.THREAD_ID} = ?",
                    arrayOf(threadId.toString()),
                    mmsSortOrder
                )
            }

            cursor?.use { c ->
                val idCol = c.getColumnIndex(Telephony.Mms._ID)
                val threadCol = c.getColumnIndex(Telephony.Mms.THREAD_ID)
                val dateCol = c.getColumnIndex(Telephony.Mms.DATE)
                val boxCol = c.getColumnIndex(Telephony.Mms.MESSAGE_BOX)
                val readCol = c.getColumnIndex(Telephony.Mms.READ)
                val subjCol = c.getColumnIndex(Telephony.Mms.SUBJECT)
                val mmsSubIdCol = c.getColumnIndex(Telephony.Mms.SUBSCRIPTION_ID)

                var count = 0
                while (c.moveToNext()) {
                    if (limit != null && count >= limit) break
                    count++
                    val mmsId = c.getLong(idCol)
                    val rawDate = c.getLong(dateCol)
                    val date = if (rawDate in 1..999999999999L) rawDate * 1000L else rawDate
                    val box = c.getInt(boxCol)
                    val isRead = c.getInt(readCol) == 1
                    val subject = if (subjCol >= 0) c.getString(subjCol) else null
                    val mmsSubId = if (mmsSubIdCol >= 0 && !c.isNull(mmsSubIdCol)) c.getInt(mmsSubIdCol) else null
                    val msgType = when (box) {
                        Telephony.Mms.MESSAGE_BOX_INBOX -> Telephony.Sms.MESSAGE_TYPE_INBOX
                        Telephony.Mms.MESSAGE_BOX_OUTBOX -> Telephony.Sms.MESSAGE_TYPE_OUTBOX
                        Telephony.Mms.MESSAGE_BOX_FAILED -> Telephony.Sms.MESSAGE_TYPE_FAILED
                        else -> Telephony.Sms.MESSAGE_TYPE_SENT
                    }
                    rawMmsList.add(RawMms(mmsId, c.getLong(threadCol), date, msgType, isRead, subject, mmsSubId))
                }
            }
        } catch (_: Throwable) {}

        if (rawMmsList.isNotEmpty()) {
            val partsByMmsId = getMmsPartsBatch(rawMmsList.map { it.id })
            for (mms in rawMmsList) {
                val mmsAddress = if (mms.msgType == Telephony.Sms.MESSAGE_TYPE_INBOX) getMmsAddress(mms.id) else ""
                val parts = partsByMmsId[mms.id].orEmpty()
                val textBody = parts.firstOrNull { it.contentType == "text/plain" && !it.text.isNullOrBlank() }?.text
                    ?: mms.subject ?: ""
                messages.add(
                    SmsMessage(
                        id = mms.id,
                        threadId = mms.threadId,
                        address = mmsAddress,
                        body = textBody,
                        date = mms.date,
                        type = mms.msgType,
                        isRead = mms.isRead,
                        isMms = true,
                        subject = mms.subject,
                        parts = parts,
                        subId = mms.subId
                    )
                )
            }
        }

        // Merge any outgoing messages that succeeded via SmsManager when Telephony DB insert failed/delayed
        val fallbackList = localFallbackSentMessages[threadId]
        if (!fallbackList.isNullOrEmpty()) {
            synchronized(fallbackList) {
                val iterator = fallbackList.iterator()
                while (iterator.hasNext()) {
                    val fb = iterator.next()
                    val matchedInDb = messages.any { dbMsg ->
                        dbMsg.isOutgoing && !dbMsg.isMms &&
                            dbMsg.body == fb.body &&
                            kotlin.math.abs(dbMsg.date - fb.date) < 15_000L
                    }
                    if (matchedInDb) {
                        iterator.remove()
                    } else {
                        messages.add(fb)
                    }
                }
            }
        }

        // Sort combined SMS + MMS messages chronologically with deterministic _id tie-breaker.
        // Deduplicate strictly by (isMms, id) so repeated messages with identical text are never dropped.
        val sorted = messages.sortedWith(compareBy<SmsMessage> { it.date }.thenBy { it.id })
        val deduplicated = sorted.distinctBy { it.isMms to it.id }
        return if (limit != null && deduplicated.size > limit) {
            deduplicated.takeLast(limit)
        } else {
            deduplicated
        }
    }

    private fun getMmsAddress(mmsId: Long): String {
        mmsAddressCache[mmsId]?.let { return it }
        try {
            val uri = Telephony.Mms.CONTENT_URI.buildUpon()
                .appendPath(mmsId.toString())
                .appendPath("addr")
                .build()

            contentResolver.query(
                uri,
                arrayOf(Telephony.Mms.Addr.ADDRESS, Telephony.Mms.Addr.TYPE),
                "${Telephony.Mms.Addr.TYPE} = $PDU_HEADER_FROM",
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val addrIdx = cursor.getColumnIndex(Telephony.Mms.Addr.ADDRESS)
                    if (addrIdx >= 0) {
                        val addr = cursor.getString(addrIdx)
                        if (!addr.isNullOrBlank() && !addr.contains("insert-address-token")) {
                            mmsAddressCache[mmsId] = addr
                            return addr
                        }
                    }
                }
            }
        } catch (_: Throwable) {}
        mmsAddressCache[mmsId] = ""
        return ""
    }

    private fun getMmsPartsBatch(mmsIds: List<Long>): Map<Long, List<MmsPart>> {
        if (mmsIds.isEmpty()) return emptyMap()
        val result = HashMap<Long, MutableList<MmsPart>>(mmsIds.size)
        for (chunk in mmsIds.chunked(200)) {
            try {
                val inClause = chunk.joinToString(",")
                contentResolver.query(
                    MMS_PART_URI,
                    arrayOf(
                        Telephony.Mms.Part._ID,
                        Telephony.Mms.Part.MSG_ID,
                        Telephony.Mms.Part.CONTENT_TYPE,
                        Telephony.Mms.Part.TEXT,
                        Telephony.Mms.Part.NAME,
                        Telephony.Mms.Part.CONTENT_LOCATION
                    ),
                    "${Telephony.Mms.Part.MSG_ID} IN ($inClause)",
                    null,
                    null
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndex(Telephony.Mms.Part._ID)
                    val msgIdCol = cursor.getColumnIndex(Telephony.Mms.Part.MSG_ID)
                    val ctCol = cursor.getColumnIndex(Telephony.Mms.Part.CONTENT_TYPE)
                    val textCol = cursor.getColumnIndex(Telephony.Mms.Part.TEXT)
                    val nameCol = cursor.getColumnIndex(Telephony.Mms.Part.NAME)
                    val clCol = cursor.getColumnIndex(Telephony.Mms.Part.CONTENT_LOCATION)

                    while (cursor.moveToNext()) {
                        val partId = cursor.getLong(idCol)
                        val mmsId = cursor.getLong(msgIdCol)
                        val contentType = cursor.getString(ctCol) ?: "*/*"
                        var text = cursor.getString(textCol)
                        val fileName = (if (nameCol >= 0) cursor.getString(nameCol) else null)
                            ?.takeIf { it.isNotBlank() }
                            ?: (if (clCol >= 0) cursor.getString(clCol) else null)?.takeIf { it.isNotBlank() }

                        if (contentType == "text/plain" && text == null) {
                            text = readPartText(partId)
                        }

                        val uriString = if (contentType != "text/plain" && contentType != "application/smil") {
                            "content://mms/part/$partId"
                        } else null

                        result.getOrPut(mmsId) { ArrayList() }.add(
                            MmsPart(
                                id = partId,
                                messageId = mmsId,
                                contentType = contentType,
                                uri = uriString,
                                text = text,
                                fileName = fileName
                            )
                        )
                    }
                }
            } catch (_: Throwable) {}
        }
        return result
    }

    private fun getMmsParts(mmsId: Long): List<MmsPart> = getMmsPartsBatch(listOf(mmsId))[mmsId].orEmpty()

    private fun readPartText(partId: Long): String? {
        val partUri = Uri.parse("content://mms/part/$partId")
        return try {
            contentResolver.openInputStream(partUri)?.use { stream ->
                BufferedReader(InputStreamReader(stream, "UTF-8")).use { reader ->
                    reader.readText()
                }
            }
        } catch (_: Throwable) {
            null
        }
    }

    override suspend fun getOrCreateThreadId(address: String): Long = withContext(Dispatchers.IO) {
        try {
            Telephony.Threads.getOrCreateThreadId(context, address)
        } catch (_: Throwable) {
            -1L
        }
    }

    override suspend fun sendSms(address: String, body: String, subId: Int?): Boolean = withContext(Dispatchers.IO) {
        if (address.isBlank() || body.isBlank()) return@withContext false
        if (!hasSendSmsPermission()) return@withContext false

        sendSmsMutex.withLock {
            val prefs = try {
                GlobalContext.get().getOrNull<PreferenceManager>() ?: PreferenceManager(context)
            } catch (_: Throwable) {
                PreferenceManager(context)
            }
            val requestDeliveryReport = prefs.getBoolean(PreferenceManager.KEY_SMS_DELIVERY_REPORTS, true)

            var threadId = try {
                Telephony.Threads.getOrCreateThreadId(context, address).takeIf { it > 0 }
            } catch (_: Throwable) {
                null
            }

            val sentTime = maxOf(System.currentTimeMillis(), lastSentTimestampMs + 1L)
            lastSentTimestampMs = sentTime

            // Persist into Telephony provider first so sent/delivery PendingIntents can update this exact row
            val values = ContentValues().apply {
                put(Telephony.Sms.ADDRESS, address)
                put(Telephony.Sms.BODY, body)
                put(Telephony.Sms.DATE, sentTime)
                put(Telephony.Sms.READ, 1)
                put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_OUTBOX)
                put(
                    Telephony.Sms.STATUS,
                    if (requestDeliveryReport) Telephony.Sms.STATUS_PENDING else Telephony.Sms.STATUS_NONE
                )
                if (threadId != null && threadId > 0) {
                    put(Telephony.Sms.THREAD_ID, threadId)
                }
                if (subId != null && subId >= 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    put(Telephony.Sms.SUBSCRIPTION_ID, subId)
                }
            }

            val insertedUri: Uri? = try {
                contentResolver.insert(Telephony.Sms.CONTENT_URI, values)
            } catch (_: Throwable) {
                // Handled gracefully if app is not currently set as default SMS app
                null
            }

            if (threadId == null && insertedUri != null) {
                threadId = try {
                    contentResolver.query(insertedUri, arrayOf(Telephony.Sms.THREAD_ID), null, null, null)?.use { c ->
                        if (c.moveToFirst()) c.getLong(0).takeIf { it > 0 } else null
                    }
                } catch (_: Throwable) {
                    null
                }
            }

            try {
                val smsManager: SmsManager = if (subId != null && subId >= 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(SmsManager::class.java).createForSubscriptionId(subId)
                } else if (subId != null && subId >= 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    @Suppress("DEPRECATION")
                    SmsManager.getSmsManagerForSubscriptionId(subId)
                } else {
                    @Suppress("DEPRECATION")
                    SmsManager.getDefault()
                }

                val parts = smsManager.divideMessage(body)
                val partCount = parts.size.coerceAtLeast(1)
                val messageToken = UUID.randomUUID().toString()
                val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0

                fun createStatusPendingIntent(action: String, partIndex: Int): PendingIntent {
                    val intent = Intent(context, SmsStatusReceiver::class.java).apply {
                        this.action = action
                        if (insertedUri != null) {
                            data = insertedUri
                        }
                        putExtra(SmsStatusReceiver.EXTRA_MESSAGE_URI, insertedUri?.toString())
                        putExtra(SmsStatusReceiver.EXTRA_THREAD_ID, threadId ?: -1L)
                        putExtra(SmsStatusReceiver.EXTRA_ADDRESS, address)
                        putExtra(SmsStatusReceiver.EXTRA_PART_INDEX, partIndex)
                        putExtra(SmsStatusReceiver.EXTRA_PART_COUNT, partCount)
                        putExtra(SmsStatusReceiver.EXTRA_TOKEN, messageToken)
                    }
                    val reqCode = statusRequestCodeCounter.incrementAndGet() and 0x7FFFFFFF
                    return PendingIntent.getBroadcast(context, reqCode, intent, piFlags)
                }

                if (parts.size > 1) {
                    val sentIntents = ArrayList<PendingIntent>(parts.size)
                    val deliveryIntents = if (requestDeliveryReport) ArrayList<PendingIntent>(parts.size) else null
                    for (i in parts.indices) {
                        sentIntents.add(createStatusPendingIntent(SmsStatusReceiver.ACTION_SMS_SENT, i))
                        deliveryIntents?.add(createStatusPendingIntent(SmsStatusReceiver.ACTION_SMS_DELIVERED, i))
                    }
                    smsManager.sendMultipartTextMessage(address, null, parts, sentIntents, deliveryIntents)
                } else {
                    val sentPi = createStatusPendingIntent(SmsStatusReceiver.ACTION_SMS_SENT, 0)
                    val deliveryPi = if (requestDeliveryReport) {
                        createStatusPendingIntent(SmsStatusReceiver.ACTION_SMS_DELIVERED, 0)
                    } else null
                    smsManager.sendTextMessage(address, null, body, sentPi, deliveryPi)
                }

                if (insertedUri == null && threadId != null && threadId > 0) {
                    val fallbackList = localFallbackSentMessages.getOrPut(threadId) { mutableListOf() }
                    synchronized(fallbackList) {
                        fallbackList.add(
                            SmsMessage(
                                id = -100_000L - fallbackIdCounter.getAndIncrement(),
                                threadId = threadId,
                                address = address,
                                body = body,
                                date = sentTime,
                                type = Telephony.Sms.MESSAGE_TYPE_SENT,
                                isRead = true,
                                isMms = false,
                                deliveryStatus = if (requestDeliveryReport) Telephony.Sms.STATUS_PENDING else Telephony.Sms.STATUS_NONE,
                                subId = subId
                            )
                        )
                    }
                }

                true
            } catch (_: Throwable) {
                if (insertedUri != null) {
                    try {
                        val failValues = ContentValues().apply {
                            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_FAILED)
                            put(Telephony.Sms.STATUS, Telephony.Sms.STATUS_FAILED)
                        }
                        contentResolver.update(insertedUri, failValues, null, null)
                        contentResolver.notifyChange(Telephony.Sms.CONTENT_URI, null)
                        if (threadId != null && threadId > 0) {
                            SmsEventBus.notifyNewSms(threadId)
                        }
                    } catch (_: Throwable) {}
                }
                false
            }
        }
    }

    override suspend fun sendMms(
        address: String,
        body: String,
        attachments: List<MmsAttachmentInput>,
        subId: Int?
    ): String? = withContext(Dispatchers.IO) {
        if (address.isBlank() || (body.isBlank() && attachments.isEmpty())) {
            return@withContext "Nothing to send"
        }
        if (!hasSendSmsPermission()) {
            return@withContext "SMS permission required"
        }

        val prefs = try {
            GlobalContext.get().getOrNull<PreferenceManager>() ?: PreferenceManager(context)
        } catch (_: Throwable) {
            PreferenceManager(context)
        }
        val maxMmsSizeLabel = prefs.getString(PreferenceManager.KEY_SMS_MAX_MMS_SIZE, "300KB") ?: "300KB"
        val prepResult = MmsPduBuilder.prepareAndBuildSendReq(
            context = context,
            recipientAddress = address,
            textBody = body,
            attachments = attachments,
            maxSizeLabel = maxMmsSizeLabel
        )
        val successPrep = when (prepResult) {
            is MmsPrepResult.Error -> return@withContext prepResult.message
            is MmsPrepResult.Success -> prepResult
        }

        val threadId = try {
            Telephony.Threads.getOrCreateThreadId(context, address)
        } catch (_: Throwable) {
            null
        }

        val pduFile = java.io.File(
            context.filesDir,
            "mms_out_${System.currentTimeMillis()}_${statusRequestCodeCounter.incrementAndGet()}.pdu"
        )
        var insertedMmsUri: Uri? = null
        try {
            pduFile.writeBytes(successPrep.pduBytes)
            val pduUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", pduFile)
            listOf("com.android.mms.service", "com.android.phone").forEach { pkg ->
                runCatching {
                    context.grantUriPermission(pkg, pduUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }

            // Persist outgoing MMS row + parts into Telephony.Mms
            val nowSec = System.currentTimeMillis() / 1000L
            val mmsValues = ContentValues().apply {
                put(Telephony.Mms.MESSAGE_BOX, Telephony.Mms.MESSAGE_BOX_OUTBOX)
                put(Telephony.Mms.DATE, nowSec)
                put(Telephony.Mms.READ, 1)
                put(Telephony.Mms.SEEN, 1)
                put(Telephony.Mms.MESSAGE_TYPE, 128) // M-Send.req
                put(Telephony.Mms.MMS_VERSION, 18) // v1.2
                put(Telephony.Mms.CONTENT_TYPE, "application/vnd.wap.multipart.mixed")
                put(Telephony.Mms.TEXT_ONLY, 0)
                if (threadId != null && threadId > 0) {
                    put(Telephony.Mms.THREAD_ID, threadId)
                }
                if (subId != null && subId >= 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    put(Telephony.Mms.SUBSCRIPTION_ID, subId)
                }
            }
            insertedMmsUri = try {
                contentResolver.insert(Telephony.Mms.CONTENT_URI, mmsValues)
            } catch (_: Throwable) {
                null
            }

            val mmsId = insertedMmsUri?.lastPathSegment?.toLongOrNull()
            if (mmsId != null && mmsId > 0) {
                // Insert TO and FROM addresses
                val addrUri = Uri.parse("content://mms/$mmsId/addr")
                runCatching {
                    contentResolver.insert(addrUri, ContentValues().apply {
                        put(Telephony.Mms.Addr.ADDRESS, address)
                        put(Telephony.Mms.Addr.TYPE, PDU_HEADER_TO)
                        put(Telephony.Mms.Addr.CHARSET, 106)
                    })
                    contentResolver.insert(addrUri, ContentValues().apply {
                        put(Telephony.Mms.Addr.ADDRESS, "insert-address-token")
                        put(Telephony.Mms.Addr.TYPE, PDU_HEADER_FROM)
                        put(Telephony.Mms.Addr.CHARSET, 106)
                    })
                }

                // Insert text part if present + attachment parts
                val partUriBase = Uri.parse("content://mms/$mmsId/part")
                if (body.isNotBlank()) {
                    runCatching {
                        contentResolver.insert(partUriBase, ContentValues().apply {
                            put(Telephony.Mms.Part.CONTENT_TYPE, "text/plain")
                            put(Telephony.Mms.Part.CHARSET, 106)
                            put(Telephony.Mms.Part.TEXT, body)
                            put(Telephony.Mms.Part.NAME, "text.txt")
                        })
                    }
                }
                for (part in successPrep.parts) {
                    val insertedPartUri = runCatching {
                        contentResolver.insert(partUriBase, ContentValues().apply {
                            put(Telephony.Mms.Part.CONTENT_TYPE, part.mimeType)
                            put(Telephony.Mms.Part.NAME, part.fileName)
                            put(Telephony.Mms.Part.CONTENT_LOCATION, part.fileName)
                        })
                    }.getOrNull()
                    if (insertedPartUri != null) {
                        runCatching {
                            contentResolver.openOutputStream(insertedPartUri)?.use { outStream ->
                                outStream.write(part.bytes)
                            }
                        }
                    }
                }
            }

            val smsManager: SmsManager = if (subId != null && subId >= 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java).createForSubscriptionId(subId)
            } else if (subId != null && subId >= 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                @Suppress("DEPRECATION")
                SmsManager.getSmsManagerForSubscriptionId(subId)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }

            val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val sentIntent = Intent(context, SmsStatusReceiver::class.java).apply {
                action = SmsStatusReceiver.ACTION_MMS_SENT
                if (insertedMmsUri != null) {
                    data = insertedMmsUri
                }
                putExtra(SmsStatusReceiver.EXTRA_MESSAGE_URI, insertedMmsUri?.toString())
                putExtra(SmsStatusReceiver.EXTRA_THREAD_ID, threadId ?: -1L)
                putExtra(SmsStatusReceiver.EXTRA_ADDRESS, address)
                putExtra(SmsStatusReceiver.EXTRA_PDU_PATH, pduFile.absolutePath)
            }
            val reqCode = statusRequestCodeCounter.incrementAndGet() and 0x7FFFFFFF
            val sentPi = PendingIntent.getBroadcast(context, reqCode, sentIntent, piFlags)

            smsManager.sendMultimediaMessage(context, pduUri, null, null, sentPi)
            null
        } catch (t: Throwable) {
            runCatching { pduFile.delete() }
            if (insertedMmsUri != null) {
                runCatching {
                    contentResolver.update(
                        insertedMmsUri,
                        ContentValues().apply { put(Telephony.Mms.MESSAGE_BOX, Telephony.Mms.MESSAGE_BOX_FAILED) },
                        null,
                        null
                    )
                    contentResolver.notifyChange(Telephony.Mms.CONTENT_URI, null)
                    if (threadId != null && threadId > 0) {
                        SmsEventBus.notifyNewSms(threadId)
                    }
                }
            }
            t.message ?: "Failed to send MMS"
        }
    }

    @OptIn(ExperimentalCoilApi::class)
    private fun evictAttachmentCachesForMmsIds(mmsIds: List<Long>) {
        if (mmsIds.isEmpty()) return
        val partUris = ArrayList<String>()
        for (chunk in mmsIds.chunked(200)) {
            try {
                val inClause = chunk.joinToString(",")
                contentResolver.query(
                    MMS_PART_URI,
                    arrayOf(Telephony.Mms.Part._ID),
                    "${Telephony.Mms.Part.MSG_ID} IN ($inClause)",
                    null,
                    null
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndex(Telephony.Mms.Part._ID)
                    while (cursor.moveToNext()) {
                        val partId = cursor.getLong(idCol)
                        partUris.add("content://mms/part/$partId")
                    }
                }
            } catch (_: Throwable) {}
        }
        evictAttachmentUrisFromCaches(partUris)
    }

    @OptIn(ExperimentalCoilApi::class)
    private fun evictAttachmentUrisFromCaches(partUris: List<String>) {
        if (partUris.isEmpty()) return
        val loader = runCatching { context.imageLoader }.getOrNull()
        val diskCache = loader?.diskCache
        val memoryCache = loader?.memoryCache
        val uriSet = partUris.toHashSet()

        for (uriStr in partUris) {
            runCatching { ChatVoicePlayer.evictUri(uriStr) }
            runCatching { diskCache?.remove(uriStr) }
        }
        if (memoryCache != null) {
            runCatching {
                val matchingKeys = memoryCache.keys.filter { it.key in uriSet }
                for (key in matchingKeys) {
                    memoryCache.remove(key)
                }
            }
        }
    }

    private fun deleteMmsPartsAndAddresses(mmsId: Long) {
        try {
            contentResolver.delete(Uri.parse("content://mms/$mmsId/part"), null, null)
        } catch (_: Throwable) {}
        try {
            contentResolver.delete(Uri.parse("content://mms/$mmsId/addr"), null, null)
        } catch (_: Throwable) {}
    }

    private fun cleanupStaleTempFiles() {
        val cutoffMs = System.currentTimeMillis() - 60L * 60L * 1000L
        runCatching {
            context.filesDir.listFiles()?.forEach { file ->
                if (file.isFile && file.name.startsWith("mms_out_") && file.name.endsWith(".pdu") && file.lastModified() < cutoffMs) {
                    file.delete()
                }
            }
        }
        runCatching {
            context.cacheDir.listFiles()?.forEach { file ->
                if (file.isFile &&
                    (file.name.startsWith("voice_") || file.name.startsWith("sched_voice_")) &&
                    file.name.endsWith(".m4a") &&
                    file.lastModified() < cutoffMs
                ) {
                    file.delete()
                }
            }
        }
    }

    override suspend fun deleteThread(threadId: Long): Boolean = withContext(Dispatchers.IO) {
        if (!com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager.isSmsAccessAllowed(context)) return@withContext false
        return@withContext try {
            // Collect all MMS IDs and evict cached attachment data (Coil disk/memory cache & voice player) before deletion
            val mmsIds = ArrayList<Long>()
            try {
                contentResolver.query(
                    Telephony.Mms.CONTENT_URI,
                    arrayOf(Telephony.Mms._ID),
                    "${Telephony.Mms.THREAD_ID} = ?",
                    arrayOf(threadId.toString()),
                    null
                )?.use { c ->
                    val idCol = c.getColumnIndex(Telephony.Mms._ID)
                    while (c.moveToNext()) {
                        mmsIds.add(c.getLong(idCol))
                    }
                }
            } catch (_: Throwable) {}
            evictAttachmentCachesForMmsIds(mmsIds)
            for (mmsId in mmsIds) {
                deleteMmsPartsAndAddresses(mmsId)
            }

            var count = 0
            // 1. Delete conversation via standard Android MmsSms Threads URI
            try {
                val threadUri = ContentUris.withAppendedId(Telephony.Threads.CONTENT_URI, threadId)
                count += contentResolver.delete(threadUri, null, null)
            } catch (_: Throwable) {}

            // 2. Also try content://mms-sms/conversations/$threadId
            try {
                val mmsSmsConvUri = ContentUris.withAppendedId(Uri.parse("content://mms-sms/conversations"), threadId)
                count += contentResolver.delete(mmsSmsConvUri, null, null)
            } catch (_: Throwable) {}

            // 3. Delete via content://sms/conversations/$threadId
            try {
                val convUri = ContentUris.withAppendedId(Uri.parse("content://sms/conversations"), threadId)
                count += contentResolver.delete(convUri, null, null)
            } catch (_: Throwable) {}

            // 4. Clean up any remaining SMS rows for thread
            try {
                count += contentResolver.delete(
                    Telephony.Sms.CONTENT_URI,
                    "${Telephony.Sms.THREAD_ID} = ?",
                    arrayOf(threadId.toString())
                )
            } catch (_: Throwable) {}

            // 5. Clean up any MMS rows for thread
            try {
                count += contentResolver.delete(
                    Telephony.Mms.CONTENT_URI,
                    "${Telephony.Mms.THREAD_ID} = ?",
                    arrayOf(threadId.toString())
                )
            } catch (_: Throwable) {}

            SmsCache.removeThreadMessages(threadId)
            cleanupStaleTempFiles()
            count > 0 || mmsIds.isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }

    override suspend fun deleteMultipleThreads(threadIds: List<Long>): Boolean = withContext(Dispatchers.IO) {
        var anySuccess = false
        for (id in threadIds) {
            if (deleteThread(id)) {
                anySuccess = true
            }
        }
        anySuccess
    }

    override suspend fun deleteMessage(messageId: Long, isMms: Boolean): Boolean = withContext(Dispatchers.IO) {
        if (messageId < 0L) {
            var removed = false
            localFallbackSentMessages.values.forEach { list ->
                synchronized(list) {
                    if (list.removeAll { it.id == messageId && it.isMms == isMms }) {
                        removed = true
                    }
                }
            }
            return@withContext removed
        }
        if (!com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager.isSmsAccessAllowed(context)) return@withContext false
        return@withContext try {
            var count = 0
            if (isMms) {
                evictAttachmentCachesForMmsIds(listOf(messageId))
                deleteMmsPartsAndAddresses(messageId)
                try {
                    val uri = ContentUris.withAppendedId(Telephony.Mms.CONTENT_URI, messageId)
                    count += contentResolver.delete(uri, null, null)
                } catch (_: Throwable) {}
                try {
                    val uri = ContentUris.withAppendedId(Uri.parse("content://mms"), messageId)
                    count += contentResolver.delete(uri, null, null)
                } catch (_: Throwable) {}
                if (count == 0) {
                    try {
                        count += contentResolver.delete(
                            Telephony.Mms.CONTENT_URI,
                            "${Telephony.Mms._ID} = ?",
                            arrayOf(messageId.toString())
                        )
                    } catch (_: Throwable) {}
                }
                if (count == 0) {
                    try {
                        count += contentResolver.delete(
                            Uri.parse("content://mms"),
                            "_id = ?",
                            arrayOf(messageId.toString())
                        )
                    } catch (_: Throwable) {}
                }
            } else {
                try {
                    val uri = ContentUris.withAppendedId(Telephony.Sms.CONTENT_URI, messageId)
                    count += contentResolver.delete(uri, null, null)
                } catch (_: Throwable) {}
                try {
                    val uri = ContentUris.withAppendedId(Uri.parse("content://sms"), messageId)
                    count += contentResolver.delete(uri, null, null)
                } catch (_: Throwable) {}
                if (count == 0) {
                    try {
                        count += contentResolver.delete(
                            Telephony.Sms.CONTENT_URI,
                            "${Telephony.Sms._ID} = ?",
                            arrayOf(messageId.toString())
                        )
                    } catch (_: Throwable) {}
                }
                if (count == 0) {
                    try {
                        count += contentResolver.delete(
                            Uri.parse("content://sms"),
                            "_id = ?",
                            arrayOf(messageId.toString())
                        )
                    } catch (_: Throwable) {}
                }
            }
            if (count > 0) {
                try {
                    contentResolver.notifyChange(Telephony.Sms.CONTENT_URI, null)
                    contentResolver.notifyChange(Telephony.Mms.CONTENT_URI, null)
                    contentResolver.notifyChange(Uri.parse("content://mms-sms/conversations"), null)
                } catch (_: Throwable) {}
            }
            cleanupStaleTempFiles()
            count > 0
        } catch (_: Throwable) {
            false
        }
    }

    override suspend fun deleteMultipleMessages(messagesToDelete: List<Pair<Long, Boolean>>): Boolean = withContext(Dispatchers.IO) {
        var anySuccess = false
        for ((id, isMms) in messagesToDelete) {
            if (deleteMessage(id, isMms)) {
                anySuccess = true
            }
        }
        anySuccess
    }

    override suspend fun markThreadAsRead(threadId: Long): Unit = withContext(Dispatchers.IO) {
        if (!com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager.isSmsAccessAllowed(context)) return@withContext
        try {
            val values = ContentValues().apply {
                put(Telephony.Sms.READ, 1)
                put(Telephony.Sms.SEEN, 1)
            }
            contentResolver.update(
                Telephony.Sms.Inbox.CONTENT_URI,
                values,
                "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = 0",
                arrayOf(threadId.toString())
            )
        } catch (_: Throwable) {}

        try {
            val mmsValues = ContentValues().apply {
                put(Telephony.Mms.READ, 1)
                put(Telephony.Mms.SEEN, 1)
            }
            contentResolver.update(
                Telephony.Mms.Inbox.CONTENT_URI,
                mmsValues,
                "${Telephony.Mms.THREAD_ID} = ? AND ${Telephony.Mms.READ} = 0",
                arrayOf(threadId.toString())
            )
        } catch (_: Throwable) {}
    }

    override suspend fun markThreadAsUnread(threadId: Long): Unit = withContext(Dispatchers.IO) {
        try {
            val values = ContentValues().apply {
                put(Telephony.Sms.READ, 0)
                put(Telephony.Sms.SEEN, 0)
            }
            contentResolver.update(
                Telephony.Sms.Inbox.CONTENT_URI,
                values,
                "${Telephony.Sms.THREAD_ID} = ?",
                arrayOf(threadId.toString())
            )
        } catch (_: Throwable) {}

        try {
            val mmsValues = ContentValues().apply {
                put(Telephony.Mms.READ, 0)
                put(Telephony.Mms.SEEN, 0)
            }
            contentResolver.update(
                Telephony.Mms.Inbox.CONTENT_URI,
                mmsValues,
                "${Telephony.Mms.THREAD_ID} = ?",
                arrayOf(threadId.toString())
            )
        } catch (_: Throwable) {}
    }

    override fun resolveContactInfo(address: String): Pair<String?, String?> {
        val result = resolveContact(address)
        return Pair(result?.first, result?.second)
    }

    override suspend fun getMessagesByIds(messageIds: Set<Long>): List<SmsMessage> = withContext(Dispatchers.IO) {
        if (messageIds.isEmpty() || !hasReadSmsPermission()) return@withContext emptyList()
        val messages = mutableListOf<SmsMessage>()
        try {
            val projection = arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.THREAD_ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.TYPE,
                Telephony.Sms.READ,
                Telephony.Sms.STATUS,
                Telephony.Sms.SUBSCRIPTION_ID
            )
            val inClause = messageIds.joinToString(",")
            contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                projection,
                "${Telephony.Sms._ID} IN ($inClause)",
                null,
                "${Telephony.Sms.DATE} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndex(Telephony.Sms._ID)
                val threadCol = cursor.getColumnIndex(Telephony.Sms.THREAD_ID)
                val addrCol = cursor.getColumnIndex(Telephony.Sms.ADDRESS)
                val bodyCol = cursor.getColumnIndex(Telephony.Sms.BODY)
                val dateCol = cursor.getColumnIndex(Telephony.Sms.DATE)
                val typeCol = cursor.getColumnIndex(Telephony.Sms.TYPE)
                val readCol = cursor.getColumnIndex(Telephony.Sms.READ)
                val statusCol = cursor.getColumnIndex(Telephony.Sms.STATUS)
                val subIdCol = cursor.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID)

                while (cursor.moveToNext()) {
                    val subId = if (subIdCol >= 0 && !cursor.isNull(subIdCol)) cursor.getInt(subIdCol) else null
                    messages.add(
                        SmsMessage(
                            id = cursor.getLong(idCol),
                            threadId = cursor.getLong(threadCol),
                            address = cursor.getString(addrCol) ?: "",
                            body = cursor.getString(bodyCol) ?: "",
                            date = cursor.getLong(dateCol),
                            type = cursor.getInt(typeCol),
                            isRead = cursor.getInt(readCol) == 1,
                            isMms = false,
                            deliveryStatus = if (statusCol >= 0) cursor.getInt(statusCol) else -1,
                            subId = subId
                        )
                    )
                }
            }
        } catch (_: Throwable) {}
        messages
    }

    /**
     * Fast contact name and photo lookup with thread-safe caching.
     */
    private fun resolveContact(phoneNumber: String): Pair<String, String?>? {
        if (phoneNumber.isBlank()) return null
        contactLookupCache[phoneNumber]?.let {
            return if (it.first != null) Pair(it.first!!, it.second) else null
        }

        // If alphanumeric (contains letters, e.g. "VK-AMAZON", "HDFCBK", "AIRTEL"),
        // it cannot be in PhoneLookup. Cache immediately as negative to avoid IPC.
        if (phoneNumber.any { it.isLetter() }) {
            contactLookupCache[phoneNumber] = NO_CONTACT
            return null
        }

        val normalized = phoneNumber.replace("[^0-9+]".toRegex(), "")
        if (normalized.isNotBlank()) {
            contactLookupCache[normalized]?.let {
                return if (it.first != null) Pair(it.first!!, it.second) else null
            }
            if (normalized.length >= 7) {
                contactLookupCache[normalized.takeLast(7)]?.let {
                    return if (it.first != null) Pair(it.first!!, it.second) else null
                }
            }
        }

        return try {
            val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber))
            contentResolver.query(
                uri,
                arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME, ContactsContract.PhoneLookup.PHOTO_URI),
                null,
                null,
                null
            )?.use { c ->
                if (c.moveToFirst()) {
                    val nameIdx = c.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME)
                    val photoIdx = c.getColumnIndex(ContactsContract.PhoneLookup.PHOTO_URI)
                    val name = if (nameIdx >= 0) c.getString(nameIdx) else null
                    val photo = if (photoIdx >= 0) c.getString(photoIdx) else null
                    if (!name.isNullOrBlank()) {
                        val pair = Pair<String?, String?>(name, photo)
                        contactLookupCache[phoneNumber] = pair
                        if (normalized.isNotBlank()) {
                            contactLookupCache[normalized] = pair
                        }
                        Pair(name, photo)
                    } else {
                        contactLookupCache[phoneNumber] = NO_CONTACT
                        null
                    }
                } else {
                    contactLookupCache[phoneNumber] = NO_CONTACT
                    null
                }
            } ?: run {
                contactLookupCache[phoneNumber] = NO_CONTACT
                null
            }
        } catch (_: Throwable) {
            contactLookupCache[phoneNumber] = NO_CONTACT
            null
        }
    }
}
