package com.modiprincekr.thedialer.view.screen.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.controller.util.WallpaperExportHelper
import com.modiprincekr.thedialer.view.components.RivoAnimatedSection
import com.modiprincekr.thedialer.view.components.RivoExpressiveCard
import com.modiprincekr.thedialer.view.components.SettingsPillTopAppBar
import com.modiprincekr.thedialer.view.components.rivoHeadingColor
import com.modiprincekr.thedialer.view.theme.SettingsTransitionStyle
import com.modiprincekr.thedialer.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import kotlin.math.roundToInt

private val ColorBlue = Color(0xFF2196F3)
private val ColorTeal = Color(0xFF009688)
private val ColorPurple = Color(0xFF9C27B0)
private val ColorAmber = Color(0xFFFFC107)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun DialpadCustomizationScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsState by prefs.settingsChanged.collectAsState()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val showSimButtons = remember(settingsState) {
        prefs.getBoolean(PreferenceManager.KEY_SHOW_SIM_BUTTONS_IN_DIALPAD, false)
    }
    val sim1Color = remember(settingsState) {
        Color(prefs.getInt(PreferenceManager.KEY_SIM1_COLOR, PreferenceManager.DEFAULT_SIM1_COLOR))
    }
    val sim2Color = remember(settingsState) {
        Color(prefs.getInt(PreferenceManager.KEY_SIM2_COLOR, PreferenceManager.DEFAULT_SIM2_COLOR))
    }

    var heightScale by remember(settingsState) { mutableFloatStateOf(prefs.getDialpadHeightScale()) }
    var buttonStyle by remember(settingsState) { mutableStateOf(prefs.getDialpadButtonStyle()) }
    var bgType by remember(settingsState) { mutableStateOf(prefs.getDialpadBgType()) }
    var bgUri by remember(settingsState) { mutableStateOf(prefs.getDialpadBgUri()) }
    var bgOpacity by remember(settingsState) { mutableFloatStateOf(prefs.getDialpadBgOpacity()) }

    var showBgDialog by remember { mutableStateOf(false) }

    // Media Launchers
    val pictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            val uriStr = uri.toString()
            prefs.setDialpadBgType("custom_picture")
            prefs.setDialpadBgUri(uriStr)
            bgType = "custom_picture"
            bgUri = uriStr
            Toast.makeText(context, "Picture background set", Toast.LENGTH_SHORT).show()
        }
    }

    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            val uriStr = uri.toString()
            prefs.setDialpadBgType("custom_video")
            prefs.setDialpadBgUri(uriStr)
            bgType = "custom_video"
            bgUri = uriStr
            Toast.makeText(context, "Video background set", Toast.LENGTH_SHORT).show()
        }
    }

    val fileManagerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            val uriStr = uri.toString()
            prefs.setDialpadBgType("file_manager")
            prefs.setDialpadBgUri(uriStr)
            bgType = "file_manager"
            bgUri = uriStr
            Toast.makeText(context, "File background set", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Dialpad Customization",
                onBackClick = { navigator.navigateUp() },
                endActions = {
                    IconButton(
                        onClick = {
                            prefs.setDialpadHeightScale(1.0f)
                            prefs.setDialpadButtonStyle(PreferenceManager.DIALPAD_BUTTON_STYLE_SQUIRCLE)
                            prefs.setDialpadBgType("none")
                            prefs.setDialpadBgUri(null)
                            prefs.setDialpadBgOpacity(0.6f)
                            heightScale = 1.0f
                            buttonStyle = PreferenceManager.DIALPAD_BUTTON_STYLE_SQUIRCLE
                            bgType = "none"
                            bgUri = null
                            bgOpacity = 0.6f
                            Toast.makeText(context, "Dialpad customization reset", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Outlined.RestartAlt, contentDescription = "Reset all")
                    }
                }
            )
        }
    ) { padding ->
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Live Phone Mockup Preview Card ──────────────────────────────────
            Text(
                text = "Live Phone Mockup Preview",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = rivoHeadingColor(),
                modifier = Modifier.padding(start = 4.dp)
            )

            DialpadLiveMockupCard(
                heightScale = heightScale,
                buttonStyle = buttonStyle,
                bgType = bgType,
                bgUri = bgUri,
                bgOpacity = bgOpacity,
                isDark = isDark,
                showSimButtons = showSimButtons,
                sim1Color = sim1Color,
                sim2Color = sim2Color
            )

            // ── Card 1: Number Pad Height ───────────────────────────────────────
            RivoAnimatedSection(delayMs = 0L) {
                Column {
                    Text(
                        text = "Number Pad Height",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            val percent = (heightScale * 100).roundToInt()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Height scale",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$percent%" + if (percent == 100) " (Default)" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (heightScale != 1.0f) {
                                        TextButton(
                                            onClick = {
                                                heightScale = 1.0f
                                                prefs.setDialpadHeightScale(1.0f)
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text("Reset", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    FilledTonalIconButton(
                                        onClick = {
                                            val next = ((heightScale - 0.05f) * 100).roundToInt() / 100f
                                            if (next >= 0.70f) {
                                                heightScale = next
                                                prefs.setDialpadHeightScale(next)
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                    }
                                    FilledTonalIconButton(
                                        onClick = {
                                            val next = ((heightScale + 0.05f) * 100).roundToInt() / 100f
                                            if (next <= 1.30f) {
                                                heightScale = next
                                                prefs.setDialpadHeightScale(next)
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            Slider(
                                value = heightScale,
                                onValueChange = {
                                    heightScale = (it * 100).roundToInt() / 100f
                                    prefs.setDialpadHeightScale(heightScale)
                                },
                                valueRange = 0.70f..1.30f,
                                steps = 11,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // ── Card 2: Button Style ───────────────────────────────────────────
            RivoAnimatedSection(delayMs = 20L) {
                Column {
                    Text(
                        text = "Button Style",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            val styles = listOf(
                                Triple(
                                    PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE,
                                    "Default / Circle buttons",
                                    "Classic round circular dialpad keys"
                                ),
                                Triple(
                                    PreferenceManager.DIALPAD_BUTTON_STYLE_SQUIRCLE,
                                    "Squircle buttons",
                                    "Smooth rounded square dialpad keys"
                                ),
                                Triple(
                                    PreferenceManager.DIALPAD_BUTTON_STYLE_GRID,
                                    "Grid buttons",
                                    "Continuous hairline grid without individual bubbles"
                                )
                            )

                            styles.forEachIndexed { index, (key, title, subtitle) ->
                                val isSelected = buttonStyle == key
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            buttonStyle = key
                                            prefs.setDialpadButtonStyle(key)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            buttonStyle = key
                                            prefs.setDialpadButtonStyle(key)
                                        }
                                    )
                                }
                                if (index < styles.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Card 3: Dialpad Background ──────────────────────────────────────
            RivoAnimatedSection(delayMs = 40L) {
                Column {
                    Text(
                        text = "Dialpad Background",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            val bgHeadline = when (bgType) {
                                "wallpaper" -> "System Wallpaper"
                                "custom_picture" -> "Custom Picture"
                                "custom_video" -> "Custom Video"
                                "file_manager" -> "File Manager Media"
                                else -> "None (Default solid)"
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "Current background",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = bgHeadline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Button(
                                    onClick = { showBgDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Outlined.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Choose", style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            if (bgType != "none") {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                // Dim Opacity Slider
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Dim scrim opacity",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "${(bgOpacity * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Slider(
                                        value = bgOpacity,
                                        onValueChange = {
                                            bgOpacity = (it * 100).roundToInt() / 100f
                                            prefs.setDialpadBgOpacity(bgOpacity)
                                        },
                                        valueRange = 0.10f..1.0f,
                                        steps = 17,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        prefs.setDialpadBgType("none")
                                        prefs.setDialpadBgUri(null)
                                        bgType = "none"
                                        bgUri = null
                                        Toast.makeText(context, "Background removed", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Outlined.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Remove Background", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Background Picker Dialog
    if (showBgDialog) {
        AlertDialog(
            onDismissRequest = { showBgDialog = false },
            icon = { Icon(Icons.Outlined.Wallpaper, null, tint = ColorPurple) },
            title = { Text("Choose Dialpad Background") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select a background style or media source for the dialpad.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))

                    val options: List<Pair<String, ImageVector>> = listOf(
                        "None (Solid surface)" to Icons.Outlined.HighlightOff,
                        "System Wallpaper" to Icons.Outlined.Wallpaper,
                        "Custom Picture" to Icons.Outlined.Image,
                        "Custom Video" to Icons.Outlined.Videocam,
                        "File Manager" to Icons.Outlined.FolderOpen
                    )

                    options.forEach { (label, icon) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showBgDialog = false
                                    when (label) {
                                        "None (Solid surface)" -> {
                                            prefs.setDialpadBgType("none")
                                            prefs.setDialpadBgUri(null)
                                            bgType = "none"
                                            bgUri = null
                                            Toast.makeText(context, "Default background set", Toast.LENGTH_SHORT).show()
                                        }
                                        "System Wallpaper" -> {
                                            val extracted = WallpaperExportHelper.extractWallpaperToFile(context)
                                            if (extracted != null) {
                                                val uriStr = Uri.fromFile(extracted).toString()
                                                prefs.setDialpadBgType("wallpaper")
                                                prefs.setDialpadBgUri(uriStr)
                                                bgType = "wallpaper"
                                                bgUri = uriStr
                                                Toast.makeText(context, "System wallpaper applied", Toast.LENGTH_SHORT).show()
                                            } else {
                                                prefs.setDialpadBgType("wallpaper")
                                                bgType = "wallpaper"
                                                Toast.makeText(context, "Wallpaper mode enabled", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        "Custom Picture" -> {
                                            pictureLauncher.launch(arrayOf("image/*"))
                                        }
                                        "Custom Video" -> {
                                            videoLauncher.launch(arrayOf("video/*"))
                                        }
                                        "File Manager" -> {
                                            fileManagerLauncher.launch(arrayOf("*/*"))
                                        }
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBgDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ── Live Phone Mockup Preview Component ─────────────────────────────────────────

@Composable
private fun DialpadLiveMockupCard(
    heightScale: Float,
    buttonStyle: String,
    bgType: String,
    bgUri: String?,
    bgOpacity: Float,
    isDark: Boolean,
    showSimButtons: Boolean,
    sim1Color: Color,
    sim2Color: Color
) {
    var typedDigits by remember { mutableStateOf("1#") }
    val hasCustomBg = bgType != "none" && !bgUri.isNullOrBlank()
    val colorScheme = MaterialTheme.colorScheme
    val sheetSurface = if (isDark) colorScheme.surface else Color.White
    val actionNeutralBg = if (isDark) colorScheme.surfaceContainerHigh else Color(0xFFF2F3F5)
    val actionNeutralFg = if (isDark) colorScheme.onSurface else Color(0xFF1A1A1C)
    val scale = heightScale.coerceIn(0.6f, 1.5f)
    val buttonHeight = (22.dp * scale).coerceIn(15.dp, 31.dp)
    val actionHeight = (24.dp * scale).coerceIn(17.dp, 33.dp)
    val isGridStyle = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID
    val isCircleStyle = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            border = BorderStroke(3.dp, if (isDark) Color(0xFF2C2F36) else Color(0xFF1C1D22)),
            color = colorScheme.background,
            shadowElevation = 10.dp,
            modifier = Modifier
                .width(208.dp)
                .height(412.dp)
                .clip(RoundedCornerShape(30.dp))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // 1. Live Wallpaper & Dim Scrim
                if (hasCustomBg) {
                    AsyncImage(
                        model = Uri.parse(bgUri),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (isDark) Color.Black.copy(alpha = bgOpacity)
                                else Color.White.copy(alpha = bgOpacity)
                            )
                    )
                }

                // 2. Full Screen Layout Mirroring DIalpad.kt
                Column(modifier = Modifier.fillMaxSize()) {
                    // Upper Section: Status bar, Search Pill + [X], Recent Call Rows
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Top Status Bar & Camera Cutout
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                        ) {
                            val statusContentTint = if (isDark || hasCustomBg) Color.White else colorScheme.onBackground
                            Text(
                                text = "9:41",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusContentTint,
                                modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(width = 34.dp, height = 8.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black)
                                    .align(Alignment.Center)
                            )
                            Row(
                                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.SignalCellularAlt, null, modifier = Modifier.size(8.5.dp), tint = statusContentTint)
                                Icon(Icons.Outlined.Wifi, null, modifier = Modifier.size(8.5.dp), tint = statusContentTint)
                                Icon(Icons.Outlined.BatteryFull, null, modifier = Modifier.size(8.5.dp), tint = statusContentTint)
                            }
                        }

                        // Search Pill + [X] Close Pill (matching DIalpad.kt)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (hasCustomBg) colorScheme.surfaceContainerHigh.copy(alpha = 0.85f) else colorScheme.surfaceContainerHigh,
                                border = BorderStroke(0.5.dp, colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(26.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "Search contacts...",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 8.sp,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (hasCustomBg) colorScheme.surfaceContainerHigh.copy(alpha = 0.85f) else colorScheme.surfaceContainerHigh,
                                border = BorderStroke(0.5.dp, colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Close",
                                        modifier = Modifier.size(11.dp),
                                        tint = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Sample Call Log Rows matching DIalpad.kt upper feed
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colorScheme.surfaceContainerLow.copy(alpha = if (hasCustomBg) 0.78f else 0.92f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 7.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(ColorPurple),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("SC", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Sarah Connor",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            "Mobile • 2m ago",
                                            fontSize = 6.5.sp,
                                            color = Color(0xFFE53935),
                                            maxLines = 1
                                        )
                                    }
                                    Icon(Icons.Outlined.Call, null, tint = ColorTeal, modifier = Modifier.size(12.dp))
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(ColorBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("JD", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "John Doe",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            "Outgoing • 1h ago",
                                            fontSize = 6.5.sp,
                                            color = colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    Icon(Icons.Outlined.Call, null, tint = ColorTeal, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }

                    // Bottom Rounded Keypad Sheet (matching DIalpad.kt RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    Surface(
                        shape = sheetShape,
                        color = sheetSurface.copy(alpha = if (hasCustomBg) 0.84f else 1f),
                        shadowElevation = 6.dp,
                        border = BorderStroke(0.5.dp, colorScheme.outlineVariant.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy((4.dp * scale).coerceIn(3.dp, 6.dp)),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Live Digits Display + Signature Red Cursor Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Spacer(Modifier.weight(1f))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = typedDigits,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(1.5.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(1.5.dp)
                                            .height(15.dp)
                                            .background(Color(0xFFE53935), CircleShape)
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                            }

                            val keyRows = listOf(
                                listOf("1" to "", "2" to "ABC", "3" to "DEF"),
                                listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
                                listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
                                listOf("*" to "", "0" to "+", "#" to "")
                            )

                            keyRows.forEach { rowKeys ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(if (isGridStyle) 0.dp else 5.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    rowKeys.forEach { (digit, letters) ->
                                        MockupDialpadKey(
                                            digit = digit,
                                            letters = letters,
                                            buttonStyle = buttonStyle,
                                            isDark = isDark,
                                            keyHeight = buttonHeight,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                if (typedDigits.length < 14) {
                                                    typedDigits += digit
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(1.dp))

                            // Bottom Action Row matching DIalpad.kt Dual-SIM vs Single-SIM config
                            if (showSimButtons) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MockupActionButton(
                                        containerColor = actionNeutralBg,
                                        isCircle = isCircleStyle,
                                        modifier = Modifier.weight(1f).height(actionHeight),
                                        onClick = {}
                                    ) {
                                        Icon(Icons.Default.PersonAdd, "Add Contact", tint = actionNeutralFg, modifier = Modifier.size(11.dp))
                                    }
                                    MockupActionButton(
                                        containerColor = sim1Color,
                                        isCircle = isCircleStyle,
                                        modifier = Modifier.weight(1f).height(actionHeight),
                                        onClick = { if (typedDigits.isEmpty()) typedDigits = "1#" }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Icon(Icons.Default.SimCard, "SIM 1", tint = Color.White, modifier = Modifier.size(9.dp))
                                            Text("1", fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                    MockupActionButton(
                                        containerColor = sim2Color,
                                        isCircle = isCircleStyle,
                                        modifier = Modifier.weight(1f).height(actionHeight),
                                        onClick = { if (typedDigits.isEmpty()) typedDigits = "1#" }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Icon(Icons.Default.SimCard, "SIM 2", tint = Color.White, modifier = Modifier.size(9.dp))
                                            Text("2", fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                    MockupActionButton(
                                        containerColor = actionNeutralBg,
                                        isCircle = isCircleStyle,
                                        modifier = Modifier.weight(1f).height(actionHeight),
                                        onClick = { if (typedDigits.isNotEmpty()) typedDigits = typedDigits.dropLast(1) }
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Backspace,
                                            "Backspace",
                                            tint = if (!isDark) Color(0xFFE53935) else Color(0xFFFF5252),
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MockupActionButton(
                                        containerColor = actionNeutralBg,
                                        isCircle = isCircleStyle,
                                        modifier = Modifier.weight(1f).height(actionHeight),
                                        onClick = {}
                                    ) {
                                        Icon(Icons.Default.PersonAdd, "Add Contact", tint = actionNeutralFg, modifier = Modifier.size(12.dp))
                                    }
                                    MockupActionButton(
                                        containerColor = Color(0xFF34A853),
                                        isCircle = isCircleStyle,
                                        modifier = Modifier.weight(1f).height(actionHeight),
                                        onClick = { if (typedDigits.isEmpty()) typedDigits = "1#" }
                                    ) {
                                        Icon(Icons.Rounded.Call, "Call", tint = Color.White, modifier = Modifier.size(13.dp))
                                    }
                                    MockupActionButton(
                                        containerColor = actionNeutralBg,
                                        isCircle = isCircleStyle,
                                        modifier = Modifier.weight(1f).height(actionHeight),
                                        onClick = { if (typedDigits.isNotEmpty()) typedDigits = typedDigits.dropLast(1) }
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Backspace,
                                            "Backspace",
                                            tint = if (!isDark) Color(0xFFE53935) else Color(0xFFFF5252),
                                            modifier = Modifier.size(12.dp)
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
}

@Composable
private fun MockupActionButton(
    containerColor: Color,
    isCircle: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val shape = if (isCircle) CircleShape else RoundedCornerShape(8.dp)
    Surface(
        shape = shape,
        color = containerColor,
        modifier = modifier.clip(shape).clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun MockupDialpadKey(
    digit: String,
    letters: String,
    buttonStyle: String,
    isDark: Boolean,
    keyHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val keyShape = when (buttonStyle) {
        PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE -> CircleShape
        PreferenceManager.DIALPAD_BUTTON_STYLE_GRID -> RoundedCornerShape(0.dp)
        else -> RoundedCornerShape(8.dp) // Squircle
    }
    val keyBg = when (buttonStyle) {
        PreferenceManager.DIALPAD_BUTTON_STYLE_GRID -> Color.Transparent
        else -> if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else Color(0xFFF2F3F5)
    }
    val keyBorder = when (buttonStyle) {
        PreferenceManager.DIALPAD_BUTTON_STYLE_GRID -> BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
        else -> null
    }

    Surface(
        shape = keyShape,
        color = keyBg,
        border = keyBorder,
        modifier = modifier
            .height(keyHeight)
            .clip(keyShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = digit,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            if (letters.isNotBlank()) {
                Spacer(Modifier.width(2.dp))
                Text(
                    text = letters,
                    fontSize = 6.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
