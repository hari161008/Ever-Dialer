package com.supernova.networkswitch.presentation.ui.composable

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.supernova.networkswitch.domain.model.AppAutomationMode
import com.supernova.networkswitch.domain.model.AutomationMode
import com.supernova.networkswitch.presentation.ui.components.LocalNetworkSwitchCornerRadius
import com.supernova.networkswitch.presentation.ui.components.nsCardShape
import com.supernova.networkswitch.presentation.ui.components.nsPillShape
import com.supernova.networkswitch.presentation.ui.components.nsScaledShape
import com.supernova.networkswitch.presentation.ui.components.nsTr
import com.supernova.networkswitch.util.InstalledAppsProvider
import com.supernova.networkswitch.util.LaunchableAppInfo

/**
 * A pair of radio buttons for choosing between "Mode A" and "Mode B", used by every
 * automation rule below.
 */
@Composable
fun ModeABSelector(
    label: String,
    selected: AutomationMode,
    onSelected: (AutomationMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = nsPillShape()
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = nsTr(label),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val modeAInteractionSource = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .clip(pillShape)
                    .clickable(
                        interactionSource = modeAInteractionSource,
                        indication = null,
                        onClick = { onSelected(AutomationMode.MODE_A) }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected == AutomationMode.MODE_A,
                    onClick = { onSelected(AutomationMode.MODE_A) }
                )
                Text(text = nsTr("Mode A"), style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(modifier = Modifier.width(16.dp))
            val modeBInteractionSource = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .clip(pillShape)
                    .clickable(
                        interactionSource = modeBInteractionSource,
                        indication = null,
                        onClick = { onSelected(AutomationMode.MODE_B) }
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected == AutomationMode.MODE_B,
                    onClick = { onSelected(AutomationMode.MODE_B) }
                )
                Text(text = nsTr("Mode B"), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Section header row shared by the three automation cards below. */
@Composable
private fun AutomationCardHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, nsPillShape()),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = nsTr(title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = nsTr(subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = enabled, onCheckedChange = onEnabledChange)
    }
}

/**
 * "Switch Based On Screen State" — off by default. When on, shows two independent Mode A / Mode B
 * pickers: one for when the screen is off, one for when it's on.
 */
@Composable
fun ScreenStateAutomationCard(
    enabled: Boolean,
    screenOffMode: AutomationMode,
    screenOnMode: AutomationMode,
    onEnabledChange: (Boolean) -> Unit,
    onScreenOffModeChange: (AutomationMode) -> Unit,
    onScreenOnModeChange: (AutomationMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = nsCardShape(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            AutomationCardHeader(
                icon = Icons.Filled.PhoneAndroid,
                title = "Switch Based On Screen State",
                subtitle = "Automatically switch modes when the screen turns on or off",
                enabled = enabled,
                onEnabledChange = onEnabledChange
            )

            if (enabled) {
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    shape = nsScaledShape(16f),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ModeABSelector(
                            label = "When screen is off",
                            selected = screenOffMode,
                            onSelected = onScreenOffModeChange
                        )
                        ModeABSelector(
                            label = "When screen is on",
                            selected = screenOnMode,
                            onSelected = onScreenOnModeChange
                        )
                    }
                }
            }
        }
    }
}

/**
 * "Switch based on Battery Saver state" — off by default. When on, shows a single Mode A / Mode B
 * picker applied whenever Battery Saver is turned on.
 */
@Composable
fun BatterySaverAutomationCard(
    enabled: Boolean,
    mode: AutomationMode,
    onEnabledChange: (Boolean) -> Unit,
    onModeChange: (AutomationMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = nsCardShape(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            AutomationCardHeader(
                icon = Icons.Filled.BatterySaver,
                title = "Switch based on Battery Saver state",
                subtitle = "Automatically switch mode whenever Battery Saver turns on",
                enabled = enabled,
                onEnabledChange = onEnabledChange
            )

            if (enabled) {
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    shape = nsScaledShape(16f),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ModeABSelector(
                            label = "When Battery Saver is on",
                            selected = mode,
                            onSelected = onModeChange
                        )
                    }
                }
            }
        }
    }
}

/**
 * "Switch Based On App Launched" — off by default. When on, shows an app picker: for every
 * launchable app, a None / Mode A / Mode B segmented selector. Requires the special "Usage
 * Access" permission to detect which app is currently open.
 */
