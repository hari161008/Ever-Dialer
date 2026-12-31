package com.coolappstore.everdialer.by.svhp.view.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Reviews
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Message
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import androidx.compose.material.icons.outlined.NetworkCell
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.PhoneCallback
import androidx.compose.material.icons.outlined.PhoneDisabled
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.ScreenLockPortrait
import androidx.compose.material.icons.outlined.SwipeVertical
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.APP_VERSION
import com.coolappstore.everdialer.by.svhp.view.screen.settings.CardDivider
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.AutoMode
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ViewStream
import androidx.compose.material.icons.outlined.PictureInPicture
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.CallReceived
import androidx.compose.material.icons.outlined.CallMade
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Voicemail
import androidx.compose.material.icons.filled.Favorite
import com.ramcosta.composedestinations.generated.destinations.AboutAppScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ActionButtonsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeDiagnosticsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeLogScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModePresetsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeSchedulesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeStatsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AppIconsAndNamesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AutoBackupSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AutoHapticsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AvatarsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.BackgroundsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.BackupSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.BlockedNumbersScreenDestination
import com.ramcosta.composedestinations.generated.destinations.BlockedSmsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CallAccountsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactsAppIconsAndNamesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CustomHapticEditorScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DialerAppIconsAndNamesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DialpadButtonShapesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DialpadCustomisationScreenDestination
import com.ramcosta.composedestinations.generated.destinations.IconShapesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.LanguageSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.LiquidGlassElementsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.MainScreenSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.NotesSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.PfpShapesSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RingHapticScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsAppIconsAndNamesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsArchiveSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SpeedDialScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AnswerStyleScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AppSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.BiometricScreenDestination
import com.ramcosta.composedestinations.generated.destinations.StrangerModeScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CallLogsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CallerUIScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactInfoSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CustomEmojiScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CustomFontScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DialpadSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.FavouritesSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.NavigationSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DefaultMessageAppScreenDestination
import com.ramcosta.composedestinations.generated.destinations.IncomingCallUIScreenDestination
import com.ramcosta.composedestinations.generated.destinations.InterfaceScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RaiseToAnswerScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RainModeScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RecordingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SimAndCallPlacementScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SoundVibrationScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SwipeActionsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.UpdatesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.UssdCodesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.VoicemailSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.VolumeDndScreenDestination
import com.ramcosta.composedestinations.generated.destinations.PcConnectScreenDestination
import com.ramcosta.composedestinations.generated.destinations.PcSyncSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.NotificationsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsAppearanceSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsChatCustomizationScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsNotificationsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsSendingReceivingSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.TextAnimationScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CreateCallCategoryScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CreateSmsCategoryScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.delay
import androidx.compose.runtime.collectAsState
import org.koin.compose.koinInject
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.SearchHistoryManager

/**
 * Applied to a settings row so that tapping a search result can reveal *where* that setting
 * lives (scrolling it into view and flashing it) instead of silently firing its action.
 *
 * Shared across SettingsScreen and every settings sub-screen so a search result that points
 * into a nested screen (e.g. "Auto Redial" inside Call Settings) can be scrolled to and
 * highlighted there too, after navigating with a `highlightKey` nav arg.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.settingsSearchHighlight(
    key: String,
    highlightedKey: String?,
    onConsumed: () -> Unit
): Modifier {
    val requester = remember(key) { BringIntoViewRequester() }
    val isHighlighted = highlightedKey == key
    val flash = remember(key) { Animatable(0f) }
    val highlightColor = MaterialTheme.colorScheme.primary
    LaunchedEffect(isHighlighted) {
        if (isHighlighted) {
            // The target row may not have completed its first layout pass yet — this fires
            // right when we switch from search results back to the full list, or right as a
            // freshly-navigated screen composes. Wait a few frames and retry so bringIntoView()
            // always has valid layout coordinates to scroll to.
            var attempt = 0
            var succeeded = false
            while (!succeeded && attempt < 6) {
                try {
                    requester.bringIntoView()
                    succeeded = true
                } catch (_: Exception) {
                    // Not laid out yet — wait and retry.
                    delay(if (attempt == 0) 120L else 60L)
                }
                attempt++
            }
            flash.snapTo(1f)
            flash.animateTo(0f, animationSpec = tween(1200))
            onConsumed()
        }
    }
    return this
        .bringIntoViewRequester(requester)
        .drawWithContent {
            drawContent()
            if (flash.value > 0f) {
                drawRoundRect(
                    color = highlightColor.copy(alpha = 0.30f * flash.value),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
            }
        }
}

/**
 * A search result for the cross-page settings search box (see [SettingsSearchEntryPoint]).
 * Unlike the local search on the main Settings screen (which can just flash a row in place),
 * every entry here always navigates somewhere — either into the sub-screen that owns the
 * setting, or back to the main Settings screen with `highlightKey` set, so it works no matter
 * which settings page the search was performed from.
 */
data class GlobalSettingsSearchEntry(
    val title: String,
    val subtitle: String,
    val key: String,
    val icon: ImageVector,
    val iconContainerColor: Color,
    val titleLower: String = title.lowercase(),
    val subtitleLower: String = subtitle.lowercase(),
    val searchKeywords: String = "",
    val translateTitle: Boolean = true,
    val translateSubtitle: Boolean = true,
    val navigateTo: ((DestinationsNavigator) -> Unit)? = null
)

typealias SettingsSearchEntry = GlobalSettingsSearchEntry

private val GsColorPurple  = Color(0xFF9C27B0)
private val GsColorBlue    = Color(0xFF2196F3)
private val GsColorGreen   = Color(0xFF4CAF50)
private val GsColorTeal    = Color(0xFF009688)
private val GsColorIndigo  = Color(0xFF3F51B5)
private val GsColorBluGrey = Color(0xFF607D8B)
private val GsColorAmber   = Color(0xFFFFC107)
private val GsColorOrange  = Color(0xFFFF9800)
private val GsColorBrown   = Color(0xFF795548)
private val GsColorCyan    = Color(0xFF00BCD4)
private val GsColorRed     = Color(0xFFE53935)
private val GsColorPink    = Color(0xFFE91E63)

