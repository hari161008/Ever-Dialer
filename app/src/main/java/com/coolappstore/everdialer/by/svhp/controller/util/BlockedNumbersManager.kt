package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.BlockedNumberContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Single source of truth for Ever Dialer's number-blocking feature.
 *
 * Fully integrated with Android's system-wide [BlockedNumberContract] provider:
 * - System-wide blocked numbers (from Android settings, Google Phone, Messages, etc.) are read and displayed.
 * - When Ever Dialer blocks a number, it writes to both app preferences and the system-wide BlockedNumberContract.
 * - When checking if a number is blocked, [BlockedNumberContract.isBlocked] is queried directly for system-wide accuracy.
 * - CallService and all UI screens automatically reject and reflect blocked numbers system-wide.
 */
object BlockedNumbersManager {

    private const val CACHE_TTL_MS = 15_000L

    private val ioScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val refreshLock = Any()

    @Volatile private var cachedCanUseSystem: Boolean? = null
    @Volatile private var cachedCanUseSystemAtMs: Long = 0L
    @Volatile private var cachedSystemList: List<String>? = null
    @Volatile private var cachedSystemListAtMs: Long = 0L
    @Volatile private var refreshInFlight = false
    @Volatile private var observerRegistered = false

    private val _blockedStateVersion = MutableStateFlow(0)
    val blockedStateVersion: StateFlow<Int> = _blockedStateVersion.asStateFlow()

    private fun isMainThread(): Boolean = Looper.myLooper() == Looper.getMainLooper()

    private fun bumpVersion() {
        _blockedStateVersion.value = _blockedStateVersion.value + 1
    }

    private fun ensureObserverRegistered(appContext: Context) {
        if (observerRegistered || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        synchronized(refreshLock) {
            if (observerRegistered) return
            try {
                val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                    override fun onChange(selfChange: Boolean) {
                        invalidateCacheAndRefreshAsync(appContext)
                    }
                }
                appContext.contentResolver.registerContentObserver(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI,
                    true,
                    observer
                )
                observerRegistered = true
            } catch (_: Throwable) {
                // Provider may be unavailable for non-default-dialer / restricted profiles.
            }
        }
    }

    private fun invalidateCacheAndRefreshAsync(appContext: Context) {
        cachedCanUseSystemAtMs = 0L
        cachedSystemListAtMs = 0L
        refreshAsync(appContext, force = true)
    }

