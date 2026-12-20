package com.coolappstore.everdialer.by.svhp.feature

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.coolappstore.everdialer.by.svhp.modal.data.RecordingItem

object AppFeatures {
    val isCallRecorderAvailable: Boolean = false
    val isNetworkSwitchAvailable: Boolean = true
    val isVolumeDndAvailable: Boolean = true
    val isUpdaterAvailable: Boolean = false
    val showAndroid14WelcomeDialog: Boolean = true
    val installedBuildName: String = "Fdroid"
    val isFdroidOrPlay: Boolean = true
    val isDonationAvailable: Boolean = true
    val isPlayStore: Boolean = false

    private val unlockedFlow = kotlinx.coroutines.flow.MutableStateFlow(true)
    private val purchasedFlow = kotlinx.coroutines.flow.MutableStateFlow(false)
    fun observeProUnlocked(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> = unlockedFlow
    fun observeProPurchased(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> = purchasedFlow
    fun isProUnlocked(context: Context): Boolean = true

    fun init(application: Application) {
        try {
            com.supernova.networkswitch.presentation.ui.components.NetworkSwitchBridge.translator = { key ->
                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(key)
            }
        } catch (_: Throwable) {}
    }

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

    suspend fun checkPlayInAppUpdateAvailable(context: Context): Int? = null

    fun startPlayInAppUpdate(
        activity: android.app.Activity,
        launcher: androidx.activity.result.ActivityResultLauncher<androidx.activity.result.IntentSenderRequest>,
        onFallbackOpenStore: () -> Unit
    ) {
        onFallbackOpenStore()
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
    ) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val appContext = context.applicationContext
        val lang = com.coolappstore.everdialer.by.svhp.controller.util.LocalAppLanguage.current
        val cornerRadius = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current
        androidx.compose.runtime.LaunchedEffect(appContext) {
            com.supernova.networkswitch.di.NetworkSwitchGraph.init(appContext)
            com.supernova.networkswitch.service.AutomationServiceController.sync(appContext)
        }
        val factory = remember(appContext) {
            object : androidx.lifecycle.ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    com.supernova.networkswitch.di.NetworkSwitchGraph.init(appContext)
                    return com.supernova.networkswitch.presentation.viewmodel.MainViewModel(
                        com.supernova.networkswitch.di.NetworkSwitchGraph.checkCompatibilityUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.requestShizukuPermissionUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.getCurrentNetworkModeUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.toggleNetworkModeUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.updateControlMethodUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.getToggleModeConfigUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.updateToggleModeConfigUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.preferencesRepository
                    ) as T
                }
            }
        }
        val vm: com.supernova.networkswitch.presentation.viewmodel.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
        androidx.compose.runtime.DisposableEffect(vm) {
            com.supernova.networkswitch.data.source.ShizukuNetworkControlDataSource.onPermissionResult = {
                vm.refreshAllData()
            }
            onDispose {
                com.supernova.networkswitch.data.source.ShizukuNetworkControlDataSource.onPermissionResult = null
            }
        }
        androidx.compose.runtime.CompositionLocalProvider(
            com.supernova.networkswitch.presentation.ui.components.LocalNetworkSwitchCornerRadius provides cornerRadius,
            com.supernova.networkswitch.presentation.ui.components.LocalNetworkSwitchTranslator provides { key ->
                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get(key, lang)
            }
        ) {
            com.supernova.networkswitch.presentation.ui.activity.NetworkSwitchMainContent(
                viewModel = vm,
                sectionWrapper = sectionWrapper,
                onOpenAppPicker = onOpenAppPicker
            )
        }
    }

    @Composable
    fun NetworkSwitchAppPickerHost(
        topPadding: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp(0f),
        bottomPadding: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp(0f)
    ) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val appContext = context.applicationContext
        val lang = com.coolappstore.everdialer.by.svhp.controller.util.LocalAppLanguage.current
        val cornerRadius = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current
        val factory = remember(appContext) {
            object : androidx.lifecycle.ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    com.supernova.networkswitch.di.NetworkSwitchGraph.init(appContext)
                    return com.supernova.networkswitch.presentation.viewmodel.MainViewModel(
                        com.supernova.networkswitch.di.NetworkSwitchGraph.checkCompatibilityUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.requestShizukuPermissionUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.getCurrentNetworkModeUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.toggleNetworkModeUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.updateControlMethodUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.getToggleModeConfigUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.updateToggleModeConfigUseCase,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.preferencesRepository
                    ) as T
                }
            }
        }
        val vm: com.supernova.networkswitch.presentation.viewmodel.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
        androidx.compose.runtime.CompositionLocalProvider(
            com.supernova.networkswitch.presentation.ui.components.LocalNetworkSwitchCornerRadius provides cornerRadius,
            com.supernova.networkswitch.presentation.ui.components.LocalNetworkSwitchTranslator provides { key ->
                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get(key, lang)
            }
        ) {
            com.supernova.networkswitch.presentation.ui.activity.NetworkSwitchAppPickerContent(
                viewModel = vm,
                topPadding = topPadding,
                bottomPadding = bottomPadding
            )
        }
    }

    @Composable
    fun NetworkSwitchSettingsHost(
        sectionWrapper: @Composable (delayMs: Long, content: @Composable () -> Unit) -> Unit
    ) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val appContext = context.applicationContext
        val lang = com.coolappstore.everdialer.by.svhp.controller.util.LocalAppLanguage.current
        val cornerRadius = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current
        val factory = remember(appContext) {
            object : androidx.lifecycle.ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    com.supernova.networkswitch.di.NetworkSwitchGraph.init(appContext)
                    return com.supernova.networkswitch.presentation.viewmodel.SettingsViewModel(
                        com.supernova.networkswitch.di.NetworkSwitchGraph.preferencesRepository,
                        com.supernova.networkswitch.di.NetworkSwitchGraph.networkControlRepository
                    ) as T
                }
            }
        }
        val vm: com.supernova.networkswitch.presentation.viewmodel.SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
        androidx.compose.runtime.DisposableEffect(vm) {
            com.supernova.networkswitch.data.source.ShizukuNetworkControlDataSource.onPermissionResult = {
                vm.refreshCompatibility()
            }
            onDispose {
                com.supernova.networkswitch.data.source.ShizukuNetworkControlDataSource.onPermissionResult = null
            }
        }
        androidx.compose.runtime.CompositionLocalProvider(
            com.supernova.networkswitch.presentation.ui.components.LocalNetworkSwitchCornerRadius provides cornerRadius,
            com.supernova.networkswitch.presentation.ui.components.LocalNetworkSwitchTranslator provides { key ->
                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get(key, lang)
            }
        ) {
            com.supernova.networkswitch.presentation.ui.activity.NetworkSwitchSettingsContent(
                viewModel = vm,
                sectionWrapper = sectionWrapper
            )
        }
    }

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
    ) {}

    @Composable
    fun UnlockFeaturesDetailsScreenHost(
        navigator: com.ramcosta.composedestinations.navigation.DestinationsNavigator
    ) {}
}
