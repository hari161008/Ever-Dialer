package com.coolappstore.evercallrecorder.by.svhp.services.call

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.coolappstore.evercallrecorder.by.svhp.data.call.CallDirection
import com.coolappstore.evercallrecorder.by.svhp.data.call.EnrichedCallData
import com.coolappstore.evercallrecorder.by.svhp.utils.AppLogger
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

/**
 * Persistent metadata for recordings (especially 3rd-party VoIP app calls where
 * the system CallLog has no entry and filenames may not include package/caller info).
 */
data class RecordingMetadataEntry(
    val uri: String,
    val fileName: String,
    val timestamp: Long,
    val packageName: String? = null,
    val appName: String? = null,
    val callerName: String? = null,
    val phoneNumber: String? = null,
    val direction: String = "out"
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("uri", uri)
        put("fileName", fileName)
        put("timestamp", timestamp)
        put("packageName", packageName ?: "")
        put("appName", appName ?: "")
        put("callerName", callerName ?: "")
        put("phoneNumber", phoneNumber ?: "")
        put("direction", direction)
    }

    companion object {
        fun fromJson(json: JSONObject): RecordingMetadataEntry? {
            return try {
                RecordingMetadataEntry(
                    uri = json.optString("uri", ""),
                    fileName = json.optString("fileName", ""),
                    timestamp = json.optLong("timestamp", 0L),
                    packageName = json.optString("packageName").takeIf { it.isNotBlank() },
                    appName = json.optString("appName").takeIf { it.isNotBlank() },
                    callerName = json.optString("callerName").takeIf { it.isNotBlank() },
                    phoneNumber = json.optString("phoneNumber").takeIf { it.isNotBlank() },
                    direction = json.optString("direction", "out")
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

object RecordingMetadataStore {
    private const val TAG = "SCR:RecordingMetaStore"
    private const val PREFS_NAME = "recording_metadata_store"
    private const val KEY_ENTRIES = "entries_json"
    private const val KEY_VOIP_EVENTS = "voip_events_json"
    private const val MAX_ENTRIES = 1000
    private const val MAX_VOIP_EVENTS = 200

    private val appIconCache = ConcurrentHashMap<String, ImageBitmap>()
    private val appNameCache = ConcurrentHashMap<String, String>()

    private fun getPrefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    @Synchronized
    private fun loadAll(context: Context): MutableList<RecordingMetadataEntry> {
        val raw = getPrefs(context).getString(KEY_ENTRIES, null) ?: return mutableListOf()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<RecordingMetadataEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                RecordingMetadataEntry.fromJson(obj)?.let { list.add(it) }
            }
            list
        } catch (e: Exception) {
            AppLogger.e(TAG, "Failed to parse recording metadata store", e)
            mutableListOf()
        }
    }

    @Synchronized
    private fun saveAll(context: Context, entries: List<RecordingMetadataEntry>) {
        val trimmed = if (entries.size > MAX_ENTRIES) entries.takeLast(MAX_ENTRIES) else entries
        val arr = JSONArray()
        trimmed.forEach { arr.put(it.toJson()) }
        getPrefs(context).edit().putString(KEY_ENTRIES, arr.toString()).apply()
    }

    @Synchronized
    fun saveRecordingMetadata(
        context: Context,
        uri: String,
        fileName: String,
        metadata: EnrichedCallData,
        timestamp: Long = System.currentTimeMillis()
    ) {
        val pkg = metadata.packageName?.takeIf { it.isNotBlank() }
        val resolvedAppName = pkg?.let { resolveAppName(context, it) }
        val dirStr = when (metadata.direction) {
            CallDirection.INCOMING -> "in"
            CallDirection.OUTGOING -> "out"
        }
        val entry = RecordingMetadataEntry(
            uri = uri,
            fileName = fileName,
            timestamp = timestamp,
            packageName = pkg,
            appName = resolvedAppName,
            callerName = metadata.callerName?.takeIf { it.isNotBlank() },
            phoneNumber = metadata.getBestNumber().takeIf { it.isNotBlank() },
            direction = dirStr
        )

        val all = loadAll(context)
        all.removeAll { it.uri == uri }
        all.add(entry)
        saveAll(context, all)
    }

    @Synchronized
    fun updateCallerInfoIfMissing(
        context: Context,
        packageName: String?,
        callerName: String?,
        phoneNumber: String?
    ) {
        if (packageName.isNullOrBlank()) return
        if (callerName.isNullOrBlank() && phoneNumber.isNullOrBlank()) return
        val all = loadAll(context)
        val now = System.currentTimeMillis()
        val idx = all.indexOfLast {
            it.packageName == packageName && abs(now - it.timestamp) <= 120_000L
        }
        if (idx < 0) return
        val old = all[idx]
        val updated = old.copy(
            callerName = old.callerName ?: callerName?.takeIf { it.isNotBlank() },
            phoneNumber = old.phoneNumber ?: phoneNumber?.takeIf { it.isNotBlank() }
        )
        if (updated != old) {
            all[idx] = updated
            saveAll(context, all)
        }
    }

    @Synchronized
    fun getAllMap(context: Context): List<RecordingMetadataEntry> = loadAll(context)

    fun findInList(
        entries: List<RecordingMetadataEntry>,
        uri: String,
        fileName: String,
        timestampMs: Long
    ): RecordingMetadataEntry? {
        entries.firstOrNull { it.uri == uri }?.let { return it }
        entries.firstOrNull { it.fileName == fileName }?.let { return it }
        if (timestampMs > 0L) {
            var best: RecordingMetadataEntry? = null
            var bestDiff = Long.MAX_VALUE
            for (e in entries) {
                val diff = abs(e.timestamp - timestampMs)
                if (diff <= 15_000L && diff < bestDiff) {
                    bestDiff = diff
                    best = e
                }
            }
            if (best != null) return best
        }
        return null
    }

    @Synchronized
    fun removeByUri(context: Context, uri: String) {
        val all = loadAll(context)
        if (all.removeAll { it.uri == uri }) {
            saveAll(context, all)
        }
    }

    @Synchronized
    fun saveVoipCallEvent(
        context: Context,
        packageName: String,
        callerName: String?,
        phoneNumber: String?,
        direction: String,
        timestamp: Long = System.currentTimeMillis()
    ) {
        if (packageName.isBlank()) return
        val appName = resolveAppName(context, packageName)
        val events = loadVoipEvents(context)
        // Update most recent event for the same package within 2 minutes if it's the same call
        val existingIdx = events.indexOfLast {
            it.packageName == packageName && abs(timestamp - it.timestamp) <= 120_000L
        }
        val entry = RecordingMetadataEntry(
            uri = "",
            fileName = "",
            timestamp = timestamp,
            packageName = packageName,
            appName = appName,
            callerName = callerName?.takeIf { it.isNotBlank() },
            phoneNumber = phoneNumber?.takeIf { it.isNotBlank() },
            direction = direction
        )
        if (existingIdx >= 0) {
            val old = events[existingIdx]
            events[existingIdx] = old.copy(
                appName = appName,
                callerName = entry.callerName ?: old.callerName,
                phoneNumber = entry.phoneNumber ?: old.phoneNumber,
                timestamp = old.timestamp
            )
        } else {
            events.add(entry)
        }
        val trimmed = if (events.size > MAX_VOIP_EVENTS) events.takeLast(MAX_VOIP_EVENTS) else events
        val arr = JSONArray()
        trimmed.forEach { arr.put(it.toJson()) }
        getPrefs(context).edit().putString(KEY_VOIP_EVENTS, arr.toString()).apply()
    }

    @Synchronized
    fun getVoipEvents(context: Context): List<RecordingMetadataEntry> = loadVoipEvents(context)

    fun findVoipEventNearTime(
        events: List<RecordingMetadataEntry>,
        timestampMs: Long,
        windowMs: Long = 120_000L
    ): RecordingMetadataEntry? {
        if (timestampMs <= 0L || events.isEmpty()) return null
        var best: RecordingMetadataEntry? = null
        var bestDiff = Long.MAX_VALUE
        for (e in events) {
            val diff = abs(e.timestamp - timestampMs)
            if (diff <= windowMs && diff < bestDiff) {
                bestDiff = diff
                best = e
            }
        }
        return best
    }

    private fun loadVoipEvents(context: Context): MutableList<RecordingMetadataEntry> {
        val raw = getPrefs(context).getString(KEY_VOIP_EVENTS, null) ?: return mutableListOf()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<RecordingMetadataEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                RecordingMetadataEntry.fromJson(obj)?.let { list.add(it) }
            }
            list
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    fun resolveAppName(context: Context, packageName: String): String {
        appNameCache[packageName]?.let { return it }
        val pm = context.applicationContext.packageManager
        val resolved = try {
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            KNOWN_APP_NAMES[packageName] ?: packageName
        } catch (_: Exception) {
            KNOWN_APP_NAMES[packageName] ?: packageName
        }
        appNameCache[packageName] = resolved
        return resolved
    }

    fun loadAppIcon(context: Context, packageName: String): ImageBitmap? {
        appIconCache[packageName]?.let { return it }
        val pm = context.applicationContext.packageManager
        val bitmap = try {
            val drawable = pm.getApplicationIcon(packageName)
            drawableToImageBitmap(drawable, maxSizePx = 72)
        } catch (_: Exception) {
            null
        }
        if (bitmap != null) {
            appIconCache[packageName] = bitmap
        }
        return bitmap
    }

    private fun drawableToImageBitmap(drawable: Drawable, maxSizePx: Int): ImageBitmap {
        val w = (drawable.intrinsicWidth.takeIf { it > 0 } ?: maxSizePx).coerceAtMost(maxSizePx)
        val h = (drawable.intrinsicHeight.takeIf { it > 0 } ?: maxSizePx).coerceAtMost(maxSizePx)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bmp.asImageBitmap()
    }

    /**
     * Checks whether [packageName] belongs to a system/default telephony dialer
     * rather than a 3rd-party VoIP app.
     */
    fun isSystemDialerPackage(context: Context, packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return true
        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? android.telecom.TelecomManager
        return packageName == telecomManager?.systemDialerPackage ||
            packageName == telecomManager?.defaultDialerPackage ||
            packageName == "com.android.phone" ||
            packageName == "com.android.server.telecom"
    }

    private val KNOWN_APP_NAMES = mapOf(
        "com.whatsapp" to "WhatsApp",
        "com.whatsapp.w4b" to "WhatsApp Business",
        "org.telegram.messenger" to "Telegram",
        "org.telegram.messenger.web" to "Telegram",
        "org.thunderdog.challegram" to "Telegram X",
        "org.thoughtcrime.securesms" to "Signal",
        "com.google.android.apps.tachyon" to "Google Meet",
        "com.google.android.apps.meetings" to "Google Meet",
        "com.instagram.android" to "Instagram",
        "com.discord" to "Discord",
        "com.facebook.orca" to "Messenger",
        "com.facebook.mlite" to "Messenger Lite",
        "com.viber.voip" to "Viber",
        "com.skype.raider" to "Skype",
        "com.microsoft.teams" to "Microsoft Teams",
        "us.zoom.videomeetings" to "Zoom",
        "com.Slack" to "Slack",
        "com.snapchat.android" to "Snapchat",
        "jp.naver.line.android" to "LINE",
        "com.tencent.mm" to "WeChat"
    )
}
