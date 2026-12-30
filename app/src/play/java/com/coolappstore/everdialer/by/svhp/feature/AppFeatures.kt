package com.coolappstore.everdialer.by.svhp.feature

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.coolappstore.everdialer.by.svhp.controller.util.UpdateNotificationManager
import com.coolappstore.everdialer.by.svhp.modal.data.RecordingItem

object AppFeatures {
    val isCallRecorderAvailable: Boolean = false
    val isNetworkSwitchAvailable: Boolean = false
    val isGhostModeAvailable: Boolean = false
    val isVolumeDndAvailable: Boolean = false
    val isUpdaterAvailable: Boolean = true
    val showAndroid14WelcomeDialog: Boolean = false
    val installedBuildName: String = "Play"
    val isFdroidOrPlay: Boolean = true
    val isDonationAvailable: Boolean = false
    val isPlayStore: Boolean = true

    fun init(application: Application) {
        try {
            com.coolappstore.everdialer.by.svhp.billing.PlayProManager.init(application)
        } catch (_: Throwable) {}
    }

    fun observeProUnlocked(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> =
        com.coolappstore.everdialer.by.svhp.billing.PlayProManager.observeProUnlocked(context)

    fun observeProPurchased(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> =
        com.coolappstore.everdialer.by.svhp.billing.PlayProManager.observePurchasedPro(context)

    fun isProUnlocked(context: Context): Boolean =
        com.coolappstore.everdialer.by.svhp.billing.PlayProManager.isProUnlocked(context)

    fun onCallAnswered(context: Context) {}

    fun onAllCallsEnded(context: Context) {}

    fun updateMultiCall(context: Context, number2: String, isMerged: Boolean) {}

    fun isRecordingActive(): Boolean = false
    fun observeRecordingActive(): kotlinx.coroutines.flow.Flow<Boolean> = kotlinx.coroutines.flow.flowOf(false)
    fun toggleManualRecording(
        context: Context,
        isCurrentlyRecording: Boolean = false,
        phoneNumber: String = "",
        callerName: String? = null,
        isIncoming: Boolean = false
    ) {}

    fun openRecorderMainActivity(context: Context) {}

    fun syncCallRecordingComponentGuard(context: Context) {}

    fun isRecordingNotificationsEnabled(context: Context): Boolean = false
    fun setRecordingNotificationsEnabled(context: Context, enabled: Boolean) {}
    fun isPostRecordingNotificationEnabled(context: Context): Boolean = false
    fun setPostRecordingNotificationEnabled(context: Context, enabled: Boolean) {}
    fun isShowToastsEnabled(context: Context): Boolean = false
    fun setShowToastsEnabled(context: Context, enabled: Boolean) {}

    fun openNetworkSwitch(context: Context) {}

    fun reloadNetworkSwitchStores(context: Context) {}

    fun updateNetworkSwitchNotification(context: Context) {}

    fun isNetworkSwitchNotificationsEnabled(context: Context): Boolean = false
    fun setNetworkSwitchNotificationsEnabled(context: Context, enabled: Boolean) {}

    fun isGhostModeStatusNotificationEnabled(context: Context): Boolean = false
    fun setGhostModeStatusNotificationEnabled(context: Context, enabled: Boolean) {}

    fun checkUpdatesAndNotify(context: Context) {
        try {
            UpdateNotificationManager.checkUpdatesAndNotify(context)
        } catch (_: Throwable) {}
    }

    fun scheduleUpdateCheck(context: Context) {
        try {
            UpdateNotificationManager.scheduleUpdateCheck(context)
        } catch (_: Throwable) {}
    }

    fun cancelUpdateCheck(context: Context) {
        try {
            UpdateNotificationManager.cancelUpdateCheck(context)
        } catch (_: Throwable) {}
    }

    suspend fun checkPlayInAppUpdateAvailable(context: Context): Int? =
        kotlinx.coroutines.suspendCancellableCoroutine { cont ->
            try {
                val manager = com.google.android.play.core.appupdate.AppUpdateManagerFactory.create(context.applicationContext)
                manager.appUpdateInfo
                    .addOnSuccessListener { info ->
                        val available = info.updateAvailability() ==
                            com.google.android.play.core.install.model.UpdateAvailability.UPDATE_AVAILABLE
                        if (cont.isActive) {
                            cont.resumeWith(Result.success(if (available) info.availableVersionCode() else null))
                        }
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resumeWith(Result.success(null))
                    }
            } catch (_: Throwable) {
                if (cont.isActive) cont.resumeWith(Result.success(null))
            }
        }

    fun startPlayInAppUpdate(
        activity: android.app.Activity,
        launcher: androidx.activity.result.ActivityResultLauncher<androidx.activity.result.IntentSenderRequest>,
        onFallbackOpenStore: () -> Unit
    ) {
        try {
            val manager = com.google.android.play.core.appupdate.AppUpdateManagerFactory.create(activity.applicationContext)
            manager.appUpdateInfo
                .addOnSuccessListener { info ->
                    val isAvailable = info.updateAvailability() ==
                        com.google.android.play.core.install.model.UpdateAvailability.UPDATE_AVAILABLE ||
                        info.updateAvailability() ==
                        com.google.android.play.core.install.model.UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                    val updateType = when {
                        info.isUpdateTypeAllowed(com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE) ->
                            com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE
                        info.isUpdateTypeAllowed(com.google.android.play.core.install.model.AppUpdateType.FLEXIBLE) ->
                            com.google.android.play.core.install.model.AppUpdateType.FLEXIBLE
                        else -> null
                    }
                    if (isAvailable && updateType != null) {
                        val started = try {
                            manager.startUpdateFlowForResult(
                                info,
                                launcher,
                                com.google.android.play.core.appupdate.AppUpdateOptions.newBuilder(updateType).build()
                            )
                        } catch (_: Throwable) {
                            false
                        }
                        if (!started) {
                            onFallbackOpenStore()
                        }
                    } else {
                        onFallbackOpenStore()
                    }
                }
                .addOnFailureListener {
                    onFallbackOpenStore()
                }
        } catch (_: Throwable) {
            onFallbackOpenStore()
        }
    }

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

    @Composable
    fun NetworkSwitchHost(
        sectionWrapper: @Composable (delayMs: Long, content: @Composable () -> Unit) -> Unit,
        onOpenAppPicker: (() -> Unit)? = null
    ) {}

    @Composable
    fun NetworkSwitchAppPickerHost(
        topPadding: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp(0f),
        bottomPadding: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp(0f)
    ) {}

    @Composable
    fun NetworkSwitchSettingsHost(
        sectionWrapper: @Composable (delayMs: Long, content: @Composable () -> Unit) -> Unit
    ) {}

    data class VoipCallLogHint(
        val timestamp: Long,
        val callerName: String?,
        val phoneNumber: String?,
        val appName: String?,
        val packageName: String? = null,
        val direction: String = "out"
    )

    fun loadVoipCallLogHints(context: Context): List<VoipCallLogHint> = emptyList()

    @Composable
    fun UnlockFeaturesScreenHost(
        navigator: com.ramcosta.composedestinations.navigation.DestinationsNavigator,
        onOpenWhatItUnlocks: () -> Unit
    ) {
        com.coolappstore.everdialer.by.svhp.view.screen.settings.UnlockFeaturesPlayScreen(
            navigator = navigator,
            onOpenWhatItUnlocks = onOpenWhatItUnlocks
        )
    }

    @Composable
    fun UnlockFeaturesDetailsScreenHost(
        navigator: com.ramcosta.composedestinations.navigation.DestinationsNavigator
    ) {
        com.coolappstore.everdialer.by.svhp.view.screen.settings.WhatItUnlocksPlayScreen(
            navigator = navigator
        )
    }

    @Composable
    fun GhostModeHubHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp,
        onOpenPresets: () -> Unit,
        onOpenSchedules: () -> Unit,
        onOpenSettings: () -> Unit,
        onOpenDiagnostics: () -> Unit,
        onOpenLog: () -> Unit,
        onOpenStats: () -> Unit,
        showMainButton: Boolean? = null,
        onToggleMainButton: ((Boolean) -> Unit)? = null,
        longPressAction: String? = null,
        onSelectLongPressAction: ((String) -> Unit)? = null
    ) {}

    @Composable
    fun GhostModePresetsHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp,
        onOpenLog: () -> Unit
    ) {}

