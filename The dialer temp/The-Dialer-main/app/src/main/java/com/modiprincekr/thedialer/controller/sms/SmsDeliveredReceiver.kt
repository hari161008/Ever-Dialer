package com.modiprincekr.thedialer.controller.sms

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Telephony
import com.modiprincekr.thedialer.controller.SmsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

/**
 * Handles carrier delivery status reports (ACTION_SMS_DELIVERED).
 * When Activity.RESULT_OK is received, updates Telephony.Sms.STATUS to STATUS_COMPLETE (0)
 * in content://sms and triggers SmsViewModel reload.
 */
class SmsDeliveredReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_SMS_DELIVERED = "com.modiprincekr.thedialer.SMS_DELIVERED"
        const val EXTRA_MESSAGE_URI = "message_uri"
        const val EXTRA_MESSAGE_ID = "message_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_SMS_DELIVERED) return

        val uriStr = intent.getStringExtra(EXTRA_MESSAGE_URI)
        val msgId = intent.getLongExtra(EXTRA_MESSAGE_ID, -1L)

        val targetUri = when {
            !uriStr.isNullOrBlank() -> Uri.parse(uriStr)
            msgId > 0 -> Uri.parse("content://sms/$msgId")
            else -> null
        } ?: return

        val isDelivered = resultCode == Activity.RESULT_OK

        if (isDelivered) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val values = ContentValues().apply {
                        put(Telephony.Sms.STATUS, Telephony.Sms.STATUS_COMPLETE) // 0
                    }
                    context.contentResolver.update(targetUri, values, null, null)

                    val smsVM = try {
                        GlobalContext.get().getOrNull<SmsViewModel>()
                    } catch (_: Throwable) { null }
                    smsVM?.reloadConversations()
                } catch (e: Throwable) {
                    android.util.Log.e("SmsDeliveredReceiver", "Failed to update SMS status", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
