package com.coolappstore.everdialer.by.svhp.feature

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.MediaRecorder
import android.os.Build
import android.os.Environment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.modiprincekr.thedialer.modal.data.RecordingItem
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AppFeatures {
    val isCallRecorderAvailable: Boolean = false
    val isNetworkSwitchAvailable: Boolean = true
    val isVolumeDndAvailable: Boolean = true
    val isUpdaterAvailable: Boolean = false

    fun init(application: Application) {}

    fun onCallAnswered(context: Context) {}

    fun updateMultiCall(context: Context, number2: String, isMerged: Boolean) {}

    fun toggleManualRecording(context: Context, isCurrentlyRecording: Boolean = false) {}

    private var fallbackRecorder: MediaRecorder? = null
    private var fallbackFile: File? = null
    private val _recordingFlow = kotlinx.coroutines.flow.MutableStateFlow(false)

    fun startVoiceRecording(context: Context, callerName: String = "WhatsApp Call") {
        if (_recordingFlow.value) return
        try {
            val outputDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_RECORDINGS),
                "CallRecordings"
            ).apply { if (!exists()) mkdirs() }
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val cleanName = callerName.replace(Regex("[^a-zA-Z0-9_]"), "_").take(20)
            val audioFile = File(outputDir, "WA_${cleanName}_$timeStamp.m4a")
            fallbackFile = audioFile

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioEncodingBitRate(128000)
            recorder.setAudioSamplingRate(44100)
            recorder.setOutputFile(audioFile.absolutePath)
            recorder.prepare()
            recorder.start()
            fallbackRecorder = recorder
            _recordingFlow.value = true
        } catch (e: Exception) {
            fallbackRecorder?.release()
            fallbackRecorder = null
            _recordingFlow.value = false
        }
    }

    fun stopVoiceRecording(context: Context) {
        try {
            fallbackRecorder?.stop()
        } catch (_: Exception) {}
        try {
            fallbackRecorder?.reset()
            fallbackRecorder?.release()
        } catch (_: Exception) {}
        fallbackRecorder = null
        _recordingFlow.value = false
    }

    fun isCurrentlyRecordingFlow(): kotlinx.coroutines.flow.StateFlow<Boolean> = _recordingFlow

    fun openRecorderMainActivity(context: Context) {}

    fun syncCallRecordingComponentGuard(context: Context) {}

    fun isRecordingNotificationsEnabled(context: Context): Boolean = false
    fun setRecordingNotificationsEnabled(context: Context, enabled: Boolean) {}
    fun isPostRecordingNotificationEnabled(context: Context): Boolean = false
    fun setPostRecordingNotificationEnabled(context: Context, enabled: Boolean) {}
    fun isShowToastsEnabled(context: Context): Boolean = false
    fun setShowToastsEnabled(context: Context, enabled: Boolean) {}

    fun openNetworkSwitch(context: Context) {
        try {
            context.startActivity(Intent(context, com.supernova.networkswitch.presentation.ui.activity.MainActivity::class.java))
        } catch (_: Throwable) {}
    }

    fun reloadNetworkSwitchStores(context: Context) {
        try {
            com.supernova.networkswitch.util.MasterSwitchStore.reload(context)
            com.supernova.networkswitch.util.AutomationSwitchStore.reload(context)
        } catch (_: Throwable) {}
    }

    fun updateNetworkSwitchNotification(context: Context) {
        try {
            com.supernova.networkswitch.service.AutomationService.updateNotification(context)
        } catch (_: Throwable) {}
    }

    fun isNetworkSwitchNotificationsEnabled(context: Context): Boolean =
        com.supernova.networkswitch.util.AutomationSwitchStore.areNotificationsEnabled(context)

    fun setNetworkSwitchNotificationsEnabled(context: Context, enabled: Boolean) {
        try {
            com.supernova.networkswitch.util.AutomationSwitchStore.setNotificationsEnabled(context, enabled)
            com.supernova.networkswitch.service.AutomationService.updateNotification(context)
        } catch (_: Throwable) {}
    }

    fun checkUpdatesAndNotify(context: Context) {}

    fun scheduleUpdateCheck(context: Context) {}

    fun cancelUpdateCheck(context: Context) {}

    fun getPrivateStorageDir(context: Context): java.io.File {
        val dir = java.io.File(context.filesDir, "recordings")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getPrivateStorageAuthority(context: Context): String = "${context.packageName}.provider"

    fun getRecordingFolderUri(context: Context): android.net.Uri? = null

    fun ensurePrivateStorageMode(context: Context) {}

    @Composable
    fun rememberRecordings(): State<List<RecordingItem>> {
        return remember { mutableStateOf(emptyList()) }
    }
}