    @Composable
    fun GhostModeSchedulesHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp,
        addTrigger: Int
    ) {}

    @Composable
    fun GhostModeSettingsHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp,
        onOpenSchedules: () -> Unit,
        onOpenDiagnostics: () -> Unit,
        onOpenLog: () -> Unit,
        onOpenStats: () -> Unit,
        onOpenAbout: () -> Unit
    ) {}

    @Composable
    fun GhostModeDiagnosticsHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp,
        onOpenLog: () -> Unit
    ) {}

    @Composable
    fun GhostModeLogHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp
    ) {}

    @Composable
    fun GhostModeLogActions(
        onCopy: (String) -> Unit
    ): Pair<Boolean, Pair<() -> Unit, () -> Unit>> = false to ({} to {})

    @Composable
    fun GhostModeStatsHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp
    ) {}

    private val ghostModeFalseFlow = kotlinx.coroutines.flow.MutableStateFlow(false)

    fun observeGhostModeOn(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> = ghostModeFalseFlow

    fun observeGhostModeBusy(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> = ghostModeFalseFlow

    fun getGhostModeSimLabel(context: Context): String = ""

    fun toggleGhostMode(context: Context) {}

    @Composable
    fun GhostModeIcon(
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        tint: androidx.compose.ui.graphics.Color
    ) {}

    @Composable
    fun GhostModeSimPickerSheetHost(onDismiss: () -> Unit) {}
}
