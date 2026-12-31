/*
 * ShizuCallRecorder: FOSS Call recording powered through ADB/Shizuku!
 *  Copyright (C) 2026-present kitsumed (Med)
 *  This software is licensed under the GNU General Public License v3 or later, with additional terms as permitted under Section 7.
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.coolappstore.evercallrecorder.by.svhp.ui.screens

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coolappstore.evercallrecorder.by.svhp.R
import com.coolappstore.evercallrecorder.by.svhp.data.AppPreferences
import com.coolappstore.evercallrecorder.by.svhp.integrations.root.RootConnectionManager
import com.coolappstore.evercallrecorder.by.svhp.integrations.shizuku.ShizukuConnectionManager
import com.coolappstore.evercallrecorder.by.svhp.onboarding.OnboardingStatus
import com.coolappstore.evercallrecorder.by.svhp.system.openAppSettings
import com.coolappstore.evercallrecorder.by.svhp.ui.common.StorageLocationDialog
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.ShizucallrecorderTheme
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledRadius
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledShape
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rememberRecorderAppRoundness
import com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.PermissionsViewModel
import kotlin.system.exitProcess

@Composable
fun PermissionsScreen(
    status: OnboardingStatus.Status,
    onPermissionGranted: () -> Unit,
    onSkip: () -> Unit = onPermissionGranted,
    modifier: Modifier = Modifier,
    viewModel: PermissionsViewModel = viewModel()
) {
    val activityContext = LocalContext.current
    var showStorageChoiceDialog by remember { mutableStateOf(false) }

    val permissionRequestLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { result ->
        if (!result) activityContext.openAppSettings()
        onPermissionGranted()
    }
    val folderPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            activityContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            AppPreferences(activityContext).apply {
                setRecordingFolderUri(uri)
                setStorageMode(AppPreferences.StorageMode.SAF_FOLDER)
            }
        }
        onPermissionGranted()
    }

    if (status.privilegeMode == AppPreferences.PrivilegeMode.SHIZUKU &&
        status.shizukuPermissionGranted &&
        ShizukuConnectionManager.hasPermission(activityContext)
    ) {
        if (ShizukuConnectionManager.isAvailable()) {
            val requiredPermissions = listOf(Manifest.permission.CAPTURE_AUDIO_OUTPUT)
            val missingPermissions = requiredPermissions.filter { !ShizukuConnectionManager.checkServerPermission(it) }
            if (missingPermissions.isNotEmpty()) {
                val cleanPermissionsString = missingPermissions.joinToString("\n") { it.substringAfterLast(".") }
                val dialogMessage = activityContext.getString(R.string.general_system_limitation_message, cleanPermissionsString)
                AlertDialog.Builder(activityContext)
                    .setTitle(R.string.general_system_limitation)
                    .setMessage(dialogMessage)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setCancelable(false)
                    .setPositiveButton("Exit") { _, _ -> exitProcess(0) }
                    .show()
            }
        }
    }

    // Check cached/existing root grant asynchronously when Root mode is selected
    LaunchedEffect(status.privilegeMode) {
        if (status.privilegeMode == AppPreferences.PrivilegeMode.ROOT && !status.rootGranted) {
            if (RootConnectionManager.checkAndRequestRoot()) {
                onPermissionGranted()
            }
        }
    }

    val grantAccess = {
        viewModel.onGrantAccess(
            status = status,
            onPermissionGranted = onPermissionGranted,
            requestRuntimePermission = { permission -> permissionRequestLauncher.launch(permission) },
            showStorageChoice = { showStorageChoiceDialog = true },
        )
    }

    // Auto-pop next permission when Shizuku/Root is ready and a runtime permission is still missing
    val privilegeReady = when (status.privilegeMode) {
        AppPreferences.PrivilegeMode.ROOT -> status.rootGranted
        AppPreferences.PrivilegeMode.SHIZUKU -> status.shizukuRunning && status.shizukuPermissionGranted
    }
    val autoGrantable = privilegeReady &&
        (!status.notificationsGranted || !status.contactsGranted ||
         !status.phoneStateGranted   || !status.callLogGranted ||
         !status.storageSelected)

    LaunchedEffect(status) {
        if (autoGrantable) {
            grantAccess()
        }
    }

    PermissionsContent(
        status = status,
        onGrantAccessButtonClick = grantAccess,
        onBatteryRowClick = { viewModel.openBatteryOptimizationSettings() },
        onModeSelected = { mode ->
            AppPreferences(activityContext).setPrivilegeMode(mode)
            onPermissionGranted()
        },
        onSkipButtonClick = onSkip,
        modifier = modifier
    )

    if (showStorageChoiceDialog) {
        StorageLocationDialog(
            onChooseFolder = {
                showStorageChoiceDialog = false
                folderPickerLauncher.launch(null)
            },
            onChoosePrivate = {
                AppPreferences(activityContext).setStorageMode(AppPreferences.StorageMode.PRIVATE)
                showStorageChoiceDialog = false
                onPermissionGranted()
            },
            onDismiss = { showStorageChoiceDialog = false }
        )
    }
}

@Composable
fun PermissionsContent(
    status: OnboardingStatus.Status,
    onGrantAccessButtonClick: () -> Unit,
    onBatteryRowClick: () -> Unit = {},
    onModeSelected: (AppPreferences.PrivilegeMode) -> Unit = {},
    onSkipButtonClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val primary       = MaterialTheme.colorScheme.primary
    val primaryCont   = MaterialTheme.colorScheme.primaryContainer
    val secondaryCont = MaterialTheme.colorScheme.secondaryContainer
    val tertiaryCont  = MaterialTheme.colorScheme.tertiaryContainer
    val onPrimaryCont = MaterialTheme.colorScheme.onPrimaryContainer
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val privilegeReady = when (status.privilegeMode) {
        AppPreferences.PrivilegeMode.ROOT -> status.rootGranted
        AppPreferences.PrivilegeMode.SHIZUKU -> status.shizukuRunning && status.shizukuPermissionGranted
    }
    val grantedCount = listOf(
        privilegeReady,
        status.notificationsGranted, status.contactsGranted,
        status.phoneStateGranted,    status.callLogGranted,
        status.storageSelected
    ).count { it }
    val totalCount = 6

    val animatedProgress by animateFloatAsState(
        targetValue = grantedCount.toFloat() / totalCount,
        animationSpec = tween(600),
        label = "progress"
    )

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isLandscape) Modifier.verticalScroll(rememberScrollState()) else Modifier)
        ) {

            // ── Hero header ────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isLandscape) Modifier.wrapContentHeight().defaultMinSize(minHeight = 110.dp)
                        else Modifier.height(210.dp)
                    )
                    .clip(
                        RoundedCornerShape(
                            bottomStart = recorderScaledRadius(rememberRecorderAppRoundness(), 28f),
                            bottomEnd = recorderScaledRadius(rememberRecorderAppRoundness(), 28f)
                        )
                    )
                    .background(
                        Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to primaryCont,
                                0.5f to secondaryCont,
                                1.0f to tertiaryCont
                            )
                        )
                    )
            ) {
                // — Decorative expressive shapes with continuous rotation —
                val bannerTransition = rememberInfiniteTransition(label = "permBannerRot")
                val rotCw by bannerTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Restart),
                    label = "rotCw"
                )
                val rotCcw by bannerTransition.animateFloat(
                    initialValue = 360f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(tween(28000, easing = LinearEasing), RepeatMode.Restart),
                    label = "rotCcw"
                )
                val cookie9Shape = remember { recorderScallopShape(9, 0.80f) }
                val cloverShape = remember { recorderScallopShape(4, 0.72f) }
                val sunnyShape = remember { recorderScallopShape(12, 0.82f) }

                // Large scalloped ring top-right
                Box(
                    Modifier
                        .size(130.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 36.dp, y = (-36).dp)
                        .graphicsLayer { rotationZ = rotCw }
                        .clip(sunnyShape)
                        .background(onPrimaryCont.copy(alpha = 0.11f))
                )
                // Medium cookie top-right inner
                Box(
                    Modifier
                        .size(72.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 10.dp, y = (-4).dp)
                        .graphicsLayer { rotationZ = rotCcw }
                        .clip(cookie9Shape)
                        .background(primary.copy(alpha = 0.18f))
                )
                // Large clover bottom-left
                Box(
                    Modifier
                        .size(110.dp)
                        .align(Alignment.BottomStart)
                        .offset(x = (-32).dp, y = 32.dp)
                        .graphicsLayer { rotationZ = rotCcw }
                        .clip(cloverShape)
                        .background(onPrimaryCont.copy(alpha = 0.10f))
                )
                // Small accent cookie bottom-left inner
                Box(
                    Modifier
                        .size(50.dp)
                        .align(Alignment.BottomStart)
                        .offset(x = (-8).dp, y = 8.dp)
                        .graphicsLayer { rotationZ = rotCw }
                        .clip(cookie9Shape)
                        .background(primary.copy(alpha = 0.16f))
                )
                // Floating scalloped dot centre-right
                Box(
                    Modifier
                        .size(22.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = (-28).dp, y = (-20).dp)
                        .graphicsLayer { rotationZ = rotCw }
                        .clip(cookie9Shape)
                        .background(onPrimaryCont.copy(alpha = 0.24f))
                )
                // Floating scalloped dot top-left
                Box(
                    Modifier
                        .size(16.dp)
                        .offset(x = 28.dp, y = 32.dp)
                        .graphicsLayer { rotationZ = rotCcw }
                        .clip(cloverShape)
                        .background(onPrimaryCont.copy(alpha = 0.20f))
                )

                if (onSkipButtonClick != null) {
                    Surface(
                        onClick = onSkipButtonClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .zIndex(2f),
                        shape = recorderScaledShape(rememberRecorderAppRoundness(), 16f),
                        color = Color.White.copy(alpha = 0.18f),
                        contentColor = onPrimaryCont
                    ) {
                        Text(
                            text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permissions_skip),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .then(if (isLandscape) Modifier.fillMaxWidth() else Modifier.fillMaxSize())
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = if (isLandscape) 14.dp else 20.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    // Expressive scalloped icon badge
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(cookie9Shape)
                            .background(onPrimaryCont.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Shield, null, tint = onPrimaryCont, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permissions_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = onPrimaryCont,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permissions_intro),
                        style = MaterialTheme.typography.bodySmall,
                        color = onPrimaryCont.copy(alpha = 0.78f),
                        lineHeight = 16.sp
                    )
                }
            }

            // ── Progress strip ─────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Setup Progress"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Text("$grantedCount / $totalCount", style = MaterialTheme.typography.labelMedium, color = primary, fontWeight = FontWeight.Bold)
                }
                RecorderWavyProgressIndicator(
                    progress = animatedProgress,
                    color = primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth().height(12.dp)
                )
            }

            // ── Permission rows ────────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .then(if (isLandscape) Modifier else Modifier.weight(1f).verticalScroll(rememberScrollState()))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrivilegeModeSelector(
                    selectedMode = status.privilegeMode,
                    onModeSelected = onModeSelected
                )
                if (status.privilegeMode == AppPreferences.PrivilegeMode.ROOT) {
                    PermissionRow(
                        icon = Icons.Outlined.AdminPanelSettings,
                        label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_root_label),
                        description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_root_description),
                        granted = status.rootGranted,
                        statusOverride = if (!status.rootGranted) {
                            com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_root_not_granted)
                        } else null
                    )
                } else {
                    PermissionRow(
                        icon = Icons.Outlined.DeveloperMode,
                        label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_shizuku_label),
                        description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_shizuku_description),
                        granted = status.shizukuRunning && status.shizukuPermissionGranted,
                        statusOverride = when {
                            !status.shizukuRunning           -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_shizuku_not_running)
                            !status.shizukuPermissionGranted -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permissions_status_required)
                            else                             -> null
                        }
                    )
                }
                PermissionRow(Icons.Outlined.Notifications,       com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_notifications_label), com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_notifications_description), status.notificationsGranted)
                PermissionRow(Icons.Outlined.Contacts,            com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_contacts_label),      com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_contacts_description),      status.contactsGranted)
                PermissionRow(Icons.Outlined.Phone,               com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_phone_state_label),   com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_phone_state_description),   status.phoneStateGranted)
                PermissionRow(Icons.Outlined.History,             com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_call_log_label),      com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_call_log_description),      status.callLogGranted)
                PermissionRow(
                    icon = Icons.Outlined.BatteryChargingFull,
                    label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_battery_label),
                    description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_battery_description),
                    granted = status.batteryExempted,
                    statusOverride = if (!status.batteryExempted) "Optional" else null,
                    isOptional = !status.batteryExempted,
                    onClick = if (!status.batteryExempted) onBatteryRowClick else null
                )
                PermissionRow(Icons.Outlined.FolderOpen,          com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_recording_folder_label), com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_storage_description),     status.storageSelected)
            }

            // ── Action button ──────────────────────────────────────────────────
            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Button(
                        onClick = onGrantAccessButtonClick,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                    ) {
                        val isShizukuNotRunning = status.privilegeMode == AppPreferences.PrivilegeMode.SHIZUKU && !status.shizukuRunning
                        val icon = when {
                            status.isComplete()   -> Icons.Outlined.Check
                            isShizukuNotRunning   -> Icons.Outlined.OpenInNew
                            else                  -> Icons.Outlined.LockOpen
                        }
                        Icon(icon, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                status.isComplete() -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.general_continue)
                                isShizukuNotRunning -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_shizuku_open)
                                else                -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permissions_grant_access)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivilegeModeSelector(
    selectedMode: AppPreferences.PrivilegeMode,
    onModeSelected: (AppPreferences.PrivilegeMode) -> Unit
) {
    val roundness = rememberRecorderAppRoundness()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PrivilegeModeCard(
            title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_mode_shizuku),
            subtitle = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_mode_shizuku_desc),
            icon = Icons.Outlined.DeveloperMode,
            selected = selectedMode == AppPreferences.PrivilegeMode.SHIZUKU,
            shape = recorderScaledShape(roundness, 16f),
            onClick = { onModeSelected(AppPreferences.PrivilegeMode.SHIZUKU) },
            modifier = Modifier.weight(1f)
        )
        PrivilegeModeCard(
            title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_mode_root),
            subtitle = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.permission_mode_root_desc),
            icon = Icons.Outlined.AdminPanelSettings,
            selected = selectedMode == AppPreferences.PrivilegeMode.ROOT,
            shape = recorderScaledShape(roundness, 16f),
            onClick = { onModeSelected(AppPreferences.PrivilegeMode.ROOT) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PrivilegeModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val border = if (selected) BorderStroke(1.5.dp, primary) else null

    Surface(
        shape = shape,
        color = containerColor,
        border = border,
        modifier = modifier.clip(shape).clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = contentColor)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.75f))
            }
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    label: String,
    description: String,
    granted: Boolean,
    statusOverride: String? = null,
    isOptional: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val primary      = MaterialTheme.colorScheme.primary
    val error        = MaterialTheme.colorScheme.error
    val onSurface    = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val isLight      = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
    val grantedAccent = if (isLight) Color(0xFF2E7D32) else Color(0xFF81C784)
    val grantedContainer = if (isLight) Color(0xFFD9F0DD) else Color(0xFF1D3B22)
    val grantedBadgeBg = if (isLight) Color(0xFFBBE3C2) else Color(0xFF2B5432)

    val bgColor by animateColorAsState(
        targetValue = when {
            granted -> grantedContainer
            isOptional -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            else -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f)
        },
        animationSpec = tween(400), label = "bg"
    )
    val iconBgColor by animateColorAsState(
        targetValue = when {
            granted -> grantedBadgeBg
            isOptional -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.errorContainer
        },
        animationSpec = tween(400), label = "iconBg"
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            granted -> grantedAccent
            isOptional -> onSurfaceVar
            else -> error
        },
        animationSpec = tween(400), label = "iconTint"
    )
    val density = androidx.compose.ui.platform.LocalDensity.current
    val ampPx = remember(density) { with(density) { 2.5.dp.toPx() } }
    val rowShape = remember(ampPx) { recorderWavyPillShape(waves = 8, amplitudePx = ampPx) }
    val badgeShape = remember { recorderScallopShape(9, 0.80f) }

    Surface(
        shape = rowShape,
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(42.dp).clip(badgeShape).background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = onSurface)
                Text(description, style = MaterialTheme.typography.bodySmall, color = onSurfaceVar, lineHeight = 15.sp)
            }
            val badgeTint = when {
                granted -> grantedAccent
                isOptional -> onSurfaceVar
                else -> error
            }
            Surface(
                shape = CircleShape,
                color = badgeTint.copy(alpha = if (granted) 0.16f else 0.14f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        if (granted) Icons.Filled.CheckCircle else Icons.Outlined.ErrorOutline,
                        null, tint = badgeTint, modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = statusOverride ?: if (granted) "Granted" else "Required",
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeTint,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun recorderScallopShape(lobes: Int, innerRatio: Float): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val maxR = minOf(cx, cy)
    val steps = lobes * 16
    for (i in 0..steps) {
        val t = (i.toFloat() / steps) * (2f * PI.toFloat())
        val wave = (1f + cos(lobes * t)) * 0.5f
        val r = maxR * (innerRatio + (1f - innerRatio) * wave)
        val x = cx + r * cos(t)
        val y = cy + r * sin(t)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun recorderWavyPillShape(waves: Int = 8, amplitudePx: Float): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val r = h / 2f
    val amp = amplitudePx.coerceAtMost(h * 0.12f)
    val flatStart = r.coerceAtMost(w * 0.3f)
    val flatEnd = (w - r).coerceAtLeast(flatStart)
    val span = (flatEnd - flatStart).coerceAtLeast(1f)
    val steps = (waves * 10).coerceAtLeast(24)

    moveTo(flatStart, amp)
    for (i in 1..steps) {
        val frac = i.toFloat() / steps
        val x = flatStart + span * frac
        val y = amp * (1f - cos(frac * waves * 2f * PI.toFloat())) * 0.5f
        lineTo(x, y)
    }
    // Right semicircle
    for (i in 1..16) {
        val a = -PI.toFloat() / 2f + (i.toFloat() / 16f) * PI.toFloat()
        lineTo(flatEnd + r * cos(a), h / 2f + (h / 2f - amp) * sin(a))
    }
    for (i in 1..steps) {
        val frac = i.toFloat() / steps
        val x = flatEnd - span * frac
        val y = h - amp * (1f - cos(frac * waves * 2f * PI.toFloat())) * 0.5f
        lineTo(x, y)
    }
    // Left semicircle
    for (i in 1..16) {
        val a = PI.toFloat() / 2f + (i.toFloat() / 16f) * PI.toFloat()
        lineTo(flatStart + r * cos(a), h / 2f + (h / 2f - amp) * sin(a))
    }
    close()
}

@Composable
private fun RecorderWavyProgressIndicator(
    progress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f
        val strokeW = 5.dp.toPx()
        val amp = (h - strokeW) * 0.35f
        val waves = 9f
        val steps = 120

        val trackPath = Path()
        for (i in 0..steps) {
            val frac = i.toFloat() / steps
            val x = w * frac
            val y = cy + amp * sin(frac * waves * 2f * PI.toFloat())
            if (i == 0) trackPath.moveTo(x, y) else trackPath.lineTo(x, y)
        }
        drawPath(trackPath, color = trackColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))

        val clamped = progress.coerceIn(0f, 1f)
        if (clamped > 0.005f) {
            val activeSteps = (steps * clamped).toInt().coerceAtLeast(1)
            val activePath = Path()
            for (i in 0..activeSteps) {
                val frac = (i.toFloat() / activeSteps) * clamped
                val x = w * frac
                val y = cy + amp * sin(frac * waves * 2f * PI.toFloat())
                if (i == 0) activePath.moveTo(x, y) else activePath.lineTo(x, y)
            }
            drawPath(activePath, color = color, style = Stroke(width = strokeW, cap = StrokeCap.Round))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PermissionsScreenPreview() {
    ShizucallrecorderTheme(darkTheme = false) {
        PermissionsContent(
            status = OnboardingStatus.Status(
                disclaimerAccepted = true, notificationsGranted = false, contactsGranted = true,
                phoneStateGranted = false, callLogGranted = false, batteryExempted = false,
                storageSelected = false, shizukuRunning = false, shizukuPermissionGranted = false
            ),
            onGrantAccessButtonClick = {}
        )
    }
}
