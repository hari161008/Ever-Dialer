package com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels

import android.app.Application
import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.nio.ByteBuffer
import kotlin.math.sqrt

data class PlaybackBookmark(
    val positionMs: Long,
    val label: String
)

data class AudioTechnicalInfo(
    val bitrateKbps: Int? = null,
    val sampleRateHz: Int? = null,
    val mimeType: String? = null
)

enum class ChannelFocusMode(val label: String) {
    BOTH("Both"),
    LEFT("Ch 1 (L)"),
    RIGHT("Ch 2 (R)")
}

enum class VoiceEqPreset(val label: String) {
    NORMAL("Normal"),
    VOICE_CRISP("Voice Crisp"),
    WARM("Warm"),
    TREBLE("Treble+")
}

enum class SleepTimerOption(val label: String, val seconds: Int) {
    OFF("Off", 0),
    SEC_15("15s", 15),
    SEC_30("30s", 30),
    MIN_1("1m", 60),
    END_OF_CALL("End", -1)
}

@UnstableApi
private class CallAudioAnalysisProcessor(
    private val onLevels: (left: Float, right: Float, channels: Int) -> Unit
) : BaseAudioProcessor() {

    @Volatile
    var focusMode: ChannelFocusMode = ChannelFocusMode.BOTH

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            return AudioFormat.NOT_SET
        }
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val channels = inputAudioFormat.channelCount.coerceAtLeast(1)
        val out = replaceOutputBuffer(remaining)

        var sumSqL = 0.0
        var sumSqR = 0.0
        var frames = 0

        if (channels >= 2) {
            val frameBytes = channels * 2
            while (inputBuffer.remaining() >= frameBytes) {
                val rawL = inputBuffer.short.toInt()
                val rawR = inputBuffer.short.toInt()
                // Drain any extra channels if >2
                for (c in 2 until channels) {
                    inputBuffer.short
                }

                sumSqL += rawL.toDouble() * rawL.toDouble()
                sumSqR += rawR.toDouble() * rawR.toDouble()
                frames++

                when (focusMode) {
                    ChannelFocusMode.BOTH -> {
                        out.putShort(rawL.toShort())
                        out.putShort(rawR.toShort())
                    }
                    ChannelFocusMode.LEFT -> {
                        out.putShort(rawL.toShort())
                        out.putShort(rawL.toShort())
                    }
                    ChannelFocusMode.RIGHT -> {
                        out.putShort(rawR.toShort())
                        out.putShort(rawR.toShort())
                    }
                }
                for (c in 2 until channels) {
                    out.putShort(0)
                }
            }
        } else {
            while (inputBuffer.remaining() >= 2) {
                val sample = inputBuffer.short
                sumSqL += sample.toDouble() * sample.toDouble()
                frames++
                out.putShort(sample)
            }
        }

        while (inputBuffer.hasRemaining()) {
            out.put(inputBuffer.get())
        }
        out.flip()

        if (frames > 0) {
            val rmsL = (sqrt(sumSqL / frames) / 14000.0).toFloat().coerceIn(0f, 1f)
            val rmsR = if (channels >= 2) {
                (sqrt(sumSqR / frames) / 14000.0).toFloat().coerceIn(0f, 1f)
            } else {
                rmsL
            }
            onLevels(rmsL, rmsR, channels)
        }
    }
}

@UnstableApi
class PlaybackViewModel(application: Application) : AndroidViewModel(application) {

    private val notesPrefs = application.getSharedPreferences("recording_notes", Context.MODE_PRIVATE)
    private val bookmarksPrefs = application.getSharedPreferences("recording_bookmarks", Context.MODE_PRIVATE)

    private val _leftChannelLevel = MutableStateFlow(0f)
    val leftChannelLevel: StateFlow<Float> = _leftChannelLevel

    private val _rightChannelLevel = MutableStateFlow(0f)
    val rightChannelLevel: StateFlow<Float> = _rightChannelLevel

