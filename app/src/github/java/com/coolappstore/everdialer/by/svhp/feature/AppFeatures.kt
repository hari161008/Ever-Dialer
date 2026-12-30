package com.coolappstore.everdialer.by.svhp.feature

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.coolappstore.evercallrecorder.by.svhp.data.AppPreferences
import com.coolappstore.evercallrecorder.by.svhp.data.call.CallDirection
import com.coolappstore.evercallrecorder.by.svhp.data.call.EnrichedCallData
import com.coolappstore.evercallrecorder.by.svhp.onboarding.OnboardingSession
import com.coolappstore.evercallrecorder.by.svhp.services.call.CallRecordingComponentGuard
import com.coolappstore.evercallrecorder.by.svhp.services.call.CallSessionManager
import com.coolappstore.evercallrecorder.by.svhp.services.recording.RecordingForegroundService
import com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.HomeViewModel
import com.coolappstore.evercallrecorder.by.svhp.utils.AppLogger
import com.coolappstore.evercallrecorder.by.svhp.utils.PhoneNumberManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.coolappstore.everdialer.by.svhp.controller.util.UpdateNotificationManager
import com.coolappstore.everdialer.by.svhp.modal.data.RecordingItem

object AppFeatures {
    val isCallRecorderAvailable: Boolean = true
    val isNetworkSwitchAvailable: Boolean = true
    val isGhostModeAvailable: Boolean = true
    val isVolumeDndAvailable: Boolean = true
    val isUpdaterAvailable: Boolean = true
    val showAndroid14WelcomeDialog: Boolean = true
    val installedBuildName: String = "GitHub"
    val isFdroidOrPlay: Boolean = false
    val isDonationAvailable: Boolean = true
    val isPlayStore: Boolean = false

