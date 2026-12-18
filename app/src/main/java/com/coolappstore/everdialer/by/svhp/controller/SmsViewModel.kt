package com.coolappstore.everdialer.by.svhp.controller

import android.app.Application
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Telephony
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coolappstore.everdialer.by.svhp.modal.data.SmsConversation
import com.coolappstore.everdialer.by.svhp.modal.data.SmsMessage
import com.coolappstore.everdialer.by.svhp.modal.`interface`.ISmsRepository
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsAttachmentInput
import com.coolappstore.everdialer.by.svhp.controller.sms.SmsEventBus
import com.coolappstore.everdialer.by.svhp.controller.util.SmsCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Collections

class SmsViewModel(
    application: Application,
    private val smsRepository: ISmsRepository
) : AndroidViewModel(application) {

    private val prefsOrNull: com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager?
        get() = try { org.koin.core.context.GlobalContext.get().getOrNull() } catch (_: Throwable) { null }

    // Seed immediately from memory cache if available (0ms to render)
    private val _conversations = MutableStateFlow<List<SmsConversation>>(
        SmsCache.getInMemoryCache() ?: emptyList()
    )
    val conversations: StateFlow<List<SmsConversation>> = combine(
        _conversations,
        prefsOrNull?.settingsChanged ?: MutableStateFlow(0)
    ) { list, _ ->
        val prefs = prefsOrNull
        val baseConvs = if (prefs != null &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideSmsEnabled(prefs)
        ) {
            val cachedContacts = runCatching {
                com.coolappstore.everdialer.by.svhp.controller.util.ContactsCache.read(getApplication())
            }.getOrDefault(emptyList())
            val allowedNumbers = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getAllowedNumbersFromContacts(prefs, cachedContacts)
            val createdSmsThreads = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getCreatedSmsThreadIds(prefs)
            val fakeDeletedThreads = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getFakeDeletedSmsThreadIds(prefs)
            val sessionStart = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getSessionStartTs(prefs)

            list.mapNotNull { conv ->
                if (conv.threadId in fakeDeletedThreads) return@mapNotNull null
                val normAddr = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.normalizeNumber(conv.address)
                val isAllowed = normAddr.isNotEmpty() && normAddr in allowedNumbers
                val isSessionConv = conv.threadId in createdSmsThreads || (sessionStart > 0L && conv.date >= sessionStart)
                if (!isAllowed && !isSessionConv) return@mapNotNull null
                if (isAllowed) conv else conv.copy(contactName = null, photoUri = null)
            }
        } else {
            list
        }
        val fakeConvs = if (prefs != null) {
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getFakeSmsConversations(prefs)
        } else emptyList()
        if (fakeConvs.isEmpty()) baseConvs else (fakeConvs + baseConvs).sortedByDescending { it.date }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, _conversations.value)

    private val _hasInitialLoaded = MutableStateFlow(!SmsCache.getInMemoryCache().isNullOrEmpty())
    val hasInitialLoaded: StateFlow<Boolean> = _hasInitialLoaded.asStateFlow()

    private val _isLoading = MutableStateFlow(SmsCache.getInMemoryCache().isNullOrEmpty())
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    @Volatile
    private var isFetching = false

    val searchQuery = MutableStateFlow("")

    val filteredConversations: StateFlow<List<SmsConversation>> = combine(
        conversations,
        searchQuery
    ) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            val q = query.trim().lowercase()
            list.filter { conv ->
                conv.contactName?.lowercase()?.contains(q) == true ||
                conv.address.lowercase().contains(q) ||
                conv.snippet.lowercase().contains(q)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _currentThreadMessages = MutableStateFlow<List<SmsMessage>>(emptyList())
    val currentThreadMessages: StateFlow<List<SmsMessage>> = combine(
        _currentThreadMessages,
        prefsOrNull?.settingsChanged ?: MutableStateFlow(0)
    ) { list, _ ->
        val prefs = prefsOrNull
        if (prefs != null && com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs)) {
            val fakeDeletedMsgs = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getFakeDeletedSmsMessageKeys(prefs)
            val hideExisting = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideExistingChatMessagesEnabled(prefs)
            val sessionStart = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getSessionStartTs(prefs)
            list.filter { msg ->
                if ("${msg.id}|${msg.isMms}" in fakeDeletedMsgs) return@filter false
                if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeSmsThreadId(msg.threadId)) return@filter true
                if (hideExisting && (sessionStart <= 0L || msg.date < sessionStart)) return@filter false
                true
            }
        } else {
            list
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _isThreadLoading = MutableStateFlow(false)
    val isThreadLoading: StateFlow<Boolean> = _isThreadLoading.asStateFlow()

    private val _starredMessages = MutableStateFlow<List<com.coolappstore.everdialer.by.svhp.modal.data.StarredMessage>>(emptyList())
    val starredMessages: StateFlow<List<com.coolappstore.everdialer.by.svhp.modal.data.StarredMessage>> = _starredMessages.asStateFlow()

    private var activeThreadId: Long? = null
    private var activeThreadSessionId: Long = 0L
    private val nextThreadSessionId = java.util.concurrent.atomic.AtomicLong(1L)
    private var debounceJob: Job? = null
    private var threadObserverDebounceJob: Job? = null
    private val sendQueueMutex = Mutex()
    private val threadSyncMutex = Mutex()
    private val hiddenDeletedKeys = Collections.synchronizedSet(HashSet<Pair<Long, Boolean>>())
    @Volatile
    private var threadStateGeneration = 0L

    private fun filterOutDeleted(msgs: List<SmsMessage>): List<SmsMessage> {
        val snapshot = synchronized(hiddenDeletedKeys) {
            if (hiddenDeletedKeys.isEmpty()) return msgs else hiddenDeletedKeys.toSet()
        }
        return msgs.filterNot { (it.id to it.isMms) in snapshot }
    }

    private val prefs: com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager by lazy {
        org.koin.core.context.GlobalContext.get().get()
    }

    fun isSmsEnabled(): Boolean {
        return prefs.getBoolean(com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager.KEY_SMS_ENABLED, false)
    }

    fun clearConversations() {
        _conversations.value = emptyList()
        _isLoading.value = false
        _hasInitialLoaded.value = true
    }

    private val smsObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            if (!isSmsEnabled()) return
            // Debounce active thread reload so rapid DB updates don't cancel/storm big chats
            activeThreadId?.let { tid ->
                threadObserverDebounceJob?.cancel()
                threadObserverDebounceJob = viewModelScope.launch(Dispatchers.IO) {
                    delay(250)
                    if (activeThreadId == tid) {
                        syncActiveThreadFromDb(tid)
                    }
                }
            }
            // Debounce full conversation list refresh
            debounceJob?.cancel()
            debounceJob = viewModelScope.launch(Dispatchers.IO) {
                delay(300)
                fetchConversations()
            }
        }
    }

    private suspend fun syncActiveThreadFromDb(tid: Long, addressHint: String? = null) {
        if (tid <= 0 || activeThreadId != tid) return
        threadSyncMutex.withLock {
            if (tid <= 0 || activeThreadId != tid) return
            val captureGen = threadStateGeneration
            val rawMsgs = smsRepository.getMessagesForThread(tid)
            val msgs = filterOutDeleted(rawMsgs)
            withContext(Dispatchers.Main) {
                if (activeThreadId == tid && threadStateGeneration == captureGen) {
                    if (_currentThreadMessages.value != msgs) {
                        _currentThreadMessages.value = msgs
                    }
                    SmsCache.setThreadMessages(tid, msgs, addressHint)
                    _isThreadLoading.value = false
                }
            }
            if (msgs.any { !it.isRead }) {
                smsRepository.markThreadAsRead(tid)
            }
        }
    }

    init {
        registerObservers()
        if (isSmsEnabled()) {
            // Serve memory/disk cache immediately so UI renders in 0ms on open
            val cached = SmsCache.getInMemoryCache()
            if (!cached.isNullOrEmpty()) {
                _conversations.value = cached
                _hasInitialLoaded.value = true
                _isLoading.value = false
            }
            viewModelScope.launch(Dispatchers.IO) {
                if (_conversations.value.isEmpty()) {
                    val diskCache = SmsCache.read(application)
                    if (diskCache.isNotEmpty()) {
                        withContext(Dispatchers.Main) {
                            if (_conversations.value.isEmpty()) {
                                _conversations.value = diskCache
                                _hasInitialLoaded.value = true
                                _isLoading.value = false
                            }
                        }
                    }
                }
                fetchConversations()
            }
        } else {
            _conversations.value = emptyList()
            _hasInitialLoaded.value = true
            _isLoading.value = false
        }
        viewModelScope.launch(Dispatchers.IO) {
            SmsEventBus.newSmsEvent.collect { eventThreadId ->
                if (!isSmsEnabled()) return@collect
                activeThreadId?.let { tid ->
                    if (eventThreadId == null || eventThreadId == tid) {
                        threadObserverDebounceJob?.cancel()
                        viewModelScope.launch(Dispatchers.IO) {
                            syncActiveThreadFromDb(tid)
                        }
                    }
                }
                viewModelScope.launch(Dispatchers.IO) {
                    fetchConversations()
                }
            }
        }
    }

    private fun registerObservers() {
        val cr = getApplication<Application>().contentResolver
        try {
            cr.registerContentObserver(Telephony.Sms.CONTENT_URI, true, smsObserver)
        } catch (_: Throwable) {}
        try {
            cr.registerContentObserver(Telephony.Mms.CONTENT_URI, true, smsObserver)
        } catch (_: Throwable) {}
        try {
            cr.registerContentObserver(Uri.parse("content://mms-sms/conversations"), true, smsObserver)
        } catch (_: Throwable) {}
    }

    fun refreshConversations() {
        viewModelScope.launch(Dispatchers.IO) {
            fetchConversations()
        }
    }

    private suspend fun fetchConversations() {
        if (!isSmsEnabled()) {
            _conversations.value = emptyList()
            _isLoading.value = false
            _hasInitialLoaded.value = true
            return
        }
        if (isFetching) return
        isFetching = true
        if (_conversations.value.isEmpty()) {
            _isLoading.value = true
        }
        try {
            if (_conversations.value.isEmpty()) {
                val quickList = smsRepository.getConversationsPaged(limit = 50)
                if (quickList.isNotEmpty()) {
                    _conversations.value = quickList
                    _hasInitialLoaded.value = true
                    _isLoading.value = false
                }
                if (quickList.size < 50) {
                    if (quickList.isNotEmpty()) {
                        SmsCache.write(getApplication(), quickList)
                    }
                    return
                }
            }
            val fullList = smsRepository.getConversationsPaged(limit = null)
            if (fullList.isNotEmpty() || _conversations.value.isEmpty()) {
                if (_conversations.value != fullList) {
                    _conversations.value = fullList
                }
                SmsCache.write(getApplication(), fullList)
            }
        } finally {
            _hasInitialLoaded.value = true
            _isLoading.value = false
            isFetching = false
        }
    }

    private var loadThreadJob: Job? = null
    private var loadingThreadId: Long? = null

    fun prepareThread(threadId: Long, address: String? = null): Long {
        val sessionId = nextThreadSessionId.getAndIncrement()
        activeThreadSessionId = sessionId
        val p = prefsOrNull
        if (p != null && com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeSmsThreadId(threadId)) {
            threadStateGeneration++
            loadThreadJob?.cancel()
            loadThreadJob = null
            loadingThreadId = null
            activeThreadId = threadId
            _currentThreadMessages.value = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getFakeSmsMessages(p, threadId)
            _isThreadLoading.value = false
            return sessionId
        }
        val isSameActiveThread = threadId > 0 && activeThreadId == threadId
        activeThreadId = if (threadId > 0) threadId else null
        if (isSameActiveThread &&
            (_currentThreadMessages.value.any { it.threadId == threadId } ||
                (loadThreadJob?.isActive == true && loadingThreadId == threadId))
        ) {
            val filteredExisting = filterOutDeleted(_currentThreadMessages.value)
            if (filteredExisting != _currentThreadMessages.value) {
                _currentThreadMessages.value = filteredExisting
            }
            if (_currentThreadMessages.value.isNotEmpty()) {
                _isThreadLoading.value = false
            }
            return sessionId
        }

        threadStateGeneration++
        loadThreadJob?.cancel()
        loadThreadJob = null
        loadingThreadId = null
        val cached = (if (threadId > 0) SmsCache.getThreadMessages(threadId) else null)
            ?: (if (!address.isNullOrBlank()) SmsCache.getThreadMessagesByAddress(address) else null)
        val filteredCached = cached?.let { filterOutDeleted(it) }
        if (!filteredCached.isNullOrEmpty()) {
            _currentThreadMessages.value = filteredCached
            _isThreadLoading.value = false
        } else {
            _currentThreadMessages.value = emptyList()
            _isThreadLoading.value = threadId > 0
        }
        return sessionId
    }

    fun refreshThreadIfIdle(threadId: Long, address: String? = null) {
        if (threadId <= 0) return
        if (loadThreadJob?.isActive == true && loadingThreadId == threadId) return
        loadThreadMessages(threadId, address, forceRefresh = false)
    }

    fun loadThreadMessages(threadId: Long, address: String? = null, forceRefresh: Boolean = false) {
        val p = prefsOrNull
        if (p != null && com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeSmsThreadId(threadId)) {
            activeThreadId = threadId
            _currentThreadMessages.value = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getFakeSmsMessages(p, threadId)
            _isThreadLoading.value = false
            return
        }
        if (threadId <= 0) return
        activeThreadId = threadId
        if (!forceRefresh && loadThreadJob?.isActive == true && loadingThreadId == threadId) {
            return
        }

        val alreadyShowingThisThread = _currentThreadMessages.value.isNotEmpty() &&
            _currentThreadMessages.value.any { it.threadId == threadId }

        val hasImmediateMessages = if (alreadyShowingThisThread) {
            _isThreadLoading.value = false
            true
        } else {
            val cached = (SmsCache.getThreadMessages(threadId)
                ?: (if (!address.isNullOrBlank()) SmsCache.getThreadMessagesByAddress(address) else null))
                ?.let { filterOutDeleted(it) }
            if (!cached.isNullOrEmpty()) {
                if (_currentThreadMessages.value != cached) {
                    _currentThreadMessages.value = cached
                }
                _isThreadLoading.value = false
                true
            } else {
                if (_currentThreadMessages.value.isEmpty()) {
                    _isThreadLoading.value = true
                }
                _currentThreadMessages.value.isNotEmpty()
            }
        }

        val isDifferentThread = loadingThreadId != null && loadingThreadId != threadId
        loadThreadJob?.cancel()
        loadingThreadId = threadId
        val expectedGen = if (isDifferentThread) ++threadStateGeneration else threadStateGeneration
        loadThreadJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                // Stage 1: Show recent 80 messages immediately so big chats open in <100ms
                if (!hasImmediateMessages) {
                    val recent = filterOutDeleted(smsRepository.getMessagesForThreadRecent(threadId, 80))
                    if (recent.isNotEmpty()) {
                        withContext(Dispatchers.Main) {
                            if (activeThreadId == threadId && threadStateGeneration == expectedGen) {
                                if (_currentThreadMessages.value != recent) {
                                    _currentThreadMessages.value = recent
                                }
                                _isThreadLoading.value = false
                            }
                        }
                    }
                }

                // Stage 2: Load full history cleanly serialized with syncActiveThreadFromDb
                threadSyncMutex.withLock {
                    if (activeThreadId != threadId || threadStateGeneration != expectedGen) return@withLock
                    val msgs = filterOutDeleted(smsRepository.getMessagesForThread(threadId))
                    withContext(Dispatchers.Main) {
                        if (activeThreadId == threadId && threadStateGeneration == expectedGen) {
                            if (_currentThreadMessages.value != msgs) {
                                _currentThreadMessages.value = msgs
                            }
                            SmsCache.setThreadMessages(threadId, msgs, address)
                            _isThreadLoading.value = false
                        }
                    }
                    if (msgs.any { !it.isRead }) {
                        smsRepository.markThreadAsRead(threadId)
                    }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                withContext(Dispatchers.Main) {
                    if (activeThreadId == threadId && threadStateGeneration == expectedGen) {
                        _isThreadLoading.value = false
                    }
                }
            } finally {
                if (loadingThreadId == threadId && threadStateGeneration == expectedGen) {
                    loadingThreadId = null
                }
            }
        }
    }

    fun clearActiveThread(forThreadId: Long? = null, sessionId: Long? = null) {
        if (sessionId != null && activeThreadSessionId != sessionId) return
        if (forThreadId == null || activeThreadId == forThreadId) {
            threadStateGeneration++
            loadThreadJob?.cancel()
            loadThreadJob = null
            loadingThreadId = null
            threadObserverDebounceJob?.cancel()
            threadObserverDebounceJob = null
            activeThreadId = null
            _currentThreadMessages.value = emptyList()
            _isThreadLoading.value = false
        }
    }

    suspend fun getOrCreateThreadId(address: String): Long {
        return smsRepository.getOrCreateThreadId(address)
    }

    fun sendMessage(address: String, body: String, subId: Int? = null, onResult: ((Boolean) -> Unit)? = null) {
        val activeFakeTid = activeThreadId?.takeIf {
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeSmsThreadId(it)
        }
        val p = prefsOrNull
        if (p != null && activeFakeTid != null && com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(p)) {
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.addFakeSmsReply(p, activeFakeTid, address, body)
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(p, "sms", "Sent fake SMS", address)
            _currentThreadMessages.value = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getFakeSmsMessages(p, activeFakeTid)
            onResult?.invoke(true)
            return
        }
        prefsOrNull?.let { p ->
            if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(p)) {
                activeThreadId?.let { tid ->
                    com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordCreatedSmsThreadId(p, tid)
                }
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(p, "sms", "Sent SMS", address)
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            sendQueueMutex.withLock {
                val success = smsRepository.sendSms(address, body, subId)
                if (success) {
                    threadObserverDebounceJob?.cancel()
                    loadThreadJob?.cancel()
                    val tid = activeThreadId ?: smsRepository.getOrCreateThreadId(address).takeIf { it > 0 }
                    if (tid != null && tid > 0) {
                        activeThreadId = tid
                        threadStateGeneration++
                        syncActiveThreadFromDb(tid, address)
                        SmsEventBus.notifyNewSms(tid)
                    } else {
                        SmsEventBus.notifyNewSms(null)
                    }
                    viewModelScope.launch(Dispatchers.IO) {
                        fetchConversations()
                    }
                }
                withContext(Dispatchers.Main) {
                    onResult?.invoke(success)
                }
            }
        }
    }

    fun sendMmsMessage(
        address: String,
        body: String,
        attachments: List<MmsAttachmentInput>,
        subId: Int? = null,
        onResult: ((String?) -> Unit)? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            sendQueueMutex.withLock {
                val error = smsRepository.sendMms(address, body, attachments, subId)
                if (error == null) {
                    threadObserverDebounceJob?.cancel()
                    loadThreadJob?.cancel()
                    val tid = activeThreadId ?: smsRepository.getOrCreateThreadId(address).takeIf { it > 0 }
                    if (tid != null && tid > 0) {
                        activeThreadId = tid
                        threadStateGeneration++
                        syncActiveThreadFromDb(tid, address)
                        SmsEventBus.notifyNewSms(tid)
                    } else {
                        SmsEventBus.notifyNewSms(null)
                    }
                    viewModelScope.launch(Dispatchers.IO) {
                        fetchConversations()
                    }
                }
                withContext(Dispatchers.Main) {
                    onResult?.invoke(error)
                }
            }
        }
    }

    fun deleteThread(threadId: Long, onResult: ((Boolean) -> Unit)? = null) {
        val prefs = prefsOrNull
        if (prefs != null &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeDeleteEnabled(prefs)
        ) {
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.addFakeDeletedSmsThreadIds(prefs, listOf(threadId))
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(prefs, "delete", "Fake-deleted SMS thread", "Thread #$threadId")
            if (activeThreadId == threadId) clearActiveThread()
            onResult?.invoke(true)
            return
        }
        SmsCache.removeThreadMessages(threadId)
        if (activeThreadId == threadId) {
            _currentThreadMessages.value = emptyList()
        }
        // Optimistically remove from state immediately for zero-delay UI update
        val updated = _conversations.value.filter { it.threadId != threadId }
        _conversations.value = updated
        SmsCache.write(getApplication(), updated)
        viewModelScope.launch(Dispatchers.IO) {
            val success = try {
                smsRepository.deleteThread(threadId)
            } catch (_: Exception) {
                false
            }
            if (success) {
                if (activeThreadId == threadId) {
                    clearActiveThread()
                }
                debounceJob?.cancel()
                fetchConversations()
            } else {
                // If deletion failed, re-fetch to restore state
                fetchConversations()
            }
            withContext(Dispatchers.Main) {
                onResult?.invoke(success)
            }
        }
    }

    fun deleteMultipleThreads(threadIds: List<Long>, onResult: ((Boolean) -> Unit)? = null) {
        val prefs = prefsOrNull
        if (prefs != null &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeDeleteEnabled(prefs)
        ) {
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.addFakeDeletedSmsThreadIds(prefs, threadIds)
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(prefs, "delete", "Fake-deleted SMS threads", "${threadIds.size} thread(s)")
            if (activeThreadId != null && activeThreadId in threadIds) clearActiveThread()
            onResult?.invoke(true)
            return
        }
        val threadIdSet = threadIds.toSet()
        threadIds.forEach { tid ->
            SmsCache.removeThreadMessages(tid)
            if (activeThreadId == tid) {
                _currentThreadMessages.value = emptyList()
                activeThreadId = null
            }
        }
        val updated = _conversations.value.filter { it.threadId !in threadIdSet }
        _conversations.value = updated
        SmsCache.write(getApplication(), updated)
        viewModelScope.launch(Dispatchers.IO) {
            val success = try {
                smsRepository.deleteMultipleThreads(threadIds)
            } catch (_: Exception) {
                false
            }
            debounceJob?.cancel()
            fetchConversations()
            withContext(Dispatchers.Main) {
                onResult?.invoke(success)
            }
        }
    }

    fun deleteMessage(messageId: Long, threadId: Long, isMms: Boolean = false, onResult: ((Boolean) -> Unit)? = null) {
        val prefs = prefsOrNull
        if (prefs != null &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeDeleteEnabled(prefs)
        ) {
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.addFakeDeletedSmsMessageKeys(prefs, listOf(messageId to isMms))
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(prefs, "delete", "Fake-deleted SMS message", "ID #$messageId")
            onResult?.invoke(true)
            return
        }
        val effectiveTid = if (threadId > 0) threadId else (activeThreadId ?: 0L)
        val keyPair = messageId to isMms
        synchronized(hiddenDeletedKeys) { hiddenDeletedKeys.add(keyPair) }
        threadStateGeneration++
        loadThreadJob?.cancel()
        threadObserverDebounceJob?.cancel()

        val current = _currentThreadMessages.value.filterNot { it.id == messageId && it.isMms == isMms }
        _currentThreadMessages.value = current
        if (effectiveTid > 0) {
            SmsCache.setThreadMessages(effectiveTid, current)
        }
        viewModelScope.launch(Dispatchers.IO) {
            val success = try {
                smsRepository.deleteMessage(messageId, isMms)
            } catch (_: Exception) {
                false
            }
            if (!success) {
                synchronized(hiddenDeletedKeys) { hiddenDeletedKeys.remove(keyPair) }
            }
            if (effectiveTid > 0) {
                threadStateGeneration++
                syncActiveThreadFromDb(effectiveTid)
            }
            viewModelScope.launch(Dispatchers.IO) {
                fetchConversations()
            }
            withContext(Dispatchers.Main) {
                onResult?.invoke(success)
            }
        }
    }

    fun deleteMultipleMessages(messagesToDelete: List<Pair<Long, Boolean>>, threadId: Long, onResult: ((Boolean) -> Unit)? = null) {
        val prefs = prefsOrNull
        if (prefs != null &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isFakeDeleteEnabled(prefs)
        ) {
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.addFakeDeletedSmsMessageKeys(prefs, messagesToDelete)
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(prefs, "delete", "Fake-deleted SMS messages", "${messagesToDelete.size} message(s)")
            onResult?.invoke(true)
            return
        }
        val effectiveTid = if (threadId > 0) threadId else (activeThreadId ?: 0L)
        val pairSet = messagesToDelete.toSet()
        synchronized(hiddenDeletedKeys) { hiddenDeletedKeys.addAll(pairSet) }
        threadStateGeneration++
        loadThreadJob?.cancel()
        threadObserverDebounceJob?.cancel()

        val current = _currentThreadMessages.value.filterNot { (it.id to it.isMms) in pairSet }
        _currentThreadMessages.value = current
        if (effectiveTid > 0) {
            SmsCache.setThreadMessages(effectiveTid, current)
        }
        viewModelScope.launch(Dispatchers.IO) {
            val success = try {
                smsRepository.deleteMultipleMessages(messagesToDelete)
            } catch (_: Exception) {
                false
            }
            if (!success) {
                synchronized(hiddenDeletedKeys) { hiddenDeletedKeys.removeAll(pairSet) }
            }
            if (effectiveTid > 0) {
                threadStateGeneration++
                syncActiveThreadFromDb(effectiveTid)
            }
            viewModelScope.launch(Dispatchers.IO) {
                fetchConversations()
            }
            withContext(Dispatchers.Main) {
                onResult?.invoke(success)
            }
        }
    }

    fun markThreadAsRead(threadId: Long) {
        val current = _conversations.value
        val updated = current.map { conv ->
            if (conv.threadId == threadId) conv.copy(isRead = true, unreadCount = 0) else conv
        }
        if (current != updated) {
            _conversations.value = updated
            SmsCache.write(getApplication(), updated)
        }
        viewModelScope.launch(Dispatchers.IO) {
            smsRepository.markThreadAsRead(threadId)
            fetchConversations()
        }
    }

    fun markThreadAsUnread(threadId: Long) {
        val current = _conversations.value
        val updated = current.map { conv ->
            if (conv.threadId == threadId) conv.copy(isRead = false, unreadCount = 1) else conv
        }
        if (current != updated) {
            _conversations.value = updated
            SmsCache.write(getApplication(), updated)
        }
        viewModelScope.launch(Dispatchers.IO) {
            smsRepository.markThreadAsUnread(threadId)
            fetchConversations()
        }
    }

    fun refreshStarredMessages(starredIds: Set<Long>) {
        viewModelScope.launch(Dispatchers.IO) {
            if (starredIds.isEmpty()) {
                _starredMessages.value = emptyList()
                return@launch
            }
            val msgs = smsRepository.getMessagesByIds(starredIds)
            val starredList = msgs.map { msg ->
                val contactInfo = smsRepository.resolveContactInfo(msg.address)
                com.coolappstore.everdialer.by.svhp.modal.data.StarredMessage(
                    message = msg,
                    contactName = contactInfo.first,
                    photoUri = contactInfo.second
                )
            }
            _starredMessages.value = starredList
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            getApplication<Application>().contentResolver.unregisterContentObserver(smsObserver)
        } catch (_: Throwable) {}
    }
}