@Composable
fun AppLaunchAutomationCard(
    enabled: Boolean,
    hasUsageAccess: Boolean,
    isLoadingApps: Boolean,
    apps: List<LaunchableAppInfo>,
    appModes: Map<String, AppAutomationMode>,
    onEnabledChange: (Boolean) -> Unit,
    onGrantUsageAccessClick: () -> Unit,
    onAppModeChange: (packageName: String, mode: AppAutomationMode) -> Unit,
    onPickerOpen: () -> Unit = {},
    onNavigateToPicker: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val configuredCount = remember(appModes) { appModes.count { it.value != AppAutomationMode.NONE } }
    var showPicker by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = nsCardShape(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            AutomationCardHeader(
                icon = Icons.Filled.Apps,
                title = "Switch Based On App Launched",
                subtitle = "Automatically switch mode when a chosen app is opened",
                enabled = enabled,
                onEnabledChange = onEnabledChange
            )

            if (enabled) {
                Spacer(modifier = Modifier.height(16.dp))

                if (!hasUsageAccess) {
                    Surface(
                        shape = nsScaledShape(16f),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = nsTr("Usage Access required"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = nsTr("This app needs Usage Access permission to detect which app is currently open."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FilledTonalButton(onClick = onGrantUsageAccessClick, shape = nsScaledShape(14f)) {
                                Text(nsTr("Grant Usage Access"))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Surface(
                    shape = nsScaledShape(16f),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth().clickable {
                        onPickerOpen()
                        if (onNavigateToPicker != null) {
                            onNavigateToPicker()
                        } else {
                            showPicker = true
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = nsTr("Select Apps"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = nsTr(
                                    if (isLoadingApps && apps.isEmpty()) "Loading apps…"
                                    else if (configuredCount == 0) "No apps configured yet"
                                    else "$configuredCount app${if (configuredCount == 1) "" else "s"} configured"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isLoadingApps && apps.isEmpty()) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Select apps",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPicker && enabled) {
        AppPickerDialog(
            apps = apps,
            appModes = appModes,
            isLoading = isLoadingApps,
            onAppModeChange = onAppModeChange,
            onDismiss = { showPicker = false }
        )
    }
}

/**
 * Full-page Ever Dialer-styled app picker for "Switch Based On App Launched".
 * Uses lazy per-row icon loading so the list renders immediately.
 */
@Composable
fun NetworkSwitchAppPickerPage(
    apps: List<LaunchableAppInfo>,
    appModes: Map<String, AppAutomationMode>,
    isLoading: Boolean,
    onAppModeChange: (packageName: String, mode: AppAutomationMode) -> Unit,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filteredApps = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter {
            it.appName.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }
    val configuredCount = remember(appModes) { appModes.count { it.value != AppAutomationMode.NONE } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topPadding)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text(nsTr("Search apps")) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = nsScaledShape(24f),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                unfocusedBorderColor = Color.Transparent
            )
        )

        if (apps.isNotEmpty()) {
            Text(
                text = nsTr(
                    if (configuredCount == 0) "No apps configured yet"
                    else "$configuredCount app${if (configuredCount == 1) "" else "s"} configured"
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        when {
            apps.isEmpty() && isLoading -> {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(30.dp))
                }
            }
            apps.isEmpty() -> {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = nsTr("No apps found on this device"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            filteredApps.isEmpty() -> {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = nsTr("No apps match \"$query\""),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 16.dp + bottomPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        Surface(
                            shape = nsScaledShape(18f),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AppModeRow(
                                app = app,
                                mode = appModes[app.packageName] ?: AppAutomationMode.NONE,
                                onModeChange = { newMode -> onAppModeChange(app.packageName, newMode) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Fallback floating popup when Network Switch is launched standalone without a host navigator.
 */
@Composable
private fun AppPickerDialog(
    apps: List<LaunchableAppInfo>,
    appModes: Map<String, AppAutomationMode>,
    isLoading: Boolean,
    onAppModeChange: (packageName: String, mode: AppAutomationMode) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = nsScaledShape(24f),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.84f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = nsTr("Select Apps"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }
                NetworkSwitchAppPickerPage(
                    apps = apps,
                    appModes = appModes,
                    isLoading = isLoading,
                    onAppModeChange = onAppModeChange
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppModeRow(
    app: LaunchableAppInfo,
    mode: AppAutomationMode,
    onModeChange: (AppAutomationMode) -> Unit
) {
    val context = LocalContext.current
    val iconShape = nsScaledShape(12f)
    val appRoundness = LocalNetworkSwitchCornerRadius.current.value.coerceAtLeast(0f)
    val outerCorner = (appRoundness * (20f / 28f)).dp
    val innerCorner = (appRoundness * (4f / 28f)).dp
    val lazyIcon by produceState<ImageBitmap?>(
        initialValue = app.icon ?: InstalledAppsProvider.getCachedIcon(app.packageName),
        key1 = app.packageName
    ) {
        if (value == null) {
            value = InstalledAppsProvider.loadAppIcon(context, app.packageName)
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (lazyIcon != null) {
                Image(
                    painter = BitmapPainter(lazyIcon!!),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(iconShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest, iconShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = app.appName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val options = listOf(
                AppAutomationMode.NONE to "None",
                AppAutomationMode.MODE_A to "Mode A",
                AppAutomationMode.MODE_B to "Mode B"
            )
            options.forEachIndexed { index, (optionMode, optionLabel) ->
                val segShape = when (index) {
                    0 -> RoundedCornerShape(
                        topStart = outerCorner,
                        bottomStart = outerCorner,
                        topEnd = innerCorner,
                        bottomEnd = innerCorner
                    )
                    options.lastIndex -> RoundedCornerShape(
                        topStart = innerCorner,
                        bottomStart = innerCorner,
                        topEnd = outerCorner,
                        bottomEnd = outerCorner
                    )
                    else -> RoundedCornerShape(innerCorner)
                }
                SegmentedButton(
                    selected = mode == optionMode,
                    onClick = { onModeChange(optionMode) },
                    shape = segShape,
                    label = { Text(nsTr(optionLabel), style = MaterialTheme.typography.labelMedium) }
                )
            }
        }
    }
}

/**
 * "Automation Service Notification" toggle card — placed below Network Mode Configuration.
 */
@Composable
fun AutomationNotificationsCard(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = nsCardShape(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AutomationCardHeader(
                icon = Icons.Outlined.Notifications,
                title = "Automation Service Notification",
                subtitle = "Show notification in status bar while automation service is running",
                enabled = enabled,
                onEnabledChange = onEnabledChange
            )
        }
    }
}

