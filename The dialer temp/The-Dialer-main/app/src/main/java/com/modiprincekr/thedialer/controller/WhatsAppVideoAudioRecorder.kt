package com.modiprincekr.thedialer.controller

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.os.Build
import android.view.Surface
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.min

/**
 * Records screen video via [MediaProjection] + internal WhatsApp call playback audio
 * (`AudioPlaybackCaptureConfiguration` on API 29+) mixed with microphone (`MIC`),
 * encoding to H.264/AAC MP4 via [MediaCodec] + [MediaMuxer].
 */
class WhatsAppVideoAudioRecorder(
    private val context: Context,
    private val mediaProjection: MediaProjection,
    private val outputFile: File
) {
    companion object {
        private const val SAMPLE_RATE = 44100
        private const val AUDIO_BIT_RATE = 128_000
        private const val VIDEO_BIT_RATE = 4_000_000
        private const val VIDEO_FPS = 30
        private const val PCM_FRAME_SAMPLES = 1024
        private const val TIMEOUT_US = 10_000L
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val isRunning = AtomicBoolean(false)
    private val muxerLock = Any()

    private var videoCodec: MediaCodec? = null
    private var audioCodec: MediaCodec? = null
    private var inputSurface: Surface? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var muxer: MediaMuxer? = null

    private var playbackRecord: AudioRecord? = null
    private var micRecord: AudioRecord? = null

    private var videoTrackIndex = -1
    private var audioTrackIndex = -1
    private var expectAudioTrack = false
    private var muxerStarted = false

    private var jobs = mutableListOf<Job>()

    fun start(): Boolean {
        if (!isRunning.compareAndSet(false, true)) return false
        return try {
            val dm = context.resources.displayMetrics
            val maxDim = 1080f
            val scale = min(1f, maxDim / maxOf(dm.widthPixels, dm.heightPixels).toFloat())
            val width = (((dm.widthPixels * scale).toInt() / 16) * 16).coerceAtLeast(320)
            val height = (((dm.heightPixels * scale).toInt() / 16) * 16).coerceAtLeast(320)
            val dpi = dm.densityDpi

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            val vFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, VIDEO_BIT_RATE)
                setInteger(MediaFormat.KEY_FRAME_RATE, VIDEO_FPS)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }
            val vCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC).apply {
                configure(vFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            }
            inputSurface = vCodec.createInputSurface()
            vCodec.start()
            videoCodec = vCodec

            virtualDisplay = mediaProjection.createVirtualDisplay(
                "WhatsAppScreenRecording",
                width,
                height,
                dpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                inputSurface,
                null,
                null
            )

            setupAudioCaptureAndCodec()

            jobs += scope.launch { drainCodec(vCodec, isAudio = false) }
            audioCodec?.let { aCodec ->
                jobs += scope.launch { feedAudioEncoder(aCodec) }
                jobs += scope.launch { drainCodec(aCodec, isAudio = true) }
            }
            true
        } catch (_: Throwable) {
            stop()
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun setupAudioCaptureAndCodec() {
        val minBuf = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(PCM_FRAME_SAMPLES * 4)

        val audioFmt = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(SAMPLE_RATE)
            .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            playbackRecord = try {
                val playbackCfg = AudioPlaybackCaptureConfiguration.Builder(mediaProjection)
                    .addMatchingUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .addMatchingUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING)
                    .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
                AudioRecord.Builder()
                    .setAudioPlaybackCaptureConfig(playbackCfg)
                    .setAudioFormat(audioFmt)
                    .setBufferSizeInBytes(minBuf * 2)
                    .build()
                    .takeIf { it.state == AudioRecord.STATE_INITIALIZED }
            } catch (_: Throwable) {
                null
            }
        }

        val hasMicPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasMicPerm) {
            micRecord = try {
                AudioRecord.Builder()
                    .setAudioSource(MediaRecorder.AudioSource.MIC)
                    .setAudioFormat(audioFmt)
                    .setBufferSizeInBytes(minBuf * 2)
                    .build()
                    .takeIf { it.state == AudioRecord.STATE_INITIALIZED }
            } catch (_: Throwable) {
                null
            }
        }

        if (playbackRecord == null && micRecord == null) {
            expectAudioTrack = false
            return
        }

        try {
            val aFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, SAMPLE_RATE, 1).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BIT_RATE)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, PCM_FRAME_SAMPLES * 4)
            }
            val aCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).apply {
                configure(aFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                start()
            }
            audioCodec = aCodec
            expectAudioTrack = true
            try { playbackRecord?.startRecording() } catch (_: Throwable) { playbackRecord = null }
            try { micRecord?.startRecording() } catch (_: Throwable) { micRecord = null }
        } catch (_: Throwable) {
            expectAudioTrack = false
            try { playbackRecord?.release() } catch (_: Throwable) {}
            try { micRecord?.release() } catch (_: Throwable) {}
            playbackRecord = null
            micRecord = null
        }
    }

    private fun feedAudioEncoder(aCodec: MediaCodec) {
        val sampleCount = PCM_FRAME_SAMPLES
        val byteLen = sampleCount * 2
        val pbBuf = ShortArray(sampleCount)
        val micBuf = ShortArray(sampleCount)
        val mixedBytes = ByteArray(byteLen)
        var totalSamples = 0L

        while (!Thread.currentThread().isInterrupted && isRunning.get()) {
            val pbRead = playbackRecord?.let { rec ->
                try { rec.read(pbBuf, 0, sampleCount) } catch (_: Throwable) { 0 }
            } ?: 0
            val micRead = micRecord?.let { rec ->
                try { rec.read(micBuf, 0, sampleCount) } catch (_: Throwable) { 0 }
            } ?: 0

            val readSamples = maxOf(pbRead, micRead).coerceAtMost(sampleCount)
            if (readSamples <= 0) continue

            for (i in 0 until readSamples) {
                val p = if (i < pbRead) pbBuf[i].toInt() else 0
                val m = if (i < micRead) micBuf[i].toInt() else 0
                val mixed = (p + m).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                mixedBytes[i * 2] = (mixed and 0xFF).toByte()
                mixedBytes[i * 2 + 1] = ((mixed ushr 8) and 0xFF).toByte()
            }

            val idx = try { aCodec.dequeueInputBuffer(TIMEOUT_US) } catch (_: Throwable) { -1 }
            if (idx >= 0) {
                val inputBuffer = aCodec.getInputBuffer(idx)
                inputBuffer?.clear()
                inputBuffer?.order(ByteOrder.LITTLE_ENDIAN)
                val bytesToQueue = readSamples * 2
                inputBuffer?.put(mixedBytes, 0, bytesToQueue)
                val ptsUs = (totalSamples * 1_000_000L) / SAMPLE_RATE
                totalSamples += readSamples
                try {
                    aCodec.queueInputBuffer(idx, 0, bytesToQueue, ptsUs, 0)
                } catch (_: Throwable) {
                    break
                }
            }
        }

        val eosIdx = try { aCodec.dequeueInputBuffer(TIMEOUT_US) } catch (_: Throwable) { -1 }
        if (eosIdx >= 0) {
            val ptsUs = (totalSamples * 1_000_000L) / SAMPLE_RATE
            try {
                aCodec.queueInputBuffer(eosIdx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
            } catch (_: Throwable) {}
        }
    }

    private fun drainCodec(codec: MediaCodec, isAudio: Boolean) {
        val info = MediaCodec.BufferInfo()
        while (true) {
            val outIndex = try { codec.dequeueOutputBuffer(info, TIMEOUT_US) } catch (_: Throwable) { break }
            when {
                outIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!isRunning.get() && isAudio) {
                        // Audio EOS arrives via feedAudioEncoder shortly
                        continue
                    }
                    if (!isRunning.get() && !isAudio) {
                        break
                    }
                }
                outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    val newFormat = codec.outputFormat
                    synchronized(muxerLock) {
                        val m = muxer ?: return
                        if (isAudio) {
                            if (audioTrackIndex == -1) audioTrackIndex = m.addTrack(newFormat)
                        } else {
                            if (videoTrackIndex == -1) videoTrackIndex = m.addTrack(newFormat)
                        }
                        val readyForVideo = videoTrackIndex != -1
                        val readyForAudio = !expectAudioTrack || audioTrackIndex != -1
                        if (!muxerStarted && readyForVideo && readyForAudio) {
                            m.start()
                            muxerStarted = true
                            @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
                            (muxerLock as java.lang.Object).notifyAll()
                        }
                    }
                }
                outIndex >= 0 -> {
                    val encodedData: ByteBuffer? = try { codec.getOutputBuffer(outIndex) } catch (_: Throwable) { null }
                    if (encodedData != null && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0) {
                        synchronized(muxerLock) {
                            while (!muxerStarted && isRunning.get()) {
                                try {
                                    @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
                                    (muxerLock as java.lang.Object).wait(50)
                                } catch (_: InterruptedException) {
                                    break
                                }
                            }
                            if (muxerStarted) {
                                val track = if (isAudio) audioTrackIndex else videoTrackIndex
                                if (track >= 0) {
                                    encodedData.position(info.offset)
                                    encodedData.limit(info.offset + info.size)
                                    try {
                                        muxer?.writeSampleData(track, encodedData, info)
                                    } catch (_: Throwable) {}
                                }
                            }
                        }
                    }
                    try { codec.releaseOutputBuffer(outIndex, false) } catch (_: Throwable) {}
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        break
                    }
                }
            }
        }
    }

    fun stop() {
        if (!isRunning.compareAndSet(true, false) && videoCodec == null && muxer == null) return
        isRunning.set(false)

        try { videoCodec?.signalEndOfInputStream() } catch (_: Throwable) {}
        Thread.sleep(150)

        jobs.forEach { it.cancel() }
        jobs.clear()

        try { playbackRecord?.stop() } catch (_: Throwable) {}
        try { playbackRecord?.release() } catch (_: Throwable) {}
        playbackRecord = null

        try { micRecord?.stop() } catch (_: Throwable) {}
        try { micRecord?.release() } catch (_: Throwable) {}
        micRecord = null

        try { virtualDisplay?.release() } catch (_: Throwable) {}
        virtualDisplay = null

        try { videoCodec?.stop() } catch (_: Throwable) {}
        try { videoCodec?.release() } catch (_: Throwable) {}
        videoCodec = null

        try { audioCodec?.stop() } catch (_: Throwable) {}
        try { audioCodec?.release() } catch (_: Throwable) {}
        audioCodec = null

        try { inputSurface?.release() } catch (_: Throwable) {}
        inputSurface = null

        synchronized(muxerLock) {
            if (muxerStarted) {
                try { muxer?.stop() } catch (_: Throwable) {}
            }
            try { muxer?.release() } catch (_: Throwable) {}
            muxer = null
            muxerStarted = false
            videoTrackIndex = -1
            audioTrackIndex = -1
        }
        scope.cancel()
    }
}
