package com.coolappstore.everdialer.by.svhp.controller.sms

import android.app.NotificationManager
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class SuppressedSmsLogEntry(
    val timestamp: Long,
    val sender: String,
    val preview: String,
    val reason: String,
    val otpCode: String?
)

object SmsNotificationExtrasHelper {

    private val PROMO_REGEX = Regex(
        """\b(offer|discount|sale|cashback|coupon|promo|voucher|flat\s+\d+%|up\s+to\s+\d+%|unsubscribe|limited\s+time|deal\s+of)\b""",
        RegexOption.IGNORE_CASE
    )
    private val BANKING_REGEX = Regex(
        """\b(debited|credited|a/c|acct|account|txn|transaction|upi|imps|neft|rtgs|avl\s*bal|available\s+balance|card\s+ending|spent\s+on)\b""",
        RegexOption.IGNORE_CASE
    )
    private val DELIVERY_REGEX = Regex(
        """\b(shipped|out\s+for\s+delivery|delivered|tracking|awb|courier|parcel|dispatched|arriving\s+today|order\s*(?:id|no|#)?)\b""",
        RegexOption.IGNORE_CASE
    )

    fun normalizePhoneKey(address: String): String {
        val digits = address.filter(Char::isDigit)
        return if (digits.length >= 7) digits.takeLast(10) else address.trim().lowercase()
    }

    fun getContactOverrides(prefs: PreferenceManager): Map<String, String> {
        val raw = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_CONTACT_OVERRIDES, "") ?: ""
        if (raw.isBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k ->
                    val v = obj.optString(k, "normal")
                    if (v.isNotBlank() && v != "normal") put(k, v)
                }
            }
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    fun setContactOverride(prefs: PreferenceManager, address: String, mode: String) {
        val key = normalizePhoneKey(address)
        if (key.isBlank()) return
        val map = getContactOverrides(prefs).toMutableMap()
        if (mode == "normal" || mode.isBlank()) {
            map.remove(key)
        } else {
            map[key] = mode
        }
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        prefs.setString(PreferenceManager.KEY_SMS_NOTIF_CONTACT_OVERRIDES, obj.toString())
    }

    fun getOverrideForSender(prefs: PreferenceManager, address: String): String {
        val key = normalizePhoneKey(address)
        return getContactOverrides(prefs)[key] ?: "normal"
    }

    fun recordSuppressedNotification(
        prefs: PreferenceManager,
        sender: String,
        message: String,
        reason: String,
        otpCode: String?
    ) {
        if (!prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_LOG_SUPPRESSED, true)) return
        try {
            val raw = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_SUPPRESSED_LOG, "[]") ?: "[]"
            val arr = try { JSONArray(raw) } catch (_: Throwable) { JSONArray() }
            val entry = JSONObject().apply {
                put("ts", System.currentTimeMillis())
                put("sender", sender)
                put("preview", message.take(160))
                put("reason", reason)
                if (!otpCode.isNullOrBlank()) put("otp", otpCode)
            }
            val updated = JSONArray().apply {
                put(entry)
                val limit = minOf(arr.length(), 29)
                for (i in 0 until limit) {
                    put(arr.getJSONObject(i))
                }
            }
            prefs.setString(PreferenceManager.KEY_SMS_NOTIF_SUPPRESSED_LOG, updated.toString())
        } catch (_: Throwable) {}
    }

    fun getSuppressedLog(prefs: PreferenceManager): List<SuppressedSmsLogEntry> {
        val raw = prefs.getString(PreferenceManager.KEY_SMS_NOTIF_SUPPRESSED_LOG, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        SuppressedSmsLogEntry(
                            timestamp = obj.optLong("ts", 0L),
                            sender = obj.optString("sender", "Unknown"),
                            preview = obj.optString("preview", ""),
                            reason = obj.optString("reason", "Filtered"),
                            otpCode = obj.optString("otp", "").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun clearSuppressedLog(prefs: PreferenceManager) {
        prefs.setString(PreferenceManager.KEY_SMS_NOTIF_SUPPRESSED_LOG, "[]")
    }

    fun detectSmartCategory(message: String): String? {
        return when {
            BANKING_REGEX.containsMatchIn(message) -> "banking"
            DELIVERY_REGEX.containsMatchIn(message) -> "delivery"
            PROMO_REGEX.containsMatchIn(message) -> "promo"
            else -> null
        }
    }

    fun trackActiveOtpNotif(prefs: PreferenceManager, notifId: Int) {
        val current = (prefs.getString(PreferenceManager.KEY_SMS_NOTIF_ACTIVE_OTP_NOTIFS, "") ?: "")
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toMutableSet()
        current.add(notifId)
        prefs.setString(PreferenceManager.KEY_SMS_NOTIF_ACTIVE_OTP_NOTIFS, current.joinToString(","))
    }

    fun clearActiveOtpNotifsOnUnlock(context: Context) {
        val prefs = PreferenceManager(context)
        if (!prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_AUTO_CLEAR_UNLOCK, false)) return
        val ids = (prefs.getString(PreferenceManager.KEY_SMS_NOTIF_ACTIVE_OTP_NOTIFS, "") ?: "")
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
        if (ids.isEmpty()) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        ids.forEach { id ->
            try { nm.cancel(id) } catch (_: Throwable) {}
        }
        prefs.setString(PreferenceManager.KEY_SMS_NOTIF_ACTIVE_OTP_NOTIFS, "")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                val remaining = nm.activeNotifications.count {
                    it.id != SmsReceiver.SMS_SUMMARY_NOTIF_ID && it.notification.group == SmsReceiver.SMS_NOTIFICATION_GROUP
                }
                if (remaining == 0) {
                    nm.cancel(SmsReceiver.SMS_SUMMARY_NOTIF_ID)
                }
            } catch (_: Throwable) {}
        }
    }

    fun triggerFlashBlink(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return@launch
                val cameraId = cm.cameraIdList.firstOrNull { id ->
                    val chars = cm.getCameraCharacteristics(id)
                    val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                    val facing = chars.get(CameraCharacteristics.LENS_FACING)
                    hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
                } ?: return@launch

                repeat(2) {
                    cm.setTorchMode(cameraId, true)
                    delay(90)
                    cm.setTorchMode(cameraId, false)
                    delay(110)
                }
            } catch (_: Throwable) {}
        }
    }

    fun triggerCustomVibration(context: Context, patternKey: String) {
        if (patternKey == "default" || patternKey == "off") return
        val timings = when (patternKey) {
            "short" -> longArrayOf(0, 120)
            "double" -> longArrayOf(0, 120, 90, 120)
            "long" -> longArrayOf(0, 420)
            else -> return
        }
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, -1)
            }
        } catch (_: Throwable) {}
    }
}
