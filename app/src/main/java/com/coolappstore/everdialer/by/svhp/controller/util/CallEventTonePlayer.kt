package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class CallEventTone(val key: String, val label: String, val description: String) {
    NONE("none", "None", "No tone"),
    SOFT_CHIME("soft_chime", "Soft Chime", "Gentle two-note chime"),
    CLASSIC_BEEP("classic_beep", "Classic Beep", "Short crisp telephony beep"),
    CRISP_POP("crisp_pop", "Crisp Pop", "Subtle modern pop cue"),
    WARM_BELL("warm_bell", "Warm Bell", "Warm resonant bell tone"),
    TECH_BLIP("tech_blip", "Tech Blip", "Clean futuristic synth blip");

    companion object {
        fun fromKey(key: String?): CallEventTone = entries.firstOrNull { it.key == key } ?: NONE
    }
}

/**
 * Plays synthesized call connect / disconnect cues and optional short vibration.
 */
object CallEventTonePlayer {

    private const val SAMPLE_RATE = 44100
    private val executor = Executors.newSingleThreadExecutor()

    fun onCallConnected(context: Context, prefs: PreferenceManager) {
        val tone = CallEventTone.fromKey(
            prefs.getString(PreferenceManager.KEY_CALL_CONNECT_TONE, CallEventTone.NONE.key)
        )
        val vibrate = prefs.getBoolean(PreferenceManager.KEY_CALL_CONNECT_VIBRATION, false)
        playCue(context.applicationContext, tone, vibrate, isDisconnect = false)
    }

    fun onCallDisconnected(context: Context, prefs: PreferenceManager) {
        val tone = CallEventTone.fromKey(
            prefs.getString(PreferenceManager.KEY_CALL_DISCONNECT_TONE, CallEventTone.NONE.key)
        )
        val vibrate = prefs.getBoolean(PreferenceManager.KEY_CALL_DISCONNECT_VIBRATION, false)
        playCue(context.applicationContext, tone, vibrate, isDisconnect = true)
    }

    fun playPreview(context: Context, tone: CallEventTone, vibrate: Boolean, isDisconnect: Boolean) {
        playCue(context.applicationContext, tone, vibrate, isDisconnect = isDisconnect)
    }

    private fun playCue(context: Context, tone: CallEventTone, vibrate: Boolean, isDisconnect: Boolean) {
        if (vibrate) {
            triggerVibration(context)
        }
        if (tone == CallEventTone.NONE) return
        executor.execute {
            try {
                val samples = synthesizeSamples(tone, isDisconnect)
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(samples.size * 2)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L / SAMPLE_RATE) + 40L
                Thread.sleep(durationMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun triggerVibration(context: Context) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(45L)
            }
        } catch (_: Throwable) {
        }
    }

    private fun synthesizeSamples(tone: CallEventTone, isDisconnect: Boolean): ShortArray {
        val durationSec = when (tone) {
            CallEventTone.NONE -> return ShortArray(0)
            CallEventTone.CLASSIC_BEEP -> 0.14
            CallEventTone.CRISP_POP -> 0.10
            CallEventTone.SOFT_CHIME -> 0.24
            CallEventTone.WARM_BELL -> 0.28
            CallEventTone.TECH_BLIP -> 0.18
        }
        val count = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = when (tone) {
                CallEventTone.CLASSIC_BEEP -> {
                    val attack = (t / 0.008).coerceAtMost(1.0)
                    val release = ((durationSec - t) / 0.025).coerceIn(0.0, 1.0)
                    attack * release
                }
                CallEventTone.CRISP_POP -> exp(-t * 36.0)
                CallEventTone.SOFT_CHIME -> exp(-t * 11.0) * (t / 0.01).coerceAtMost(1.0)
                CallEventTone.WARM_BELL -> exp(-t * 9.0) * (t / 0.006).coerceAtMost(1.0)
                CallEventTone.TECH_BLIP -> exp(-t * 15.0) * (t / 0.005).coerceAtMost(1.0)
                CallEventTone.NONE -> 0.0
            }
            val wave = when (tone) {
                CallEventTone.CLASSIC_BEEP -> {
                    val freq = if (isDisconnect) 480.0 else 880.0
                    sin(2.0 * PI * freq * t)
                }
                CallEventTone.CRISP_POP -> {
                    val f0 = if (isDisconnect) 520.0 else 420.0
                    val f1 = if (isDisconnect) 280.0 else 760.0
                    val freq = f0 + (f1 - f0) * (t / durationSec)
                    sin(2.0 * PI * freq * t)
                }
                CallEventTone.SOFT_CHIME -> {
                    val f1 = if (isDisconnect) 784.0 else 587.33
                    val f2 = if (isDisconnect) 523.25 else 880.0
                    val freq = if (t < durationSec * 0.45) f1 else f2
                    sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)
                }
                CallEventTone.WARM_BELL -> {
                    val freq = if (isDisconnect) 440.0 else 659.25
                    0.75 * sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * (freq * 2.0) * t)
                }
                CallEventTone.TECH_BLIP -> {
                    val f1 = if (isDisconnect) 900.0 else 620.0
                    val f2 = if (isDisconnect) 450.0 else 1180.0
                    val freq = f1 + (f2 - f1) * (t / durationSec)
                    0.8 * sin(2.0 * PI * freq * t) + 0.2 * sin(2.0 * PI * (freq * 1.5) * t)
                }
                CallEventTone.NONE -> 0.0
            }
            val sample = (wave * env * 0.45 * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }
}