    private val _audioChannelCount = MutableStateFlow(1)
    val audioChannelCount: StateFlow<Int> = _audioChannelCount

    private val analysisProcessor = CallAudioAnalysisProcessor { l, r, ch ->
        _leftChannelLevel.value = l
        _rightChannelLevel.value = r
        _audioChannelCount.value = ch
    }

    val player: ExoPlayer = ExoPlayer.Builder(
        application,
        object : DefaultRenderersFactory(application) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setAudioProcessors(arrayOf<AudioProcessor>(analysisProcessor))
                    .build()
            }
        }
    ).build()

    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var equalizer: Equalizer? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration

    private val _note = MutableStateFlow("")
    val note: StateFlow<String> = _note

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed

    private val _voiceBoostEnabled = MutableStateFlow(false)
    val voiceBoostEnabled: StateFlow<Boolean> = _voiceBoostEnabled

    private val _skipSilenceEnabled = MutableStateFlow(false)
    val skipSilenceEnabled: StateFlow<Boolean> = _skipSilenceEnabled

    private val _repeatEnabled = MutableStateFlow(false)
    val repeatEnabled: StateFlow<Boolean> = _repeatEnabled

    private val _channelFocus = MutableStateFlow(ChannelFocusMode.BOTH)
    val channelFocus: StateFlow<ChannelFocusMode> = _channelFocus

    private val _eqPreset = MutableStateFlow(VoiceEqPreset.NORMAL)
    val eqPreset: StateFlow<VoiceEqPreset> = _eqPreset

    private val _sleepTimerOption = MutableStateFlow(SleepTimerOption.OFF)
    val sleepTimerOption: StateFlow<SleepTimerOption> = _sleepTimerOption

    private val _sleepRemainingSec = MutableStateFlow<Int?>(null)
    val sleepRemainingSec: StateFlow<Int?> = _sleepRemainingSec

    private val _loopStartMs = MutableStateFlow<Long?>(null)
    val loopStartMs: StateFlow<Long?> = _loopStartMs

    private val _loopEndMs = MutableStateFlow<Long?>(null)
    val loopEndMs: StateFlow<Long?> = _loopEndMs

    private val _bookmarks = MutableStateFlow<List<PlaybackBookmark>>(emptyList())
    val bookmarks: StateFlow<List<PlaybackBookmark>> = _bookmarks

    private val _audioInfo = MutableStateFlow(AudioTechnicalInfo())
    val audioInfo: StateFlow<AudioTechnicalInfo> = _audioInfo

    private var progressJob: Job? = null
    private var metadataJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var currentUri: Uri? = null

    init {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                _isPlaying.value = playing
                if (playing) {
                    startProgressTracking()
                } else {
                    progressJob?.cancel()
                    _leftChannelLevel.value = 0f
                    _rightChannelLevel.value = 0f
                }
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    _duration.value = player.duration.coerceAtLeast(0L)
                    applyAudioEffects(player.audioSessionId)
                } else if (state == Player.STATE_ENDED) {
                    val loopA = _loopStartMs.value
                    val loopB = _loopEndMs.value
                    if (loopA != null && loopB != null && loopB > loopA) {
                        player.seekTo(loopA)
                        _currentPosition.value = loopA
                        player.play()
                    } else if (_sleepTimerOption.value == SleepTimerOption.END_OF_CALL) {
                        _sleepTimerOption.value = SleepTimerOption.OFF
                        _sleepRemainingSec.value = null
                        _isPlaying.value = false
                        progressJob?.cancel()
                    } else {
                        _isPlaying.value = false
                        progressJob?.cancel()
                        _leftChannelLevel.value = 0f
                        _rightChannelLevel.value = 0f
                        if (_duration.value > 0) {
                            _currentPosition.value = _duration.value
                        }
                    }
                }
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                if (audioSessionId != 0) {
                    rebuildAudioEffects(audioSessionId)
                }
            }
        })
    }

    fun load(uri: Uri) {
        if (uri == currentUri) return
        currentUri = uri
        player.setMediaItem(MediaItem.fromUri(uri))
        player.setPlaybackSpeed(_playbackSpeed.value)
        player.skipSilenceEnabled = _skipSilenceEnabled.value
        player.repeatMode = if (_repeatEnabled.value) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        player.prepare()
        _currentPosition.value = 0L
        _duration.value = 0L
        _loopStartMs.value = null
        _loopEndMs.value = null
        _leftChannelLevel.value = 0f
        _rightChannelLevel.value = 0f
        _audioChannelCount.value = 1
        _note.value = notesPrefs.getString(uri.toString(), "") ?: ""
        _bookmarks.value = loadBookmarks(uri)
        loadTechnicalInfo(uri)
    }

    private fun loadTechnicalInfo(uri: Uri) {
        metadataJob?.cancel()
        _audioInfo.value = AudioTechnicalInfo()
        metadataJob = viewModelScope.launch(Dispatchers.IO) {
            val info = try {
                val retriever = MediaMetadataRetriever()
                retriever.setDataSource(getApplication(), uri)
                val bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull()?.div(1000)
                val sampleRate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)?.toIntOrNull()
                val mime = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)
                retriever.release()
                AudioTechnicalInfo(bitrateKbps = bitrate, sampleRateHz = sampleRate, mimeType = mime)
            } catch (_: Exception) {
                AudioTechnicalInfo()
            }
            withContext(Dispatchers.Main) {
                if (currentUri == uri) {
                    _audioInfo.value = info
                }
            }
        }
    }

    private fun rebuildAudioEffects(sessionId: Int) {
        try { loudnessEnhancer?.release() } catch (_: Exception) {}
        loudnessEnhancer = try {
            LoudnessEnhancer(sessionId).apply {
                setTargetGain(900)
                enabled = _voiceBoostEnabled.value
            }
        } catch (_: Exception) {
            null
        }

        try { equalizer?.release() } catch (_: Exception) {}
        equalizer = try {
            Equalizer(0, sessionId).apply {
                applyEqPresetToEngine(this, _eqPreset.value)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun applyAudioEffects(sessionId: Int) {
        if (sessionId == 0) return
        if (loudnessEnhancer == null || equalizer == null) {
            rebuildAudioEffects(sessionId)
        } else {
            try { loudnessEnhancer?.enabled = _voiceBoostEnabled.value } catch (_: Exception) {}
            equalizer?.let { applyEqPresetToEngine(it, _eqPreset.value) }
        }
    }

    private fun applyEqPresetToEngine(eq: Equalizer, preset: VoiceEqPreset) {
        try {
            if (preset == VoiceEqPreset.NORMAL) {
                eq.enabled = false
                return
            }
            eq.enabled = true
            val bands = eq.numberOfBands.toInt()
            val minLevel = eq.bandLevelRange[0].toInt()
            val maxLevel = eq.bandLevelRange[1].toInt()
            for (b in 0 until bands) {
                val centerFreqHz = eq.getCenterFreq(b.toShort()) / 1000
                val targetGain = when (preset) {
                    VoiceEqPreset.NORMAL -> 0
                    VoiceEqPreset.VOICE_CRISP -> when {
                        centerFreqHz < 250 -> (minLevel * 0.45f).toInt()
                        centerFreqHz in 900..4000 -> (maxLevel * 0.65f).toInt()
                        else -> (maxLevel * 0.15f).toInt()
                    }
                    VoiceEqPreset.WARM -> when {
                        centerFreqHz < 400 -> (maxLevel * 0.45f).toInt()
                        centerFreqHz in 500..2000 -> (maxLevel * 0.25f).toInt()
                        else -> (minLevel * 0.2f).toInt()
                    }
                    VoiceEqPreset.TREBLE -> when {
                        centerFreqHz >= 2500 -> (maxLevel * 0.75f).toInt()
                        centerFreqHz >= 1000 -> (maxLevel * 0.35f).toInt()
                        else -> 0
                    }
                }.coerceIn(minLevel, maxLevel)
                eq.setBandLevel(b.toShort(), targetGain.toShort())
            }
        } catch (_: Exception) {}
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            val loopA = _loopStartMs.value
            val loopB = _loopEndMs.value
            if (loopA != null && loopB != null && loopB > loopA &&
                (_currentPosition.value < loopA || _currentPosition.value >= loopB)
            ) {
                player.seekTo(loopA)
                _currentPosition.value = loopA
            } else if (player.playbackState == Player.STATE_ENDED || (_duration.value > 0 && player.currentPosition >= _duration.value)) {
                player.seekTo(0)
                _currentPosition.value = 0L
            }
            player.play()
        }
    }

    fun playOrToggle(uri: Uri) {
        if (currentUri != uri) {
            load(uri)
            player.playWhenReady = true
            player.play()
        } else {
            togglePlayPause()
        }
    }

    fun seekUriToFraction(uri: Uri, fraction: Float, fallbackDurationMs: Long = 0L) {
        val clampedFrac = fraction.coerceIn(0f, 1f)
        if (currentUri != uri) {
            load(uri)
            val dur = fallbackDurationMs.coerceAtLeast(0L)
            if (dur > 0L) {
                val target = (clampedFrac * dur).toLong()
                player.seekTo(target)
                _currentPosition.value = target
                _duration.value = dur
            }
        } else {
            val dur = _duration.value.coerceAtLeast(fallbackDurationMs).coerceAtLeast(0L)
            if (dur > 0L) {
                seekTo((clampedFrac * dur).toLong())
            }
        }
    }

    fun seekForward(stepMs: Long = 5_000L) {
        val dur = _duration.value.coerceAtLeast(player.duration.coerceAtLeast(0L))
        val target = (player.currentPosition + stepMs).coerceAtMost(dur)
        seekTo(target)
    }

    fun seekBack(stepMs: Long = 5_000L) {
        val target = (player.currentPosition - stepMs).coerceAtLeast(0L)
        seekTo(target)
    }

    fun seekTo(ms: Long) {
        val dur = _duration.value
        val clamped = if (dur > 0) ms.coerceIn(0L, dur) else ms.coerceAtLeast(0L)
        player.seekTo(clamped)
        _currentPosition.value = clamped
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
        player.setPlaybackSpeed(speed)
    }

    fun toggleVoiceBoost() {
        val next = !_voiceBoostEnabled.value
        _voiceBoostEnabled.value = next
        applyAudioEffects(player.audioSessionId)
    }

    fun cycleEqPreset() {
        val entries = VoiceEqPreset.entries
        val next = entries[(entries.indexOf(_eqPreset.value) + 1) % entries.size]
        _eqPreset.value = next
        applyAudioEffects(player.audioSessionId)
    }

    fun cycleChannelFocus() {
        val entries = ChannelFocusMode.entries
        val next = entries[(entries.indexOf(_channelFocus.value) + 1) % entries.size]
        _channelFocus.value = next
        analysisProcessor.focusMode = next
    }

    fun setSleepTimer(option: SleepTimerOption) {
        sleepTimerJob?.cancel()
        _sleepTimerOption.value = option
        if (option == SleepTimerOption.OFF || option == SleepTimerOption.END_OF_CALL) {
            _sleepRemainingSec.value = null
            return
        }
        _sleepRemainingSec.value = option.seconds
        sleepTimerJob = viewModelScope.launch {
            var remaining = option.seconds
            while (remaining > 0 && isActive) {
                delay(1000L)
                remaining--
                _sleepRemainingSec.value = remaining
            }
            if (isActive && remaining <= 0) {
                player.pause()
                _sleepTimerOption.value = SleepTimerOption.OFF
                _sleepRemainingSec.value = null
            }
        }
    }

    fun toggleSkipSilence() {
        val next = !_skipSilenceEnabled.value
        _skipSilenceEnabled.value = next
        player.skipSilenceEnabled = next
    }

    fun toggleRepeat() {
        val next = !_repeatEnabled.value
        _repeatEnabled.value = next
        player.repeatMode = if (next) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    fun setLoopStartAtCurrent() {
        val pos = _currentPosition.value
        val end = _loopEndMs.value
        if (end != null && pos >= end - 400L) {
            _loopStartMs.value = pos
            _loopEndMs.value = null
        } else {
            _loopStartMs.value = pos
        }
    }

    fun setLoopEndAtCurrent() {
        val pos = _currentPosition.value
        val start = _loopStartMs.value
        if (start == null) {
            _loopStartMs.value = 0L
            if (pos >= 400L) _loopEndMs.value = pos
        } else if (pos >= start + 400L) {
            _loopEndMs.value = pos
            seekTo(start)
        } else if (start - pos >= 400L) {
            _loopStartMs.value = pos
            _loopEndMs.value = start
            seekTo(pos)
        }
    }

    fun toggleABLoopPoint() {
        val pos = _currentPosition.value
        val start = _loopStartMs.value
        val end = _loopEndMs.value
        when {
            start == null -> {
                _loopStartMs.value = pos
                _loopEndMs.value = null
            }
            end == null -> {
                when {
                    pos >= start + 400L -> {
                        _loopEndMs.value = pos
                        seekTo(start)
                        if (!player.isPlaying) player.play()
                    }
                    start - pos >= 400L -> {
                        _loopStartMs.value = pos
                        _loopEndMs.value = start
                        seekTo(pos)
                        if (!player.isPlaying) player.play()
                    }
                    else -> {
                        // Too close to A; nudge B to A + 2s (clamped to duration) if possible
                        val dur = _duration.value
                        if (dur > start + 600L) {
                            _loopEndMs.value = (start + 2_000L).coerceAtMost(dur)
                            seekTo(start)
                            if (!player.isPlaying) player.play()
                        } else {
                            _loopStartMs.value = pos
                        }
                    }
                }
            }
            else -> {
                _loopStartMs.value = null
                _loopEndMs.value = null
            }
        }
    }

    fun clearABLoop() {
        _loopStartMs.value = null
        _loopEndMs.value = null
    }

    fun exportTrimmedClip(onReady: (Uri?) -> Unit) {
        val uri = currentUri ?: return onReady(null)
        val startMs = _loopStartMs.value ?: return onReady(null)
        val endMs = _loopEndMs.value ?: return onReady(null)
        if (endMs <= startMs) return onReady(null)

        viewModelScope.launch(Dispatchers.IO) {
            val outUri = try {
                val app = getApplication<Application>()
                val outFile = File(app.cacheDir, "clip_${System.currentTimeMillis()}.m4a")
                val extractor = MediaExtractor()
                extractor.setDataSource(app, uri, null)
                var audioTrackIndex = -1
                var format: MediaFormat? = null
                for (i in 0 until extractor.trackCount) {
                    val f = extractor.getTrackFormat(i)
                    val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                    if (mime.startsWith("audio/")) {
                        audioTrackIndex = i
                        format = f
                        break
                    }
                }
                if (audioTrackIndex == -1 || format == null) {
                    extractor.release()
                    null
                } else {
                    extractor.selectTrack(audioTrackIndex)
                    val startUs = startMs * 1000L
                    val endUs = endMs * 1000L
                    extractor.seekTo(startUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)

                    val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                    val muxTrack = muxer.addTrack(format)
                    muxer.start()

                    val buffer = ByteBuffer.allocate(256 * 1024)
                    val bufferInfo = MediaCodec.BufferInfo()
                    while (true) {
                        val sampleSize = extractor.readSampleData(buffer, 0)
                        if (sampleSize < 0) break
                        val sampleTimeUs = extractor.sampleTime
                        if (sampleTimeUs > endUs) break
                        if (sampleTimeUs >= startUs) {
                            bufferInfo.offset = 0
                            bufferInfo.size = sampleSize
                            bufferInfo.presentationTimeUs = (sampleTimeUs - startUs).coerceAtLeast(0L)
                            @Suppress("DEPRECATION")
                            bufferInfo.flags = extractor.sampleFlags
                            muxer.writeSampleData(muxTrack, buffer, bufferInfo)
                        }
                        extractor.advance()
                    }
                    muxer.stop()
                    muxer.release()
                    extractor.release()
                    FileProvider.getUriForFile(app, "${app.packageName}.provider", outFile)
                }
            } catch (_: Exception) {
                null
            }
            withContext(Dispatchers.Main) {
                onReady(outUri)
            }
        }
    }

    fun addBookmarkAtCurrent(customLabel: String? = null) {
        val uri = currentUri ?: return
        val pos = _currentPosition.value
        val label = customLabel?.takeIf { it.isNotBlank() } ?: "Highlight"
        val updated = (_bookmarks.value + PlaybackBookmark(pos, label))
            .distinctBy { it.positionMs / 500L }
            .sortedBy { it.positionMs }
        _bookmarks.value = updated
        saveBookmarks(uri, updated)
    }

    fun removeBookmark(bookmark: PlaybackBookmark) {
        val uri = currentUri ?: return
        val updated = _bookmarks.value.filterNot { it == bookmark }
        _bookmarks.value = updated
        saveBookmarks(uri, updated)
    }

    private fun loadBookmarks(uri: Uri): List<PlaybackBookmark> {
        val raw = bookmarksPrefs.getString(uri.toString(), null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                PlaybackBookmark(
                    positionMs = obj.optLong("pos", 0L),
                    label = obj.optString("label", "Highlight")
                )
            }.sortedBy { it.positionMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveBookmarks(uri: Uri, list: List<PlaybackBookmark>) {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(JSONObject().apply {
                put("pos", b.positionMs)
                put("label", b.label)
            })
        }
        bookmarksPrefs.edit().putString(uri.toString(), arr.toString()).apply()
    }

    fun updateNote(text: String) {
        _note.value = text
        currentUri?.let { notesPrefs.edit().putString(it.toString(), text).apply() }
    }

    fun resetOnLeave() {
        progressJob?.cancel()
        metadataJob?.cancel()
        sleepTimerJob?.cancel()
        player.pause()
        player.clearMediaItems()
        try { loudnessEnhancer?.enabled = false } catch (_: Exception) {}
        try { equalizer?.enabled = false } catch (_: Exception) {}
        currentUri = null
        _isPlaying.value = false
        _currentPosition.value = 0L
        _duration.value = 0L
        _loopStartMs.value = null
        _loopEndMs.value = null
        _sleepTimerOption.value = SleepTimerOption.OFF
        _sleepRemainingSec.value = null
        _leftChannelLevel.value = 0f
        _rightChannelLevel.value = 0f
    }

    private fun startProgressTracking() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (isActive) {
                val pos = player.currentPosition.coerceAtLeast(0L)
                val loopA = _loopStartMs.value
                val loopB = _loopEndMs.value
                if (loopA != null && loopB != null && loopB > loopA && pos >= loopB) {
                    player.seekTo(loopA)
                    _currentPosition.value = loopA
                } else {
                    _currentPosition.value = pos
                }
                if (player.duration > 0) _duration.value = player.duration
                delay(50)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        try { loudnessEnhancer?.release() } catch (_: Exception) {}
        try { equalizer?.release() } catch (_: Exception) {}
        loudnessEnhancer = null
        equalizer = null
        player.release()
    }
}
