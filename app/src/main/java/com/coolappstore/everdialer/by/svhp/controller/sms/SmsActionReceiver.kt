package com.coolappstore.everdialer.by.svhp.controller.sms

import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.provider.Telephony
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.controller.FloatingSmsService
import com.coolappstore.everdialer.by.svhp.controller.util.AppStrings
import com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.modal.`interface`.ISmsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class SmsActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_MARK_READ = "com.coolappstore.everdialer.SMS_MARK_READ"
        const val ACTION_DELETE = "com.coolappstore.everdialer.SMS_DELETE"
        const val ACTION_REPLY = "com.coolappstore.everdialer.SMS_REPLY"
        const val ACTION_COPY_OTP = "com.coolappstore.everdialer.SMS_COPY_OTP"
        const val ACTION_ARCHIVE = "com.coolappstore.everdialer.SMS_ARCHIVE"
        const val ACTION_MUTE_SENDER = "com.coolappstore.everdialer.SMS_MUTE_SENDER"
        const val ACTION_BLOCK_SENDER = "com.coolappstore.everdialer.SMS_BLOCK_SENDER"
        const val ACTION_OPEN_BUBBLE = "com.coolappstore.everdialer.SMS_OPEN_BUBBLE"
        const val ACTION_OTP_AUTO_TIMEOUT = "com.coolappstore.everdialer.SMS_OTP_AUTO_TIMEOUT"
        const val ACTION_REMINDER = "com.coolappstore.everdialer.SMS_REMINDER"

        const val EXTRA_NOTIFICATION_ID = "notification_id"
        const val EXTRA_THREAD_ID = "thread_id"
        const val EXTRA_MESSAGE_ID = "message_id"
        const val EXTRA_ADDRESS = "address"
        const val EXTRA_OTP_CODE = "otp_code"
        const val EXTRA_CONTACT_NAME = "contact_name"
        const val EXTRA_PHOTO_URI = "photo_uri"
        const val EXTRA_AUTO_ACTION = "auto_action"
        const val EXTRA_SENDER_LABEL = "sender_label"
        const val EXTRA_MESSAGE_PREVIEW = "message_preview"
        const val EXTRA_CHANNEL_ID = "channel_id"
        const val KEY_TEXT_REPLY = "key_text_reply"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
        val threadId = intent.getLongExtra(EXTRA_THREAD_ID, -1L)
        val messageId = intent.getLongExtra(EXTRA_MESSAGE_ID, -1L)
        val address = intent.getStringExtra(EXTRA_ADDRESS) ?: ""

        val nm = NotificationManagerCompat.from(context)
        val shouldCancelOnReceive = action != ACTION_REMINDER
        if (shouldCancelOnReceive && notifId != 0) {
            nm.cancel(notifId)
        }
        if (shouldCancelOnReceive && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            try {
                val sysNm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
                val remainingSms = sysNm?.activeNotifications?.count {
                    it.id != SmsReceiver.SMS_SUMMARY_NOTIF_ID && it.notification.group == SmsReceiver.SMS_NOTIFICATION_GROUP
                } ?: 0
                if (remainingSms <= 1) {
                    nm.cancel(SmsReceiver.SMS_SUMMARY_NOTIF_ID)
                }
            } catch (_: Throwable) {}
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    ACTION_MARK_READ -> {
                        markThreadRead(context, threadId)
                        notifyChanges(context, threadId)
                    }
                    ACTION_DELETE -> {
                        deleteMessageOrThread(context, messageId, threadId)
                        notifyChanges(context, threadId)
                    }
                    ACTION_REPLY -> {
                        val remoteInput = RemoteInput.getResultsFromIntent(intent)
                        val replyText = remoteInput?.getCharSequence(KEY_TEXT_REPLY)?.toString()
                        if (!replyText.isNullOrBlank() && address.isNotBlank()) {
                            try {
                                val smsRepo = GlobalContext.get().get<ISmsRepository>()
                                smsRepo.sendSms(address, replyText, null)
                                if (threadId > 0) {
                                    smsRepo.markThreadAsRead(threadId)
                                }
                            } catch (_: Throwable) {}
                            notifyChanges(context, threadId)
                        }
                    }
                    ACTION_COPY_OTP -> {
                        val otpCode = intent.getStringExtra(EXTRA_OTP_CODE) ?: ""
                        if (otpCode.isNotBlank()) {
                            Handler(Looper.getMainLooper()).post {
                                try {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("OTP", otpCode))
                                    Toast.makeText(
                                        context,
                                        AppStrings.t("OTP copied: $otpCode"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } catch (_: Throwable) {}
                            }
                        }
                        val prefs = PreferenceManager(context)
                        when (prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_AUTO_ACTION, "none")) {
                            "mark_read" -> {
                                markThreadRead(context, threadId)
                                notifyChanges(context, threadId)
                            }
                            "delete" -> {
                                deleteMessageOrThread(context, messageId, threadId)
                                notifyChanges(context, threadId)
                            }
                        }
                    }
                    ACTION_ARCHIVE -> {
                        if (threadId > 0) {
                            PreferenceManager(context).setSmsThreadArchived(threadId, true)
                            markThreadRead(context, threadId)
                            notifyChanges(context, threadId)
                        }
                    }
                    ACTION_MUTE_SENDER -> {
                        if (address.isNotBlank()) {
                            PreferenceManager(context).setSmsMuted(address, true)
                            Handler(Looper.getMainLooper()).post {
                                Toast.makeText(
                                    context,
                                    AppStrings.t("Notifications muted for $address"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                    ACTION_BLOCK_SENDER -> {
                        if (address.isNotBlank()) {
                            val prefs = PreferenceManager(context)
                            BlockedNumbersManager.block(context, prefs, address)
                            markThreadRead(context, threadId)
                            notifyChanges(context, threadId)
                        }
                    }
                    ACTION_OPEN_BUBBLE -> {
                        val contactName = intent.getStringExtra(EXTRA_CONTACT_NAME)
                        val photoUri = intent.getStringExtra(EXTRA_PHOTO_URI)
                        if (Settings.canDrawOverlays(context)) {
                            Handler(Looper.getMainLooper()).post {
                                FloatingSmsService.start(
                                    context = context,
                                    threadId = threadId,
                                    address = address,
                                    contactName = contactName,
                                    photoUri = photoUri
                                )
                            }
                        }
                    }
                    ACTION_OTP_AUTO_TIMEOUT -> {
                        val autoAction = intent.getStringExtra(EXTRA_AUTO_ACTION) ?: "dismiss"
                        when (autoAction) {
                            "mark_read" -> {
                                markThreadRead(context, threadId)
                                notifyChanges(context, threadId)
                            }
                            "delete" -> {
                                deleteMessageOrThread(context, messageId, threadId)
                                notifyChanges(context, threadId)
                            }
                        }
                    }
                    ACTION_REMINDER -> {
                        if (threadId > 0 && isThreadStillUnread(context, threadId)) {
                            val sysNm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
                            val stillActive = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                                sysNm?.activeNotifications?.any { it.id == notifId } == true
                            } else true
                            if (stillActive && sysNm != null) {
                                val senderLabel = intent.getStringExtra(EXTRA_SENDER_LABEL) ?: address
                                val preview = intent.getStringExtra(EXTRA_MESSAGE_PREVIEW) ?: AppStrings.t("Unread message")
                                val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID) ?: SmsReceiver.SMS_CHANNEL_ID
                                val reminderNotif = NotificationCompat.Builder(context, channelId)
                                    .setSmallIcon(R.drawable.ic_notif_sms)
                                    .setContentTitle(AppStrings.t("Reminder: $senderLabel"))
                                    .setContentText(preview)
                                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                                    .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                                    .setAutoCancel(true)
                                    .build()
                                sysNm.notify(notifId + 100000, reminderNotif)
                            }
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun markThreadRead(context: Context, threadId: Long) {
        if (threadId <= 0) return
        try {
            val smsRepo = GlobalContext.get().get<ISmsRepository>()
            smsRepo.markThreadAsRead(threadId)
        } catch (_: Throwable) {
            val values = ContentValues().apply {
                put(Telephony.Sms.READ, 1)
            }
            context.contentResolver.update(
                Telephony.Sms.Inbox.CONTENT_URI,
                values,
                "${Telephony.Sms.THREAD_ID} = ?",
                arrayOf(threadId.toString())
            )
        }
    }

    private fun deleteMessageOrThread(context: Context, messageId: Long, threadId: Long) {
        if (messageId > 0) {
            context.contentResolver.delete(
                Telephony.Sms.CONTENT_URI,
                "${Telephony.Sms._ID} = ?",
                arrayOf(messageId.toString())
            )
        } else if (threadId > 0) {
            context.contentResolver.delete(
                Telephony.Sms.CONTENT_URI,
                "${Telephony.Sms.THREAD_ID} = ?",
                arrayOf(threadId.toString())
            )
        }
    }

    private fun isThreadStillUnread(context: Context, threadId: Long): Boolean {
        return try {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                arrayOf(Telephony.Sms._ID),
                "${Telephony.Sms.THREAD_ID} = ? AND ${Telephony.Sms.READ} = 0",
                arrayOf(threadId.toString()),
                null
            )?.use { it.count > 0 } ?: false
        } catch (_: Throwable) {
            false
        }
    }

    private fun notifyChanges(context: Context, threadId: Long) {
        try {
            context.contentResolver.notifyChange(Telephony.Sms.CONTENT_URI, null)
            context.contentResolver.notifyChange(Telephony.Sms.Inbox.CONTENT_URI, null)
            context.contentResolver.notifyChange(Uri.parse("content://mms-sms/conversations"), null)
            if (threadId > 0) {
                context.contentResolver.notifyChange(Uri.parse("content://mms-sms/conversations/$threadId"), null)
            }
        } catch (_: Throwable) {}
        SmsEventBus.notifyNewSms(threadId)
    }
}
