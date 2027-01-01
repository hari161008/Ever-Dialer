/*
 * Ever Dialer - An open-source Material You Phone and SMS replacement app.
 *
 * Based on / Forked from RivoPhoneApp by Grinch_ (https://github.com/user-grinch/RivoPhoneApp)
 * Copyright (C) 2025-2026 RivoPhone Project.
 * Copyright (C) 2026 Hari Prabhu and Ever Dialer contributors (https://github.com/hari161008/Ever-Dialer)
 *
 * Modified from RivoPhoneApp (initial fork July 2026; modified 2026).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.coolappstore.everdialer.by.svhp

import android.Manifest
import android.app.DownloadManager
import android.app.NotificationManager
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.coolappstore.everdialer.by.svhp.controller.CallService
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.placeCallHonoringContactSim
import com.coolappstore.everdialer.by.svhp.controller.util.makeCall
import com.coolappstore.everdialer.by.svhp.controller.util.numbersLikelyMatch
import com.coolappstore.everdialer.by.svhp.modal.`interface`.IContactsRepository
import com.coolappstore.everdialer.by.svhp.view.components.SimPickerDialog
import com.coolappstore.everdialer.by.svhp.controller.util.enqueueApkDownload
import com.coolappstore.everdialer.by.svhp.controller.util.fetchLatestRelease
import com.coolappstore.everdialer.by.svhp.controller.util.fetchPlayStoreLatestRelease
import com.coolappstore.everdialer.by.svhp.controller.util.getApkDestinationFile
import com.coolappstore.everdialer.by.svhp.controller.util.installApkAndScheduleDelete
import com.coolappstore.everdialer.by.svhp.controller.util.isApkArchiveValid
import com.coolappstore.everdialer.by.svhp.controller.util.resolveDownloadedApkFile
import com.coolappstore.everdialer.by.svhp.controller.util.isNewerVersion
import com.coolappstore.everdialer.by.svhp.controller.util.openLink
import com.coolappstore.everdialer.by.svhp.view.screen.CallActivity
import com.coolappstore.everdialer.by.svhp.view.components.Android14WelcomeDialog
import com.coolappstore.everdialer.by.svhp.view.components.TelegramJoinDialog
import com.coolappstore.everdialer.by.svhp.view.components.FullScreenIntentDialog
import com.coolappstore.everdialer.by.svhp.view.components.BottomBar
import com.coolappstore.everdialer.by.svhp.view.components.enterNotesTab
import com.coolappstore.everdialer.by.svhp.liquidglass.LocalLiquidGlassBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.rememberLayerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.layerBackdrop
import com.coolappstore.everdialer.by.svhp.view.theme.Rivo4Theme
import com.coolappstore.everdialer.by.svhp.view.theme.TabTransitionStyle
import com.ramcosta.composedestinations.DestinationsNavHost
import com.ramcosta.composedestinations.generated.NavGraphs
import com.ramcosta.composedestinations.generated.destinations.CallLogDetailScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DialPadScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactEditScreenDestination
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import android.view.Surface
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Note
import androidx.compose.material.icons.outlined.FiberManualRecord
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.ramcosta.composedestinations.generated.destinations.ContactScreenDestination
import com.ramcosta.composedestinations.generated.destinations.FavoritesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GroupsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.NotesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecentScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecordingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SearchScreenDestination
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.ramcosta.composedestinations.generated.destinations.SmsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsChatScreenDestination
import com.ramcosta.composedestinations.generated.destinations.VoicemailScreenDestination
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Voicemail
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Voicemail
import com.ramcosta.composedestinations.generated.destinations.UpdatesScreenDestination
import org.koin.core.context.GlobalContext
import com.coolappstore.everdialer.by.svhp.view.components.TabSectionsDialog
import com.coolappstore.everdialer.by.svhp.view.components.performAppHaptic

open class MainActivity : FragmentActivity() {

    protected open val standaloneMode: StandaloneAppMode
        get() = StandaloneAppMode.NONE

    private var isThisActivityInSmsSection: Boolean = false

    private fun applyStandaloneTaskDescription(prefs: PreferenceManager) {
        val mode = standaloneMode
        if (mode == StandaloneAppMode.NONE) return
        val (label, iconRes) = when (mode) {
            StandaloneAppMode.SMS -> {
                val appName = prefs.getString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, "Ever SMS") ?: "Ever SMS"
                val iconKey = prefs.getString(PreferenceManager.KEY_SMS_SELECTED_APP_ICON, "default") ?: "default"
                val res = com.coolappstore.everdialer.by.svhp.view.screen.settings
                    .buildSmsIcons(this)
                    .firstOrNull { it.key == iconKey }
                    ?.previewRes
                    ?.takeIf { it != 0 }
                    ?: R.mipmap.ic_launcher_sms
                appName to res
            }
            StandaloneAppMode.CONTACTS -> {
                val appName = prefs.getString(PreferenceManager.KEY_CONTACTS_LAUNCHER_APP_NAME, "Ever Contacts") ?: "Ever Contacts"
                val iconKey = prefs.getString(PreferenceManager.KEY_CONTACTS_SELECTED_APP_ICON, "default") ?: "default"
                val res = com.coolappstore.everdialer.by.svhp.view.screen.settings
                    .buildContactsIcons(this)
                    .firstOrNull { it.key == iconKey }
                    ?.previewRes
                    ?.takeIf { it != 0 }
                    ?: R.mipmap.ic_launcher_contacts
                appName to res
            }
            StandaloneAppMode.NONE -> return
        }
        try {
            val td = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                    android.app.ActivityManager.TaskDescription.Builder()
                        .setLabel(label)
                        .setIcon(iconRes)
                        .build()
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> {
                    @Suppress("DEPRECATION")
                    android.app.ActivityManager.TaskDescription(label, iconRes)
                }
                else -> {
                    @Suppress("DEPRECATION")
                    android.app.ActivityManager.TaskDescription(label)
                }
            }
            setTaskDescription(td)
        } catch (_: Throwable) {}
    }

    override fun attachBaseContext(newBase: Context) {
        val prefs = PreferenceManager(newBase)
        com.coolappstore.everdialer.by.svhp.controller.util.AppLanguageManager.syncWithSystemAppLocale(newBase, prefs)
        val lang = prefs.getAppLanguage()
        super.attachBaseContext(newBase)
        com.coolappstore.everdialer.by.svhp.controller.util.AppLanguageManager
            .buildLocaleOverrideConfiguration(lang)
            ?.let { applyOverrideConfiguration(it) }
    }

    private val requestRoleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { _ -> }

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        try {
            GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel>()?.fetchContacts()
            GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.CallLogViewModel>()?.refreshLogs()
        } catch (_: Throwable) {}
        // When permission prompt dismisses, prompt for default dialer if not already held and welcome dialog not needed
        val prefs = GlobalContext.get().get<PreferenceManager>()
        val isFirstLaunch = !prefs.getBoolean(PreferenceManager.KEY_FIRST_LAUNCH_DONE, false)
        val needsWelcome = AppFeatures.showAndroid14WelcomeDialog &&
            !DefaultDialerManager.isDefaultDialer(this) &&
            (isFirstLaunch || Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
        if (!AppFeatures.isPlayStore && !DefaultDialerManager.isDefaultDialer(this) && !needsWelcome) {
            requestDefaultDialer()
        }
    }

    // If a third-party direct-call shortcut hands us ACTION_CALL before CALL_PHONE happens to be
    // granted yet (e.g. very first run, right as the default-dialer role prompt from
    // requestDefaultDialer() is still pending an answer), don't silently fall back to just
    // opening the dialpad with the number filled in — that reads as "the shortcut did nothing."
    // Stash the number, ask for CALL_PHONE directly, and complete the call the moment it's
    // granted; only fall back to ACTION_DIAL if the user actually denies it.
    private var pendingExternalCallNumber: String? = null
    private var pendingExternalCallContactKey: String? = null
    private var pendingExternalCallAccountHandle: android.telecom.PhoneAccountHandle? = null
    private var showSimPicker by mutableStateOf(false)
    private var pendingSimPickerNumber by mutableStateOf<String?>(null)

    private val requestCallPhonePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val number = pendingExternalCallNumber
        val contactKey = pendingExternalCallContactKey ?: number
        val accountHandle = pendingExternalCallAccountHandle
        pendingExternalCallNumber = null
        pendingExternalCallContactKey = null
        pendingExternalCallAccountHandle = null
        if (number != null) {
            if (granted) {
                placeDirectCall(number, contactKey, accountHandle)
            } else {
                val intent = Intent(Intent.ACTION_DIAL, android.net.Uri.fromParts("tel", number, null))
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                safeStartActivity(intent)
            }
        }
    }

    private fun safeStartActivity(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            val lang = GlobalContext.get().get<PreferenceManager>().getAppLanguage()
            android.widget.Toast.makeText(
                this,
                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("No app available to handle this action", lang),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Holds whatever intent should currently be processed by handleIntent(). Set from onCreate's
    // initial intent and re-set from onNewIntent() so Compose actually reacts to intents delivered
    // to an already-running instance (contact/dial shortcuts, "call back" from other apps like
    // Truecaller, widgets, etc.) — a plain onNewIntent() { setIntent(intent) } does NOT retrigger
    // the LaunchedEffect below, since Compose has no way to observe a mutation of the Activity's
    // own `intent` field.
    private var pendingIntent by mutableStateOf<Intent?>(null)
    private var isAppUnlocked by mutableStateOf(true)
    private var callAuthRequired by mutableStateOf(false)
    private var pendingDirectCallAction: (() -> Unit)? = null
    private var showPlayPermissionsPage by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // enableEdgeToEdge() triggers Adreno GPU driver SIGSEGV on first RenderThread draw.
        // Edge-to-edge is set via theme XML instead (windowDrawsSystemBarBackgrounds etc).
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val prefs = GlobalContext.get().get<PreferenceManager>()
        val currentStandaloneMode = standaloneMode

        if (currentStandaloneMode == StandaloneAppMode.NONE &&
            isTaskRoot &&
            (intent?.getBooleanExtra("from_sms_notification", false) == true ||
                intent?.getBooleanExtra("from_floating_sms", false) == true) &&
            prefs.getBoolean(PreferenceManager.KEY_SMS_SEPARATE_APP, PreferenceManager.DEFAULT_SMS_SEPARATE_APP)
        ) {
            val forward = Intent(intent).apply {
                setClass(this@MainActivity, SmsActivity::class.java)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(forward)
            finish()
            return
        }

        if (currentStandaloneMode != StandaloneAppMode.NONE) {
            applyStandaloneTaskDescription(prefs)
        }

        val biometricType = prefs.getString(PreferenceManager.KEY_BIOMETRICS_TYPE, "") ?: ""
        val appLockEnabled = prefs.getBoolean(PreferenceManager.KEY_BIOMETRICS_APP_LOCK, false)
        if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs)) {
            val hasExitCode = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getExitCode(prefs).isNotEmpty()
            if (!hasExitCode) {
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.exitStrangerMode(prefs)
                isAppUnlocked = !(biometricType.isNotEmpty() && appLockEnabled)
            } else {
                isAppUnlocked = true
            }
        } else {
            isAppUnlocked = !(biometricType.isNotEmpty() && appLockEnabled)
        }

        if (currentStandaloneMode == StandaloneAppMode.NONE) {
            val hasBasicPermissions = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED &&
                (AppFeatures.isPlayStore || ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED)

            val isFirstLaunch = !prefs.getBoolean(PreferenceManager.KEY_FIRST_LAUNCH_DONE, false)
            val isDefaultDialerCached = DefaultDialerManager.isDefaultDialer(this)
            val needsWelcome = AppFeatures.showAndroid14WelcomeDialog &&
                !isDefaultDialerCached &&
                (isFirstLaunch || Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)

            val isDirectCallLaunch = isDirectCallIntent(intent)
            if (AppFeatures.isPlayStore) {
                val needsPlayOnboarding = !isDefaultDialerCached ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED
                if (needsPlayOnboarding) {
                    showPlayPermissionsPage = true
                }
            } else if (!hasBasicPermissions && !isDirectCallLaunch) {
                requestRequiredPermissions()
            } else if (!isDefaultDialerCached && !needsWelcome && !isDirectCallLaunch) {
                requestDefaultDialer()
            }
        }

        // Auto refresh system wallpaper in background so it never delays first frame
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val appPrefs = org.koin.core.context.GlobalContext.get().get<PreferenceManager>()
                com.coolappstore.everdialer.by.svhp.controller.util.WallpaperExportHelper.refreshAutoWallpaperIfEnabled(applicationContext, appPrefs)
            } catch (_: Exception) {}
        }

        val handledEarly = tryHandleDirectCallIntentNow(intent)
        pendingIntent = if (handledEarly) null else intent

        setContent {
            Rivo4Theme {
                val navController = rememberNavController()

                // Eagerly create CallLogViewModel here, at the top of the compose tree, instead
                // of letting it lazily spin up the first time the Calls/Recents screen (or any
                // other screen that happens to reference it) is composed. Its init{} block is
                // what registers the CallLog/Contacts ContentObservers and starts collecting
                // CallService.currentCallSession — so until it exists, a call placed or received
                // through EverDialer *or any other app* (any write to the system CallLog
                // provider) doesn't trigger a refresh at all; the list only ever catches up the
                // next time the user happens to open the app or navigate into the call log
                // section, since that's what was creating the ViewModel for the first time.
                // Creating it unconditionally here means the observers are live as soon as
                // MainActivity is, regardless of which tab is the configured start destination,
                // so call log updates from anywhere arrive immediately instead of on next visit.
                val callLogViewModel: com.coolappstore.everdialer.by.svhp.controller.CallLogViewModel =
                    org.koin.compose.viewmodel.koinActivityViewModel()

                val prefs = remember {
                    GlobalContext.get().get<PreferenceManager>()
                }

                // ── Biometric app-lock ──────────────────────────────────────
                val settingsVer by prefs.settingsChanged.collectAsState()
                val biometricType = remember(settingsVer) {
                    prefs.getString(PreferenceManager.KEY_BIOMETRICS_TYPE, "") ?: ""
                }
                val appLockEnabled = remember(settingsVer) {
                    prefs.getBoolean(PreferenceManager.KEY_BIOMETRICS_APP_LOCK, false)
                }
                LaunchedEffect(settingsVer) {
                    if (biometricType.isEmpty() || !appLockEnabled) {
                        isAppUnlocked = true
                    }
                    if (currentStandaloneMode != StandaloneAppMode.NONE) {
                        applyStandaloneTaskDescription(prefs)
                    }
                }

                var globalRotationAngle by remember {
                    mutableFloatStateOf(rotationAngleAt(android.os.SystemClock.uptimeMillis()))
                }
                // The frame loop runs only while a rotating avatar has read the angle recently.
                val rotationReads = remember { RotationReads() }
                LaunchedEffect(rotationReads) {
                    while (true) {
                        rotationReads.wakeups.receive()
                        while (android.os.SystemClock.uptimeMillis() - rotationReads.lastReadMs < ROTATION_IDLE_STOP_MS) {
                            withFrameMillis { frameMs -> globalRotationAngle = rotationAngleAt(frameMs) }
                        }
                    }
                }
                val globalPfpRotationAngle: () -> Float = remember {
                    {
                        rotationReads.lastReadMs = android.os.SystemClock.uptimeMillis()
                        rotationReads.wakeups.trySend(Unit)
                        globalRotationAngle
                    }
                }

                CompositionLocalProvider(
                    com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle provides globalPfpRotationAngle,
                    LocalStandaloneAppMode provides currentStandaloneMode
                ) {
                // Pre-warm SMS ViewModel on launch so SMS tab is instant
                val smsVM: com.coolappstore.everdialer.by.svhp.controller.SmsViewModel = org.koin.compose.viewmodel.koinActivityViewModel()

                val launchedFromSmsAlias = remember {
                    intent?.component?.className?.contains("SmsLauncherAlias") == true ||
                        intent?.getStringExtra(EXTRA_LAUNCH_ALIAS_SECTION) == SECTION_SMS
                }
                val launchedFromContactsAlias = remember {
                    intent?.component?.className?.contains("ContactsLauncherAlias") == true ||
                        intent?.getStringExtra(EXTRA_LAUNCH_ALIAS_SECTION) == SECTION_CONTACTS
                }

                // Compute start destination from prefs — done once so no flash
                val startDestination = remember {
                    when (currentStandaloneMode) {
                        StandaloneAppMode.SMS -> SmsScreenDestination()
                        StandaloneAppMode.CONTACTS -> ContactScreenDestination
                        StandaloneAppMode.NONE -> {
                            if (launchedFromSmsAlias) {
                                SmsScreenDestination()
                            } else if (launchedFromContactsAlias) {
                                ContactScreenDestination
                            } else {
                                when (prefs.getString(PreferenceManager.KEY_DEFAULT_TAB, "calls") ?: "calls") {
                                    "favorites"  -> FavoritesScreenDestination
                                    "contacts"   -> ContactScreenDestination
                                    "sms"        -> SmsScreenDestination()
                                    "voicemail"  -> VoicemailScreenDestination
                                    "groups"     -> GroupsScreenDestination
                                    "recordings" -> if (AppFeatures.isCallRecorderAvailable) RecordingsScreenDestination() else RecentScreenDestination
                                    "ghost_mode" -> if (AppFeatures.isGhostModeAvailable) com.ramcosta.composedestinations.generated.destinations.GhostModeScreenDestination(openedFromSettings = false) else RecentScreenDestination
                                    "notes"      -> NotesScreenDestination()
                                    else         -> RecentScreenDestination
                                }
                            }
                        }
                    }
                }

                val isFirstLaunch = remember {
                    !prefs.getBoolean(PreferenceManager.KEY_FIRST_LAUNCH_DONE, false)
                }
                val needsWelcomeDialog = remember {
                    currentStandaloneMode == StandaloneAppMode.NONE &&
                    AppFeatures.showAndroid14WelcomeDialog &&
                    !DefaultDialerManager.isDefaultDialer(this@MainActivity) &&
                    (isFirstLaunch || Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                }

                // ── First Launch / Android 14 Welcome Dialog ─────────────────
                var showWelcomeDialog by remember { mutableStateOf(false) }
                var showTelegramDialog by remember { mutableStateOf(false) }
                var showTelegramChannelDialog by remember { mutableStateOf(false) }
                var showFullScreenIntentDialog by remember { mutableStateOf(false) }
                var showDonateDialog by remember { mutableStateOf(false) }
                var donateWaitSeconds by remember { mutableIntStateOf(10) }
                var showChannelAfterDonate by remember { mutableStateOf(false) }
                var forceShowTelegramAfterPlaySkip by remember { mutableStateOf(false) }

                LaunchedEffect(showPlayPermissionsPage) {
                    if (currentStandaloneMode != StandaloneAppMode.NONE) return@LaunchedEffect
                    if (showPlayPermissionsPage) return@LaunchedEffect
                    if (needsWelcomeDialog) {
                        kotlinx.coroutines.delay(400)
                        showWelcomeDialog = true
                    } else {
                        if (isFirstLaunch) {
                            prefs.setBoolean(PreferenceManager.KEY_FIRST_LAUNCH_DONE, true)
                        }
                        if (!prefs.getBoolean(PreferenceManager.KEY_TELEGRAM_SHOWN, false)) {
                            // Welcome already done but Telegram group dialog not yet shown — show it
                            if (!forceShowTelegramAfterPlaySkip) kotlinx.coroutines.delay(800)
                            forceShowTelegramAfterPlaySkip = false
                            showTelegramDialog = true
                        } else if (!prefs.getBoolean(PreferenceManager.KEY_TELEGRAM_CHANNEL_SHOWN, false)) {
                            if (!forceShowTelegramAfterPlaySkip) kotlinx.coroutines.delay(800)
                            forceShowTelegramAfterPlaySkip = false
                            showTelegramChannelDialog = true
                        } else if (forceShowTelegramAfterPlaySkip) {
                            forceShowTelegramAfterPlaySkip = false
                            showTelegramDialog = true
                        } else if (needsFullScreenIntentPermission()) {
                            kotlinx.coroutines.delay(800)
                            showFullScreenIntentDialog = true
                        }
                    }
                }

                if (showWelcomeDialog) {
                    Android14WelcomeDialog(
                        onAppInfo = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", packageName, null)
                            }
                            safeStartActivity(intent)
                        },
                        onContinue = {
                            prefs.setBoolean(PreferenceManager.KEY_FIRST_LAUNCH_DONE, true)
                            showWelcomeDialog = false
                            requestDefaultDialer()
                            if (!prefs.getBoolean(PreferenceManager.KEY_TELEGRAM_SHOWN, false)) {
                                showTelegramDialog = true
                            } else if (!prefs.getBoolean(PreferenceManager.KEY_TELEGRAM_CHANNEL_SHOWN, false)) {
                                showTelegramChannelDialog = true
                            } else if (needsFullScreenIntentPermission()) {
                                showFullScreenIntentDialog = true
                            }
                        }
                    )
                }

                // On subsequent launches, requestDefaultDialer is called in onCreate

                // ── Telegram Group Support Dialog ───────────────────────────
                if (showTelegramDialog && !showPlayPermissionsPage) {
                    TelegramJoinDialog(
                        onJoin = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_SUPPORT_URL))
                            safeStartActivity(intent)
                            prefs.setBoolean(PreferenceManager.KEY_TELEGRAM_SHOWN, true)
                            showTelegramDialog = false
                            if (!prefs.getBoolean(PreferenceManager.KEY_TELEGRAM_CHANNEL_SHOWN, false)) {
                                showTelegramChannelDialog = true
                            } else if (needsFullScreenIntentPermission()) {
                                showFullScreenIntentDialog = true
                            }
                        },
                        onSkip = {
                            prefs.setBoolean(PreferenceManager.KEY_TELEGRAM_SHOWN, true)
                            showTelegramDialog = false
                            if (!prefs.getBoolean(PreferenceManager.KEY_TELEGRAM_CHANNEL_SHOWN, false)) {
                                showTelegramChannelDialog = true
                            } else if (needsFullScreenIntentPermission()) {
                                showFullScreenIntentDialog = true
                            }
                        }
                    )
                }

                // ── Telegram Announcements Channel Dialog ───────────────────
                if (showTelegramChannelDialog && !showPlayPermissionsPage && !showWelcomeDialog && !showTelegramDialog && !showDonateDialog) {
                    com.coolappstore.everdialer.by.svhp.view.components.TelegramChannelDialog(
                        onJoin = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_ANNOUNCEMENTS_CHANNEL_URL))
                            safeStartActivity(intent)
                            prefs.setBoolean(PreferenceManager.KEY_TELEGRAM_CHANNEL_SHOWN, true)
                            showTelegramChannelDialog = false
                            if (needsFullScreenIntentPermission()) {
                                showFullScreenIntentDialog = true
                            }
                        },
                        onSkip = {
                            prefs.setBoolean(PreferenceManager.KEY_TELEGRAM_CHANNEL_SHOWN, true)
                            showTelegramChannelDialog = false
                            if (needsFullScreenIntentPermission()) {
                                showFullScreenIntentDialog = true
                            }
                        }
                    )
                }

                // ── Full-Screen Intent Permission Dialog ─────────────────────
                if (showFullScreenIntentDialog) {
                    FullScreenIntentDialog(
                        onEnable = {
                            showFullScreenIntentDialog = false
                            val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                                data = Uri.fromParts("package", packageName, null)
                            }
                            try {
                                startActivity(intent)
                            } catch (_: Exception) {
                                val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", packageName, null)
                                }
                                safeStartActivity(fallback)
                            }
                        },
                        onSkip = { showFullScreenIntentDialog = false }
                    )
                }

                var autoUpdateVersion by remember { mutableStateOf<String?>(null) }
                var autoUpdateApkUrl by remember { mutableStateOf<String?>(null) }
                var showAutoUpdateDialog by remember { mutableStateOf(false) }
                var autoDownloadId by remember { mutableStateOf<Long?>(null) }
                var autoDownloadProgress by remember { mutableFloatStateOf(0f) }
                var showAutoDownloadProgress by remember { mutableStateOf(false) }
                val playUpdateLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartIntentSenderForResult()
                ) { }

                LaunchedEffect(Unit) {
                    if (currentStandaloneMode != StandaloneAppMode.NONE) return@LaunchedEffect
                    val autoCheck = prefs.getBoolean(PreferenceManager.KEY_AUTO_UPDATE_CHECK, true)
                    if (AppFeatures.isUpdaterAvailable && autoCheck) {
                        if (AppFeatures.isPlayStore) {
                            val release = fetchPlayStoreLatestRelease()
                            val inAppVersionCode = AppFeatures.checkPlayInAppUpdateAvailable(this@MainActivity)
                            if (release != null && (isNewerVersion(release.tagName, APP_VERSION) || inAppVersionCode != null)) {
                                autoUpdateVersion = release.tagName
                                autoUpdateApkUrl = release.apkUrl
                                showAutoUpdateDialog = true
                            } else if (inAppVersionCode != null) {
                                autoUpdateVersion = "Build $inAppVersionCode"
                                autoUpdateApkUrl = PLAYSTORE_APP_DETAILS_URL
                                showAutoUpdateDialog = true
                            }
                        } else {
                            val release = fetchLatestRelease(GITHUB_API_RELEASES)
                            if (release != null && isNewerVersion(release.tagName, APP_VERSION)) {
                                autoUpdateVersion = release.tagName
                                autoUpdateApkUrl = release.apkUrl
                                showAutoUpdateDialog = true
                            }
                        }
                    }
                }

                if (showAutoDownloadProgress) {
                    val dlId = autoDownloadId
                    if (dlId != null) {
                        LaunchedEffect(dlId) {
                            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                            while (true) {
                                delay(300)
                                val query = DownloadManager.Query().setFilterById(dlId)
                                val cursor = dm.query(query)
                                if (!cursor.moveToFirst()) { cursor.close(); break }
                                val dmStatus = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                                val downloaded = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                                val total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                                cursor.close()
                                when (dmStatus) {
                                    DownloadManager.STATUS_SUCCESSFUL -> {
                                        showAutoDownloadProgress = false
                                        autoDownloadId = null
                                        val file = resolveDownloadedApkFile(this@MainActivity, dlId, dm)
                                        installApkAndScheduleDelete(this@MainActivity, file)
                                        break
                                    }
                                    DownloadManager.STATUS_FAILED -> {
                                        showAutoDownloadProgress = false
                                        autoDownloadId = null
                                        break
                                    }
                                    else -> {
                                        autoDownloadProgress = if (total > 0L)
                                            (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                                    }
                                }
                            }
                        }
                    }
                }

                if (showAutoUpdateDialog && !showPlayPermissionsPage) {
                    com.coolappstore.everdialer.by.svhp.view.components.UpdateAvailableDialog(
                        currentVersion = com.coolappstore.everdialer.by.svhp.APP_VERSION,
                        latestVersion = autoUpdateVersion ?: "",
                        readyToInstall = false,
                        onAction = {
                            showAutoUpdateDialog = false
                            if (AppFeatures.isPlayStore) {
                                AppFeatures.startPlayInAppUpdate(this@MainActivity, playUpdateLauncher) {
                                    openLink(this@MainActivity, PLAYSTORE_APP_DETAILS_URL)
                                }
                            } else {
                                navController.navigate(UpdatesScreenDestination.route)
                            }
                        },
                        onDismiss = { showAutoUpdateDialog = false }
                    )
                }

                if (showAutoDownloadProgress) {
                    com.coolappstore.everdialer.by.svhp.view.components.UpdateDownloadingDialog(
                        latestVersion = autoUpdateVersion ?: "",
                        progress = autoDownloadProgress
                    )
                }

                // ── Donate & App Update popups ──────────────────────────────
                LaunchedEffect(Unit) {
                    if (currentStandaloneMode != StandaloneAppMode.NONE) return@LaunchedEffect
                    val lastVersion = prefs.getString(PreferenceManager.KEY_LAST_APP_VERSION, null)
                    val openCount = prefs.getInt(PreferenceManager.KEY_APP_OPEN_COUNT, 0) + 1
                    prefs.setInt(PreferenceManager.KEY_APP_OPEN_COUNT, openCount)

                    if (lastVersion == null) {
                        // Fresh install (unless upgrading from a pre-tracking install where first launch already finished)
                        prefs.setString(PreferenceManager.KEY_LAST_APP_VERSION, APP_VERSION)
                        if (prefs.getBoolean(PreferenceManager.KEY_FIRST_LAUNCH_DONE, false)) {
                            if (AppFeatures.isDonationAvailable) {
                                donateWaitSeconds = 10
                                showDonateDialog = true
                                showChannelAfterDonate = true
                            } else {
                                showTelegramChannelDialog = true
                            }
                        } else if (AppFeatures.isDonationAvailable && openCount == 4 && !prefs.getBoolean(PreferenceManager.KEY_DONATE_POPUP_SHOWN_INSTALL, false)) {
                            donateWaitSeconds = 0
                            showDonateDialog = true
                        }
                    } else if (lastVersion != APP_VERSION) {
                        // App update from any previous version
                        prefs.setString(PreferenceManager.KEY_LAST_APP_VERSION, APP_VERSION)
                        if (AppFeatures.isDonationAvailable) {
                            donateWaitSeconds = 10
                            showDonateDialog = true
                            showChannelAfterDonate = true
                        } else {
                            showTelegramChannelDialog = true
                        }
                    } else {
                        // Same version
                        if (AppFeatures.isDonationAvailable && openCount == 4 && !prefs.getBoolean(PreferenceManager.KEY_DONATE_POPUP_SHOWN_INSTALL, false)) {
                            donateWaitSeconds = 0
                            showDonateDialog = true
                        }
                    }
                }

                // ── Biometric blur + lock ─────────────────────────────────
                val blurRadius by animateDpAsState(
                    targetValue = if (!isAppUnlocked || callAuthRequired) 22.dp else 0.dp,
                    animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                    label = "biometricBlur"
                )

                // ── Ongoing Call Banner + Main nav host ───────────────────
                val callSession by CallService.currentCallSession.collectAsState()
                val isCallActive = callSession != null &&
                    callSession?.state != android.telecom.Call.STATE_SELECT_PHONE_ACCOUNT &&
                    callSession?.state != android.telecom.Call.STATE_DISCONNECTED
                val hasOngoingCall = isCallActive && callSession?.state != android.telecom.Call.STATE_RINGING

                // ── Donate Popup Dialog (shows on update or 4th launch; if in call, waits until call ends) ──
                if (AppFeatures.isDonationAvailable && showDonateDialog && !isCallActive && !showPlayPermissionsPage && !showWelcomeDialog && !showTelegramDialog && !showFullScreenIntentDialog) {
                    com.coolappstore.everdialer.by.svhp.view.components.DonateDialog(
                        initialWaitSeconds = donateWaitSeconds,
                        onDonate = {
                            prefs.setBoolean(PreferenceManager.KEY_DONATE_POPUP_SHOWN_INSTALL, true)
                            showDonateDialog = false
                            if (showChannelAfterDonate) {
                                showChannelAfterDonate = false
                                showTelegramChannelDialog = true
                            }
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://hariprabhu.com/Ever-Dialer/#donate")).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            safeStartActivity(intent)
                        },
                        onLater = {
                            prefs.setBoolean(PreferenceManager.KEY_DONATE_POPUP_SHOWN_INSTALL, true)
                            showDonateDialog = false
                            if (showChannelAfterDonate) {
                                showChannelAfterDonate = false
                                showTelegramChannelDialog = true
                            }
                        }
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {

                    // Main content — blurred when locked
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (blurRadius > 0.dp)
                                    Modifier.blur(blurRadius, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                                else
                                    Modifier
                            )
                    ) {
                    // ── Ongoing Call Banner (above all content) ────────────
                    AnimatedVisibility(
                        visible = hasOngoingCall,
                        enter = slideInVertically { -it } + fadeIn(),
                        exit = slideOutVertically { -it } + fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1B5E20))
                                .statusBarsPadding()
                                .clickable {
                                    startActivity(
                                        Intent(this@MainActivity, CallActivity::class.java).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                        }
                                    )
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Default.Call,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Call is Ongoing — Tap to return"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // ── Main nav host + adaptive nav (bottom bar / rail) ───
                    val configuration = LocalConfiguration.current
                    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                    com.coolappstore.everdialer.by.svhp.view.theme.isLandscapeMode = isLandscape
                    // Keep the page-switching slide animation's tab order in sync with
                    // whatever order the user has configured in Settings > Appearance >
                    // Tab Sections — never hardcoded, so reordering tabs there never makes
                    // the slide direction feel wrong on the main screen.
                    remember(settingsVer) {
                        com.coolappstore.everdialer.by.svhp.view.theme.syncTabTransitionOrder(prefs)
                    }
                    val navBackStack by navController.currentBackStackEntryAsState()
                    val currentDest = navBackStack?.destination
                    val prefs2 = remember { GlobalContext.get().get<PreferenceManager>() }
                    val disableSmsScreenshots = remember(settingsVer) {
                        prefs2.getBoolean(PreferenceManager.KEY_SMS_DISABLE_SCREENSHOTS, false)
                    }
                    LaunchedEffect(currentDest?.route, disableSmsScreenshots) {
                        val route = currentDest?.route
                        val isSmsSection = route != null && (
                            route.startsWith("sms_screen") ||
                            route.startsWith("sms_chat_screen") ||
                            route.startsWith("new_message_screen") ||
                            route.startsWith("sms_settings_screen") ||
                            route.startsWith("blocked_sms_screen")
                        )
                        isThisActivityInSmsSection = isSmsSection
                        updateSmsForegroundState()
                        if (disableSmsScreenshots && isSmsSection) {
                            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                        } else {
                            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                        }
                    }
                    val isStrangerActiveMain = remember(settingsVer) {
                        com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs2)
                    }
                    val showNotesRail = remember(settingsVer) { prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_NOTES, true) }
                    val showRecordingsRail = remember(settingsVer, isStrangerActiveMain) {
                        AppFeatures.isCallRecorderAvailable &&
                            prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_RECORDINGS, true) &&
                            !(isStrangerActiveMain && com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideRecorderEnabled(prefs2))
                    }
                    val showGhostModeRail = remember(settingsVer) {
                        AppFeatures.isGhostModeAvailable &&
                            prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_GHOST_MODE, false)
                    }
                    val hideSettingsInRail = remember(settingsVer, isStrangerActiveMain) {
                        isStrangerActiveMain && (
                            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideSettingsIconEnabled(prefs2) ||
                                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideInSettingsEnabled(prefs2)
                        )
                    }

                    fun navTo(route: String) {
                        com.coolappstore.everdialer.by.svhp.view.components.TabNavigationHelper.navigateToTab(navController, route)
                    }

                    val currentRoute = currentDest?.route ?: ""
                    val dialpadBgType = remember(settingsVer) {
                        prefs.getString(PreferenceManager.KEY_DIALPAD_BG_TYPE, "none") ?: "none"
                    }
                    val contactInfoBgType = remember(settingsVer) {
                        prefs.getString(PreferenceManager.KEY_CONTACT_INFO_BG_TYPE, "none") ?: "none"
                    }
                    val contactHeaderBgType = remember(settingsVer) {
                        prefs.getString(PreferenceManager.KEY_CONTACT_HEADER_BG_TYPE, "none") ?: "none"
                    }

                    val isDialpadActive = currentRoute.contains("dial_pad_screen", ignoreCase = true) ||
                            (currentRoute.contains("recent_screen", ignoreCase = true) &&
                                com.coolappstore.everdialer.by.svhp.view.components.NavBarVisibilityState.hideForDialpad)
                    val isContactDetailsActive = currentRoute.contains("contact_details_screen", ignoreCase = true)
                    val isDialpadCustomiseActive = currentRoute.contains("dialpad_customisation_screen", ignoreCase = true)

                    val isWallpaperActive = (isDialpadActive && dialpadBgType == "wallpaper") ||
                            (isContactDetailsActive && (contactInfoBgType == "wallpaper" || contactHeaderBgType == "wallpaper")) ||
                            (isDialpadCustomiseActive && dialpadBgType == "wallpaper")

                    val scaffoldBgColor by animateColorAsState(
                        targetValue = if (isWallpaperActive) Color.Transparent else MaterialTheme.colorScheme.surface,
                        animationSpec = tween(durationMillis = com.coolappstore.everdialer.by.svhp.view.theme.animDuration(350)),
                        label = "scaffoldBgColor"
                    )

                    android.util.Log.d("WALLPAPER_TEST", "MainActivity: route='$currentRoute', isContactDetailsActive=$isContactDetailsActive, contactInfoBgType='$contactInfoBgType', isWallpaperActive=$isWallpaperActive")

                    DisposableEffect(isWallpaperActive) {
                        com.coolappstore.everdialer.by.svhp.controller.util.WallpaperWindowManager.setWallpaperActive(
                            this@MainActivity,
                            "MainActivity",
                            isWallpaperActive
                        )
                        onDispose {
                            com.coolappstore.everdialer.by.svhp.controller.util.WallpaperWindowManager.setWallpaperActive(
                                this@MainActivity,
                                "MainActivity",
                                false
                            )
                        }
                    }

                    if (isLandscape && currentStandaloneMode == StandaloneAppMode.NONE) {
                        // The rail's own windowInsetsPadding(displayCutout) below already keeps
                        // the whole column clear of the camera cutout — no need for any per-item
                        // horizontal padding, which was both throwing off centering and eating
                        // into the width labels like "Favourites"/"Recordings" need to fit
                        // without getting clipped ("Favourit", "Recordin").
                        val railPaddingStart = 0.dp
                        val railPaddingEnd   = 0.dp

                        val liquidGlassBackdropLandscape = rememberLayerBackdrop()
                        CompositionLocalProvider(LocalLiquidGlassBackdrop provides liquidGlassBackdropLandscape) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                val railScrollState = rememberScrollState()
                                val scrollIndication = remember(settingsVer) {
                                    prefs2.getBoolean(PreferenceManager.KEY_SCROLL_INDICATION, false)
                                }
                                var railScrollMeasured by remember { mutableStateOf(false) }
                                LaunchedEffect(railScrollState.maxValue) {
                                    if (railScrollState.maxValue > 0) {
                                        railScrollMeasured = true
                                    }
                                }
                                val canRailScroll = if (railScrollMeasured) railScrollState.maxValue > 0 else railScrollState.maxValue > 0

                                val context = LocalContext.current
                                var showTabSectionsDialog by remember { mutableStateOf(false) }

                                fun doHaptic() {
                                    if (prefs2.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                                        performAppHaptic(
                                            context,
                                            prefs2.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                            prefs2.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .windowInsetsPadding(
                                            WindowInsets.displayCutout.only(WindowInsetsSides.Start)
                                                .union(WindowInsets.systemBars.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                                        )
                                        .width(104.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(railScrollState)
                                            .padding(vertical = 8.dp),
                                        verticalArrangement = if (canRailScroll) Arrangement.spacedBy(4.dp) else Arrangement.SpaceEvenly,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        // Nav items — order and visibility driven by the same
                                        // Settings > Appearance > Tab Sections config as the
                                        // portrait bottom bar, never hardcoded.
                                        val showFavoritesRail = remember(settingsVer) { prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_FAVORITES, true) }
                                        val showCallsRail     = remember(settingsVer) { prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_CALLS, true) }
                                        val showContactsRail  = remember(settingsVer) { prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_CONTACTS, true) }
                                        val showSmsRail       = remember(settingsVer) { prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_SMS, true) }
                                        val showVoicemailRail = remember(settingsVer) { prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_VOICEMAIL, false) }
                                        val showGroupsRail    = remember(settingsVer) { prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_GROUPS, false) }
                                        val showSearchRail    = remember(settingsVer) { prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_SEARCH, false) }
                                        val showDialpadRail   = remember(settingsVer) { prefs2.getBoolean(PreferenceManager.KEY_TAB_SHOW_DIALPAD, false) }
                                        val railTabOrder = remember(settingsVer) {
                                            PreferenceManager.parseTabOrder(prefs2.getString(PreferenceManager.KEY_TAB_ORDER, null))
                                        }

                                        val railAppLang = com.coolappstore.everdialer.by.svhp.controller.util.LocalAppLanguage.current
                                        railTabOrder.forEach { tabKey ->
                                            key(tabKey) {
                                                when (tabKey) {
                                                    "favorites" -> if (showFavoritesRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == FavoritesScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, "Favourites", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Favourites", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = { navTo(FavoritesScreenDestination.route) },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                    "calls" -> if (showCallsRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == RecentScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.History else Icons.Outlined.History, "Calls", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Calls", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = { navTo(RecentScreenDestination.route) },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                    "contacts" -> if (showContactsRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == ContactScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.Person else Icons.Outlined.Person, "Contacts", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Contacts", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = { navTo(ContactScreenDestination.route) },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                    "sms" -> if (showSmsRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == SmsScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.Chat else Icons.Outlined.Chat, "SMS", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("SMS", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = { navTo(SmsScreenDestination.route) },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                    "voicemail" -> if (showVoicemailRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == VoicemailScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.Voicemail else Icons.Outlined.Voicemail, "Voicemail", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Voicemail", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = { navTo(VoicemailScreenDestination.route) },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                    "groups" -> if (showGroupsRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == GroupsScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.Group else Icons.Outlined.Group, "Groups", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Groups", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = { navTo(GroupsScreenDestination.route) },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                    "recordings" -> if (showRecordingsRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == RecordingsScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.FiberManualRecord else Icons.Outlined.FiberManualRecord, "Recordings", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Recordings", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = { navTo(RecordingsScreenDestination.route) },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                    "ghost_mode" -> if (showGhostModeRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == com.ramcosta.composedestinations.generated.destinations.GhostModeScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.VisibilityOff else Icons.Outlined.VisibilityOff, "Ghost Mode", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Ghost Mode", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = { navTo(com.ramcosta.composedestinations.generated.destinations.GhostModeScreenDestination(openedFromSettings = false).route) },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                    "search" -> if (showSearchRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == SearchScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.Search else Icons.Outlined.Search, "Search", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Search", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = {
                                                            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isSearchOpening = true
                                                            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.triggerSearchBounce()
                                                            navController.navigate(SearchScreenDestination().route)
                                                        },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                    "notes" -> if (showNotesRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == NotesScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.Note else Icons.Outlined.Note, "Notes", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Notes", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = { navTo(NotesScreenDestination.route) },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                    "dialpad" -> if (showDialpadRail) RailItem(
                                                        selected = currentDest?.hierarchy?.any { it.route == DialPadScreenDestination.route } == true,
                                                        icon = { sel -> Icon(if (sel) Icons.Filled.Dialpad else Icons.Outlined.Dialpad, "Dialpad", modifier = Modifier.size(24.dp)) },
                                                        label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Dialpad", railAppLang),
                                                        paddingStart = railPaddingStart,
                                                        paddingEnd = railPaddingEnd,
                                                        onClick = {
                                                             navTo(DialPadScreenDestination().route)
                                                        },
                                                        onLongClick = {
                                                            doHaptic()
                                                            showTabSectionsDialog = true
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        if (!hideSettingsInRail) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 8.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                            )

                                            RailItem(
                                                // Compare only the path portion of the route (before any "?" query
                                                // args) — Recordings' own route params like "openedFromSettings"
                                                // contain the substring "settings" too, which used to falsely
                                                // highlight this icon while just sitting on the Recordings tab.
                                                selected = currentDest?.hierarchy?.any {
                                                    it.route?.substringBefore("?")?.contains("settings", ignoreCase = true) == true
                                                } == true,
                                                icon = { _ -> Icon(Icons.Default.Tune, "Settings", modifier = Modifier.size(24.dp)) },
                                                label = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get("Settings", railAppLang),
                                                paddingStart = railPaddingStart,
                                                paddingEnd = railPaddingEnd,
                                                onClick = { navTo(com.ramcosta.composedestinations.generated.destinations.SettingsScreenDestination().route) },
                                                onLongClick = {
                                                    doHaptic()
                                                    showTabSectionsDialog = true
                                                }
                                            )
                                        }
                                    }

                                    if (canRailScroll && scrollIndication) {
                                        RailVerticalScrollIndicator(
                                            scrollState = railScrollState,
                                            modifier = Modifier
                                                .align(Alignment.CenterStart)
                                                .padding(start = 4.dp)
                                        )
                                    }
                                }

                                if (showTabSectionsDialog) {
                                    TabSectionsDialog(
                                        onDismissRequest = { showTabSectionsDialog = false }
                                    )
                                }
                            }
                            // ── Main content fills the rest, edge-to-edge ──────────────────────
                            Surface(
                                color = scaffoldBgColor,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .windowInsetsPadding(
                                        WindowInsets.displayCutout
                                            .union(WindowInsets.navigationBars)
                                            .only(WindowInsetsSides.End)
                                    )
                                    .layerBackdrop(liquidGlassBackdropLandscape)
                            ) {
                                DestinationsNavHost(navGraph = NavGraphs.root, navController = navController, start = startDestination, defaultTransitions = TabTransitionStyle)
                            }
                        }
                        } // end CompositionLocalProvider landscape
                    } else {
                        val liquidGlassBackdrop = rememberLayerBackdrop()
                        CompositionLocalProvider(LocalLiquidGlassBackdrop provides liquidGlassBackdrop) {
                            Scaffold(
                                bottomBar = {
                                    if (currentStandaloneMode == StandaloneAppMode.NONE) {
                                        BottomBar(navController)
                                    }
                                },
                                containerColor = scaffoldBgColor,
                                contentWindowInsets = WindowInsets(0)
                            ) { scaffoldPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(scaffoldPadding)
                                        .layerBackdrop(liquidGlassBackdrop)
                                        .then(
                                            if (hasOngoingCall)
                                                Modifier.consumeWindowInsets(WindowInsets.statusBars)
                                            else
                                                Modifier
                                        )
                                ) {
                                    DestinationsNavHost(
                                        navGraph      = NavGraphs.root,
                                        navController = navController,
                                        start         = startDestination,
                                        defaultTransitions = TabTransitionStyle
                                    )
                                }
                            }
                        }
                    }
                } // end blurred Column

                    // ── Biometric overlay (above blur, inside Box) ─────────
                    val showAuthOverlay = !isAppUnlocked || callAuthRequired
                    if (showAuthOverlay) {
                        LaunchedEffect(biometricType, callAuthRequired) {
                            if (biometricType.isEmpty()) {
                                isAppUnlocked = true
                                callAuthRequired = false
                                val action = pendingDirectCallAction
                                pendingDirectCallAction = null
                                action?.invoke()
                            }
                        }
                        if (biometricType.isNotEmpty()) {
                            val lockTitle = if (callAuthRequired) {
                                "Place Call"
                            } else {
                                when (currentStandaloneMode) {
                                    StandaloneAppMode.SMS -> prefs.getString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, "Ever SMS") ?: "Ever SMS"
                                    StandaloneAppMode.CONTACTS -> prefs.getString(PreferenceManager.KEY_CONTACTS_LAUNCHER_APP_NAME, "Ever Contacts") ?: "Ever Contacts"
                                    StandaloneAppMode.NONE -> "Ever Dialer"
                                }
                            }
                            com.coolappstore.everdialer.by.svhp.view.screen.auth.AuthLockScreen(
                                title = lockTitle,
                                subtitle = if (callAuthRequired) "Verify your identity to place call" else "Verify your identity to continue",
                                onSuccess = {
                                    if (!callAuthRequired) {
                                        com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.exitStrangerMode(prefs)
                                    }
                                    isAppUnlocked = true
                                    callAuthRequired = false
                                    val action = pendingDirectCallAction
                                    pendingDirectCallAction = null
                                    action?.invoke()
                                },
                                onStrangerSuccess = if (!callAuthRequired && com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isEnabled(prefs)) {
                                    {
                                        com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.enterStrangerMode(prefs)
                                        isAppUnlocked = true
                                        callAuthRequired = false
                                        pendingDirectCallAction = null
                                    }
                                } else null,
                                onDismiss = {
                                    pendingDirectCallAction = null
                                    callAuthRequired = false
                                    finish()
                                }
                            )
                        }
                    }
                    if (AppFeatures.isPlayStore && showPlayPermissionsPage) {
                        com.coolappstore.everdialer.by.svhp.view.screen.PlayPermissionsScreen(
                            onDismiss = {
                                showPlayPermissionsPage = false
                                try {
                                    GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel>()?.fetchContacts()
                                    GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.CallLogViewModel>()?.refreshLogs()
                                    GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.SmsViewModel>()?.refreshConversations()
                                } catch (_: Throwable) {}
                            },
                            onSkip = {
                                forceShowTelegramAfterPlaySkip = true
                                showPlayPermissionsPage = false
                                try {
                                    GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel>()?.fetchContacts()
                                    GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.CallLogViewModel>()?.refreshLogs()
                                    GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.SmsViewModel>()?.refreshConversations()
                                } catch (_: Throwable) {}
                            }
                        )
                    }
                } // end outer Box

                if (showSimPicker && pendingSimPickerNumber != null) {
                    SimPickerDialog(
                        onDismissRequest = { showSimPicker = false },
                        number = pendingSimPickerNumber,
                        onSimSelected = { handle ->
                            makeCall(this@MainActivity, pendingSimPickerNumber!!, handle)
                            showSimPicker = false
                        }
                    )
                }

                LaunchedEffect(pendingIntent, showPlayPermissionsPage) {
                    if (!showPlayPermissionsPage) {
                        pendingIntent?.let {
                            handleIntent(it, navController)
                            pendingIntent = null
                        }
                    }
                }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (tryHandleDirectCallIntentNow(intent)) {
            pendingIntent = null
        } else {
            pendingIntent = intent
        }
    }

    private data class ResolvedCallTarget(
        val number: String,
        val contactId: String? = null,
        val displayName: String? = null,
        val accountHandle: android.telecom.PhoneAccountHandle? = null
    )

    private fun resolveCallTargetByContactId(context: Context, contactId: String): ResolvedCallTarget? {
        val prefs = GlobalContext.get().get<PreferenceManager>()
        val defaultNumber = prefs.getContactDefaultNumber(contactId)

        return try {
            val cr = context.contentResolver
            cr.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
                    ContactsContract.CommonDataKinds.Phone.IS_SUPER_PRIMARY,
                    ContactsContract.CommonDataKinds.Phone.IS_PRIMARY
                ),
                "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                arrayOf(contactId),
                "${ContactsContract.CommonDataKinds.Phone.IS_SUPER_PRIMARY} DESC, ${ContactsContract.CommonDataKinds.Phone.IS_PRIMARY} DESC"
            )?.use { cursor ->
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                var firstNum: String? = null
                var contactName: String? = null
                while (cursor.moveToNext()) {
                    val num = if (numIdx >= 0) cursor.getString(numIdx) else null
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                    if (contactName == null && !name.isNullOrBlank()) contactName = name
                    if (!num.isNullOrBlank()) {
                        if (firstNum == null) firstNum = num
                        if (defaultNumber != null && numbersLikelyMatch(num, defaultNumber)) {
                            return@use ResolvedCallTarget(number = num, contactId = contactId, displayName = contactName)
                        }
                    }
                }
                if (firstNum != null) {
                    ResolvedCallTarget(number = firstNum, contactId = contactId, displayName = contactName)
                } else null
            }
        } catch (_: Exception) { null }
    }

    private fun resolveCallTargetFromUri(context: Context, uri: Uri): ResolvedCallTarget? {
        if (uri.scheme == "tel" || uri.scheme == "sip") {
            val num = uri.schemeSpecificPart?.let { Uri.decode(it) }?.trim()
            if (!num.isNullOrBlank()) return ResolvedCallTarget(number = num)
        }

        // Try querying the URI directly first
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val numColIdx = cursor.columnNames.indexOfFirst {
                        it.equals(ContactsContract.CommonDataKinds.Phone.NUMBER, ignoreCase = true) ||
                        it.equals(ContactsContract.Data.DATA1, ignoreCase = true) ||
                        it.equals("number", ignoreCase = true) ||
                        it.equals("data1", ignoreCase = true)
                    }
                    val cidColIdx = cursor.columnNames.indexOfFirst {
                        it.equals(ContactsContract.CommonDataKinds.Phone.CONTACT_ID, ignoreCase = true) ||
                        it.equals(ContactsContract.Contacts._ID, ignoreCase = true) ||
                        it.equals("contact_id", ignoreCase = true) ||
                        it.equals("_id", ignoreCase = true)
                    }
                    val nameColIdx = cursor.columnNames.indexOfFirst {
                        it.equals(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY, ignoreCase = true) ||
                        it.equals(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY, ignoreCase = true) ||
                        it.equals("display_name", ignoreCase = true)
                    }

                    val number = if (numColIdx >= 0) cursor.getString(numColIdx) else null
                    val cid = if (cidColIdx >= 0) cursor.getString(cidColIdx) else null
                    val name = if (nameColIdx >= 0) cursor.getString(nameColIdx) else null

                    if (!number.isNullOrBlank()) {
                        return ResolvedCallTarget(number = number.trim(), contactId = cid, displayName = name)
                    }

                    if (!cid.isNullOrBlank()) {
                        val byId = resolveCallTargetByContactId(context, cid)
                        if (byId != null) return byId
                    }
                }
            }
        } catch (_: Exception) {}

        // If direct query didn't return a phone number, try lookup / contact ID extraction
        try {
            val lastSegment = uri.lastPathSegment
            val id = lastSegment?.toLongOrNull()
            if (id != null) {
                // If it's a data ID
                val isData = uri.pathSegments.contains("data")
                if (isData) {
                    val dataUri = ContentUris.withAppendedId(ContactsContract.Data.CONTENT_URI, id)
                    context.contentResolver.query(
                        dataUri,
                        arrayOf(ContactsContract.Data.DATA1, ContactsContract.Data.CONTACT_ID, ContactsContract.Data.DISPLAY_NAME_PRIMARY),
                        null, null, null
                    )?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val num = cursor.getString(0)
                            val cid = cursor.getString(1)
                            val name = cursor.getString(2)
                            if (!num.isNullOrBlank()) {
                                return ResolvedCallTarget(number = num.trim(), contactId = cid, displayName = name)
                            }
                        }
                    }
                }

                // If it's a contact ID
                val byId = resolveCallTargetByContactId(context, id.toString())
                if (byId != null) return byId
            }

            // Try lookupContact
            val lookupUri = try { ContactsContract.Contacts.lookupContact(context.contentResolver, uri) } catch (_: Exception) { null }
            if (lookupUri != null) {
                val lookupId = lookupUri.lastPathSegment
                if (lookupId != null) {
                    val byId = resolveCallTargetByContactId(context, lookupId)
                    if (byId != null) return byId
                }
            }
        } catch (_: Exception) {}

        return null
    }

    private fun resolveCallTargetFromIntent(context: Context, intent: Intent): ResolvedCallTarget? {
        val data = intent.data
        val explicitAccountHandle: android.telecom.PhoneAccountHandle? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, android.telecom.PhoneAccountHandle::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE)
            }

        // 1. Direct extras
        val extraPhone = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER)
            ?: intent.getStringExtra("android.intent.extra.PHONE_NUMBER")
            ?: intent.getStringExtra("android.telecom.extra.CALL_BACK_NUMBER")
            ?: intent.getStringExtra("call_back_number")
            ?: intent.getStringExtra("phone")
            ?: intent.getStringExtra("phone_number")
            ?: intent.getStringExtra("number")
        val extraContactId = intent.getStringExtra("contact_id")

        if (!extraPhone.isNullOrBlank()) {
            return ResolvedCallTarget(extraPhone.trim(), extraContactId, accountHandle = explicitAccountHandle)
        }

        // 2. Data with tel: / sip: / voicemail: scheme
        if (data?.scheme == "tel" || data?.scheme == "sip" || data?.scheme == "voicemail") {
            val num = data.schemeSpecificPart?.let { Uri.decode(it) }?.trim()
            if (!num.isNullOrBlank()) {
                return ResolvedCallTarget(num, extraContactId, accountHandle = explicitAccountHandle)
            }
        }

        // 3. Data with content: scheme or other URI
        if (data != null) {
            val fromUri = resolveCallTargetFromUri(context, data)
            if (fromUri != null) {
                return ResolvedCallTarget(
                    number = fromUri.number,
                    contactId = extraContactId ?: fromUri.contactId,
                    displayName = fromUri.displayName,
                    accountHandle = explicitAccountHandle
                )
            }
        }

        // 4. Fallback by contact_id extra if number wasn't provided yet
        if (!extraContactId.isNullOrBlank()) {
            val byId = resolveCallTargetByContactId(context, extraContactId)
            if (byId != null) return byId.copy(accountHandle = explicitAccountHandle)
        }

        return null
    }

    private fun isDirectCallIntent(intent: Intent?): Boolean {
        if (intent == null) return false
        return when (intent.action) {
            Intent.ACTION_CALL, "android.intent.action.CALL_PRIVILEGED" -> true
            Intent.ACTION_DIAL -> intent.getBooleanExtra("android.intent.extra.CALL_NOW", false) ||
                intent.getBooleanExtra("direct_call", false)
            else -> false
        }
    }

    private fun tryHandleDirectCallIntentNow(intent: Intent?): Boolean {
        if (intent == null || showPlayPermissionsPage || !isDirectCallIntent(intent)) return false
        val data = intent.data
        if (data?.scheme == "voicemail" && data.schemeSpecificPart.isNullOrBlank()) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                val tm = getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                try {
                    val extras = Bundle()
                    val accountHandle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, android.telecom.PhoneAccountHandle::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE)
                    }
                    if (accountHandle != null) {
                        extras.putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, accountHandle)
                    }
                    tm?.placeCall(data, extras)
                    return true
                } catch (_: Throwable) {}
            }
            return false
        }
        val target = resolveCallTargetFromIntent(this, intent) ?: return false
        if (target.number.isBlank()) return false
        placeDirectCall(target.number, target.contactId, target.accountHandle)
        return true
    }

    private fun placeDirectCall(
        targetNumber: String,
        contactKey: String? = null,
        accountHandle: android.telecom.PhoneAccountHandle? = null
    ) {
        val cleanNumber = com.coolappstore.everdialer.by.svhp.controller.util.sanitizeDialNumber(targetNumber)
            .ifBlank { targetNumber.trim() }
        if (cleanNumber.isBlank()) return

        val prefs = GlobalContext.get().get<PreferenceManager>()
        val biometricType = prefs.getString(PreferenceManager.KEY_BIOMETRICS_TYPE, "") ?: ""
        val isCallGated = biometricType.isNotEmpty() && (
            prefs.shouldGateCallWithBiometric(cleanNumber) ||
                prefs.shouldGateOutgoingCallWithBiometric(cleanNumber) ||
                prefs.shouldGateUssdWithBiometric(cleanNumber)
            )
        val appLockEnabled = prefs.getBoolean(PreferenceManager.KEY_BIOMETRICS_APP_LOCK, false)
        val isAppGated = biometricType.isNotEmpty() && appLockEnabled && !isAppUnlocked

        if (isCallGated || isAppGated) {
            pendingDirectCallAction = {
                com.coolappstore.everdialer.by.svhp.controller.UssdRepository.grantOneShotAuth(cleanNumber)
                executeDirectCall(cleanNumber, contactKey, accountHandle)
            }
            if (isCallGated) {
                callAuthRequired = true
            }
            return
        }

        executeDirectCall(cleanNumber, contactKey, accountHandle)
    }

    private fun executeDirectCall(
        cleanNumber: String,
        contactKey: String?,
        accountHandle: android.telecom.PhoneAccountHandle? = null
    ) {
        val prefs = GlobalContext.get().get<PreferenceManager>()
        // If contactKey wasn't supplied, try finding the matching contact by phone number
        val resolvedKey = contactKey?.takeIf { it.isNotBlank() } ?: run {
            try {
                val contactsRepo = GlobalContext.get().get<IContactsRepository>()
                contactsRepo.getContactByNumber(cleanNumber)?.id
            } catch (_: Exception) { null }
        } ?: cleanNumber

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            if (accountHandle != null) {
                makeCall(this, cleanNumber, accountHandle)
            } else {
                placeCallHonoringContactSim(this, prefs, resolvedKey, cleanNumber) {
                    pendingSimPickerNumber = cleanNumber
                    showSimPicker = true
                }
            }
        } else {
            pendingExternalCallNumber = cleanNumber
            pendingExternalCallContactKey = resolvedKey
            pendingExternalCallAccountHandle = accountHandle
            requestCallPhonePermissionLauncher.launch(Manifest.permission.CALL_PHONE)
        }
    }

    private fun safeNavigate(
        navController: androidx.navigation.NavController,
        route: String,
        popUpToStart: Boolean = false
    ) {
        try {
            if (popUpToStart) {
                val startId = try {
                    navController.graph.findStartDestination().id
                } catch (_: IllegalStateException) {
                    null
                }
                navController.navigate(route) {
                    if (startId != null) {
                        popUpTo(startId) { saveState = true }
                    }
                    launchSingleTop = true
                }
            } else {
                navController.navigate(route)
            }
        } catch (e: IllegalArgumentException) {
            android.util.Log.w("EverDialerCall", "Ignoring unroutable navigation route=$route", e)
        } catch (e: IllegalStateException) {
            android.util.Log.w("EverDialerCall", "Ignoring navigation before graph ready route=$route", e)
        }
    }

    private fun handleIntent(intent: Intent?, navController: androidx.navigation.NavController) {
        intent ?: return
        android.util.Log.d("EverDialerCall", "handleIntent action=${intent.action} data=${intent.data}")
        val data = intent.data
        val action = intent.action

        if (standaloneMode == StandaloneAppMode.NONE &&
            (intent.getBooleanExtra("from_sms_notification", false) ||
                intent.getBooleanExtra("from_floating_sms", false))
        ) {
            val prefs = GlobalContext.get().get<PreferenceManager>()
            if (prefs.getBoolean(PreferenceManager.KEY_SMS_SEPARATE_APP, PreferenceManager.DEFAULT_SMS_SEPARATE_APP)) {
                val forward = Intent(intent).apply {
                    setClass(this@MainActivity, SmsActivity::class.java)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                startActivity(forward)
                return
            }
        }

        if (intent.getBooleanExtra("NAV_TO_RECENTS", false) && action != "com.coolappstore.everdialer.OPEN_CALL_LOGS_DETAIL") {
            safeNavigate(navController, RecentScreenDestination.route, popUpToStart = true)
            return
        }

        val smsAddressExtra = intent.getStringExtra("sms_address")?.trim()
        if (!smsAddressExtra.isNullOrBlank()) {
            safeNavigate(navController, SmsChatScreenDestination(threadId = -1L, address = smsAddressExtra, contactName = null).route)
            return
        }

        if (action == Intent.ACTION_SENDTO || action == Intent.ACTION_SEND) {
            val scheme = data?.scheme
            if (scheme == "sms" || scheme == "smsto" || scheme == "mms" || scheme == "mmsto") {
                val targetNumber = data.schemeSpecificPart
                    ?.substringBefore("?")
                    ?.let { Uri.decode(it) }
                    ?.trim() ?: ""
                if (targetNumber.isNotBlank()) {
                    safeNavigate(navController, SmsChatScreenDestination(threadId = -1L, address = targetNumber, contactName = null).route)
                    return
                }
            }
        }

        val launchSectionExtra = intent.getStringExtra(EXTRA_LAUNCH_ALIAS_SECTION)
        if (intent.component?.className?.contains("SmsLauncherAlias") == true || launchSectionExtra == SECTION_SMS) {
            if (navController.currentDestination?.route?.startsWith("sms_screen") != true) {
                safeNavigate(navController, SmsScreenDestination().route, popUpToStart = true)
            }
            return
        }

        if (intent.component?.className?.contains("ContactsLauncherAlias") == true || launchSectionExtra == SECTION_CONTACTS) {
            if (navController.currentDestination?.route?.startsWith("contact_screen") != true) {
                safeNavigate(navController, ContactScreenDestination.route, popUpToStart = true)
            }
            return
        }

        when (action) {
            "com.coolappstore.everdialer.OPEN_UPDATES" -> {
                safeNavigate(navController, UpdatesScreenDestination.route, popUpToStart = true)
            }
            "com.coolappstore.everdialer.OPEN_RECENTS" -> {
                safeNavigate(navController, RecentScreenDestination.route, popUpToStart = true)
            }
            com.coolappstore.everdialer.by.svhp.controller.vvm.VvmNotifier.ACTION_VIEW_VOICEMAIL -> {
                safeNavigate(navController, VoicemailScreenDestination.route, popUpToStart = true)
            }
            "com.coolappstore.everdialer.OPEN_CALL_LOGS_DETAIL" -> {
                val contactId = intent.getStringExtra("contact_id")?.takeIf { it.isNotBlank() && it != "null" }
                val phoneNumber = intent.getStringExtra("phone_number")?.takeIf { it.isNotBlank() && it != "null" }
                if (contactId != null || phoneNumber != null) {
                    safeNavigate(
                        navController,
                        CallLogDetailScreenDestination(contactId = contactId, phoneNumber = phoneNumber).route
                    )
                } else {
                    safeNavigate(navController, RecentScreenDestination.route, popUpToStart = true)
                }
            }
            Intent.ACTION_VIEW -> {
                val mimeType = intent.type
                if (mimeType == "vnd.android.cursor.dir/calls" ||
                    data?.toString()?.contains("call_log") == true ||
                    data?.toString()?.contains("calls") == true) {
                    safeNavigate(navController, RecentScreenDestination.route, popUpToStart = true)
                } else if (mimeType == "vnd.android.cursor.item/phone" ||
                    mimeType == "vnd.android.cursor.item/phone_v2" ||
                    intent.getBooleanExtra("android.intent.extra.CALL_NOW", false) ||
                    intent.getBooleanExtra("direct_call", false)) {
                    val target = resolveCallTargetFromIntent(this, intent)
                    if (target != null && target.number.isNotBlank()) {
                        placeDirectCall(target.number, target.contactId)
                    } else if (data?.scheme == "tel") {
                        val number = data.schemeSpecificPart?.let { Uri.decode(it) }?.trim() ?: ""
                        safeNavigate(navController, DialPadScreenDestination(initialNumber = number).route)
                    }
                } else if (data?.scheme == "tel") {
                    val number = data.schemeSpecificPart?.let { Uri.decode(it) }?.trim() ?: ""
                    safeNavigate(navController, DialPadScreenDestination(initialNumber = number).route)
                } else if (data?.toString()?.contains("contacts") == true ||
                    data?.toString()?.contains("com.android.contacts") == true ||
                    intent.hasExtra("contact_id")) {
                    val id = (data?.lastPathSegment ?: intent.getStringExtra("contact_id"))?.takeIf { it.isNotBlank() }
                    if (id == "contacts") {
                        safeNavigate(navController, ContactScreenDestination.route, popUpToStart = true)
                    } else if (id != null) {
                        safeNavigate(navController, ContactDetailsScreenDestination(contactId = id).route)
                    }
                } else if (data?.scheme in listOf("sms", "smsto", "mms", "mmsto")) {
                    val (address, text) = extractSmsData(intent)
                    if (!address.isNullOrBlank()) {
                        safeNavigate(
                            navController,
                            SmsChatScreenDestination(
                                threadId = -1L,
                                address = address,
                                initialText = text
                            ).route
                        )
                    } else {
                        safeNavigate(
                            navController,
                            SmsScreenDestination(
                                initialSharedText = text
                            ).route
                        )
                    }
                }
            }
            Intent.ACTION_SENDTO -> {
                val (address, text) = extractSmsData(intent)
                if (!address.isNullOrBlank()) {
                    safeNavigate(
                        navController,
                        SmsChatScreenDestination(
                            threadId = -1L,
                            address = address,
                            initialText = text
                        ).route
                    )
                } else {
                    safeNavigate(
                        navController,
                        SmsScreenDestination(
                            initialSharedText = text
                        ).route
                    )
                }
            }
            Intent.ACTION_SEND -> {
                val (address, text) = extractSmsData(intent)
                if (!address.isNullOrBlank()) {
                    safeNavigate(
                        navController,
                        SmsChatScreenDestination(
                            threadId = -1L,
                            address = address,
                            initialText = text
                        ).route
                    )
                } else {
                    safeNavigate(
                        navController,
                        SmsScreenDestination(
                            initialSharedText = text
                        ).route
                    )
                }
            }
            Intent.ACTION_DIAL -> {
                if (intent.getBooleanExtra("android.intent.extra.CALL_NOW", false) ||
                    intent.getBooleanExtra("direct_call", false)) {
                    val target = resolveCallTargetFromIntent(this, intent)
                    if (target != null && target.number.isNotBlank()) {
                        placeDirectCall(target.number, target.contactId, target.accountHandle)
                        return
                    }
                }
                if (data?.scheme == "tel") {
                    val number = data.schemeSpecificPart?.let { Uri.decode(it) }?.trim() ?: ""
                    safeNavigate(navController, DialPadScreenDestination(initialNumber = number).route)
                } else if (data != null) {
                    val target = resolveCallTargetFromUri(this, data)
                    if (target != null && target.number.isNotBlank()) {
                        safeNavigate(navController, DialPadScreenDestination(initialNumber = target.number).route)
                    }
                }
            }
            Intent.ACTION_CALL, "android.intent.action.CALL_PRIVILEGED" -> {
                if (data?.scheme == "voicemail" && data.schemeSpecificPart.isNullOrBlank()) {
                    tryHandleDirectCallIntentNow(intent)
                    return
                }
                val target = resolveCallTargetFromIntent(this, intent)
                android.util.Log.d("EverDialerCall", "external call intent action=$action data=$data target=$target")
                if (target != null && target.number.isNotBlank()) {
                    placeDirectCall(target.number, target.contactId, target.accountHandle)
                } else {
                    android.util.Log.w("EverDialerCall", "external call intent had no resolvable number, ignoring")
                }
            }
            Intent.ACTION_INSERT -> {
                val name = intent.getStringExtra(ContactsContract.Intents.Insert.NAME)
                val phone = intent.getStringExtra(ContactsContract.Intents.Insert.PHONE)
                safeNavigate(navController, ContactEditScreenDestination(initialName = name, initialPhone = phone).route)
            }
            Intent.ACTION_EDIT -> {
                val id = data?.lastPathSegment?.takeIf { it.isNotBlank() }
                if (id != null) {
                    safeNavigate(navController, ContactEditScreenDestination(contactId = id).route)
                }
            }
        }
    }

    private fun extractSmsData(intent: Intent): Pair<String?, String?> {
        val data = intent.data
        var address: String? = null
        var body: String? = null

        if (data != null && data.scheme in listOf("sms", "smsto", "mms", "mmsto")) {
            val ssp = data.schemeSpecificPart ?: ""
            val splitIndex = ssp.indexOf('?')
            address = if (splitIndex >= 0) {
                ssp.substring(0, splitIndex)
            } else {
                ssp
            }
            address = Uri.decode(address).trim()

            if (splitIndex >= 0 && splitIndex < ssp.length - 1) {
                val queryPart = ssp.substring(splitIndex + 1)
                for (param in queryPart.split('&')) {
                    val kv = param.split('=', limit = 2)
                    if (kv.isNotEmpty()) {
                        val key = Uri.decode(kv[0])
                        val value = if (kv.size > 1) Uri.decode(kv[1]) else ""
                        if (key.equals("body", ignoreCase = true) || key.equals("sms_body", ignoreCase = true)) {
                            body = value
                            break
                        }
                    }
                }
            }

            if (body == null && data.isHierarchical) {
                try {
                    body = data.getQueryParameter("body") ?: data.getQueryParameter("sms_body")
                } catch (_: Exception) {}
            }
        }

        if (address.isNullOrBlank()) {
            address = intent.getStringExtra("address")
                ?: intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER)
                ?: intent.getStringArrayExtra(Intent.EXTRA_EMAIL)?.firstOrNull()
        }

        if (body.isNullOrBlank()) {
            body = intent.getStringExtra(Intent.EXTRA_TEXT)
                ?: intent.getStringExtra("sms_body")
        }

        return Pair(address?.ifBlank { null }, body?.ifBlank { null })
    }

    fun requestDefaultDialer() {
        if (!DefaultDialerManager.isDefaultDialer(this)) {
            DefaultDialerManager.requestDefaultDialer(requestRoleLauncher, this)
        }
    }

    fun needsFullScreenIntentPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return false
        val nm = getSystemService(NotificationManager::class.java)
        return !nm.canUseFullScreenIntent()
    }

    private fun requestRequiredPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.WRITE_CALL_LOG,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.ANSWER_PHONE_CALLS
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        requestPermissionsLauncher.launch(permissions.toTypedArray())
    }

    override fun onResume() {
        super.onResume()
        synchronized(resumedActivities) {
            resumedActivities.add(this)
        }
        updateSmsForegroundState()
        try {
            val prefs = GlobalContext.get().getOrNull<PreferenceManager>()
            if (prefs != null) {
                if (com.coolappstore.everdialer.by.svhp.controller.util.AppLanguageManager.syncWithSystemAppLocale(this, prefs)) {
                    recreate()
                    return
                }
                com.coolappstore.everdialer.by.svhp.controller.util.syncDefaultSimFromSystem(this, prefs)
                if (standaloneMode != StandaloneAppMode.NONE) {
                    applyStandaloneTaskDescription(prefs)
                }
            }
        } catch (_: Throwable) {}
        if (standaloneMode == StandaloneAppMode.NONE &&
            DefaultDialerManager.isCallLogAccessAllowed(this) &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED
        ) {
            com.coolappstore.everdialer.by.svhp.controller.util.MissedCallBadgeManager.markMissedCallsAsReadAsync(this)
            try {
                GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.CallLogViewModel>()?.refreshIfStale()
            } catch (_: Throwable) {}
        }
    }

    override fun onPause() {
        super.onPause()
        synchronized(resumedActivities) {
            resumedActivities.remove(this)
        }
        updateSmsForegroundState()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            val prefs = org.koin.core.context.GlobalContext.get().get<PreferenceManager>()
            if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isEraseOnCloseEnabled(prefs)
            ) {
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.eraseStrangerSessionData(this, prefs)
            }
        } catch (_: Throwable) {}
        synchronized(resumedActivities) {
            resumedActivities.remove(this)
        }
        isThisActivityInSmsSection = false
        updateSmsForegroundState()
    }

    private var touchDownX = 0f
    private var touchDownY = 0f
    private var touchDownTime = 0L
    private var pendingTouchHapticFired = false
    private val touchSlop by lazy { android.view.ViewConfiguration.get(this).scaledTouchSlop }

    override fun dispatchTouchEvent(ev: android.view.MotionEvent?): Boolean {
        if (ev != null) {
            val prefs = try { org.koin.core.context.GlobalContext.get().get<PreferenceManager>() } catch (_: Throwable) { null }
            val touchOnlyEnabled = prefs?.getBoolean(PreferenceManager.KEY_HAPTIC_TOUCH_ONLY, false) == true
            val appHapticsEnabled = prefs?.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true) == true

            if (appHapticsEnabled) {
                when (ev.actionMasked) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        touchDownX = ev.x
                        touchDownY = ev.y
                        touchDownTime = ev.eventTime
                        pendingTouchHapticFired = false
                        if (touchOnlyEnabled) {
                            val strength = prefs?.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light"
                            val customIntensity = prefs?.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f) ?: 0.5f
                            com.coolappstore.everdialer.by.svhp.view.components.performAppHaptic(this, strength, customIntensity, fromDirectTouch = true)
                            pendingTouchHapticFired = true
                        }
                    }
                    android.view.MotionEvent.ACTION_MOVE -> {
                        val dx = ev.x - touchDownX
                        val dy = ev.y - touchDownY
                        if (dx * dx + dy * dy > touchSlop * touchSlop) {
                            pendingTouchHapticFired = true // marked moved/scrolling so tap haptic won't fire on UP
                        }
                    }
                    android.view.MotionEvent.ACTION_UP -> {
                        if (!pendingTouchHapticFired) {
                            val dx = ev.x - touchDownX
                            val dy = ev.y - touchDownY
                            if (dx * dx + dy * dy <= touchSlop * touchSlop) {
                                val strength = prefs?.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light"
                                val customIntensity = prefs?.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f) ?: 0.5f
                                com.coolappstore.everdialer.by.svhp.view.components.performAppHaptic(this, strength, customIntensity, fromDirectTouch = true)
                            }
                        }
                    }
                    android.view.MotionEvent.ACTION_CANCEL -> {
                        pendingTouchHapticFired = true
                    }
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    companion object {
        const val EXTRA_LAUNCH_ALIAS_SECTION = "extra_launch_alias_section"
        const val SECTION_SMS = "sms"
        const val SECTION_CONTACTS = "contacts"

        private val resumedActivities = mutableSetOf<MainActivity>()

        private fun updateSmsForegroundState() {
            synchronized(resumedActivities) {
                isAppInForeground = resumedActivities.isNotEmpty()
                isCurrentRouteSmsSection = resumedActivities.any { it.isThisActivityInSmsSection }
            }
        }

        @Volatile
        var isAppInForeground: Boolean = false
            private set

        @Volatile
        var isCurrentRouteSmsSection: Boolean = false
            private set

        val isSmsSectionActive: Boolean
            get() = synchronized(resumedActivities) {
                resumedActivities.any { it.isThisActivityInSmsSection }
            }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@androidx.compose.runtime.Composable
private fun RailItem(
    selected: Boolean,
    icon: @androidx.compose.runtime.Composable (selected: Boolean) -> Unit,
    label: String,
    paddingStart: androidx.compose.ui.unit.Dp = 0.dp,
    paddingEnd: androidx.compose.ui.unit.Dp = 0.dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    val bgColor = if (selected)
        androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
    else
        androidx.compose.ui.graphics.Color.Transparent
    val contentColor = if (selected)
        androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer
    else
        androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant

    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(selected) {
        if (selected) {
            try {
                bringIntoViewRequester.bringIntoView()
            } catch (_: Throwable) {}
        }
    }

    androidx.compose.foundation.layout.Column(
        modifier = androidx.compose.ui.Modifier
            .bringIntoViewRequester(bringIntoViewRequester)
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(start = paddingStart, end = paddingEnd, top = 4.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val railRoundness = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current.value.coerceAtLeast(0f)
        Box(
            modifier = androidx.compose.ui.Modifier
                .size(width = 56.dp, height = 32.dp)
                .clip(RoundedCornerShape((railRoundness * (16f / 28f)).dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides contentColor
            ) {
                icon(selected)
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = androidx.compose.ui.Modifier.fillMaxWidth()
        )
    }
}

@androidx.compose.runtime.Composable
private fun RailVerticalScrollIndicator(
    scrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val primaryColor = MaterialTheme.colorScheme.primary

    val indicatorColor = remember(primaryColor, isDark) {
        val argb = primaryColor.toArgb()
        val hsl = FloatArray(3)
        androidx.core.graphics.ColorUtils.colorToHSL(argb, hsl)
        if (isDark) {
            hsl[2] = hsl[2].coerceAtLeast(0.72f)
        } else {
            hsl[2] = hsl[2].coerceAtMost(0.38f)
        }
        Color(androidx.core.graphics.ColorUtils.HSLToColor(hsl))
    }

    val trackColor = if (isDark) {
        Color.White.copy(alpha = 0.18f)
    } else {
        Color.Black.copy(alpha = 0.12f)
    }

    val railIndicatorRoundness = com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    val indicatorPillShape = RoundedCornerShape((railIndicatorRoundness * (12f / 28f)).dp)
    val trackHeight = 44.dp
    val trackWidth = 3.5.dp

    val viewport = scrollState.viewportSize.toFloat()
    val total = (scrollState.maxValue + scrollState.viewportSize).toFloat()
    val visibleRatio = if (total > 0f) (viewport / total).coerceIn(0.2f, 0.8f) else 0.5f
    val thumbHeight = trackHeight * visibleRatio
    val maxTravel = trackHeight - thumbHeight
    val scrollFraction = if (scrollState.maxValue > 0) {
        (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val thumbOffset = maxTravel * scrollFraction
    val animatedOffset by animateDpAsState(
        targetValue = thumbOffset,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "railIndicatorThumbOffset"
    )

    Surface(
        shape = indicatorPillShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 4.dp,
        tonalElevation = 2.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .width(trackWidth)
                    .height(trackHeight)
                    .clip(indicatorPillShape)
                    .background(trackColor)
                    .pointerInput(scrollState.maxValue) {
                        detectTapGestures { tapOffset ->
                            if (scrollState.maxValue > 0 && size.height > 0) {
                                val targetFraction = (tapOffset.y / size.height.toFloat()).coerceIn(0f, 1f)
                                coroutineScope.launch {
                                    scrollState.animateScrollTo((targetFraction * scrollState.maxValue).toInt())
                                }
                            }
                        }
                    }
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = animatedOffset)
                        .width(trackWidth)
                        .height(thumbHeight)
                        .clip(indicatorPillShape)
                        .background(indicatorColor)
                )
            }
        }
    }
}

private class RotationReads {
    var lastReadMs = 0L
    val wakeups = kotlinx.coroutines.channels.Channel<Unit>(kotlinx.coroutines.channels.Channel.CONFLATED)
}

private const val ROTATION_PERIOD_MS = 14_000L
private const val ROTATION_IDLE_STOP_MS = 500L

private fun rotationAngleAt(timeMs: Long) = (timeMs % ROTATION_PERIOD_MS) / ROTATION_PERIOD_MS.toFloat() * 360f
