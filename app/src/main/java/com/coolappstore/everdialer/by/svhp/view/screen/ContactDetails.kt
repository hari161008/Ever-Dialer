package com.coolappstore.everdialer.by.svhp.view.screen

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.provider.ContactsContract
import android.telecom.TelecomManager
import android.media.RingtoneManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.coolappstore.everdialer.by.svhp.modal.data.getPhoneTypeLabel
import com.coolappstore.everdialer.by.svhp.modal.data.ContactAccountInfo
import com.coolappstore.everdialer.by.svhp.modal.data.ContactPhone
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ramcosta.composedestinations.generated.destinations.CallLogDetailScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactEditScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactInfoSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CustomBackgroundPickerScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecordingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsChatScreenDestination
import androidx.lifecycle.viewmodel.compose.viewModel
import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.view.WindowManager
import androidx.compose.ui.platform.LocalView
import com.coolappstore.everdialer.by.svhp.view.components.DialpadBackgroundLayer
import java.io.File
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.components.findMatchingRecording
import com.coolappstore.everdialer.by.svhp.view.components.NavBarVisibilityState
import com.coolappstore.everdialer.by.svhp.view.components.ContactPfpPreviewDialog
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.CallLogViewModel
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.NoteManager
import com.coolappstore.everdialer.by.svhp.controller.util.QrCodeUtils
import com.coolappstore.everdialer.by.svhp.controller.util.makeCall
import com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot
import com.coolappstore.everdialer.by.svhp.controller.util.placeCallWithSimPreference
import com.coolappstore.everdialer.by.svhp.controller.util.placeCallWithContactSimPreference
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.Videocam
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.rememberVideoCallLauncher
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import com.coolappstore.everdialer.by.svhp.controller.util.WHATSAPP_PACKAGES
import com.coolappstore.everdialer.by.svhp.controller.util.isAnyPackageInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isWhatsAppInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isWhatsAppBusinessInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isTelegramInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isGoogleMeetInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isTruecallerInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.getWhatsAppIcon
import com.coolappstore.everdialer.by.svhp.controller.util.getWhatsAppBusinessIcon
import com.coolappstore.everdialer.by.svhp.controller.util.getTelegramIcon
import com.coolappstore.everdialer.by.svhp.controller.util.getGoogleMeetIcon
import com.coolappstore.everdialer.by.svhp.controller.util.getTruecallerIcon
import com.coolappstore.everdialer.by.svhp.controller.util.openWhatsAppChat
import com.coolappstore.everdialer.by.svhp.controller.util.openWhatsAppBusinessChat
import com.coolappstore.everdialer.by.svhp.controller.util.openTelegramChat
import com.coolappstore.everdialer.by.svhp.controller.util.openTruecaller
import com.coolappstore.everdialer.by.svhp.controller.util.startWhatsAppVoiceCall
import com.coolappstore.everdialer.by.svhp.controller.util.startWhatsAppBusinessVoiceCall
import com.coolappstore.everdialer.by.svhp.controller.util.startWhatsAppVideoCall
import com.coolappstore.everdialer.by.svhp.controller.util.startWhatsAppBusinessVideoCall
import com.coolappstore.everdialer.by.svhp.controller.util.startTelegramVoiceCall
import com.coolappstore.everdialer.by.svhp.controller.util.startTelegramVideoCall
import com.coolappstore.everdialer.by.svhp.controller.util.startGoogleMeetVoiceCall
import com.coolappstore.everdialer.by.svhp.controller.util.startGoogleMeetVideoCall
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import androidx.activity.compose.BackHandler
import androidx.navigation.NavController
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinActivityViewModel
import org.koin.compose.koinInject
import com.coolappstore.everdialer.by.svhp.controller.util.numbersLikelyMatch
import com.coolappstore.everdialer.by.svhp.controller.util.deduplicatePhoneNumbers
import com.coolappstore.everdialer.by.svhp.controller.util.ContactRingtoneUtils
import com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager
import androidx.compose.material.icons.outlined.Block

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun ContactDetailsScreen(
    contactId: String? = null,
    phoneNumber: String? = null,
    navController: NavController,
    navigator: DestinationsNavigator
) {
    val contactsViewModel: ContactsViewModel = koinActivityViewModel()
    val callLogViewModel: CallLogViewModel = koinActivityViewModel()

    val contacts by contactsViewModel.allContacts.collectAsState()
    val displayedContacts by contactsViewModel.displayedContacts.collectAsState()
    val allLogs by callLogViewModel.allCallLogs.collectAsState()
    val allRecordings by AppFeatures.rememberRecordings()

    val contact = remember(contactId, phoneNumber, contacts, displayedContacts) {
        if (contactId != null && contactId != "null") {
            contacts.find { it.id == contactId } ?: displayedContacts.find { it.id == contactId }
        }
        else if (phoneNumber != null) {
            // numbersLikelyMatch: exact digit match always counts, and a suffix match (needed so
            // a contact saved with a country code, e.g. "+917875551234", still resolves from the
            // plain call-log number "7875551234", including across a contact's other saved
            // numbers) is only trusted when both numbers are long enough to be real phone
            // numbers. A previous `.contains()` check here matched any saved number that merely
            // contained the dialed digits as a substring anywhere — e.g. dialing the short code
            // "787" or "875" would wrongly match a saved contact like "7875XXXXXX".
            contacts.find { c ->
                c.phoneNumbers.any { n -> numbersLikelyMatch(phoneNumber, n) }
            }
        }
        else null
    }

    val displayPhone = phoneNumber ?: contact?.phoneNumbers?.firstOrNull() ?: "Unknown"
    val displayName = contact?.name ?: phoneNumber ?: "Unknown"
    val context = LocalContext.current
    val telecomManager = remember { context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager }
    val prefs = koinInject<PreferenceManager>()
    val simPref = remember { prefs.getInt(PreferenceManager.KEY_DEFAULT_SIM, prefs.getDefaultSimIndexDefault()) }

    var showSimPicker by remember { mutableStateOf(false) }
    var showNumberPicker by remember { mutableStateOf(false) }
    var pendingNumber by remember { mutableStateOf<String?>(null) }
    var showQrDialog by remember { mutableStateOf(false) }
    // "Add to Home Screen": pick-a-number step (only shown when the contact has 2+ numbers),
    // then the open-info-vs-call-directly step, before actually pinning the shortcut.
    var showShortcutNumberPicker by remember { mutableStateOf(false) }
    var showShortcutActionPicker by remember { mutableStateOf(false) }
    var pendingShortcutNumber by remember { mutableStateOf<String?>(null) }
    var showDescriptionEditor by remember { mutableStateOf(false) }
    var editingTargetAccount by remember { mutableStateOf<ContactAccountInfo?>(null) }
    var editingInitialDescription by remember { mutableStateOf("") }
    var contactAccounts by remember { mutableStateOf<List<ContactAccountInfo>>(emptyList()) }
    var accountsRefreshTrigger by remember { mutableStateOf(0) }
    var selectedVisibilityAccount by remember { mutableStateOf<ContactAccountInfo?>(null) }
    var showVisibilityDialog by remember { mutableStateOf(false) }
    var showDescriptionOverflowMenu by remember { mutableStateOf(false) }

    LaunchedEffect(contact?.id, accountsRefreshTrigger) {
        val cid = contact?.id
        if (cid != null && cid != "0" && cid != "null") {
            contactAccounts = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                contactsViewModel.getContactAccounts(cid)
            }
        } else {
            contactAccounts = emptyList()
        }
    }
    var showNoteEditor by remember { mutableStateOf(false) }
    var showMoveDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showBlockConfirm by remember { mutableStateOf(false) }
    var showChooseSimDialog by remember { mutableStateOf(false) }
    var showBackgroundPfpChoiceDialog by remember { mutableStateOf(false) }
    var showPfpPreview by remember { mutableStateOf(false) }
    var pfpTransformOrigin by remember { mutableStateOf(TransformOrigin(0.5f, 0.28f)) }
    // Contact Info → "Ringtone" — per-contact custom ringtone (ContactsContract CUSTOM_RINGTONE),
    // same mechanism the system Contacts app and Telecom's incoming-call ringer use. Bumped after
    // the ringtone picker returns so the current-value query below re-runs.
    var ringtoneVersion by remember { mutableStateOf(0) }
    var showChooseDefaultNumberDialog by remember { mutableStateOf(false) }
    // "chat_app" for the Social card's WhatsApp/Telegram quick-action popup: null when hidden,
    // otherwise "whatsapp" or "telegram" to say which app's Chat/Voice Call/Video Call sheet to show.
    var showAppQuickActions by remember { mutableStateOf<String?>(null) }
    // Respect Settings → Appearance → "Context Menu Elements" (Contacts section) customization
    // so the actions shown here always match what's configured for the contact's context menu.
    val settingsVer by prefs.settingsChanged.collectAsState()
    val pfpSizeFraction = remember(settingsVer) {
        prefs.getContactInfoPfpSize()
    }
    val pfpShapeSetting = remember(settingsVer) {
        prefs.getSelectedPfpShape()
    }
    val contactAvatarConfig = com.coolappstore.everdialer.by.svhp.view.components.rememberAvatarDisplayConfig(
        prefs,
        settingsVer,
        PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE,
        PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE_ANIMATE
    )
    val pfpShapeKeys = remember(pfpShapeSetting) {
        com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry.parseShapeKeys(pfpShapeSetting)
    }
    val effectivePfpShapeKey = remember(pfpShapeKeys, displayName) {
        if (pfpShapeKeys.size <= 1) pfpShapeKeys.firstOrNull() ?: "circle"
        else pfpShapeKeys[kotlin.math.abs(displayName.hashCode()) % pfpShapeKeys.size]
    }
    val isFullWidthSquare = effectivePfpShapeKey == "square" && pfpSizeFraction >= 0.99f
    val pfpShape = remember(effectivePfpShapeKey, pfpSizeFraction, isFullWidthSquare) {
        when {
            isFullWidthSquare -> RoundedCornerShape(0.dp)
            effectivePfpShapeKey == "circle" -> CircleShape
            effectivePfpShapeKey == "square" -> RoundedCornerShape((28 * (pfpSizeFraction / 0.50f).coerceIn(0.5f, 1.5f)).dp)
            else -> com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry.getShape(effectivePfpShapeKey)
        }
    }
    val pfpSizeDp = prefs.calculateContactInfoPfpSizeDp(pfpSizeFraction)
    val selectedAppIcon = remember(settingsVer) {
        prefs.getString(com.coolappstore.everdialer.by.svhp.view.screen.settings.KEY_SELECTED_APP_ICON, "default") ?: "default"
    }
    val callIconRes = remember(selectedAppIcon) {
        com.coolappstore.everdialer.by.svhp.view.screen.settings.getAppIconPhoneVectorRes(selectedAppIcon)
    }
    val sim1Color = remember(settingsVer) { Color(prefs.getInt(PreferenceManager.KEY_SIM1_COLOR, PreferenceManager.DEFAULT_SIM1_COLOR)) }
    val sim2Color = remember(settingsVer) { Color(prefs.getInt(PreferenceManager.KEY_SIM2_COLOR, PreferenceManager.DEFAULT_SIM2_COLOR)) }
    val hasTwoSims = remember(settingsVer) {
        prefs.getActiveSimCount() >= 2 || run {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            try { (tm?.callCapablePhoneAccounts?.size ?: 0) >= 2 } catch (_: Throwable) { false }
        }
    }
    val headerBgType = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_CONTACT_HEADER_BG_TYPE, "none") ?: "none" }
    val headerBgPath = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_CONTACT_HEADER_BG_PATH, "") ?: "" }
    val headerBgFile = remember(headerBgPath) { if (headerBgPath.isNotEmpty()) File(headerBgPath) else null }
    val hasCustomHeader = (headerBgType == "wallpaper") || ((headerBgType == "picture" || headerBgType == "video") && headerBgFile != null && headerBgFile.exists())
    val headerBgZoom = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_ZOOM, 1f) }
    val headerBgPanX = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_PAN_X, 0f) }
    val headerBgPanY = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_PAN_Y, 0f) }
    val headerBgDim = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_DIM, 0f) }
    val headerBgBlur = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_BLUR, 0f) }
    val headerBgVideoSpeed = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_VIDEO_SPEED, 1.0f) }

    val infoBgType = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_CONTACT_INFO_BG_TYPE, "none") ?: "none" }
    val infoBgPath = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_CONTACT_INFO_BG_PATH, "") ?: "" }
    val infoBgFile = remember(infoBgPath) { if (infoBgPath.isNotEmpty()) File(infoBgPath) else null }
    val hasCustomPageBg = (infoBgType == "wallpaper") || ((infoBgType == "picture" || infoBgType == "video") && infoBgFile != null && infoBgFile.exists())
    val infoBgZoom = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_ZOOM, 1f) }
    val infoBgPanX = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_PAN_X, 0f) }
    val infoBgPanY = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_PAN_Y, 0f) }
    val infoBgDim = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_DIM, 0f) }
    val infoBgBlur = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_BLUR, 0f) }
    val infoBgVideoSpeed = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_VIDEO_SPEED, 1.0f) }

    val view = LocalView.current
    val isPageWallpaper = (hasCustomPageBg && infoBgType == "wallpaper") || (hasCustomHeader && headerBgType == "wallpaper")
    android.util.Log.d("WALLPAPER_TEST", "ContactDetails: hasCustomPageBg=$hasCustomPageBg, infoBgType='$infoBgType', headerBgType='$headerBgType', isPageWallpaper=$isPageWallpaper")
    DisposableEffect(isPageWallpaper) {
        val activity = view.context as? Activity
        com.coolappstore.everdialer.by.svhp.controller.util.WallpaperWindowManager.setWallpaperActive(
            activity,
            "ContactDetails",
            isPageWallpaper
        )
        onDispose {
            com.coolappstore.everdialer.by.svhp.controller.util.WallpaperWindowManager.setWallpaperActive(
                activity,
                "ContactDetails",
                false
            )
        }
    }

    var showCallLongPressMenu by remember { mutableStateOf(false) }
    var showTextLongPressMenu by remember { mutableStateOf(false) }
    var pendingTextAction by remember { mutableStateOf<String?>(null) }
    var pendingSimSlotToCall by remember { mutableStateOf<Int?>(null) }
    val hideDuplicateNumbers = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_HIDE_DUPLICATE_NUMBERS_IN_CONTACT, true)
    }
    val contactSimKey = contact?.id ?: phoneNumber ?: displayPhone
    val contactSimChoice = remember(settingsVer, contactSimKey) { prefs.getContactSimChoice(contactSimKey) }
    // Contact Info → "Choose Default Number" — per-contact override of which saved number the
    // header call button dials directly, for contacts saved with 2+ numbers (skips the number
    // picker once set). Same keying as contactSimKey, so it travels with the same contact.
    val contactDefaultNumber = remember(settingsVer, contactSimKey) { prefs.getContactDefaultNumber(contactSimKey) }
        .takeIf { number -> contact != null && number != null && contact.phoneNumbers.contains(number) }

    val contactPhoneNumbers = remember(contact, hideDuplicateNumbers, contactDefaultNumber) {
        val raw = contact?.phoneNumbers?.filter { it.isNotBlank() } ?: emptyList()
        val list = if (hideDuplicateNumbers) deduplicatePhoneNumbers(raw) else raw
        if (contactDefaultNumber != null && contactDefaultNumber in list) {
            listOf(contactDefaultNumber) + (list - contactDefaultNumber)
        } else {
            list
        }
    }

    val contactInfoOrder = remember(settingsVer) {
        prefs.getContactInfoOrder()
    }
    val showQuickActions = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_QUICK_ACTIONS, true) }
    val showContactInfo = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CONTACT_INFO, true) }
    val showSocial = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_SOCIAL, true) }
    val showDescription = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_DESCRIPTION, true) }
    val showNotes = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_NOTES, true) }
    val showEvents = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_EVENTS, true) }
    val showRecentActivity = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_RECENT_ACTIVITY, true) }
    val showChooseSim = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CHOOSE_SIM, true) }
    val showCallingBackgrounds = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CALLING_BACKGROUNDS, true) }
    val showRingtone = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_RINGTONE, true) }
    val showChooseDefaultNumber = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CHOOSE_DEFAULT_NUMBER, true) }
    val showSavedIn = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_SAVED_IN, true) }
    val showContactInfoSettings = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CONTACT_INFO_SETTINGS, true) }

    // All this contact's saved numbers, so the Social card can offer a choice when there's more
    // than one (e.g. one saved with a country code, one without) instead of always defaulting to
    // the first saved number — which could be one that isn't actually registered on that app.
    val socialNumbers = remember(contactPhoneNumbers, phoneNumber) {
        contactPhoneNumbers.takeIf { it.isNotEmpty() }
            ?: listOfNotNull(phoneNumber?.takeIf { it.isNotBlank() })
    }
    // App tapped in the Social card but still awaiting a number pick (only used when the contact
    // has 2+ numbers); null once a number has been picked (or there was only one to begin with).
    var pendingSocialApp by remember { mutableStateOf<String?>(null) }
    var socialSelectedNumber by remember { mutableStateOf<String?>(null) }

    val whatsAppInstalled = remember(context) { isWhatsAppInstalled(context) }
    val whatsAppBusinessInstalled = remember(context) { isWhatsAppBusinessInstalled(context) }
    val telegramInstalled = remember(context) { isTelegramInstalled(context) }
    val meetInstalled = remember(context) { isGoogleMeetInstalled(context) }
    val truecallerInstalled = remember(context) { isTruecallerInstalled(context) }
    val linkedInInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isLinkedInInstalled(context) }
    val signalInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.SIGNAL_PACKAGE) }
    val viberInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.VIBER_PACKAGE) }
    val skypeInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.SKYPE_PACKAGE) }
    val wechatInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.WECHAT_PACKAGE) }
    val lineInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.LINE_PACKAGE) }
    val imoInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.IMO_PACKAGE) }
    val zoomInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.ZOOM_PACKAGE) }
    val discordInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.DISCORD_PACKAGE) }
    val instagramInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.INSTAGRAM_PACKAGE) }
    val messengerInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.MESSENGER_PACKAGE) }
    val snapchatInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.SNAPCHAT_PACKAGE) }
    val xInstalled = remember(context) { com.coolappstore.everdialer.by.svhp.controller.util.isPackageInstalled(context, com.coolappstore.everdialer.by.svhp.controller.util.X_TWITTER_PACKAGE) }

    val hasAnySocialApp = whatsAppInstalled || whatsAppBusinessInstalled || telegramInstalled || meetInstalled ||
        truecallerInstalled || signalInstalled || viberInstalled || skypeInstalled || wechatInstalled ||
        lineInstalled || imoInstalled || zoomInstalled || discordInstalled || instagramInstalled ||
        messengerInstalled || snapchatInstalled || xInstalled || true

    val whatsAppIcon = remember(context, whatsAppInstalled) { if (whatsAppInstalled) getWhatsAppIcon(context) else null }
    val whatsAppBusinessIcon = remember(context, whatsAppBusinessInstalled) { if (whatsAppBusinessInstalled) getWhatsAppBusinessIcon(context) else null }
    val telegramIcon = remember(context, telegramInstalled) { if (telegramInstalled) getTelegramIcon(context) else null }
    val meetIcon = remember(context, meetInstalled) { if (meetInstalled) getGoogleMeetIcon(context) else null }
    val truecallerIcon = remember(context, truecallerInstalled) { if (truecallerInstalled) getTruecallerIcon(context) else null }
    val linkedInIcon = remember(context, linkedInInstalled) { if (linkedInInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getLinkedInIcon(context) else null }
    val signalIcon = remember(context, signalInstalled) { if (signalInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.SIGNAL_PACKAGE) else null }
    val viberIcon = remember(context, viberInstalled) { if (viberInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.VIBER_PACKAGE) else null }
    val skypeIcon = remember(context, skypeInstalled) { if (skypeInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.SKYPE_PACKAGE) else null }
    val wechatIcon = remember(context, wechatInstalled) { if (wechatInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.WECHAT_PACKAGE) else null }
    val lineIcon = remember(context, lineInstalled) { if (lineInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.LINE_PACKAGE) else null }
    val imoIcon = remember(context, imoInstalled) { if (imoInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.IMO_PACKAGE) else null }
    val zoomIcon = remember(context, zoomInstalled) { if (zoomInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.ZOOM_PACKAGE) else null }
    val discordIcon = remember(context, discordInstalled) { if (discordInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.DISCORD_PACKAGE) else null }
    val instagramIcon = remember(context, instagramInstalled) { if (instagramInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.INSTAGRAM_PACKAGE) else null }
    val messengerIcon = remember(context, messengerInstalled) { if (messengerInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.MESSENGER_PACKAGE) else null }
    val snapchatIcon = remember(context, snapchatInstalled) { if (snapchatInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.SNAPCHAT_PACKAGE) else null }
    val xIcon = remember(context, xInstalled) { if (xInstalled) com.coolappstore.everdialer.by.svhp.controller.util.getAppIconCached(context, com.coolappstore.everdialer.by.svhp.controller.util.X_TWITTER_PACKAGE) else null }

    val videoCallLauncher = rememberVideoCallLauncher()
    val videoCallTarget = contactDefaultNumber
        ?: contactPhoneNumbers.firstOrNull()
        ?: phoneNumber?.takeIf { it.isNotBlank() && it != "Unknown" }
        ?: displayPhone.takeIf { it != "Unknown" }
        ?: ""

    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }

    val hasCustomBg = hasCustomPageBg || hasCustomHeader
    val customBgLuminance = remember(settingsVer, hasCustomPageBg, hasCustomHeader, infoBgType, headerBgType, infoBgFile, headerBgFile, infoBgDim, headerBgDim, isDark) {
        if (hasCustomBg) {
            val effectiveDim = if (hasCustomPageBg) infoBgDim else headerBgDim
            val effectiveType = if (hasCustomPageBg) infoBgType else headerBgType
            val effectiveFile = if (hasCustomPageBg) infoBgFile else headerBgFile
            if (effectiveType == "wallpaper") {
                com.coolappstore.everdialer.by.svhp.controller.util.BackgroundMediaManager.getWallpaperLuminance(context, effectiveDim)
            } else if (effectiveFile != null && effectiveFile.exists()) {
                com.coolappstore.everdialer.by.svhp.controller.util.BackgroundMediaManager.getOrCalculateDialpadLuminance(prefs, effectiveFile, effectiveType == "video", effectiveDim)
            } else {
                if (isDark) 0.15f else 0.85f
            }
        } else {
            if (isDark) 0.15f else 0.85f
        }
    }
    val isCustomBgBright = hasCustomBg && customBgLuminance > 0.48f
    val contactInfoActionKeys = remember(settingsVer) {
        val base = com.coolappstore.everdialer.by.svhp.controller.util.ContextMenuPrefs.resolvedKeys(
            prefs,
            com.coolappstore.everdialer.by.svhp.controller.util.ContextMenuPrefs.SECTION_CONTACTS,
            listOf("select", "view_contact", "edit_contact", "copy_number", "share_contact", "move_contact", "toggle_favorite", "fake_call", "delete_contact")
        ).filter { it in setOf("copy_number", "share_contact", "move_contact", "delete_contact") }
        val copyIdx = base.indexOf("copy_number")
        val shareIdx = base.indexOf("share_contact")
        val moveIdx = base.indexOf("move_contact")
        base.toMutableList().apply {
            if (copyIdx >= 0) add(copyIdx + 1, "video_call") else add(0, "video_call")
            val adjShareIdx = indexOf("share_contact")
            val adjMoveIdx = indexOf("move_contact")
            when {
                adjShareIdx >= 0 -> add(adjShareIdx + 1, "search_web")
                adjMoveIdx >= 0 -> add(adjMoveIdx, "search_web")
                else -> add("search_web")
            }
        }
    }

    val callLogRepo: com.coolappstore.everdialer.by.svhp.modal.`interface`.ICallLogRepository = koinInject()
    val groupedFallbackLogs = remember(contact, phoneNumber, allLogs) {
        allLogs.filter { log ->
            (contact != null && (log.contactId == contact.id ||
                contact.phoneNumbers.any { n -> numbersLikelyMatch(log.number, n) })) ||
            (phoneNumber != null && numbersLikelyMatch(log.number, phoneNumber))
        }
    }
    var contactLogs by remember(contact, phoneNumber, allLogs) {
        mutableStateOf(groupedFallbackLogs)
    }
    LaunchedEffect(contact, phoneNumber, allLogs, settingsVer) {
        val showBlockedInLogs = prefs.getBoolean(PreferenceManager.KEY_SHOW_BLOCKED_CALLS_IN_CALL_LOGS, false)
        val numbers = buildList {
            contact?.phoneNumbers?.forEach { if (it.isNotBlank()) add(it) }
            if (!phoneNumber.isNullOrBlank() && phoneNumber != "null") add(phoneNumber)
        }
        val individual = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            callLogRepo.getIndividualCallLogsForContact(
                contactId = contact?.id ?: contactId?.takeIf { it.isNotBlank() && it != "null" },
                phoneNumbers = numbers
            ).filter { showBlockedInLogs || it.type != android.provider.CallLog.Calls.BLOCKED_TYPE }
        }
        contactLogs = individual
    }

    val isFavorite = contact?.isFavorite ?: false
    val blockedVer by BlockedNumbersManager.blockedStateVersion.collectAsState()
    val isContactBlocked = remember(settingsVer, blockedVer, contact, phoneNumber) {
        if (contact != null) {
            contact.phoneNumbers.any { BlockedNumbersManager.isBlocked(context, prefs, it) }
        } else if (phoneNumber != null && phoneNumber != "Unknown") {
            BlockedNumbersManager.isBlocked(context, prefs, phoneNumber)
        } else false
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var selectedNumberForMenu by remember { mutableStateOf<String?>(null) }
    var selectedEmailForMenu by remember { mutableStateOf<String?>(null) }
    var selectedAddressForMenu by remember { mutableStateOf<String?>(null) }
    var showAddContactChoiceDialog by remember { mutableStateOf(false) }

    var editingNumberValue by remember { mutableStateOf<String?>(null) }
    var originalNumberValue by remember { mutableStateOf<String?>(null) }
    var editingEmailValue by remember { mutableStateOf<String?>(null) }
    var originalEmailValue by remember { mutableStateOf<String?>(null) }
    var editingAddressValue by remember { mutableStateOf<String?>(null) }
    var originalAddressValue by remember { mutableStateOf<String?>(null) }

    // Contact Info → "Ringtone" — per-contact custom ringtone, read asynchronously from Contacts
    // provider in IO dispatcher so it never hitches or lags the UI during screen entry.
    val contactRingtoneUri by produceState<Uri?>(initialValue = null, contact?.id, ringtoneVersion) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            contact?.id?.let { ContactRingtoneUtils.getCustomRingtoneUri(context, it) }
        }
    }
    val contactRingtoneLabel by produceState(initialValue = "Default (System Ringtone)", contactRingtoneUri) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            ContactRingtoneUtils.ringtoneLabel(context, contactRingtoneUri)
        }
    }
    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            val hasPickedExtra = result.data?.hasExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI) == true
            @Suppress("DEPRECATION")
            val pickedUri = if (hasPickedExtra) result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI) else null
            val toStore: Uri? = when {
                !hasPickedExtra -> Uri.EMPTY // "Silent" chosen → explicitly silent
                pickedUri == null || pickedUri == defaultUri -> null // "Default" chosen → clear custom ringtone
                else -> pickedUri
            }
            contact?.let { c ->
                ContactRingtoneUtils.setCustomRingtoneUri(context, c.id, toStore)
                ringtoneVersion++
            }
        }
    }
    fun openRingtonePicker() {
        val id = contact?.id ?: return
        val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        val existingUri = when (contactRingtoneUri) {
            null -> defaultUri // nothing custom set yet → highlight "Default" instead of "Silent"
            Uri.EMPTY -> Uri.EMPTY // explicitly silent → highlight "Silent"
            else -> contactRingtoneUri
        }
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, defaultUri)
            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
        }
        ringtonePickerLauncher.launch(intent)
    }

    fun launchSocialApp(app: String, number: String) {
        socialSelectedNumber = number
        showAppQuickActions = app
    }

    fun chooseSocialApp(app: String) {
        if (socialNumbers.isEmpty()) return
        val default = contactDefaultNumber?.takeIf { it in socialNumbers }
        if (default != null) {
            launchSocialApp(app, default)
        } else if (socialNumbers.size > 1) {
            pendingSocialApp = app
        } else {
            launchSocialApp(app, socialNumbers.first())
        }
    }

    fun launchTextApp(action: String, number: String) {
        when (action) {
            "sms" -> {
                if (number.isNotBlank() && number != "Unknown") {
                    if (com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager.isDefaultSms(context)) {
                        navigator.navigate(
                            SmsChatScreenDestination(
                                threadId = -1L,
                                address = number,
                                contactName = contact?.name,
                                photoUri = contact?.photoUri
                            )
                        )
                    } else {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("sms:$number")))
                        } catch (_: Exception) {}
                    }
                }
            }
            "whatsapp" -> {
                val opened = openWhatsAppChat(context, number)
                if (!opened) android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("WhatsApp isn't installed"), android.widget.Toast.LENGTH_SHORT).show()
            }
            "whatsapp_business" -> {
                val opened = openWhatsAppBusinessChat(context, number)
                if (!opened) android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("WhatsApp Business isn't installed"), android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun chooseTextApp(action: String) {
        val numbers = socialNumbers
        if (numbers.isEmpty()) return
        val default = contactDefaultNumber?.takeIf { it in numbers }
        if (default != null) {
            launchTextApp(action, default)
        } else if (numbers.size > 1) {
            pendingTextAction = action
        } else {
            launchTextApp(action, numbers.first())
        }
    }

    // Most recent SIM slot used on a call with this contact, for the "last used SIM for this
    // contact" option — derived straight from this contact's call log history.
    val recentSimSlotForContact = remember(contactLogs) {
        contactLogs.maxByOrNull { it.date }?.simSlot?.takeIf { it >= 0 }
    }

    val initiateCall = { number: String ->
        placeCallWithContactSimPreference(
            context, number, contactSimChoice, simPref, recentSimSlotForContact
        ) {
            pendingNumber = number; showSimPicker = true
        }
    }

    val callWithSimSlot: (Int) -> Unit = { slot ->
        val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        val accounts = try { tm?.callCapablePhoneAccounts } catch (_: Throwable) { null } ?: emptyList()
        val targetAccount = getPhoneAccountForSimSlot(context, accounts, slot)

        val targetNumber = when {
            contactDefaultNumber != null -> contactDefaultNumber
            contact != null && contactPhoneNumbers.size == 1 -> contactPhoneNumbers.first()
            contact != null && contactPhoneNumbers.size > 1 -> null
            displayPhone != "Unknown" -> displayPhone
            else -> null
        }
        if (targetNumber != null) {
            makeCall(context, targetNumber, targetAccount)
        } else if (contact != null && contactPhoneNumbers.size > 1) {
            pendingSimSlotToCall = slot
        }
    }

    if (pendingSimSlotToCall != null && contact != null) {
        NumberPickerDialog(
            numbers = contactPhoneNumbers,
            onDismissRequest = { pendingSimSlotToCall = null },
            onNumberSelected = { num ->
                val slot = pendingSimSlotToCall!!
                pendingSimSlotToCall = null
                val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                val accounts = try { tm?.callCapablePhoneAccounts } catch (_: Throwable) { null } ?: emptyList()
                val targetAccount = getPhoneAccountForSimSlot(context, accounts, slot)
                makeCall(context, num, targetAccount)
            }
        )
    }

    if (showNumberPicker && contact != null) {
        NumberPickerDialog(numbers = contactPhoneNumbers, onDismissRequest = { showNumberPicker = false }, onNumberSelected = { showNumberPicker = false; initiateCall(it) })
    }
    if (showSimPicker && pendingNumber != null) {
        SimPickerDialog(
            onDismissRequest = { showSimPicker = false },
            number = pendingNumber,
            contactName = contact?.name,
            onSimSelected = { handle ->
                makeCall(context, pendingNumber!!, handle)
                showSimPicker = false
            }
        )
    }
    if (showChooseSimDialog) {
        ChooseSimDialog(
            currentChoice = contactSimChoice,
            onSelect = { choice ->
                prefs.setContactSimChoice(contactSimKey, choice)
                showChooseSimDialog = false
            },
            onDismiss = { showChooseSimDialog = false }
        )
    }
    if (showChooseDefaultNumberDialog && contact != null) {
        ChooseDefaultNumberDialog(
            numbers = contactPhoneNumbers,
            currentChoice = contactDefaultNumber,
            onSelect = { number ->
                prefs.setContactDefaultNumber(contactSimKey, number)
                showChooseDefaultNumberDialog = false
            },
            onDismiss = { showChooseDefaultNumberDialog = false }
        )
    }
    if (pendingSocialApp != null) {
        val app = pendingSocialApp!!
        NumberPickerDialog(
            numbers = socialNumbers,
            onDismissRequest = { pendingSocialApp = null },
            onNumberSelected = { number ->
                pendingSocialApp = null
                launchSocialApp(app, number)
            }
        )
    }
    if (pendingTextAction != null) {
        val action = pendingTextAction!!
        NumberPickerDialog(
            numbers = socialNumbers,
            onDismissRequest = { pendingTextAction = null },
            onNumberSelected = { number ->
                pendingTextAction = null
                launchTextApp(action, number)
            }
        )
    }
    if (showAppQuickActions != null) {
        val app = showAppQuickActions!!
        val socialPhone = socialSelectedNumber ?: displayPhone
        val socialQuery = if (displayName.isNotBlank() && displayName != "Unknown") displayName else socialPhone
        val subtitleText = if (displayName.isNotBlank() && displayName != "Unknown" && socialPhone.isNotBlank() && socialPhone != "Unknown") {
            "$displayName • $socialPhone"
        } else {
            socialQuery
        }
        val (appLabel, appBitmap) = when (app) {
            "whatsapp" -> "WhatsApp" to whatsAppIcon
            "whatsapp_business" -> "WhatsApp Business" to whatsAppBusinessIcon
            "telegram" -> "Telegram" to telegramIcon
            "googlemeet" -> "Google Meet" to meetIcon
            "signal" -> "Signal" to signalIcon
            "viber" -> "Viber" to viberIcon
            "skype" -> "Skype" to skypeIcon
            "wechat" -> "WeChat" to wechatIcon
            "line" -> "LINE" to lineIcon
            "imo" -> "imo" to imoIcon
            "truecaller" -> "Truecaller" to truecallerIcon
            "linkedin" -> "LinkedIn" to linkedInIcon
            "discord" -> "Discord" to discordIcon
            "instagram" -> "Instagram" to instagramIcon
            "messenger" -> "Messenger" to messengerIcon
            "snapchat" -> "Snapchat" to snapchatIcon
            "x" -> "X" to xIcon
            "zoom" -> "Zoom" to zoomIcon
            else -> app to null
        }

        val hasChatAction = app in setOf("whatsapp", "whatsapp_business", "telegram", "signal", "viber", "skype")
        val hasCallActions = app in setOf("whatsapp", "whatsapp_business", "telegram", "googlemeet", "signal", "viber", "skype", "wechat", "line", "imo")
        val extraActions = when (app) {
            "truecaller" -> listOf(
                com.coolappstore.everdialer.by.svhp.view.components.QuickActionItem(
                    icon = Icons.Default.Search,
                    label = "Lookup Number",
                    subtitle = "Search caller details in Truecaller",
                    onClick = {
                        showAppQuickActions = null
                        openTruecaller(context, socialPhone)
                    }
                ),
                com.coolappstore.everdialer.by.svhp.view.components.QuickActionItem(
                    icon = Icons.Default.OpenInNew,
                    label = "Open Truecaller",
                    subtitle = "Launch the Truecaller app",
                    onClick = {
                        showAppQuickActions = null
                        com.coolappstore.everdialer.by.svhp.controller.util.launchInstalledApp(context, com.coolappstore.everdialer.by.svhp.controller.util.TRUECALLER_PACKAGE)
                    }
                )
            )
            "linkedin" -> listOf(
                com.coolappstore.everdialer.by.svhp.view.components.QuickActionItem(
                    icon = Icons.Default.Search,
                    label = "Search on LinkedIn",
                    subtitle = "Find $socialQuery on LinkedIn",
                    onClick = {
                        showAppQuickActions = null
                        com.coolappstore.everdialer.by.svhp.controller.util.openLinkedInSearch(context, socialQuery)
                    }
                ),
                if (linkedInInstalled) com.coolappstore.everdialer.by.svhp.view.components.QuickActionItem(
                    icon = Icons.Default.OpenInNew,
                    label = "Open LinkedIn",
                    subtitle = "Launch the LinkedIn app",
                    onClick = {
                        showAppQuickActions = null
                        com.coolappstore.everdialer.by.svhp.controller.util.launchInstalledApp(context, com.coolappstore.everdialer.by.svhp.controller.util.LINKEDIN_PACKAGE)
                    }
                ) else null
            ).filterNotNull()
            "instagram" -> listOf(
                com.coolappstore.everdialer.by.svhp.view.components.QuickActionItem(
                    icon = Icons.Default.OpenInNew,
                    label = "Open Instagram",
                    subtitle = "Launch Instagram",
                    onClick = {
                        showAppQuickActions = null
                        com.coolappstore.everdialer.by.svhp.controller.util.launchInstalledApp(context, com.coolappstore.everdialer.by.svhp.controller.util.INSTAGRAM_PACKAGE)
                    }
                ),
                com.coolappstore.everdialer.by.svhp.view.components.QuickActionItem(
                    icon = Icons.Default.Search,
                    label = "Search Profile",
                    subtitle = "Search $socialQuery on Instagram",
                    onClick = {
                        showAppQuickActions = null
                        com.coolappstore.everdialer.by.svhp.controller.util.openWebUrl(context, "https://www.instagram.com/${Uri.encode(socialQuery.replace(" ", ""))}/")
                    }
                )
            )
            "x" -> listOf(
                com.coolappstore.everdialer.by.svhp.view.components.QuickActionItem(
                    icon = Icons.Default.OpenInNew,
                    label = "Open X",
                    subtitle = "Launch X",
                    onClick = {
                        showAppQuickActions = null
                        com.coolappstore.everdialer.by.svhp.controller.util.launchInstalledApp(context, com.coolappstore.everdialer.by.svhp.controller.util.X_TWITTER_PACKAGE)
                    }
                ),
                com.coolappstore.everdialer.by.svhp.view.components.QuickActionItem(
                    icon = Icons.Default.Search,
                    label = "Search on X",
                    subtitle = "Search $socialQuery on X",
                    onClick = {
                        showAppQuickActions = null
                        com.coolappstore.everdialer.by.svhp.controller.util.openWebUrl(context, "https://x.com/search?q=${Uri.encode(socialQuery)}")
                    }
                )
            )
            "discord", "messenger", "snapchat", "zoom" -> {
                val pkg = when (app) {
                    "discord" -> com.coolappstore.everdialer.by.svhp.controller.util.DISCORD_PACKAGE
                    "messenger" -> com.coolappstore.everdialer.by.svhp.controller.util.MESSENGER_PACKAGE
                    "snapchat" -> com.coolappstore.everdialer.by.svhp.controller.util.SNAPCHAT_PACKAGE
                    else -> com.coolappstore.everdialer.by.svhp.controller.util.ZOOM_PACKAGE
                }
                listOf(
                    com.coolappstore.everdialer.by.svhp.view.components.QuickActionItem(
                        icon = Icons.Default.OpenInNew,
                        label = if (app == "zoom") "Start Meeting in Zoom" else "Open $appLabel",
                        subtitle = "Launch $appLabel",
                        onClick = {
                            showAppQuickActions = null
                            com.coolappstore.everdialer.by.svhp.controller.util.launchInstalledApp(context, pkg)
                        }
                    )
                )
            }
            else -> emptyList()
        }

        AppQuickActionsDialog(
            appName = appLabel,
            appIcon = appBitmap,
            subtitle = subtitleText,
            onChat = if (!hasChatAction) null else {
                {
                    showAppQuickActions = null
                    val opened = when (app) {
                        "whatsapp" -> openWhatsAppChat(context, socialPhone)
                        "whatsapp_business" -> openWhatsAppBusinessChat(context, socialPhone)
                        "telegram" -> openTelegramChat(context, socialPhone)
                        "signal" -> com.coolappstore.everdialer.by.svhp.controller.util.openSignalChat(context, socialPhone)
                        "viber" -> com.coolappstore.everdialer.by.svhp.controller.util.openViberChat(context, socialPhone)
                        else -> com.coolappstore.everdialer.by.svhp.controller.util.openSkypeChat(context, socialPhone)
                    }
                    if (!opened) android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("$appLabel isn't installed"), android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            onVoiceCall = if (!hasCallActions || app in setOf("wechat", "line", "imo")) null else {
                {
                    showAppQuickActions = null
                    val started = when (app) {
                        "whatsapp" -> startWhatsAppVoiceCall(context, socialPhone)
                        "whatsapp_business" -> startWhatsAppBusinessVoiceCall(context, socialPhone)
                        "telegram" -> startTelegramVoiceCall(context, socialPhone)
                        "googlemeet" -> startGoogleMeetVoiceCall(context, socialPhone)
                        else -> com.coolappstore.everdialer.by.svhp.controller.util.launchVideoCall(context, app, socialPhone)
                    }
                    if (started == false) android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("$appLabel isn't installed"), android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            onVideoCall = if (!hasCallActions) null else {
                {
                    showAppQuickActions = null
                    com.coolappstore.everdialer.by.svhp.controller.util.launchVideoCall(context, app, socialPhone)
                }
            },
            extraActions = extraActions,
            onDismiss = { showAppQuickActions = null }
        )
    }
    if (showQrDialog) {
        QrCodeDialog(name = displayName, phone = displayPhone, email = contact?.emails?.firstOrNull(), onDismiss = { showQrDialog = false })
    }
    val shortcutNumbers = remember(contactPhoneNumbers, phoneNumber) {
        contactPhoneNumbers.takeIf { it.isNotEmpty() }
            ?: listOfNotNull(phoneNumber?.takeIf { it.isNotBlank() && it != "Unknown" })
    }
    if (showShortcutNumberPicker) {
        NumberPickerDialog(
            numbers = shortcutNumbers,
            onDismissRequest = { showShortcutNumberPicker = false },
            onNumberSelected = { number ->
                showShortcutNumberPicker = false
                pendingShortcutNumber = number
                showShortcutActionPicker = true
            }
        )
    }
    if (showShortcutActionPicker && pendingShortcutNumber != null) {
        val shortcutNumber = pendingShortcutNumber!!
        val shortcutKeyId = contact?.id ?: shortcutNumber
        ShortcutActionDialog(
            onOpenContactInfo = {
                showShortcutActionPicker = false
                if (contact != null) {
                    com.coolappstore.everdialer.by.svhp.controller.util.ContactShortcutUtils.pinOpenContactShortcut(
                        context, contact.id, displayName, contact.photoUri
                    )
                } else {
                    android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Save this number as a contact first"), android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            onCallDirectly = {
                showShortcutActionPicker = false
                com.coolappstore.everdialer.by.svhp.controller.util.ContactShortcutUtils.pinCallShortcut(
                    context, shortcutKeyId, displayName, shortcutNumber, contact?.photoUri
                )
            },
            onDismiss = { showShortcutActionPicker = false }
        )
    }
    if (showDescriptionEditor && contact != null) {
        DescriptionEditorDialog(
            contactName = displayName,
            initialDescription = editingInitialDescription,
            accounts = contactAccounts,
            initialSelectedAccount = editingTargetAccount,
            onSave = { newNote, targetAccount, updateAll ->
                showDescriptionEditor = false
                contactsViewModel.updateContactNote(
                    contactId = contact.id,
                    note = newNote.ifBlank { null },
                    targetRawContactId = targetAccount?.rawContactId,
                    updateAllAccounts = updateAll,
                    oldNote = editingInitialDescription.ifBlank { null }
                )
                accountsRefreshTrigger++
            },
            onDelete = { targetAccount, updateAll ->
                showDescriptionEditor = false
                contactsViewModel.updateContactNote(
                    contactId = contact.id,
                    note = null,
                    targetRawContactId = targetAccount?.rawContactId,
                    updateAllAccounts = updateAll,
                    oldNote = editingInitialDescription.ifBlank { null }
                )
                accountsRefreshTrigger++
            },
            onDismiss = { showDescriptionEditor = false }
        )
    }
    if (showVisibilityDialog) {
        Dialog(onDismissRequest = { showVisibilityDialog = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Visibility"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                    )

                    val distinctVisibilityAccounts = remember(contactAccounts) {
                        contactAccounts.distinctBy { (it.accountType ?: "") to (it.accountName ?: "") }
                    }

                    if (distinctVisibilityAccounts.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedVisibilityAccount = null
                                    showVisibilityDialog = false
                                }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("All locations (${distinctVisibilityAccounts.size})"),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Show across all accounts by default (Recommended)"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selectedVisibilityAccount == null) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }

                    distinctVisibilityAccounts.forEach { acc ->
                        val isSelected = selectedVisibilityAccount?.let {
                            it.rawContactId == acc.rawContactId ||
                            ((it.accountType ?: "") == (acc.accountType ?: "") && (it.accountName ?: "") == (acc.accountName ?: ""))
                        } == true
                        val icon: androidx.compose.ui.graphics.vector.ImageVector = when {
                            acc.isSim -> Icons.Default.SimCard
                            acc.accountType?.contains("google", ignoreCase = true) == true -> Icons.Default.AccountCircle
                            acc.accountType != null -> Icons.Default.Sync
                            else -> Icons.Default.PhoneAndroid
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedVisibilityAccount = acc
                                    showVisibilityDialog = false
                                }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(acc.displayName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                if (!acc.accountName.isNullOrBlank()) {
                                    Text(
                                        acc.accountName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
    if (showNoteEditor) {
        NoteEditorDialog(contactName = displayName, phoneNumber = displayPhone, onDismiss = { showNoteEditor = false })
    }
    if (showMoveDialog && contact != null) {
        val moveTargets = remember { contactsViewModel.getSaveTargets() }
        MoveContactDialog(
            contactName = displayName,
            targets = moveTargets,
            onSelect = { target ->
                showMoveDialog = false
                contactsViewModel.moveContact(contact, target) { success ->
                    android.widget.Toast.makeText(
                        context,
                        if (success) com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Moved to ${target.label}") else com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Couldn't move contact"),
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onDismiss = { showMoveDialog = false }
        )
    }
    if (showDeleteConfirm && contact != null) {
        DeleteContactDialog(
            contactName = displayName,
            contactId = contact.id,
            contactsViewModel = contactsViewModel,
            onDeleted = {
                showDeleteConfirm = false
                navigator.navigateUp()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
    if (showBlockConfirm) {
        com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity {
            AlertDialog(
                onDismissRequest = { showBlockConfirm = false },
                shape = RoundedCornerShape(28.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                icon = {
                    Surface(
                        shape = CircleShape,
                        color = if (isContactBlocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Block,
                                contentDescription = null,
                                tint = if (isContactBlocked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                },
                title = {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(if (isContactBlocked) "Unblock $displayName?" else "Block $displayName?"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(
                            if (isContactBlocked) "You will start receiving incoming calls and messages from this contact again."
                            else "You will no longer receive incoming calls or messages from this contact. Calls from blocked numbers will be declined automatically."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showBlockConfirm = false
                            val numbersToToggle = if (contact != null) contact.phoneNumbers else listOfNotNull(phoneNumber).filter { it != "Unknown" }
                            numbersToToggle.forEach { num ->
                                if (isContactBlocked) {
                                    BlockedNumbersManager.unblock(context, prefs, num)
                                } else {
                                    BlockedNumbersManager.block(context, prefs, num)
                                }
                            }
                        },
                        shape = RoundedCornerShape(100),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isContactBlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            contentColor = if (isContactBlocked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (isContactBlocked) "Unblock" else "Block"), fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    FilledTonalButton(
                        onClick = { showBlockConfirm = false },
                        shape = RoundedCornerShape(100),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                    }
                }
            )
        }
    }

    if (showBackgroundPfpChoiceDialog) {
        com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity {
            AlertDialog(
                onDismissRequest = { showBackgroundPfpChoiceDialog = false },
                shape = RoundedCornerShape(28.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                icon = {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Wallpaper,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                },
                title = {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Background & PFP"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose which call screen to customize for this contact:"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            onClick = {
                                showBackgroundPfpChoiceDialog = false
                                navigator.navigate(
                                    CustomBackgroundPickerScreenDestination(
                                        isIncoming = true,
                                        contactKey = contactSimKey,
                                        contactDisplayName = contact?.name ?: displayName
                                    )
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.AutoMirrored.Filled.CallReceived, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Incoming Call"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Background & Contact PFP"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Surface(
                            onClick = {
                                showBackgroundPfpChoiceDialog = false
                                navigator.navigate(
                                    CustomBackgroundPickerScreenDestination(
                                        isIncoming = false,
                                        contactKey = contactSimKey,
                                        contactDisplayName = contact?.name ?: displayName
                                    )
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.PhoneInTalk, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Ongoing Call"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Background & Contact PFP"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    FilledTonalButton(
                        onClick = { showBackgroundPfpChoiceDialog = false },
                        shape = RoundedCornerShape(100)
                    ) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                    }
                }
            )
        }
    }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        val isHeaderWallpaperOnly = hasCustomHeader && headerBgType == "wallpaper" && !hasCustomPageBg
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (hasCustomPageBg || isHeaderWallpaperOnly) Color.Transparent else MaterialTheme.colorScheme.surface)
        ) {
            if (isHeaderWallpaperOnly) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 340.dp)
                        .background(MaterialTheme.colorScheme.surface)
                )
            }
            if (hasCustomPageBg) {
                if (infoBgType == "wallpaper") {
                    if (infoBgDim > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = infoBgDim))
                        )
                    }
                } else if (infoBgFile != null && infoBgFile.exists()) {
                    DialpadBackgroundLayer(
                        bgType = infoBgType,
                        bgFile = infoBgFile,
                        bgZoom = infoBgZoom,
                        bgPanX = infoBgPanX,
                        bgPanY = infoBgPanY,
                        bgDim = infoBgDim,
                        bgBlur = infoBgBlur,
                        bgVideoSpeed = infoBgVideoSpeed,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Header banner layer: only shown when custom page background is NOT active
            if (!hasCustomPageBg) {
                Box(modifier = Modifier.fillMaxWidth().height(340.dp)) {
                    if (hasCustomHeader) {
                        if (headerBgType == "wallpaper") {
                            if (headerBgDim > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = headerBgDim))
                                )
                            }
                        } else if (headerBgFile != null && headerBgFile.exists()) {
                            DialpadBackgroundLayer(
                                bgType = headerBgType,
                                bgFile = headerBgFile,
                                bgZoom = headerBgZoom,
                                bgPanX = headerBgPanX,
                                bgPanY = headerBgPanY,
                                bgDim = headerBgDim,
                                bgBlur = headerBgBlur,
                                bgVideoSpeed = headerBgVideoSpeed,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else if (contact?.photoUri != null) {
                        AsyncImage(
                            model = contact.photoUri,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .blur(30.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    val bottomFadeColor = MaterialTheme.colorScheme.surface
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(colors = listOf(Color.Transparent, bottomFadeColor)))
                    )
                }
            }

            val cardBg = if (hasCustomPageBg) (if (isDark) Color.Black.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.70f)) else null
            val isScrollAnimEnabled = remember(settingsVer) {
                prefs.getBoolean(PreferenceManager.KEY_SCROLL_ANIMATION, true)
            }
            val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

            @Composable
            fun ContactDetailsHeaderContent() {
                Column(modifier = Modifier.fillMaxWidth()) {
                        val topFloatingBg = if (hasCustomBg) {
                            if (isCustomBgBright) Color.White.copy(alpha = 0.85f)
                            else Color.Black.copy(alpha = 0.50f)
                        } else if (isSaturatedActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }

                        val topFloatingContentColor = if (hasCustomBg) {
                            if (isCustomBgBright) Color(0xFF1C1B1F) else Color.White
                        } else if (isSaturatedActive) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }

                        val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
                        val (backContainerColor, backContentColor) = rememberSettingsBackButtonColors()
                        val iconShape = remember(settingsVer) { prefs.getIconShape() }
                        val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
                        val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
                        val backShapeKey = remember(iconShape) {
                            IconShapeRegistry.resolveShapeKey(iconShape, "contact_details_back")
                        }
                        val backDefaultShape = RoundedCornerShape((appRoundness * (24f / 28f)).dp)
                        val backButtonShape = remember(backShapeKey, backDefaultShape) {
                            IconShapeRegistry.resolveShape(backShapeKey, backDefaultShape, 0.dp)
                        }
                        val topFloatingBarShape = RoundedCornerShape((appRoundness * (24f / 28f)).dp)
                        val shouldAnimateBack = iconAnimate && IconShapeRegistry.isExpressive(backShapeKey)
                        val rotationAngleProvider = LocalPfpRotationAngle.current

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .then(if (shouldAnimateBack) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                                    .clip(backButtonShape)
                                    .background(backContainerColor),
                                contentAlignment = Alignment.Center
                            ) {
                                IconButton(onClick = { closeWithAnimation() }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = backContentColor,
                                        modifier = Modifier
                                            .size((24.dp * iconSizeScale).coerceIn(18.dp, 28.dp))
                                            .then(if (shouldAnimateBack) Modifier.graphicsLayer {
                                                rotationZ = -rotationAngleProvider()
                                                scaleX = 1.18f
                                                scaleY = 1.18f
                                            } else Modifier)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(topFloatingBarShape)
                                    .background(topFloatingBg),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CompositionLocalProvider(LocalContentColor provides topFloatingContentColor) {
                                    IconButton(onClick = {
                                        if (shortcutNumbers.isEmpty()) {
                                            android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("No phone number to add"), android.widget.Toast.LENGTH_SHORT).show()
                                        } else if (shortcutNumbers.size > 1) {
                                            showShortcutNumberPicker = true
                                        } else {
                                            pendingShortcutNumber = shortcutNumbers.first()
                                            showShortcutActionPicker = true
                                        }
                                    }) { Icon(Icons.Default.AddToHomeScreen, "Add to Home Screen", tint = topFloatingContentColor) }
                                    IconButton(onClick = { showQrDialog = true }) { Icon(Icons.Outlined.QrCode2, "QR Code", tint = topFloatingContentColor) }
                                    if (contact != null) {
                                        IconButton(onClick = { contactsViewModel.toggleFavorite(contact) }) {
                                            Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Favorite", tint = if (isFavorite) Color.Red else topFloatingContentColor)
                                        }
                                        IconButton(onClick = { showBlockConfirm = true }) {
                                            Icon(
                                                if (isContactBlocked) Icons.Default.Block else Icons.Outlined.Block,
                                                contentDescription = if (isContactBlocked) "Unblock" else "Block",
                                                tint = if (isContactBlocked) MaterialTheme.colorScheme.error else topFloatingContentColor
                                            )
                                        }
                                        var editButtonCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                                        IconButton(
                                            modifier = Modifier.onGloballyPositioned { editButtonCoords = it },
                                            onClick = {
                                                editButtonCoords?.let { coords ->
                                                    val center = coords.boundsInRoot().center
                                                    val rootSize = coords.findRootCoordinates().size
                                                    com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                                                        center.x, center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
                                                    )
                                                } ?: com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.92f, 0.08f)
                                                navigator.navigate(ContactEditScreenDestination(contactId = contact.id))
                                            }
                                        ) { Icon(Icons.Default.Edit, "Edit", tint = topFloatingContentColor) }
                                    } else if (phoneNumber != null && phoneNumber != "Unknown") {
                                        IconButton(onClick = { showBlockConfirm = true }) {
                                            Icon(
                                                if (isContactBlocked) Icons.Default.Block else Icons.Outlined.Block,
                                                contentDescription = if (isContactBlocked) "Unblock" else "Block",
                                                tint = if (isContactBlocked) MaterialTheme.colorScheme.error else topFloatingContentColor
                                            )
                                        }
                                        IconButton(onClick = {
                                            showAddContactChoiceDialog = true
                                        }) { Icon(Icons.Default.PersonAdd, "Add Contact", tint = topFloatingContentColor) }
                                    }
                                }
                            }
                        }

                        val avatarGlowColor = remember(displayName) {
                            com.coolappstore.everdialer.by.svhp.view.components.avatarColors[kotlin.math.abs(displayName.hashCode()) % com.coolappstore.everdialer.by.svhp.view.components.avatarColors.size]
                        }
                        RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                        Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = if (isFullWidthSquare) {
                                    Modifier
                                        .fillMaxWidth()
                                        .layout { measurable, constraints ->
                                            val extraPx = 32.dp.roundToPx()
                                            val targetWidth = constraints.maxWidth + extraPx
                                            val placeable = measurable.measure(
                                                constraints.copy(
                                                    minWidth = targetWidth,
                                                    maxWidth = targetWidth,
                                                    minHeight = targetWidth,
                                                    maxHeight = targetWidth
                                                )
                                            )
                                            layout(constraints.maxWidth, targetWidth) {
                                                placeable.place(-16.dp.roundToPx(), 0)
                                            }
                                        }
                                } else {
                                    Modifier.size(400.dp)
                                },
                                contentAlignment = Alignment.Center
                            ) {
                                if (!isFullWidthSquare) {
                                    Box(
                                        modifier = Modifier
                                            .size((pfpSizeDp * 1.35f).coerceAtMost(420.dp))
                                            .background(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        avatarGlowColor.copy(alpha = 0.35f),
                                                        avatarGlowColor.copy(alpha = 0.12f),
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                    )
                                }
                                CompositionLocalProvider(
                                    com.coolappstore.everdialer.by.svhp.view.components.LocalAvatarDisplayConfig provides contactAvatarConfig
                                ) {
                                    RivoAvatar(
                                        name = displayName,
                                        photoUri = contact?.photoUri,
                                        forcePersonIcon = true,
                                        modifier = (if (isFullWidthSquare) Modifier.fillMaxSize() else Modifier.size(pfpSizeDp))
                                            .onGloballyPositioned { coordinates ->
                                                val root = coordinates.findRootCoordinates()
                                                val rootSize = root.size
                                                if (rootSize.width > 0 && rootSize.height > 0) {
                                                    val pos = coordinates.positionInRoot()
                                                    val cx = (pos.x + coordinates.size.width / 2f) / rootSize.width.toFloat()
                                                    val cy = (pos.y + coordinates.size.height / 2f) / rootSize.height.toFloat()
                                                    pfpTransformOrigin = TransformOrigin(cx.coerceIn(0f, 1f), cy.coerceIn(0f, 1f))
                                                }
                                            }
                                            .clickable {
                                                showPfpPreview = true
                                            },
                                        shape = if (isFullWidthSquare) RoundedCornerShape(0.dp) else CircleShape
                                    )
                                }
                            }
                            val contactNameColor = if (hasCustomBg) {
                                if (isCustomBgBright) Color(0xFF1C1B1F) else Color.White
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                            Text(
                                text = if (displayName == "Unknown") com.coolappstore.everdialer.by.svhp.controller.util.tr("Unknown") else displayName,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = contactNameColor
                            )
                        }
                        }
                    }
            }

            @Composable
            fun ContactQuickActionsContent() {
                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
                                val callTextButtonShape = RoundedCornerShape((appRoundness * (32f / 28f)).dp)
                                val simPickerButtonShape = RoundedCornerShape((appRoundness * (16f / 28f)).dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(64.dp)
                                                .clip(callTextButtonShape)
                                                .combinedClickable(
                                                    onClick = {
                                                        if (contact != null && contactPhoneNumbers.size > 1) {
                                                            if (contactDefaultNumber != null) initiateCall(contactDefaultNumber)
                                                            else showNumberPicker = true
                                                        }
                                                        else if (contact != null && contactPhoneNumbers.isNotEmpty()) initiateCall(contactPhoneNumbers.first())
                                                        else if (displayPhone != "Unknown") initiateCall(displayPhone)
                                                    },
                                                    onLongClick = {
                                                        showCallLongPressMenu = true
                                                    }
                                                ),
                                            shape = callTextButtonShape,
                                            color = if (isSaturatedActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(painter = painterResource(callIconRes), contentDescription = "Call", modifier = Modifier.size(26.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Call"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
                                            }
                                        }

                                        RivoDropdownMenu(
                                            expanded = showCallLongPressMenu,
                                            onDismissRequest = { showCallLongPressMenu = false }
                                        ) {
                                            RivoDropdownMenuItem(
                                                text = "Video call",
                                                icon = Icons.Default.Videocam,
                                                onClick = {
                                                    showCallLongPressMenu = false
                                                    if (videoCallTarget.isNotBlank()) {
                                                        videoCallLauncher.chooseVideoApp(videoCallTarget, contact?.name)
                                                    }
                                                }
                                            )
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(
                                                    onClick = {
                                                        showCallLongPressMenu = false
                                                        callWithSimSlot(0)
                                                    },
                                                    modifier = Modifier.weight(1f).height(48.dp),
                                                    shape = simPickerButtonShape,
                                                    color = sim1Color,
                                                    contentColor = Color.White
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxSize(),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(Icons.Default.SimCard, contentDescription = "SIM 1", modifier = Modifier.size(20.dp))
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("SIM 1"), fontWeight = FontWeight.SemiBold)
                                                    }
                                                }
                                                if (hasTwoSims) {
                                                    Surface(
                                                        onClick = {
                                                            showCallLongPressMenu = false
                                                            callWithSimSlot(1)
                                                        },
                                                        modifier = Modifier.weight(1f).height(48.dp),
                                                        shape = simPickerButtonShape,
                                                        color = sim2Color,
                                                        contentColor = Color.White
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxSize(),
                                                            horizontalArrangement = Arrangement.Center,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Icon(Icons.Default.SimCard, contentDescription = "SIM 2", modifier = Modifier.size(20.dp))
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("SIM 2"), fontWeight = FontWeight.SemiBold)
                                                        }
                                                    }
                                                }
                                            }
                                            if (whatsAppInstalled) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                )
                                                RivoDropdownMenuItem(
                                                    text = "Call via WhatsApp",
                                                    iconBitmap = whatsAppIcon,
                                                    onClick = {
                                                        showCallLongPressMenu = false
                                                        chooseSocialApp("whatsapp")
                                                    }
                                                )
                                            }
                                            if (whatsAppBusinessInstalled) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                )
                                                RivoDropdownMenuItem(
                                                    text = "Call via WhatsApp Business",
                                                    iconBitmap = whatsAppBusinessIcon,
                                                    onClick = {
                                                        showCallLongPressMenu = false
                                                        chooseSocialApp("whatsapp_business")
                                                    }
                                                )
                                            }
                                            if (meetInstalled) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                )
                                                RivoDropdownMenuItem(
                                                    text = "Call via Google Meet",
                                                    iconBitmap = meetIcon,
                                                    onClick = {
                                                        showCallLongPressMenu = false
                                                        chooseSocialApp("googlemeet")
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(64.dp)
                                                .clip(callTextButtonShape)
                                                .combinedClickable(
                                                    onClick = {
                                                        chooseTextApp("sms")
                                                    },
                                                    onLongClick = {
                                                        showTextLongPressMenu = true
                                                    }
                                                ),
                                            shape = callTextButtonShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.Message, contentDescription = "Text", modifier = Modifier.size(26.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Text"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
                                            }
                                        }

                                        RivoDropdownMenu(
                                            expanded = showTextLongPressMenu,
                                            onDismissRequest = { showTextLongPressMenu = false }
                                        ) {
                                            RivoDropdownMenuItem(
                                                text = "SMS",
                                                icon = Icons.AutoMirrored.Filled.Message,
                                                onClick = {
                                                    showTextLongPressMenu = false
                                                    chooseTextApp("sms")
                                                }
                                            )
                                            if (whatsAppInstalled) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                )
                                                RivoDropdownMenuItem(
                                                    text = "Chat on WhatsApp",
                                                    iconBitmap = whatsAppIcon,
                                                    onClick = {
                                                        showTextLongPressMenu = false
                                                        chooseTextApp("whatsapp")
                                                    }
                                                )
                                            }
                                            if (whatsAppBusinessInstalled) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                )
                                                RivoDropdownMenuItem(
                                                    text = "Chat on WhatsApp Business",
                                                    iconBitmap = whatsAppBusinessIcon,
                                                    onClick = {
                                                        showTextLongPressMenu = false
                                                        chooseTextApp("whatsapp_business")
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                                }
            }

            fun LazyListScope.contactDetailsSections(includeQuickActions: Boolean) {
            contactInfoOrder.forEach { elementKey ->
                when (elementKey) {
                    "quick_actions" -> {
                        if (includeQuickActions && showQuickActions) {
                            item { ContactQuickActionsContent() }
                        }
                    }

                    // Contact Info
                    "contact_info" -> {
                        if (showContactInfo) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                RivoExpressiveCard(title = "Contact Info", icon = Icons.Default.Info, containerColor = cardBg) {
                                    if (contact != null) {
                                        contactPhoneNumbers.forEachIndexed { index, number ->
                                            val isPrimary = contactDefaultNumber == number
                                            val phoneEntry = contact.phones.firstOrNull { it.number == number || numbersLikelyMatch(it.number, number) }
                                            val typeLabel = if (phoneEntry != null) getPhoneTypeLabel(phoneEntry.type, phoneEntry.label) else "Mobile"
                                            RivoListItem(
                                                headline = number,
                                                supporting = if (isPrimary) com.coolappstore.everdialer.by.svhp.controller.util.tr("$typeLabel • Primary") else com.coolappstore.everdialer.by.svhp.controller.util.tr(typeLabel),
                                                leadingIcon = Icons.Default.Phone,
                                                compact = contactPhoneNumbers.size > 1,
                                                onClick = { initiateCall(number) },
                                                onLongClick = {
                                                    selectedNumberForMenu = number
                                                }
                                            )
                                            if (index < contactPhoneNumbers.size - 1 || contact.emails.isNotEmpty() || contact.addresses.isNotEmpty()) {
                                                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                            }
                                        }
                                        contact.emails.forEachIndexed { index, email ->
                                            RivoListItem(
                                                headline = email,
                                                supporting = "Email",
                                                leadingIcon = Icons.Default.Email,
                                                onClick = {
                                                    context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")))
                                                },
                                                onLongClick = {
                                                    selectedEmailForMenu = email
                                                }
                                            )
                                            if (index < contact.emails.size - 1 || contact.addresses.isNotEmpty()) {
                                                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                            }
                                        }
                                        contact.addresses.forEachIndexed { index, address ->
                                            RivoListItem(
                                                headline = address,
                                                supporting = "Address",
                                                leadingIcon = Icons.Default.LocationOn,
                                                onClick = {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$address")))
                                                },
                                                onLongClick = {
                                                    selectedAddressForMenu = address
                                                }
                                            )
                                            if (index < contact.addresses.size - 1) {
                                                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                            }
                                        }

                                        val birthdayEvents = contact.events.filter { it.type == ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY }
                                        if (birthdayEvents.isNotEmpty()) {
                                            if (contactPhoneNumbers.isNotEmpty() || contact.emails.isNotEmpty() || contact.addresses.isNotEmpty()) {
                                                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                            }
                                            birthdayEvents.forEachIndexed { bIndex, bEvent ->
                                                RivoListItem(
                                                    headline = bEvent.date,
                                                    supporting = bEvent.label ?: "Birthday",
                                                    leadingIcon = Icons.Outlined.Cake,
                                                    onClick = {}
                                                )
                                                if (bIndex < birthdayEvents.size - 1) {
                                                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                                }
                                            }
                                        }
                                    } else if (phoneNumber != null && phoneNumber != "Unknown") {
                                        RivoListItem(
                                            headline = phoneNumber,
                                            supporting = "Unknown Number",
                                            leadingIcon = Icons.Default.Phone,
                                            onClick = { initiateCall(phoneNumber) },
                                            onLongClick = {
                                                selectedNumberForMenu = phoneNumber
                                            }
                                        )
                                    }

                                    RivoDropdownMenu(
                                        expanded = selectedNumberForMenu != null,
                                        onDismissRequest = { selectedNumberForMenu = null }
                                    ) {
                                        val menuNum = selectedNumberForMenu ?: return@RivoDropdownMenu
                                        val isPrimaryNum = contactDefaultNumber == menuNum
                                        RivoDropdownMenuItem(
                                            text = "Send message",
                                            icon = Icons.AutoMirrored.Filled.Message,
                                            iconTint = Color(0xFF4CAF50),
                                            onClick = {
                                                selectedNumberForMenu = null
                                                if (com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager.isDefaultSms(context)) {
                                                    navigator.navigate(
                                                        SmsChatScreenDestination(
                                                            threadId = -1L,
                                                            address = menuNum,
                                                            contactName = contact?.name,
                                                            photoUri = contact?.photoUri
                                                        )
                                                    )
                                                } else {
                                                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$menuNum")).apply {
                                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                    }
                                                    try {
                                                        context.startActivity(intent)
                                                    } catch (_: Throwable) {}
                                                }
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Copy",
                                            icon = Icons.Default.ContentCopy,
                                            iconTint = Color(0xFF2196F3),
                                            onClick = {
                                                selectedNumberForMenu = null
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Phone number", menuNum))
                                                android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Number copied"), android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Search web",
                                            icon = Icons.Default.Search,
                                            iconTint = Color(0xFF1976D2),
                                            onClick = {
                                                selectedNumberForMenu = null
                                                com.coolappstore.everdialer.by.svhp.controller.util.searchNumberOnWeb(context, menuNum)
                                            }
                                        )
                                        if (contact != null) {
                                            RivoDropdownMenuItem(
                                                text = "Edit contact",
                                                icon = Icons.Default.Edit,
                                                iconTint = Color(0xFF9C27B0),
                                                onClick = {
                                                    selectedNumberForMenu = null
                                                    navigator.navigate(ContactEditScreenDestination(contactId = contact.id))
                                                }
                                            )
                                        } else {
                                            RivoDropdownMenuItem(
                                                text = "Add contact",
                                                icon = Icons.Default.PersonAdd,
                                                iconTint = Color(0xFF4CAF50),
                                                onClick = {
                                                    selectedNumberForMenu = null
                                                    showAddContactChoiceDialog = true
                                                }
                                            )
                                        }
                                        RivoDropdownMenuItem(
                                            text = "Edit number",
                                            icon = Icons.Default.Edit,
                                            iconTint = Color(0xFF9C27B0),
                                            onClick = {
                                                val numToEdit = menuNum
                                                selectedNumberForMenu = null
                                                editingNumberValue = numToEdit
                                                originalNumberValue = numToEdit
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Share",
                                            icon = Icons.Default.Share,
                                            iconTint = Color(0xFFFF9800),
                                            onClick = {
                                                selectedNumberForMenu = null
                                                val shareText = if (contact != null && displayName.isNotBlank() && displayName != "Unknown") {
                                                    "$displayName\n$menuNum"
                                                } else {
                                                    menuNum
                                                }
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Share contact")))
                                            }
                                        )
                                        if (contact != null) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            )
                                            if (isPrimaryNum) {
                                                RivoDropdownMenuItem(
                                                    text = "Unset as primary",
                                                    icon = Icons.Outlined.StarOutline,
                                                    iconTint = Color(0xFFFF9800),
                                                    onClick = {
                                                        selectedNumberForMenu = null
                                                        prefs.setContactDefaultNumber(contactSimKey, null)
                                                        android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Unset as primary number"), android.widget.Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                            } else {
                                                RivoDropdownMenuItem(
                                                    text = "Set as primary",
                                                    icon = Icons.Default.Star,
                                                    iconTint = Color(0xFFFF9800),
                                                    onClick = {
                                                        selectedNumberForMenu = null
                                                        prefs.setContactDefaultNumber(contactSimKey, menuNum)
                                                        android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Set as primary number"), android.widget.Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                            }
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            )
                                            RivoDropdownMenuItem(
                                                text = "Delete number",
                                                icon = Icons.Default.Delete,
                                                isDestructive = true,
                                                onClick = {
                                                    selectedNumberForMenu = null
                                                    if (isPrimaryNum) {
                                                        prefs.setContactDefaultNumber(contactSimKey, null)
                                                    }
                                                    contactsViewModel.deletePhoneNumber(contact.id, menuNum) { success ->
                                                        if (success) {
                                                            android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Number deleted"), android.widget.Toast.LENGTH_SHORT).show()
                                                        } else {
                                                            android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to delete number"), android.widget.Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }

                                    RivoDropdownMenu(
                                        expanded = selectedEmailForMenu != null,
                                        onDismissRequest = { selectedEmailForMenu = null }
                                    ) {
                                        val menuEmail = selectedEmailForMenu ?: return@RivoDropdownMenu
                                        RivoDropdownMenuItem(
                                            text = "Send email",
                                            icon = Icons.Default.Email,
                                            iconTint = Color(0xFF4CAF50),
                                            onClick = {
                                                selectedEmailForMenu = null
                                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$menuEmail")).apply {
                                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                }
                                                try {
                                                    context.startActivity(intent)
                                                } catch (_: Throwable) {}
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Copy",
                                            icon = Icons.Default.ContentCopy,
                                            iconTint = Color(0xFF2196F3),
                                            onClick = {
                                                selectedEmailForMenu = null
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Email", menuEmail))
                                                android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Email copied"), android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Edit contact",
                                            icon = Icons.Default.Edit,
                                            iconTint = Color(0xFF9C27B0),
                                            onClick = {
                                                selectedEmailForMenu = null
                                                if (contact != null) {
                                                    navigator.navigate(ContactEditScreenDestination(contactId = contact.id))
                                                }
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Edit email",
                                            icon = Icons.Default.Edit,
                                            iconTint = Color(0xFF9C27B0),
                                            onClick = {
                                                val emailToEdit = menuEmail
                                                selectedEmailForMenu = null
                                                editingEmailValue = emailToEdit
                                                originalEmailValue = emailToEdit
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Share",
                                            icon = Icons.Default.Share,
                                            iconTint = Color(0xFFFF9800),
                                            onClick = {
                                                selectedEmailForMenu = null
                                                val shareText = if (contact != null && displayName.isNotBlank() && displayName != "Unknown") {
                                                    "$displayName\n$menuEmail"
                                                } else {
                                                    menuEmail
                                                }
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Share contact")))
                                            }
                                        )
                                    }

                                    RivoDropdownMenu(
                                        expanded = selectedAddressForMenu != null,
                                        onDismissRequest = { selectedAddressForMenu = null }
                                    ) {
                                        val menuAddress = selectedAddressForMenu ?: return@RivoDropdownMenu
                                        RivoDropdownMenuItem(
                                            text = "View on map",
                                            icon = Icons.Default.LocationOn,
                                            iconTint = Color(0xFF4CAF50),
                                            onClick = {
                                                selectedAddressForMenu = null
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$menuAddress")).apply {
                                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                }
                                                try {
                                                    context.startActivity(intent)
                                                } catch (_: Throwable) {}
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Copy",
                                            icon = Icons.Default.ContentCopy,
                                            iconTint = Color(0xFF2196F3),
                                            onClick = {
                                                selectedAddressForMenu = null
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Address", menuAddress))
                                                android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Address copied"), android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Edit contact",
                                            icon = Icons.Default.Edit,
                                            iconTint = Color(0xFF9C27B0),
                                            onClick = {
                                                selectedAddressForMenu = null
                                                if (contact != null) {
                                                    navigator.navigate(ContactEditScreenDestination(contactId = contact.id))
                                                }
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Edit location",
                                            icon = Icons.Default.Edit,
                                            iconTint = Color(0xFF9C27B0),
                                            onClick = {
                                                val addressToEdit = menuAddress
                                                selectedAddressForMenu = null
                                                editingAddressValue = addressToEdit
                                                originalAddressValue = addressToEdit
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Share",
                                            icon = Icons.Default.Share,
                                            iconTint = Color(0xFFFF9800),
                                            onClick = {
                                                selectedAddressForMenu = null
                                                val shareText = if (contact != null && displayName.isNotBlank() && displayName != "Unknown") {
                                                    "$displayName\n$menuAddress"
                                                } else {
                                                    menuAddress
                                                }
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Share contact")))
                                            }
                                        )
                                    }

                                    if (editingNumberValue != null) {
                                        var editedNumber by remember(editingNumberValue) { mutableStateOf(editingNumberValue ?: "") }
                                        AlertDialog(
                                            onDismissRequest = {
                                                editingNumberValue = null
                                                originalNumberValue = null
                                            },
                                            shape = RoundedCornerShape(28.dp),
                                            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit number")) },
                                            text = {
                                                OutlinedTextField(
                                                    value = editedNumber,
                                                    onValueChange = { editedNumber = it },
                                                    label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Phone number")) },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            },
                                            confirmButton = {
                                                TextButton(
                                                    onClick = {
                                                        val oldNum = originalNumberValue ?: ""
                                                        val newNum = editedNumber.trim()
                                                        editingNumberValue = null
                                                        originalNumberValue = null
                                                        if (newNum.isNotBlank() && newNum != oldNum) {
                                                            if (contact != null) {
                                                                val updatedPhones = if (contact.phones.isNotEmpty()) {
                                                                    contact.phones.map { phone ->
                                                                        if (phone.number == oldNum || numbersLikelyMatch(phone.number, oldNum)) {
                                                                            phone.copy(number = newNum)
                                                                        } else phone
                                                                    }
                                                                } else {
                                                                    listOf(ContactPhone(number = newNum))
                                                                }
                                                                val updatedPhoneNumbers = contact.phoneNumbers.map { num ->
                                                                    if (num == oldNum || numbersLikelyMatch(num, oldNum)) newNum else num
                                                                }.let { if (newNum !in it) it + newNum else it }
                                                                val updatedContact = contact.copy(
                                                                    phones = updatedPhones,
                                                                    phoneNumbers = updatedPhoneNumbers
                                                                )
                                                                contactsViewModel.saveContact(
                                                                    contact = updatedContact,
                                                                    originalContact = contact,
                                                                    updateAllAccounts = true
                                                                )
                                                                if (contactDefaultNumber == oldNum) {
                                                                    prefs.setContactDefaultNumber(contactSimKey, newNum)
                                                                }
                                                                android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Number updated"), android.widget.Toast.LENGTH_SHORT).show()
                                                            } else {
                                                                navigator.navigate(ContactEditScreenDestination(initialPhone = newNum))
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Save"))
                                                }
                                            },
                                            dismissButton = {
                                                TextButton(
                                                    onClick = {
                                                        editingNumberValue = null
                                                        originalNumberValue = null
                                                    }
                                                ) {
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                                                }
                                            }
                                        )
                                    }

                                    if (editingEmailValue != null) {
                                        var editedEmail by remember(editingEmailValue) { mutableStateOf(editingEmailValue ?: "") }
                                        AlertDialog(
                                            onDismissRequest = {
                                                editingEmailValue = null
                                                originalEmailValue = null
                                            },
                                            shape = RoundedCornerShape(28.dp),
                                            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit email")) },
                                            text = {
                                                OutlinedTextField(
                                                    value = editedEmail,
                                                    onValueChange = { editedEmail = it },
                                                    label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Email")) },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            },
                                            confirmButton = {
                                                TextButton(
                                                    onClick = {
                                                        val oldEmail = originalEmailValue ?: ""
                                                        val newEmail = editedEmail.trim()
                                                        editingEmailValue = null
                                                        originalEmailValue = null
                                                        if (newEmail.isNotBlank() && newEmail != oldEmail) {
                                                            if (contact != null) {
                                                                val updatedEmails = contact.emails.map { email ->
                                                                    if (email == oldEmail) newEmail else email
                                                                }.let { if (newEmail !in it) it + newEmail else it }
                                                                val updatedContact = contact.copy(emails = updatedEmails)
                                                                contactsViewModel.saveContact(
                                                                    contact = updatedContact,
                                                                    originalContact = contact,
                                                                    updateAllAccounts = true
                                                                )
                                                                android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Email updated"), android.widget.Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Save"))
                                                }
                                            },
                                            dismissButton = {
                                                TextButton(
                                                    onClick = {
                                                        editingEmailValue = null
                                                        originalEmailValue = null
                                                    }
                                                ) {
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                                                }
                                            }
                                        )
                                    }

                                    if (editingAddressValue != null) {
                                        var editedAddress by remember(editingAddressValue) { mutableStateOf(editingAddressValue ?: "") }
                                        AlertDialog(
                                            onDismissRequest = {
                                                editingAddressValue = null
                                                originalAddressValue = null
                                            },
                                            shape = RoundedCornerShape(28.dp),
                                            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit location")) },
                                            text = {
                                                OutlinedTextField(
                                                    value = editedAddress,
                                                    onValueChange = { editedAddress = it },
                                                    label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Location")) },
                                                    singleLine = false,
                                                    maxLines = 3,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            },
                                            confirmButton = {
                                                TextButton(
                                                    onClick = {
                                                        val oldAddress = originalAddressValue ?: ""
                                                        val newAddress = editedAddress.trim()
                                                        editingAddressValue = null
                                                        originalAddressValue = null
                                                        if (newAddress.isNotBlank() && newAddress != oldAddress) {
                                                            if (contact != null) {
                                                                val updatedAddresses = contact.addresses.map { addr ->
                                                                    if (addr == oldAddress) newAddress else addr
                                                                }.let { if (newAddress !in it) it + newAddress else it }
                                                                val updatedContact = contact.copy(addresses = updatedAddresses)
                                                                contactsViewModel.saveContact(
                                                                    contact = updatedContact,
                                                                    originalContact = contact,
                                                                    updateAllAccounts = true
                                                                )
                                                                android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Location updated"), android.widget.Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Save"))
                                                }
                                            },
                                            dismissButton = {
                                                TextButton(
                                                    onClick = {
                                                        editingAddressValue = null
                                                        originalAddressValue = null
                                                    }
                                                ) {
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                                                }
                                            }
                                        )
                                    }

                                    // Copy / Share / Move / Delete — the same actions available from the
                                    // contact's long-press context menu, surfaced here too since a contact
                                    // opened straight from search/details had no way to reach them otherwise.
                                    // Visibility follows Settings → Appearance → Context Menu Elements (Contacts).
                                    if (contact != null && contactInfoActionKeys.isNotEmpty()) {
                                        HorizontalDivider(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState())
                                                .padding(horizontal = 8.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                                        ) {
                                            contactInfoActionKeys.forEach { key ->
                                                when (key) {
                                                    "copy_number" -> RivoExpressiveButton(
                                                        icon = Icons.Default.ContentCopy,
                                                        label = "Copy",
                                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                                        size = 48.dp,
                                                        iconSize = 20.dp,
                                                        onClick = {
                                                            val number = contact.phoneNumbers.firstOrNull() ?: displayPhone
                                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Phone number", number))
                                                            android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Number copied"), android.widget.Toast.LENGTH_SHORT).show()
                                                        }
                                                    )
                                                    "video_call" -> if (videoCallTarget.isNotBlank()) {
                                                        RivoExpressiveButton(
                                                            icon = Icons.Default.Videocam,
                                                            label = "Video",
                                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                                            size = 48.dp,
                                                            iconSize = 20.dp,
                                                            onClick = {
                                                                videoCallLauncher.startVideoCall(videoCallTarget, contact?.name)
                                                            },
                                                            onLongClick = {
                                                                videoCallLauncher.chooseVideoApp(videoCallTarget, contact?.name)
                                                            }
                                                        )
                                                    }
                                                    "share_contact" -> RivoExpressiveButton(
                                                        icon = Icons.Default.Share,
                                                        label = "Share",
                                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                                        size = 48.dp,
                                                        iconSize = 20.dp,
                                                        onClick = {
                                                            val numbersToShare = if (contactPhoneNumbers.isNotEmpty()) contactPhoneNumbers else contact.phoneNumbers
                                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                                type = "text/plain"
                                                                putExtra(Intent.EXTRA_TEXT, "$displayName\n${numbersToShare.joinToString(", ")}")
                                                            }
                                                            context.startActivity(Intent.createChooser(shareIntent, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Share contact")))
                                                        }
                                                    )
                                                    "search_web" -> if (displayPhone.isNotBlank() && displayPhone != "Unknown") {
                                                        RivoExpressiveButton(
                                                            icon = Icons.Default.Search,
                                                            label = "Web",
                                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                                            size = 48.dp,
                                                            iconSize = 20.dp,
                                                            onClick = {
                                                                com.coolappstore.everdialer.by.svhp.controller.util.searchNumberOnWeb(context, displayPhone)
                                                            }
                                                        )
                                                    }
                                                    "move_contact" -> RivoExpressiveButton(
                                                        icon = Icons.Default.DriveFileMove,
                                                        label = "Move",
                                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                                        size = 48.dp,
                                                        iconSize = 20.dp,
                                                        onClick = { showMoveDialog = true }
                                                    )
                                                    "delete_contact" -> RivoExpressiveButton(
                                                        icon = Icons.Default.Delete,
                                                        label = "Delete",
                                                        containerColor = if (isSaturatedActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.errorContainer,
                                                        contentColor = if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onErrorContainer,
                                                        size = 48.dp,
                                                        iconSize = 20.dp,
                                                        onClick = { showDeleteConfirm = true }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }

                    // Social — contact through WhatsApp / WA Business / Telegram / Meet / Truecaller. Only displayed when at least
                    // one social app is installed and enabled on the device. Individual apps are only shown if installed/enabled.
                    "social" -> {
                        if (showSocial && hasAnySocialApp) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                RivoExpressiveCard(
                                    title = "Social",
                                    icon = Icons.Default.Share,
                                    containerColor = cardBg,
                                    contentHorizontalPadding = 0.dp
                                ) {
                                    val socialScrollState = rememberScrollState()
                                    val isScrollable = socialScrollState.maxValue > 0
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(socialScrollState)
                                                .padding(horizontal = 16.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (whatsAppInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Chat, iconBitmap = whatsAppIcon, label = "WhatsApp", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("whatsapp")
                                                    }
                                                )
                                            }
                                            if (whatsAppBusinessInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Chat, iconBitmap = whatsAppBusinessIcon, label = "WA Business", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("whatsapp_business")
                                                    }
                                                )
                                            }
                                            if (telegramInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Send, iconBitmap = telegramIcon, label = "Telegram", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("telegram")
                                                    }
                                                )
                                            }
                                            if (meetInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.VideoCall, iconBitmap = meetIcon, label = "Meet", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("googlemeet")
                                                    }
                                                )
                                            }
                                            if (truecallerInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Search, iconBitmap = truecallerIcon, label = "Truecaller", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("truecaller")
                                                    }
                                                )
                                            }
                                            RivoExpressiveButton(
                                                modifier = Modifier.widthIn(min = 76.dp),
                                                icon = Icons.Default.Work,
                                                iconBitmap = linkedInIcon,
                                                label = "LinkedIn",
                                                size = 56.dp,
                                                iconSize = 22.dp,
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = MaterialTheme.colorScheme.onSurface,
                                                onClick = {
                                                    showAppQuickActions = "linkedin"
                                                }
                                            )
                                            if (signalInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Chat, iconBitmap = signalIcon, label = "Signal", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("signal")
                                                    }
                                                )
                                            }
                                            if (viberInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Call, iconBitmap = viberIcon, label = "Viber", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("viber")
                                                    }
                                                )
                                            }
                                            if (skypeInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Videocam, iconBitmap = skypeIcon, label = "Skype", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("skype")
                                                    }
                                                )
                                            }
                                            if (wechatInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Chat, iconBitmap = wechatIcon, label = "WeChat", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("wechat")
                                                    }
                                                )
                                            }
                                            if (lineInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Chat, iconBitmap = lineIcon, label = "LINE", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("line")
                                                    }
                                                )
                                            }
                                            if (imoInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Videocam, iconBitmap = imoIcon, label = "imo", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        if (displayPhone == "Unknown") return@RivoExpressiveButton
                                                        chooseSocialApp("imo")
                                                    }
                                                )
                                            }
                                            if (instagramInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Share, iconBitmap = instagramIcon, label = "Instagram", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        showAppQuickActions = "instagram"
                                                    }
                                                )
                                            }
                                            if (messengerInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Chat, iconBitmap = messengerIcon, label = "Messenger", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        showAppQuickActions = "messenger"
                                                    }
                                                )
                                            }
                                            if (snapchatInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Chat, iconBitmap = snapchatIcon, label = "Snapchat", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        showAppQuickActions = "snapchat"
                                                    }
                                                )
                                            }
                                            if (discordInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Chat, iconBitmap = discordIcon, label = "Discord", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        showAppQuickActions = "discord"
                                                    }
                                                )
                                            }
                                            if (xInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Share, iconBitmap = xIcon, label = "X", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        showAppQuickActions = "x"
                                                    }
                                                )
                                            }
                                            if (zoomInstalled) {
                                                RivoExpressiveButton(
                                                    modifier = Modifier.widthIn(min = 76.dp),
                                                    icon = Icons.Default.Videocam, iconBitmap = zoomIcon, label = "Zoom", size = 56.dp, iconSize = 22.dp, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, contentColor = MaterialTheme.colorScheme.onSurface, onClick = {
                                                        showAppQuickActions = "zoom"
                                                    }
                                                )
                                            }
                                        }
                                        if (isScrollable) {
                                            Spacer(Modifier.height(6.dp))
                                            val trackWidth = 48.dp
                                            val thumbWidth = 18.dp
                                            val progress = (socialScrollState.value.toFloat() / socialScrollState.maxValue.toFloat()).coerceIn(0f, 1f)
                                            Box(
                                                modifier = Modifier
                                                    .width(trackWidth)
                                                    .height(4.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .offset(x = (trackWidth - thumbWidth) * progress)
                                                        .width(thumbWidth)
                                                        .fillMaxHeight()
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primary)
                                                )
                                            }
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }

                    // Description section (synced with Microsoft Exchange / Gmail contact notes via ContactsContract)
                    "description" -> {
                        if (showDescription) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                val accountsForDescription = remember(contactAccounts, selectedVisibilityAccount) {
                                    val sel = selectedVisibilityAccount
                                    if (sel != null) {
                                        contactAccounts.filter {
                                            it.rawContactId == sel.rawContactId ||
                                            ((it.accountType ?: "") == (sel.accountType ?: "") && (it.accountName ?: "") == (sel.accountName ?: ""))
                                        }
                                    } else {
                                        contactAccounts
                                    }
                                }

                                data class UniqueDescItem(
                                    val text: String,
                                    val accounts: List<ContactAccountInfo>,
                                    val primaryAccount: ContactAccountInfo
                                )

                                val uniqueDescriptions = remember(accountsForDescription, contact?.note) {
                                    val list = mutableListOf<UniqueDescItem>()
                                    for (acc in accountsForDescription) {
                                        val desc = acc.description?.trim()
                                        if (!desc.isNullOrBlank()) {
                                            val existingIndex = list.indexOfFirst { it.text == desc }
                                            if (existingIndex >= 0) {
                                                val existing = list[existingIndex]
                                                list[existingIndex] = existing.copy(accounts = existing.accounts + acc)
                                            } else {
                                                list.add(UniqueDescItem(text = desc, accounts = listOf(acc), primaryAccount = acc))
                                            }
                                        }
                                    }
                                    if (list.isEmpty() && selectedVisibilityAccount == null && !contact?.note.isNullOrBlank()) {
                                        val fallbackAcc = contactAccounts.firstOrNull() ?: ContactAccountInfo(
                                            rawContactId = 0L,
                                            accountType = null,
                                            accountName = null,
                                            displayName = "Device Storage",
                                            isReadOnly = false,
                                            isSim = false
                                        )
                                        list.add(UniqueDescItem(text = contact.note!!.trim(), accounts = listOf(fallbackAcc), primaryAccount = fallbackAcc))
                                    }
                                    list
                                }

                                RivoExpressiveCard(
                                    title = "Description (Synced Notes)",
                                    icon = Icons.Default.Description,
                                    containerColor = cardBg,
                                    trailingContent = {
                                        if (contact != null) {
                                            Box {
                                                IconButton(
                                                    onClick = { showDescriptionOverflowMenu = true },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.MoreVert,
                                                        contentDescription = "Description options",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                DropdownMenu(
                                                    expanded = showDescriptionOverflowMenu,
                                                    onDismissRequest = { showDescriptionOverflowMenu = false },
                                                    shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp)
                                                ) {
                                                    DropdownMenuItem(
                                                        text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Visibility")) },
                                                        leadingIcon = {
                                                            Icon(
                                                                Icons.Default.Visibility,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        },
                                                        onClick = {
                                                            showDescriptionOverflowMenu = false
                                                            showVisibilityDialog = true
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                ) {
                                    if (selectedVisibilityAccount != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.FilterList,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Visibility: ${selectedVisibilityAccount!!.displayName}"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = { selectedVisibilityAccount = null },
                                                modifier = Modifier.size(18.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "Clear visibility filter",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (uniqueDescriptions.isNotEmpty()) {
                                        uniqueDescriptions.forEachIndexed { index, item ->
                                            var isExpanded by remember(item.text) { mutableStateOf(false) }
                                            var hasMoreThan5Lines by remember(item.text) {
                                                mutableStateOf(item.text.lines().size > 5)
                                            }

                                            if (contactAccounts.size > 1 || selectedVisibilityAccount != null) {
                                                val locationNames = item.accounts.map { it.displayName }.distinct().joinToString(", ")
                                                val locationIcon: androidx.compose.ui.graphics.vector.ImageVector = when {
                                                    item.accounts.all { it.isSim } -> Icons.Default.SimCard
                                                    item.accounts.all { it.accountType?.contains("google", ignoreCase = true) == true } -> Icons.Default.AccountCircle
                                                    item.accounts.all { it.accountType != null } -> Icons.Default.Sync
                                                    else -> Icons.Default.PhoneAndroid
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Icon(
                                                        locationIcon,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        text = locationNames,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }

                                            val annotated = buildClickableAnnotatedString(item.text)
                                            SelectionContainer {
                                                Text(
                                                    text = annotated,
                                                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                                                    maxLines = if (isExpanded) Int.MAX_VALUE else 5,
                                                    overflow = TextOverflow.Ellipsis,
                                                    onTextLayout = { textLayoutResult ->
                                                        if ((textLayoutResult.lineCount > 5 || textLayoutResult.hasVisualOverflow) && !hasMoreThan5Lines) {
                                                            hasMoreThan5Lines = true
                                                        }
                                                    }
                                                )
                                            }

                                            if (hasMoreThan5Lines) {
                                                TextButton(
                                                    onClick = { isExpanded = !isExpanded },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Icon(
                                                        if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (isExpanded) "Show less" else "Show more"))
                                                }
                                            }

                                            if (contact != null) {
                                                TextButton(
                                                    onClick = {
                                                        editingTargetAccount = if (item.accounts.size == contactAccounts.size) null else item.primaryAccount
                                                        editingInitialDescription = item.text
                                                        showDescriptionEditor = true
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    val editLabel = if (uniqueDescriptions.size > 1) {
                                                        val names = item.accounts.map { it.displayName }.distinct().joinToString(", ")
                                                        "${com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit description")} ($names)"
                                                    } else {
                                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit description")
                                                    }
                                                    Text(editLabel)
                                                }
                                            }

                                            if (index < uniqueDescriptions.size - 1) {
                                                HorizontalDivider(
                                                    Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                )
                                            }
                                        }

                                        if (selectedVisibilityAccount == null && contact != null) {
                                            val accountsWithoutDesc = contactAccounts.filter { it.description.isNullOrBlank() && !it.isReadOnly }
                                            if (accountsWithoutDesc.isNotEmpty()) {
                                                HorizontalDivider(
                                                    Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                                )
                                                TextButton(
                                                    onClick = {
                                                        editingTargetAccount = accountsWithoutDesc.firstOrNull()
                                                        editingInitialDescription = ""
                                                        showDescriptionEditor = true
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Add description for another location..."))
                                                }
                                            }
                                        }
                                    } else {
                                        if (contact != null) {
                                            if (selectedVisibilityAccount != null) {
                                                Text(
                                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("No description in ${selectedVisibilityAccount!!.displayName}"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                                                )
                                            }
                                            TextButton(
                                                onClick = {
                                                    editingTargetAccount = selectedVisibilityAccount
                                                    editingInitialDescription = ""
                                                    showDescriptionEditor = true
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                                        if (selectedVisibilityAccount != null) "Add description for ${selectedVisibilityAccount!!.displayName}..."
                                                        else "Add description..."
                                                    )
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Save contact to sync description with Google & Exchange"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }

                    // Notes section (between Contact Info and Recent Activity)
                    "notes" -> {
                        if (showNotes) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                var currentNote by remember(displayName, displayPhone) {
                                    mutableStateOf(NoteManager.readNote(context, displayName, displayPhone))
                                }
                                LaunchedEffect(showNoteEditor) {
                                    if (!showNoteEditor) currentNote = NoteManager.readNote(context, displayName, displayPhone)
                                }
                                var isNoteExpanded by remember(currentNote) { mutableStateOf(false) }
                                var hasNoteMoreThan5Lines by remember(currentNote) {
                                    mutableStateOf(currentNote.lines().size > 5)
                                }

                                RivoExpressiveCard(title = "Note (Phone Only)", icon = Icons.Default.Note, containerColor = cardBg) {
                                    if (currentNote.isNotBlank()) {
                                        // Inline preview with selectable text and clickable links
                                        val annotated = buildClickableAnnotatedString(currentNote)
                                        SelectionContainer {
                                            Text(
                                                text = annotated,
                                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                                                maxLines = if (isNoteExpanded) Int.MAX_VALUE else 5,
                                                overflow = TextOverflow.Ellipsis,
                                                onTextLayout = { textLayoutResult ->
                                                    if ((textLayoutResult.lineCount > 5 || textLayoutResult.hasVisualOverflow) && !hasNoteMoreThan5Lines) {
                                                        hasNoteMoreThan5Lines = true
                                                    }
                                                }
                                            )
                                        }
                                        if (hasNoteMoreThan5Lines) {
                                            TextButton(
                                                onClick = { isNoteExpanded = !isNoteExpanded },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(
                                                    if (isNoteExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (isNoteExpanded) "Show less" else "Show more"))
                                            }
                                        }
                                        HorizontalDivider(Modifier.padding(horizontal = 4.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    }
                                    TextButton(
                                        onClick = { showNoteEditor = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (currentNote.isBlank()) "Add note..." else "Edit note"))
                                    }

                                    // When "Integrate Notes Section" is turned OFF in Settings → Calls & System,
                                    // this app Notes section and the call recording notes (kept inside Ever Call
                                    // Recorder's playback screen) are merged: surface a quick link here so both
                                    // notes live in one place from the user's perspective. When the toggle is ON
                                    // (default) the two notes sections stay fully separate, as before.
                                    val integrateNotes = remember(settingsVer) {
                                        prefs.getBoolean(PreferenceManager.KEY_INTEGRATE_NOTES, true)
                                    }
                                    if (AppFeatures.isCallRecorderAvailable && !integrateNotes) {
                                        HorizontalDivider(Modifier.padding(horizontal = 4.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        TextButton(
                                            onClick = {
                                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                                                    AppFeatures.openRecorderMainActivity(context)
                                                } else {
                                                    android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Call Recording requires Android 11 or newer"), android.widget.Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.FiberManualRecord, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                            Spacer(Modifier.width(6.dp))
                                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("View call recording notes for this contact"))
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }

                    // Events & More
                    "events" -> {
                        if (showEvents && contact != null && (contact.events.isNotEmpty() || contact.addresses.isNotEmpty())) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                RivoExpressiveCard(title = "Events & More", icon = Icons.Default.Event, containerColor = cardBg) {
                                    contact.events.forEachIndexed { index, event ->
                                        val isBirthday = event.type == ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY
                                        RivoListItem(headline = event.date, supporting = event.label ?: if (isBirthday) "Birthday" else "Event", leadingIcon = if (isBirthday) Icons.Outlined.Cake else Icons.Outlined.Event, onClick = {})
                                        if (index < contact.events.size - 1 || contact.addresses.isNotEmpty()) {
                                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        }
                                    }
                                    contact.addresses.forEachIndexed { index, address ->
                                        RivoListItem(headline = address, supporting = "Address", leadingIcon = Icons.Default.LocationOn, onClick = {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$address")))
                                        })
                                        if (index < contact.addresses.size - 1) {
                                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }

                    // Recent Activity
                    "recent_activity" -> {
                        if (showRecentActivity && contactLogs.isNotEmpty()) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                RivoExpressiveCard(
                                    title = "Recent Activity",
                                    icon = Icons.Default.History,
                                    containerColor = cardBg,
                                    trailingContent = {
                                        val targetNum = contactLogs.firstOrNull()?.number ?: displayPhone
                                        if (targetNum.isNotBlank() && targetNum != "Unknown") {
                                            IconButton(
                                                onClick = { initiateCall(targetNum) },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource(callIconRes),
                                                    contentDescription = "Call",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Column(modifier = Modifier.animateContentSize()) {
                                        val isNewCallLogsLogic = prefs.getBoolean(PreferenceManager.KEY_NEW_CALL_LOGS_LOGIC, false)
                                        contactLogs.take(3).forEachIndexed { index, log ->
                                            if (isNewCallLogsLogic) {
                                                CallLogTileSimple(
                                                    log = log,
                                                    onCallClick = { initiateCall(it.number) }
                                                )
                                            } else {
                                                val matchingRecording = remember(log, allRecordings, contactPhoneNumbers) {
                                                    findMatchingRecording(log, allRecordings, contactPhoneNumbers)
                                                }
                                                CallLogTileSimple(
                                                    log = log,
                                                    matchingRecording = matchingRecording,
                                                    onRecordingClick = { rec ->
                                                        NavBarVisibilityState.hideForSettingsEntry = true
                                                        navigator.navigate(
                                                            RecordingsScreenDestination(
                                                                openedFromSettings = true,
                                                                openedRecordingUri = rec.uri.toString()
                                                            )
                                                        )
                                                    },
                                                    onCallClick = { initiateCall(it.number) }
                                                )
                                            }
                                            if (index < 2 && index < contactLogs.size - 1) {
                                                HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                            }
                                        }
                                        if (contactLogs.size > 3) {
                                            TextButton(
                                                onClick = {
                                                    navigator.navigate(
                                                        CallLogDetailScreenDestination(
                                                            contactId = contactId?.takeIf { it.isNotBlank() && it != "null" },
                                                            phoneNumber = phoneNumber?.takeIf { it.isNotBlank() && it != "null" }
                                                        )
                                                    )
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Show full history"))
                                            }
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }

                    // Choose Sim — per-contact override of which SIM is used to call this contact
                    // (saved or unsaved), defaulting to "According to Settings". Available for every
                    // contact, so it always shows here regardless of whether Recent Activity or
                    // Saved In end up rendering around it.
                    "choose_sim" -> {
                        if (showChooseSim) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                RivoExpressiveCard(title = "Choose Sim", icon = Icons.Default.SimCard, containerColor = cardBg) {
                                    RivoListItem(
                                        headline = simChoiceLabel(contactSimChoice),
                                        supporting = "Sim used to call this contact",
                                        leadingIcon = Icons.Default.SimCard,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { showChooseSimDialog = true }
                                    )
                                }
                                }
                            }
                        }
                    }

                    // Calling Backgrounds — per-contact override for incoming and ongoing call screens
                    "calling_backgrounds" -> {
                        if (showCallingBackgrounds) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                val incomingContactBgType = remember(settingsVer, contactSimKey) {
                                    prefs.getString("contact_${contactSimKey}_incoming_bg_type", null)
                                }
                                val ongoingContactBgType = remember(settingsVer, contactSimKey) {
                                    prefs.getString("contact_${contactSimKey}_ongoing_bg_type", null)
                                }
                                val incomingContactPfpType = remember(settingsVer, contactSimKey) {
                                    prefs.getString("contact_${contactSimKey}_incoming_custom_pfp_type", null)
                                }
                                val ongoingContactPfpType = remember(settingsVer, contactSimKey) {
                                    prefs.getString("contact_${contactSimKey}_ongoing_custom_pfp_type", null)
                                }
                                val isCustomized = (incomingContactBgType != null && incomingContactBgType != "none" && incomingContactBgType != "default") ||
                                    (ongoingContactBgType != null && ongoingContactBgType != "none" && ongoingContactBgType != "default") ||
                                    (incomingContactPfpType != null && incomingContactPfpType != "none" && incomingContactPfpType != "default") ||
                                    (ongoingContactPfpType != null && ongoingContactPfpType != "none" && ongoingContactPfpType != "default")
                                val customSupporting = if (isCustomized) "Custom background & PFP configured" else "According to Settings (Default)"

                                RivoExpressiveCard(title = "Background And Contact PFP Customisation", icon = Icons.Default.Wallpaper, containerColor = cardBg) {
                                    RivoListItem(
                                        headline = "Background And Contact PFP Customisation",
                                        supporting = customSupporting,
                                        leadingIcon = Icons.Default.Wallpaper,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { showBackgroundPfpChoiceDialog = true }
                                    )
                                }
                                }
                            }
                        }
                    }

                    // Ringtone — per-contact custom ringtone, defaulting to the system ringtone.
                    // Only meaningful for a saved contact (writes to ContactsContract by contact id).
                    "ringtone" -> {
                        if (showRingtone && contact != null) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                RivoExpressiveCard(title = "Ringtone", icon = Icons.Default.MusicNote, containerColor = cardBg) {
                                    RivoListItem(
                                        headline = contactRingtoneLabel,
                                        supporting = "Ringtone for calls from this contact",
                                        leadingIcon = Icons.Default.MusicNote,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { openRingtonePicker() }
                                    )
                                }
                                }
                            }
                        }
                    }

                    // Choose Default Number — only meaningful (and only shown) when the contact has
                    // 2+ saved numbers, e.g. one saved with a country code and one without.
                    "choose_default_number" -> {
                        if (showChooseDefaultNumber && contact != null && contactPhoneNumbers.size > 1) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                RivoExpressiveCard(title = "Choose Default Number", icon = Icons.Default.Numbers, containerColor = cardBg) {
                                    RivoListItem(
                                        headline = contactDefaultNumber ?: "Ask Every Time",
                                        supporting = "Number used when calling this contact",
                                        leadingIcon = Icons.Default.Numbers,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { showChooseDefaultNumberDialog = true }
                                    )
                                }
                                }
                            }
                        }
                    }

                    // Saved In — shows the user which account(s) this contact actually lives in
                    // (Google account(s), SIM, phone storage, etc.), since a contact merged across
                    // multiple sources can be stored in more than one place at once.
                    "saved_in" -> {
                        val displaySourceAccounts = if (contact != null && contact.sourceAccounts.isNotEmpty()) {
                            contact.sourceAccounts
                        } else {
                            contactAccounts.map { it.displayName }.distinct()
                        }
                        if (showSavedIn && contact != null && displaySourceAccounts.isNotEmpty()) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                RivoExpressiveCard(title = "Saved In", icon = Icons.Default.Storage, containerColor = cardBg) {
                                    displaySourceAccounts.forEachIndexed { index, source ->
                                        val icon = when {
                                            source.startsWith("SIM", ignoreCase = true) -> Icons.Default.SimCard
                                            source.equals("Device Storage", ignoreCase = true) -> Icons.Default.PhoneAndroid
                                            source.equals("WhatsApp", ignoreCase = true) -> Icons.Default.Chat
                                            else -> Icons.Default.AccountCircle
                                        }
                                        RivoListItem(headline = source, leadingIcon = icon, onClick = {})
                                        if (index < displaySourceAccounts.size - 1) {
                                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }

                    // Contact Info Settings — quick shortcut to Settings → Appearance → Contact Info Settings
                    "contact_info_settings" -> {
                        if (showContactInfoSettings) {
                            item {
                                RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                RivoExpressiveCard(containerColor = cardBg) {
                                    RivoListItem(
                                        headline = "Contact Info Settings",
                                        supporting = "Customize contact display, profile picture size, shape, and element order",
                                        leadingIcon = Icons.Default.Settings,
                                        iconContainerColor = Color(0xFF673AB7),
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = {
                                            navigator.navigate(ContactInfoSettingsScreenDestination())
                                        }
                                    )
                                }
                                }
                            }
                        }
                    }
                }
            }
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ContactDetailsHeaderContent()
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                            .statusBarsPadding(),
                        contentPadding = PaddingValues(start = 8.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (showQuickActions) {
                            item { ContactQuickActionsContent() }
                        }
                        contactDetailsSections(includeQuickActions = false)
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { ContactDetailsHeaderContent() }
                    contactDetailsSections(includeQuickActions = true)
                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
            }

        ContactPfpPreviewDialog(
            visible = showPfpPreview,
            displayName = displayName,
            photoUri = contact?.photoUri,
            transformOrigin = pfpTransformOrigin,
            shape = pfpShape,
            onDismissRequest = { showPfpPreview = false }
        )
    }
    }

    if (showAddContactChoiceDialog) {
        val phoneToAdd = phoneNumber ?: selectedNumberForMenu ?: displayPhone.takeIf { it != "Unknown" } ?: ""
        AddContactChoiceDialog(
            visible = showAddContactChoiceDialog,
            phoneNumber = phoneToAdd,
            onDismissRequest = { showAddContactChoiceDialog = false },
            navigator = navigator
        )
    }
}

@Composable
fun QrCodeDialog(name: String, phone: String?, email: String?, onDismiss: () -> Unit) {
    val vCard = remember(name, phone, email) { QrCodeUtils.generateVCard(name, phone, email) }
    val qrBitmap = remember(vCard) { QrCodeUtils.generateQrCode(vCard, 600) }
    Dialog(onDismissRequest = onDismiss) {
        com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity {
            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Contact QR"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    qrBitmap?.let {
                        Image(bitmap = it.asImageBitmap(), contentDescription = "QR Code", modifier = Modifier.size(240.dp).background(Color.White, RoundedCornerShape(12.dp)).padding(12.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                    Text(phone ?: "", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Close")) }
                }
            }
        }
    }
}

private fun buildClickableAnnotatedString(text: String): AnnotatedString {
    val urlPattern = android.util.Patterns.WEB_URL
    return buildAnnotatedString {
        var lastIdx = 0
        val matcher = urlPattern.matcher(text)
        while (matcher.find()) {
            val start = matcher.start()
            val end = matcher.end()
            append(text.substring(lastIdx, start))
            val rawUrl = matcher.group()
            val fullUrl = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) rawUrl else "https://$rawUrl"
            val link = LinkAnnotation.Url(
                url = fullUrl,
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = Color(0xFF1E88E5),
                        textDecoration = TextDecoration.Underline
                    )
                )
            )
            withLink(link) {
                append(rawUrl)
            }
            lastIdx = end
        }
        append(text.substring(lastIdx))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DescriptionEditorDialog(
    contactName: String,
    initialDescription: String,
    accounts: List<ContactAccountInfo> = emptyList(),
    initialSelectedAccount: ContactAccountInfo? = null,
    onSave: (note: String, targetAccount: ContactAccountInfo?, updateAll: Boolean) -> Unit,
    onDelete: (targetAccount: ContactAccountInfo?, updateAll: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(initialDescription) { mutableStateOf(initialDescription) }
    val writableAccounts = remember(accounts) { accounts.filter { !it.isReadOnly } }
    var updateAllLinkedAccounts by remember(initialSelectedAccount) {
        mutableStateOf(initialSelectedAccount == null)
    }
    var selectedTarget by remember(initialSelectedAccount) {
        mutableStateOf(initialSelectedAccount)
    }
    var showAccountPickerDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = {
            onSave(text.trim(), selectedTarget, updateAllLinkedAccounts)
        },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Description (Synced Notes)"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Syncs with Gmail & Microsoft Exchange"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (initialDescription.isNotBlank()) {
                            IconButton(onClick = { onDelete(selectedTarget, updateAllLinkedAccounts) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete Description",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                        }
                        Button(
                            onClick = { onSave(text.trim(), selectedTarget, updateAllLinkedAccounts) },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Save")) }
                    }
                }

                if (writableAccounts.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    val (storageTitle, storageSubtitle, storageIcon) = remember(
                        writableAccounts,
                        selectedTarget,
                        updateAllLinkedAccounts
                    ) {
                        val locationNames = writableAccounts.map { it.displayName }.distinct()
                        val allLocationsText = if (locationNames.isNotEmpty()) locationNames.joinToString(", ") else "Device Storage"
                        if (updateAllLinkedAccounts || selectedTarget == null) {
                            Triple("Edit Location", "Present in: $allLocationsText", Icons.Default.Storage)
                        } else {
                            Triple("Edit Location", "Editing only in: ${selectedTarget?.displayName ?: ""}", Icons.Default.Edit)
                        }
                    }

                    RivoExpressiveCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAccountPickerDialog = true }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    storageIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(storageTitle),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(storageSubtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { showAccountPickerDialog = true },
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Change"))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp),
                    placeholder = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Enter contact description / notes...")) },
                    shape = RoundedCornerShape(16.dp),
                    minLines = 6
                )
            }
        }
    }

    if (showAccountPickerDialog) {
        Dialog(onDismissRequest = { showAccountPickerDialog = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit location"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                    )

                    val distinctWritableAccounts = remember(writableAccounts) {
                        writableAccounts.distinctBy { (it.accountType ?: "") to (it.accountName ?: "") }
                    }

                    if (distinctWritableAccounts.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    updateAllLinkedAccounts = true
                                    selectedTarget = null
                                    showAccountPickerDialog = false
                                }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("All locations (${distinctWritableAccounts.size})"),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit across all accounts by default (Recommended)"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (updateAllLinkedAccounts && selectedTarget == null) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }

                    distinctWritableAccounts.forEach { acc ->
                        val isSelected = !updateAllLinkedAccounts && selectedTarget?.let {
                            it.rawContactId == acc.rawContactId ||
                            ((it.accountType ?: "") == (acc.accountType ?: "") && (it.accountName ?: "") == (acc.accountName ?: ""))
                        } == true
                        val icon: androidx.compose.ui.graphics.vector.ImageVector = when {
                            acc.isSim -> Icons.Default.SimCard
                            acc.accountType?.contains("google", ignoreCase = true) == true -> Icons.Default.AccountCircle
                            acc.accountType != null -> Icons.Default.Sync
                            else -> Icons.Default.PhoneAndroid
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedTarget = acc
                                    updateAllLinkedAccounts = false
                                    showAccountPickerDialog = false
                                    if (text.isBlank() && !acc.description.isNullOrBlank()) {
                                        text = acc.description
                                    }
                                }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(acc.displayName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                if (!acc.accountName.isNullOrBlank()) {
                                    Text(
                                        acc.accountName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}
