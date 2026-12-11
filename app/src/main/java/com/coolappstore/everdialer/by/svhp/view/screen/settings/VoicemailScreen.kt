package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Voicemail
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.getSystemVoicemailNumber
import com.coolappstore.everdialer.by.svhp.controller.util.makeCall
import com.coolappstore.everdialer.by.svhp.controller.vvm.VvmNotifier
import com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint
import com.coolappstore.everdialer.by.svhp.view.components.rememberVoicemailDiagnosticsCopy
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val VmColorBlue = Color(0xFF2196F3)
private val VmColorPurple = Color(0xFF9C27B0)
private val VmColorTeal = Color(0xFF009688)
private val VmColorIndigo = Color(0xFF5C6BC0)
private val VmColorAmber = Color(0xFFFF9800)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun VoicemailSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    var highlightedKey by remember(highlightKey) { mutableStateOf(highlightKey) }
    val diagnostics = rememberVoicemailDiagnosticsCopy()

    var voicemailNumber by remember { mutableStateOf(prefs.getString(PreferenceManager.KEY_VOICEMAIL_NUMBER, "") ?: "") }
    var vibrationEnabled by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_VOICEMAIL_VIBRATION, true)) }
    var ringtoneUri by remember { mutableStateOf(prefs.getString(PreferenceManager.KEY_VOICEMAIL_RINGTONE, null)) }

    LaunchedEffect(Unit) {
        if (voicemailNumber.isEmpty()) {
            val detected = getSystemVoicemailNumber(context)
            if (!detected.isNullOrEmpty()) {
                voicemailNumber = detected
                prefs.setString(PreferenceManager.KEY_VOICEMAIL_NUMBER, detected)
            }
        }
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            ringtoneUri = when {
                uri == null -> ""
                RingtoneManager.isDefault(uri) -> null
                else -> uri.toString()
            }
            prefs.setString(PreferenceManager.KEY_VOICEMAIL_RINGTONE, ringtoneUri)
            VvmNotifier(context).ensureChannel()
        }
    }

    val defaultRingtoneLabel = stringResource(R.string.voicemail_ringtone_default)
    val customRingtoneLabel = stringResource(R.string.voicemail_ringtone_custom)
    val noRingtoneLabel = stringResource(R.string.voicemail_ringtone_none)
    val currentRingtoneName = remember(ringtoneUri, defaultRingtoneLabel, customRingtoneLabel, noRingtoneLabel) {
        if (ringtoneUri == null) defaultRingtoneLabel
        else if (ringtoneUri!!.isEmpty()) noRingtoneLabel
        else {
            try {
                RingtoneManager.getRingtone(context, Uri.parse(ringtoneUri))?.getTitle(context) ?: customRingtoneLabel
            } catch (_: Exception) {
                customRingtoneLabel
            }
        }
    }

    RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = stringResource(R.string.settings_voicemail_title),
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            padding.calculateBottomPadding()
        )
        val scrollState = rememberScrollState()
        ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(scrollModifier)
                    .padding(horizontal = 16.dp)
                    .padding(
                        top = padding.calculateTopPadding() + 12.dp,
                        bottom = navBarBottom + 24.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingsSearchEntryPoint(navigator = navigator)

                // ── Section 1: Carrier Settings ──────────────────────────────
                RivoAnimatedSection(delayMs = 0L) {
                    Column {
                        RivoSectionHeader(stringResource(R.string.settings_voicemail_carrier_settings))
                        RivoExpressiveCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                OutlinedTextField(
                                    value = voicemailNumber,
                                    onValueChange = {
                                        voicemailNumber = it
                                        prefs.setString(PreferenceManager.KEY_VOICEMAIL_NUMBER, it)
                                    },
                                    label = { Text(stringResource(R.string.settings_voicemail_number)) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .settingsSearchHighlight("voicemail_number", highlightedKey) { highlightedKey = null },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    trailingIcon = {
                                        IconButton(onClick = {
                                            val detected = getSystemVoicemailNumber(context)
                                            if (!detected.isNullOrEmpty()) {
                                                voicemailNumber = detected
                                                prefs.setString(PreferenceManager.KEY_VOICEMAIL_NUMBER, detected)
                                            }
                                        }) {
                                            Icon(
                                                imageVector = Icons.Outlined.SimCard,
                                                contentDescription = stringResource(R.string.content_desc_auto_detect_sim)
                                            )
                                        }
                                    }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.settings_voicemail_number_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            RivoListItem(
                                headline = stringResource(R.string.settings_voicemail_call_voicemail),
                                supporting = stringResource(R.string.settings_voicemail_call_voicemail_supporting),
                                leadingIcon = Icons.Outlined.Voicemail,
                                iconContainerColor = VmColorBlue,
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    val num = voicemailNumber.ifEmpty { "voicemail:" }
                                    makeCall(context, num)
                                }
                            )
                        }
                    }
                }

                // ── Section 2: Notifications ─────────────────────────────────
                RivoAnimatedSection(delayMs = 50L) {
                    val selectRingtoneLabel = stringResource(R.string.settings_voicemail_select_notification_ringtone)
                    Column {
                        RivoSectionHeader(stringResource(R.string.settings_voicemail_notifications_header))
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = stringResource(R.string.settings_voicemail_ringtone),
                                supporting = currentRingtoneName,
                                leadingIcon = Icons.Outlined.Notifications,
                                iconContainerColor = VmColorPurple,
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("voicemail_ringtone", highlightedKey) { highlightedKey = null },
                                onClick = {
                                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, selectRingtoneLabel)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                                        putExtra(
                                            RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                                            when (val current = ringtoneUri) {
                                                null -> Settings.System.DEFAULT_NOTIFICATION_URI
                                                "" -> null
                                                else -> Uri.parse(current)
                                            }
                                        )
                                    }
                                    ringtonePickerLauncher.launch(intent)
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            RivoSwitchListItem(
                                headline = stringResource(R.string.settings_voicemail_vibration),
                                supporting = stringResource(R.string.settings_voicemail_vibration_supporting),
                                leadingIcon = Icons.Outlined.Vibration,
                                iconContainerColor = VmColorAmber,
                                checked = vibrationEnabled,
                                modifier = Modifier.settingsSearchHighlight("voicemail_vibration", highlightedKey) { highlightedKey = null },
                                onCheckedChange = {
                                    vibrationEnabled = it
                                    prefs.setBoolean(PreferenceManager.KEY_VOICEMAIL_VIBRATION, it)
                                    VvmNotifier(context).ensureChannel()
                                }
                            )
                        }
                    }
                }

                // ── Section 3: Visual Voicemail ──────────────────────────────
                RivoAnimatedSection(delayMs = 100L) {
                    Column {
                        RivoSectionHeader(stringResource(R.string.settings_voicemail_visual_header))
                        RivoExpressiveCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_voicemail_visual_description),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.settings_voicemail_visual_experimental),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            CarrierSetupListItem(
                                headline = stringResource(R.string.settings_voicemail_visual_setup),
                                supporting = stringResource(R.string.settings_voicemail_visual_setup_supporting),
                                iconContainerColor = VmColorTeal,
                                modifier = Modifier.settingsSearchHighlight("voicemail_visual_setup", highlightedKey) { highlightedKey = null }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            RivoListItem(
                                headline = stringResource(R.string.voicemail_copy_diagnostics),
                                supporting = stringResource(R.string.voicemail_copy_diagnostics_supporting),
                                leadingIcon = Icons.Outlined.ContentCopy,
                                iconContainerColor = VmColorIndigo,
                                trailingStartContent = if (diagnostics.inProgress) {
                                    {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.2.dp
                                        )
                                    }
                                } else null,
                                onClick = diagnostics.copy
                            )
                        }
                    }
                }
            }
        }
    }
}