    private val unlockedFlow = kotlinx.coroutines.flow.MutableStateFlow(true)
    private val purchasedFlow = kotlinx.coroutines.flow.MutableStateFlow(false)
    fun observeProUnlocked(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> = unlockedFlow
    fun observeProPurchased(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> = purchasedFlow
    fun isProUnlocked(context: Context): Boolean = true

    fun init(application: Application) {
        try {
            AppLogger.init(application.applicationContext)
            OnboardingSession.skipped = false
            CallRecordingComponentGuard.sync(application.applicationContext)
            com.supernova.networkswitch.presentation.ui.components.NetworkSwitchBridge.translator = { key ->
                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(key)
            }
            com.ghostmode.app.GhostModeGraph.init(application.applicationContext)
        } catch (_: Throwable) {}
    }

    fun onCallAnswered(context: Context) {
        try {
            CallSessionManager.getInstance(context).notifyCallAnsweredInDialer()
        } catch (_: Throwable) {}
    }

    fun onAllCallsEnded(context: Context) {
        try {
            CallSessionManager.getInstance(context).notifyAllCallsEndedInDialer()
        } catch (_: Throwable) {}
    }

    fun updateMultiCall(context: Context, number2: String, isMerged: Boolean) {
        try {
            CallSessionManager.getInstance(context).updateMultiCall(number2, isMerged)
        } catch (_: Throwable) {}
    }

    fun isRecordingActive(): Boolean = try {
        RecordingForegroundService.globalServiceState.value.isRecordingActive
    } catch (_: Throwable) {
        false
    }

    fun observeRecordingActive(): Flow<Boolean> = try {
        RecordingForegroundService.globalServiceState.map { it.isRecordingActive }
    } catch (_: Throwable) {
        kotlinx.coroutines.flow.flowOf(false)
    }

    fun toggleManualRecording(
        context: Context,
        isCurrentlyRecording: Boolean = false,
        phoneNumber: String = "",
        callerName: String? = null,
        isIncoming: Boolean = false
    ) {
        try {
            val actuallyRecording = isRecordingActive() || isCurrentlyRecording
            val action = if (actuallyRecording) {
                RecordingForegroundService.ACTION_STOP_RECORDING
            } else {
                RecordingForegroundService.ACTION_MANUAL_START
            }
            val intent = Intent(context, RecordingForegroundService::class.java).setAction(action)
            if (!actuallyRecording) {
                val meta = EnrichedCallData(
                    normalisedPhoneNumber = PhoneNumberManager.normalisePhoneNumber(phoneNumber),
                    direction = if (isIncoming) CallDirection.INCOMING else CallDirection.OUTGOING,
                    callerName = callerName,
                    simSlotIndex = android.telephony.SubscriptionManager.INVALID_SIM_SLOT_INDEX
                )
                intent.putExtra(EnrichedCallData.EXTRA_METADATA, meta)
                try {
                    androidx.core.content.ContextCompat.startForegroundService(context, intent)
                } catch (_: Throwable) {
                    context.startService(intent)
                }
            } else {
                context.startService(intent)
            }
        } catch (_: Throwable) {}
    }

    fun openRecorderMainActivity(context: Context) {
        try {
            context.startActivity(Intent(context, com.coolappstore.evercallrecorder.by.svhp.MainActivity::class.java))
        } catch (_: Throwable) {}
    }

    fun syncCallRecordingComponentGuard(context: Context) {
        try {
            CallRecordingComponentGuard.sync(context)
        } catch (_: Throwable) {}
    }

    // Recorder notifications preferences
    fun isRecordingNotificationsEnabled(context: Context): Boolean = AppPreferences(context).isRecordingNotificationsEnabled()
    fun setRecordingNotificationsEnabled(context: Context, enabled: Boolean) = AppPreferences(context).setRecordingNotificationsEnabled(enabled)
    fun isPostRecordingNotificationEnabled(context: Context): Boolean = AppPreferences(context).isPostRecordingFileActionsNotificationEnabled()
    fun setPostRecordingNotificationEnabled(context: Context, enabled: Boolean) = AppPreferences(context).setPostRecordingFileActionsNotificationEnabled(enabled)
    fun isShowToastsEnabled(context: Context): Boolean = AppPreferences(context).isShowToastsEnabled()
    fun setShowToastsEnabled(context: Context, enabled: Boolean) = AppPreferences(context).setShowToastsEnabled(enabled)

    // Network switcher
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

    fun isNetworkSwitchNotificationsEnabled(context: Context): Boolean = com.supernova.networkswitch.util.AutomationSwitchStore.areNotificationsEnabled(context)
    fun setNetworkSwitchNotificationsEnabled(context: Context, enabled: Boolean) {
        try {
            com.supernova.networkswitch.util.AutomationSwitchStore.setNotificationsEnabled(context, enabled)
            com.supernova.networkswitch.service.AutomationService.updateNotification(context)
        } catch (_: Throwable) {}
    }

    fun isGhostModeStatusNotificationEnabled(context: Context): Boolean =
        com.ghostmode.app.GhostModeGraph.get(context).state.notificationEnabled.value

    fun setGhostModeStatusNotificationEnabled(context: Context, enabled: Boolean) {
        try {
            com.ghostmode.app.GhostModeGraph.get(context).state.setNotificationEnabled(enabled)
        } catch (_: Throwable) {}
    }

    // Updater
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

    suspend fun checkPlayInAppUpdateAvailable(context: Context): Int? = null

    fun startPlayInAppUpdate(
        activity: android.app.Activity,
        launcher: androidx.activity.result.ActivityResultLauncher<androidx.activity.result.IntentSenderRequest>,
        onFallbackOpenStore: () -> Unit
    ) {
        onFallbackOpenStore()
    }

    fun getPrivateStorageDir(context: Context): java.io.File =
        com.coolappstore.evercallrecorder.by.svhp.system.storage.SafHelper.getPrivateStorageDir(context)

    fun getPrivateStorageAuthority(context: Context): String =
        com.coolappstore.evercallrecorder.by.svhp.system.storage.SafHelper.getPrivateStorageAuthority(context)

    fun getRecordingFolderUri(context: Context): android.net.Uri? =
        AppPreferences(context).getRecordingFolderUri()

    fun ensurePrivateStorageMode(context: Context) {
        try {
            val prefs = AppPreferences(context)
            if (prefs.getStorageMode() == null) {
                prefs.setStorageMode(AppPreferences.StorageMode.PRIVATE)
            }
        } catch (_: Throwable) {}
    }

    @Composable
    fun rememberRecordings(): State<List<RecordingItem>> {
        val vm: HomeViewModel = viewModel()
        val rawState = vm.allRecordings.collectAsState()
        return androidx.compose.runtime.remember(rawState.value) {
            val list = rawState.value.map { item ->
                RecordingItem(
                    uri = item.uri,
                    displayName = item.displayName,
                    phoneNumber = item.phoneNumber,
                    contactName = item.contactName,
                    direction = item.direction,
                    date = item.date,
                    sizeBytes = item.sizeBytes,
                    durationMs = item.durationMs,
                    extension = item.extension,
                    isFavourite = item.isFavourite,
                    noteText = item.noteText,
                    contactId = item.contactId,
                    photoUri = item.photoUri,
                    secondPhoneNumber = item.secondPhoneNumber,
                    secondContactName = item.secondContactName,
                    secondPhotoUri = item.secondPhotoUri,
                    secondContactId = item.secondContactId,
                    isMultiCall = item.isMultiCall,
                    isMergedCall = item.isMergedCall
                )
            }
            androidx.compose.runtime.mutableStateOf(list)
        }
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
        val factory = androidx.compose.runtime.remember(appContext) {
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
        val vm: com.supernova.networkswitch.presentation.viewmodel.MainViewModel = viewModel(factory = factory)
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
        val factory = androidx.compose.runtime.remember(appContext) {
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
        val vm: com.supernova.networkswitch.presentation.viewmodel.MainViewModel = viewModel(factory = factory)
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
        val factory = androidx.compose.runtime.remember(appContext) {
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
        val vm: com.supernova.networkswitch.presentation.viewmodel.SettingsViewModel = viewModel(factory = factory)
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

    fun loadVoipCallLogHints(context: Context): List<VoipCallLogHint> {
        return try {
            com.coolappstore.evercallrecorder.by.svhp.services.call.RecordingMetadataStore
                .getVoipEvents(context)
                .map {
                    VoipCallLogHint(
                        timestamp = it.timestamp,
                        callerName = it.callerName,
                        phoneNumber = it.phoneNumber,
                        appName = it.appName,
                        packageName = it.packageName,
                        direction = it.direction
                    )
                }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    @Composable
    fun UnlockFeaturesScreenHost(
        navigator: com.ramcosta.composedestinations.navigation.DestinationsNavigator,
        onOpenWhatItUnlocks: () -> Unit
    ) {}

    @Composable
    fun UnlockFeaturesDetailsScreenHost(
        navigator: com.ramcosta.composedestinations.navigation.DestinationsNavigator
    ) {}

    @Composable
    private fun rememberGhostIconStyle(): com.ghostmode.app.ui.components.GhostIconStyle {
        val prefs = org.koin.compose.koinInject<com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager>()
        val settingsVer = prefs.settingsChanged.collectAsState().value
        val isDark = androidx.compose.material3.MaterialTheme.colorScheme.surface.let {
            it.red * 0.2126f + it.green * 0.7152f + it.blue * 0.0722f
        } < 0.5f
        val solidIcons = androidx.compose.runtime.remember(settingsVer) {
            prefs.getBoolean(com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager.KEY_SOLID_ICONS, false)
        }
        val solidIconsDynamic = androidx.compose.runtime.remember(settingsVer) {
            prefs.getBoolean(com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false)
        }
        val solidBright = androidx.compose.runtime.remember(settingsVer, isDark) {
            prefs.getSolidIconsStyle(isDark) == com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager.SOLID_ICONS_STYLE_BRIGHT
        }
        val iconShape = androidx.compose.runtime.remember(settingsVer) { prefs.getIconShape() }
        val iconSizeScale = androidx.compose.runtime.remember(settingsVer) { prefs.getIconSizeScale() }
        val iconBgShapeScale = androidx.compose.runtime.remember(settingsVer) { prefs.getIconBgShapeScale() }
        return androidx.compose.runtime.remember(
            solidIcons, solidIconsDynamic, solidBright, iconShape, iconSizeScale, iconBgShapeScale
        ) {
            com.ghostmode.app.ui.components.GhostIconStyle(
                solidIcons = solidIcons,
                solidIconsDynamic = solidIconsDynamic,
                solidBright = solidBright,
                iconSizeScale = iconSizeScale,
                iconBgShapeScale = iconBgShapeScale,
                shapeResolver = { key, defaultShape ->
                    val shapeKey = com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry.resolveShapeKey(iconShape, key)
                    com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry.resolveShape(
                        shapeKey, defaultShape, androidx.compose.ui.unit.Dp(0f)
                    )
                }
            )
        }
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
    ) {
        val vm: com.ghostmode.app.ui.MainViewModel = viewModel()
        val cornerRadius = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current
        com.ghostmode.app.ui.GhostModeHubHostContent(
            vm = vm,
            cornerRadius = cornerRadius,
            topPadding = topPadding,
            bottomPadding = bottomPadding,
            onOpenPresets = onOpenPresets,
            onOpenSchedules = onOpenSchedules,
            onOpenSettings = onOpenSettings,
            onOpenDiagnostics = onOpenDiagnostics,
            onOpenLog = onOpenLog,
            onOpenStats = onOpenStats,
            iconStyle = rememberGhostIconStyle(),
            showMainButton = showMainButton,
            onToggleMainButton = onToggleMainButton,
            longPressAction = longPressAction,
            onSelectLongPressAction = onSelectLongPressAction
        )
    }

    @Composable
    fun GhostModePresetsHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp,
        onOpenLog: () -> Unit
    ) {
        val vm: com.ghostmode.app.ui.MainViewModel = viewModel()
        val cornerRadius = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current
        com.ghostmode.app.ui.GhostModePresetsHostContent(
            vm = vm,
            cornerRadius = cornerRadius,
            topPadding = topPadding,
            bottomPadding = bottomPadding,
            onOpenLog = onOpenLog,
            iconStyle = rememberGhostIconStyle()
        )
    }

    @Composable
    fun GhostModeSchedulesHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp,
        addTrigger: Int
    ) {
        val vm: com.ghostmode.app.ui.MainViewModel = viewModel()
        val cornerRadius = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current
        com.ghostmode.app.ui.GhostModeSchedulesHostContent(
            vm = vm,
            cornerRadius = cornerRadius,
            topPadding = topPadding,
            bottomPadding = bottomPadding,
            addTrigger = addTrigger,
            iconStyle = rememberGhostIconStyle()
        )
    }

    @Composable
    fun GhostModeSettingsHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp,
        onOpenSchedules: () -> Unit,
        onOpenDiagnostics: () -> Unit,
        onOpenLog: () -> Unit,
        onOpenStats: () -> Unit,
        onOpenAbout: () -> Unit
    ) {
        val vm: com.ghostmode.app.ui.MainViewModel = viewModel()
        val cornerRadius = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current
        com.ghostmode.app.ui.GhostModeSettingsHostContent(
            vm = vm,
            cornerRadius = cornerRadius,
            topPadding = topPadding,
            bottomPadding = bottomPadding,
            onOpenSchedules = onOpenSchedules,
            onOpenDiagnostics = onOpenDiagnostics,
            onOpenLog = onOpenLog,
            onOpenStats = onOpenStats,
            onOpenAbout = onOpenAbout,
            iconStyle = rememberGhostIconStyle()
        )
    }

    @Composable
    fun GhostModeDiagnosticsHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp,
        onOpenLog: () -> Unit
    ) {
        val vm: com.ghostmode.app.ui.MainViewModel = viewModel()
        val cornerRadius = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current
        com.ghostmode.app.ui.GhostModeDiagnosticsHostContent(
            vm = vm,
            cornerRadius = cornerRadius,
            topPadding = topPadding,
            bottomPadding = bottomPadding,
            onOpenLog = onOpenLog,
            iconStyle = rememberGhostIconStyle()
        )
    }

    @Composable
    fun GhostModeLogHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp
    ) {
        val vm: com.ghostmode.app.ui.MainViewModel = viewModel()
        val cornerRadius = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current
        com.ghostmode.app.ui.GhostModeLogHostContent(
            vm = vm,
            cornerRadius = cornerRadius,
            topPadding = topPadding,
            bottomPadding = bottomPadding,
            iconStyle = rememberGhostIconStyle()
        )
    }

    @Composable
    fun GhostModeLogActions(
        onCopy: (String) -> Unit
    ): Pair<Boolean, Pair<() -> Unit, () -> Unit>> {
        val vm: com.ghostmode.app.ui.MainViewModel = viewModel()
        val entries = vm.logEntries.collectAsState().value
        return entries.isNotEmpty() to ({ onCopy(vm.logAsText()) } to { vm.clearLog() })
    }

    @Composable
    fun GhostModeStatsHost(
        topPadding: androidx.compose.ui.unit.Dp,
        bottomPadding: androidx.compose.ui.unit.Dp
    ) {
        val vm: com.ghostmode.app.ui.MainViewModel = viewModel()
        val cornerRadius = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current
        com.ghostmode.app.ui.GhostModeStatsHostContent(
            vm = vm,
            cornerRadius = cornerRadius,
            topPadding = topPadding,
            bottomPadding = bottomPadding,
            iconStyle = rememberGhostIconStyle()
        )
    }

    fun observeGhostModeOn(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> =
        com.ghostmode.app.GhostModeGraph.get(context).state.isOn

    fun observeGhostModeBusy(context: Context): kotlinx.coroutines.flow.StateFlow<Boolean> =
        com.ghostmode.app.GhostModeGraph.get(context).controller.isBusy

    fun getGhostModeSimLabel(context: Context): String =
        when (com.ghostmode.app.GhostModeGraph.get(context).state.simSlotMode.value) {
            com.ghostmode.app.data.SimSlotMode.ALL -> context.getString(com.ghostmode.app.R.string.sim_all)
            com.ghostmode.app.data.SimSlotMode.SIM_1 -> "SIM 1"
            com.ghostmode.app.data.SimSlotMode.SIM_2 -> "SIM 2"
        }

    fun toggleGhostMode(context: Context) {
        val appContext = context.applicationContext
        val graph = com.ghostmode.app.GhostModeGraph.get(appContext)
        val wasOn = graph.state.isOn.value
        graph.scope.launch {
            val outcome = graph.actions.toggle()
            val messageRes = when (outcome) {
                is com.ghostmode.app.domain.TurnOutcome.Success -> null
                is com.ghostmode.app.domain.TurnOutcome.Partial -> when {
                    wasOn -> com.ghostmode.app.R.string.message_partial_off
                    outcome.volteForcedOn -> com.ghostmode.app.R.string.message_volte_forced
                    outcome.imsStillActive -> com.ghostmode.app.R.string.message_ims_still_active
                    else -> com.ghostmode.app.R.string.message_partial_on
                }
                is com.ghostmode.app.domain.TurnOutcome.Failure -> when (outcome.reason) {
                    com.ghostmode.app.domain.FailureReason.BUSY -> com.ghostmode.app.R.string.message_busy
                    com.ghostmode.app.domain.FailureReason.NOT_READY -> com.ghostmode.app.R.string.message_not_ready
                    com.ghostmode.app.domain.FailureReason.NO_PRESET -> com.ghostmode.app.R.string.message_no_preset
                    com.ghostmode.app.domain.FailureReason.ALL_COMMANDS_FAILED -> com.ghostmode.app.R.string.message_all_failed
                    com.ghostmode.app.domain.FailureReason.PENDING_RESTORE -> com.ghostmode.app.R.string.message_restore_pending
                }
            }
            if (messageRes != null) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    android.widget.Toast.makeText(appContext, appContext.getString(messageRes), android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    @Composable
    fun GhostModeIcon(
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        tint: androidx.compose.ui.graphics.Color
    ) {
        androidx.compose.material3.Icon(
            painter = androidx.compose.ui.res.painterResource(com.ghostmode.app.R.drawable.ic_ghost),
            contentDescription = "Ghost Mode",
            tint = tint,
            modifier = modifier
        )
    }

    @Composable
    fun GhostModeSimPickerSheetHost(onDismiss: () -> Unit) {
        val vm: com.ghostmode.app.ui.MainViewModel = viewModel()
        androidx.compose.runtime.LaunchedEffect(vm) {
            vm.onResume()
        }
        val mode by vm.simSlotMode.collectAsState()
        val isOn by vm.isOn.collectAsState()
        val cards by vm.simCards.collectAsState()
        com.ghostmode.app.ui.SimSheet(
            current = mode,
            cards = cards,
            locked = isOn,
            onSelect = vm::setSimSlotMode,
            onDismiss = onDismiss
        )
    }
}
