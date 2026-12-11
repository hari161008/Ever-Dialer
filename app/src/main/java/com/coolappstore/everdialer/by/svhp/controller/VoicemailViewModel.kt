package com.coolappstore.everdialer.by.svhp.controller

import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.VoicemailContract
import android.telephony.CarrierConfigManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coolappstore.everdialer.by.svhp.BuildConfig
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.controller.util.SpeechPlayer
import com.coolappstore.everdialer.by.svhp.modal.`interface`.IVoicemailRepository
import com.coolappstore.everdialer.by.svhp.modal.data.Voicemail
import com.coolappstore.everdialer.by.svhp.modal.data.VoicemailStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

sealed interface CarrierSetup {
    data object Waiting : CarrierSetup
    data object Activating : CarrierSetup
    data object Checking : CarrierSetup
    data object Working : CarrierSetup
    data object NoAnswer : CarrierSetup
    data class Failed(val reason: VoicemailStatus?) : CarrierSetup
}

data class PlaybackState(
    val playingId: Long? = null,
    val isPlaying: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0
)

class VoicemailViewModel(
    private val voicemailRepo: IVoicemailRepository,
    private val contentResolver: ContentResolver,
    context: Context
) : ViewModel() {

    private val _voicemails = MutableStateFlow<List<Voicemail>>(emptyList())
    private val deleting = mutableSetOf<Long>()
    private val deleteFailedMessage = context.getString(R.string.voicemail_delete_failed)
    val voicemails: StateFlow<List<Voicemail>> = _voicemails.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _playback = MutableStateFlow(PlaybackState())
    val playback: StateFlow<PlaybackState> = _playback.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _downloadingId = MutableStateFlow<Long?>(null)
    val downloadingId: StateFlow<Long?> = _downloadingId.asStateFlow()

    private val _audioUnavailable = MutableStateFlow(false)
    val audioUnavailable: StateFlow<Boolean> = _audioUnavailable.asStateFlow()

    private val _isSpeakerOn = MutableStateFlow(true)
    val isSpeakerOn: StateFlow<Boolean> = _isSpeakerOn.asStateFlow()

    private val _status = MutableStateFlow(VoicemailStatus.Ready)
    val status: StateFlow<VoicemailStatus> = _status.asStateFlow()

    private val _syncFailed = MutableStateFlow(false)
    val syncFailed: StateFlow<Boolean> = _syncFailed.asStateFlow()

    private val _syncFoundNothing = MutableStateFlow(false)
    val syncFoundNothing: StateFlow<Boolean> = _syncFoundNothing.asStateFlow()

    private val appContext = context.applicationContext

    private val player = SpeechPlayer<Long>(
        context = appContext,
        onUpdate = { playingId, isPlaying, positionMs, durationMs ->
            _playback.value = PlaybackState(playingId, isPlaying, positionMs, durationMs)
        },
        onError = { detail ->
            if (BuildConfig.DEBUG) Log.d("VvmPlayer", "playback failed: $detail")
            _message.value = appContext.getString(R.string.voicemail_playback_failed)
        },
        onAudioUnavailable = { _audioUnavailable.value = true },
    )

    private val contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            fetchVoicemails()
        }
    }

    private val carrierConfigReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            registerSmsFilter()
            fetchVoicemails()
        }
    }

    init {
        try {
            contentResolver.registerContentObserver(
                VoicemailContract.Voicemails.CONTENT_URI,
                true,
                contentObserver,
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
        try {
            ContextCompat.registerReceiver(
                appContext,
                carrierConfigReceiver,
                IntentFilter(CarrierConfigManager.ACTION_CARRIER_CONFIG_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
        try {
            contentResolver.unregisterContentObserver(contentObserver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        try {
            appContext.unregisterReceiver(carrierConfigReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun isDefaultDialer(): Boolean = voicemailRepo.isDefaultDialer()

    fun fetchVoicemails() {
        viewModelScope.launch { load() }
    }

    private suspend fun load() {
        val (status, rows) = withContext(Dispatchers.IO) {
            voicemailRepo.getStatus() to voicemailRepo.getVoicemails()
        }
        _status.value = status
        _voicemails.value = rows.filterNot { it.id in deleting }
        _isLoading.value = false
    }

    fun registerSmsFilter() {
        viewModelScope.launch(Dispatchers.IO) {
            voicemailRepo.registerSmsFilter()
        }
    }

    fun syncNow(onResult: (newCount: Int?) -> Unit = {}) {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            val result = withContext(Dispatchers.IO) { voicemailRepo.syncNow() }
            _isSyncing.value = false
            onResult(result.getOrNull())
            load()
            if (result.isFailure) {
                _syncFailed.value = true
            } else if (result.getOrNull() == 0) {
                _syncFoundNothing.value = true
            }
        }
    }

    private val _carrierSetup = MutableStateFlow<CarrierSetup?>(null)
    val carrierSetup: StateFlow<CarrierSetup?> = _carrierSetup.asStateFlow()

    fun setUpWithCarrier() {
        val current = _carrierSetup.value
        if (current == CarrierSetup.Waiting || current == CarrierSetup.Activating || current == CarrierSetup.Checking) return
        viewModelScope.launch {
            _carrierSetup.value = CarrierSetup.Waiting
            val answers = Channel<Unit>(Channel.CONFLATED)
            val listening = launch { statusChanges().collect { answers.trySend(Unit) } }
            try {
                val sent = withContext(Dispatchers.IO) {
                    voicemailRepo.registerSmsFilter(provisionMissing = false)
                    voicemailRepo.requestProvisioning()
                }.any { it.success }
                if (!sent) {
                    _carrierSetup.value = CarrierSetup.Failed(null)
                    return@launch
                }
                var timeout = CARRIER_STATUS_TIMEOUT_MS
                var activationAsked = false
                while (true) {
                    if (withTimeoutOrNull(timeout) { answers.receive() } == null) {
                        if (_carrierSetup.value != CarrierSetup.Waiting) return@launch
                        if (activationAsked) {
                            _carrierSetup.value = CarrierSetup.NoAnswer
                            return@launch
                        }
                        activationAsked = true
                        withContext(Dispatchers.IO) { voicemailRepo.requestActivation() }
                        timeout = CARRIER_ACTIVATION_ANSWER_TIMEOUT_MS
                        continue
                    }
                    when (withContext(Dispatchers.IO) { voicemailRepo.getStatus() }) {
                        VoicemailStatus.ActivationPending -> {
                            _carrierSetup.value = CarrierSetup.Activating
                            timeout = ACTIVATION_TIMEOUT_MS
                        }
                        VoicemailStatus.ServiceRefused -> {
                            _carrierSetup.value = CarrierSetup.Failed(VoicemailStatus.ServiceRefused)
                            return@launch
                        }
                        VoicemailStatus.Ready,
                        VoicemailStatus.AuthenticationRejected,
                        VoicemailStatus.ServerUnreachable -> {
                            _carrierSetup.value = CarrierSetup.Checking
                            val synced = withContext(Dispatchers.IO) { voicemailRepo.syncNow() }
                            load()
                            _carrierSetup.value =
                                if (synced.isSuccess) CarrierSetup.Working else CarrierSetup.Failed(_status.value)
                            return@launch
                        }
                        else -> Unit
                    }
                }
            } finally {
                listening.cancel()
            }
        }
    }

    private fun statusChanges() = callbackFlow {
        val observer = object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        contentResolver.registerContentObserver(VoicemailContract.Status.CONTENT_URI, true, observer)
        awaitClose { contentResolver.unregisterContentObserver(observer) }
    }

    fun togglePlayback(voicemail: Voicemail) {
        if (!voicemail.hasContent) {
            downloadThenPlay(voicemail)
            return
        }
        player.toggle(voicemail.id, ContentUris.withAppendedId(VoicemailContract.Voicemails.CONTENT_URI, voicemail.id))
        if (!voicemail.isRead) {
            markAsRead(voicemail.id, true)
        }
    }

    private fun downloadThenPlay(voicemail: Voicemail) {
        if (_downloadingId.value != null) return
        viewModelScope.launch {
            val asked = withContext(Dispatchers.IO) { voicemailRepo.requestContent(voicemail) }
            if (!asked) {
                _message.value = appContext.getString(R.string.voicemail_audio_not_offered)
                return@launch
            }
            _downloadingId.value = voicemail.id
            val downloaded = withTimeoutOrNull(AUDIO_DOWNLOAD_TIMEOUT_MS) {
                _voicemails.mapNotNull { rows -> rows.firstOrNull { it.id == voicemail.id && it.hasContent } }.first()
            }
            if (BuildConfig.DEBUG) Log.d("VvmPlayer", "audio download of ${voicemail.id}: arrived=${downloaded != null}")
            _downloadingId.value = null
            if (downloaded != null) {
                togglePlayback(downloaded)
            } else {
                _message.value = appContext.getString(R.string.voicemail_audio_download_failed)
            }
        }
    }

    fun seekTo(positionMs: Int) = player.seekTo(positionMs)

    fun stopPlayback() = player.release()

    fun toggleSpeaker() {
        val enabled = !_isSpeakerOn.value
        _isSpeakerOn.value = enabled
        player.setSpeakerOn(enabled)
    }

    fun markAsRead(id: Long, isRead: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { voicemailRepo.markAsRead(id, isRead) }
            fetchVoicemails()
        }
    }

    fun delete(ids: Set<Long>) {
        if (_playback.value.playingId in ids) {
            player.release()
        }
        deleting += ids
        _voicemails.update { rows -> rows.filterNot { it.id in ids } }
        viewModelScope.launch {
            val failed = withContext(Dispatchers.IO) { ids.filter { voicemailRepo.delete(it).isFailure } }
            deleting -= ids
            if (failed.isNotEmpty()) _message.value = deleteFailedMessage
            load()
        }
    }

    fun consumeMessage() {
        _message.value = null
    }

    fun consumeAudioUnavailable() {
        _audioUnavailable.value = false
    }

    fun consumeSyncFailed() {
        _syncFailed.value = false
    }

    fun consumeSyncFoundNothing() {
        _syncFoundNothing.value = false
    }
}

private const val CARRIER_STATUS_TIMEOUT_MS = 30_000L
private const val CARRIER_ACTIVATION_ANSWER_TIMEOUT_MS = 60_000L
private const val ACTIVATION_TIMEOUT_MS = 10 * 60_000L
private const val AUDIO_DOWNLOAD_TIMEOUT_MS = 45_000L
