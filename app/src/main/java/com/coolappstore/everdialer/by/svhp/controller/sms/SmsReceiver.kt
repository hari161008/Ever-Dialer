package com.coolappstore.everdialer.by.svhp.controller.sms

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.provider.Settings
import android.provider.Telephony
import android.telephony.PhoneNumberUtils
import android.telephony.SubscriptionManager
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.coolappstore.everdialer.by.svhp.MainActivity
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.controller.FloatingSmsService
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    companion object {
        const val SMS_CHANNEL_ID = "ever_sms_channel"
        const val SMS_VIP_CHANNEL_ID = "ever_sms_vip_channel"
        const val SMS_UNKNOWN_CHANNEL_ID = "ever_sms_unknown_channel"
        const val SMS_OTP_CHANNEL_ID = "ever_sms_otp_channel"
        const val SMS_SILENT_CHANNEL_ID = "ever_sms_silent_channel"
        const val SMS_NOTIFICATION_GROUP = "ever_dialer_sms_group"
        const val SMS_SUMMARY_NOTIF_ID = 3999
        const val EXTRA_NOTIF_THREAD_ID = "sms_thread_id"
        const val EXTRA_NOTIF_MESSAGE_ID = "sms_message_id"
        private val lastNotifSortTime = java.util.concurrent.atomic.AtomicLong(0L)
        private val lastAlertTimeByNotif = java.util.concurrent.ConcurrentHashMap<Int, Long>()

        private val OTP_DETECT_REGEX = Regex(
            """\b(otp|passcode|one[- ]time (?:password|passcode|code)|(?:verification|authentication|auth|security|secret|login|access|confirmation)[- ](?:code|pin|password)|your\s+(?:\w+\s+)?code\s+is|is\s+your\s+(?:\w+\s+)?(?:code|pin)|\d{4,8}\s+is\s+your|use\s+code\s+\d{4,8}|enter\s+(?:this\s+)?otp)\b|(?:\b(?:code|pin|otp)\s*[:=]\s*\d{4,8}\b)""",
            RegexOption.IGNORE_CASE
        )
        private val OTP_CODE_EXTRACT_REGEX = Regex("""\b(\d{4,8})\b""")

        private fun nextSortTimestamp(): Long {
            val now = System.currentTimeMillis()
            return lastNotifSortTime.updateAndGet { prev -> maxOf(now, prev + 1L) }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) {
            return
        }

        val messages = try {
            Telephony.Sms.Intents.getMessagesFromIntent(intent)
        } catch (_: Throwable) {
            return
        }

        if (messages.isNullOrEmpty()) return

        val address = messages[0].displayOriginatingAddress ?: messages[0].originatingAddress ?: "Unknown"
        val timestamp = messages[0].timestampMillis
        val bodyBuilder = StringBuilder()
        for (msg in messages) {
            bodyBuilder.append(msg.displayMessageBody ?: msg.messageBody ?: "")
        }
        val fullBody = bodyBuilder.toString()
        val incomingSubId = extractIncomingSubId(context, intent)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val threadId = try {
                    Telephony.Threads.getOrCreateThreadId(context, address)
                } catch (_: Throwable) {
                    -1L
                }

                var insertedMessageId = -1L
                val values = ContentValues().apply {
                    put(Telephony.Sms.ADDRESS, address)
                    put(Telephony.Sms.BODY, fullBody)
                    put(Telephony.Sms.DATE, timestamp)
                    put(Telephony.Sms.READ, 0)
                    put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_INBOX)
                    if (threadId > 0) {
                        put(Telephony.Sms.THREAD_ID, threadId)
                    }
                    if (incomingSubId >= 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                        put(Telephony.Sms.SUBSCRIPTION_ID, incomingSubId)
                    }
                }
                val insertedUri = try {
                    context.contentResolver.insert(Telephony.Sms.Inbox.CONTENT_URI, values)
                } catch (_: Throwable) {
                    null
                }
                insertedMessageId = try {
                    insertedUri?.lastPathSegment?.toLongOrNull() ?: -1L
                } catch (_: Throwable) {
                    -1L
                }

                // Explicitly notify content resolver so all observers pick it up
                try {
                    context.contentResolver.notifyChange(Telephony.Sms.CONTENT_URI, null)
                    context.contentResolver.notifyChange(Telephony.Sms.Inbox.CONTENT_URI, null)
                    context.contentResolver.notifyChange(Uri.parse("content://mms-sms/conversations"), null)
                    if (threadId > 0) {
                        context.contentResolver.notifyChange(Uri.parse("content://mms-sms/conversations/$threadId"), null)
                    }
                } catch (_: Throwable) {}

                // Broadcast in-process event to instantly update active screens
                SmsEventBus.notifyNewSms(if (threadId > 0) threadId else null)

                try {
                    val syncMgr = org.koin.core.context.GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.util.PcBluetoothSyncManager>()
                    syncMgr?.triggerImmediateSync()
                } catch (_: Throwable) {}

                // Resolve contact name and photo for notification
                val prefs = PreferenceManager(context)
                if (threadId > 0 && prefs.isSmsThreadArchived(threadId)) {
                    val keepArchived = prefs.getBoolean(PreferenceManager.KEY_SMS_KEEP_CHATS_ARCHIVED, true)
                    if (!keepArchived) {
                        prefs.setSmsThreadArchived(threadId, false)
                    }
                }
                val isBlocked = com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager.isBlocked(context, prefs, address)
                val isMuted = prefs.isSmsMuted(address)
                val notifsEnabled = prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_ENABLED, true)
                val isArchivedAndMuted = threadId > 0 && prefs.isSmsThreadArchived(threadId) &&
                    prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_MUTE_ARCHIVED, false)

                val isInSmsSection = MainActivity.isSmsSectionActive
                val isFloatingChatOpenForThis = FloatingSmsService.isChatOpenFor(address, threadId)

                if (isArchivedAndMuted && notifsEnabled && !isBlocked && !isMuted) {
                    SmsNotificationExtrasHelper.recordSuppressedNotification(
                        prefs,
                        address,
                        fullBody,
                        "Archived chat muted",
                        extractOtpCode(fullBody)
                    )
                }

                if (notifsEnabled && !isBlocked && !isMuted && !isArchivedAndMuted && !isInSmsSection && !isFloatingChatOpenForThis) {
                    val resolvedContact = resolveContact(context, address)
                    val shouldNotify = shouldShowNotificationAfterRules(prefs, address, fullBody, resolvedContact)
                    if (shouldNotify) {
                        showSmsNotification(
                            context = context,
                            sender = address,
                            contactName = resolvedContact.name,
                            photoUri = resolvedContact.photoUri,
                            resolvedContact = resolvedContact,
                            message = fullBody,
                            threadId = threadId,
                            messageId = insertedMessageId,
                            timestamp = timestamp,
                            incomingSubId = incomingSubId
                        )
                    }
                    if (shouldTriggerFloatingBubble(context, prefs, address, resolvedContact)) {
                        FloatingSmsService.start(
                            context = context,
                            threadId = threadId,
                            address = address,
                            contactName = resolvedContact.name,
                            photoUri = resolvedContact.photoUri
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private data class ResolvedSmsContact(
        val name: String?,
        val photoUri: String?,
        val isContact: Boolean,
        val isFavorite: Boolean
    )

    private fun shouldTriggerFloatingBubble(
        context: Context,
        prefs: PreferenceManager,
        senderAddress: String,
        resolvedContact: ResolvedSmsContact
    ): Boolean {
        if (!prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_BUBBLE, false)) return false
        if (!Settings.canDrawOverlays(context)) return false

        val useSpecific = prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_USE_SPECIFIC, false)
        if (useSpecific) {
            val rawSpecific = prefs.getString(PreferenceManager.KEY_SMS_FLOATING_SPECIFIC_NUMBERS, "") ?: ""
            val specificNumbers = rawSpecific.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            if (specificNumbers.isEmpty()) return false
            val normalizedIncoming = senderAddress.filter(Char::isDigit).takeLast(10)
            return specificNumbers.any { saved ->
                val normalizedSaved = saved.filter(Char::isDigit).takeLast(10)
                (normalizedIncoming.isNotEmpty() && normalizedSaved.isNotEmpty() && normalizedIncoming == normalizedSaved) ||
                    PhoneNumberUtils.compare(context, senderAddress, saved)
            }
        }

        val showUnknown = prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_SHOW_UNKNOWN, true)
        val showContacts = prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_SHOW_CONTACTS, true)
        val showFavourites = prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_SHOW_FAVOURITES, true)

        return when {
            !resolvedContact.isContact -> showUnknown
            resolvedContact.isFavorite -> showFavourites || showContacts
            else -> showContacts
        }
    }

    private fun resolveContact(context: Context, phoneNumber: String): ResolvedSmsContact {
        return try {
            val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber))
            context.contentResolver.query(
                uri,
                arrayOf(
                    ContactsContract.PhoneLookup.DISPLAY_NAME,
                    ContactsContract.PhoneLookup.PHOTO_URI,
                    ContactsContract.PhoneLookup.STARRED
                ),
                null,
                null,
                null
            )?.use { c ->
                var found = false
                var name: String? = null
                var photo: String? = null
                var isFavorite = false
                while (c.moveToNext()) {
                    found = true
                    if (name.isNullOrBlank()) {
                        name = c.getString(0)?.takeIf { it.isNotBlank() }
                    }
                    if (photo.isNullOrBlank()) {
                        photo = c.getString(1)?.takeIf { it.isNotBlank() }
                    }
                    if (c.getInt(2) == 1) {
                        isFavorite = true
                    }
                }
                ResolvedSmsContact(
                    name = name,
                    photoUri = photo,
                    isContact = found,
                    isFavorite = isFavorite
                )
            } ?: ResolvedSmsContact(null, null, isContact = false, isFavorite = false)
        } catch (_: Throwable) {
            ResolvedSmsContact(null, null, isContact = false, isFavorite = false)
        }
    }

    private fun extractIncomingSubId(context: Context, intent: Intent): Int {
        val extras = intent.extras ?: return -1
        val subKeys = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                add(SubscriptionManager.EXTRA_SUBSCRIPTION_INDEX)
            }
            add("android.telephony.extra.SUBSCRIPTION_INDEX")
            add("subscription")
            add("sub_id")
            add("sim_sub_id")
            add("android.telecom.extra.SUBSCRIPTION_ID")
        }
        for (key in subKeys) {
            if (extras.containsKey(key)) {
                val v = try { extras.getInt(key, -1) } catch (_: Throwable) { -1 }
                if (v >= 0 && v != Int.MAX_VALUE) return v
            }
        }
        val slotKeys = listOf("android.telephony.extra.SLOT_INDEX", "slot", "sim_id", "phone", "simSlot")
        val slot = slotKeys.firstNotNullOfOrNull { key ->
            if (extras.containsKey(key)) {
                val s = try { extras.getInt(key, -1) } catch (_: Throwable) { -1 }
                if (s in 0..1) s else null
            } else null
        } ?: return -1

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_PHONE_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            val sm = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
            val sub = try {
                sm?.activeSubscriptionInfoList?.firstOrNull { it.simSlotIndex == slot }
            } catch (_: Throwable) { null }
            if (sub != null && sub.subscriptionId >= 0) return sub.subscriptionId
        }
        return -1
    }

    private fun getCircularBitmap(src: Bitmap): Bitmap {
        val targetSize = 256
        val minDim = Math.min(src.width, src.height).coerceAtLeast(1)
        val srcRect = android.graphics.Rect(
            (src.width - minDim) / 2,
            (src.height - minDim) / 2,
            (src.width + minDim) / 2,
            (src.height + minDim) / 2
        )
        val dstRect = android.graphics.Rect(0, 0, targetSize, targetSize)
        val output = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawCircle(targetSize / 2f, targetSize / 2f, targetSize / 2f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(src, srcRect, dstRect, paint)
        return output
    }

    private fun createAvatarBitmap(context: Context, displayName: String, autoColor: Boolean): Bitmap {
        val density = context.resources.displayMetrics.density
        val size = (64 * density).toInt().coerceAtLeast(128)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgColor = if (autoColor) {
            val colors = intArrayOf(
                0xFFC62828.toInt(), 0xFFAD1457.toInt(), 0xFF6A1B9A.toInt(), 0xFF4527A0.toInt(),
                0xFF283593.toInt(), 0xFF1565C0.toInt(), 0xFF0277BD.toInt(), 0xFF00838F.toInt(),
                0xFF00695C.toInt(), 0xFF2E7D32.toInt(), 0xFF558B2F.toInt(), 0xFF9E9D24.toInt(),
                0xFFF9A825.toInt(), 0xFFFF8F00.toInt(), 0xFFE65100.toInt(), 0xFFBF360C.toInt()
            )
            val key = displayName.ifBlank { "unknown" }
            colors[Math.abs(key.hashCode()) % colors.size]
        } else {
            0xFF5C5B60.toInt()
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            style = Paint.Style.FILL
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, bgPaint)

        val firstChar = displayName.trim().firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: ""
        if (firstChar.isNotEmpty()) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = size * 0.45f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            val yPos = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
            canvas.drawText(firstChar, size / 2f, yPos, textPaint)
        }
        return bitmap
    }

    private fun parseCommaList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    private fun isOtpMessage(message: String): Boolean {
        return OTP_DETECT_REGEX.containsMatchIn(message)
    }

    private fun extractOtpCode(message: String): String? {
        if (!isOtpMessage(message)) return null
        return OTP_CODE_EXTRACT_REGEX.find(message)?.groupValues?.getOrNull(1)
    }

    private fun isQuietHoursActive(prefs: PreferenceManager): Boolean {
        if (!prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_QUIET_UNKNOWN, false)) return false
        val startHour = prefs.getInt(PreferenceManager.KEY_SMS_NOTIF_QUIET_START_HOUR, 22).coerceIn(0, 23)
        val endHour = prefs.getInt(PreferenceManager.KEY_SMS_NOTIF_QUIET_END_HOUR, 7).coerceIn(0, 23)
        val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return if (startHour == endHour) {
            false
        } else if (startHour < endHour) {
            currentHour in startHour until endHour
        } else {
            currentHour >= startHour || currentHour < endHour
        }
    }

    private fun shouldShowNotificationAfterRules(
        prefs: PreferenceManager,
        sender: String,
        message: String,
        resolvedContact: ResolvedSmsContact
    ): Boolean {
        val otpCode = extractOtpCode(message)

        // Per-contact override
        val contactOverride = SmsNotificationExtrasHelper.getOverrideForSender(prefs, sender)
        if (contactOverride == "hide") {
            SmsNotificationExtrasHelper.recordSuppressedNotification(prefs, sender, message, "Contact hidden", otpCode)
            return false
        }

        val muteKeywords = parseCommaList(prefs.getString(PreferenceManager.KEY_SMS_NOTIF_KEYWORD_MUTE, ""))
        if (muteKeywords.any { kw -> message.contains(kw, ignoreCase = true) }) {
            SmsNotificationExtrasHelper.recordSuppressedNotification(prefs, sender, message, "Keyword mute", otpCode)
            return false
        }

        if (!resolvedContact.isContact) {
            val unknownMode = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_UNKNOWN_MODE, "normal") ?: "normal"
            if (unknownMode == "hide") {
                SmsNotificationExtrasHelper.recordSuppressedNotification(prefs, sender, message, "Unknown sender hidden", otpCode)
                return false
            }
        }

        if (isOtpMessage(message)) {
            val otpMode = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_MODE, "normal") ?: "normal"
            if (otpMode == "hide_all") {
                SmsNotificationExtrasHelper.recordSuppressedNotification(prefs, sender, message, "All OTPs hidden", otpCode)
                return false
            }
            if (otpMode == "hide_specific") {
                val filterSenders = parseCommaList(prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_FILTER_SENDERS, ""))
                val filterKeywords = parseCommaList(prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_FILTER_KEYWORDS, ""))
                val senderMatches = filterSenders.any { s -> sender.contains(s, ignoreCase = true) }
                val keywordMatches = filterKeywords.any { kw -> message.contains(kw, ignoreCase = true) }
                if (senderMatches || keywordMatches) {
                    SmsNotificationExtrasHelper.recordSuppressedNotification(prefs, sender, message, "Specific OTP hidden", otpCode)
                    return false
                }
            }
            if (otpMode == "allow_specific") {
                val allowSenders = parseCommaList(prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_ALLOW_SENDERS, ""))
                val allowKeywords = parseCommaList(prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_ALLOW_KEYWORDS, ""))
                val senderAllowed = allowSenders.any { s -> sender.contains(s, ignoreCase = true) }
                val keywordAllowed = allowKeywords.any { kw -> message.contains(kw, ignoreCase = true) }
                if (!senderAllowed && !keywordAllowed) {
                    SmsNotificationExtrasHelper.recordSuppressedNotification(prefs, sender, message, "OTP not in allowlist", otpCode)
                    return false
                }
            }
        }

        // Smart Category Filtering
        val smartCategory = SmsNotificationExtrasHelper.detectSmartCategory(message)
        if (smartCategory != null) {
            val catMode = when (smartCategory) {
                "promo" -> prefs.getString(PreferenceManager.KEY_SMS_NOTIF_CAT_PROMO, "normal")
                "banking" -> prefs.getString(PreferenceManager.KEY_SMS_NOTIF_CAT_BANKING, "normal")
                "delivery" -> prefs.getString(PreferenceManager.KEY_SMS_NOTIF_CAT_DELIVERY, "normal")
                else -> "normal"
            } ?: "normal"
            if (catMode == "hide") {
                SmsNotificationExtrasHelper.recordSuppressedNotification(prefs, sender, message, "Category: $smartCategory", otpCode)
                return false
            }
        }

        return true
    }

    private fun ensureNotificationChannel(
        nm: NotificationManager,
        channelId: String,
        isVip: Boolean = false,
        customSoundUriStr: String = "",
        vibPattern: String = "default"
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val (name, desc, importance) = when {
            channelId == SMS_VIP_CHANNEL_ID -> Triple(
                "VIP SMS Messages",
                "High-priority notifications for favorite contacts",
                NotificationManager.IMPORTANCE_HIGH
            )
            channelId == SMS_UNKNOWN_CHANNEL_ID -> Triple(
                "Unknown Senders",
                "Notifications for messages from unsaved numbers",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            channelId == SMS_OTP_CHANNEL_ID -> Triple(
                "OTP & Verification",
                "Verification codes and one-time passwords",
                NotificationManager.IMPORTANCE_LOW
            )
            channelId == SMS_SILENT_CHANNEL_ID -> Triple(
                "Silent SMS Messages",
                "Muted or quiet-hours SMS notifications",
                NotificationManager.IMPORTANCE_LOW
            )
            channelId.startsWith("ever_sms_custom_") -> Triple(
                "SMS Messages (Custom)",
                "Customized sound and vibration for SMS messages",
                NotificationManager.IMPORTANCE_HIGH
            )
            else -> Triple(
                "SMS Messages",
                "Notifications for incoming SMS messages",
                NotificationManager.IMPORTANCE_HIGH
            )
        }
        val channel = NotificationChannel(channelId, name, importance).apply {
            description = desc
            if (channelId == SMS_SILENT_CHANNEL_ID || channelId == SMS_OTP_CHANNEL_ID) {
                enableVibration(false)
                setSound(null, null)
            } else {
                enableVibration(vibPattern == "default")
                if (customSoundUriStr.isNotBlank()) {
                    val soundUri = try { Uri.parse(customSoundUriStr) } catch (_: Throwable) { null }
                    if (soundUri != null) {
                        val audioAttrs = android.media.AudioAttributes.Builder()
                            .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                        setSound(soundUri, audioAttrs)
                    }
                }
            }
            if (isVip && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                setBypassDnd(true)
            }
        }
        nm.createNotificationChannel(channel)
    }

    private fun resolveSimLabel(context: Context, subId: Int): String? {
        if (subId < 0 || Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP_MR1) return null
        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_PHONE_STATE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            return null
        }
        return try {
            val sm = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
            val info = sm?.activeSubscriptionInfoList?.firstOrNull { it.subscriptionId == subId } ?: return null
            val slotNum = info.simSlotIndex + 1
            val carrier = info.displayName?.toString()?.takeIf { it.isNotBlank() }
            if (carrier != null) "SIM $slotNum ($carrier)" else "SIM $slotNum"
        } catch (_: Throwable) {
            null
        }
    }

    private fun scheduleAlarmAction(
        context: Context,
        requestCode: Int,
        triggerAtMillis: Long,
        intent: Intent
    ) {
        try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                am.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: Throwable) {}
    }

    private fun isSenderHiddenContact(context: Context, prefs: PreferenceManager, sender: String): Boolean {
        val hiddenIds = com.coolappstore.everdialer.by.svhp.controller.util.ContactsHiderManager.getHiddenIds(prefs)
        if (hiddenIds.isEmpty() || sender.isBlank()) return false

        val backedUp = com.coolappstore.everdialer.by.svhp.controller.util.ContactsHiderManager.getBackedUpContacts(prefs)
        if (backedUp.any { (id, contact) ->
                id in hiddenIds && contact.phoneNumbers.any { num ->
                    @Suppress("DEPRECATION")
                    android.telephony.PhoneNumberUtils.compare(context, num, sender)
                }
            }
        ) {
            return true
        }

        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_CONTACTS) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            try {
                val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(sender))
                context.contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup.CONTACT_ID), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val cid = c.getLong(0).toString()
                        if (cid in hiddenIds) return true
                    }
                }
            } catch (_: Throwable) {}
        }
        return false
    }

    private fun showSmsNotification(
        context: Context,
        sender: String,
        contactName: String?,
        photoUri: String?,
        resolvedContact: ResolvedSmsContact,
        message: String,
        threadId: Long,
        messageId: Long,
        timestamp: Long,
        incomingSubId: Int
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val prefs = PreferenceManager(context)

        // Never notify for hidden chats or hidden contacts
        if (threadId > 0L && prefs.isSmsThreadHidden(threadId)) return
        if (isSenderHiddenContact(context, prefs, sender)) return

        val isOtp = isOtpMessage(message)
        val otpCode = if (isOtp) extractOtpCode(message) else null
        val otpMode = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_MODE, "normal") ?: "normal"
        val unknownMode = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_UNKNOWN_MODE, "normal") ?: "normal"
        val separateChannels = prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_SEPARATE_CHANNELS, false)
        val vipFavorites = prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_VIP_FAVORITES, false)
        val quietUnknown = !resolvedContact.isContact && isQuietHoursActive(prefs)
        val contactOverride = SmsNotificationExtrasHelper.getOverrideForSender(prefs, sender)
        val smartCategory = SmsNotificationExtrasHelper.detectSmartCategory(message)
        val smartCategorySilent = when (smartCategory) {
            "promo" -> prefs.getString(PreferenceManager.KEY_SMS_NOTIF_CAT_PROMO, "normal") == "silent"
            "banking" -> prefs.getString(PreferenceManager.KEY_SMS_NOTIF_CAT_BANKING, "normal") == "silent"
            "delivery" -> prefs.getString(PreferenceManager.KEY_SMS_NOTIF_CAT_DELIVERY, "normal") == "silent"
            else -> false
        }

        val isSilent = (contactOverride == "silent") ||
            (isOtp && otpMode == "silent") ||
            (!resolvedContact.isContact && unknownMode == "silent") ||
            smartCategorySilent ||
            quietUnknown
        val isVip = (contactOverride == "vip") || (vipFavorites && resolvedContact.isFavorite)

        val customSoundUri = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_SOUND_URI, "") ?: ""
        val vibPattern = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_VIBRATION_PATTERN, "default") ?: "default"
        val hasCustomChannelPrefs = customSoundUri.isNotBlank() || vibPattern != "default"

        val channelId = when {
            isSilent -> SMS_SILENT_CHANNEL_ID
            separateChannels && isOtp -> SMS_OTP_CHANNEL_ID
            separateChannels && isVip -> SMS_VIP_CHANNEL_ID
            separateChannels && !resolvedContact.isContact -> SMS_UNKNOWN_CHANNEL_ID
            hasCustomChannelPrefs -> "ever_sms_custom_${(customSoundUri + "_" + vibPattern).hashCode()}"
            else -> SMS_CHANNEL_ID
        }
        ensureNotificationChannel(
            nm = nm,
            channelId = channelId,
            isVip = isVip,
            customSoundUriStr = customSoundUri,
            vibPattern = vibPattern
        )

        val notifId = if (threadId > 0) threadId.toInt() else sender.hashCode()
        val displayName = contactName ?: sender
        val useSeparateSmsApp = prefs.getBoolean(PreferenceManager.KEY_SMS_SEPARATE_APP, PreferenceManager.DEFAULT_SMS_SEPARATE_APP)
        val smsTargetActivityClass = if (useSeparateSmsApp) {
            com.coolappstore.everdialer.by.svhp.SmsActivity::class.java
        } else {
            MainActivity::class.java
        }

        // Apply preview / OTP masking
        var displayMessage = message
        if (isOtp && otpCode != null && prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_OTP_MASK_DIGITS, false)) {
            displayMessage = displayMessage.replace(otpCode, "•".repeat(otpCode.length))
        }
        if (!resolvedContact.isContact && unknownMode == "hide_preview") {
            displayMessage = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("New message from unknown sender")
        }

        // 1. Content PendingIntent -> Opens conversation in Ever Dialer (or standalone SMS task)
        val launchIntent = Intent(context, smsTargetActivityClass).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("sms_address", sender)
            putExtra("from_sms_notification", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        // 2. Avatar bitmap (circular, displayed on the left side)
        val avatarBitmap = try {
            if (!photoUri.isNullOrBlank()) {
                val uri = Uri.parse(photoUri)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val raw = BitmapFactory.decodeStream(stream)
                    if (raw != null) getCircularBitmap(raw) else null
                }
            } else null
        } catch (_: Throwable) {
            null
        } ?: run {
            val autoColor = prefs.getBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, true)
            createAvatarBitmap(context, displayName, autoColor)
        }

        val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)

        // 3. Pending intents for actions
        val markReadIntent = Intent(context, SmsActionReceiver::class.java).apply {
            action = SmsActionReceiver.ACTION_MARK_READ
            putExtra(SmsActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
            putExtra(SmsActionReceiver.EXTRA_THREAD_ID, threadId)
            putExtra(SmsActionReceiver.EXTRA_MESSAGE_ID, messageId)
            putExtra(SmsActionReceiver.EXTRA_ADDRESS, sender)
        }
        val markReadPendingIntent = PendingIntent.getBroadcast(context, (sender + "_read").hashCode(), markReadIntent, piFlags)

        val extraActionType = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_EXTRA_ACTION, "delete") ?: "delete"
        val extraIntent = Intent(context, SmsActionReceiver::class.java).apply {
            action = when (extraActionType) {
                "archive" -> SmsActionReceiver.ACTION_ARCHIVE
                "mute" -> SmsActionReceiver.ACTION_MUTE_SENDER
                "block" -> SmsActionReceiver.ACTION_BLOCK_SENDER
                "bubble" -> SmsActionReceiver.ACTION_OPEN_BUBBLE
                else -> SmsActionReceiver.ACTION_DELETE
            }
            putExtra(SmsActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
            putExtra(SmsActionReceiver.EXTRA_THREAD_ID, threadId)
            putExtra(SmsActionReceiver.EXTRA_MESSAGE_ID, messageId)
            putExtra(SmsActionReceiver.EXTRA_ADDRESS, sender)
            putExtra(SmsActionReceiver.EXTRA_CONTACT_NAME, contactName)
            putExtra(SmsActionReceiver.EXTRA_PHOTO_URI, photoUri)
        }
        val extraPendingIntent = PendingIntent.getBroadcast(context, (sender + "_extra_" + extraActionType).hashCode(), extraIntent, piFlags)
        val extraActionLabel = when (extraActionType) {
            "archive" -> "Archive"
            "mute" -> "Mute"
            "block" -> "Block"
            "bubble" -> "Bubble"
            else -> "Delete"
        }

        // Inline Reply or Copy OTP
        val isAlphanumericSender = sender.any { it.isLetter() }
        val hideReplyForAlphanum = prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_HIDE_REPLY_ALPHANUM, true)
        val useCopyOtpAction = isOtp && otpCode != null && prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_OTP_COPY_ACTION, true)

        val primaryAction: NotificationCompat.Action? = when {
            useCopyOtpAction -> {
                val copyIntent = Intent(context, SmsActionReceiver::class.java).apply {
                    action = SmsActionReceiver.ACTION_COPY_OTP
                    putExtra(SmsActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
                    putExtra(SmsActionReceiver.EXTRA_THREAD_ID, threadId)
                    putExtra(SmsActionReceiver.EXTRA_MESSAGE_ID, messageId)
                    putExtra(SmsActionReceiver.EXTRA_ADDRESS, sender)
                    putExtra(SmsActionReceiver.EXTRA_OTP_CODE, otpCode)
                }
                val copyPendingIntent = PendingIntent.getBroadcast(context, (sender + "_copy_otp").hashCode(), copyIntent, piFlags)
                NotificationCompat.Action.Builder(
                    R.drawable.ic_notif_mark_read,
                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Copy $otpCode"),
                    copyPendingIntent
                ).build()
            }
            isAlphanumericSender && hideReplyForAlphanum -> null
            else -> {
                val quickTemplatesOn = prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_QUICK_TEMPLATES_ON, true)
                val quickTemplatesRaw = prefs.getString(
                    PreferenceManager.KEY_SMS_NOTIF_QUICK_TEMPLATES,
                    "Ok, On my way, Call you back"
                )
                val quickChoices = if (quickTemplatesOn) {
                    parseCommaList(quickTemplatesRaw).take(5).map { it as CharSequence }.toTypedArray()
                } else emptyArray()

                val replyRemoteInput = RemoteInput.Builder(SmsActionReceiver.KEY_TEXT_REPLY)
                    .setLabel("Reply to $displayName...")
                    .apply {
                        if (quickChoices.isNotEmpty()) {
                            setChoices(quickChoices)
                        }
                    }
                    .build()
                val replyBroadcastIntent = Intent(context, SmsActionReceiver::class.java).apply {
                    action = SmsActionReceiver.ACTION_REPLY
                    putExtra(SmsActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
                    putExtra(SmsActionReceiver.EXTRA_THREAD_ID, threadId)
                    putExtra(SmsActionReceiver.EXTRA_MESSAGE_ID, messageId)
                    putExtra(SmsActionReceiver.EXTRA_ADDRESS, sender)
                }
                val replyPendingIntent = PendingIntent.getBroadcast(
                    context,
                    (sender + "_reply").hashCode(),
                    replyBroadcastIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else PendingIntent.FLAG_UPDATE_CURRENT)
                )
                NotificationCompat.Action.Builder(
                    R.drawable.ic_notif_reply,
                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Reply"),
                    replyPendingIntent
                ).addRemoteInput(replyRemoteInput).build()
            }
        }

        val markReadAction = NotificationCompat.Action.Builder(
            R.drawable.ic_notif_mark_read,
            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Mark Read"),
            markReadPendingIntent
        ).build()

        val extraAction = NotificationCompat.Action.Builder(
            R.drawable.ic_notif_delete,
            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(extraActionLabel),
            extraPendingIntent
        ).build()

        // 5. WhatsApp-style Conversation MessagingStyle backed by a long-lived conversation shortcut
        val userPerson = Person.Builder()
            .setName(com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Me"))
            .setKey("ever_dialer_self")
            .build()

        val avatarIcon = IconCompat.createWithBitmap(avatarBitmap)
        val senderPerson = Person.Builder()
            .setName(displayName)
            .setKey(sender)
            .setIcon(avatarIcon)
            .setImportant(isVip || resolvedContact.isContact)
            .build()

        val shortcutId = "sms_conv_${if (threadId > 0) threadId else sender.hashCode()}"
        val shortcutIntent = Intent(context, smsTargetActivityClass).apply {
            action = Intent.ACTION_VIEW
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("sms_address", sender)
            putExtra("from_sms_notification", true)
        }
        try {
            val shortcut = ShortcutInfoCompat.Builder(context, shortcutId)
                .setShortLabel(displayName.ifBlank { sender })
                .setLongLived(true)
                .setCategories(setOf("android.shortcut.conversation"))
                .setPerson(senderPerson)
                .setIcon(avatarIcon)
                .setIntent(shortcutIntent)
                .build()
            ShortcutManagerCompat.pushDynamicShortcut(context, shortcut)
        } catch (_: Throwable) {}

        val messagingStyle = NotificationCompat.MessagingStyle(userPerson)
            .setConversationTitle(null)
            .setGroupConversation(false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && displayMessage == message) {
            try {
                val existingNotif = nm.activeNotifications.firstOrNull { it.id == notifId }?.notification
                val existingStyle = existingNotif?.let {
                    NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(it)
                }
                existingStyle?.messages?.takeLast(4)?.forEach { prevMsg ->
                    messagingStyle.addMessage(prevMsg)
                }
            } catch (_: Throwable) {}
        }

        messagingStyle.addMessage(
            NotificationCompat.MessagingStyle.Message(
                displayMessage,
                timestamp,
                senderPerson
            )
        )

        val sortTimestamp = nextSortTimestamp()
        val sortKey = (Long.MAX_VALUE - sortTimestamp).toString().padStart(20, '0')

        // Cooldown check
        val cooldownSec = prefs.getInt(PreferenceManager.KEY_SMS_NOTIF_COOLDOWN_SECONDS, 0)
        val nowMs = System.currentTimeMillis()
        val prevAlertMs = lastAlertTimeByNotif[notifId] ?: 0L
        val shouldSilenceCooldown = cooldownSec > 0 && (nowMs - prevAlertMs) < cooldownSec * 1000L
        if (!shouldSilenceCooldown) {
            lastAlertTimeByNotif[notifId] = nowMs
        }

        // Lock-screen privacy
        val lockPrivacy = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_LOCKSCREEN_PRIVACY, "show_all") ?: "show_all"
        val visibility = when (lockPrivacy) {
            "hide_content" -> NotificationCompat.VISIBILITY_PRIVATE
            "hide_all" -> NotificationCompat.VISIBILITY_SECRET
            else -> NotificationCompat.VISIBILITY_PUBLIC
        }

        val simLabel = if (prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_SHOW_SIM_BADGE, false)) {
            resolveSimLabel(context, incomingSubId)
        } else null

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notif_sms)
            .setStyle(messagingStyle)
            .setShortcutId(shortcutId)
            .addPerson(senderPerson)
            .setLargeIcon(avatarBitmap)
            .setContentTitle(displayName)
            .setContentText(displayMessage)
            .setWhen(sortTimestamp)
            .setShowWhen(true)
            .setSortKey(sortKey)
            .setPriority(if (isSilent) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(visibility)
            .setGroup(SMS_NOTIFICATION_GROUP)
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
            .setOnlyAlertOnce(isSilent || shouldSilenceCooldown)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addExtras(android.os.Bundle().apply {
                putLong(EXTRA_NOTIF_THREAD_ID, threadId)
                putLong(EXTRA_NOTIF_MESSAGE_ID, messageId)
            })

        if (!simLabel.isNullOrBlank()) {
            notificationBuilder.setSubText(simLabel)
        }

        if (lockPrivacy == "hide_content") {
            val publicNotif = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notif_sms)
                .setContentTitle(displayName)
                .setContentText(com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("New message"))
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setAutoCancel(true)
                .build()
            notificationBuilder.setPublicVersion(publicNotif)
        }

        if (primaryAction != null) {
            notificationBuilder.addAction(primaryAction)
        }
        notificationBuilder.addAction(markReadAction)
        notificationBuilder.addAction(extraAction)

        nm.notify(notifId, notificationBuilder.build())
        SmsNotificationExtrasHelper.ensureSmsSyncObserverRegistered(context)

        if (isOtp) {
            SmsNotificationExtrasHelper.trackActiveOtpNotif(prefs, notifId)
        }

        if (!isSilent && !shouldSilenceCooldown) {
            if (vibPattern != "default" && vibPattern != "off") {
                SmsNotificationExtrasHelper.triggerCustomVibration(context, vibPattern)
            }
            val flashMode = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_FLASH_BLINK, "off") ?: "off"
            val shouldFlash = flashMode == "all" || (flashMode == "contacts_vip" && (resolvedContact.isContact || isVip))
            if (shouldFlash) {
                SmsNotificationExtrasHelper.triggerFlashBlink(context)
            }
        }

        // Schedule OTP auto-timeout if configured
        val otpAutoAction = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_AUTO_ACTION, "none") ?: "none"
        if (isOtp && otpAutoAction != "none") {
            val delayMin = prefs.getInt(PreferenceManager.KEY_SMS_NOTIF_OTP_AUTO_DELAY_MIN, 2).coerceAtLeast(1)
            val timeoutIntent = Intent(context, SmsActionReceiver::class.java).apply {
                action = SmsActionReceiver.ACTION_OTP_AUTO_TIMEOUT
                putExtra(SmsActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
                putExtra(SmsActionReceiver.EXTRA_THREAD_ID, threadId)
                putExtra(SmsActionReceiver.EXTRA_MESSAGE_ID, messageId)
                putExtra(SmsActionReceiver.EXTRA_ADDRESS, sender)
                putExtra(SmsActionReceiver.EXTRA_AUTO_ACTION, otpAutoAction)
            }
            scheduleAlarmAction(
                context,
                ("otp_timeout_$notifId").hashCode(),
                System.currentTimeMillis() + delayMin * 60_000L,
                timeoutIntent
            )
        }

        // Schedule unread reminder if configured (for non-OTP messages)
        val reminderMin = prefs.getInt(PreferenceManager.KEY_SMS_NOTIF_REMINDER_MINUTES, 0)
        if (!isOtp && reminderMin > 0 && threadId > 0) {
            val reminderIntent = Intent(context, SmsActionReceiver::class.java).apply {
                action = SmsActionReceiver.ACTION_REMINDER
                putExtra(SmsActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
                putExtra(SmsActionReceiver.EXTRA_THREAD_ID, threadId)
                putExtra(SmsActionReceiver.EXTRA_MESSAGE_ID, messageId)
                putExtra(SmsActionReceiver.EXTRA_ADDRESS, sender)
                putExtra(SmsActionReceiver.EXTRA_SENDER_LABEL, displayName)
                putExtra(SmsActionReceiver.EXTRA_MESSAGE_PREVIEW, displayMessage)
                putExtra(SmsActionReceiver.EXTRA_CHANNEL_ID, channelId)
            }
            scheduleAlarmAction(
                context,
                ("sms_reminder_$notifId").hashCode(),
                System.currentTimeMillis() + reminderMin * 60_000L,
                reminderIntent
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                val existingOtherSmsCount = nm.activeNotifications.count {
                    it.id != SMS_SUMMARY_NOTIF_ID && it.id != notifId && it.notification.group == SMS_NOTIFICATION_GROUP
                }
                val activeSmsCount = existingOtherSmsCount + 1
                if (activeSmsCount >= 2) {
                    val summary = NotificationCompat.Builder(context, channelId)
                        .setSmallIcon(R.drawable.ic_notif_sms)
                        .setContentTitle(com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Messages"))
                        .setContentText(com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("$activeSmsCount new messages"))
                        .setWhen(sortTimestamp)
                        .setShowWhen(true)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                        .setGroup(SMS_NOTIFICATION_GROUP)
                        .setGroupSummary(true)
                        .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
                        .setOnlyAlertOnce(true)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent)
                        .build()
                    nm.notify(SMS_SUMMARY_NOTIF_ID, summary)
                }
            } catch (_: Throwable) {}
        }
    }
}
