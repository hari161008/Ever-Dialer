package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import java.util.concurrent.ConcurrentHashMap

object MissedCallDurationStore {
    private const val PREFS_NAME = "missed_call_ringing_durations"
    private val memoryCache = ConcurrentHashMap<String, Long>()

    /**
     * Call-log provider writes run here, never on the caller's thread: the
     * call-end path calls updateProviderDuration()/updateProviderBlockedCall()
     * from the main thread, and a ContentResolver.update() against the
     * call-log provider can block for a noticeable time right when the call
     * screen is closing. Single thread keeps the retry attempts serialized
     * in order, exactly as the old main-thread Handler did.
     */
    private val ioExecutor = java.util.concurrent.Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "missed-call-duration-io").apply { isDaemon = true }
    }

    private fun normalize(number: String): String {
        return number.filter { it.isDigit() }.takeLast(10)
    }

    @Volatile
    private var cachedPrefs: SharedPreferences? = null

    private fun getPrefs(context: Context): SharedPreferences {
        return cachedPrefs ?: synchronized(this) {
            cachedPrefs ?: context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).also {
                cachedPrefs = it
            }
        }
    }

    fun saveDuration(context: Context, number: String, dateMillis: Long, durationSec: Long) {
        if (durationSec <= 0) return
        val digits = normalize(number)
        if (digits.isBlank()) return

        val keyMinute = "${digits}_${dateMillis / 60000L}"
        val keyExact = "${digits}_$dateMillis"
        val keyLatest = "${digits}_latest"

        if (memoryCache.size > 600) memoryCache.clear()
        memoryCache[keyMinute] = durationSec
        memoryCache[keyExact] = durationSec
        memoryCache[keyLatest] = durationSec

        try {
            getPrefs(context).edit()
                .putLong(keyMinute, durationSec)
                .putLong(keyExact, durationSec)
                .putString(keyLatest, "$dateMillis:$durationSec")
                .apply()
        } catch (_: Throwable) {}
    }

    fun clear(context: Context) {
        memoryCache.clear()
        try {
            getPrefs(context).edit().clear().apply()
        } catch (_: Throwable) {}
    }

    fun checkAutoReset(context: Context, prefs: PreferenceManager) {
        if (!prefs.getBoolean(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_ENABLED, false)) return
        val value = prefs.getInt(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_VALUE, 24).coerceAtLeast(1)
        val unit = prefs.getString(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_UNIT, "hours") ?: "hours"
        val intervalMs = if (unit == "days") value * 86400000L else value * 3600000L
        val lastReset = prefs.getLong(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_LAST_RESET, 0L)
        val now = System.currentTimeMillis()
        if (lastReset == 0L) {
            prefs.setLong(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_LAST_RESET, now)
        } else if (now - lastReset >= intervalMs) {
            clear(context)
            prefs.setLong(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_LAST_RESET, now)
        }
    }

    fun getDuration(context: Context, number: String, dateMillis: Long): Long {
        val appPrefs = try {
            org.koin.core.context.GlobalContext.get().get<PreferenceManager>()
        } catch (_: Throwable) { null }

        if (appPrefs != null && appPrefs.getBoolean(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_ENABLED, false)) {
            val value = appPrefs.getInt(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_VALUE, 24).coerceAtLeast(1)
            val unit = appPrefs.getString(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_UNIT, "hours") ?: "hours"
            val intervalMs = if (unit == "days") value * 86400000L else value * 3600000L
            if (System.currentTimeMillis() - dateMillis > intervalMs) {
                return 0L
            }
        }

        val digits = normalize(number)
        if (digits.isBlank()) return 0L

        val keyExact = "${digits}_$dateMillis"
        memoryCache[keyExact]?.let { if (it > 0) return it }

        val keyMinute = "${digits}_${dateMillis / 60000L}"
        memoryCache[keyMinute]?.let { if (it > 0) return it }

        // Try minute before and minute after in case boundary fell on minute flip
        memoryCache["${digits}_${(dateMillis / 60000L) - 1}"]?.let { if (it > 0) return it }
        memoryCache["${digits}_${(dateMillis / 60000L) + 1}"]?.let { if (it > 0) return it }

        try {
            val prefs = getPrefs(context)
            if (prefs.all.isEmpty()) return 0L

            val exact = prefs.getLong(keyExact, 0L)
            if (exact > 0) {
                memoryCache[keyExact] = exact
                return exact
            }
            val minute = prefs.getLong(keyMinute, 0L)
            if (minute > 0) {
                memoryCache[keyMinute] = minute
                return minute
            }
            val minPrev = prefs.getLong("${digits}_${(dateMillis / 60000L) - 1}", 0L)
            if (minPrev > 0) return minPrev
            val minNext = prefs.getLong("${digits}_${(dateMillis / 60000L) + 1}", 0L)
            if (minNext > 0) return minNext

            // Check latest entry for this number if within 3 minutes
            val latestStr = prefs.getString("${digits}_latest", null)
            if (!latestStr.isNullOrBlank()) {
                val parts = latestStr.split(":")
                if (parts.size == 2) {
                    val savedDate = parts[0].toLongOrNull() ?: 0L
                    val savedDur = parts[1].toLongOrNull() ?: 0L
                    if (savedDur > 0 && kotlin.math.abs(savedDate - dateMillis) <= 180000L) {
                        return savedDur
                    }
                }
            }
        } catch (_: Throwable) {}

        return 0L
    }

    /**
     * Fast-path lookup used when the experimental fast engine is enabled.
     * Takes a preloaded SharedPreferences map snapshot and pre-resolved auto-reset interval
     * so scanning hundreds of call log rows avoids repeated Koin lookups and `prefs.all` copies.
     */
    fun getAllSnapshot(context: Context): Map<String, *> = try {
        getPrefs(context).all
    } catch (_: Throwable) {
        emptyMap<String, Any>()
    }

    fun getDurationFast(
        snapshot: Map<String, *>,
        digits10: String,
        dateMillis: Long,
        autoResetIntervalMs: Long?,
        nowMs: Long
    ): Long {
        if (digits10.isBlank() || snapshot.isEmpty()) return 0L
        if (autoResetIntervalMs != null && nowMs - dateMillis > autoResetIntervalMs) return 0L

        val keyExact = "${digits10}_$dateMillis"
        memoryCache[keyExact]?.let { if (it > 0) return it }
        (snapshot[keyExact] as? Long)?.takeIf { it > 0L }?.let {
            memoryCache[keyExact] = it
            return it
        }

        val minute = dateMillis / 60000L
        val keyMinute = "${digits10}_$minute"
        memoryCache[keyMinute]?.let { if (it > 0) return it }
        (snapshot[keyMinute] as? Long)?.takeIf { it > 0L }?.let {
            memoryCache[keyMinute] = it
            return it
        }

        (memoryCache["${digits10}_${minute - 1}"] ?: (snapshot["${digits10}_${minute - 1}"] as? Long))
            ?.takeIf { it > 0L }?.let { return it }
        (memoryCache["${digits10}_${minute + 1}"] ?: (snapshot["${digits10}_${minute + 1}"] as? Long))
            ?.takeIf { it > 0L }?.let { return it }

        val latestStr = snapshot["${digits10}_latest"] as? String
        if (!latestStr.isNullOrBlank()) {
            val colonIdx = latestStr.indexOf(':')
            if (colonIdx > 0 && colonIdx < latestStr.length - 1) {
                val savedDate = latestStr.substring(0, colonIdx).toLongOrNull() ?: 0L
                val savedDur = latestStr.substring(colonIdx + 1).toLongOrNull() ?: 0L
                if (savedDur > 0 && kotlin.math.abs(savedDate - dateMillis) <= 180000L) {
                    return savedDur
                }
            }
        }
        return 0L
    }

    fun updateProviderDuration(context: Context, number: String, durationSec: Long) {
        if (durationSec <= 0 || !DefaultDialerManager.isCallLogAccessAllowed(context)) return
        val handler = Handler(Looper.getMainLooper())
        val updateWork = Runnable {
            try {
                val values = ContentValues().apply {
                    put(CallLog.Calls.DURATION, durationSec)
                }
                val where = "${CallLog.Calls.NUMBER} = ? AND ${CallLog.Calls.TYPE} = ? AND ${CallLog.Calls.DURATION} = 0 AND ${CallLog.Calls.DATE} >= ?"
                val args = arrayOf(
                    number,
                    CallLog.Calls.MISSED_TYPE.toString(),
                    (System.currentTimeMillis() - 90000L).toString()
                )
                context.applicationContext.contentResolver.update(CallLog.Calls.CONTENT_URI, values, where, args)
            } catch (_: Throwable) {}
        }

        // Run immediately and retry shortly after as telecom writes call log asynchronously.
        // Same timing as before, but the provider write itself is off the main thread.
        ioExecutor.execute(updateWork)
        handler.postDelayed({ ioExecutor.execute(updateWork) }, 600)
        handler.postDelayed({ ioExecutor.execute(updateWork) }, 1500)
    }

    fun updateProviderBlockedCall(context: Context, number: String, durationSec: Long, callDate: Long) {
        if (!DefaultDialerManager.isCallLogAccessAllowed(context)) return
        val finalDuration = durationSec.coerceAtLeast(1L)
        val handler = Handler(Looper.getMainLooper())
        var updateCount = 0
        val updateWork = object : Runnable {
            override fun run() {
                updateCount++
                var matched = false
                try {
                    val values = ContentValues().apply {
                        put(CallLog.Calls.DURATION, finalDuration)
                        put(CallLog.Calls.TYPE, CallLog.Calls.BLOCKED_TYPE)
                    }
                    val where = "${CallLog.Calls.NUMBER} = ? AND ${CallLog.Calls.DATE} >= ?"
                    val args = arrayOf(
                        number,
                        (System.currentTimeMillis() - 90000L).toString()
                    )
                    val rowsUpdated = context.applicationContext.contentResolver.update(CallLog.Calls.CONTENT_URI, values, where, args)
                    if (rowsUpdated > 0) {
                        matched = true
                    }
                } catch (_: Throwable) {}

                // If after retries still no matching row was found in provider, insert directly as fallback
                if (!matched && updateCount >= 3) {
                    try {
                        val values = ContentValues().apply {
                            put(CallLog.Calls.NUMBER, number)
                            put(CallLog.Calls.DATE, callDate)
                            put(CallLog.Calls.DURATION, finalDuration)
                            put(CallLog.Calls.TYPE, CallLog.Calls.BLOCKED_TYPE)
                            put(CallLog.Calls.NEW, 1)
                        }
                        context.applicationContext.contentResolver.insert(CallLog.Calls.CONTENT_URI, values)
                    } catch (_: Throwable) {}
                }
            }
        }

        // Same timing as before, but the provider write itself is off the main thread.
        ioExecutor.execute(updateWork)
        handler.postDelayed({ ioExecutor.execute(updateWork) }, 600)
        handler.postDelayed({ ioExecutor.execute(updateWork) }, 1600)
    }
}
