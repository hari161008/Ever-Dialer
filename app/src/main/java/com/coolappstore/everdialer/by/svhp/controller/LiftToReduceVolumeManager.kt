package com.coolappstore.everdialer.by.svhp.controller

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Handler
import android.os.Looper
import android.telecom.Call
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class LiftTestPhase {
    IDLE,
    LISTENING,
    REDUCING,
    COMPLETED,
    NO_SENSOR,
    SILENT_MODE
}

data class LiftTestStatus(
    val phase: LiftTestPhase = LiftTestPhase.IDLE,
    val currentVolume: Int = 0,
    val targetVolume: Int = 0,
    val maxVolume: Int = 0,
    val originalVolume: Int = 0
)

/**
 * Lowers ringtone volume gradually when the user lifts or moves the device during an incoming call.
 *
 * Sensors (accelerometer + proximity) are registered strictly while an incoming call is
 * ringing and unregistered immediately once volume reduction starts or ringing ends — never running
 * in the background. If the phone is in a pocket (proximity covered), movement does not reduce
 * volume until the proximity sensor is uncovered.
 *
 * Volume restoration after ringing ends is delayed until the system ringtone player has fully
 * stopped (leaving [AudioManager.MODE_RINGTONE] plus a settle buffer), preventing a brief
 * full-volume blast when a call is declined or hung up.
 */
object LiftToReduceVolumeManager : SensorEventListener {

    private const val WARMUP_MS = 250L
    private const val PROXIMITY_WAIT_MS = 400L
    private const val POCKET_UNCOVER_WINDOW_MS = 1200L
    private const val BASE_GRAVITY_SHIFT_THRESHOLD = 2.2f
    private const val BASE_LINEAR_ACCEL_THRESHOLD = 2.0f
    private const val RESTORE_AFTER_CALL_DELAY_MS = 2800L
    private const val RESTORE_POLL_INTERVAL_MS = 400L
    private const val RESTORE_MAX_WAIT_MS = 6500L
    private const val TEST_AUDIO_DRAIN_MS = 450L

    @Volatile
    private var isRunning = false
    @Volatile
    private var isTestMode = false
    @Volatile
    private var hasReducedVolume = false

    private val _testStatus = MutableStateFlow(LiftTestStatus())
    val testStatus: StateFlow<LiftTestStatus> = _testStatus.asStateFlow()

    private val mainHandler = Handler(Looper.getMainLooper())
    private var fadeRunnable: Runnable? = null
    private var pendingRestoreRunnable: Runnable? = null
    private var testAutoFinishRunnable: Runnable? = null
    private var testMediaPlayer: MediaPlayer? = null

    private var appContext: Context? = null
    private var sensorManager: SensorManager? = null
    private var proximitySensor: Sensor? = null
    private var accelerometer: Sensor? = null

    private var sensitivitySetting = PreferenceManager.DEFAULT_LIFT_SENSITIVITY
    private var targetVolumePercent = PreferenceManager.DEFAULT_LIFT_TARGET_VOLUME

    private var originalRingVolume: Int? = null
    private var originalRingerMode: Int? = null
    private var reducedRingVolume: Int? = null

    private var pendingRestoreOrigVolume: Int? = null
    private var pendingRestoreOrigMode: Int? = null
    private var pendingRestoreReducedVolume: Int? = null
    private var pendingRestoreStartedAtMs = 0L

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
        if (isRunning && !isTestMode) return

        if (isTestMode) {
            stopTestInternal(restoreImmediately = true)
        }

        val sm = appCtx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        val prox = sm.getDefaultSensor(Sensor.TYPE_PROXIMITY)

        // If a previous call's volume restore is still pending and hasn't fired yet, cancel the
        // timer and inherit its original pre-call volume so it gets restored once this call ends.
        var inheritedOrigVol: Int? = null
        var inheritedOrigMode: Int? = null
        var inheritedReducedVol: Int? = null
        if (pendingRestoreRunnable != null) {
            val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val pendingOrig = pendingRestoreOrigVolume
            val pendingReduced = pendingRestoreReducedVolume
            if (am != null && pendingOrig != null && pendingReduced != null &&
                am.getStreamVolume(AudioManager.STREAM_RING) == pendingReduced
            ) {
                inheritedOrigVol = pendingOrig
                inheritedOrigMode = pendingRestoreOrigMode
                inheritedReducedVol = pendingReduced
            }
            cancelPendingRestore()
        }