val globalSettingsSearchEntries: List<GlobalSettingsSearchEntry> by lazy {
    listOfNotNull(
        // ── Rows that live directly on the main Settings screen ─────────────────
        GlobalSettingsSearchEntry("Check For Updates", "Current version: v$APP_VERSION", "check_for_updates", Icons.Default.SystemUpdate, GsColorAmber),
        GlobalSettingsSearchEntry("Rate and Review", "Share your feedback about Ever Dialer", "rate_and_review", Icons.Default.Star, GsColorCyan),
        GlobalSettingsSearchEntry("Check Ratings and Reviews", "See what others are saying about Ever Dialer", "check_ratings", Icons.Default.Reviews, GsColorGreen),
        GlobalSettingsSearchEntry("More Apps", "Check out other apps from the developer", "more_apps", Icons.Default.Apps, GsColorIndigo),
        if (AppFeatures.isDonationAvailable) GlobalSettingsSearchEntry("Donate", "Support this open source project", "donate", Icons.Default.Favorite, GsColorRed) else null,
        GlobalSettingsSearchEntry("Appearance", "Themes, colors, and layout", "appearance", Icons.Outlined.Palette, GsColorPurple),
        GlobalSettingsSearchEntry("Tap Haptics", "Vibration on taps across the app", "tap_haptics", Icons.Outlined.Vibration, GsColorPurple),
        GlobalSettingsSearchEntry("Ring Haptic", "Incoming call vibration pattern, beat sync, and intensity", "ring_haptic", Icons.Outlined.RingVolume, GsColorPurple) { it.navigate(RingHapticScreenDestination) },
        GlobalSettingsSearchEntry("Auto Call Haptics", "Ring Haptic: Vibrate in sync with ringtone beats in real time", "auto_call_haptics", Icons.Outlined.GraphicEq, GsColorTeal) { it.navigate(AutoHapticsSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Edit Ring Haptic", "Ring Haptic: Record or customize your own haptic rhythm timeline", "custom_ring_haptic", Icons.Outlined.Tune, GsColorPurple) { it.navigate(CustomHapticEditorScreenDestination) },
        GlobalSettingsSearchEntry("Force Touch Engine", "Ring Haptic: Bypass system vibration restrictions via touch feedback engine", "force_touch_engine", Icons.Outlined.Vibration, GsColorBlue) { it.navigate(RingHapticScreenDestination) },
        GlobalSettingsSearchEntry("Scroll Haptics", "Vibrate on scroll gestures across the app", "scroll_haptics", Icons.Outlined.SwipeVertical, GsColorIndigo),
        GlobalSettingsSearchEntry("Authentication", "App lock, biometrics, PIN, password, or pattern", "authentication", Icons.Default.Fingerprint, Color(0xFF6750A4)),
        GlobalSettingsSearchEntry("Contacts Hider", "Hide contacts behind a secret code", "contacts_hider", Icons.Outlined.Lock, Color(0xFF5E35B1)),
        GlobalSettingsSearchEntry("Fake Call", "Schedule fake incoming calls without calling the real person", "fake_call", Icons.Outlined.PhoneCallback, GsColorRed),
        GlobalSettingsSearchEntry("Call Recording", "Open Ever Call Recorder", "call_recording", Icons.Default.FiberManualRecord, Color(0xFFE53935)),
        GlobalSettingsSearchEntry("Silence Unknown Callers", "Automatically decline calls from unknown numbers", "silence_unknown", Icons.Outlined.PhoneDisabled, GsColorRed),
        GlobalSettingsSearchEntry("Blocked Numbers", "Numbers you've blocked from calling you", "blocked_numbers", Icons.Outlined.PersonOff, GsColorBluGrey) { it.navigate(BlockedNumbersScreenDestination) },
        GlobalSettingsSearchEntry("System Blocked Numbers", "Open Android system blocked numbers manager", "system_blocked_numbers", Icons.Outlined.PersonOff, GsColorBluGrey) { it.navigate(BlockedNumbersScreenDestination) },
        GlobalSettingsSearchEntry("Notifications", "Missed calls, PC Connect, Call Recording, and 4G/5G Switcher notifications", "notifications", Icons.Outlined.Notifications, GsColorOrange) { it.navigate(NotificationsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Show blocked numbers in call logs", "Display calls from blocked numbers in your call history", "show_blocked_calls_in_call_logs", Icons.Outlined.PersonOff, GsColorBluGrey) { it.navigate(BlockedNumbersScreenDestination) },
        GlobalSettingsSearchEntry("Auto Check For Updates", "Automatically check for updates when the app opens", "auto_check_updates", Icons.Default.Autorenew, GsColorAmber) { it.navigate(UpdatesScreenDestination) },
        GlobalSettingsSearchEntry("Notify Updates", "Periodically check and notify when a new app update is available", "notify_updates", Icons.Outlined.NotificationsActive, GsColorAmber) { it.navigate(UpdatesScreenDestination) },
        GlobalSettingsSearchEntry("Compare Release Notes", "Compare release notes between versions", "compare_release_notes", Icons.Outlined.Description, GsColorBlue) { it.navigate(UpdatesScreenDestination) },
        GlobalSettingsSearchEntry("Backup And Restore", "Save or restore app configuration, preferences, calling cards, notes, contacts, call logs & recordings", "backup_and_restore", Icons.Default.Backup, GsColorGreen) { it.navigate(BackupSettingsScreenDestination(initialTab = 0)) },
        GlobalSettingsSearchEntry("Backup Contacts", "Backup & Restore: Export contacts in VCF, CSV, or JSON format", "backup_contacts", Icons.Outlined.Contacts, GsColorTeal, searchKeywords = "export contacts vcf csv json backup") { it.navigate(BackupSettingsScreenDestination(initialTab = 0)) },
        GlobalSettingsSearchEntry("Restore Backup", "Restore settings, calling cards, notes, contact groups, recordings, contacts, call logs & SMS", "restore_backup", Icons.Default.Restore, GsColorGreen) { it.navigate(BackupSettingsScreenDestination(initialTab = 1)) },
        GlobalSettingsSearchEntry("Restore Contacts", "Backup & Restore: Import contacts from VCF, CSV, or JSON file", "restore_contacts", Icons.Outlined.Contacts, GsColorBlue, searchKeywords = "import contacts vcf csv json restore") { it.navigate(BackupSettingsScreenDestination(initialTab = 1)) },
        GlobalSettingsSearchEntry("Auto Backup", "Schedule automatic local or folder backups and auto-cleanup", "auto_backup", Icons.Outlined.CloudSync, Color(0xFF673AB7)) { it.navigate(AutoBackupSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Auto Backup Folder & Schedule", "Choose backup folder, interval, items to backup, and auto-delete rules", "auto_backup_config", Icons.Outlined.Folder, GsColorTeal) { it.navigate(AutoBackupSettingsScreenDestination) },
        GlobalSettingsSearchEntry("About Ever Dialer", "Version $APP_VERSION · Developer info", "about_app", Icons.Outlined.Info, GsColorBluGrey),

        // ── App Settings screen ──────────────────────────────────────────────────
        GlobalSettingsSearchEntry("Interesting Settings !", "Call features, Volume DND, network switcher, notes", "app_settings", Icons.Outlined.Tune, GsColorTeal) { it.navigate(AppSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Swipe Actions", "Configure left and right swipe gestures for Call Logs, Contacts, Call Recordings, Notes, and Messages", "swipe_actions", Icons.Outlined.SwipeVertical, Color(0xFF673AB7)) { it.navigate(SwipeActionsScreenDestination()) },
        GlobalSettingsSearchEntry("Favourites Swipe Actions", "Configure swipe actions for favourite contacts", "favourites_swipe_actions", Icons.Default.Favorite, Color(0xFFE91E63)) { it.navigate(SwipeActionsScreenDestination()) },
        GlobalSettingsSearchEntry("Call Logs Swipe Actions", "Configure swipe actions for call log items", "call_logs_swipe_actions", Icons.Outlined.History, GsColorGreen) { it.navigate(SwipeActionsScreenDestination()) },
        GlobalSettingsSearchEntry("Contacts Swipe Actions", "Configure left and right swipe actions for contact items", "contacts_swipe_actions", Icons.Outlined.Person, GsColorBlue) { it.navigate(ContactsSettingsScreenDestination(highlightKey = "contacts_swipe_actions")) },
        GlobalSettingsSearchEntry("Call Recordings Swipe Actions", "Configure swipe actions for call recording items", "recordings_swipe_actions", Icons.Outlined.Mic, GsColorAmber) { it.navigate(SwipeActionsScreenDestination()) },
        GlobalSettingsSearchEntry("Notes Swipe Actions", "Configure swipe actions for notes items", "notes_swipe_actions", Icons.Outlined.Notes, GsColorTeal) { it.navigate(SwipeActionsScreenDestination()) },
        GlobalSettingsSearchEntry("SMS / Messages Swipe Actions", "Configure swipe actions for messages items", "sms_swipe_actions", Icons.Outlined.Message, GsColorPurple) { it.navigate(SwipeActionsScreenDestination()) },
        GlobalSettingsSearchEntry("4G/5G Switcher", "Quickly switch network mode per app", "network_switcher", Icons.Outlined.NetworkCell, GsColorBlue) { it.navigate(AppSettingsScreenDestination(highlightKey = "network_switcher")) },
        GlobalSettingsSearchEntry("Open System Additional Settings", "Manage phone accounts in Android system settings", "open_system_additional_settings", Icons.Outlined.Settings, Color(0xFF607D8B)) { it.navigate(AppSettingsScreenDestination(highlightKey = "open_system_additional_settings")) },
        GlobalSettingsSearchEntry("Manage Calling Accounts", "Configure SIM calling accounts and preferences", "manage_calling_accounts", Icons.Outlined.SimCard, GsColorTeal) { it.navigate(CallAccountsScreenDestination()) },
        GlobalSettingsSearchEntry("USSD & Secret Codes", "Carrier codes, network settings, and hardware diagnostics", "ussd_secret_codes", Icons.Outlined.Key, GsColorTeal) { it.navigate(UssdCodesScreenDestination()) },
        GlobalSettingsSearchEntry("Integrate Notes Section", "Show notes alongside call recordings", "integrate_notes", Icons.Outlined.Notes, GsColorGreen) { it.navigate(AppSettingsScreenDestination(highlightKey = "integrate_notes")) },
        GlobalSettingsSearchEntry("Delete Notes With Recording", "Remove the note when its recording is deleted", "delete_notes_with_recording", Icons.Outlined.NoteAlt, GsColorRed) { it.navigate(AppSettingsScreenDestination(highlightKey = "delete_notes_with_recording")) },

        // ── Sim And Call Placement screen ──────────────────────────────────────
        GlobalSettingsSearchEntry("Sim And Call Placement", "Default SIM, SIM colors, confirm calls, contacts", "sim_and_call_placement", Icons.Outlined.SimCard, GsColorGreen) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "sim_and_call_placement")) },
        GlobalSettingsSearchEntry("Voicemail", "Voicemail number, visual voicemail & notifications", "voicemail", Icons.Outlined.Voicemail, GsColorBlue, searchKeywords = "visual voicemail vvm carrier mailbox") { it.navigate(VoicemailSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Voicemail Number", "Voicemail: Configure carrier voicemail access number", "voicemail_number", Icons.Outlined.Voicemail, GsColorBlue) { it.navigate(VoicemailSettingsScreenDestination(highlightKey = "voicemail_number")) },
        GlobalSettingsSearchEntry("Voicemail Ringtone", "Voicemail: Customize voicemail notification sound", "voicemail_ringtone", Icons.Outlined.Notifications, GsColorPurple) { it.navigate(VoicemailSettingsScreenDestination(highlightKey = "voicemail_ringtone")) },
        GlobalSettingsSearchEntry("Voicemail Vibration", "Voicemail: Enable or disable vibration for voicemail notifications", "voicemail_vibration", Icons.Outlined.Vibration, GsColorPurple) { it.navigate(VoicemailSettingsScreenDestination(highlightKey = "voicemail_vibration")) },
        GlobalSettingsSearchEntry("Visual Voicemail Carrier Setup", "Voicemail: Set up OMTP visual voicemail with your carrier", "voicemail_visual_setup", Icons.Outlined.CloudSync, GsColorTeal, searchKeywords = "visual voicemail setup carrier diagnostics") { it.navigate(VoicemailSettingsScreenDestination(highlightKey = "voicemail_visual_setup")) },
        GlobalSettingsSearchEntry("Sound & Vibration", "Ringtones, dialpad tones, call connect & disconnect tones", "sound_vibration_link", Icons.Outlined.VolumeUp, GsColorBlue) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "sound_vibration_link")) },
        GlobalSettingsSearchEntry("Call Connect Tone", "Sound & Vibration: Play a tone or vibration when an outgoing call connects", "call_connect_tone", Icons.Outlined.MusicNote, GsColorTeal, searchKeywords = "connect tone vibration sound call answered") { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "call_connect_tone")) },
        GlobalSettingsSearchEntry("Call Disconnect Tone", "Sound & Vibration: Play a tone or vibration when a call ends", "call_disconnect_tone", Icons.Outlined.MusicNote, GsColorOrange, searchKeywords = "disconnect tone vibration sound call ended hangup") { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "call_disconnect_tone")) },
        GlobalSettingsSearchEntry("Default SIM", "Which SIM is used to place calls", "default_sim", Icons.Outlined.SimCard, GsColorGreen) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "default_sim")) },
        GlobalSettingsSearchEntry("Confirm placing a call", "Ask for confirmation before placing any outgoing call", "confirm_placing_call", Icons.Outlined.CheckCircle, Color(0xFF3F51B5)) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "confirm_placing_call")) },
        GlobalSettingsSearchEntry("Speed Dial", "Configure 3x3 speed dial grid (Keys 1–9) and voicemail", "speed_dial", Icons.Outlined.Speed, GsColorTeal) { it.navigate(SpeedDialScreenDestination) },
        GlobalSettingsSearchEntry("Show SIM buttons", "Show SIM 1 and SIM 2 buttons instead of dial button in dialpad", "show_sim_buttons_in_dialpad", Icons.Outlined.Dialpad, GsColorTeal) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "show_sim_buttons_in_dialpad")) },
        GlobalSettingsSearchEntry("Use SIM based on call logs history on any call", "Automatically select the same SIM from call log history", "use_sim_from_call_log", Icons.Outlined.History, Color(0xFF3F51B5)) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "use_sim_from_call_log")) },
        GlobalSettingsSearchEntry("Customize SIM Colors", "Choose custom colors for SIM 1 and SIM 2", "customize_sim_colors", Icons.Outlined.Palette, GsColorAmber) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "customize_sim_colors")) },
        GlobalSettingsSearchEntry("Contacts to display", "Choose which accounts' contacts are shown", "contacts_to_display", Icons.Outlined.Contacts, GsColorBlue) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "contacts_to_display")) },
        GlobalSettingsSearchEntry("Missed Call Notification", "Notifications: Show missed call notifications through Ever Dialer or System", "missed_call_notification", Icons.AutoMirrored.Filled.CallMissed, GsColorRed, searchKeywords = "notification provider system ever dialer") { it.navigate(NotificationsSettingsScreenDestination(highlightKey = "missed_call_notification")) },
        GlobalSettingsSearchEntry("PC Connect Notification", "Notifications: Show connected to PC notification in notification bar", "pc_sync_notification", Icons.Outlined.Notifications, GsColorBlue) { it.navigate(NotificationsSettingsScreenDestination(highlightKey = "pc_sync_notification")) },
        if (AppFeatures.isCallRecorderAvailable) GlobalSettingsSearchEntry("Post-recording Notification", "Notifications: Show play, share, or delete notification after recording finishes", "post_recording_notification", Icons.Outlined.DoneAll, GsColorOrange) { it.navigate(NotificationsSettingsScreenDestination(highlightKey = "post_recording_notification")) } else null,
        if (AppFeatures.isCallRecorderAvailable) GlobalSettingsSearchEntry("Recording Toast Notifications", "Notifications: Show status toasts for recording actions", "show_recording_toasts", Icons.Outlined.Info, GsColorGreen) { it.navigate(NotificationsSettingsScreenDestination(highlightKey = "show_recording_toasts")) } else null,
        if (AppFeatures.isNetworkSwitchAvailable) GlobalSettingsSearchEntry("Automation Service Notification", "Notifications: Show notification while 4G/5G automation service is running", "automation_notifications", Icons.Outlined.SignalCellularAlt, GsColorTeal) { it.navigate(NotificationsSettingsScreenDestination(highlightKey = "automation_notifications")) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode Status Notification", "Notifications: Ongoing notification with elapsed time and a Turn off button", "ghost_mode_status_notification", Icons.Outlined.Notifications, GsColorOrange) { it.navigate(NotificationsSettingsScreenDestination(highlightKey = "ghost_mode_status_notification")) } else null,
        GlobalSettingsSearchEntry("Ongoing Call Buttons", "Notifications: Select and reorder up to 3 ongoing-call notification buttons (Mute, Speaker, Hang Up, Notes, Hold, Bluetooth, Calculator)", "ongoing_notif_actions", Icons.Outlined.NotificationsActive, GsColorBlue, searchKeywords = "ongoing call notification action buttons reorder mute speaker hangup hang up notes hold bluetooth calculator") { it.navigate(NotificationsSettingsScreenDestination(highlightKey = "notif_buttons")) },
        GlobalSettingsSearchEntry("Default Ongoing Call Speaker", "Choose default speaker route during ongoing calls", "default_speaker_mic", Icons.Outlined.VolumeUp, Color(0xFF3F51B5)) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "default_speaker_mic")) },
        GlobalSettingsSearchEntry("Default Ring Priority", "Choose incoming call ring output when external speakers or headsets are connected", "default_ring_priority", Icons.Outlined.NotificationsActive, GsColorTeal) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "default_ring_priority")) },
        GlobalSettingsSearchEntry("Bluetooth Priority on Answer", "Route answered calls to connected Bluetooth headset regardless of speaker preference", "bluetooth_priority_answer", Icons.Outlined.Bluetooth, GsColorBlue) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "bluetooth_priority_answer")) },

        // ── Call Features & Behavior ─────────────────────────────────────────────
        GlobalSettingsSearchEntry("Device Orientation with Proximity Sensor", "Combine orientation and proximity to prevent false screen-offs during a call", "proximity_orientation_bg", Icons.Outlined.ScreenLockPortrait, GsColorPink) { it.navigate(AppSettingsScreenDestination(highlightKey = "proximity_orientation_bg")) },
        GlobalSettingsSearchEntry("Proximity Sensor on in background", "Turn off screen when phone is near ear during a call", "proximity_sensor_bg", Icons.Outlined.Sensors, GsColorTeal) { it.navigate(AppSettingsScreenDestination(highlightKey = "proximity_sensor_bg")) },
        GlobalSettingsSearchEntry("Pocket Mode Prevention", "Block accidental answer/decline when phone is in pocket", "pocket_mode_prevention", Icons.Outlined.Sensors, GsColorAmber) { it.navigate(AppSettingsScreenDestination(highlightKey = "pocket_mode_prevention")) },
        GlobalSettingsSearchEntry("Raise to Answer", "Answer calls by raising the phone to your ear", "raise_to_answer_link", Icons.Outlined.PhoneCallback, GsColorTeal) { it.navigate(AppSettingsScreenDestination(highlightKey = "raise_to_answer_link")) },
        GlobalSettingsSearchEntry("Floating Ongoing Call", "Draggable floating bubble during calls", "floating_ongoing_call", Icons.Outlined.Sensors, GsColorBlue) { it.navigate(AppSettingsScreenDestination(highlightKey = "floating_ongoing_call")) },
        GlobalSettingsSearchEntry("Direct Call on Tap", "Tap a call log entry to call directly", "direct_call_on_tap", Icons.Outlined.Call, GsColorGreen) { it.navigate(AppSettingsScreenDestination(highlightKey = "direct_call_on_tap")) },
        GlobalSettingsSearchEntry("Auto Speaker", "Switch to loudspeaker when phone is away from ear", "auto_speaker", Icons.Outlined.VolumeUp, GsColorRed) { it.navigate(AppSettingsScreenDestination(highlightKey = "auto_speaker")) },
        GlobalSettingsSearchEntry("Lift to Reduce Volume", "Lower ringtone volume when moving the phone during an incoming call", "lift_to_reduce_volume", Icons.Outlined.VolumeDown, GsColorPurple) { it.navigate(AppSettingsScreenDestination(highlightKey = "lift_to_reduce_volume")) },
        GlobalSettingsSearchEntry("Rain Mode", "Answer/decline calls by shaking your device", "rain_mode_link", Icons.Outlined.WaterDrop, Color(0xFF0288D1)) { it.navigate(RainModeScreenDestination()) },
        GlobalSettingsSearchEntry("Auto Redial", "Automatically redial on rejected/unanswered/busy calls", "auto_redial", Icons.Default.Replay, GsColorBlue) { it.navigate(AppSettingsScreenDestination(highlightKey = "auto_redial")) },
        GlobalSettingsSearchEntry("Missed Call Popup", "Show interactive popup over other apps on missed calls", "missed_call_popup", Icons.AutoMirrored.Filled.CallMissed, GsColorAmber) { it.navigate(AppSettingsScreenDestination(highlightKey = "missed_call_popup")) },
        GlobalSettingsSearchEntry("Always Show Popup After Every Call Ends", "Show popup after every call ends with only custom response", "always_show_after_call_ends", Icons.AutoMirrored.Filled.CallMissed, GsColorAmber) { it.navigate(AppSettingsScreenDestination(highlightKey = "missed_call_popup")) },
        GlobalSettingsSearchEntry("Volume DND", "Toggle Do Not Disturb using volume button combination", "volume_dnd", Icons.Outlined.VolumeUp, GsColorPurple) { it.navigate(VolumeDndScreenDestination(highlightKey = "volume_dnd")) },

        // ── Rain Mode screen ─────────────────────────────────────────────────────
        GlobalSettingsSearchEntry("Enable Rain Mode", "Answer or decline calls by shaking device", "enable_rain_mode", Icons.Outlined.WaterDrop, Color(0xFF0288D1)) { it.navigate(RainModeScreenDestination(highlightKey = "enable_rain_mode")) },
        GlobalSettingsSearchEntry("Rain Mode Shake Sensitivity", "Adjust shake intensity threshold for Rain Mode", "rain_mode_intensity", Icons.Outlined.Tune, Color(0xFF0288D1)) { it.navigate(RainModeScreenDestination()) },
        GlobalSettingsSearchEntry("Rain Mode Incoming Call Action", "Rain Mode: Choose whether shake answers or declines incoming calls", "rain_mode_action", Icons.Outlined.Call, GsColorGreen) { it.navigate(RainModeScreenDestination(highlightKey = "rain_mode_action")) },
        GlobalSettingsSearchEntry("Rain Mode Shake to End Active Call", "Rain Mode: Shake your device while in an active call to hang up", "rain_mode_end_active", Icons.Outlined.PhonePaused, GsColorOrange) { it.navigate(RainModeScreenDestination(highlightKey = "rain_mode_end_active")) },
        GlobalSettingsSearchEntry("Rain Mode Vibration Feedback", "Vibrate when call is answered or declined via shake gesture", "rain_mode_vibrate", Icons.Outlined.Vibration, GsColorPurple) { it.navigate(RainModeScreenDestination(highlightKey = "rain_mode_vibrate")) },

        // ── Raise to Answer screen ───────────────────────────────────────────────
        GlobalSettingsSearchEntry("Enable Raise to Answer", "Answer calls by raising the phone to your ear", "enable_raise_to_answer", Icons.Outlined.Vibration, GsColorTeal) { it.navigate(RaiseToAnswerScreenDestination(highlightKey = "enable_raise_to_answer")) },
        GlobalSettingsSearchEntry("Answer at Any Angle", "Raise to Answer sensitivity", "answer_any_angle", Icons.Outlined.Vibration, GsColorTeal) { it.navigate(RaiseToAnswerScreenDestination(highlightKey = "answer_any_angle")) },
        GlobalSettingsSearchEntry("Decline by Flipping", "Flip the phone face down to decline a call", "decline_by_flipping", Icons.Outlined.Vibration, GsColorRed) { it.navigate(RaiseToAnswerScreenDestination(highlightKey = "decline_by_flipping")) },
        GlobalSettingsSearchEntry("Raise to Answer Beep Feedback", "Play a beep when raise/flip is detected", "raise_beep_feedback", Icons.Outlined.Vibration, GsColorAmber) { it.navigate(RaiseToAnswerScreenDestination(highlightKey = "raise_beep_feedback")) },
        GlobalSettingsSearchEntry("Raise to Answer Vibrate Feedback", "Vibrate when raise/flip is detected", "raise_vibrate_feedback", Icons.Outlined.Vibration, GsColorPurple) { it.navigate(RaiseToAnswerScreenDestination(highlightKey = "raise_vibrate_feedback")) },

        // ── Ever Call Recorder Settings ──────────────────────────────────────────
        GlobalSettingsSearchEntry("Call Recording Master Switch", "Enable or disable all background call recording", "call_recording_master", Icons.Default.FiberManualRecord, Color(0xFFE53935)) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },
        GlobalSettingsSearchEntry("Auto Record Incoming Calls", "Automatically record incoming calls from all or specific contacts", "auto_record_incoming", Icons.Outlined.CallReceived, GsColorGreen) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },
        GlobalSettingsSearchEntry("Auto Record Outgoing Calls", "Automatically record outgoing calls to all or specific contacts", "auto_record_outgoing", Icons.Outlined.CallMade, GsColorBlue) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },
        GlobalSettingsSearchEntry("Recording Storage Location", "Choose custom folder or app-private storage for recordings", "recording_storage", Icons.Outlined.Folder, GsColorAmber) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },
        GlobalSettingsSearchEntry("Recording Audio Source", "Microphone, media projection, or internal call stream", "recording_audio_source", Icons.Outlined.Mic, GsColorTeal) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },
        GlobalSettingsSearchEntry("Recording Audio Codec", "Audio recording format (AAC, Opus, etc.)", "recording_audio_codec", Icons.Outlined.GraphicEq, GsColorPurple) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },
        GlobalSettingsSearchEntry("Recording Sample Rate", "Audio quality sample rate (e.g. 48kHz, 44.1kHz)", "recording_sample_rate", Icons.Outlined.Equalizer, GsColorIndigo) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },
        GlobalSettingsSearchEntry("Auto Delete Old Recordings", "Clean up call recordings older than 7/30/90 days", "auto_delete_recordings", Icons.Outlined.DeleteSweep, GsColorRed) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },
        GlobalSettingsSearchEntry("Recording Notifications", "Notifications: Show persistent notification while recording calls", "recording_notifications", Icons.Outlined.Notifications, GsColorAmber) { it.navigate(NotificationsSettingsScreenDestination(highlightKey = "recording_notifications")) },
        GlobalSettingsSearchEntry("Post-Recording File Actions", "Quick play, share, or delete notification after call ends", "post_recording_actions", Icons.Outlined.DoneAll, GsColorGreen) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },
        GlobalSettingsSearchEntry("Call Recording App Lock", "Require PIN or biometric authentication for recordings", "recording_app_lock", Icons.Default.Fingerprint, Color(0xFF6750A4)) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },
        GlobalSettingsSearchEntry("Separate Audio Channels", "Record caller and receiver on left and right channels", "separate_channels", Icons.Outlined.Headphones, GsColorCyan) { it.navigate(RecordingsScreenDestination(openedFromSettings = true)) },

        // ── 4G/5G Network Switch Settings ─────────────────────────────────────────
        GlobalSettingsSearchEntry("4G/5G Network Switcher", "Force LTE/NR network mode or per-app automation", "network_switcher_app", Icons.Outlined.NetworkCell, GsColorBlue) { it.navigate(AppSettingsScreenDestination(highlightKey = "network_switcher")) },
        GlobalSettingsSearchEntry("Per-App Network Mode Automation", "Automatically switch network mode per application", "network_automation", Icons.Outlined.AutoMode, GsColorIndigo) { it.navigate(AppSettingsScreenDestination(highlightKey = "network_switcher")) },
        GlobalSettingsSearchEntry("Preferred Network Mode", "Select 5G NR, 4G LTE, 3G, or 2G network modes", "preferred_network_mode", Icons.Outlined.SignalCellularAlt, GsColorTeal) { it.navigate(AppSettingsScreenDestination(highlightKey = "network_switcher")) },
        GlobalSettingsSearchEntry("Network Switcher Shizuku Mode", "Switch network modes without root using Shizuku", "network_shizuku", Icons.Outlined.Security, GsColorGreen) { it.navigate(AppSettingsScreenDestination(highlightKey = "network_switcher")) },
        GlobalSettingsSearchEntry("Network Switcher Root Mode", "Direct shell network mode execution with root access", "network_root", Icons.Outlined.AdminPanelSettings, GsColorRed) { it.navigate(AppSettingsScreenDestination(highlightKey = "network_switcher")) },
        GlobalSettingsSearchEntry("Network Switch Quick Settings Tile", "Toggle 4G/5G directly from Android notification shade", "network_tile", Icons.Outlined.ViewStream, GsColorAmber) { it.navigate(AppSettingsScreenDestination(highlightKey = "network_switcher")) },
        GlobalSettingsSearchEntry("Network Switch Floating Hint", "Show on-screen network mode floating indicator", "network_floating_hint", Icons.Outlined.PictureInPicture, GsColorCyan) { it.navigate(AppSettingsScreenDestination(highlightKey = "network_switcher")) },

        // ── Ghost Mode ────────────────────────────────────────────────────────────
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode", "Become unreachable for cellular calls while mobile data keeps working", "ghost_mode", Icons.Outlined.VisibilityOff, GsColorPurple) { it.navigate(GhostModeScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode Settings", "Notifications, alarms, battery, automation & Shizuku auto-start", "ghost_mode_settings", Icons.Outlined.Settings, GsColorPurple) { it.navigate(GhostModeSettingsScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode Main Screen Button", "Show Ghost Mode shortcut button on main screen and configure long-press action", "ghost_mode_main_button", Icons.Outlined.VisibilityOff, GsColorPurple, searchKeywords = "ghost mode shortcut button main screen long press presets schedule sims") { it.navigate(GhostModeSettingsScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode Tab", "Show Ghost Mode tab between Recordings and Search in main screen Tab Sections", "tab_show_ghost_mode", Icons.Outlined.Tab, GsColorPurple, searchKeywords = "ghost mode tab section main screen") { it.navigate(InterfaceScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode — Status Notification", "Ongoing notification with elapsed time and Turn off button", "ghost_mode_notification", Icons.Outlined.Notifications, GsColorRed) { it.navigate(GhostModeSettingsScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode — Automation Apps", "Let Tasker, Automate, MacroDroid or adb toggle Ghost Mode", "ghost_mode_automation", Icons.Outlined.AutoMode, GsColorPurple) { it.navigate(GhostModeSettingsScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode — Auto-Start Shizuku", "Configure Shizuku auth token for automatic startup", "ghost_mode_shizuku_autostart", Icons.Outlined.Key, GsColorAmber) { it.navigate(GhostModeSettingsScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode Presets", "Universal, Pixel, Samsung, Xiaomi, OnePlus, vivo & custom presets", "ghost_mode_presets", Icons.Outlined.Layers, GsColorTeal) { it.navigate(GhostModePresetsScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode Schedules", "Automatic time windows and auto turn-off timer", "ghost_mode_schedules", Icons.Outlined.Schedule, GsColorBlue) { it.navigate(GhostModeSchedulesScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode Diagnostics", "Per-SIM IMS and mobile data diagnostics", "ghost_mode_diagnostics", Icons.Outlined.Troubleshoot, GsColorOrange) { it.navigate(GhostModeDiagnosticsScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode Command Log", "Sanitized shell command log", "ghost_mode_log", Icons.Outlined.Terminal, GsColorIndigo) { it.navigate(GhostModeLogScreenDestination()) } else null,
        if (AppFeatures.isGhostModeAvailable) GlobalSettingsSearchEntry("Ghost Mode Statistics", "Session history and daily Ghost Mode usage", "ghost_mode_stats", Icons.Outlined.BarChart, GsColorGreen) { it.navigate(GhostModeStatsScreenDestination()) } else null,

        // ── Sound & Vibration screen ─────────────────────────────────────────────
        GlobalSettingsSearchEntry("DTMF Tone", "Play tones when dialing digits", "dtmf_tone", Icons.Outlined.VolumeUp, GsColorBlue) { it.navigate(SoundVibrationScreenDestination(highlightKey = "dtmf_tone")) },
        GlobalSettingsSearchEntry("Dial Pad Tone", "Choose the dialpad key tone", "dialpad_tone", Icons.Outlined.VolumeUp, GsColorTeal) { it.navigate(SoundVibrationScreenDestination(highlightKey = "dialpad_tone")) },
        GlobalSettingsSearchEntry("Ringtone Settings", "Choose your incoming call ringtone", "ringtone_settings", Icons.Outlined.VolumeUp, GsColorAmber) { it.navigate(SoundVibrationScreenDestination(highlightKey = "ringtone_settings")) },
        GlobalSettingsSearchEntry("Do Not Disturb", "Manage Do Not Disturb access", "dnd_settings", Icons.Outlined.VolumeUp, GsColorIndigo) { it.navigate(SoundVibrationScreenDestination(highlightKey = "dnd_settings")) },

        // ── Authentication (Biometric) screen ────────────────────────────────────
        GlobalSettingsSearchEntry("Authentication Method", "System biometrics, PIN, password, or pattern", "auth_method", Icons.Default.Fingerprint, Color(0xFF6750A4)) { it.navigate(BiometricScreenDestination(highlightKey = "auth_method_system")) },
        GlobalSettingsSearchEntry("System Biometrics", "Authentication: Use device fingerprint or face unlock", "auth_method_system", Icons.Default.Fingerprint, Color(0xFF6750A4)) { it.navigate(BiometricScreenDestination(highlightKey = "auth_method_system")) },
        GlobalSettingsSearchEntry("PIN Lock", "Authentication: Lock app and calls with a numeric PIN", "auth_method_pin", Icons.Outlined.Pin, GsColorBlue) { it.navigate(BiometricScreenDestination(highlightKey = "auth_method_pin")) },
        GlobalSettingsSearchEntry("Password Lock", "Authentication: Lock app and calls with a custom password", "auth_method_password", Icons.Outlined.Password, GsColorGreen) { it.navigate(BiometricScreenDestination(highlightKey = "auth_method_password")) },
        GlobalSettingsSearchEntry("Pattern Lock", "Authentication: Draw a 3x3 unlock pattern", "auth_method_pattern", Icons.Default.Pattern, GsColorOrange) { it.navigate(BiometricScreenDestination(highlightKey = "auth_method_pattern")) },
        GlobalSettingsSearchEntry("PIN pad scramble", "Authentication: Randomize digit positions on the PIN unlock screen", "pin_pad_scramble", Icons.Default.Shuffle, GsColorBlue) { it.navigate(BiometricScreenDestination()) },
        GlobalSettingsSearchEntry("Visible Pattern", "Authentication: Make pattern line visible when drawing", "biometrics_visible_pattern", Icons.Default.Visibility, GsColorOrange) { it.navigate(BiometricScreenDestination()) },
        GlobalSettingsSearchEntry("Verify without clicking enter", "Automatically verify PIN or password without pressing enter", "auth_auto_verify", Icons.Default.CheckCircle, GsColorGreen) { it.navigate(BiometricScreenDestination(highlightKey = "auth_auto_verify")) },
        GlobalSettingsSearchEntry("Lock App on Open", "Require authentication whenever the app opens", "lock_app_open", Icons.Default.Fingerprint, GsColorRed) { it.navigate(BiometricScreenDestination(highlightKey = "lock_app_open")) },
        GlobalSettingsSearchEntry("Lock incoming call actions", "Require authentication to answer or reject incoming calls", "lock_call_actions", Icons.Default.Fingerprint, GsColorTeal, searchKeywords = "lock call actions incoming") { it.navigate(BiometricScreenDestination(highlightKey = "lock_call_actions")) },
        GlobalSettingsSearchEntry("Lock USSD code trigger", "Require authentication before triggering USSD or secret codes", "lock_ussd_trigger", Icons.Default.Dialpad, GsColorOrange, searchKeywords = "ussd secret code lock protection scope") { it.navigate(BiometricScreenDestination(highlightKey = "lock_ussd_trigger")) },
        GlobalSettingsSearchEntry("Lock outgoing call actions", "Require authentication before placing an outgoing call", "lock_outgoing_call_actions", Icons.Default.PhoneForwarded, GsColorTeal) { it.navigate(BiometricScreenDestination()) },
        GlobalSettingsSearchEntry("Stranger Mode", "Authentication: Alternate unlock for a clean guest mode", "stranger_mode", Icons.Default.VisibilityOff, GsColorTeal) { it.navigate(StrangerModeScreenDestination) },
        GlobalSettingsSearchEntry("Stranger Mode — Add Fake Contact", "Stranger Mode: Create local-only contacts visible only in Stranger Mode", "stranger_fake_contacts", Icons.Default.PersonAddAlt1, GsColorTeal, searchKeywords = "stranger fake contact decoy") { it.navigate(StrangerModeScreenDestination) },
        GlobalSettingsSearchEntry("Stranger Mode — Fake Call Logs", "Stranger Mode: Show decoy call history only in Stranger Mode", "stranger_fake_call_logs", Icons.AutoMirrored.Filled.PhoneCallback, GsColorGreen, searchKeywords = "stranger fake call logs decoy") { it.navigate(StrangerModeScreenDestination) },
        GlobalSettingsSearchEntry("Stranger Mode — Fake SMS with Chats", "Stranger Mode: Show decoy SMS threads and chats only in Stranger Mode", "stranger_fake_sms_chats", Icons.Default.Forum, GsColorBlue, searchKeywords = "stranger fake sms chats decoy messages") { it.navigate(StrangerModeScreenDestination) },
        GlobalSettingsSearchEntry("Stranger Mode — Hide Recorder & Settings Icon", "Stranger Mode: Hide Recorder tab and Settings icon during Stranger Mode", "stranger_hide_recorder_settings", Icons.Default.Tune, GsColorPurple, searchKeywords = "stranger hide recorder settings icon") { it.navigate(StrangerModeScreenDestination) },
        GlobalSettingsSearchEntry("Stranger Mode — See Stranger Logs", "Stranger Mode: View calls dialed, contacts saved, SMS sent, notes & fake-deleted items", "stranger_logs", Icons.Default.ReceiptLong, GsColorBlue, searchKeywords = "stranger logs audit activity") { it.navigate(StrangerModeScreenDestination) },

        // ── Interface screen ──────────────────────────────────────────────────────
        GlobalSettingsSearchEntry("Color Mode & AMOLED Mode", "Choose System, Light, or Dark mode and pure black/white AMOLED surfaces", "color_mode", Icons.Outlined.Palette, GsColorIndigo) { it.navigate(InterfaceScreenDestination()) },
        GlobalSettingsSearchEntry("Dynamic Colors", "Match app colors to your wallpaper (Material You)", "dynamic_colors", Icons.Outlined.Palette, GsColorPurple) { it.navigate(InterfaceScreenDestination(highlightKey = "dynamic_colors")) },
        GlobalSettingsSearchEntry("Saturated Colors", "Apply rich saturated colors behind containers", "saturated_colors", Icons.Outlined.Palette, GsColorAmber) { it.navigate(InterfaceScreenDestination(highlightKey = "saturated_colors")) },
        GlobalSettingsSearchEntry("App Roundness", "Adjust corner roundness across cards, buttons, and dialogs", "app_roundness", Icons.Outlined.Tune, GsColorTeal) { it.navigate(InterfaceScreenDestination()) },
        GlobalSettingsSearchEntry("Show Back button and settings heading at bottom", "Move header pill to bottom center and align Left or Right", "settings_header_at_bottom", Icons.Outlined.VerticalAlignBottom, GsColorTeal) { it.navigate(InterfaceScreenDestination(highlightKey = "settings_header_at_bottom")) },
        GlobalSettingsSearchEntry("Text Animation", "Character typing, deletion particles & cursor effects", "text_animation_link", Icons.Outlined.TextFields, GsColorPink) { it.navigate(TextAnimationScreenDestination()) },
        GlobalSettingsSearchEntry("Enable Text Animation", "Master toggle for typing, deletion particles & cursor effects", "text_anim_enabled", Icons.Outlined.TextFields, GsColorPink) { it.navigate(TextAnimationScreenDestination(highlightKey = "text_anim_enabled")) },
        GlobalSettingsSearchEntry("Text Animation — Speed & Curve", "Typing speed (Fast, Normal, Smooth, Slow) and easing curve", "text_anim_speed", Icons.Outlined.TextFields, GsColorBlue, searchKeywords = "blur slide grow rotate curves") { it.navigate(TextAnimationScreenDestination(highlightKey = "text_anim_speed")) },
        GlobalSettingsSearchEntry("Text Animation — Appearance Effects", "From blur, slide from above, grow from a point, and rotate in", "text_anim_from_blur", Icons.Outlined.TextFields, GsColorBlue, searchKeywords = "from blur slide from above grow from point rotate in") { it.navigate(TextAnimationScreenDestination(highlightKey = "text_anim_from_blur")) },
        GlobalSettingsSearchEntry("Text Animation — Deletion & Scatter", "Fade out, dust, snowflakes, sakura petals, letters & burst into send button", "text_anim_scatter", Icons.Outlined.TextFields, GsColorAmber, searchKeywords = "fade out scatter into particle amount burst send") { it.navigate(TextAnimationScreenDestination(highlightKey = "text_anim_scatter_into")) },
        GlobalSettingsSearchEntry("Text Animation — Liquid Cursor & Selection", "Smooth cursor, speed, shape, rainbow color, soft blinking, liquid selection & trail", "text_anim_liquid_cursor", Icons.Outlined.TextFields, GsColorPurple, searchKeywords = "smooth cursor cursor speed cursor shape cursor color soft blinking liquid selection cursor trail") { it.navigate(TextAnimationScreenDestination(highlightKey = "text_anim_liquid_cursor")) },
        GlobalSettingsSearchEntry("Text Animation — Haptic Feedback", "Vibrate subtly while typing or deleting characters", "text_anim_haptic_feedback", Icons.Outlined.Vibration, GsColorTeal) { it.navigate(TextAnimationScreenDestination(highlightKey = "text_anim_haptic_feedback")) },
        GlobalSettingsSearchEntry("I use Ever Dialer btw", "Alternate search bar placeholder text every 2.5 seconds", "i_use_ever_dialer_btw", Icons.Outlined.AutoAwesome, GsColorPurple) { it.navigate(InterfaceScreenDestination(highlightKey = "i_use_ever_dialer_btw")) },
        GlobalSettingsSearchEntry("Liquid and Blur effects", "Customize liquid glass and blur visual effects across the app", "liquid_glass_elements_link", Icons.Outlined.WaterDrop, GsColorBlue) { it.navigate(LiquidGlassElementsScreenDestination(initialTab = 0)) },
        GlobalSettingsSearchEntry("Material Liquid You Glass", "Liquid glass visual effects for nav bar, buttons, menus & top bar", "liquid_glass_toggle", Icons.Outlined.WaterDrop, GsColorBlue) { it.navigate(LiquidGlassElementsScreenDestination(initialTab = 0)) },
        GlobalSettingsSearchEntry("Elements to have liquid glass effect", "Choose where liquid glass effects apply", "liquid_glass_elements", Icons.Outlined.Palette, GsColorBlue) { it.navigate(LiquidGlassElementsScreenDestination(initialTab = 0)) },
        GlobalSettingsSearchEntry("Material Blur Effects", "Blur effects across nav bar, buttons, menus & top bar", "blur_effects_toggle", Icons.Outlined.BlurOn, GsColorIndigo) { it.navigate(LiquidGlassElementsScreenDestination(initialTab = 1)) },
        GlobalSettingsSearchEntry("Elements to have blur effect", "Choose where blur effects apply", "blur_effects_elements", Icons.Outlined.BlurOn, GsColorIndigo) { it.navigate(LiquidGlassElementsScreenDestination(initialTab = 1)) },
        GlobalSettingsSearchEntry("Dropdown Menu & Top Heading Pill (Liquid Glass & Blur)", "Customize glass and blur effects for dropdown menus, dialpad buttons, and top bar", "lg_blur_menus_bars", Icons.Outlined.Tune, GsColorPurple, searchKeywords = "dropdown menu dialpad number button top heading pill all elements") { it.navigate(LiquidGlassElementsScreenDestination(initialTab = 0)) },
        GlobalSettingsSearchEntry("Action Buttons (Liquid Glass & Blur)", "Customize Contacts, Recents & New SMS floating buttons glass/blur", "lg_blur_action_buttons", Icons.Outlined.Tune, GsColorTeal) { it.navigate(LiquidGlassElementsScreenDestination(initialTab = 0)) },

        // ── Call UI ──────────────────────────────────────────────────────────────
        GlobalSettingsSearchEntry("Call UI", "Incoming Call UI and Ongoing Call UI", "call_ui_section", Icons.Outlined.Call, GsColorGreen) { it.navigate(InterfaceScreenDestination(highlightKey = "incoming_call_ui_link")) },
        GlobalSettingsSearchEntry("Incoming Call UI", "Call UI: Customize the incoming call screen appearance", "incoming_call_ui_link", Icons.Outlined.CallReceived, GsColorGreen) { it.navigate(IncomingCallUIScreenDestination()) },
        GlobalSettingsSearchEntry("Ongoing Call UI", "Call UI: Customize the in-call screen layout and controls", "caller_ui_link", Icons.Outlined.Person, GsColorBlue) { it.navigate(CallerUIScreenDestination()) },
        GlobalSettingsSearchEntry("Action Buttons", "Ongoing Call UI: Customize ongoing call button layout, order, freeform, pagination, calculator & sizing", "action_buttons", Icons.Default.Widgets, Color(0xFF673AB7), searchKeywords = "freeform show names element size hangup width calculator pagination") { it.navigate(ActionButtonsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Ongoing Call Calculator", "Action Buttons: Minimal in-call calculator that auto-saves calculations to contact Notes", "ongoing_calculator_btn", Icons.Outlined.Calculate, GsColorTeal, searchKeywords = "calculator ongoing call notes history") { it.navigate(ActionButtonsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Calls Section Elements", "Call Logs: Toggle and drag to reorder Today, Missed, Incoming, Outgoing, Call Time, Contacts, Groups cards", "calls_section_elements", Icons.Default.Dashboard, GsColorOrange) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "calls_section_elements")) },

        // ── UI Elements ──────────────────────────────────────────────────────────
        GlobalSettingsSearchEntry("UI Elements", "Backgrounds, Call Logs, Contacts, Dialpad, Contact info, Favourites, Navigation, Context Menu and Contact Info Elements", "ui_elements_section", Icons.Outlined.Widgets, GsColorPurple) { it.navigate(InterfaceScreenDestination(highlightKey = "backgrounds_settings_link")) },
        GlobalSettingsSearchEntry("Main Screen", "Appearance: Call Logs, Dialpad, Contacts, Contact info, Favourites, Notes, Navigation, and Context Menu Elements", "main_screen_settings_link", Icons.Outlined.Dashboard, GsColorIndigo) { it.navigate(MainScreenSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Backgrounds", "Custom wallpapers, headers & backgrounds for calls, contact info, dialpad, and SMS", "backgrounds_settings_link", Icons.Outlined.Wallpaper, GsColorPurple) { it.navigate(BackgroundsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Backgrounds — Incoming Call Background & PFP", "Backgrounds: Customize incoming call screen background and avatar photo", "bg_incoming_call", Icons.Outlined.PhoneCallback, GsColorPurple) { it.navigate(BackgroundsSettingsScreenDestination(highlightKey = "bg_incoming_call")) },
        GlobalSettingsSearchEntry("Backgrounds — Ongoing Call Background & PFP", "Backgrounds: Customize ongoing call screen background and avatar photo", "bg_ongoing_call", Icons.Outlined.PhoneInTalk, GsColorBlue) { it.navigate(BackgroundsSettingsScreenDestination(highlightKey = "bg_ongoing_call")) },
        GlobalSettingsSearchEntry("Backgrounds — Custom Header (Contact Info)", "Backgrounds: Customize contact info header banner behind PFP", "bg_contact_header", Icons.Outlined.Panorama, GsColorTeal) { it.navigate(BackgroundsSettingsScreenDestination(highlightKey = "bg_contact_header")) },
        GlobalSettingsSearchEntry("Backgrounds — Custom Background (Contact Info)", "Backgrounds: Customize entire Contact Info screen background", "bg_contact_info", Icons.Outlined.Wallpaper, GsColorPink) { it.navigate(BackgroundsSettingsScreenDestination(highlightKey = "bg_contact_info")) },
        GlobalSettingsSearchEntry("Backgrounds — Customise Dialpad", "Backgrounds: Set dialpad background, button styles & layout", "bg_dialpad_customise", Icons.Outlined.Dialpad, GsColorGreen) { it.navigate(BackgroundsSettingsScreenDestination(highlightKey = "bg_dialpad_customise")) },
        GlobalSettingsSearchEntry("Backgrounds — Chat Customisation", "Backgrounds: SMS chat wallpaper, bubble colors & text animation", "bg_sms_chat_customisation", Icons.Outlined.Chat, GsColorTeal) { it.navigate(BackgroundsSettingsScreenDestination(highlightKey = "bg_sms_chat_customisation")) },
        GlobalSettingsSearchEntry("Call Logs Settings", "UI Elements: Customize call log grouping, SIM icons, call counts, formatting and auto-deletion", "call_logs_settings_link", Icons.Outlined.Call, GsColorGreen) { it.navigate(CallLogsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Contacts Settings", "Main Screen: Customize contacts display, sorting, avatars and PFP shape", "contacts_settings_link", Icons.Outlined.Person, GsColorBlue) { it.navigate(ContactsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Open Contacts as separate app", "Contacts: Launch Contacts in a standalone window with its own Recents card, no bottom bar & Contacts-only search", "contacts_separate_app", Icons.AutoMirrored.Outlined.OpenInNew, GsColorIndigo, searchKeywords = "multiple activities tasks recents entries app drawer bottom bar search filter") { it.navigate(ContactsSettingsScreenDestination(highlightKey = "contacts_separate_app")) },
        GlobalSettingsSearchEntry("Show alphabet scrolling menu", "Contacts: Show A–Z quick scroll bar on the side of the contacts list", "show_alphabet_scrolling_menu", Icons.Outlined.SortByAlpha, GsColorTeal) { it.navigate(ContactsSettingsScreenDestination(highlightKey = "show_alphabet_scrolling_menu")) },
        GlobalSettingsSearchEntry("Dialpad Settings", "UI Elements: Customize dialpad memory, search list call logs, and startup behavior", "dialpad_settings_link", Icons.Outlined.Dialpad, GsColorBlue) { it.navigate(DialpadSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Circle buttons", "Dialpad: Use circular buttons on the dialpad", "circle_buttons", Icons.Outlined.Lens, GsColorPurple) { it.navigate(DialpadSettingsScreenDestination(highlightKey = "circle_buttons")) },
        GlobalSettingsSearchEntry("Customise Dialpad", "Dialpad: Customize dialpad height, spacing, button size, style & background", "customise_dialpad", Icons.Outlined.Dialpad, GsColorPurple) { it.navigate(DialpadCustomisationScreenDestination) },
        GlobalSettingsSearchEntry("Alphabets Below Numbers", "Dialpad: Show alphabet letters (ABC, DEF...) below dialpad numbers", "alphabets_below_numbers", Icons.Outlined.SortByAlpha, GsColorTeal) { it.navigate(DialpadCustomisationScreenDestination) },
        GlobalSettingsSearchEntry("Dialpad Button Shapes & Size", "Dialpad: Customize button shapes, rotation & letter size", "dialpad_button_shapes", Icons.Outlined.Category, GsColorPurple, searchKeywords = "button shapes and size") { it.navigate(DialpadButtonShapesScreenDestination) },
        GlobalSettingsSearchEntry("Contact info Settings", "Main Screen: Customize contact info display and duplicate numbers", "contact_info_settings_link", Icons.Outlined.Person, GsColorPurple) { it.navigate(ContactInfoSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Favourites Settings", "Main Screen: Customize favourites layout and view mode", "favourites_settings_link", Icons.Outlined.Star, Color(0xFFE91E63)) { it.navigate(FavouritesSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Notes Settings", "Main Screen: Customize notes swipe actions and behavior", "notes_settings_link", Icons.Outlined.Notes, GsColorTeal) { it.navigate(NotesSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Apply PFP Shape to All Screens", "Pfp Shapes: Set the same avatar shape and rotation across all screens at once", "apply_all_pfp_shapes", Icons.Outlined.AutoAwesome, GsColorIndigo) { it.navigate(PfpShapesSettingsScreenDestination(highlightKey = "apply_all_pfp_shapes")) },
        GlobalSettingsSearchEntry("Call Logs PFP Shape", "Call Logs: Choose avatar shape, 360° rotation animation & multiple shapes", "call_logs_pfp_shape", Icons.Outlined.AccountCircle, GsColorGreen) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "call_logs_pfp_shape")) },
        GlobalSettingsSearchEntry("Contacts PFP Shape", "Contacts: Choose avatar shape, 360° rotation animation & multiple shapes", "contacts_pfp_shape", Icons.Outlined.AccountCircle, GsColorBlue) { it.navigate(ContactsSettingsScreenDestination(highlightKey = "contacts_pfp_shape")) },
        GlobalSettingsSearchEntry("Dialpad PFP Shape", "Call Logs & Dialpad: Shared avatar shape, 360° rotation animation & multiple shapes", "dialpad_pfp_shape", Icons.Outlined.AccountCircle, GsColorTeal) { it.navigate(DialpadSettingsScreenDestination(highlightKey = "dialpad_pfp_shape")) },
        GlobalSettingsSearchEntry("Favourites PFP Shape", "Favourites: Choose avatar shape, 360° rotation animation & multiple shapes", "favorites_pfp_shape", Icons.Outlined.AccountCircle, Color(0xFFE91E63)) { it.navigate(FavouritesSettingsScreenDestination(highlightKey = "favorites_pfp_shape")) },
        GlobalSettingsSearchEntry("Contact Info PFP Shape", "Contact Info: Choose avatar shape, 360° rotation animation & multiple shapes", "contact_info_pfp_shape", Icons.Outlined.AccountCircle, Color(0xFF673AB7)) { it.navigate(ContactInfoSettingsScreenDestination(highlightKey = "contact_info_pfp_shape")) },
        GlobalSettingsSearchEntry("Contact Info PFP Size", "Contact Info: Adjust profile picture size slider", "contact_info_pfp_size", Icons.Default.PhotoSizeSelectLarge, Color(0xFF009688)) { it.navigate(ContactInfoSettingsScreenDestination(highlightKey = "contact_info_pfp_size")) },
        GlobalSettingsSearchEntry("SMS PFP Shape", "SMS: Choose avatar shape, 360° rotation animation & multiple shapes", "sms_pfp_shape", Icons.Outlined.AccountCircle, GsColorPurple) { it.navigate(SmsAppearanceSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Ongoing Call PFP Shape", "Ongoing Call: Choose avatar shape, 360° rotation animation & multiple shapes", "ongoing_pfp_shape", Icons.Outlined.AccountCircle, GsColorBlue) { it.navigate(CallerUIScreenDestination(highlightKey = "ongoing_pfp_shape")) },
        GlobalSettingsSearchEntry("Incoming Call PFP Shape", "Incoming Call: Choose avatar shape, 360° rotation animation & multiple shapes", "incoming_pfp_shape", Icons.Outlined.AccountCircle, GsColorGreen) { it.navigate(IncomingCallUIScreenDestination(highlightKey = "incoming_pfp_shape")) },
        GlobalSettingsSearchEntry("Animate Shape Rotation", "PFP Shape: Smooth 360° rotating mask while contact photo stays upright", "animate_shape_rotation", Icons.Default.Autorenew, GsColorPurple) { it.navigate(PfpShapesSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Choose Multiple Shapes", "PFP Shape: Select multiple designs to randomize avatar shape per contact", "choose_multiple_shapes", Icons.Default.Category, GsColorAmber) { it.navigate(PfpShapesSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Pfp Shapes", "UI Elements: Customize avatar and profile picture shapes across all screens", "pfp_shapes_settings_link", Icons.Outlined.AccountCircle, GsColorPurple) { it.navigate(PfpShapesSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Navigation Settings", "Main Screen: Customize tab sections, default tab, slide to open, and bottom bar", "navigation_settings_link", Icons.Default.ViewWeek, GsColorIndigo) { it.navigate(NavigationSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Default Tab Section", "Navigation: Choose which tab opens when the app starts", "default_tab_section", Icons.Default.Tab, GsColorIndigo) { it.navigate(NavigationSettingsScreenDestination(highlightKey = "default_tab_section")) },
        GlobalSettingsSearchEntry("Slide to Open", "Navigation: Drag pill across tabs to switch on release", "slide_to_open", Icons.Outlined.Swipe, GsColorTeal) { it.navigate(NavigationSettingsScreenDestination(highlightKey = "slide_to_open")) },
        GlobalSettingsSearchEntry("Context Menu Elements", "Main Screen: Customize Favourites, Call Logs, Contacts, and SMS context menus", "context_menu_elements", Icons.Default.MoreVert, GsColorTeal) { it.navigate(MainScreenSettingsScreenDestination(highlightKey = "context_menu_elements")) },
        GlobalSettingsSearchEntry("Show Search Bar", "Main Screen: Show or hide the search bar at the top of the main screens", "show_main_search_bar", Icons.Default.Search, GsColorBlue, searchKeywords = "search bar hide main screen") { it.navigate(MainScreenSettingsScreenDestination(highlightKey = "show_main_search_bar")) },
        GlobalSettingsSearchEntry("Contact Info Elements", "UI Elements: Toggle and drag to reorder elements in contact details", "contact_info_elements", Icons.Default.Contacts, GsColorAmber) { it.navigate(ContactInfoSettingsScreenDestination(highlightKey = "contact_info_elements")) },
        GlobalSettingsSearchEntry("Tab Sections", "UI Elements: Choose which bottom tabs (Favourites, Calls, Contacts, SMS, Search, Recordings, Notes) are visible", "tab_sections", Icons.Outlined.Palette, GsColorAmber, searchKeywords = "bottom bar search tab recordings notes") { it.navigate(NavigationSettingsScreenDestination(highlightKey = "tab_sections")) },
        GlobalSettingsSearchEntry("Animation Style", "Zoom (in/out), Cards, Windows Phone, or No Animation", "animation_style", Icons.Outlined.Animation, GsColorTeal, searchKeywords = "no animation off disable transitions") { it.navigate(InterfaceScreenDestination(highlightKey = "animation_style")) },
        GlobalSettingsSearchEntry("App Animations", "Adjust animation speed scale across the whole app", "animation_scale", Icons.Outlined.Speed, GsColorTeal) { it.navigate(InterfaceScreenDestination(highlightKey = "animation_scale")) },
        GlobalSettingsSearchEntry("Motion Blur in Animation", "Apply dynamic motion blur during page transitions", "motion_blur_animation", Icons.Outlined.BlurOn, GsColorPurple) { it.navigate(InterfaceScreenDestination(highlightKey = "motion_blur_animation")) },
        GlobalSettingsSearchEntry("Scroll Animation", "Animate list scrolling", "scroll_animation", Icons.Outlined.Palette, GsColorBlue) { it.navigate(InterfaceScreenDestination(highlightKey = "scroll_animation")) },
        GlobalSettingsSearchEntry("Scroll Indication", "UI Elements: Show floating line indicator when tabs are scrollable", "scroll_indication", Icons.Outlined.Palette, GsColorPurple) { it.navigate(NavigationSettingsScreenDestination(highlightKey = "scroll_indication")) },
        GlobalSettingsSearchEntry("Pill Style Navigation", "UI Elements: Pill-shaped bottom navigation bar", "pill_style_nav", Icons.Outlined.Palette, GsColorPurple) { it.navigate(NavigationSettingsScreenDestination(highlightKey = "pill_style_nav")) },
        GlobalSettingsSearchEntry("Group numbers in call logs based on latest calls", "UI Elements: Group call logs by number and sort by latest calls", "group_calls_by_latest", Icons.Outlined.Palette, GsColorBlue) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "group_calls_by_latest")) },
        GlobalSettingsSearchEntry("Combine and show group calls", "UI Elements: Combine simultaneous or conference calls in call logs", "combine_group_calls", Icons.Outlined.Group, GsColorTeal) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "combine_group_calls")) },
        GlobalSettingsSearchEntry("Show Sims In Call Logs", "UI Elements: Show which SIM a call used in the call log", "show_sims_call_logs", Icons.Outlined.Palette, GsColorGreen) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "show_sims_call_logs")) },
        GlobalSettingsSearchEntry("Show total number of calls made", "UI Elements: Show total call count in call logs", "show_total_calls_made", Icons.Outlined.Palette, GsColorPurple) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "show_total_calls_made")) },
        GlobalSettingsSearchEntry("Hide Duplicate Numbers In A Contact", "UI Elements: Show only one of multiple identical phone numbers", "hide_duplicate_numbers_in_contact", Icons.Outlined.Palette, GsColorPurple) { it.navigate(ContactInfoSettingsScreenDestination(highlightKey = "hide_duplicate_numbers_in_contact")) },
        GlobalSettingsSearchEntry("Name non contacts as Unknown", "UI Elements: Display Unknown or phone number for unsaved callers", "name_non_contacts_as_unknown", Icons.Outlined.Palette, GsColorTeal) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "name_non_contacts_as_unknown")) },
        GlobalSettingsSearchEntry("Dialpad Memory", "UI Elements: Remember typed numbers when switching tabs or closing dialpad", "dialpad_memory", Icons.Outlined.Palette, GsColorTeal) { it.navigate(DialpadSettingsScreenDestination(highlightKey = "dialpad_memory")) },
        GlobalSettingsSearchEntry("Auto Delete Unknown No in call log", "UI Elements: Automatically clean up unknown-number entries", "auto_delete_unknown_calllog", Icons.Outlined.Palette, GsColorRed) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "auto_delete_unknown_calllog")) },

        GlobalSettingsSearchEntry("Call Time Format in call logs", "UI Elements: 12-hour or 24-hour time format", "call_time_format", Icons.Outlined.Palette, GsColorTeal) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "call_time_format")) },
        GlobalSettingsSearchEntry("Talk time in call logs", "UI Elements: Show call duration for non-missed calls", "talk_time_in_call_logs", Icons.Outlined.Timer, GsColorGreen) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "talk_time_in_call_logs")) },
        GlobalSettingsSearchEntry("Missed Call Duration", "UI Elements: Show duration for missed calls in call logs", "missed_call_duration", Icons.Outlined.Timer, GsColorRed) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "missed_call_duration")) },
        GlobalSettingsSearchEntry("Icon-Only Bottom Bar", "UI Elements: Hide labels on the bottom navigation bar", "icon_only_bottom_bar", Icons.Outlined.Palette, GsColorIndigo) { it.navigate(NavigationSettingsScreenDestination(highlightKey = "icon_only_bottom_bar")) },
        GlobalSettingsSearchEntry("Open Dialpad by Default", "UI Elements: Launch straight into the dialpad", "open_dialpad_default", Icons.Outlined.Palette, GsColorBlue) { it.navigate(DialpadSettingsScreenDestination(highlightKey = "open_dialpad_default")) },
        GlobalSettingsSearchEntry("Show favourites in list", "UI Elements: Display favourites in a vertical list instead of grid", "favorites_in_list", Icons.Outlined.Palette, GsColorPink) { it.navigate(FavouritesSettingsScreenDestination(highlightKey = "favorites_in_list")) },
        GlobalSettingsSearchEntry("Number of grids", "Favourites: Choose columns per row in grid view", "favorites_grid_columns", Icons.Outlined.ViewStream, GsColorBlue) { it.navigate(FavouritesSettingsScreenDestination(highlightKey = "favorites_grid_columns")) },
        GlobalSettingsSearchEntry("Grid size", "Favourites: Adjust card and avatar size in grid view", "favorites_grid_size", Icons.Outlined.PhotoSizeSelectLarge, GsColorTeal) { it.navigate(FavouritesSettingsScreenDestination(highlightKey = "favorites_grid_size")) },
        GlobalSettingsSearchEntry("Hide Rate and Review", "Hide Rate and Review tile in settings", "hide_rate_and_review", Icons.Outlined.Palette, GsColorTeal) { it.navigate(InterfaceScreenDestination(highlightKey = "hide_rate_and_review")) },
        GlobalSettingsSearchEntry("Avatars", "Appearance: Avatar visibility, pictures, initials, colorful avatars & PFP shapes", "avatars_settings_link", Icons.Outlined.AccountCircle, GsColorPurple) { it.navigate(AvatarsSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Show First Letter in Avatar", "Avatars: Fallback avatar shows a contact's initial", "avatar_first_letter", Icons.Outlined.Palette, GsColorAmber) { it.navigate(AvatarsSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Solid Icons", "Use solid colorful backgrounds behind icons (Light/Dark Bright or Dim)", "solid_icons", Icons.Outlined.Palette, GsColorBluGrey) { it.navigate(com.ramcosta.composedestinations.generated.destinations.IconShapesScreenDestination(highlightKey = "solid_icons")) },
        GlobalSettingsSearchEntry("Dynamic Colored Icons", "Use theme accent colors instead of per-icon colors", "solid_icons_dynamic", Icons.Outlined.Palette, GsColorBlue) { it.navigate(com.ramcosta.composedestinations.generated.destinations.IconShapesScreenDestination(highlightKey = "solid_icons_dynamic")) },
        GlobalSettingsSearchEntry("Icon Shapes and Size", "Appearance: Customize icon shapes and size across the app", "icon_shapes", Icons.Outlined.Category, GsColorCyan) { it.navigate(com.ramcosta.composedestinations.generated.destinations.IconShapesScreenDestination()) },
        GlobalSettingsSearchEntry("Icon Size", "Appearance: Adjust icon size across the app", "icon_size", Icons.Outlined.PhotoSizeSelectLarge, GsColorCyan) { it.navigate(com.ramcosta.composedestinations.generated.destinations.IconShapesScreenDestination()) },
        GlobalSettingsSearchEntry("Circle Icons", "Appearance: Customize icon shapes across the app", "circle_icons", Icons.Outlined.Category, GsColorCyan) { it.navigate(com.ramcosta.composedestinations.generated.destinations.IconShapesScreenDestination()) },
        GlobalSettingsSearchEntry("Use Colorful Avatars", "Avatars: Give fallback avatars varied colors", "colorful_avatars", Icons.Outlined.Palette, GsColorPurple) { it.navigate(AvatarsSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Show Avatars in Calls", "Avatars: Display avatars in call history and logs", "avatar_calls", Icons.Outlined.Call, GsColorIndigo) { it.navigate(AvatarsSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Show Avatars in Contacts", "Avatars: Display avatars in contacts list", "avatar_contacts", Icons.Outlined.Person, GsColorTeal) { it.navigate(AvatarsSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Show Picture in Avatar", "Avatars: Show a contact's photo in their avatar", "avatar_picture", Icons.Outlined.Palette, GsColorGreen) { it.navigate(AvatarsSettingsScreenDestination) },
        GlobalSettingsSearchEntry("App Icons And Names", "Appearance: Customize launcher icons and names for Dialer, Contacts, and SMS", "app_icons_and_names_link", Icons.Outlined.Palette, GsColorIndigo) { it.navigate(AppIconsAndNamesScreenDestination) },
        GlobalSettingsSearchEntry("App Icon", "Dialer: Choose a custom launcher icon", "app_icon_link", Icons.Outlined.Palette, GsColorRed) { it.navigate(DialerAppIconsAndNamesScreenDestination(highlightKey = "app_icon_link")) },
        GlobalSettingsSearchEntry("App Name", "Dialer: Change the name shown for the app", "app_name_link", Icons.Outlined.Badge, GsColorTeal) { it.navigate(DialerAppIconsAndNamesScreenDestination(highlightKey = "app_name_link")) },
        GlobalSettingsSearchEntry("Contacts App Icon & Name", "App Icons And Names: Toggle Contacts launcher icon, name, and icon style", "contacts_app_icons_and_names", Icons.Outlined.Contacts, GsColorBlue) { it.navigate(ContactsAppIconsAndNamesScreenDestination()) },
        GlobalSettingsSearchEntry("SMS App Icon & Name", "App Icons And Names: Toggle SMS app drawer icon, name, and icon style", "sms_app_icons_and_names", Icons.Outlined.Sms, GsColorPurple) { it.navigate(SmsAppIconsAndNamesScreenDestination()) },
        GlobalSettingsSearchEntry("Show call logs in the dialpad search list", "UI Elements: Show recent call logs in the search list when nothing is typed or searched", "show_call_logs_in_dialpad_search_list", Icons.Outlined.History, GsColorTeal) { it.navigate(DialpadSettingsScreenDestination(highlightKey = "show_call_logs_in_dialpad_search_list")) },
        GlobalSettingsSearchEntry("Show numbers in call logs", "UI Elements: Show phone numbers below contact names in call logs", "show_numbers_in_call_logs", Icons.Outlined.Numbers, GsColorBlue) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "show_numbers_in_call_logs")) },
        GlobalSettingsSearchEntry("Fonts", "23 categorized typography styles (Rounded, Script, Futuristic, Display, Pixel, Gothic) & font scaling", "fonts", Icons.Outlined.TextFormat, GsColorPurple) { it.navigate(CustomFontScreenDestination()) },
        GlobalSettingsSearchEntry("Emojis", "Appearance: Pick a custom emoji font or pack to use across the app", "emojis_link", Icons.Outlined.EmojiEmotions, GsColorTeal, searchKeywords = "emoji custom emoji pack font ttf zip") { it.navigate(CustomEmojiScreenDestination()) },

        // ── Incoming Call UI screen ──────────────────────────────────────────────
        GlobalSettingsSearchEntry("Show Full screen call UI on any apps", "Open full screen incoming call UI over any app", "show_fullscreen_call_ui_on_any_apps", Icons.Outlined.Call, GsColorGreen) { it.navigate(IncomingCallUIScreenDestination(highlightKey = "show_fullscreen_call_ui_on_any_apps")) },
        GlobalSettingsSearchEntry("Show Mute button", "Show a button to silence ringtone during incoming calls", "incoming_show_mute_button", Icons.Outlined.VolumeUp, GsColorAmber) { it.navigate(IncomingCallUIScreenDestination(highlightKey = "incoming_show_mute_button")) },
        GlobalSettingsSearchEntry("Show Status Bar", "Display the system status bar on the incoming call screen", "incoming_show_status_bar", Icons.Outlined.Visibility, GsColorTeal) { it.navigate(IncomingCallUIScreenDestination(highlightKey = "incoming_show_status_bar")) },
        GlobalSettingsSearchEntry("Show Navigation Bar", "Display the system navigation bar on the incoming call screen", "incoming_show_nav_bar", Icons.Outlined.Menu, GsColorIndigo) { it.navigate(IncomingCallUIScreenDestination(highlightKey = "incoming_show_nav_bar")) },
        GlobalSettingsSearchEntry("Answer Style", "Choose incoming call answer style: Google Modern, Classic, iOS Slide, Direct Buttons, Diagonal Swipe, or Answer & Decline", "answer_style", Icons.Outlined.SwipeVertical, GsColorGreen, searchKeywords = "ios slide direct buttons diagonal swipe answer decline incoming call") { it.navigate(AnswerStyleScreenDestination) },
        GlobalSettingsSearchEntry("Background And Contact PFP Customisation (Incoming)", "Customize background and avatar photo for incoming calls", "incoming_custom_background", Icons.Outlined.Wallpaper, GsColorPurple) { it.navigate(IncomingCallUIScreenDestination(highlightKey = "incoming_custom_background")) },
        GlobalSettingsSearchEntry("Contact PFP Customisation (Incoming)", "Size, height position, custom avatar & text styling for incoming calls", "incoming_contact_pfp_customisation", Icons.Outlined.PhotoSizeSelectLarge, GsColorTeal, searchKeywords = "pfp height position size vertical") { it.navigate(com.ramcosta.composedestinations.generated.destinations.CustomBackgroundPickerScreenDestination(isIncoming = true, initialTab = 1)) },
        GlobalSettingsSearchEntry("Show Contact PFP", "Display caller's avatar photo over incoming call screen", "incoming_show_contact_pfp", Icons.Outlined.Contacts, GsColorCyan) { it.navigate(IncomingCallUIScreenDestination(highlightKey = "incoming_show_contact_pfp")) },
        GlobalSettingsSearchEntry("Show PFP for Non-Contacts (Incoming)", "Display avatar for incoming callers without photo", "incoming_custom_pfp_show_for_no_pfp", Icons.Outlined.Contacts, GsColorCyan) { it.navigate(IncomingCallUIScreenDestination(highlightKey = "incoming_custom_pfp_show_for_no_pfp")) },
        GlobalSettingsSearchEntry("Show Phone Number", "Display caller's phone number on incoming call screen", "incoming_show_phone_number", Icons.Outlined.Call, GsColorGreen) { it.navigate(IncomingCallUIScreenDestination(highlightKey = "incoming_show_phone_number")) },
        GlobalSettingsSearchEntry("Default Message", "Quick-reply message shown for incoming calls", "default_message_link", Icons.Outlined.Message, GsColorBlue) { it.navigate(IncomingCallUIScreenDestination(highlightKey = "default_message_link")) },
        GlobalSettingsSearchEntry("Default Message App", "Choose default messaging app for quick replies", "default_message_app", Icons.Outlined.Message, GsColorBlue) { it.navigate(DefaultMessageAppScreenDestination) },

        // ── Ongoing Call UI screen ───────────────────────────────────────────────
        GlobalSettingsSearchEntry("Show ongoing call UI when the call is answered when phone is unlocked", "Display full screen in-call screen after answering", "show_ongoing_call_ui_when_answered", Icons.Outlined.Call, GsColorBlue) { it.navigate(CallerUIScreenDestination(highlightKey = "show_ongoing_call_ui_when_answered")) },
        GlobalSettingsSearchEntry("Show ongoing call UI screen in lockscreen when the call is answered", "Display in-call screen on lockscreen after answering", "show_ongoing_call_ui_on_lockscreen_when_answered", Icons.Outlined.Lock, GsColorIndigo) { it.navigate(CallerUIScreenDestination(highlightKey = "show_ongoing_call_ui_on_lockscreen_when_answered")) },
        GlobalSettingsSearchEntry("Show Status Bar", "Display the system status bar on the ongoing call screen", "ongoing_show_status_bar", Icons.Outlined.Visibility, GsColorTeal) { it.navigate(CallerUIScreenDestination(highlightKey = "ongoing_show_status_bar")) },
        GlobalSettingsSearchEntry("Show Navigation Bar", "Display the system navigation bar on the ongoing call screen", "ongoing_show_nav_bar", Icons.Outlined.Menu, GsColorIndigo) { it.navigate(CallerUIScreenDestination(highlightKey = "ongoing_show_nav_bar")) },
        GlobalSettingsSearchEntry("Background And Contact PFP Customisation (Ongoing)", "Customize background and avatar photo for ongoing in-call screen", "ongoing_custom_background", Icons.Outlined.Wallpaper, GsColorPurple) { it.navigate(CallerUIScreenDestination(highlightKey = "ongoing_custom_background")) },
        GlobalSettingsSearchEntry("Contact PFP Customisation (Ongoing)", "Size, height position, custom avatar & text styling for ongoing calls", "ongoing_contact_pfp_customisation", Icons.Outlined.PhotoSizeSelectLarge, GsColorTeal, searchKeywords = "pfp height position size vertical") { it.navigate(com.ramcosta.composedestinations.generated.destinations.CustomBackgroundPickerScreenDestination(isIncoming = false, initialTab = 1)) },
        GlobalSettingsSearchEntry("Show Contact PFP in Ongoing Call", "Display contact avatar photo on ongoing call screen", "ongoing_show_contact_pfp", Icons.Outlined.Contacts, GsColorCyan) { it.navigate(CallerUIScreenDestination(highlightKey = "ongoing_show_contact_pfp")) },
        GlobalSettingsSearchEntry("Show PFP for Non-Contacts (Ongoing)", "Display avatar on ongoing call screen for callers without photo", "ongoing_custom_pfp_show_for_no_pfp", Icons.Outlined.Contacts, GsColorCyan) { it.navigate(CallerUIScreenDestination(highlightKey = "ongoing_custom_pfp_show_for_no_pfp")) },
        GlobalSettingsSearchEntry("Show Phone Number in Ongoing Call", "Display phone number on ongoing call screen", "ongoing_show_phone_number", Icons.Outlined.Call, GsColorGreen) { it.navigate(CallerUIScreenDestination(highlightKey = "ongoing_show_phone_number")) },

        // ── Languages ────────────────────────────────────────────────────────
        GlobalSettingsSearchEntry(
            title = "Languages",
            subtitle = "System default, English, Hindi, Spanish, Russian, Chinese & 22 more",
            key = "app_language",
            icon = Icons.Outlined.Translate,
            iconContainerColor = GsColorTeal,
            searchKeywords = com.coolappstore.everdialer.by.svhp.controller.util.AppLanguageManager.SUPPORTED_LANGUAGES.joinToString(" ") {
                "${it.title} ${it.nativeTitle} ${it.subtitle} ${it.countries.joinToString(" ")}"
            },
            translateSubtitle = false
        ) { it.navigate(LanguageSettingsScreenDestination()) },
        *com.coolappstore.everdialer.by.svhp.controller.util.AppLanguageManager.SUPPORTED_LANGUAGES.map { lang ->
            GlobalSettingsSearchEntry(
                title = com.coolappstore.everdialer.by.svhp.controller.util.AppLanguageManager.formatDisplayName(lang),
                subtitle = "Languages · ${lang.subtitle}",
                key = "app_language_${lang.code}",
                icon = Icons.Outlined.Translate,
                iconContainerColor = GsColorTeal,
                searchKeywords = "${lang.title} ${lang.nativeTitle} ${lang.code} ${lang.category.title} ${lang.countries.joinToString(" ")} language languages",
                translateTitle = false,
                translateSubtitle = false
            ) { it.navigate(LanguageSettingsScreenDestination(highlightKey = lang.code)) }
        }.toTypedArray(),

        // ── About screen ──────────────────────────────────────────────────────────
        GlobalSettingsSearchEntry("Forked And Made By Hari", "Developer info", "made_by_hari", Icons.Outlined.Info, GsColorBluGrey) { it.navigate(AboutAppScreenDestination(highlightKey = "made_by_hari")) },
        GlobalSettingsSearchEntry("Contributors", "Developers & contributors behind Ever Dialer", "contributors_link", Icons.Outlined.Groups, Color(0xFF7C4DFF)) { it.navigate(com.ramcosta.composedestinations.generated.destinations.ContributorsScreenDestination) },
        GlobalSettingsSearchEntry("@modiprincekr", "Contributors: Co-Developer • UI/UX Architect", "contributor_modiprincekr", Icons.Outlined.Code, Color(0xFF7C4DFF)) { it.navigate(com.ramcosta.composedestinations.generated.destinations.ContributorsScreenDestination) },
        GlobalSettingsSearchEntry("@Alaataheri", "Contributors", "contributor_alaataheri", Icons.Outlined.Code, Color(0xFF7C4DFF)) { it.navigate(com.ramcosta.composedestinations.generated.destinations.ContributorsScreenDestination) },
        GlobalSettingsSearchEntry("Source Code", "View Ever Dialer's source on GitHub", "source_code", Icons.Outlined.Info, GsColorBluGrey) { it.navigate(AboutAppScreenDestination(highlightKey = "source_code")) },
        GlobalSettingsSearchEntry("Telegram App Support Group", "Get help and discuss the app", "telegram_support", Icons.Outlined.Info, GsColorBlue) { it.navigate(AboutAppScreenDestination(highlightKey = "telegram_support")) },
        GlobalSettingsSearchEntry("Telegram Announcements Channel", "Only announcements and app updates", "telegram_announcements_channel", Icons.Outlined.Notifications, GsColorBlue) { it.navigate(AboutAppScreenDestination(highlightKey = "telegram_announcements_channel")) },
        GlobalSettingsSearchEntry("App Recommending Channel in Telegram", "Follow for app announcements", "telegram_channel", Icons.Outlined.Info, GsColorBlue) { it.navigate(AboutAppScreenDestination(highlightKey = "telegram_channel")) },
        GlobalSettingsSearchEntry("More Apps (About)", "Check out other apps from the developer", "more_apps", Icons.Default.Apps, GsColorIndigo) { it.navigate(AboutAppScreenDestination(highlightKey = "more_apps")) },
        if (AppFeatures.isPlayStore) GlobalSettingsSearchEntry("Privacy Policy", "Read how Ever Dialer protects your privacy", "privacy_policy", Icons.Outlined.Security, GsColorTeal) { it.navigate(AboutAppScreenDestination(highlightKey = "privacy_policy")) } else null,
        if (AppFeatures.isPlayStore) GlobalSettingsSearchEntry("Unlock Features", "Monthly, Forever plans & free trial", "unlock_features", Icons.Outlined.WorkspacePremium, GsColorAmber) { it.navigate(UnlockFeaturesScreenDestination()) } else null,

        // ── PC Connect & PC Sync ─────────────────────────────────────────────────
        GlobalSettingsSearchEntry("PC Connect", "Connect and sync with Ever Dialer PC over Bluetooth", "pc_connect", Icons.Outlined.Devices, GsColorBlue) { it.navigate(PcConnectScreenDestination()) },
        GlobalSettingsSearchEntry("Bluetooth PC Sync", "PC Connect: Synchronize data and enable desktop landscape view in Ever Dialer PC", "pc_bluetooth_sync", Icons.Outlined.BluetoothSearching, GsColorBlue) { it.navigate(PcSyncSettingsScreenDestination(highlightKey = "pc_bluetooth_sync")) },
        GlobalSettingsSearchEntry("Sync Favourites", "PC Connect: Sync starred & favorite contacts to PC", "pc_sync_favourites", Icons.Default.Favorite, Color(0xFFE91E63)) { it.navigate(PcConnectScreenDestination(highlightKey = "pc_sync_favourites")) },
        GlobalSettingsSearchEntry("Sync Call Logs", "PC Connect: Sync incoming, outgoing, and missed call history to PC", "pc_sync_call_logs", Icons.Default.History, GsColorGreen) { it.navigate(PcConnectScreenDestination(highlightKey = "pc_sync_call_logs")) },
        GlobalSettingsSearchEntry("Sync Contacts", "PC Connect: Sync full contact list and details to PC", "pc_sync_contacts", Icons.Default.Person, GsColorBlue) { it.navigate(PcConnectScreenDestination(highlightKey = "pc_sync_contacts")) },
        GlobalSettingsSearchEntry("Sync SMS", "PC Connect: Sync text message conversations and chats to PC", "pc_sync_sms", Icons.Default.Chat, GsColorPurple) { it.navigate(PcConnectScreenDestination(highlightKey = "pc_sync_sms")) },
        GlobalSettingsSearchEntry("Sync Notes", "PC Connect: Sync call notes and custom notes to PC", "pc_sync_notes", Icons.Default.Note, GsColorOrange) { it.navigate(PcConnectScreenDestination(highlightKey = "pc_sync_notes")) },
        GlobalSettingsSearchEntry("Sync Contact PFP", "PC Connect: Sync contact profile pictures to PC", "pc_sync_contact_pfp", Icons.Default.AccountCircle, GsColorTeal) { it.navigate(PcConnectScreenDestination(highlightKey = "pc_sync_contact_pfp")) },
        GlobalSettingsSearchEntry("Dynamic colors", "PC Connect: Sync phone's theme color to desktop version", "pc_sync_dynamic_colors", Icons.Default.Palette, GsColorPurple) { it.navigate(PcConnectScreenDestination(highlightKey = "pc_sync_dynamic_colors")) },
        GlobalSettingsSearchEntry("PC Sync Settings", "PC Connect: Bluetooth connection status, device pairing, and manual sync", "pc_sync_settings", Icons.Outlined.BluetoothConnected, GsColorBlue) { it.navigate(PcSyncSettingsScreenDestination()) },

        // ── Categories & Default Category (Call Logs & SMS) ──────────────────────
        GlobalSettingsSearchEntry("Category (Call Logs)", "Call Logs: Customize pills (including Blocked), reorder, visibility & custom categories", "call_category", Icons.Default.Category, GsColorPurple, searchKeywords = "blocked pill categories call logs") { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "call_category")) },
        GlobalSettingsSearchEntry("Default Category (Call Logs)", "Call Logs: Choose which category opens when call logs screen starts", "call_default_category", Icons.Default.Tab, GsColorPurple) { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "call_default_category")) },
        GlobalSettingsSearchEntry("Call Log Dialpad Button", "Call Logs: Customize floating dialpad button position (0%–100%) and size (60%–200%)", "call_log_dialpad_button", Icons.Outlined.Dialpad, GsColorBlue, searchKeywords = "dialpad button position size slider preview call logs") { it.navigate(CallLogsSettingsScreenDestination(highlightKey = "call_log_dialpad_button")) },
        GlobalSettingsSearchEntry("Create Call Category", "Call Logs: Create custom category and choose contacts to display in call logs", "create_call_category", Icons.Default.Category, GsColorPurple) { it.navigate(CreateCallCategoryScreenDestination()) },
        GlobalSettingsSearchEntry("SMS Settings", "Quik SMS settings, appearance, sending, and gestures", "sms_settings_link", Icons.Outlined.Sms, GsColorPurple) { it.navigate(SmsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Enable SMS", "SMS: Turn on or off SMS and messaging features", "sms_enable", Icons.Outlined.Sms, GsColorPurple) { it.navigate(SmsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("SMS Appearance", "SMS: Categories, unread on top, avatars, composer & floating SMS", "sms_appearance_link", Icons.Outlined.Palette, GsColorPurple) { it.navigate(SmsAppearanceSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Category (SMS)", "SMS Appearance: Customize pills (OTP, Personal, Transaction, Offers, Promotions, Jobs, Scam, Spam), reorder, visibility & custom categories", "sms_category", Icons.Default.Category, GsColorPurple, searchKeywords = "otp personal transaction offers promotions jobs scam spam categories") { it.navigate(SmsAppearanceSettingsScreenDestination(highlightKey = "sms_category")) },
        GlobalSettingsSearchEntry("Default Category (SMS)", "SMS Appearance: Choose which category opens when SMS screen starts", "sms_default_category", Icons.Default.Tab, GsColorPurple) { it.navigate(SmsAppearanceSettingsScreenDestination(highlightKey = "sms_default_category")) },
        GlobalSettingsSearchEntry("Create SMS Category", "SMS: Create custom category and choose contacts to display in SMS logs", "create_sms_category", Icons.Default.Category, GsColorPurple) { it.navigate(CreateSmsCategoryScreenDestination()) },
        GlobalSettingsSearchEntry("Show all unread messages on top", "SMS Appearance: Show a separate Unread section at the top of SMS", "sms_show_all_unread_on_top", Icons.Outlined.MarkChatUnread, GsColorBlue) { it.navigate(SmsAppearanceSettingsScreenDestination(highlightKey = "sms_show_all_unread_on_top")) },
        GlobalSettingsSearchEntry("Blocked Senders & Numbers (SMS)", "SMS: Manage blocked SMS senders and phone numbers", "sms_blocked_senders", Icons.Outlined.Block, GsColorRed) { it.navigate(BlockedSmsScreenDestination()) },
        GlobalSettingsSearchEntry("SMS Archive Settings", "SMS: Notification behavior and indicators for archived chats", "sms_archive_settings", Icons.Outlined.Archive, GsColorPurple, searchKeywords = "keep chats archived show dot 3 dots menu") { it.navigate(SmsArchiveSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Keep chats archived when receiving notification", "SMS Archive: Prevent incoming messages from unarchiving chats", "sms_keep_chats_archived", Icons.Outlined.Archive, GsColorPurple) { it.navigate(SmsArchiveSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Move SMS to Trash", "SMS: Move deleted conversations to trash instead of deleting permanently", "sms_move_to_trash", Icons.Outlined.Delete, GsColorRed) { it.navigate(SmsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Sync Messages & Threads", "SMS: Force reload all SMS and MMS conversations from telephony provider", "sms_sync_messages", Icons.Outlined.Sync, GsColorBlue) { it.navigate(SmsSettingsScreenDestination()) },

        // ── SMS Nested Settings ──────────────────────────────────────────────────
        GlobalSettingsSearchEntry("Chat Customisation", "SMS: Custom background, message container style, bubble colors, text size & text animation", "sms_chat_customization", Icons.Outlined.Wallpaper, GsColorTeal) { it.navigate(SmsChatCustomizationScreenDestination()) },
        GlobalSettingsSearchEntry("SMS Chat Background", "SMS Chat Customisation: Choose wallpaper, photo, video, or solid color for SMS chats", "sms_chat_wallpaper", Icons.Outlined.Wallpaper, GsColorTeal) { it.navigate(SmsChatCustomizationScreenDestination()) },
        GlobalSettingsSearchEntry("Message Container", "SMS Chat Customisation: Choose message container style and incoming/outgoing bubble colors", "sms_bubble_colors", Icons.Outlined.Palette, GsColorPurple, searchKeywords = "message container style default bubble colors") { it.navigate(SmsChatCustomizationScreenDestination()) },
        GlobalSettingsSearchEntry("SMS Chat Text Animation", "SMS Chat Customisation: Configure character typing, particles & cursor effects", "sms_chat_text_animation", Icons.Outlined.TextFields, GsColorPink) { it.navigate(TextAnimationScreenDestination()) },
        GlobalSettingsSearchEntry("SMS Emoji Reactions", "SMS Chat: Long-press any message to react with emojis over SMS", "sms_message_reactions", Icons.Outlined.EmojiEmotions, GsColorAmber, searchKeywords = "emoji react reaction sms chat context menu") { it.navigate(SmsChatCustomizationScreenDestination()) },
        GlobalSettingsSearchEntry("Message Text Size", "SMS Chat Customisation: Customize message font size in chats", "sms_text_size", Icons.Outlined.FormatSize, GsColorPurple) { it.navigate(SmsChatCustomizationScreenDestination()) },
        GlobalSettingsSearchEntry("Show add attachment button", "SMS Chat Customisation: Show the + button in the chat text box for media, files, and voice messages", "sms_show_attach_button", Icons.Outlined.AddCircleOutline, GsColorBlue, searchKeywords = "plus attach attachment media voice button chat customisation") { it.navigate(SmsChatCustomizationScreenDestination(highlightKey = "sms_show_attach_button")) },
        GlobalSettingsSearchEntry("Replace voice button with emoji picker", "SMS Chat Customisation: Replace voice button with emoji picker", "sms_replace_voice_with_emoji", Icons.Outlined.EmojiEmotions, GsColorIndigo, searchKeywords = "emoji picker voice mic chat customisation") { it.navigate(SmsChatCustomizationScreenDestination(highlightKey = "sms_replace_voice_with_emoji")) },
        GlobalSettingsSearchEntry("Use custom emoji pack", "SMS Chat Customisation: Import a custom emoji font or pack", "sms_custom_emoji_pack", Icons.Outlined.FolderOpen, GsColorTeal, searchKeywords = "custom emoji pack font zip file picker") { it.navigate(CustomEmojiScreenDestination()) },
        GlobalSettingsSearchEntry("Automatic Avatar Colors", "SMS: Generate distinct avatar colors for contacts", "sms_auto_color_avatars", Icons.Outlined.Palette, GsColorGreen) { it.navigate(SmsAppearanceSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Show Avatar in SMS", "SMS: Show contact avatars in message logs", "sms_show_avatar", Icons.Outlined.AccountCircle, GsColorPurple) { it.navigate(SmsAppearanceSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Show Additional Button", "SMS Chat Customisation: Display voice or emoji button beside the message composer", "sms_show_stt", Icons.Outlined.Mic, GsColorAmber, searchKeywords = "additional voice mic emoji button chat customisation") { it.navigate(SmsChatCustomizationScreenDestination(highlightKey = "sms_show_stt")) },
        GlobalSettingsSearchEntry("Prevent Screenshots in SMS", "SMS: Block screen captures and screen recording in SMS", "sms_prevent_screenshots", Icons.Outlined.Security, GsColorRed) { it.navigate(SmsAppearanceSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("Floating SMS", "SMS: Float bubble on incoming messages to chat without leaving apps", "sms_floating_bubble", Icons.Outlined.SpeakerNotes, GsColorBlue) { it.navigate(SmsAppearanceSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("SMS App Icon in App Drawer", "SMS & App Icons: Show dedicated icon in app drawer to launch SMS directly", "sms_app_icon_drawer", Icons.Outlined.Apps, GsColorIndigo) { it.navigate(SmsAppIconsAndNamesScreenDestination()) },
        GlobalSettingsSearchEntry("Open SMS as separate app", "SMS: Launch SMS in a standalone window with its own Recents card, no bottom bar & SMS-only search", "sms_separate_app", Icons.AutoMirrored.Outlined.OpenInNew, GsColorIndigo, searchKeywords = "multiple activities tasks recents entries app drawer notifications floating window bottom bar search filter") { it.navigate(SmsAppearanceSettingsScreenDestination(highlightKey = "sms_separate_app")) },
        GlobalSettingsSearchEntry("SMS App Name", "SMS & App Icons: Customize launcher name for the dedicated SMS shortcut", "sms_app_name", Icons.Outlined.Badge, GsColorTeal) { it.navigate(SmsAppIconsAndNamesScreenDestination()) },
        GlobalSettingsSearchEntry("Delay Sending SMS", "SMS Sending & Receiving: Delay outgoing messages for a few seconds to allow cancelling", "sms_send_delay", Icons.Outlined.Timer, GsColorAmber) { it.navigate(SmsSendingReceivingSettingsScreenDestination) },
        GlobalSettingsSearchEntry("SMS Delivery Reports", "SMS Sending & Receiving: Request delivery confirmation for sent text messages", "sms_delivery_reports", Icons.Outlined.DoneAll, GsColorGreen) { it.navigate(SmsSendingReceivingSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Show toast for sent and received", "SMS Sending & Receiving: Show a toast notification when a message is sent or delivered", "sms_sent_received_toast", Icons.Outlined.NotificationsActive, GsColorBlue, searchKeywords = "toast sent received delivery report sms") { it.navigate(SmsSendingReceivingSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Show SIM in Chat", "SMS Chat Customisation: Show SIM 1 or SIM 2 icon beside message time in chat messages", "sms_show_sim_in_chat", Icons.Outlined.SimCard, GsColorIndigo) { it.navigate(SmsChatCustomizationScreenDestination(highlightKey = "sms_show_sim_in_chat")) },
        GlobalSettingsSearchEntry("Use automatic contact color (Background)", "SMS Chat Customisation: Tint chat background automatically from contact color", "sms_auto_contact_color_bg", Icons.Outlined.ColorLens, GsColorTeal, searchKeywords = "automatic contact color background chat customisation") { it.navigate(SmsChatCustomizationScreenDestination(highlightKey = "sms_auto_contact_color_bg")) },
        GlobalSettingsSearchEntry("Use automatic contact color (Message Container)", "SMS Chat Customisation: Use automatic contact color for outgoing or incoming bubbles", "sms_auto_contact_color_outgoing", Icons.Outlined.ColorLens, GsColorPurple, searchKeywords = "automatic contact color bubble message container outgoing incoming") { it.navigate(SmsChatCustomizationScreenDestination(highlightKey = "sms_auto_contact_color_outgoing")) },
        GlobalSettingsSearchEntry("SMS Signature", "SMS Sending & Receiving: Automatically append custom text signature to messages", "sms_signature", Icons.Outlined.Notes, GsColorPurple) { it.navigate(SmsSendingReceivingSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Strip Unicode Characters", "SMS Sending & Receiving: Replace accented characters with standard ones to save characters", "sms_strip_unicode", Icons.Outlined.TextFormat, GsColorBlue) { it.navigate(SmsSendingReceivingSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Send to Mobile-Only Numbers", "SMS Sending & Receiving: Prevent sending SMS to landlines or non-mobile numbers", "sms_mobile_only", Icons.Outlined.PhoneAndroid, GsColorIndigo) { it.navigate(SmsSendingReceivingSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Send Long Messages as MMS", "SMS Sending & Receiving: Automatically convert multi-part long text messages to MMS", "sms_long_as_mms", Icons.Outlined.Attachment, GsColorOrange) { it.navigate(SmsSendingReceivingSettingsScreenDestination) },
        GlobalSettingsSearchEntry("Maximum MMS Size", "SMS Sending & Receiving: Choose file size limit for outgoing multimedia messages", "sms_max_mms_size", Icons.Outlined.PhotoSizeSelectActual, GsColorTeal) { it.navigate(SmsSendingReceivingSettingsScreenDestination) },
        GlobalSettingsSearchEntry("SMS Notifications", "SMS: Master toggle, OTP hiding, copy code, lock-screen privacy, channels & quiet hours", "sms_notif_enabled", Icons.Outlined.Notifications, GsColorBlue, searchKeywords = "otp hide copy code privacy lock screen quiet hours channels sim badge reminder cooldown") { it.navigate(SmsNotificationsSettingsScreenDestination(highlightKey = "sms_notif_enabled")) },
        GlobalSettingsSearchEntry("OTP Notification Behavior", "SMS Notifications: Hide specific OTPs, allowlist, silence, mask digits, or auto-clear codes", "sms_notif_otp_mode", Icons.Outlined.Password, GsColorPurple, searchKeywords = "otp verification code hide specific allowlist sender keyword copy auto clear unlock log") { it.navigate(SmsNotificationsSettingsScreenDestination(highlightKey = "sms_notif_otp_mode")) },
        GlobalSettingsSearchEntry("Lock Screen Privacy (SMS)", "SMS Notifications: Hide message content or sender on lock screen", "sms_notif_lockscreen", Icons.Outlined.Lock, GsColorBlue, searchKeywords = "lock screen privacy hide content unknown senders mute archived") { it.navigate(SmsNotificationsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("SMS Filtering & Overrides", "SMS Notifications: Per-contact overrides, keyword mute list, smart categories & VIP favorites", "sms_notif_filtering", Icons.Outlined.FilterAlt, GsColorRed, searchKeywords = "per contact override keyword mute smart category promotions banking delivery vip favorites") { it.navigate(SmsNotificationsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("SMS Channels, Sound & Flash", "SMS Notifications: Separate channels, SIM badge, custom sound, vibration pattern & flashlight blink", "sms_notif_channels", Icons.Outlined.MusicNote, GsColorCyan, searchKeywords = "channels sim badge sound ringtone vibration pattern flashlight blink") { it.navigate(SmsNotificationsSettingsScreenDestination()) },
        GlobalSettingsSearchEntry("SMS Notification Actions & Timing", "SMS Notifications: Quick reply templates, 3rd action, cooldown, quiet hours & unread reminder", "sms_notif_actions", Icons.Outlined.Schedule, GsColorAmber, searchKeywords = "quick reply templates cooldown anti spam quiet hours reminder third action delete archive mute block bubble") { it.navigate(SmsNotificationsSettingsScreenDestination()) }
    )
}

/** The full, flat list of every setting reachable from Settings, used by [SettingsSearchEntryPoint]
 *  so the same search box can be dropped onto any settings page. */
fun buildGlobalSettingsSearchEntries(): List<GlobalSettingsSearchEntry> = globalSettingsSearchEntries

fun filterAndRankSettingsEntries(
    entries: List<GlobalSettingsSearchEntry>,
    query: String,
    appLang: String
): List<GlobalSettingsSearchEntry> {
    val q = query.trim()
    if (q.isBlank()) return emptyList()
    val indexedQuery = com.coolappstore.everdialer.by.svhp.controller.util.precomputeSearchQuery(q)
    if (indexedQuery.norm.isEmpty()) return emptyList()

    return entries.mapNotNull { entry ->
        val trTitle = if (entry.translateTitle) com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get(entry.title, appLang) else entry.title
        val trSubtitle = if (entry.translateSubtitle) com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.get(entry.subtitle, appLang) else entry.subtitle

        val titleScore = com.coolappstore.everdialer.by.svhp.controller.util.fuzzySearchScore(
            com.coolappstore.everdialer.by.svhp.controller.util.precomputeSearchText(entry.title),
            indexedQuery
        )
        val trTitleScore = if (entry.translateTitle && trTitle != entry.title) {
            com.coolappstore.everdialer.by.svhp.controller.util.fuzzySearchScore(
                com.coolappstore.everdialer.by.svhp.controller.util.precomputeSearchText(trTitle),
                indexedQuery
            )
        } else null
        val subScore = com.coolappstore.everdialer.by.svhp.controller.util.fuzzySearchScore(
            com.coolappstore.everdialer.by.svhp.controller.util.precomputeSearchText(entry.subtitle),
            indexedQuery
        )?.let { (it - 400).coerceAtLeast(1) }
        val trSubScore = if (entry.translateSubtitle && trSubtitle != entry.subtitle) {
            com.coolappstore.everdialer.by.svhp.controller.util.fuzzySearchScore(
                com.coolappstore.everdialer.by.svhp.controller.util.precomputeSearchText(trSubtitle),
                indexedQuery
            )?.let { (it - 400).coerceAtLeast(1) }
        } else null
        val kwScore = if (entry.searchKeywords.isNotEmpty()) {
            com.coolappstore.everdialer.by.svhp.controller.util.fuzzySearchScore(
                com.coolappstore.everdialer.by.svhp.controller.util.precomputeSearchText(entry.searchKeywords),
                indexedQuery
            )?.let { (it - 600).coerceAtLeast(1) }
        } else null

        val best = maxOf(titleScore ?: -1, trTitleScore ?: -1, subScore ?: -1, trSubScore ?: -1, kwScore ?: -1)
        if (best >= 0) entry to best else null
    }.sortedByDescending { it.second }
        .map { it.first }
}

/**
 * A "Search settings" box that can be dropped as the first item on any settings page (main
 * Settings screen included, in principle, though it has its own richer local search). Typing
 * here searches every setting across every settings page; tapping a result navigates straight
 * to it (or back to the main Settings screen with that row highlighted, if it lives there).
 */
@Composable
fun SettingsSearchEntryPoint(navigator: DestinationsNavigator, modifier: Modifier = Modifier) {
    var query by rememberSaveable { mutableStateOf("") }
    val appLang = com.coolappstore.everdialer.by.svhp.controller.util.LocalAppLanguage.current
    val entries = globalSettingsSearchEntries
    val filtered = remember(query, appLang) {
        filterAndRankSettingsEntries(entries, query, appLang)
    }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = androidx.compose.ui.platform.LocalContext.current

    var isFocused by remember { mutableStateOf(false) }
    val prefs: PreferenceManager = koinInject()
    val settingsState by prefs.settingsChanged.collectAsState()
    val settingsSearchHistory = remember(settingsState) {
        SearchHistoryManager.getHistory(prefs, SearchHistoryManager.Type.SETTINGS)
    }
    fun saveQuery(q: String = query) {
        if (q.isNotBlank()) {
            SearchHistoryManager.addHistory(prefs, SearchHistoryManager.Type.SETTINGS, q)
        }
    }

    val voiceSearchLauncher = com.coolappstore.everdialer.by.svhp.controller.util.rememberVoiceSearchLauncher { spokenText ->
        query = spokenText
        saveQuery(spokenText)
    }

    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f).dp
    val searchShape = RoundedCornerShape(appRoundness)

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            shape = searchShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(searchShape)
        ) {
            AnimatedTypingBasicTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxSize()
                    .onFocusChanged { isFocused = it.isFocused },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    imeAction = androidx.compose.ui.text.input.ImeAction.Search
                ),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                    onSearch = {
                        saveQuery()
                        keyboardController?.hide()
                    }
                ),
                singleLine = true,
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                AlternatingSearchPlaceholderText(
                                    baseText = com.coolappstore.everdialer.by.svhp.controller.util.tr("Search settings"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                            }
                            innerTextField()
                        }
                        AnimatedVisibility(visible = query.isNotEmpty(), enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = {
                            com.coolappstore.everdialer.by.svhp.controller.util.VoiceSearchHelper.launchVoiceSearch(context, voiceSearchLauncher)
                        }) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = isFocused && query.isBlank() && settingsSearchHistory.isNotEmpty(),
            enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(250)) +
                    androidx.compose.animation.expandVertically(androidx.compose.animation.core.tween(300)),
            exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200)) +
                    androidx.compose.animation.shrinkVertically(androidx.compose.animation.core.tween(250))
        ) {
            Column {
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                SearchHistorySection(
                    history = settingsSearchHistory,
                    onItemClick = { item ->
                        query = item
                        saveQuery(item)
                    },
                    onRemoveItem = { item ->
                        com.coolappstore.everdialer.by.svhp.controller.util.SearchHistoryManager.removeHistoryItem(
                            prefs,
                            com.coolappstore.everdialer.by.svhp.controller.util.SearchHistoryManager.Type.SETTINGS,
                            item
                        )
                    },
                    onClearAll = {
                        com.coolappstore.everdialer.by.svhp.controller.util.SearchHistoryManager.clearHistory(
                            prefs,
                            com.coolappstore.everdialer.by.svhp.controller.util.SearchHistoryManager.Type.SETTINGS
                        )
                    }
                )
            }
        }

        if (query.isNotBlank()) {
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "No settings found for \"$query\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                RivoExpressiveCard {
                    filtered.forEachIndexed { index, entry ->
                        RivoListItem(
                            headline = entry.title,
                            supporting = entry.subtitle,
                            leadingIcon = entry.icon,
                            iconContainerColor = entry.iconContainerColor,
                            trailingIcon = Icons.Default.ChevronRight,
                            translateHeadline = entry.translateTitle,
                            translateSupporting = entry.translateSubtitle,
                            onClick = {
                                saveQuery()
                                keyboardController?.hide()
                                focusManager.clearFocus(force = true)
                                if (entry.navigateTo != null) {
                                    entry.navigateTo.invoke(navigator)
                                } else {
                                    navigator.navigate(SettingsScreenDestination(highlightKey = entry.key))
                                }
                            }
                        )
                        if (index < filtered.size - 1) CardDivider()
                    }
                }
            }
        }
    }
}