    private fun refreshAsync(context: Context, force: Boolean = false) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        if (refreshInFlight && !force) return
        val appContext = context.applicationContext
        refreshInFlight = true
        ioScope.launch {
            try {
                val prevCanUse = cachedCanUseSystem
                val prevList = cachedSystemList
                val newCanUse = queryCanUseSystemInternal(appContext, force = true)
                val newList = if (newCanUse) querySystemBlockedListInternal(appContext, force = true) else emptyList()
                if (newCanUse != prevCanUse || newList != prevList) {
                    bumpVersion()
                }
            } finally {
                refreshInFlight = false
            }
        }
    }

    private fun queryCanUseSystemInternal(appContext: Context, force: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        val now = System.currentTimeMillis()
        val cached = cachedCanUseSystem
        if (!force && cached != null && (now - cachedCanUseSystemAtMs) < CACHE_TTL_MS) {
            return cached
        }
        return synchronized(refreshLock) {
            val recheckNow = System.currentTimeMillis()
            val recheckCached = cachedCanUseSystem
            if (!force && recheckCached != null && (recheckNow - cachedCanUseSystemAtMs) < CACHE_TTL_MS) {
                return@synchronized recheckCached
            }
            val value = try {
                BlockedNumberContract.canCurrentUserBlockNumbers(appContext)
            } catch (_: Throwable) {
                false
            }
            cachedCanUseSystem = value
            cachedCanUseSystemAtMs = System.currentTimeMillis()
            if (value) {
                ensureObserverRegistered(appContext)
            }
            value
        }
    }

    private fun querySystemBlockedListInternal(appContext: Context, force: Boolean): List<String> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return emptyList()
        val now = System.currentTimeMillis()
        val cached = cachedSystemList
        if (!force && cached != null && (now - cachedSystemListAtMs) < CACHE_TTL_MS) {
            return cached
        }
        return synchronized(refreshLock) {
            val recheckNow = System.currentTimeMillis()
            val recheckCached = cachedSystemList
            if (!force && recheckCached != null && (recheckNow - cachedSystemListAtMs) < CACHE_TTL_MS) {
                return@synchronized recheckCached
            }
            if (!queryCanUseSystemInternal(appContext, force = false)) {
                cachedSystemList = emptyList()
                cachedSystemListAtMs = System.currentTimeMillis()
                return@synchronized emptyList()
            }
            val result = mutableListOf<String>()
            try {
                val cursor = appContext.contentResolver.query(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI,
                    arrayOf(
                        BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER,
                        BlockedNumberContract.BlockedNumbers.COLUMN_E164_NUMBER
                    ),
                    null,
                    null,
                    null
                )
                cursor?.use {
                    val origIdx = it.getColumnIndex(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER)
                    val e164Idx = it.getColumnIndex(BlockedNumberContract.BlockedNumbers.COLUMN_E164_NUMBER)
                    while (it.moveToNext()) {
                        val orig = if (origIdx != -1) it.getString(origIdx) else null
                        val e164 = if (e164Idx != -1) it.getString(e164Idx) else null
                        val num = orig?.takeIf { s -> s.isNotBlank() } ?: e164?.takeIf { s -> s.isNotBlank() }
                        if (num != null && !result.any { existing -> normalize(existing) == normalize(num) }) {
                            result.add(num)
                        }
                    }
                }
            } catch (_: Throwable) {}
            val snapshot = result.toList()
            cachedSystemList = snapshot
            cachedSystemListAtMs = System.currentTimeMillis()
            snapshot
        }
    }

    private fun normalize(number: String) = number.replace(" ", "").replace("-", "").trim().lowercase()

    /**
     * True when the OS lets this app read/write the system blocked-number list (default dialer role on API 24+).
     * Never performs blocking Binder IPC when called on the main thread; returns cached value and refreshes asynchronously.
     */
    fun canUseSystemBlockList(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false
        val appContext = context.applicationContext
        val now = System.currentTimeMillis()
        val cached = cachedCanUseSystem
        val isFresh = cached != null && (now - cachedCanUseSystemAtMs) < CACHE_TTL_MS
        if (isMainThread()) {
            if (!isFresh) {
                refreshAsync(appContext)
            }
            return cached ?: false
        }
        return queryCanUseSystemInternal(appContext, force = false)
    }

    /**
     * Reads all blocked numbers from the Android system BlockedNumberContract provider.
     * Never performs blocking Binder/ContentResolver IPC when called on the main thread.
     */
    fun getSystemBlockedList(context: Context): List<String> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return emptyList()
        val appContext = context.applicationContext
        val now = System.currentTimeMillis()
        val cached = cachedSystemList
        val isFresh = cached != null && (now - cachedSystemListAtMs) < CACHE_TTL_MS
        if (isMainThread()) {
            if (!isFresh) {
                refreshAsync(appContext)
            }
            return cached ?: emptyList()
        }
        return querySystemBlockedListInternal(appContext, force = false)
    }

    fun isEverDialerBlocker(prefs: PreferenceManager): Boolean =
        prefs.isEverDialerBlocker()

    /**
     * Reads all blocked numbers from the system blocker and persists any missing numbers
     * into Ever Dialer's app-level block list so Ever Dialer blocker "takes" them.
     */
    fun syncSystemToApp(context: Context, prefs: PreferenceManager) {
        if (!canUseSystemBlockList(context)) return
        try {
            val systemList = getSystemBlockedList(context)
            if (systemList.isEmpty()) return
            val current = prefs.getString(PreferenceManager.KEY_BLOCKED_CONTACTS, "")
                ?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
            val missing = systemList.filter { sysNum ->
                current.none { normalize(it) == normalize(sysNum) }
            }
            if (missing.isNotEmpty()) {
                val updated = (current + missing).distinctBy { normalize(it) }
                prefs.setString(PreferenceManager.KEY_BLOCKED_CONTACTS, updated.joinToString(","))
            }
        } catch (_: Exception) {}
    }

    /** Current blocked list (respects selected blocker engine). */
    fun getBlockedList(context: Context?, prefs: PreferenceManager): List<String> {
        val appList = prefs.getString(PreferenceManager.KEY_BLOCKED_CONTACTS, "")
            ?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
        val systemList = if (context != null) getSystemBlockedList(context) else emptyList()

        return if (isEverDialerBlocker(prefs)) {
            // Ever Dialer Blocker: combines app-level list with any numbers taken from system blocker
            (appList + systemList).distinctBy { normalize(it) }
        } else {
            // System Blocker: uses system list, falls back to app list if system list empty or unavailable
            if (systemList.isNotEmpty()) {
                systemList.distinctBy { normalize(it) }
            } else {
                appList.distinctBy { normalize(it) }
            }
        }
    }

    /** Overload without context for backward compatibility. */
    fun getBlockedList(prefs: PreferenceManager): List<String> = getBlockedList(null, prefs)

    /**
     * Checks whether a number is blocked, checking both the Android system provider
     * and the app-level blocked list according to selected blocker engine.
     */
    fun isBlocked(context: Context?, prefs: PreferenceManager, number: String?): Boolean {
        if (number.isNullOrBlank()) return false
        val target = normalize(number)
        if (target.isEmpty()) return false

        val isEverDialer = isEverDialerBlocker(prefs)

        // 1. Check active block list (uses in-memory cached system list on main thread)
        val activeList = if (isEverDialer) {
            getBlockedList(context, prefs)
        } else {
            val sysList = if (context != null) getSystemBlockedList(context) else emptyList()
            if (sysList.isNotEmpty() || (context != null && canUseSystemBlockList(context))) {
                sysList
            } else {
                getBlockedList(context, prefs)
            }
        }

        val matchedInList = activeList.any { blocked ->
            val cb = normalize(blocked)
            if (cb.isEmpty()) false
            else if (target == cb) true
            else {
                val targetDigits = target.filter { it.isDigit() }
                val cbDigits = cb.filter { it.isDigit() }
                if (targetDigits.length >= 7 && cbDigits.length >= 7) {
                    targetDigits.endsWith(cbDigits) || cbDigits.endsWith(targetDigits)
                } else {
                    target == cb || target.endsWith(cb) || cb.endsWith(target)
                }
            }
        }
        if (matchedInList) return true

        // 2. On background threads only, fall back to system BlockedNumberContract.isBlocked
        // for carrier/E.164 normalization edge cases.
        if (!isMainThread() && context != null && canUseSystemBlockList(context) && number.any { it.isDigit() }) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N &&
                    BlockedNumberContract.isBlocked(context, number)
                ) {
                    return true
                }
            } catch (_: Throwable) {}
        }

        return false
    }

    /** Overload without context. */
    fun isBlocked(prefs: PreferenceManager, number: String?): Boolean = isBlocked(null, prefs, number)

    fun block(context: Context, prefs: PreferenceManager, number: String) {
        val trimmed = number.trim()
        if (trimmed.isBlank()) return
        val current = prefs.getString(PreferenceManager.KEY_BLOCKED_CONTACTS, "")
            ?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
        if (current.none { normalize(it) == normalize(trimmed) }) {
            prefs.setString(PreferenceManager.KEY_BLOCKED_CONTACTS, (current + trimmed).joinToString(","))
        }
        cachedSystemList = cachedSystemList?.let { list ->
            if (list.any { normalize(it) == normalize(trimmed) }) list else list + trimmed
        }
        bumpVersion()
        val appContext = context.applicationContext
        if (isMainThread()) {
            ioScope.launch {
                syncToSystem(appContext, trimmed, block = true)
            }
        } else {
            syncToSystem(appContext, trimmed, block = true)
        }
    }

    fun unblock(context: Context, prefs: PreferenceManager, number: String) {
        val current = prefs.getString(PreferenceManager.KEY_BLOCKED_CONTACTS, "")
            ?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
        val updated = current.filterNot { normalize(it) == normalize(number) }
        if (updated.size != current.size) {
            prefs.setString(PreferenceManager.KEY_BLOCKED_CONTACTS, updated.joinToString(","))
        }
        cachedSystemList = cachedSystemList?.filterNot { normalize(it) == normalize(number) }
        bumpVersion()
        val appContext = context.applicationContext
        if (isMainThread()) {
            ioScope.launch {
                syncToSystem(appContext, number, block = false)
            }
        } else {
            syncToSystem(appContext, number, block = false)
        }
    }

    fun toggle(context: Context, prefs: PreferenceManager, number: String) {
        if (isBlocked(context, prefs, number)) unblock(context, prefs, number) else block(context, prefs, number)
    }

    fun openSystemBlockedNumbers(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? android.telecom.TelecomManager
                val intent = telecomManager?.createManageBlockedNumbersIntent()
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    true
                } else false
            } else false
        } catch (_: Exception) {
            false
        }
    }

    private fun syncToSystem(context: Context, number: String, block: Boolean) {
        if (!canUseSystemBlockList(context)) return
        if (!number.any { it.isDigit() }) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                if (block) {
                    val values = ContentValues().apply {
                        put(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, number)
                    }
                    context.contentResolver.insert(BlockedNumberContract.BlockedNumbers.CONTENT_URI, values)
                } else {
                    try {
                        BlockedNumberContract.unblock(context, number)
                    } catch (_: Exception) {}
                    context.contentResolver.delete(
                        BlockedNumberContract.BlockedNumbers.CONTENT_URI,
                        "${BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER} = ? OR ${BlockedNumberContract.BlockedNumbers.COLUMN_E164_NUMBER} = ?",
                        arrayOf(number, number)
                    )
                }
            }
        } catch (_: Throwable) {
            // Best-effort.
        } finally {
            cachedSystemListAtMs = 0L
        }
    }
}
