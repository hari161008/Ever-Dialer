package com.coolappstore.everdialer.by.svhp.controller

import android.app.Application
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.provider.ContactsContract
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coolappstore.everdialer.by.svhp.controller.util.CallLogsCache
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.modal.`interface`.ICallLogRepository
import com.coolappstore.everdialer.by.svhp.modal.data.CallLogEntry
import com.coolappstore.everdialer.by.svhp.modal.data.CallLogFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CallLogViewModel(
    application: Application,
    private val callLogRepo: ICallLogRepository,
    private val prefs: PreferenceManager
) : AndroidViewModel(application) {

    fun fetchCallLogs() {
        fetchLogs(forceRefresh = true)
    }

    private val _allCallLogs = MutableStateFlow<List<CallLogEntry>>(
        CallLogsCache.getInMemoryCache() ?: emptyList()
    )
    val allCallLogs: StateFlow<List<CallLogEntry>> = combine(
        _allCallLogs,
        prefs.settingsChanged
    ) { logs, _ ->
        val baseLogs = if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideCallLogsEnabled(prefs)
        ) {
            val cachedContacts = runCatching {
                com.coolappstore.everdialer.by.svhp.controller.util.ContactsCache.read(getApplication())
            }.getOrDefault(emptyList())
            val allowedIds = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getAllowedContactIds(prefs)
            val allowedNumbers = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getAllowedNumbersFromContacts(prefs, cachedContacts)
            logs.mapNotNull { entry ->
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.sanitizeCallLogForStranger(
                    prefs = prefs,
                    entry = entry,
                    allowedContactIds = allowedIds,
                    allowedNumbers = allowedNumbers
                )
            }
        } else {
            logs
        }
        val fakeLogs = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getFakeCallLogs(prefs)
        if (fakeLogs.isEmpty()) baseLogs else (fakeLogs + baseLogs).sortedByDescending { it.date }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, _allCallLogs.value)

    private val _blockedCallLogs = MutableStateFlow<List<CallLogEntry>>(emptyList())
    val blockedCallLogs: StateFlow<List<CallLogEntry>> = combine(
        _blockedCallLogs,
        prefs.settingsChanged
    ) { logs, _ ->
        if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideCallLogsEnabled(prefs)
        ) {
            emptyList()
        } else {
            logs
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, _blockedCallLogs.value)

    private val _selectedFilter = MutableStateFlow(CallLogFilter.All)
    val selectedFilter = _selectedFilter.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow(prefs.getDefaultCallCategory())
    val selectedCategoryId = _selectedCategoryId.asStateFlow()

    private val _isFullHistoryLoaded = MutableStateFlow(false)
    val isFullHistoryLoaded = _isFullHistoryLoaded.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore = _isLoadingMore.asStateFlow()

    @Volatile private var currentLoadedLimit = 100

    // In-memory cache
    @Volatile private var cachedLogs: List<CallLogEntry> = CallLogsCache.getInMemoryCache() ?: emptyList()
    @Volatile private var isFetching = false
    @Volatile private var pendingRefresh = false
    @Volatile private var wasInCall = false
    private var debounceJob: Job? = null
    private var callEndRefreshJob: Job? = null

    private val callLogObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            onChange(selfChange, null)
        }

        override fun onChange(selfChange: Boolean, uri: Uri?) {
            debounceJob?.cancel()
            debounceJob = viewModelScope.launch(Dispatchers.IO) {
                delay(100)
                fetchLogsInternal()
            }
        }
    }

    // Saving/renaming/deleting a contact never touches the call log provider itself, so without
    // this, a call log entry kept showing "Unknown"/the old name forever after the contact was
    // saved — nothing was telling this ViewModel its cached names were now stale.
    private val contactsObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            onChange(selfChange, null)
        }

        override fun onChange(selfChange: Boolean, uri: Uri?) {
            debounceJob?.cancel()
            debounceJob = viewModelScope.launch(Dispatchers.IO) {
                delay(300)
                callLogRepo.invalidateContactIndex()
                fetchLogsInternal()
            }
        }
    }

    private var callLogObserverRegistered = false
    private var contactsObserverRegistered = false

    private fun ensureObservers() {
        try {
            if (!callLogObserverRegistered &&
                com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager.isCallLogAccessAllowed(getApplication()) &&
                androidx.core.content.ContextCompat.checkSelfPermission(
                    getApplication(),
                    android.Manifest.permission.READ_CALL_LOG
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                getApplication<Application>().contentResolver.registerContentObserver(
                    CallLog.Calls.CONTENT_URI,
                    true,
                    callLogObserver
                )
                callLogObserverRegistered = true
            }
        } catch (_: Throwable) {}
        try {
            if (!contactsObserverRegistered && androidx.core.content.ContextCompat.checkSelfPermission(
                    getApplication(),
                    android.Manifest.permission.READ_CONTACTS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                getApplication<Application>().contentResolver.registerContentObserver(
                    ContactsContract.Contacts.CONTENT_URI,
                    true,
                    contactsObserver
                )
                getApplication<Application>().contentResolver.registerContentObserver(
                    ContactsContract.Data.CONTENT_URI,
                    true,
                    contactsObserver
                )
                contactsObserverRegistered = true
            }
        } catch (_: Throwable) {}
    }

    private val initialLoad: Job

    init {
        ensureObservers()
        // Step 1: serve memory/disk cache immediately so UI is instant on cold/warm open
        initialLoad = viewModelScope.launch(Dispatchers.IO) {
            val diskCache = runCatching { CallLogsCache.read(application) }.getOrDefault(emptyList())
            if (diskCache.isNotEmpty()) {
                cachedLogs = diskCache
                if (_allCallLogs.value.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        _allCallLogs.value = diskCache
                    }
                }
            }
            // Step 2: refresh from provider in background if needed
            if (diskCache.isNotEmpty() && CallLogsCache.isFullCacheSaved(application)) {
                val latestDate = callLogRepo.getLatestCallDate()
                if (latestDate != null && diskCache.firstOrNull()?.date == latestDate) {
                    val blocked = callLogRepo.getBlockedCallLogs()
                    withContext(Dispatchers.Main) {
                        _blockedCallLogs.value = blocked
                        _isFullHistoryLoaded.value = true
                    }
                    // Full cache is already up to date with latest call log; skip heavy reload on launch
                    return@launch
                }
            }
            fetchLogsInternal()
        }

        var lastRelevantSig = computeRelevantPrefsSignature()
        viewModelScope.launch(Dispatchers.IO) {
            prefs.settingsChanged.drop(1).collect {
                val newSig = computeRelevantPrefsSignature()
                if (newSig != lastRelevantSig) {
                    lastRelevantSig = newSig
                    fetchLogsInternal()
                }
            }
        }

        // Watching CallService's call-session state means we refetch both when a call starts
        // and when it ends (both incoming and outgoing, including call waiting).
        viewModelScope.launch {
            combine(
                CallService.currentCallSession,
                CallService.incomingCallSession
            ) { curr, inc -> curr != null || inc != null }
                .collect { inCall ->
                    if (inCall) {
                        if (!wasInCall) {
                            wasInCall = true
                            callEndRefreshJob?.cancel()
                            callEndRefreshJob = viewModelScope.launch(Dispatchers.IO) {
                                fetchLogsInternal()
                            }
                        }
                    } else if (wasInCall) {
                        wasInCall = false
                        callEndRefreshJob?.cancel()
                        callEndRefreshJob = viewModelScope.launch(Dispatchers.IO) {
                            // Telecom writes the finished call row asynchronously after disconnect.
                            // The call-log ContentObserver already refetches the moment
                            // Telecom commits that row, so a fast sequence of full-history
                            // refetches here only repeated the same heavy query several
                            // times in the first second after every call ended, competing
                            // with the call screen closing. One immediate fetch plus one
                            // delayed confirmation (in case the observer is not registered)
                            // reaches the same result.
                            fetchLogsInternal()
                            delay(700)
                            fetchLogsInternal()
                        }
                    }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            getApplication<Application>().contentResolver.unregisterContentObserver(callLogObserver)
        } catch (_: Exception) {}
        try {
            getApplication<Application>().contentResolver.unregisterContentObserver(contactsObserver)
        } catch (_: Exception) {}
    }

    fun setCategoryId(id: String) {
        _selectedCategoryId.value = id
        val filter = when (id) {
            "all" -> CallLogFilter.All
            "favourites" -> CallLogFilter.Favourites
            "contacts" -> CallLogFilter.Contacts
            "unknown" -> CallLogFilter.Unknown
            "missed" -> CallLogFilter.Missed
            "incoming" -> CallLogFilter.Incoming
            "outgoing" -> CallLogFilter.Outgoing
            "blocked" -> CallLogFilter.Blocked
            else -> CallLogFilter.All
        }
        _selectedFilter.value = filter
    }

    fun setFilter(newFilter: CallLogFilter) {
        _selectedFilter.value = newFilter
        _selectedCategoryId.value = when (newFilter) {
            CallLogFilter.All -> "all"
            CallLogFilter.Favourites -> "favourites"
            CallLogFilter.Contacts -> "contacts"
            CallLogFilter.Unknown -> "unknown"
            CallLogFilter.Missed -> "missed"
            CallLogFilter.Incoming -> "incoming"
            CallLogFilter.Outgoing -> "outgoing"
            CallLogFilter.Blocked -> "blocked"
        }
    }

    fun refreshLogs() {
        ensureObservers()
        fetchLogs(forceRefresh = true)
    }

    fun refreshIfStale() {
        viewModelScope.launch(Dispatchers.IO) {
            // Before the disk cache lands, an empty list would force a redundant full reload.
            initialLoad.join()
            val current = _allCallLogs.value
            if (current.isEmpty()) {
                fetchLogsInternal()
                return@launch
            }
            val latestDate = callLogRepo.getLatestCallDate()
            val cachedFirstDate = current.firstOrNull()?.date
            if (latestDate != null && latestDate != cachedFirstDate) {
                fetchLogsInternal()
            }
        }
    }

    fun deleteCallLog(entry: CallLogEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeDeleteEnabled(prefs)
            ) {
                val keys = if (entry.dates.isNotEmpty()) entry.dates.map { "${entry.number}|$it" } else listOf("${entry.number}|${entry.date}")
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.addFakeDeletedCallKeys(prefs, keys)
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(prefs, "delete", "Fake-deleted call log", entry.number)
                return@launch
            }
            callLogRepo.deleteCallLog(entry)
            fetchLogs(forceRefresh = true)
        }
    }

    fun deleteCallLogs(entries: Collection<CallLogEntry>) {
        viewModelScope.launch(Dispatchers.IO) {
            if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeDeleteEnabled(prefs)
            ) {
                val keys = entries.flatMap { entry ->
                    if (entry.dates.isNotEmpty()) entry.dates.map { "${entry.number}|$it" } else listOf("${entry.number}|${entry.date}")
                }
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.addFakeDeletedCallKeys(prefs, keys)
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(prefs, "delete", "Fake-deleted call logs", "${entries.size} entry(s)")
                return@launch
            }
            callLogRepo.deleteCallLogs(entries)
            fetchLogs(forceRefresh = true)
        }
    }

    fun deleteCallLogsByKeys(keys: Set<String>) {
        viewModelScope.launch(Dispatchers.IO) {
            if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeDeleteEnabled(prefs)
            ) {
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.addFakeDeletedCallKeys(prefs, keys)
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(prefs, "delete", "Fake-deleted call logs", "${keys.size} item(s)")
                return@launch
            }
            val currentLogs = _allCallLogs.value + _blockedCallLogs.value
            val entriesToDelete = currentLogs.filter { "${it.number}|${it.date}" in keys }.distinctBy { "${it.number}|${it.date}|${it.type}" }
            if (entriesToDelete.isNotEmpty()) {
                callLogRepo.deleteCallLogs(entriesToDelete)
            } else if (com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager.isCallLogAccessAllowed(getApplication())) {
                // Fallback if entries not found in memory
                keys.forEach { key ->
                    val parts = key.split("|", limit = 2)
                    if (parts.size == 2) {
                        try {
                            getApplication<Application>().contentResolver.delete(
                                CallLog.Calls.CONTENT_URI,
                                "${CallLog.Calls.NUMBER} = ? AND ${CallLog.Calls.DATE} = ?",
                                arrayOf(parts[0], parts[1])
                            )
                        } catch (_: Exception) {}
                    }
                }
            }
            fetchLogs(forceRefresh = true)
        }
    }

    private fun fetchLogs(forceRefresh: Boolean = false) {
        if (!forceRefresh && cachedLogs.isNotEmpty()) {
            _allCallLogs.value = cachedLogs
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            fetchLogsInternal()
        }
    }

    private fun computeRelevantPrefsSignature(): String {
        val blocked = com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager
            .getBlockedList(getApplication(), prefs).joinToString(",")
        return listOf(
            prefs.getBoolean(PreferenceManager.KEY_SHOW_BLOCKED_CALLS_IN_CALL_LOGS, false),
            prefs.getBoolean(PreferenceManager.KEY_COMBINE_GROUP_CALLS, true),
            prefs.getBoolean(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_ENABLED, false),
            prefs.getBoolean(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_ENABLED, false),
            prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_IDS, "") ?: "",
            blocked
        ).joinToString("|")
    }

    fun loadOlderHistory() {
        // Fast engine always loads full call history directly.
    }

    private suspend fun fetchLogsInternal() {
        if (!com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager.isCallLogAccessAllowed(getApplication())) {
            cachedLogs = emptyList()
            withContext(Dispatchers.Main) {
                if (_allCallLogs.value.isNotEmpty()) {
                    _allCallLogs.value = emptyList()
                }
                if (_blockedCallLogs.value.isNotEmpty()) {
                    _blockedCallLogs.value = emptyList()
                }
            }
            return
        }
        ensureObservers()
        if (isFetching) {
            // Queue another fetch so concurrent calls/notifications are never dropped
            pendingRefresh = true
            return
        }
        isFetching = true
        try {
            do {
                pendingRefresh = false
                // Cold start with no cache: emit newest 80 raw rows first for instant paint,
                // then always load the complete call log history (limit = null) right after
                // because same-day grouping can shrink 80 raw rows to far fewer than 80 entries.
                if (_allCallLogs.value.isEmpty()) {
                    val quickResult = callLogRepo.getCallLogs(limit = 80)
                    if (quickResult.isNotEmpty()) {
                        cachedLogs = quickResult
                        withContext(Dispatchers.Main) {
                            _allCallLogs.value = quickResult
                        }
                    }
                }
                val result = callLogRepo.getCallLogs(limit = null)
                val blockedResult = callLogRepo.getBlockedCallLogs()
                val prevCached = cachedLogs
                cachedLogs = result
                val changed = result.size != prevCached.size ||
                    result.indices.any { idx ->
                        val a = result[idx]
                        val b = prevCached[idx]
                        a.number != b.number || a.date != b.date || a.type != b.type ||
                            a.name != b.name || a.photoUri != b.photoUri || a.count != b.count ||
                            a.callIds != b.callIds || a.isMultiCall != b.isMultiCall ||
                            a.isMergedCall != b.isMergedCall || a.secondNumber != b.secondNumber ||
                            a.secondPhotoUri != b.secondPhotoUri || a.secondName != b.secondName
                    }
                if (changed || _allCallLogs.value.isEmpty() || !CallLogsCache.isFullCacheSaved(getApplication())) {
                    CallLogsCache.write(getApplication(), result)
                    CallLogsCache.markFullCacheSaved(getApplication(), true)
                    withContext(Dispatchers.Main) {
                        _allCallLogs.value = result
                    }
                }
                if (blockedResult != _blockedCallLogs.value) {
                    withContext(Dispatchers.Main) {
                        _blockedCallLogs.value = blockedResult
                    }
                }
                withContext(Dispatchers.Main) {
                    _isFullHistoryLoaded.value = true
                }
            } while (pendingRefresh)

            try {
                if (com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager.isCallLogAccessAllowed(getApplication()) &&
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        getApplication(),
                        android.Manifest.permission.READ_CALL_LOG
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    com.coolappstore.everdialer.by.svhp.controller.util.MissedCallBadgeManager.updateBadge(getApplication())
                }
            } catch (_: Throwable) {}
        } finally {
            isFetching = false
        }
    }
}
