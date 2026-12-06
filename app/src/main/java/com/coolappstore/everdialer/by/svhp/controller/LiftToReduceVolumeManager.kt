package com.coolappstore.everdialer.by.svhp.controller

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.telecom.Call
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Lowers ringtone volume when the user lifts or moves the device during an incoming call.
 *
 * Sensors (accelerometer + proximity) are registered strictly while an incoming call is
 * ringing and unregistered immediately once volume is reduced or ringing ends — never running
 * in the background. If the phone is in a pocket (proximity covered), movement does not reduce
 * volume until the proximity sensor is uncovered.
 */
object LiftToReduceVolumeManager : SensorEventListener {

    private const val WARMUP_MS = 250L
    private const val PROXIMITY_WAIT_MS = 400L
    private const val POCKET_UNCOVER_WINDOW_MS = 1200L
    private const val GRAVITY_SHIFT_THRESHOLD = 2.2f
    private const val LINEAR_ACCEL_THRESHOLD = 2.0f

    @Volatile
    private var isRunning = false
    @Volatile
    private var hasReducedVolume = false

    private var appContext: Context? = null
    private var sensorManager: SensorManager? = null
    private var proximitySensor: Sensor? = null
    private var accelerometer: Sensor? = null

    private var originalRingVolume: Int? = null
    private var reducedRingVolume: Int? = null

    private var startedAtMs = 0L
    private var proximitySensorRange = 0f
    private var proximityValue: Float? = null
    private var wasEverCovered = false
    private var lastMovementMs = 0L

    private var anchorGravity: FloatArray? = null
    private var smoothedGravity: FloatArray? = null
    private var consecutiveMotionImpulses = 0

    /** Syncs sensor monitoring with the current Telecom call list. */
    fun onCallsChanged(context: Context, calls: List<Call>) {
        val hasRinging = calls.any { it.state == Call.STATE_RINGING }
        if (hasRinging) {
            start(context)
        } else {
            stop(context)
        }
    }

    @Synchronized
    fun start(context: Context) {
        val appCtx = context.applicationContext
        val prefs = PreferenceManager(appCtx)
        if (!prefs.getBoolean(PreferenceManager.KEY_LIFT_TO_REDUCE_VOLUME, false)) return
        if (isRunning) return

        val sm = appCtx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        val prox = sm.getDefaultSensor(Sensor.TYPE_PROXIMITY)

        appContext = appCtx
        sensorManager = sm
        accelerometer = accel
        proximitySensor = prox
        proximitySensorRange = prox?.maximumRange ?: 0f

        resetDetectionState()
        isRunning = true

        sm.registerListener(this, accel, SensorManager.SENSOR_DELAY_NORMAL)
        if (prox != null) {
            sm.registerListener(this, prox, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    @Synchronized
    fun stop(context: Context? = null) {
        unregisterSensors()
        restoreRingVolume(context ?: appContext)
        isRunning = false
        resetDetectionState()
        appContext = null
    }

    private fun resetDetectionState() {
        hasReducedVolume = false
        originalRingVolume = null
        reducedRingVolume = null
        startedAtMs = System.currentTimeMillis()
        proximityValue = null
        wasEverCovered = false
        lastMovementMs = 0L
        anchorGravity = null
        smoothedGravity = null
        consecutiveMotionImpulses = 0
    }

    private fun unregisterSensors() {
        try {
            sensorManager?.unregisterListener(this)
        } catch (_: Exception) {}
    }

    private fun isProximityCovered(value: Float?): Boolean {
        if (proximitySensor == null || value == null) return false
        val threshold = (proximitySensorRange * 0.5f).coerceAtMost(5.0f)
        return value == 0.0f || value <= threshold || (proximitySensorRange > 0f && value < proximitySensorRange)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!isRunning || hasReducedVolume) return
        val now = System.currentTimeMillis()

        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> {
                val value = event.values[0]
                proximityValue = value
                val covered = isProximityCovered(value)
                if (covered) {
                    wasEverCovered = true
                } else if (
                    wasEverCovered &&
                    now - startedAtMs >= WARMUP_MS &&
                    lastMovementMs > 0L &&
                    now - lastMovementMs <= POCKET_UNCOVER_WINDOW_MS
                ) {
                    triggerVolumeReduction()
                }
            }

            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                val prevSmoothed = smoothedGravity
                if (prevSmoothed == null) {
                    smoothedGravity = floatArrayOf(x, y, z)
                    anchorGravity = floatArrayOf(x, y, z)
                    return
                }

                val alpha = 0.25f
                prevSmoothed[0] += alpha * (x - prevSmoothed[0])
                prevSmoothed[1] += alpha * (y - prevSmoothed[1])
                prevSmoothed[2] += alpha * (z - prevSmoothed[2])

                if (now - startedAtMs < WARMUP_MS) {
                    anchorGravity = prevSmoothed.copyOf()
                    return
                }

                // Wait briefly for initial proximity reading so pocket state is known.
                if (proximitySensor != null && proximityValue == null && now - startedAtMs < PROXIMITY_WAIT_MS) {
                    return
                }

                val anchor = anchorGravity ?: prevSmoothed
                val dx = prevSmoothed[0] - anchor[0]
                val dy = prevSmoothed[1] - anchor[1]
                val dz = prevSmoothed[2] - anchor[2]
                val anchorDist = sqrt(dx * dx + dy * dy + dz * dz)

                val totalMag = sqrt(x * x + y * y + z * z)
                val linearDiff = abs(totalMag - SensorManager.GRAVITY_EARTH)
                if (linearDiff > LINEAR_ACCEL_THRESHOLD) {
                    consecutiveMotionImpulses++
                } else {
                    consecutiveMotionImpulses = 0
                }

                val movementDetected = anchorDist > GRAVITY_SHIFT_THRESHOLD || consecutiveMotionImpulses >= 2
                if (movementDetected) {
                    lastMovementMs = now
                    if (!isProximityCovered(proximityValue)) {
                        triggerVolumeReduction()
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    @Synchronized
    private fun triggerVolumeReduction() {
        if (!isRunning || hasReducedVolume) return
        val ctx = appContext ?: return
        hasReducedVolume = true
        unregisterSensors()

        try {
            val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            if (am.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
            val currentVol = am.getStreamVolume(AudioManager.STREAM_RING)
            if (currentVol <= 1) return

            val targetVol = (currentVol / 3).coerceIn(1, currentVol - 1)
            originalRingVolume = currentVol
            reducedRingVolume = targetVol
            am.setStreamVolume(AudioManager.STREAM_RING, targetVol, 0)
        } catch (_: Exception) {}
    }

    private fun restoreRingVolume(context: Context?) {
        val ctx = context ?: return
        val orig = originalRingVolume ?: return
        val reduced = reducedRingVolume ?: return
        try {
            val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            if (am.ringerMode == AudioManager.RINGER_MODE_NORMAL &&
                am.getStreamVolume(AudioManager.STREAM_RING) == reduced
            ) {
                am.setStreamVolume(AudioManager.STREAM_RING, orig, 0)
            }
        } catch (_: Exception) {}
    }
}
