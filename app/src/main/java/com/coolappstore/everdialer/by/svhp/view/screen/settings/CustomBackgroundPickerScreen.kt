package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.util.BackgroundMediaManager
import com.coolappstore.everdialer.by.svhp.controller.util.CallButtonPrefs
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.WallpaperExportHelper
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt
import java.io.FileOutputStream

import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun CustomBackgroundPickerScreen(
    navigator: DestinationsNavigator,
    isIncoming: Boolean = true,
    contactKey: String? = null,
    contactDisplayName: String? = null,
    initialTab: Int = 0
) {
    val context = LocalContext.current
    val prefs: PreferenceManager = koinInject()
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var isEditingPfp by remember { mutableStateOf(false) }
    var pendingPickerIsPfp by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        BackgroundMediaManager.autoCleanInBackground(context, prefs)
    }

    val target = if (isIncoming) CustomBackgroundTarget.INCOMING else CustomBackgroundTarget.ONGOING
    val basePrefix = target.prefix
    val prefix = if (!contactKey.isNullOrEmpty()) "contact_${contactKey}_$basePrefix" else basePrefix

    // Track reactive settings
    val settingsVersion by prefs.settingsChanged.collectAsState()

    val isContactSpecific = !contactKey.isNullOrEmpty()

    // ── Global Defaults from Settings (Settings -> Appearance -> Incoming / Ongoing Call UI) ──
    val defaultBgType = if (isIncoming) prefs.getString(PreferenceManager.KEY_INCOMING_BG_TYPE, "none") ?: "none" else prefs.getString(PreferenceManager.KEY_ONGOING_BG_TYPE, "none") ?: "none"
    val defaultBgPath = if (isIncoming) prefs.getString(PreferenceManager.KEY_INCOMING_BG_PATH, "") ?: "" else prefs.getString(PreferenceManager.KEY_ONGOING_BG_PATH, "") ?: ""
    val defaultBgZoom = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_BG_ZOOM, 1f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_BG_ZOOM, 1f)
    val defaultBgPanX = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_BG_PAN_X, 0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_BG_PAN_X, 0f)
    val defaultBgPanY = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_BG_PAN_Y, 0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_BG_PAN_Y, 0f)
    val defaultBgDim = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_BG_DIM, 0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_BG_DIM, 0f)
    val defaultBgBlur = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_BG_BLUR, 0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_BG_BLUR, 0f)
    val defaultBgVideoSpeed = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_BG_VIDEO_SPEED, 1.0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_BG_VIDEO_SPEED, 1.0f)
    val defaultElementsTheme = if (isIncoming) prefs.getString(PreferenceManager.KEY_INCOMING_ELEMENTS_THEME, "auto") ?: "auto" else "auto"

    val defaultPfpType = if (isIncoming) prefs.getString(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_TYPE, "none") ?: "none" else prefs.getString(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_TYPE, "none") ?: "none"
    val defaultPfpPath = if (isIncoming) prefs.getString(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_PATH, "") ?: "" else prefs.getString(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_PATH, "") ?: ""
    val defaultPfpZoom = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_ZOOM, 1f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_ZOOM, 1f)
    val defaultPfpPanX = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_PAN_X, 0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_PAN_X, 0f)
    val defaultPfpPanY = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_PAN_Y, 0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_PAN_Y, 0f)
    val defaultPfpDim = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_DIM, 0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_DIM, 0f)
    val defaultPfpBlur = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_BLUR, 0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_BLUR, 0f)
    val defaultPfpVideoSpeed = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_VIDEO_SPEED, 1.0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_VIDEO_SPEED, 1.0f)
    val defaultPfpOverride = if (isIncoming) prefs.getBoolean(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_OVERRIDE_EXISTING, true) else prefs.getBoolean(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_OVERRIDE_EXISTING, true)
    val defaultPfpExceptPfp = if (isIncoming) prefs.getBoolean(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_EXCEPT_PFP, false) else prefs.getBoolean(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_EXCEPT_PFP, false)
    val defaultPfpShowForNoPfp = if (isIncoming) prefs.getBoolean(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHOW_FOR_NO_PFP, true) else prefs.getBoolean(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHOW_FOR_NO_PFP, true)
    val defaultPfpSize = (if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SIZE, 0.5f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SIZE, 0.5f)).coerceIn(0.1f, 1.0f)
    val defaultPfpVerticalOffset = (if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_VERTICAL_OFFSET, 0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_VERTICAL_OFFSET, 0f)).coerceIn(-1f, 1f)
    val defaultPfpShape = (if (isIncoming) prefs.getString(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE, "circle") else prefs.getString(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE, "circle")) ?: "circle"
    val defaultPfpShapeAnimate = if (isIncoming) prefs.getBoolean(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE_ANIMATE, false) else prefs.getBoolean(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE_ANIMATE, false)

    val defaultFontColorMode = if (isIncoming) prefs.getString(PreferenceManager.KEY_INCOMING_FONT_COLOR_MODE, "default") ?: "default" else prefs.getString(PreferenceManager.KEY_ONGOING_FONT_COLOR_MODE, "default") ?: "default"
    val defaultFontColorInt = if (isIncoming) prefs.getInt(PreferenceManager.KEY_INCOMING_FONT_COLOR, android.graphics.Color.WHITE) else prefs.getInt(PreferenceManager.KEY_ONGOING_FONT_COLOR, android.graphics.Color.WHITE)
    val defaultFontShadow = if (isIncoming) prefs.getBoolean(PreferenceManager.KEY_INCOMING_FONT_SHADOW, false) else prefs.getBoolean(PreferenceManager.KEY_ONGOING_FONT_SHADOW, false)
    val defaultFontSizeScale = if (isIncoming) prefs.getFloat(PreferenceManager.KEY_INCOMING_FONT_SIZE_SCALE, 1.0f) else prefs.getFloat(PreferenceManager.KEY_ONGOING_FONT_SIZE_SCALE, 1.0f)

    val fontColorModeKey = if (isContactSpecific) "${prefix}_font_color_mode" else (if (isIncoming) PreferenceManager.KEY_INCOMING_FONT_COLOR_MODE else PreferenceManager.KEY_ONGOING_FONT_COLOR_MODE)
    val fontColorKey = if (isContactSpecific) "${prefix}_font_color" else (if (isIncoming) PreferenceManager.KEY_INCOMING_FONT_COLOR else PreferenceManager.KEY_ONGOING_FONT_COLOR)
    val fontShadowKey = if (isContactSpecific) "${prefix}_font_shadow" else (if (isIncoming) PreferenceManager.KEY_INCOMING_FONT_SHADOW else PreferenceManager.KEY_ONGOING_FONT_SHADOW)
    val fontSizeScaleKey = if (isContactSpecific) "${prefix}_font_size_scale" else (if (isIncoming) PreferenceManager.KEY_INCOMING_FONT_SIZE_SCALE else PreferenceManager.KEY_ONGOING_FONT_SIZE_SCALE)

    var bgType by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_bg_type")) prefs.getString("${prefix}_bg_type", "none") ?: "none"
            else if (isContactSpecific) defaultBgType
            else prefs.getString("${prefix}_bg_type", "none") ?: "none"
        )
    }
    var bgPath by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_bg_path")) prefs.getString("${prefix}_bg_path", "") ?: ""
            else if (isContactSpecific) defaultBgPath
            else prefs.getString("${prefix}_bg_path", "") ?: ""
        )
    }
    var bgZoom by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_bg_zoom")) prefs.getFloat("${prefix}_bg_zoom", 1f)
            else if (isContactSpecific) defaultBgZoom
            else prefs.getFloat("${prefix}_bg_zoom", 1f)
        )
    }
    var bgPanX by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_bg_pan_x")) prefs.getFloat("${prefix}_bg_pan_x", 0f)
            else if (isContactSpecific) defaultBgPanX
            else prefs.getFloat("${prefix}_bg_pan_x", 0f)
        )
    }
    var bgPanY by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_bg_pan_y")) prefs.getFloat("${prefix}_bg_pan_y", 0f)
            else if (isContactSpecific) defaultBgPanY
            else prefs.getFloat("${prefix}_bg_pan_y", 0f)
        )
    }
    var bgDim by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_bg_dim")) prefs.getFloat("${prefix}_bg_dim", 0f)
            else if (isContactSpecific) defaultBgDim
            else prefs.getFloat("${prefix}_bg_dim", 0f)
        )
    }
    var bgBlur by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_bg_blur")) prefs.getFloat("${prefix}_bg_blur", 0f)
            else if (isContactSpecific) defaultBgBlur
            else prefs.getFloat("${prefix}_bg_blur", 0f)
        )
    }
    var bgVideoSpeed by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_bg_video_speed")) prefs.getFloat("${prefix}_bg_video_speed", 1.0f)
            else if (isContactSpecific) defaultBgVideoSpeed
            else prefs.getFloat("${prefix}_bg_video_speed", 1.0f)
        )
    }
    var showContactPfp by remember(settingsVersion) {
        mutableStateOf(
            if (isIncoming) prefs.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_CONTACT_PFP, true)
            else prefs.getBoolean(PreferenceManager.KEY_ONGOING_SHOW_CONTACT_PFP, true)
        )
    }
    var showPhoneNumber by remember(settingsVersion) {
        mutableStateOf(
            if (isIncoming) prefs.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_PHONE_NUMBER, true)
            else prefs.getBoolean(PreferenceManager.KEY_ONGOING_SHOW_PHONE_NUMBER, true)
        )
    }
    val isDualSim = remember { prefs.getActiveSimCount() >= 2 }
    val currentAnswerStyle = remember(settingsVersion) {
        prefs.getString(PreferenceManager.KEY_INCOMING_ANSWER_STYLE, PreferenceManager.ANSWER_STYLE_MODERN) ?: PreferenceManager.ANSWER_STYLE_MODERN
    }

    var pfpType by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_type")) prefs.getString("${prefix}_custom_pfp_type", "none") ?: "none"
            else if (isContactSpecific) defaultPfpType
            else prefs.getString("${prefix}_custom_pfp_type", "none") ?: "none"
        )
    }
    var pfpPath by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_path")) prefs.getString("${prefix}_custom_pfp_path", "") ?: ""
            else if (isContactSpecific) defaultPfpPath
            else prefs.getString("${prefix}_custom_pfp_path", "") ?: ""
        )
    }
    var pfpZoom by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_zoom")) prefs.getFloat("${prefix}_custom_pfp_zoom", 1f)
            else if (isContactSpecific) defaultPfpZoom
            else prefs.getFloat("${prefix}_custom_pfp_zoom", 1f)
        )
    }
    var pfpPanX by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_pan_x")) prefs.getFloat("${prefix}_custom_pfp_pan_x", 0f)
            else if (isContactSpecific) defaultPfpPanX
            else prefs.getFloat("${prefix}_custom_pfp_pan_x", 0f)
        )
    }
    var pfpPanY by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_pan_y")) prefs.getFloat("${prefix}_custom_pfp_pan_y", 0f)
            else if (isContactSpecific) defaultPfpPanY
            else prefs.getFloat("${prefix}_custom_pfp_pan_y", 0f)
        )
    }
    var pfpDim by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_dim")) prefs.getFloat("${prefix}_custom_pfp_dim", 0f)
            else if (isContactSpecific) defaultPfpDim
            else prefs.getFloat("${prefix}_custom_pfp_dim", 0f)
        )
    }
    var pfpBlur by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_blur")) prefs.getFloat("${prefix}_custom_pfp_blur", 0f)
            else if (isContactSpecific) defaultPfpBlur
            else prefs.getFloat("${prefix}_custom_pfp_blur", 0f)
        )
    }
    var pfpVideoSpeed by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_video_speed")) prefs.getFloat("${prefix}_custom_pfp_video_speed", 1.0f)
            else if (isContactSpecific) defaultPfpVideoSpeed
            else prefs.getFloat("${prefix}_custom_pfp_video_speed", 1.0f)
        )
    }
    var overrideExisting by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_override_existing")) prefs.getBoolean("${prefix}_custom_pfp_override_existing", true)
            else if (isContactSpecific) defaultPfpOverride
            else prefs.getBoolean("${prefix}_custom_pfp_override_existing", true)
        )
    }
    var exceptPfp by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_except_pfp")) prefs.getBoolean("${prefix}_custom_pfp_except_pfp", false)
            else if (isContactSpecific) defaultPfpExceptPfp
            else prefs.getBoolean("${prefix}_custom_pfp_except_pfp", false)
        )
    }
    var showForNoPfp by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_show_for_no_pfp")) prefs.getBoolean("${prefix}_custom_pfp_show_for_no_pfp", true)
            else if (isContactSpecific) defaultPfpShowForNoPfp
            else prefs.getBoolean("${prefix}_custom_pfp_show_for_no_pfp", true)
        )
    }
    var pfpSize by remember(settingsVersion) {
        mutableFloatStateOf(
            (if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_size")) prefs.getFloat("${prefix}_custom_pfp_size", defaultPfpSize)
            else if (isContactSpecific) defaultPfpSize
            else prefs.getFloat("${prefix}_custom_pfp_size", defaultPfpSize)).coerceIn(0.1f, 1.0f)
        )
    }
    var pfpVerticalOffset by remember(settingsVersion) {
        mutableFloatStateOf(
            (if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_vertical_offset")) prefs.getFloat("${prefix}_custom_pfp_vertical_offset", defaultPfpVerticalOffset)
            else if (isContactSpecific) defaultPfpVerticalOffset
            else prefs.getFloat("${prefix}_custom_pfp_vertical_offset", defaultPfpVerticalOffset)).coerceIn(-1f, 1f)
        )
    }
    var pfpShape by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_shape")) prefs.getString("${prefix}_custom_pfp_shape", defaultPfpShape) ?: defaultPfpShape
            else if (isContactSpecific) defaultPfpShape
            else prefs.getString("${prefix}_custom_pfp_shape", defaultPfpShape) ?: defaultPfpShape
        )
    }
    var pfpShapeAnimate by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_custom_pfp_shape_animate")) prefs.getBoolean("${prefix}_custom_pfp_shape_animate", defaultPfpShapeAnimate)
            else if (isContactSpecific) defaultPfpShapeAnimate
            else prefs.getBoolean("${prefix}_custom_pfp_shape_animate", defaultPfpShapeAnimate)
        )
    }
    val previewAvatarSize = if (pfpSize <= 0.50f) {
        (80.dp * (pfpSize / 0.50f)).coerceAtLeast(14.dp)
    } else {
        80.dp + (185.dp - 80.dp) * ((pfpSize - 0.50f) / 0.50f)
    }
    val previewIconSize = (previewAvatarSize * 0.50f).coerceAtLeast(12.dp)
    val previewShapeKey = remember(pfpShape) {
        com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry.parseShapeKeys(pfpShape).firstOrNull() ?: "circle"
    }
    val isPfpCircle = previewShapeKey != "square" && previewShapeKey != "diamond"
    val pfpAvatarShape = when {
        previewShapeKey == "square" -> RoundedCornerShape(if (pfpSize >= 0.95f) 0.dp else 10.dp)
        previewShapeKey != "circle" -> com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry.getShape(previewShapeKey)
        else -> CircleShape
    }
    val pfpFile = remember(pfpPath) { if (pfpPath.isNotEmpty()) File(pfpPath) else null }
    val customPfpFile = pfpFile
    val hasCustomPfp = (pfpType == "wallpaper" || pfpType == "picture" || pfpType == "video") && pfpFile != null && pfpFile.exists()
    val hasPreviewCustomPfp = hasCustomPfp && (showForNoPfp || overrideExisting)
    val pfpLabel = when (pfpType) {
        "wallpaper" -> "Device Wallpaper"
        "picture"   -> "Custom Picture"
        "video"     -> "Custom Video"
        else        -> "None (Default Face Icon)"
    }

    var showPfpOptionsPopup by remember { mutableStateOf(false) }

    var elementsThemeMode by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains("${prefix}_elements_theme")) prefs.getString("${prefix}_elements_theme", defaultElementsTheme) ?: defaultElementsTheme
            else defaultElementsTheme
        )
    }
    var showElementsThemePopup by remember { mutableStateOf(false) }

    val autoRefreshKey = "${prefix}_auto_refresh_wallpaper"
    var autoRefreshWallpaper by remember(settingsVersion) {
        mutableStateOf(prefs.getBoolean(autoRefreshKey, false))
    }

    var fontColorMode by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains(fontColorModeKey)) prefs.getString(fontColorModeKey, defaultFontColorMode) ?: defaultFontColorMode
            else if (isContactSpecific) defaultFontColorMode
            else prefs.getString(fontColorModeKey, "default") ?: "default"
        )
    }
    var customFontColorInt by remember(settingsVersion) {
        mutableIntStateOf(
            if (isContactSpecific && prefs.contains(fontColorKey)) prefs.getInt(fontColorKey, defaultFontColorInt)
            else if (isContactSpecific) defaultFontColorInt
            else prefs.getInt(fontColorKey, android.graphics.Color.WHITE)
        )
    }
    var fontShadow by remember(settingsVersion) {
        mutableStateOf(
            if (isContactSpecific && prefs.contains(fontShadowKey)) prefs.getBoolean(fontShadowKey, defaultFontShadow)
            else if (isContactSpecific) defaultFontShadow
            else prefs.getBoolean(fontShadowKey, false)
        )
    }
    var fontSizeScale by remember(settingsVersion) {
        mutableFloatStateOf(
            if (isContactSpecific && prefs.contains(fontSizeScaleKey)) prefs.getFloat(fontSizeScaleKey, defaultFontSizeScale)
            else if (isContactSpecific) defaultFontSizeScale
            else prefs.getFloat(fontSizeScaleKey, 1.0f)
        )
    }

    var showOptionsPopup by remember { mutableStateOf(false) }
    var isLoadingWallpaper by remember { mutableStateOf(false) }
    var editorMediaState by remember {
        mutableStateOf<Triple<File, Boolean, String>?>(null)
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val tempFile = File(context.cacheDir, "picked_image_${System.currentTimeMillis()}.png")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    withContext(Dispatchers.Main) {
                        isEditingPfp = pendingPickerIsPfp
                        editorMediaState = Triple(tempFile, false, "picture")
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to load image"), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val tempFile = File(context.cacheDir, "picked_video_${System.currentTimeMillis()}.mp4")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    withContext(Dispatchers.Main) {
                        isEditingPfp = pendingPickerIsPfp
                        editorMediaState = Triple(tempFile, true, "video")
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to load video"), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    val systemFilePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val cr = context.contentResolver
                    val mime = cr.getType(uri) ?: ""
                    val uriStr = uri.toString().lowercase()
                    val isVideo = mime.startsWith("video") || uriStr.endsWith(".mp4") || uriStr.endsWith(".mkv") || uriStr.endsWith(".webm") || uriStr.endsWith(".mov") || uriStr.endsWith(".3gp")
                    val ext = if (isVideo) ".mp4" else ".png"
                    val tempFile = File(context.cacheDir, "picked_file_${System.currentTimeMillis()}$ext")
                    cr.openInputStream(uri)?.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    withContext(Dispatchers.Main) {
                        if (tempFile.exists() && tempFile.length() > 0) {
                            isEditingPfp = pendingPickerIsPfp
                            editorMediaState = Triple(tempFile, isVideo, if (isVideo) "video" else "picture")
                        } else {
                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Could not open selected file"), Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to load file: ${e.message}"), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // Editor Dialog
    editorMediaState?.let { (file, isVideo, type) ->
        CustomBackgroundEditorDialog(
            target = target,
            mediaFile = file,
            isVideo = isVideo,
            bgType = type,
            prefixOverride = prefix,
            isPfpEditor = isEditingPfp,
            pfpShape = pfpShape,
            initialZoom = if (isEditingPfp) pfpZoom else bgZoom,
            initialPanX = if (isEditingPfp) pfpPanX else bgPanX,
            initialPanY = if (isEditingPfp) pfpPanY else bgPanY,
            initialDim = if (isEditingPfp) pfpDim else bgDim,
            initialBlur = if (isEditingPfp) pfpBlur else bgBlur,
            initialVideoSpeed = if (isEditingPfp) pfpVideoSpeed else bgVideoSpeed,
            onDismiss = {
                editorMediaState?.let { (f, _, _) ->
                    scope.launch(Dispatchers.IO) {
                        BackgroundMediaManager.cleanupFileIfInCache(context, f)
                    }
                }
                editorMediaState = null
            },
            onSaveSuccess = {
                if (isEditingPfp) {
                    pfpType = type
                    pfpPath = prefs.getString("${prefix}_custom_pfp_path", "") ?: ""
                    pfpZoom = prefs.getFloat("${prefix}_custom_pfp_zoom", 1f)
                    pfpPanX = prefs.getFloat("${prefix}_custom_pfp_pan_x", 0f)
                    pfpPanY = prefs.getFloat("${prefix}_custom_pfp_pan_y", 0f)
                    pfpDim = prefs.getFloat("${prefix}_custom_pfp_dim", 0f)
                    pfpBlur = prefs.getFloat("${prefix}_custom_pfp_blur", 0f)
                    pfpVideoSpeed = prefs.getFloat("${prefix}_custom_pfp_video_speed", 1.0f)
                } else {
                    bgType = type
                    bgPath = prefs.getString("${prefix}_bg_path", "") ?: ""
                    bgZoom = prefs.getFloat("${prefix}_bg_zoom", 1f)
                    bgPanX = prefs.getFloat("${prefix}_bg_pan_x", 0f)
                    bgPanY = prefs.getFloat("${prefix}_bg_pan_y", 0f)
                    bgDim = prefs.getFloat("${prefix}_bg_dim", 0f)
                    bgBlur = prefs.getFloat("${prefix}_bg_blur", 0f)
                    bgVideoSpeed = prefs.getFloat("${prefix}_bg_video_speed", 1.0f)
                }
                editorMediaState = null
                BackgroundMediaManager.autoCleanInBackground(context, prefs)
            }
        )
    }

    val isFreeform = remember(settingsVersion) {
        CallButtonPrefs.isFreeformEnabled(prefs)
    }
    val freeformPositions = remember(settingsVersion) {
        CallButtonPrefs.getFreeformPositions(prefs)
    }
    val activeButtons = remember(settingsVersion) {
        CallButtonPrefs.getActiveActionIds(prefs)
    }
    val hangupWidthFraction = remember(settingsVersion) {
        prefs.getFloat(PreferenceManager.KEY_HANGUP_WIDTH, 0.8f)
    }

    val bgFile = remember(bgPath) { if (bgPath.isNotEmpty()) File(bgPath) else null }
    val hasCustomBg = (bgType == "wallpaper") || ((bgType == "picture" || bgType == "video") && bgFile != null && bgFile.exists())

    val systemDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
    val appThemePref = prefs.getString(PreferenceManager.KEY_THEME_MODE, "auto") ?: "auto"
    val appIsDark = when (appThemePref) {
        "light", "white" -> false
        "dark", "black" -> true
        else -> systemDarkTheme
    }
    val isIncomingElementsDark = when (elementsThemeMode) {
        "light" -> false
        "dark" -> true
        else -> appIsDark
    }

    val isSaturatedActive = remember(settingsVersion, appIsDark) { prefs.isSaturatedForTheme(appIsDark) }
    val solidIcons = remember(settingsVersion) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
    val solidIconsDarkStyle = remember(settingsVersion, appIsDark) { prefs.getSolidIconsStyle(appIsDark) }
    val isSaturatedSolidBrightDark = (appIsDark || isIncomingElementsDark) && isSaturatedActive && solidIcons && (solidIconsDarkStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT)

    val previewElemBg = when {
        isSaturatedActive -> MaterialTheme.colorScheme.primary
        hasCustomBg -> if (isIncomingElementsDark) Color.Black.copy(alpha = 0.60f) else Color.White.copy(alpha = 0.85f)
        isIncomingElementsDark -> Color(0xFF23262D)
        else -> colorLerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.55f)
    }
    val previewElemFg = when {
        isSaturatedSolidBrightDark -> Color.Black
        isSaturatedActive -> MaterialTheme.colorScheme.onPrimary
        hasCustomBg -> if (isIncomingElementsDark) Color.White else Color(0xFF191C20)
        isIncomingElementsDark -> Color(0xFFE2E2E6)
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    val previewHandleBg = if (isSaturatedSolidBrightDark) Color.Black else if (isIncomingElementsDark && hasCustomBg) Color.White else (if (isIncomingElementsDark) Color(0xFF383A40) else Color.White)

    val effectiveTextColor = if (fontColorMode == "custom") Color(customFontColorInt)
        else if (hasCustomBg) Color.White
        else MaterialTheme.colorScheme.onSurface
    val effectiveSubtleColor = if (fontColorMode == "custom") Color(customFontColorInt).copy(alpha = 0.85f)
        else if (hasCustomBg) Color.White.copy(alpha = 0.85f)
        else MaterialTheme.colorScheme.onSurfaceVariant
    val textShadow = if (fontShadow) Shadow(
        color = Color.Black.copy(alpha = 0.80f),
        blurRadius = 8f,
        offset = Offset(0f, 2f)
    ) else null

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar(
                title = {
                    Column {
                        Text(
                            if (!contactKey.isNullOrEmpty()) "${contactDisplayName ?: "Contact"} — ${if (isIncoming) "Incoming" else "Ongoing"}"
                            else "Background And Contact PFP Customisation",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (!contactKey.isNullOrEmpty()) "Custom background and avatar for this contact"
                            else if (isIncoming) "Incoming Call UI" else "Ongoing Call UI",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                onBackClick = { navigator.navigateUp() },
                actions = {
                    if (isContactSpecific) {
                        IconButton(
                            onClick = {
                                val keysToRemove = listOf(
                                    "${prefix}_bg_type",
                                    "${prefix}_bg_path",
                                    "${prefix}_bg_zoom",
                                    "${prefix}_bg_pan_x",
                                    "${prefix}_bg_pan_y",
                                    "${prefix}_bg_dim",
                                    "${prefix}_bg_blur",
                                    "${prefix}_bg_video_speed",
                                    "${prefix}_elements_theme",
                                    "${prefix}_custom_pfp_type",
                                    "${prefix}_custom_pfp_path",
                                    "${prefix}_custom_pfp_zoom",
                                    "${prefix}_custom_pfp_pan_x",
                                    "${prefix}_custom_pfp_pan_y",
                                    "${prefix}_custom_pfp_dim",
                                    "${prefix}_custom_pfp_blur",
                                    "${prefix}_custom_pfp_video_speed",
                                    "${prefix}_custom_pfp_override_existing",
                                    "${prefix}_custom_pfp_except_pfp",
                                    "${prefix}_custom_pfp_show_for_no_pfp",
                                    "${prefix}_custom_pfp_size",
                                    "${prefix}_custom_pfp_vertical_offset",
                                    "${prefix}_custom_pfp_shape",
                                    "${prefix}_custom_pfp_shape_animate",
                                    "${prefix}_font_color_mode",
                                    "${prefix}_font_color",
                                    "${prefix}_font_shadow",
                                    "${prefix}_font_size_scale"
                                )
                                keysToRemove.forEach { prefs.remove(it) }

                                bgType = defaultBgType
                                bgPath = defaultBgPath
                                bgZoom = defaultBgZoom
                                bgPanX = defaultBgPanX
                                bgPanY = defaultBgPanY
                                bgDim = defaultBgDim
                                bgBlur = defaultBgBlur
                                bgVideoSpeed = defaultBgVideoSpeed
                                elementsThemeMode = defaultElementsTheme

                                pfpType = defaultPfpType
                                pfpPath = defaultPfpPath
                                pfpZoom = defaultPfpZoom
                                pfpPanX = defaultPfpPanX
                                pfpPanY = defaultPfpPanY
                                pfpDim = defaultPfpDim
                                pfpBlur = defaultPfpBlur
                                pfpVideoSpeed = defaultPfpVideoSpeed
                                overrideExisting = defaultPfpOverride
                                exceptPfp = defaultPfpExceptPfp
                                showForNoPfp = defaultPfpShowForNoPfp
                                pfpSize = defaultPfpSize
                                pfpVerticalOffset = defaultPfpVerticalOffset
                                pfpShape = defaultPfpShape
                                pfpShapeAnimate = defaultPfpShapeAnimate

                                fontColorMode = defaultFontColorMode
                                customFontColorInt = defaultFontColorInt
                                fontShadow = defaultFontShadow
                                fontSizeScale = defaultFontSizeScale

                                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Reset to global settings configuration"), Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Reset to Settings Default",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        if (selectedTab == 0 && hasCustomBg) {
                            IconButton(onClick = {
                                prefs.remove("${prefix}_bg_type")
                                prefs.remove("${prefix}_bg_path")
                                bgType = "none"
                                bgPath = ""
                                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Background reset to default"), Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Reset Background",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        } else if (selectedTab == 1 && hasCustomPfp) {
                            IconButton(onClick = {
                                pfpType = "none"
                                pfpPath = ""
                                prefs.setString("${prefix}_custom_pfp_type", "none")
                                prefs.setString("${prefix}_custom_pfp_path", "")
                                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Contact PFP reset to default"), Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Reset Contact PFP",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
        val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
        val roundScale = appRoundness / 28f
        val pillShape = rivoScaledPillShape()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = padding.calculateTopPadding() + 12.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                SettingsSearchEntryPoint(navigator = navigator)
            }

            // ── Live Preview Mockup Frame ────────────────────────────
            item {
                RivoAnimatedSection(delayMs = 0L) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape((32f * roundScale).dp),
                            color = Color(0xFF101216),
                            border = androidx.compose.foundation.BorderStroke(2.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            shadowElevation = 12.dp,
                            modifier = Modifier
                                .width(185.dp)
                                .height(370.dp)
                                .clip(RoundedCornerShape((32f * roundScale).dp))
                                .clickable {
                                    if (selectedTab == 0) {
                                        if (hasCustomBg && bgType != "wallpaper" && bgFile != null) {
                                            isEditingPfp = false
                                            editorMediaState = Triple(bgFile, bgType == "video", bgType)
                                        } else {
                                            showOptionsPopup = true
                                        }
                                    } else {
                                        if (hasCustomPfp && pfpFile != null) {
                                            isEditingPfp = true
                                            editorMediaState = Triple(pfpFile, pfpType == "video", pfpType)
                                        } else {
                                            showPfpOptionsPopup = true
                                        }
                                    }
                                }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Background Layer
                                if (hasCustomBg) {
                                    if (bgType == "wallpaper") {
                                        val wallpaperDrawable = remember {
                                            try {
                                                android.app.WallpaperManager.getInstance(context).drawable
                                            } catch (_: Throwable) { null }
                                        }
                                        if (wallpaperDrawable != null) {
                                            AsyncImage(
                                                model = wallpaperDrawable,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                                            colors = listOf(
                                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.38f),
                                                                MaterialTheme.colorScheme.surface
                                                            )
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center,
                                                    modifier = Modifier.padding(16.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.PhoneAndroid,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(36.dp),
                                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Current Device Wallpaper"),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                                        textAlign = TextAlign.Center
                                                    )
                                                    Text(
                                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("(Rendered live by Android behind dialpad)"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    } else if (bgFile != null) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            if (bgType == "video") {
                                            LoopingVideoPlayer(
                                                videoFile = bgFile,
                                                videoSpeed = bgVideoSpeed,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .graphicsLayer {
                                                        scaleX = bgZoom
                                                        scaleY = bgZoom
                                                        translationX = bgPanX * 0.45f
                                                        translationY = bgPanY * 0.45f
                                                    }
                                                    .then(if (bgBlur > 0f) Modifier.blur((bgBlur * 0.6f).dp) else Modifier)
                                            )
                                        } else {
                                            AsyncImage(
                                                model = bgFile,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .graphicsLayer {
                                                        scaleX = bgZoom
                                                        scaleY = bgZoom
                                                        translationX = bgPanX * 0.45f
                                                        translationY = bgPanY * 0.45f
                                                    }
                                                    .then(if (bgBlur > 0f) Modifier.blur((bgBlur * 0.6f).dp) else Modifier)
                                            )
                                        }

                                        if (bgDim > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = bgDim))
                                            )
                                        }
                                    }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        MaterialTheme.colorScheme.surface,
                                                        MaterialTheme.colorScheme.surfaceContainer
                                                    )
                                                )
                                            )
                                    )
                                }

                                // Realistic Camera Punch Hole
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .align(Alignment.TopCenter)
                                        .offset(y = 7.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black)
                                )

                                // Real UI Overlay matching CallActivity
                                if (isIncoming) {
                                    // ── INCOMING CALL SCREEN REAL PREVIEW ──────────────
                                    val previewIncomingTopPad = if (showContactPfp) {
                                        if (pfpVerticalOffset < 0f) {
                                            androidx.compose.ui.unit.lerp(28.dp, 12.dp, -pfpVerticalOffset)
                                        } else {
                                            28.dp + (64.dp * pfpVerticalOffset)
                                        }
                                    } else {
                                        28.dp
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(top = previewIncomingTopPad, bottom = 14.dp, start = if (pfpSize >= 0.95f) 0.dp else 8.dp, end = if (pfpSize >= 0.95f) 0.dp else 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // Caller Info Area
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            val isPfpLarge = showContactPfp && pfpSize >= 0.85f
                                            if (showContactPfp) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(previewAvatarSize)
                                                        .clip(pfpAvatarShape)
                                                        .background(if (hasCustomBg) Color.Black.copy(alpha = 0.35f) else MaterialTheme.colorScheme.primaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (hasPreviewCustomPfp && customPfpFile != null) {
                                                        if (pfpType == "video") {
                                                            LoopingVideoPlayer(
                                                                videoFile = customPfpFile,
                                                                videoSpeed = pfpVideoSpeed,
                                                                isCircular = isPfpCircle,
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .graphicsLayer {
                                                                        scaleX = pfpZoom
                                                                        scaleY = pfpZoom
                                                                        translationX = pfpPanX * 0.2f
                                                                        translationY = pfpPanY * 0.2f
                                                                    }
                                                                    .then(if (pfpBlur > 0f) Modifier.blur(pfpBlur.dp) else Modifier)
                                                            )
                                                        } else {
                                                            AsyncImage(
                                                                model = customPfpFile,
                                                                contentDescription = null,
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .graphicsLayer {
                                                                        scaleX = pfpZoom
                                                                        scaleY = pfpZoom
                                                                        translationX = pfpPanX * 0.2f
                                                                        translationY = pfpPanY * 0.2f
                                                                        clip = true
                                                                        shape = pfpAvatarShape
                                                                    }
                                                                    .then(if (pfpBlur > 0f) Modifier.blur(pfpBlur.dp) else Modifier)
                                                            )
                                                        }
                                                        if (pfpDim > 0f) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .background(Color.Black.copy(alpha = pfpDim))
                                                            )
                                                        }
                                                    } else {
                                                        Icon(
                                                            Icons.Default.Person,
                                                            contentDescription = null,
                                                            tint = if (hasCustomBg) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.size(previewIconSize)
                                                        )
                                                    }

                                                    val isPfpLarge = pfpSize >= 0.85f
                                                    if (isPfpLarge) {
                                                        Column(
                                                            modifier = Modifier
                                                                .align(if (isPfpCircle) Alignment.Center else Alignment.TopStart)
                                                                .padding(start = if (isPfpCircle) 16.dp else 12.dp, top = if (isPfpCircle) 0.dp else previewAvatarSize * 0.18f, end = if (isPfpCircle) 16.dp else 12.dp),
                                                            horizontalAlignment = if (isPfpCircle) Alignment.CenterHorizontally else Alignment.Start,
                                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                                        ) {
                                                            Text(
                                                                contactDisplayName ?: "Jane Doe",
                                                                style = MaterialTheme.typography.titleMedium.copy(
                                                                    fontWeight = FontWeight.Bold,
                                                                    shadow = textShadow,
                                                                    fontSize = (15 * fontSizeScale).sp
                                                                ),
                                                                color = effectiveTextColor,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                textAlign = if (isPfpCircle) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start
                                                            )
                                                            if (showPhoneNumber) {
                                                                Text(
                                                                    "+1 (555) 234-5678",
                                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                                        fontWeight = FontWeight.Bold,
                                                                        shadow = textShadow,
                                                                        fontSize = (10 * fontSizeScale).sp
                                                                    ),
                                                                    color = effectiveTextColor,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    textAlign = if (isPfpCircle) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start
                                                                )
                                                            }
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = if (isPfpCircle) Arrangement.Center else Arrangement.spacedBy(4.dp),
                                                                modifier = Modifier.padding(top = 2.dp)
                                                            ) {
                                                                if (isDualSim) {
                                                                    Surface(
                                                                        shape = RoundedCornerShape((3f * roundScale).dp),
                                                                        color = Color(0xFF1E88E5),
                                                                        modifier = Modifier.size(width = 12.dp, height = 14.dp)
                                                                    ) {
                                                                        Box(contentAlignment = Alignment.Center) {
                                                                            Text("1", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontSize = (8 * fontSizeScale).sp, fontWeight = FontWeight.Bold))
                                                                        }
                                                                    }
                                                                    if (isPfpCircle) Spacer(Modifier.width(4.dp))
                                                                }
                                                                Text(
                                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Incoming"),
                                                                    color = effectiveSubtleColor,
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = (10 * fontSizeScale).sp, shadow = textShadow)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                if (!isPfpLarge) {
                                                    Spacer(Modifier.height(8.dp))
                                                }
                                            }

                                            if (!isPfpLarge) {
                                                Text(
                                                    contactDisplayName ?: "Jane Doe",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        shadow = textShadow,
                                                        fontSize = (15 * fontSizeScale).sp
                                                    ),
                                                    color = effectiveTextColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (showPhoneNumber) {
                                                    Text(
                                                        "+1 (555) 234-5678",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            shadow = textShadow,
                                                            fontSize = (10 * fontSizeScale).sp
                                                        ),
                                                        color = effectiveTextColor,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Spacer(Modifier.height(4.dp))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    if (isDualSim) {
                                                        Surface(
                                                            shape = RoundedCornerShape((3f * roundScale).dp),
                                                            color = Color(0xFF1E88E5),
                                                            modifier = Modifier.size(width = 12.dp, height = 14.dp)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Text("1", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontSize = (8 * fontSizeScale).sp, fontWeight = FontWeight.Bold))
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Incoming"),
                                                        color = effectiveSubtleColor,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = (10 * fontSizeScale).sp, shadow = textShadow)
                                                    )
                                                }
                                            }
                                        }

                                        // Real Swipe To Answer Section (matching selected answer style)
                                        if (currentAnswerStyle == PreferenceManager.ANSWER_STYLE_CLASSIC) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(bottom = 6.dp)
                                            ) {
                                                // Message quick-reply pill
                                                Surface(
                                                    shape = CircleShape,
                                                    color = previewElemBg,
                                                    modifier = Modifier.height(24.dp).width(80.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(Icons.Default.ChatBubble, null, tint = previewElemFg, modifier = Modifier.size(10.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Message"), color = previewElemFg, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold))
                                                    }
                                                }

                                                // Vertical swipe area
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    // Swipe up hint
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Icon(Icons.Default.KeyboardArrowUp, null, tint = previewElemFg, modifier = Modifier.size(13.dp))
                                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Swipe up to answer"), color = previewElemFg, style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp, fontWeight = FontWeight.SemiBold))
                                                    }

                                                    // Center Puck
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = previewHandleBg,
                                                        shadowElevation = 3.dp,
                                                        modifier = Modifier.size(38.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                                                        }
                                                    }

                                                    // Swipe down hint
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Swipe down to decline"), color = previewElemFg, style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp, fontWeight = FontWeight.SemiBold))
                                                        Icon(Icons.Default.KeyboardArrowDown, null, tint = previewElemFg, modifier = Modifier.size(13.dp))
                                                    }
                                                }
                                            }
                                        } else {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.padding(bottom = 6.dp)
                                            ) {
                                                // Message quick-reply pill
                                                Surface(
                                                    shape = CircleShape,
                                                    color = previewElemBg,
                                                    modifier = Modifier.height(26.dp).width(86.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(Icons.Default.ChatBubble, null, tint = previewElemFg, modifier = Modifier.size(11.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Message"), color = previewElemFg, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold))
                                                    }
                                                }

                                                // Real Swipe Pill
                                                Box(
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .fillMaxWidth(0.95f)
                                                        .clip(CircleShape)
                                                        .background(previewElemBg),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Decline"), color = previewElemFg, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold))
                                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Answer"), color = previewElemFg, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold))
                                                    }

                                                    // Draggable Phone Handle in Center
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = previewHandleBg,
                                                        shadowElevation = 3.dp,
                                                        modifier = Modifier.size(36.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // ── ONGOING CALL SCREEN REAL PREVIEW ──────────────
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // Top info
                                        val previewOngoingTopPad = if (showContactPfp) {
                                            if (pfpVerticalOffset < 0f) {
                                                androidx.compose.ui.unit.lerp(26.dp, 12.dp, -pfpVerticalOffset)
                                            } else {
                                                26.dp + (64.dp * pfpVerticalOffset)
                                            }
                                        } else {
                                            26.dp
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(top = previewOngoingTopPad, start = if (pfpSize >= 0.95f) 0.dp else 8.dp, end = if (pfpSize >= 0.95f) 0.dp else 8.dp)
                                        ) {
                                            val isPfpLarge = showContactPfp && pfpSize >= 0.85f
                                            if (showContactPfp) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(previewAvatarSize)
                                                        .clip(pfpAvatarShape)
                                                        .background(if (hasCustomBg) Color.Black.copy(alpha = 0.35f) else MaterialTheme.colorScheme.primaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (hasPreviewCustomPfp && customPfpFile != null) {
                                                        if (pfpType == "video") {
                                                            LoopingVideoPlayer(
                                                                videoFile = customPfpFile,
                                                                videoSpeed = pfpVideoSpeed,
                                                                isCircular = isPfpCircle,
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .graphicsLayer {
                                                                        scaleX = pfpZoom
                                                                        scaleY = pfpZoom
                                                                        translationX = pfpPanX * 0.2f
                                                                        translationY = pfpPanY * 0.2f
                                                                    }
                                                                    .then(if (pfpBlur > 0f) Modifier.blur(pfpBlur.dp) else Modifier)
                                                            )
                                                        } else {
                                                            AsyncImage(
                                                                model = customPfpFile,
                                                                contentDescription = null,
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .graphicsLayer {
                                                                        scaleX = pfpZoom
                                                                        scaleY = pfpZoom
                                                                        translationX = pfpPanX * 0.2f
                                                                        translationY = pfpPanY * 0.2f
                                                                        clip = true
                                                                        shape = pfpAvatarShape
                                                                    }
                                                                    .then(if (pfpBlur > 0f) Modifier.blur(pfpBlur.dp) else Modifier)
                                                            )
                                                        }
                                                        if (pfpDim > 0f) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .background(Color.Black.copy(alpha = pfpDim))
                                                            )
                                                        }
                                                    } else {
                                                        Icon(
                                                            Icons.Default.Person,
                                                            contentDescription = null,
                                                            tint = if (hasCustomBg) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.size(previewIconSize)
                                                        )
                                                    }

                                                    val isPfpLarge = pfpSize >= 0.85f
                                                    if (isPfpLarge) {
                                                        Column(
                                                            modifier = Modifier
                                                                .align(if (isPfpCircle) Alignment.Center else Alignment.TopStart)
                                                                .padding(start = if (isPfpCircle) 16.dp else 12.dp, top = if (isPfpCircle) 0.dp else previewAvatarSize * 0.18f, end = if (isPfpCircle) 16.dp else 12.dp),
                                                            horizontalAlignment = if (isPfpCircle) Alignment.CenterHorizontally else Alignment.Start,
                                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                                        ) {
                                                            Text(
                                                                contactDisplayName ?: "Jane Doe",
                                                                style = MaterialTheme.typography.titleMedium.copy(
                                                                    fontWeight = FontWeight.Bold,
                                                                    shadow = textShadow,
                                                                    fontSize = (15 * fontSizeScale).sp
                                                                ),
                                                                color = effectiveTextColor,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                textAlign = if (isPfpCircle) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start
                                                            )
                                                            if (showPhoneNumber) {
                                                                Text(
                                                                    "+1 (555) 234-5678",
                                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                                        fontWeight = FontWeight.Bold,
                                                                        shadow = textShadow,
                                                                        fontSize = (10 * fontSizeScale).sp
                                                                    ),
                                                                    color = effectiveTextColor,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    textAlign = if (isPfpCircle) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start
                                                                )
                                                            }
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = if (isPfpCircle) Arrangement.Center else Arrangement.spacedBy(4.dp),
                                                                modifier = Modifier.padding(top = 2.dp)
                                                            ) {
                                                                if (isDualSim) {
                                                                    Surface(
                                                                        shape = RoundedCornerShape((3f * roundScale).dp),
                                                                        color = Color(0xFF1E88E5),
                                                                        modifier = Modifier.size(width = 12.dp, height = 14.dp)
                                                                    ) {
                                                                        Box(contentAlignment = Alignment.Center) {
                                                                            Text("1", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontSize = (8 * fontSizeScale).sp, fontWeight = FontWeight.Bold))
                                                                        }
                                                                    }
                                                                    if (isPfpCircle) Spacer(Modifier.width(4.dp))
                                                                }
                                                                Text(
                                                                    "00:45",
                                                                    color = effectiveSubtleColor,
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = (10 * fontSizeScale).sp, shadow = textShadow)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                if (!isPfpLarge) {
                                                    Spacer(Modifier.height(6.dp))
                                                }
                                            }

                                            if (!isPfpLarge) {
                                                Text(
                                                    contactDisplayName ?: "Jane Doe",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        shadow = textShadow,
                                                        fontSize = (15 * fontSizeScale).sp
                                                    ),
                                                    color = effectiveTextColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (showPhoneNumber) {
                                                    Text(
                                                        "+1 (555) 234-5678",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            shadow = textShadow,
                                                            fontSize = (10 * fontSizeScale).sp
                                                        ),
                                                        color = effectiveTextColor,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Spacer(Modifier.height(3.dp))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    if (isDualSim) {
                                                        Surface(
                                                            shape = RoundedCornerShape((3f * roundScale).dp),
                                                            color = Color(0xFF1E88E5),
                                                            modifier = Modifier.size(width = 12.dp, height = 14.dp)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Text("1", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontSize = (8 * fontSizeScale).sp, fontWeight = FontWeight.Bold))
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        "00:45",
                                                        color = effectiveSubtleColor,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = (10 * fontSizeScale).sp, shadow = textShadow)
                                                    )
                                                }
                                            }
                                        }

                                        // Real Ongoing Call Bottom Control Sheet (matching CallActivity)
                                        val btnBg = if (hasCustomBg) Color.Black.copy(0.40f) else MaterialTheme.colorScheme.surfaceVariant
                                        val btnFg = if (hasCustomBg) Color.White else MaterialTheme.colorScheme.onSurface

                                        if (isFreeform) {
                                            // Real Freeform Button Layout matching user's custom positions
                                            val freeformButtonIds = activeButtons + CallButtonPrefs.ID_HANGUP
                                            val density = androidx.compose.ui.platform.LocalDensity.current
                                            Surface(
                                                shape = RoundedCornerShape(topStart = (20f * roundScale).dp, topEnd = (20f * roundScale).dp),
                                                color = if (hasCustomBg) Color.Black.copy(alpha = 0.50f) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                BoxWithConstraints(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(130.dp)
                                                        .padding(4.dp)
                                                ) {
                                                    val containerWidthPx = with(density) { maxWidth.toPx() }
                                                    val containerHeightPx = with(density) { maxHeight.toPx() }
                                                    val tileWidthPx = with(density) { 34.dp.toPx() }
                                                    val tileHeightPx = with(density) { 38.dp.toPx() }

                                                    freeformButtonIds.forEachIndexed { index, id ->
                                                        val (fx, fy) = freeformPositions[id] ?: CallButtonPrefs.defaultFreeformFraction(id, index, freeformButtonIds.size)
                                                        Box(
                                                            modifier = Modifier.offset {
                                                                val cx = (fx * containerWidthPx - tileWidthPx / 2f).coerceIn(0f, (containerWidthPx - tileWidthPx).coerceAtLeast(0f))
                                                                val cy = (fy * containerHeightPx - tileHeightPx / 2f).coerceIn(0f, (containerHeightPx - tileHeightPx).coerceAtLeast(0f))
                                                                androidx.compose.ui.unit.IntOffset(kotlin.math.round(cx).toInt(), kotlin.math.round(cy).toInt())
                                                            }
                                                        ) {
                                                            if (id == CallButtonPrefs.ID_HANGUP) {
                                                                Surface(
                                                                    shape = CircleShape,
                                                                    color = Color(0xFFD32F2F),
                                                                    modifier = Modifier.size(32.dp)
                                                                ) {
                                                                    Box(contentAlignment = Alignment.Center) {
                                                                        Icon(Icons.Default.CallEnd, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                                    }
                                                                }
                                                            } else {
                                                                val spec = CallButtonPrefs.specFor(id)
                                                                if (spec != null) {
                                                                    MiniOngoingButton(spec.icon, spec.label, btnBg, btnFg, effectiveSubtleColor)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            Surface(
                                                shape = RoundedCornerShape(topStart = (20f * roundScale).dp, topEnd = (20f * roundScale).dp),
                                                color = if (hasCustomBg) Color.Black.copy(alpha = 0.50f) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 6.dp, vertical = 10.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    val previewButtonIds = if (activeButtons.isNotEmpty()) activeButtons.take(6)
                                                        else listOf("mute", "dialpad", "speaker", "add", "hold", "note")

                                                    previewButtonIds.chunked(3).forEach { rowIds ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceEvenly
                                                        ) {
                                                            rowIds.forEach { id ->
                                                                val spec = CallButtonPrefs.specFor(id)
                                                                if (spec != null) {
                                                                    MiniOngoingButton(spec.icon, spec.label, btnBg, btnFg, effectiveSubtleColor)
                                                                }
                                                            }
                                                        }
                                                    }

                                                    Spacer(Modifier.height(2.dp))

                                                    // Real Hang Up Button with configured width
                                                    val isCircleHangup = hangupWidthFraction <= 0.1f
                                                    Surface(
                                                        shape = if (isCircleHangup) CircleShape else pillShape,
                                                        color = Color(0xFFD32F2F),
                                                        modifier = if (isCircleHangup) Modifier.size(32.dp)
                                                                   else Modifier
                                                                        .fillMaxWidth(hangupWidthFraction.coerceIn(0.40f, 0.95f))
                                                                        .height(32.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(Icons.Default.CallEnd, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Customize / Adjust button if custom media active for selected tab
                        val canAdjust = (selectedTab == 0 && hasCustomBg && bgType != "wallpaper" && bgFile != null) || (selectedTab == 1 && hasCustomPfp && pfpFile != null)
                        if (canAdjust) {
                            Spacer(Modifier.height(10.dp))
                            FilledTonalButton(
                                onClick = {
                                    if (selectedTab == 0 && bgFile != null) {
                                        isEditingPfp = false
                                        editorMediaState = Triple(bgFile, bgType == "video", bgType)
                                    } else if (selectedTab == 1 && pfpFile != null) {
                                        isEditingPfp = true
                                        editorMediaState = Triple(pfpFile, pfpType == "video", pfpType)
                                    }
                                },
                                shape = pillShape,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                        if (selectedTab == 0) "Adjust Background Zoom, Blur & Dim" else "Adjust Contact PFP Zoom, Blur & Dim"
                                    ),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            // ── Two Pills: Call Background & Contact PFP ────
            item {
                RivoAnimatedSection(delayMs = 5L) {
                    Surface(
                        shape = pillShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val bgTabLabel = if (isIncoming) "Incoming Background" else "Ongoing Background"
                            val isBgSelected = selectedTab == 0
                            val isPfpSelected = selectedTab == 1

                            Surface(
                                onClick = { selectedTab = 0 },
                                shape = pillShape,
                                color = if (isBgSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Wallpaper,
                                        contentDescription = null,
                                        tint = if (isBgSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(bgTabLabel),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isBgSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isBgSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                onClick = { selectedTab = 1 },
                                shape = pillShape,
                                color = if (isPfpSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.AccountCircle,
                                        contentDescription = null,
                                        tint = if (isPfpSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Contact PFP"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isPfpSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isPfpSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── TAB 0: Background Source & Elements Theme ───
            if (selectedTab == 0) {
                // ── Background Source Card (1-tap quick grid + adjust) ────────
                item {
                    RivoAnimatedSection(delayMs = 10L) {
                        Column {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Background Source"),
                                style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                            )

                            RivoExpressiveCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Status summary row
                                    val currentSourceIcon = when (bgType) {
                                        "wallpaper" -> Icons.Outlined.PhoneAndroid
                                        "picture" -> Icons.Outlined.Image
                                        "video" -> Icons.Outlined.Videocam
                                        else -> Icons.Outlined.NotInterested
                                    }
                                    val currentSourceTitle = when (bgType) {
                                        "wallpaper" -> "Device Wallpaper"
                                        "picture" -> "Custom Picture"
                                        "video" -> "Custom Video"
                                        else -> "None (Default)"
                                    }
                                    val currentSourceSubtitle = when (bgType) {
                                        "wallpaper" -> "Live Android system wallpaper"
                                        "picture" -> "Custom photo selected"
                                        "video" -> "Custom looping video selected"
                                        else -> "Using default solid background"
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    currentSourceIcon,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr(currentSourceTitle),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr(currentSourceSubtitle),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (hasCustomBg && !isContactSpecific) {
                                            FilledTonalIconButton(
                                                onClick = {
                                                    prefs.remove("${prefix}_bg_type")
                                                    prefs.remove("${prefix}_bg_path")
                                                    bgType = "none"
                                                    bgPath = ""
                                                    BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                                                    Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Background reset to default"), Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = "Reset Background",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    // 2x2 Quick-Pick Grid for 1-tap background switching
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        MediaSourceQuickTile(
                                            icon = Icons.Outlined.NotInterested,
                                            label = "None",
                                            selected = bgType == "none" || bgType.isEmpty(),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                bgType = "none"
                                                bgPath = ""
                                                prefs.setString("${prefix}_bg_type", "none")
                                                prefs.setString("${prefix}_bg_path", "")
                                                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                                            }
                                        )
                                        MediaSourceQuickTile(
                                            icon = Icons.Outlined.PhoneAndroid,
                                            label = "Wallpaper",
                                            selected = bgType == "wallpaper",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                bgType = "wallpaper"
                                                bgPath = ""
                                                prefs.setString("${prefix}_bg_type", "wallpaper")
                                                prefs.setString("${prefix}_bg_path", "")
                                                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                                            }
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        MediaSourceQuickTile(
                                            icon = Icons.Outlined.Image,
                                            label = "Picture",
                                            selected = bgType == "picture",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                pendingPickerIsPfp = false
                                                imagePickerLauncher.launch("image/*")
                                            }
                                        )
                                        MediaSourceQuickTile(
                                            icon = Icons.Outlined.Videocam,
                                            label = "Video",
                                            selected = bgType == "video",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                pendingPickerIsPfp = false
                                                videoPickerLauncher.launch("video/*")
                                            }
                                        )
                                    }

                                    // Quick action buttons: Browse Files + Adjust (when media active)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                pendingPickerIsPfp = false
                                                systemFilePickerLauncher.launch(arrayOf("image/*", "video/*", "*/*"))
                                            },
                                            shape = pillShape,
                                            modifier = Modifier.weight(1f).height(42.dp)
                                        ) {
                                            Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Files"),
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1
                                            )
                                        }
                                        if (hasCustomBg && bgType != "wallpaper" && bgFile != null) {
                                            FilledTonalButton(
                                                onClick = {
                                                    isEditingPfp = false
                                                    editorMediaState = Triple(bgFile, bgType == "video", bgType)
                                                },
                                                shape = pillShape,
                                                modifier = Modifier.weight(1.4f).height(42.dp)
                                            ) {
                                                Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Zoom, Blur & Dim"),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    if (bgType == "wallpaper") {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(
                                                Icons.Outlined.Info,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Ever Dialer uses native Android window wallpaper rendering so your active device wallpaper (including live/dynamic wallpapers) is displayed in real-time."),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Incoming UI Elements Theme (1-tap segmented pills) ───────
                if (isIncoming) {
                    item {
                        RivoAnimatedSection(delayMs = 15L) {
                            Column {
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Incoming UI Elements Theme"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = rivoHeadingColor(),
                                    modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                                )

                                RivoExpressiveCard {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        val isAutoMode = elementsThemeMode == "auto" || elementsThemeMode == "app" || elementsThemeMode.isEmpty()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        when (elementsThemeMode) {
                                                            "light" -> Icons.Outlined.LightMode
                                                            "dark" -> Icons.Outlined.DarkMode
                                                            else -> Icons.Outlined.BrightnessAuto
                                                        },
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Controls & Slider Theme"),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                                        when (elementsThemeMode) {
                                                            "light" -> "Always use light styling for answer slider & quick reply"
                                                            "dark" -> "Always use dark styling for answer slider & quick reply"
                                                            else -> "Follows app appearance settings"
                                                        }
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val themeOptions = listOf(
                                                Triple("auto", "Auto", Icons.Outlined.BrightnessAuto),
                                                Triple("light", "Light", Icons.Outlined.LightMode),
                                                Triple("dark", "Dark", Icons.Outlined.DarkMode)
                                            )
                                            themeOptions.forEach { (key, label, icon) ->
                                                val selected = if (key == "auto") isAutoMode else elementsThemeMode == key
                                                Surface(
                                                    onClick = {
                                                        elementsThemeMode = key
                                                        val prefKey = if (!contactKey.isNullOrEmpty()) "contact_${contactKey}_incoming_elements_theme" else PreferenceManager.KEY_INCOMING_ELEMENTS_THEME
                                                        prefs.setString(prefKey, key)
                                                    },
                                                    shape = pillShape,
                                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(42.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center,
                                                        modifier = Modifier.padding(horizontal = 6.dp)
                                                    ) {
                                                        Icon(
                                                            icon,
                                                            contentDescription = null,
                                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(Modifier.width(5.dp))
                                                        Text(
                                                            com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1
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
            }

            // ── TAB 1: Contact PFP Customisation (Neatly grouped into focused cards) ───
            if (selectedTab == 1) {
                // ── Card 1: Contact PFP Source & Visibility ──────────────────────
                item {
                    RivoAnimatedSection(delayMs = 10L) {
                        Column {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Contact PFP Source"),
                                style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                            )

                            RivoExpressiveCard {
                                if (!isContactSpecific) {
                                    RivoSwitchListItem(
                                        headline = "Show Contact PFP",
                                        supporting = if (isIncoming) "Display caller avatar on incoming call screen" else "Display caller avatar on ongoing call screen",
                                        leadingIcon = Icons.Outlined.Visibility,
                                        iconContainerColor = Color(0xFF00BCD4),
                                        checked = showContactPfp,
                                        onCheckedChange = { enabled ->
                                            showContactPfp = enabled
                                            val key = if (isIncoming) PreferenceManager.KEY_INCOMING_SHOW_CONTACT_PFP else PreferenceManager.KEY_ONGOING_SHOW_CONTACT_PFP
                                            prefs.setBoolean(key, enabled)
                                        }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                }

                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    when (pfpType) {
                                                        "wallpaper" -> Icons.Outlined.PhoneAndroid
                                                        "picture" -> Icons.Outlined.Image
                                                        "video" -> Icons.Outlined.Videocam
                                                        else -> Icons.Outlined.AccountCircle
                                                    },
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Custom Contact PFP"),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr(pfpLabel),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (hasCustomPfp && !isContactSpecific) {
                                            FilledTonalIconButton(
                                                onClick = {
                                                    pfpType = "none"
                                                    pfpPath = ""
                                                    prefs.setString("${prefix}_custom_pfp_type", "none")
                                                    prefs.setString("${prefix}_custom_pfp_path", "")
                                                    BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                                                    Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Contact PFP reset to default"), Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = "Reset Contact PFP",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    // 2x2 Quick-Pick Grid for Contact PFP
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        MediaSourceQuickTile(
                                            icon = Icons.Outlined.NotInterested,
                                            label = "None",
                                            selected = pfpType == "none" || pfpType.isEmpty(),
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                pfpType = "none"
                                                pfpPath = ""
                                                prefs.setString("${prefix}_custom_pfp_type", "none")
                                                prefs.setString("${prefix}_custom_pfp_path", "")
                                                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                                            }
                                        )
                                        MediaSourceQuickTile(
                                            icon = Icons.Outlined.PhoneAndroid,
                                            label = if (isLoadingWallpaper) "Loading..." else "Wallpaper",
                                            selected = pfpType == "wallpaper",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                if (!isLoadingWallpaper) {
                                                    isLoadingWallpaper = true
                                                    scope.launch(Dispatchers.IO) {
                                                        val wallpaperFile = WallpaperExportHelper.extractWallpaperToFile(context)
                                                        withContext(Dispatchers.Main) {
                                                            isLoadingWallpaper = false
                                                            if (wallpaperFile != null) {
                                                                isEditingPfp = true
                                                                editorMediaState = Triple(wallpaperFile, false, "wallpaper")
                                                            } else {
                                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Could not extract system wallpaper"), Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        MediaSourceQuickTile(
                                            icon = Icons.Outlined.Image,
                                            label = "Picture",
                                            selected = pfpType == "picture",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                pendingPickerIsPfp = true
                                                imagePickerLauncher.launch("image/*")
                                            }
                                        )
                                        MediaSourceQuickTile(
                                            icon = Icons.Outlined.Videocam,
                                            label = "Video",
                                            selected = pfpType == "video",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                pendingPickerIsPfp = true
                                                videoPickerLauncher.launch("video/*")
                                            }
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                pendingPickerIsPfp = true
                                                systemFilePickerLauncher.launch(arrayOf("image/*", "video/*", "*/*"))
                                            },
                                            shape = pillShape,
                                            modifier = Modifier.weight(1f).height(42.dp)
                                        ) {
                                            Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Files"),
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1
                                            )
                                        }
                                        if (hasCustomPfp && pfpFile != null) {
                                            FilledTonalButton(
                                                onClick = {
                                                    isEditingPfp = true
                                                    editorMediaState = Triple(pfpFile, pfpType == "video", pfpType)
                                                },
                                                shape = pillShape,
                                                modifier = Modifier.weight(1.4f).height(42.dp)
                                            ) {
                                                Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Zoom, Blur & Dim"),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Card 2: PFP Layout & Shape (Size, Vertical Height, Shape) ────
                item {
                    RivoAnimatedSection(delayMs = 15L) {
                        Column {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("PFP Size, Height & Shape"),
                                style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                            )

                            RivoExpressiveCard {
                                // PFP Size Slider
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                Icons.Outlined.PhotoSizeSelectLarge,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("PFP Size"),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Adjust display size (50% is standard, 100% fills width)"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = pillShape,
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                            modifier = Modifier.padding(start = 8.dp)
                                        ) {
                                            Text(
                                                "${(pfpSize * 100).roundToInt()}%",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    RivoSlider(
                                        value = pfpSize,
                                        onValueChange = {
                                            pfpSize = it
                                            prefs.setFloat("${prefix}_custom_pfp_size", it)
                                        },
                                        valueRange = 0.10f..1.0f,
                                        steps = 17,
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                // PFP Height Position Slider (move PFP up and down)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                Icons.Outlined.Height,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("PFP Height Position"),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Move the contact PFP up or down on the call screen"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(start = 8.dp)
                                        ) {
                                            if (abs(pfpVerticalOffset) >= 0.02f) {
                                                Surface(
                                                    onClick = {
                                                        pfpVerticalOffset = 0f
                                                        prefs.setFloat("${prefix}_custom_pfp_vertical_offset", 0f)
                                                    },
                                                    shape = pillShape,
                                                    color = MaterialTheme.colorScheme.surfaceVariant
                                                ) {
                                                    Icon(
                                                        Icons.Default.Refresh,
                                                        contentDescription = "Reset PFP Height",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(4.dp).size(16.dp)
                                                    )
                                                }
                                            }
                                            Surface(
                                                shape = pillShape,
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                            ) {
                                                val heightLabel = if (abs(pfpVerticalOffset) < 0.02f) {
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Default")
                                                } else {
                                                    val pct = (pfpVerticalOffset * 100).roundToInt()
                                                    if (pct > 0) "+$pct%" else "$pct%"
                                                }
                                                Text(
                                                    heightLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                    RivoSlider(
                                        value = pfpVerticalOffset,
                                        onValueChange = { raw ->
                                            val snapped = if (abs(raw) < 0.04f) 0f else raw
                                            pfpVerticalOffset = snapped
                                            prefs.setFloat("${prefix}_custom_pfp_vertical_offset", snapped)
                                        },
                                        valueRange = -1.0f..1.0f,
                                        steps = 19,
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Higher"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Lower"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                // PFP Shape Chooser with live mini preview
                                RivoListItem(
                                    headline = "PFP Shape",
                                    supporting = com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry.getDisplayLabel(pfpShape),
                                    leadingIcon = if (pfpShape.contains("square")) Icons.Outlined.CropSquare else Icons.Outlined.AccountCircle,
                                    iconContainerColor = Color(0xFF673AB7),
                                    trailingStartContent = {
                                        val firstKey = com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry.parseShapeKeys(pfpShape).firstOrNull() ?: "circle"
                                        val miniShape = com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry.getShape(firstKey)
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(miniShape)
                                                .background(Color(0xFF673AB7).copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Person,
                                                contentDescription = null,
                                                tint = Color(0xFF673AB7),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    trailingIcon = Icons.Default.ChevronRight,
                                    onClick = {
                                        navigator.navigate(
                                            com.ramcosta.composedestinations.generated.destinations.PfpShapeChooserScreenDestination(
                                                title = "PFP Shape",
                                                shapePrefKey = "${prefix}_custom_pfp_shape",
                                                animatePrefKey = "${prefix}_custom_pfp_shape_animate"
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // ── Card 3: PFP Display Rules ───────────────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        Column {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("PFP Display Rules"),
                                style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                            )

                            RivoExpressiveCard {
                                RivoCheckboxListItem(
                                    headline = "Override if the contact has a PFP",
                                    supporting = "Show custom contact PFP or apply custom styles even when the contact has their own photo",
                                    leadingIcon = Icons.Outlined.AccountCircle,
                                    iconContainerColor = Color(0xFF9C27B0),
                                    checked = overrideExisting,
                                    onCheckedChange = {
                                        overrideExisting = it
                                        prefs.setBoolean("${prefix}_custom_pfp_override_existing", it)
                                    }
                                )

                                AnimatedVisibility(
                                    visible = overrideExisting,
                                    enter = fadeIn() + expandVertically(),
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    Column {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 32.dp, end = 16.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                        )
                                        RivoCheckboxListItem(
                                            headline = "All configurations Except the custom pfp",
                                            supporting = "Apply size, height, shape, zoom, blur, and font styling to the contact's original photo without replacing it",
                                            leadingIcon = Icons.Outlined.AutoAwesome,
                                            iconContainerColor = Color(0xFF009688),
                                            checked = exceptPfp,
                                            onCheckedChange = {
                                                exceptPfp = it
                                                prefs.setBoolean("${prefix}_custom_pfp_except_pfp", it)
                                            },
                                            modifier = Modifier.padding(start = 24.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                RivoCheckboxListItem(
                                    headline = "If the number or contact has no PFP then show the custom contact PFP",
                                    supporting = "Apply custom contact PFP for callers and numbers without a profile photo",
                                    leadingIcon = Icons.Outlined.Face,
                                    iconContainerColor = Color(0xFF4CAF50),
                                    checked = showForNoPfp,
                                    onCheckedChange = {
                                        showForNoPfp = it
                                        prefs.setBoolean("${prefix}_custom_pfp_show_for_no_pfp", it)
                                    }
                                )
                            }
                        }
                    }
                }

                // ── Card 4: Caller Info & Text Styling ──────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 25L) {
                        Column {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Caller Info & Text"),
                                style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                            )

                            RivoExpressiveCard {
                                if (!isContactSpecific) {
                                    RivoSwitchListItem(
                                        headline = "Show Phone Number",
                                        supporting = if (isIncoming) "Display caller phone number on incoming call screen" else "Display caller phone number on ongoing call screen",
                                        leadingIcon = Icons.Outlined.Call,
                                        iconContainerColor = Color(0xFF4CAF50),
                                        checked = showPhoneNumber,
                                        onCheckedChange = { enabled ->
                                            showPhoneNumber = enabled
                                            val key = if (isIncoming) PreferenceManager.KEY_INCOMING_SHOW_PHONE_NUMBER else PreferenceManager.KEY_ONGOING_SHOW_PHONE_NUMBER
                                            prefs.setBoolean(key, enabled)
                                        }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                }

                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.FormatColorText,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Caller Info Font Color"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // 2 Options: Default vs Custom
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            onClick = {
                                                fontColorMode = "default"
                                                prefs.setString(fontColorModeKey, "default")
                                            },
                                            shape = pillShape,
                                            color = if (fontColorMode == "default") MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.weight(1f).height(46.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    Icons.Outlined.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = if (fontColorMode == "default") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Default (Adaptive)"),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (fontColorMode == "default") FontWeight.Bold else FontWeight.Medium,
                                                    color = if (fontColorMode == "default") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }

                                        Surface(
                                            onClick = {
                                                fontColorMode = "custom"
                                                prefs.setString(fontColorModeKey, "custom")
                                                prefs.setInt(fontColorKey, customFontColorInt)
                                            },
                                            shape = pillShape,
                                            color = if (fontColorMode == "custom") MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.weight(1f).height(46.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = Color(customFontColorInt),
                                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                                                    modifier = Modifier.size(16.dp)
                                                ) {}
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Custom Color"),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (fontColorMode == "custom") FontWeight.Bold else FontWeight.Medium,
                                                    color = if (fontColorMode == "custom") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = fontColorMode == "custom",
                                        enter = fadeIn() + expandVertically(),
                                        exit = fadeOut() + shrinkVertically()
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                            InteractiveColorPicker(
                                                initialColor = Color(customFontColorInt),
                                                onColorChanged = { newColor ->
                                                    val argb = newColor.toArgb()
                                                    customFontColorInt = argb
                                                    prefs.setString(fontColorModeKey, "custom")
                                                    prefs.setInt(fontColorKey, argb)
                                                }
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Text Size Scale Slider
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.FormatSize,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Text Size"),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Surface(
                                                shape = pillShape,
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                            ) {
                                                Text(
                                                    "${(fontSizeScale * 100).roundToInt()}%",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        RivoSlider(
                                            value = fontSizeScale,
                                            onValueChange = { newScale ->
                                                fontSizeScale = newScale
                                                prefs.setFloat(fontSizeScaleKey, newScale)
                                            },
                                            valueRange = 0.70f..1.50f,
                                            steps = 15,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                RivoCheckboxListItem(
                                    headline = "Text Shadow",
                                    supporting = "Add shadow behind caller text for better readability",
                                    leadingIcon = Icons.Outlined.Layers,
                                    iconContainerColor = Color(0xFF3F51B5),
                                    checked = fontShadow,
                                    onCheckedChange = { isChecked ->
                                        fontShadow = isChecked
                                        prefs.setBoolean(fontShadowKey, isChecked)
                                    }
                                )
                            }
                        }
                    }
                }

                // ── Information & Explanation Box ────────────────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 30L) {
                        Surface(
                            shape = RoundedCornerShape((20f * roundScale).dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("When Contact PFP is set to None, contacts and numbers without a profile picture will show the default face vector icon."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOptionsPopup) {
        CustomBackgroundOptionsPopup(
            target = target,
            currentType = bgType,
            onDismiss = { showOptionsPopup = false },
            onSelectNone = {
                bgType = "none"
                prefs.setString("${prefix}_bg_type", "none")
                prefs.setString("${prefix}_bg_path", "")
                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Default background applied"), Toast.LENGTH_SHORT).show()
            },
            onSelectWallpaper = {
                bgType = "wallpaper"
                prefs.setString("${prefix}_bg_type", "wallpaper")
                prefs.setString("${prefix}_bg_path", "")
                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Current device wallpaper applied"), Toast.LENGTH_SHORT).show()
            },
            onOpenEditor = { file, isVideo, type ->
                isEditingPfp = false
                editorMediaState = Triple(file, isVideo, type)
                showOptionsPopup = false
            }
        )
    }

    if (showPfpOptionsPopup) {
        CustomBackgroundOptionsPopup(
            target = target,
            currentType = pfpType,
            dialogTitle = "Choose Contact PFP",
            dialogSubtitle = if (isIncoming) "Incoming Call Screen" else "Ongoing Call Screen",
            noneSubtitle = "Default face vector icon",
            onDismiss = { showPfpOptionsPopup = false },
            onSelectNone = {
                pfpType = "none"
                pfpPath = ""
                prefs.setString("${prefix}_custom_pfp_type", "none")
                prefs.setString("${prefix}_custom_pfp_path", "")
                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Default face icon applied"), Toast.LENGTH_SHORT).show()
            },
            onOpenEditor = { file, isVideo, type ->
                isEditingPfp = true
                editorMediaState = Triple(file, isVideo, type)
                showPfpOptionsPopup = false
            }
        )
    }

    if (showElementsThemePopup) {
        val dialogRoundScale = LocalCardCornerRadius.current.value.coerceAtLeast(0f) / 28f
        val dialogPillShape = rivoScaledPillShape()
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showElementsThemePopup = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { showElementsThemePopup = false }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape((28f * dialogRoundScale).dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 6.dp,
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape((14f * dialogRoundScale).dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Outlined.Palette,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Incoming UI Elements"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Slider & quick reply theme"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Option 1: App Preference
                        BackgroundOptionItem(
                            icon = Icons.Outlined.BrightnessAuto,
                            iconTint = MaterialTheme.colorScheme.primary,
                            iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            title = "App preference (Default)",
                            subtitle = "Follows appearance settings ($appThemePref)",
                            isSelected = elementsThemeMode == "auto" || elementsThemeMode == "app" || elementsThemeMode.isEmpty(),
                            onClick = {
                                elementsThemeMode = "auto"
                                val key = if (!contactKey.isNullOrEmpty()) "contact_${contactKey}_incoming_elements_theme" else PreferenceManager.KEY_INCOMING_ELEMENTS_THEME
                                prefs.setString(key, "auto")
                                showElementsThemePopup = false
                            }
                        )

                        // Option 2: Light Mode
                        BackgroundOptionItem(
                            icon = Icons.Outlined.LightMode,
                            iconTint = MaterialTheme.colorScheme.primary,
                            iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            title = "Light mode",
                            subtitle = "Always show light elements",
                            isSelected = elementsThemeMode == "light",
                            onClick = {
                                elementsThemeMode = "light"
                                val key = if (!contactKey.isNullOrEmpty()) "contact_${contactKey}_incoming_elements_theme" else PreferenceManager.KEY_INCOMING_ELEMENTS_THEME
                                prefs.setString(key, "light")
                                showElementsThemePopup = false
                            }
                        )

                        // Option 3: Dark Mode
                        BackgroundOptionItem(
                            icon = Icons.Outlined.DarkMode,
                            iconTint = MaterialTheme.colorScheme.primary,
                            iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            title = "Dark mode",
                            subtitle = "Always show dark elements",
                            isSelected = elementsThemeMode == "dark",
                            onClick = {
                                elementsThemeMode = "dark"
                                val key = if (!contactKey.isNullOrEmpty()) "contact_${contactKey}_incoming_elements_theme" else PreferenceManager.KEY_INCOMING_ELEMENTS_THEME
                                prefs.setString(key, "dark")
                                showElementsThemePopup = false
                            }
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showElementsThemePopup = false }, shape = dialogPillShape) {
                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"), fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun colorLerp(start: Color, stop: Color, fraction: Float): Color = androidx.compose.ui.graphics.lerp(start, stop, fraction)

@Composable
private fun MediaSourceQuickTile(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = rivoScaledPillShape(),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier.height(52.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Miniature Feature Button for Ongoing Call Screen Preview
 */
@Composable
private fun MiniOngoingButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    iconColor: Color,
    labelColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = containerColor,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
            color = labelColor
        )
    }
}

/**
 * Interactive 2D HSV Color Picker with touch spectrum canvas and pointer
 */
@Composable
internal fun InteractiveColorPicker(
    initialColor: Color,
    onColorChanged: (Color) -> Unit
) {
    val hsv = remember(initialColor) {
        val hsvArr = FloatArray(3)
        android.graphics.Color.colorToHSV(initialColor.toArgb(), hsvArr)
        hsvArr
    }

    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var saturation by remember { mutableFloatStateOf(hsv[1].coerceIn(0f, 1f)) }
    var value by remember { mutableFloatStateOf(hsv[2].coerceIn(0f, 1f)) }

    fun updateColor(newHue: Float, newSat: Float, newVal: Float) {
        hue = newHue
        saturation = newSat
        value = newVal
        val colorInt = android.graphics.Color.HSVToColor(floatArrayOf(newHue, newSat, newVal))
        onColorChanged(Color(colorInt))
    }

    val currentPureHueColor = remember(hue) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }
    val currentColor = remember(hue, saturation, value) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value)))
    }
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    val pickerCanvasCorner = RoundedCornerShape((appRoundness * (16f / 28f)).dp)
    val pillShape = rivoScaledPillShape()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 2D Saturation-Value Canvas with pointer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(pickerCanvasCorner)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), pickerCanvasCorner)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(hue) {
                        detectTapGestures { offset ->
                            val sat = (offset.x / size.width).coerceIn(0f, 1f)
                            val v = (1f - (offset.y / size.height)).coerceIn(0f, 1f)
                            updateColor(hue, sat, v)
                        }
                    }
                    .pointerInput(hue) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val sat = (change.position.x / size.width).coerceIn(0f, 1f)
                            val v = (1f - (change.position.y / size.height)).coerceIn(0f, 1f)
                            updateColor(hue, sat, v)
                        }
                    }
            ) {
                // Horizontal White -> Hue Gradient
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.White, currentPureHueColor)
                    )
                )
                // Vertical Transparent -> Black Gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black)
                    )
                )

                // Pointer circle
                val pointerX = saturation * size.width
                val pointerY = (1f - value) * size.height

                drawCircle(
                    color = Color.Black.copy(alpha = 0.5f),
                    radius = 12.dp.toPx(),
                    center = Offset(pointerX, pointerY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 10.dp.toPx(),
                    center = Offset(pointerX, pointerY)
                )
                drawCircle(
                    color = currentColor,
                    radius = 7.dp.toPx(),
                    center = Offset(pointerX, pointerY)
                )
            }
        }

        // Rainbow Hue Slider
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Hue Spectrum"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(pillShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Red, Color.Yellow, Color.Green,
                                Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                            )
                        )
                    )
            ) {
                RivoSlider(
                    value = hue,
                    onValueChange = { updateColor(it, saturation, value) },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.Transparent,
                        inactiveTrackColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxSize().offset(y = (-8).dp)
                )
            }
        }

        // Color Hex and Live Preview Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = CircleShape,
                    color = currentColor,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(28.dp)
                ) {}
                Text(
                    text = String.format("#%06X", (0xFFFFFF and currentColor.toArgb())),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Selected Color"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Preset Color Swatches
        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Quick Swatches"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val swatches = listOf(
            Color(0xFFFFFFFF), // Pure White
            Color(0xFFFFD54F), // Amber
            Color(0xFFFF7043), // Coral
            Color(0xFFE91E63), // Pink
            Color(0xFFBA68C8), // Purple
            Color(0xFF64B5F6), // Blue
            Color(0xFF4DD0E1), // Cyan
            Color(0xFF81C784), // Green
            Color(0xFFAED581), // Lime
            Color(0xFFB0BEC5)  // Cool Grey
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(swatches) { swatch ->
                val isSelected = (swatch.toArgb() and 0xFFFFFF) == (currentColor.toArgb() and 0xFFFFFF)
                Surface(
                    onClick = {
                        val swatchHsv = FloatArray(3)
                        android.graphics.Color.colorToHSV(swatch.toArgb(), swatchHsv)
                        updateColor(swatchHsv[0], swatchHsv[1], swatchHsv[2])
                    },
                    shape = CircleShape,
                    color = swatch,
                    border = if (isSelected) androidx.compose.foundation.BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
                             else androidx.compose.foundation.BorderStroke(1.dp, Color.Black.copy(alpha = 0.2f)),
                    modifier = Modifier.size(34.dp)
                ) {
                    if (isSelected) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Check, null, tint = if (swatch == Color.White) Color.Black else Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackgroundChoiceCard(
    icon: ImageVector,
    iconTint: Color,
    iconContainerColor: Color,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = rivoScaledPillShape(),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = iconContainerColor,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                )
                Text(
                    com.coolappstore.everdialer.by.svhp.controller.util.tr(subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
