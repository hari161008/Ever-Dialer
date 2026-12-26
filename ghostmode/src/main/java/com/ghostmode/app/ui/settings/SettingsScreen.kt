package com.ghostmode.app.ui.settings

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Troubleshoot
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material.icons.automirrored.outlined.ViewQuilt
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ghostmode.app.R
import com.ghostmode.app.service.WorkProfileService
import com.ghostmode.app.ui.Format
import com.ghostmode.app.ui.MainViewModel
import com.ghostmode.app.ui.components.CodeBlock
import com.ghostmode.app.ui.components.ScreenPadding
import com.ghostmode.app.ui.components.SectionHeader
import com.ghostmode.app.ui.components.SettingsGroup
import com.ghostmode.app.ui.components.SettingsRow
import com.ghostmode.app.ui.components.SwitchRow
import com.ghostmode.app.ui.components.rememberCopyToClipboard
import com.ghostmode.app.automation.AutomationReceiver
import com.ghostmode.app.ui.home.requestIgnoreBatteryOptimizations
import com.ghostmode.app.ui.home.startActivitySafely
import com.ghostmode.app.widget.GhostWidgetProvider

@Composable
fun SettingsScreen(
    vm: MainViewModel,
    contentPadding: PaddingValues,
    onNotificationToggle: (Boolean) -> Unit,
    onEditSchedule: () -> Unit,
    onAddTile: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenLog: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenAbout: () -> Unit,
    showTitle: Boolean = true
) {
    val context = LocalContext.current
    val notificationEnabled by vm.notificationEnabled.collectAsStateWithLifecycle()
    val schedules by vm.schedules.collectAsStateWithLifecycle()
    val automationEnabled by vm.automationEnabled.collectAsStateWithLifecycle()
    val workProfileTrigger by vm.workProfileTriggerEnabled.collectAsStateWithLifecycle()
    val systemStatus by vm.systemStatus.collectAsStateWithLifecycle()
    var showAutomationHelp by rememberSaveable { mutableStateOf(false) }
    // The authorization is a secret: do not put it in Compose's saved-instance-state Bundle.
    val supportsShizukuAutoStart = remember { vm.supportsShizukuAutoStart() }
    var shizukuAuth by remember { mutableStateOf("") }
    var shizukuAuthSaved by rememberSaveable { mutableStateOf(vm.hasShizukuAutoStartAuth()) }
    var shizukuAuthSaveFailed by rememberSaveable { mutableStateOf(false) }

    val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
    val peachTint = if (isLight) Color(0xFFD9644A) else Color(0xFFFFB59D)
    val greenTint = if (isLight) Color(0xFF2E6B52) else Color(0xFF8CD9B8)
    val blueTint = if (isLight) Color(0xFF3362B5) else Color(0xFFA0C2FF)
    val amberTint = if (isLight) Color(0xFFB57614) else Color(0xFFFFCC80)
    val purpleTint = if (isLight) Color(0xFF6B4FA2) else Color(0xFFD0BCFF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showTitle) {
            Text(
                stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
        }

        SectionHeader(
            text = stringResource(R.string.settings_section_mode),
            dotColor = if (isLight) Color(0xFFE58C72) else MaterialTheme.colorScheme.tertiary
        )
        SettingsGroup {
            SwitchRow(
                icon = Icons.Outlined.Notifications,
                title = stringResource(R.string.settings_notification),
                summary = stringResource(R.string.settings_notification_summary),
                checked = notificationEnabled,
                iconTint = peachTint,
                onCheckedChange = onNotificationToggle
            )
            SettingsRow(
                icon = Icons.Outlined.Schedule,
                title = stringResource(R.string.schedule_title),
                summary = Format.scheduleSummary(context, schedules, separator = Format.listSeparator(context))
                    ?: stringResource(R.string.value_off),
                iconTint = greenTint,
                onClick = onEditSchedule
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SettingsRow(
                    icon = Icons.Outlined.Alarm,
                    title = stringResource(R.string.settings_exact_alarms),
                    summary = stringResource(if (systemStatus.canScheduleExact) R.string.value_allowed else R.string.settings_exact_alarms_denied),
                    iconTint = blueTint,
                    onClick = {
                        context.startActivitySafely(
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
                        )
                    }
                )
            }
            // Stays visible while on, so it can still be turned off after the work profile is removed.
            if (systemStatus.hasWorkProfile || workProfileTrigger) {
                SwitchRow(
                    icon = Icons.Outlined.Work,
                    title = stringResource(R.string.settings_work_profile),
                    summary = stringResource(R.string.settings_work_profile_summary),
                    checked = workProfileTrigger,
                    iconTint = purpleTint,
                    onCheckedChange = vm::setWorkProfileTriggerEnabled
                )
                if (workProfileTrigger) {
                    SettingsRow(
                        icon = Icons.Outlined.NotificationsOff,
                        title = stringResource(R.string.settings_work_profile_notification),
                        summary = stringResource(R.string.settings_work_profile_notification_summary),
                        iconTint = peachTint,
                        onClick = {
                            context.startActivitySafely(
                                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    .putExtra(Settings.EXTRA_CHANNEL_ID, WorkProfileService.CHANNEL_ID)
                            )
                        }
                    )
                }
            }
            SettingsRow(
                icon = Icons.Outlined.BatterySaver,
                title = stringResource(R.string.settings_battery),
                summary = stringResource(if (systemStatus.isBatteryExempt) R.string.value_unrestricted else R.string.settings_battery_restricted),
                iconTint = amberTint,
                onClick = { context.requestIgnoreBatteryOptimizations() }
            )
        }

        SectionHeader(stringResource(R.string.settings_section_automation))
        SettingsGroup {
            SwitchRow(
                icon = Icons.Outlined.Bolt,
                title = stringResource(R.string.settings_automation),
                summary = stringResource(R.string.settings_automation_summary),
                checked = automationEnabled,
                iconTint = purpleTint,
                onCheckedChange = vm::setAutomationEnabled
            )
            if (automationEnabled) {
                SettingsRow(
                    icon = Icons.Outlined.Code,
                    title = stringResource(R.string.settings_automation_help),
                    summary = stringResource(R.string.settings_automation_help_summary),
                    iconTint = blueTint,
                    onClick = { showAutomationHelp = true }
                )
            }
        }
        if (showAutomationHelp) {
            val copy = rememberCopyToClipboard()
            val code = automationHelpCode(context.packageName)
            AlertDialog(
                onDismissRequest = { showAutomationHelp = false },
                title = { Text(stringResource(R.string.settings_automation_help)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.automation_help_text), style = MaterialTheme.typography.bodyMedium)
                        CodeBlock(code)
                    }
                },
                confirmButton = { TextButton(onClick = { copy(code) }) { Text(stringResource(R.string.action_copy)) } },
                dismissButton = { TextButton(onClick = { showAutomationHelp = false }) { Text(stringResource(R.string.action_close)) } }
            )
        }

        if (supportsShizukuAutoStart) {
            SectionHeader(stringResource(R.string.settings_shizuku_auto_start))
            SettingsGroup {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(stringResource(R.string.settings_shizuku_auto_start_summary), style = MaterialTheme.typography.bodyMedium)
                    TextField(
                        value = shizukuAuth,
                        onValueChange = { shizukuAuth = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = CircleShape,
                        placeholder = { Text(stringResource(R.string.settings_shizuku_auth_label)) },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        )
                    )
                    Text(
                        stringResource(when {
                            shizukuAuthSaveFailed -> R.string.settings_shizuku_auth_save_failed
                            shizukuAuthSaved -> R.string.settings_shizuku_auth_saved
                            else -> R.string.settings_shizuku_auth_missing
                        }),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                shizukuAuthSaved = vm.saveShizukuAutoStartAuth(shizukuAuth)
                                shizukuAuthSaveFailed = !shizukuAuthSaved
                                shizukuAuth = ""
                            },
                            enabled = shizukuAuth.isNotBlank(),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLight) Color(0xFFF7B59C) else MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = if (isLight) Color(0xFF3E180B) else MaterialTheme.colorScheme.onTertiaryContainer,
                                disabledContainerColor = if (isLight) Color(0xFFF7B59C).copy(alpha = 0.72f) else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                                disabledContentColor = if (isLight) Color(0xFF3E180B).copy(alpha = 0.72f) else MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.5f)
                            )
                        ) { Text(stringResource(R.string.action_save)) }
                        FilledTonalButton(
                            onClick = {
                                vm.clearShizukuAutoStartAuth()
                                shizukuAuth = ""
                                shizukuAuthSaved = false
                                shizukuAuthSaveFailed = false
                            },
                            enabled = shizukuAuthSaved,
                            shape = CircleShape
                        ) { Text(stringResource(R.string.action_delete)) }
                    }
                }
            }
        }

        SectionHeader(stringResource(R.string.settings_section_quick))
        SettingsGroup {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                SettingsRow(
                    icon = Icons.AutoMirrored.Outlined.ViewQuilt,
                    title = stringResource(R.string.settings_add_tile),
                    summary = stringResource(R.string.settings_add_tile_summary),
                    iconTint = blueTint,
                    onClick = onAddTile
                )
            }
            SettingsRow(
                icon = Icons.Outlined.Widgets,
                title = stringResource(R.string.settings_widget),
                summary = stringResource(R.string.settings_widget_summary),
                iconTint = greenTint,
                onClick = {
                    val manager = AppWidgetManager.getInstance(context)
                    val provider = ComponentName(context, GhostWidgetProvider::class.java)
                    val pinned = manager != null &&
                        manager.isRequestPinAppWidgetSupported &&
                        manager.requestPinAppWidget(provider, null, null)
                    if (!pinned) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.settings_widget_summary),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }

        SectionHeader(stringResource(R.string.settings_section_tools))
        SettingsGroup {
            SettingsRow(Icons.Outlined.Troubleshoot, stringResource(R.string.diagnostics_title), stringResource(R.string.settings_diagnostics_summary), onOpenDiagnostics, iconTint = peachTint)
            SettingsRow(Icons.Outlined.Terminal, stringResource(R.string.log_title), stringResource(R.string.settings_log_summary), onOpenLog, iconTint = purpleTint)
            SettingsRow(Icons.Outlined.BarChart, stringResource(R.string.stats_title), stringResource(R.string.settings_stats_summary), onOpenStats, iconTint = blueTint)
        }

        SectionHeader(stringResource(R.string.settings_section_about))
        SettingsGroup {
            SettingsRow(
                icon = Icons.Outlined.Info,
                title = stringResource(R.string.about_title),
                summary = stringResource(R.string.about_version, com.ghostmode.app.BuildConfig.VERSION_NAME),
                iconTint = greenTint,
                onClick = onOpenAbout
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** What to type into Tasker, Automate or MacroDroid; not translated, these are literal values. */
private fun automationHelpCode(packageName: String): String = """
    |Package: $packageName
    |Action: ${AutomationReceiver.ACTION_TURN_ON}
    |        ${AutomationReceiver.ACTION_TURN_OFF}
    |        ${AutomationReceiver.ACTION_TOGGLE}
    |Timer (optional, pick one):
    |  ${AutomationReceiver.EXTRA_MINUTES} = 60  (or 1.5)
    |  ${AutomationReceiver.EXTRA_SECONDS} = 90
    |  ${AutomationReceiver.EXTRA_UNTIL} = Unix time, s or ms
    |
    |adb shell am broadcast -p $packageName \
    |  -a ${AutomationReceiver.ACTION_TURN_ON} --ei ${AutomationReceiver.EXTRA_MINUTES} 60
""".trimMargin()