        sensitivitySetting = prefs.getFloat(
            PreferenceManager.KEY_LIFT_TO_REDUCE_VOLUME_SENSITIVITY,
            PreferenceManager.DEFAULT_LIFT_SENSITIVITY
        )
        targetVolumePercent = prefs.getFloat(
            PreferenceManager.KEY_LIFT_TO_REDUCE_VOLUME_TARGET,
            PreferenceManager.DEFAULT_LIFT_TARGET_VOLUME
        )

        appContext = appCtx
        sensorManager = sm
        accelerometer = accel
        proximitySensor = prox
        proximitySensorRange = prox?.maximumRange ?: 0f

        resetDetectionState()
        originalRingVolume = inheritedOrigVol
        originalRingerMode = inheritedOrigMode
        reducedRingVolume = inheritedReducedVol
        isTestMode = false
        isRunning = true

        sm.registerListener(this, accel, SensorManager.SENSOR_DELAY_NORMAL)
        if (prox != null) {
            sm.registerListener(this, prox, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    @Synchronized
    fun stop(context: Context? = null) {
        if (isTestMode) return
        val ctx = (context ?: appContext)?.applicationContext
        cancelFade()
        unregisterSensors()
        scheduleDelayedRestore(ctx)
        isRunning = false
        resetDetectionState()
        appContext = null
    }

    /** Starts an interactive in-settings test using the current Sensitivity & Volume settings. */
    @Synchronized
    fun startTest(context: Context, sensitivity: Float, targetVolume: Float) {
        val appCtx = context.applicationContext
        if (isRunning && !isTestMode) return

        if (isTestMode) {
            stopTestInternal(restoreImmediately = true)
        }
        // Flush any leftover call restore immediately before starting a manual test in Settings.
        flushPendingRestore(appCtx)

        val sm = appCtx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sm == null || accel == null) {
            _testStatus.value = LiftTestStatus(phase = LiftTestPhase.NO_SENSOR)
            return
        }

        val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (am == null || am.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
            _testStatus.value = LiftTestStatus(phase = LiftTestPhase.SILENT_MODE)
            return
        }

        val currentVol = am.getStreamVolume(AudioManager.STREAM_RING)
        val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_RING)
        val targetVol = (currentVol * (targetVolume / 100f)).roundToInt().coerceIn(0, currentVol)

        sensitivitySetting = sensitivity
        targetVolumePercent = targetVolume
        appContext = appCtx
        sensorManager = sm
        accelerometer = accel
        proximitySensor = null
        proximitySensorRange = 0f

        resetDetectionState()
        originalRingVolume = currentVol
        originalRingerMode = am.ringerMode
        reducedRingVolume = currentVol
        isTestMode = true
        isRunning = true

        _testStatus.value = LiftTestStatus(
            phase = LiftTestPhase.LISTENING,
            currentVolume = currentVol,
            targetVolume = targetVol,
            maxVolume = maxVol,
            originalVolume = currentVol
        )

        startTestRingtone(appCtx)
        sm.registerListener(this, accel, SensorManager.SENSOR_DELAY_NORMAL)
    }

    /** Stops an active in-settings test, drains ringtone audio first, and restores volume. */
    @Synchronized
    fun stopTest(context: Context? = null) {
        if (!isTestMode && _testStatus.value.phase == LiftTestPhase.IDLE) return
        stopTestInternal(restoreImmediately = false, overrideContext = context)
    }

    private fun stopTestInternal(restoreImmediately: Boolean, overrideContext: Context? = null) {
        val ctx = (overrideContext ?: appContext)?.applicationContext
        cancelFade()
        cancelTestAutoFinish()
        unregisterSensors()
        stopTestRingtone()

        val origVol = originalRingVolume
        val origMode = originalRingerMode
        val reducedVol = reducedRingVolume

        isRunning = false
        isTestMode = false
        resetDetectionState()
        appContext = null
        _testStatus.value = LiftTestStatus(phase = LiftTestPhase.IDLE)

        if (ctx != null && origVol != null && reducedVol != null) {
            if (restoreImmediately) {
                applyVolumeRestore(ctx, origVol, origMode, reducedVol)
            } else {
                mainHandler.postDelayed({
                    applyVolumeRestore(ctx, origVol, origMode, reducedVol)
                }, TEST_AUDIO_DRAIN_MS)
            }
        }
    }

