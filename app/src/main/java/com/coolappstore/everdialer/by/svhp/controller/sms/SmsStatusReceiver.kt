package com.coolappstore.everdialer.by.svhp.controller.sms

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Telephony
import android.telephony.SmsMessage
import android.widget.Toast
import com.coolappstore.everdialer.by.svhp.controller.util.AppStrings
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.SmsCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Handles SMS sent and delivery report broadcasts from [android.telephony.SmsManager],
 * updating the Telephony SMS row status and optionally showing status toasts.
 */
class SmsStatusReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_SMS_SENT = "com.coolappstore.everdialer.SMS_SENT_STATUS"
        const val ACTION_SMS_DELIVERED = "com.coolappstore.everdialer.SMS_DELIVERED_STATUS"
        const val ACTION_MMS_SENT = "com.coolappstore.everdialer.MMS_SENT_STATUS"

        const val EXTRA_MESSAGE_URI = "message_uri"
        const val EXTRA_THREAD_ID = "thread_id"
        const val EXTRA_ADDRESS = "address"
        const val EXTRA_PART_INDEX = "part_index"
        const val EXTRA_PART_COUNT = "part_count"
        const val EXTRA_TOKEN = "message_token"
        const val EXTRA_PDU_PATH = "pdu_path"

        // Deduplicates toasts if messageUri is null (e.g. when app is not default SMS app)
        private val handledSentTokens = ConcurrentHashMap.newKeySet<String>()
        private val handledDeliveredTokens = ConcurrentHashMap.newKeySet<String>()
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val messageUriStr = intent.getStringExtra(EXTRA_MESSAGE_URI)
        val messageUri = messageUriStr?.let { runCatching { Uri.parse(it) }.getOrNull() }
        val threadId = intent.getLongExtra(EXTRA_THREAD_ID, -1L)
        val partIndex = intent.getIntExtra(EXTRA_PART_INDEX, 0)
        val partCount = intent.getIntExtra(EXTRA_PART_COUNT, 1).coerceAtLeast(1)
        val token = intent.getStringExtra(EXTRA_TOKEN)
        val resultCodeSnapshot = resultCode
        val pdu = intent.getByteArrayExtra("pdu")
        val format = intent.getStringExtra("format")
        val pduPath = intent.getStringExtra(EXTRA_PDU_PATH)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferenceManager(context)
                val showToast = prefs.getBoolean(PreferenceManager.KEY_SMS_SENT_RECEIVED_TOAST, false)

                when (action) {
                    ACTION_SMS_SENT -> {
                        handleSmsSent(
                            context = context,
                            messageUri = messageUri,
                            threadId = threadId,
                            partIndex = partIndex,
                            partCount = partCount,
                            token = token,
                            resultCode = resultCodeSnapshot,
                            showToast = showToast
                        )
                    }
                    ACTION_SMS_DELIVERED -> {
                        handleSmsDelivered(
                            context = context,
                            messageUri = messageUri,
                            threadId = threadId,
                            token = token,
                            resultCode = resultCodeSnapshot,
                            pdu = pdu,
                            format = format,
                            showToast = showToast
                        )
                    }
                    ACTION_MMS_SENT -> {
                        handleMmsSent(
                            context = context,
                            messageUri = messageUri,
                            threadId = threadId,
                            pduPath = pduPath,
                            resultCode = resultCodeSnapshot,
                            showToast = showToast
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleSmsSent(
        context: Context,
        messageUri: Uri?,
        threadId: Long,
        partIndex: Int,
        partCount: Int,
        token: String?,
        resultCode: Int,
        showToast: Boolean
    ) {
        val isSuccess = resultCode == Activity.RESULT_OK
        val messageId = messageUri?.lastPathSegment?.toLongOrNull() ?: -1L
        var shouldToast = false
        var toastText: String? = null

        if (!isSuccess) {
            var alreadyFailed = false
            if (messageUri != null) {
                alreadyFailed = queryCurrentType(context, messageUri) == Telephony.Sms.MESSAGE_TYPE_FAILED
                if (!alreadyFailed) {
                    val values = ContentValues().apply {
                        put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_FAILED)
                        put(Telephony.Sms.STATUS, Telephony.Sms.STATUS_FAILED)
                    }
                    runCatching { context.contentResolver.update(messageUri, values, null, null) }
                    SmsCache.updateMessageStatus(
                        threadId = threadId,
                        messageId = messageId,
                        newType = Telephony.Sms.MESSAGE_TYPE_FAILED,
                        newDeliveryStatus = Telephony.Sms.STATUS_FAILED
                    )
                    notifyChanges(context, threadId)
                }
            } else if (token != null) {
                alreadyFailed = !handledSentTokens.add("fail:$token")
            }
            if (showToast && !alreadyFailed) {
                shouldToast = true
                toastText = AppStrings.t("Failed to send message")
            }
        } else if (partIndex >= partCount - 1) {
            var updatedToSent = false
            if (messageUri != null) {
                val currentType = queryCurrentType(context, messageUri)
                if (currentType != Telephony.Sms.MESSAGE_TYPE_FAILED) {
                    if (currentType != Telephony.Sms.MESSAGE_TYPE_SENT) {
                        val values = ContentValues().apply {
                            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
                        }
                        runCatching { context.contentResolver.update(messageUri, values, null, null) }
                        SmsCache.updateMessageStatus(
                            threadId = threadId,
                            messageId = messageId,
                            newType = Telephony.Sms.MESSAGE_TYPE_SENT
                        )
                        notifyChanges(context, threadId)
                    }
                    updatedToSent = token == null || handledSentTokens.add("ok:$token")
                }
            } else {
                updatedToSent = token == null || handledSentTokens.add("ok:$token")
            }
            if (showToast && updatedToSent) {
                shouldToast = true
                toastText = AppStrings.t("Message sent")
            }
        }

        if (shouldToast && toastText != null) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, toastText, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun handleSmsDelivered(
        context: Context,
        messageUri: Uri?,
        threadId: Long,
        token: String?,
        resultCode: Int,
        pdu: ByteArray?,
        format: String?,
        showToast: Boolean
    ) {
        val statusFromPdu: Int? = if (pdu != null) {
            runCatching {
                val sms = if (format != null) {
                    SmsMessage.createFromPdu(pdu, format)
                } else {
                    @Suppress("DEPRECATION")
                    SmsMessage.createFromPdu(pdu)
                }
                sms?.status
            }.getOrNull()
        } else null

        val isDelivered = when {
            statusFromPdu != null -> statusFromPdu in 0..31
            else -> resultCode == Activity.RESULT_OK
        }
        val isFailed = statusFromPdu != null && statusFromPdu >= Telephony.Sms.STATUS_FAILED

        val messageId = messageUri?.lastPathSegment?.toLongOrNull() ?: -1L
        var shouldShowDeliveredToast = false

        if (isDelivered) {
            var newlyDelivered = false
            if (messageUri != null) {
                val currentStatus = queryCurrentStatus(context, messageUri)
                if (currentStatus != Telephony.Sms.STATUS_COMPLETE) {
                    val values = ContentValues().apply {
                        put(Telephony.Sms.STATUS, Telephony.Sms.STATUS_COMPLETE)
                    }
                    runCatching { context.contentResolver.update(messageUri, values, null, null) }
                    SmsCache.updateMessageStatus(
                        threadId = threadId,
                        messageId = messageId,
                        newDeliveryStatus = Telephony.Sms.STATUS_COMPLETE
                    )
                    notifyChanges(context, threadId)
                    newlyDelivered = token == null || handledDeliveredTokens.add("ok:$token")
                }
            } else {
                newlyDelivered = token == null || handledDeliveredTokens.add("ok:$token")
            }
            if (showToast && newlyDelivered) {
                shouldShowDeliveredToast = true
            }
        } else if (isFailed && messageUri != null) {
            val currentStatus = queryCurrentStatus(context, messageUri)
            if (currentStatus != Telephony.Sms.STATUS_COMPLETE && currentStatus != Telephony.Sms.STATUS_FAILED) {
                val values = ContentValues().apply {
                    put(Telephony.Sms.STATUS, Telephony.Sms.STATUS_FAILED)
                }
                runCatching { context.contentResolver.update(messageUri, values, null, null) }
                SmsCache.updateMessageStatus(
                    threadId = threadId,
                    messageId = messageId,
                    newDeliveryStatus = Telephony.Sms.STATUS_FAILED
                )
                notifyChanges(context, threadId)
            }
        }

        if (shouldShowDeliveredToast) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, AppStrings.t("Message delivered"), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun handleMmsSent(
        context: Context,
        messageUri: Uri?,
        threadId: Long,
        pduPath: String?,
        resultCode: Int,
        showToast: Boolean
    ) {
        if (!pduPath.isNullOrBlank()) {
            runCatching { java.io.File(pduPath).delete() }
        }
        val isSuccess = resultCode == Activity.RESULT_OK
        if (messageUri != null) {
            val values = ContentValues().apply {
                put(
                    Telephony.Mms.MESSAGE_BOX,
                    if (isSuccess) Telephony.Mms.MESSAGE_BOX_SENT else Telephony.Mms.MESSAGE_BOX_FAILED
                )
            }
            runCatching { context.contentResolver.update(messageUri, values, null, null) }
            try {
                context.contentResolver.notifyChange(Telephony.Mms.CONTENT_URI, null)
                context.contentResolver.notifyChange(Uri.parse("content://mms-sms/conversations"), null)
                if (threadId > 0) {
                    context.contentResolver.notifyChange(Uri.parse("content://mms-sms/conversations/$threadId"), null)
                }
            } catch (_: Throwable) {}
            SmsEventBus.notifyNewSms(if (threadId > 0) threadId else null)
        }
        if (showToast) {
            val msg = AppStrings.t(if (isSuccess) "Message sent" else "Failed to send message")
            withContext(Dispatchers.Main) {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun queryCurrentType(context: Context, uri: Uri): Int? {
        return try {
            context.contentResolver.query(uri, arrayOf(Telephony.Sms.TYPE), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getInt(0) else null
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun queryCurrentStatus(context: Context, uri: Uri): Int? {
        return try {
            context.contentResolver.query(uri, arrayOf(Telephony.Sms.STATUS), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getInt(0) else null
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun notifyChanges(context: Context, threadId: Long) {
        try {
            context.contentResolver.notifyChange(Telephony.Sms.CONTENT_URI, null)
            context.contentResolver.notifyChange(Telephony.Sms.Sent.CONTENT_URI, null)
            context.contentResolver.notifyChange(Uri.parse("content://mms-sms/conversations"), null)
            if (threadId > 0) {
                context.contentResolver.notifyChange(Uri.parse("content://mms-sms/conversations/$threadId"), null)
            }
        } catch (_: Throwable) {}
        SmsEventBus.notifyNewSms(if (threadId > 0) threadId else null)
    }
}
