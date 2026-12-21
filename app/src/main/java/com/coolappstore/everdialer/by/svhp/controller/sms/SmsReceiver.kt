package com.coolappstore.everdialer.by.svhp.controller.sms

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
        const val SMS_NOTIFICATION_GROUP = "ever_dialer_sms_group"
        const val SMS_SUMMARY_NOTIF_ID = 3999
        private val lastNotifSortTime = java.util.concurrent.atomic.AtomicLong(0L)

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

                val isInSmsSection = MainActivity.isSmsSectionActive
                val isFloatingChatOpenForThis = FloatingSmsService.isChatOpenFor(address, threadId)

                if (!isBlocked && !isMuted && !isInSmsSection && !isFloatingChatOpenForThis) {
                    val resolvedContact = resolveContact(context, address)
                    showSmsNotification(
                        context = context,
                        sender = address,
                        contactName = resolvedContact.name,
                        photoUri = resolvedContact.photoUri,
                        message = fullBody,
                        threadId = threadId,
                        messageId = insertedMessageId,
                        timestamp = timestamp
                    )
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

    private fun showSmsNotification(
        context: Context,
        sender: String,
        contactName: String?,
        photoUri: String?,
        message: String,
        threadId: Long,
        messageId: Long,
        timestamp: Long
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelId = SMS_CHANNEL_ID

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "SMS Messages",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for incoming SMS messages"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }

        val notifId = if (threadId > 0) threadId.toInt() else sender.hashCode()
        val displayName = contactName ?: sender
        val prefs = PreferenceManager(context)
        val useSeparateSmsApp = prefs.getBoolean(PreferenceManager.KEY_SMS_SEPARATE_APP, PreferenceManager.DEFAULT_SMS_SEPARATE_APP)
        val smsTargetActivityClass = if (useSeparateSmsApp) {
            com.coolappstore.everdialer.by.svhp.SmsActivity::class.java
        } else {
            MainActivity::class.java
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

        // 3. Pending intents for actions: Reply, Mark Read, Delete
        // Mark Read Action
        val markReadIntent = Intent(context, SmsActionReceiver::class.java).apply {
            action = SmsActionReceiver.ACTION_MARK_READ
            putExtra(SmsActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
            putExtra(SmsActionReceiver.EXTRA_THREAD_ID, threadId)
            putExtra(SmsActionReceiver.EXTRA_MESSAGE_ID, messageId)
            putExtra(SmsActionReceiver.EXTRA_ADDRESS, sender)
        }
        val markReadPendingIntent = PendingIntent.getBroadcast(
            context,
            (sender + "_read").hashCode(),
            markReadIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        // Delete Action
        val deleteIntent = Intent(context, SmsActionReceiver::class.java).apply {
            action = SmsActionReceiver.ACTION_DELETE
            putExtra(SmsActionReceiver.EXTRA_NOTIFICATION_ID, notifId)
            putExtra(SmsActionReceiver.EXTRA_THREAD_ID, threadId)
            putExtra(SmsActionReceiver.EXTRA_MESSAGE_ID, messageId)
            putExtra(SmsActionReceiver.EXTRA_ADDRESS, sender)
        }
        val deletePendingIntent = PendingIntent.getBroadcast(
            context,
            (sender + "_delete").hashCode(),
            deleteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        // Inline Reply Action (RemoteInput)
        val replyRemoteInput = RemoteInput.Builder(SmsActionReceiver.KEY_TEXT_REPLY)
            .setLabel("Reply to $displayName...")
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

        // Action buttons for NotificationCompat
        val replyAction = NotificationCompat.Action.Builder(
            R.drawable.ic_notif_reply,
            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Reply"),
            replyPendingIntent
        ).addRemoteInput(replyRemoteInput).build()

        val markReadAction = NotificationCompat.Action.Builder(
            R.drawable.ic_notif_mark_read,
            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Mark Read"),
            markReadPendingIntent
        ).build()

        val deleteAction = NotificationCompat.Action.Builder(
            R.drawable.ic_notif_delete,
            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Delete"),
            deletePendingIntent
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
            .setImportant(true)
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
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
                message,
                timestamp,
                senderPerson
            )
        )

        val sortTimestamp = nextSortTimestamp()
        val sortKey = (Long.MAX_VALUE - sortTimestamp).toString().padStart(20, '0')

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notif_sms)
            .setStyle(messagingStyle)
            .setShortcutId(shortcutId)
            .addPerson(senderPerson)
            .setLargeIcon(avatarBitmap)
            .setContentTitle(displayName)
            .setContentText(message)
            .setWhen(sortTimestamp)
            .setShowWhen(true)
            .setSortKey(sortKey)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setGroup(SMS_NOTIFICATION_GROUP)
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(replyAction)
            .addAction(markReadAction)
            .addAction(deleteAction)

        nm.notify(notifId, notificationBuilder.build())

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