    private fun startTestRingtone(ctx: Context) {
        stopTestRingtone()
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: return
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(ctx, uri)
                isLooping = true
                prepare()
                start()
            }
            testMediaPlayer = mp
        } catch (_: Exception) {
            testMediaPlayer = null
        }
    }

    private fun stopTestRingtone() {
        try {
            testMediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        } catch (_: Exception) {}
        testMediaPlayer = null
    }

    private fun cancelFade() {
        fadeRunnable?.let { mainHandler.removeCallbacks(it) }
        fadeRunnable = null
    }

    private fun cancelPendingRestore() {
        pendingRestoreRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingRestoreRunnable = null
        pendingRestoreOrigVolume = null
        pendingRestoreOrigMode = null
        pendingRestoreReducedVolume = null
        pendingRestoreStartedAtMs = 0L
    }

    private fun cancelTestAutoFinish() {
        testAutoFinishRunnable?.let { mainHandler.removeCallbacks(it) }
        testAutoFinishRunnable = null
    }

    private fun flushPendingRestore(ctx: Context) {
        val orig = pendingRestoreOrigVolume
        val mode = pendingRestoreOrigMode
        val reduced = pendingRestoreReducedVolume
        cancelPendingRestore()
        if (orig != null && reduced != null) {
            applyVolumeRestore(ctx, orig, mode, reduced)
        }
    }

    private fun resetDetectionState() {
        hasReducedVolume = false
        originalRingVolume = null
        originalRingerMode = null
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

                val (gravityThreshold, linearThreshold, requiredImpulses) = computeThresholds(sensitivitySetting)

                val totalMag = sqrt(x * x + y * y + z * z)
                val linearDiff = abs(totalMag - SensorManager.GRAVITY_EARTH)
                if (linearDiff > linearThreshold) {
                    consecutiveMotionImpulses++
                } else {
                    consecutiveMotionImpulses = 0
                }

                val movementDetected = anchorDist > gravityThreshold || consecutiveMotionImpulses >= requiredImpulses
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

    /** Maps unbounded sensitivity values to accelerometer thresholds (50 = default baseline). */
    private fun computeThresholds(sensitivity: Float): Triple<Float, Float, Int> {
        val multiplier = when {
            sensitivity < 0f -> 3.5f + abs(sensitivity) * 0.1f
            sensitivity <= 50f -> 3.5f - (sensitivity / 50f) * 2.5f
            sensitivity <= 100f -> 1.0f - ((sensitivity - 50f) / 50f) * 0.80f
            else -> (0.20f * (100f / sensitivity)).coerceAtLeast(0.02f)
        }
        val gravityThreshold = BASE_GRAVITY_SHIFT_THRESHOLD * multiplier
        val linearThreshold = BASE_LINEAR_ACCEL_THRESHOLD * multiplier
        val requiredImpulses = if (sensitivity >= 75f) 1 else 2
        return Triple(gravityThreshold, linearThreshold, requiredImpulses)
    }

    @Synchronized
    private fun triggerVolumeReduction() {
        if (!isRunning || hasReducedVolume) return
        val ctx = appContext ?: return
        hasReducedVolume = true
        unregisterSensors()

        try {
            val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            if (am.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                if (isTestMode) {
                    _testStatus.value = LiftTestStatus(phase = LiftTestPhase.SILENT_MODE)
                }
                return
            }
            val currentVol = am.getStreamVolume(AudioManager.STREAM_RING)
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_RING)
            if (currentVol <= 0) {
                if (isTestMode) {
                    completeTestSoon(ctx)
                }
                return
            }

            val baselineVol = originalRingVolume ?: currentVol
            val targetVol = (baselineVol * (targetVolumePercent / 100f)).roundToInt().coerceIn(0, currentVol)
            if (targetVol >= currentVol) {
                if (isTestMode) {
                    _testStatus.value = LiftTestStatus(
                        phase = LiftTestPhase.COMPLETED,
                        currentVolume = currentVol,
                        targetVolume = targetVol,
                        maxVolume = maxVol,
                        originalVolume = baselineVol
                    )
                    completeTestSoon(ctx)
                }
                return
            }

            if (originalRingVolume == null) originalRingVolume = currentVol
            if (originalRingerMode == null) originalRingerMode = am.ringerMode
            reducedRingVolume = currentVol

            if (isTestMode) {
                _testStatus.value = LiftTestStatus(
                    phase = LiftTestPhase.REDUCING,
                    currentVolume = currentVol,
                    targetVolume = targetVol,
                    maxVolume = maxVol,
                    originalVolume = baselineVol
                )
            }

            val totalSteps = currentVol - targetVol
            val stepDelayMs = (2000L / totalSteps).coerceIn(220L, 500L)
            scheduleNextVolumeStep(am, ctx, targetVol, maxVol, baselineVol, stepDelayMs, initialDelayMs = 150L)
        } catch (_: Exception) {}
    }

    private fun scheduleNextVolumeStep(
        am: AudioManager,
        ctx: Context,
        targetVol: Int,
        maxVol: Int,
        baselineVol: Int,
        stepDelayMs: Long,
        initialDelayMs: Long = stepDelayMs
    ) {
        cancelFade()
        val runnable = object : Runnable {
            override fun run() {
                synchronized(this@LiftToReduceVolumeManager) {
                    if (!isRunning) return
                    try {
                        val current = am.getStreamVolume(AudioManager.STREAM_RING)
                        val lastApplied = reducedRingVolume
                        // Stop if the user manually changed volume during the gradual fade.
                        if (lastApplied != null && current != lastApplied) {
                            if (isTestMode) completeTestSoon(ctx)
                            return
                        }
                        if (current <= targetVol) {
                            if (isTestMode) {
                                _testStatus.value = LiftTestStatus(
                                    phase = LiftTestPhase.COMPLETED,
                                    currentVolume = current,
                                    targetVolume = targetVol,
                                    maxVolume = maxVol,
                                    originalVolume = baselineVol
                                )
                                completeTestSoon(ctx)
                            }
                            return
                        }

                        val nextVol = (current - 1).coerceAtLeast(targetVol)
                        am.setStreamVolume(AudioManager.STREAM_RING, nextVol, 0)
                        val afterVol = am.getStreamVolume(AudioManager.STREAM_RING)
                        reducedRingVolume = afterVol

                        if (isTestMode) {
                            val reached = afterVol <= targetVol || afterVol >= current
                            _testStatus.value = LiftTestStatus(
                                phase = if (reached) LiftTestPhase.COMPLETED else LiftTestPhase.REDUCING,
                                currentVolume = afterVol,
                                targetVolume = targetVol,
                                maxVolume = maxVol,
                                originalVolume = baselineVol
                            )
                        }

                        if (afterVol > targetVol && afterVol < current) {
                            mainHandler.postDelayed(this, stepDelayMs)
                        } else if (isTestMode) {
                            completeTestSoon(ctx)
                        }
                    } catch (_: Exception) {}
                }
            }
        }
        fadeRunnable = runnable
        mainHandler.postDelayed(runnable, initialDelayMs)
    }

    private fun completeTestSoon(ctx: Context) {
        cancelTestAutoFinish()
        val runnable = Runnable {
            synchronized(this@LiftToReduceVolumeManager) {
                if (isTestMode) {
                    stopTestInternal(restoreImmediately = false, overrideContext = ctx)
                }
            }
        }
        testAutoFinishRunnable = runnable
        mainHandler.postDelayed(runnable, 1600L)
    }

    private fun scheduleDelayedRestore(context: Context?) {
        val ctx = context ?: return
        val orig = originalRingVolume ?: return
        val reduced = reducedRingVolume ?: return
        val origMode = originalRingerMode

        cancelPendingRestore()
        pendingRestoreOrigVolume = orig
        pendingRestoreOrigMode = origMode
        pendingRestoreReducedVolume = reduced
        pendingRestoreStartedAtMs = System.currentTimeMillis()

        val runnable = object : Runnable {
            override fun run() {
                synchronized(this@LiftToReduceVolumeManager) {
                    if (isRunning && !isTestMode) return
                    val savedOrig = pendingRestoreOrigVolume ?: return
                    val savedReduced = pendingRestoreReducedVolume ?: return
                    val savedMode = pendingRestoreOrigMode
                    val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                    val elapsed = System.currentTimeMillis() - pendingRestoreStartedAtMs
                    // Wait until Telecom leaves MODE_RINGTONE (or max wait expires) so the
                    // ringtone tail never blasts at full volume right as a call is declined.
                    if (am != null && am.mode == AudioManager.MODE_RINGTONE && elapsed < RESTORE_MAX_WAIT_MS) {
                        mainHandler.postDelayed(this, RESTORE_POLL_INTERVAL_MS)
                        return
                    }
                    cancelPendingRestore()
                    applyVolumeRestore(ctx, savedOrig, savedMode, savedReduced)
                }
            }
        }
        pendingRestoreRunnable = runnable
        mainHandler.postDelayed(runnable, RESTORE_AFTER_CALL_DELAY_MS)
    }

    private fun applyVolumeRestore(
        ctx: Context,
        orig: Int,
        origMode: Int?,
        reduced: Int
    ) {
        try {
            val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            if (am.getStreamVolume(AudioManager.STREAM_RING) == reduced) {
                if (origMode != null && am.ringerMode != origMode) {
                    try {
                        am.ringerMode = origMode
                    } catch (_: Exception) {}
                }
                if (am.ringerMode == AudioManager.RINGER_MODE_NORMAL) {
                    am.setStreamVolume(AudioManager.STREAM_RING, orig, 0)
                }
            }
        } catch (_: Exception) {}
    }
}
