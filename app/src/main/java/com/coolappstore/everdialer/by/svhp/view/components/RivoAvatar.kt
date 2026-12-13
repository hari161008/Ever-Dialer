package com.coolappstore.everdialer.by.svhp.view.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import org.koin.compose.koinInject
import org.koin.core.context.GlobalContext
import kotlin.math.abs

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.Immutable

@Immutable
data class AvatarDisplayConfig(
    val showPicture: Boolean,
    val showFirstLetter: Boolean,
    val colorfulAvatars: Boolean,
    val solidIcons: Boolean,
    val solidIconsDynamic: Boolean,
    val isDark: Boolean,
    val solidStyle: String,
    val isSaturatedActive: Boolean,
    val solidBgColor: Color,
    val solidContentColor: Color,
    val pfpShapeKey: String = "circle",
    val animatePfpShape: Boolean = false,
    val pfpBgShapeScale: Float = 1.0f
)

val LocalAvatarDisplayConfig = compositionLocalOf<AvatarDisplayConfig?> { null }

@Composable
fun rememberAvatarDisplayConfig(
    prefs: PreferenceManager,
    settingsVersion: Int,
    shapeKeyPref: String = PreferenceManager.KEY_CONTACTS_PFP_SHAPE,
    animateShapePref: String = PreferenceManager.KEY_CONTACTS_PFP_SHAPE_ANIMATE
): AvatarDisplayConfig {
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val surfaceColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer

    return remember(settingsVersion, isDark, surfaceColor, primaryColor, primaryContainer, shapeKeyPref, animateShapePref) {
        val showPicture = prefs.getBoolean(PreferenceManager.KEY_SHOW_PICTURE, true)
        val showFirstLetter = prefs.getBoolean(PreferenceManager.KEY_SHOW_FIRST_LETTER, true)
        val colorfulAvatars = prefs.getBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, true)
        val solidIcons = prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false)
        val solidIconsDynamic = prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false)
        val solidStyle = prefs.getSolidIconsStyle(isDark)
        val isSaturatedActive = prefs.isSaturatedForTheme(isDark)
        val pfpShapeKey = prefs.getString(shapeKeyPref, "circle") ?: "circle"
        val animatePfpShape = prefs.getBoolean(animateShapePref, false)
        val pfpBgShapeScale = prefs.getPfpBgShapeScale(shapeKeyPref)
        val (solidBgColor, solidContentColor) = resolveSolidDynamicIconColors(
            primary = primaryColor,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            isDark = isDark,
            isSaturatedActive = isSaturatedActive,
            solidStyle = solidStyle
        )

        AvatarDisplayConfig(
            showPicture = showPicture,
            showFirstLetter = showFirstLetter,
            colorfulAvatars = colorfulAvatars,
            solidIcons = solidIcons,
            solidIconsDynamic = solidIconsDynamic,
            isDark = isDark,
            solidStyle = solidStyle,
            isSaturatedActive = isSaturatedActive,
            solidBgColor = solidBgColor,
            solidContentColor = solidContentColor,
            pfpShapeKey = pfpShapeKey,
            animatePfpShape = animatePfpShape,
            pfpBgShapeScale = pfpBgShapeScale
        )
    }
}

val avatarColors = listOf(
    Color(0xFFC62828), Color(0xFFAD1457), Color(0xFF6A1B9A), Color(0xFF4527A0),
    Color(0xFF283593), Color(0xFF1565C0), Color(0xFF0277BD), Color(0xFF00838F),
    Color(0xFF00695C), Color(0xFF2E7D32), Color(0xFF558B2F), Color(0xFF9E9D24),
    Color(0xFFF9A825), Color(0xFFFF8F00), Color(0xFFE65100), Color(0xFFBF360C)
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RivoAvatar(
    name: String,
    photoUri: String? = null,
    icon: ImageVector? = null,
    /** Optional explicit tint colour for vector icon tiles. */
    iconContainerColor: Color? = null,
    forcePersonIcon: Boolean = false,
    autoColorAvatars: Boolean? = null,
    obeySolidIcons: Boolean = true,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    size: androidx.compose.ui.unit.Dp? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    val localConfig = LocalAvatarDisplayConfig.current

    val showPicture: Boolean
    val showFirstLetter: Boolean
    val colorfulAvatars: Boolean
    val solidIcons: Boolean
    val solidIconsDynamic: Boolean
    val isDark: Boolean
    val solidStyle: String
    val isSaturatedActive: Boolean
    val solidBgColor: Color
    val solidContentColor: Color
    val fallbackPfpShape: String
    val fallbackAnimatePfp: Boolean
    val pfpBgShapeScale: Float

    if (localConfig != null) {
        showPicture = localConfig.showPicture
        showFirstLetter = localConfig.showFirstLetter
        colorfulAvatars = localConfig.colorfulAvatars
        solidIcons = localConfig.solidIcons
        solidIconsDynamic = localConfig.solidIconsDynamic
        isDark = localConfig.isDark
        solidStyle = localConfig.solidStyle
        isSaturatedActive = localConfig.isSaturatedActive
        solidBgColor = localConfig.solidBgColor
        solidContentColor = localConfig.solidContentColor
        fallbackPfpShape = "circle"
        fallbackAnimatePfp = false
        pfpBgShapeScale = localConfig.pfpBgShapeScale
    } else {
        val prefs = koinInject<PreferenceManager>()
        val settingsState by prefs.settingsChanged.collectAsState()

        showPicture     = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_SHOW_PICTURE, true) }
        showFirstLetter = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_SHOW_FIRST_LETTER, true) }
        colorfulAvatars = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, true) }
        solidIcons      = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
        solidIconsDynamic = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false) }
        fallbackPfpShape = remember(settingsState) { prefs.getSelectedPfpShape() }
        fallbackAnimatePfp = remember(settingsState) { prefs.isAnimatePfpShapeRotation() }
        pfpBgShapeScale = remember(settingsState) { prefs.getPfpBgShapeScale() }
        isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
        solidStyle = remember(settingsState, isDark) { prefs.getSolidIconsStyle(isDark) }

        isSaturatedActive = remember(settingsState, isDark) { prefs.isSaturatedForTheme(isDark) }
        val (sBg, sFg) = resolveSolidDynamicIconColors(
            primary = MaterialTheme.colorScheme.primary,
            primaryContainer = MaterialTheme.colorScheme.primaryContainer,
            onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer,
            isDark = isDark,
            isSaturatedActive = isSaturatedActive,
            solidStyle = solidStyle
        )
        solidBgColor = sBg
        solidContentColor = sFg
    }

    val effectiveColorfulAvatars = autoColorAvatars ?: colorfulAvatars
    val effectiveSolidIcons = if (obeySolidIcons) solidIcons else false

    val hasName  = name.trim().isNotEmpty()
    val colorKey = if (hasName) name else "unknown_caller"

    val (backgroundColor, contentColor) = when {
        iconContainerColor != null -> {
            if (effectiveSolidIcons) {
                if (solidIconsDynamic) solidBgColor to solidContentColor
                else {
                    val adjusted = adjustIconColorForTheme(iconContainerColor, isDark)
                    val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(adjusted.toArgb()) > 0.45
                    adjusted to (if (isBright) Color(0xFF1C1B1F) else Color.White)
                }
            } else {
                val adjusted = adjustIconColorForTheme(iconContainerColor, isDark)
                adjusted.copy(alpha = if (isDark) 0.22f else 0.14f) to adjusted
            }
        }
        icon != null -> {
            if (effectiveSolidIcons) {
                if (solidIconsDynamic) solidBgColor to solidContentColor
                else {
                    val fallbackCol = avatarColors[abs(colorKey.hashCode()) % avatarColors.size]
                    val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(fallbackCol.toArgb()) > 0.45
                    fallbackCol to (if (isBright) Color(0xFF1C1B1F) else Color.White)
                }
            } else MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        }
        effectiveColorfulAvatars -> avatarColors[abs(colorKey.hashCode()) % avatarColors.size] to Color.White
        effectiveSolidIcons -> solidBgColor to solidContentColor
        else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }

    val pfpShapeKey = localConfig?.pfpShapeKey ?: fallbackPfpShape
    val animatePfpShape = localConfig?.animatePfpShape ?: fallbackAnimatePfp
    val disableRotation = com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalDisableAvatarRotation.current
    val rotationAngleProvider = com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle.current
    val isExpressive = com.coolappstore.everdialer.by.svhp.view.theme.isMaterialExpressive()

    val effectiveSize = size?.let { it * pfpBgShapeScale }

    val (resolvedShape, shouldAnimateRotation) = remember(
        pfpShapeKey,
        animatePfpShape,
        disableRotation,
        name,
        photoUri,
        shape,
        effectiveSize,
        isExpressive
    ) {
        resolveRivoAvatarShapeAndSpin(
            name = name,
            photoUri = photoUri,
            pfpShapeKey = pfpShapeKey,
            animatePfpShape = animatePfpShape,
            disableRotation = disableRotation,
            isExpressive = isExpressive,
            explicitShape = shape,
            size = effectiveSize
        )
    }

    val clickModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            onClick = { onClick?.invoke() },
            onLongClick = onLongClick
        )
    } else {
        Modifier
    }

    if (effectiveSize != null) {
        val letterFontSize = (effectiveSize.value * 0.40f).coerceIn(10f, 72f).sp
        val iconSize       = (effectiveSize.value * 0.55f).coerceIn(14f, 130f).dp

        Box(
            modifier = modifier
                .size(effectiveSize)
                .then(if (shouldAnimateRotation) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                .background(backgroundColor, resolvedShape)
                .clip(resolvedShape)
                .then(clickModifier),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (shouldAnimateRotation) Modifier.graphicsLayer {
                            rotationZ = -rotationAngleProvider()
                            scaleX = 1.18f
                            scaleY = 1.18f
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    showPicture && !photoUri.isNullOrEmpty() -> {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    icon != null -> {
                        Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(iconSize))
                    }
                    !forcePersonIcon && showFirstLetter && hasName -> {
                        Text(
                            text = name.trim().take(1).uppercase(),
                            fontSize = letterFontSize,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                            lineHeight = letterFontSize
                        )
                    }
                    else -> {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = contentColor, modifier = Modifier.size(iconSize))
                    }
                }
            }
        }
    } else {
        BoxWithConstraints(
            modifier = modifier
                .then(if (shouldAnimateRotation) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                .background(backgroundColor, resolvedShape)
                .clip(resolvedShape)
                .then(clickModifier),
            contentAlignment = Alignment.Center
        ) {
            val letterFontSize = (maxWidth.value * 0.40f).coerceIn(14f, 72f).sp
            val iconSize       = (maxWidth.value * 0.55f).coerceIn(16f, 130f).dp

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (shouldAnimateRotation) Modifier.graphicsLayer {
                            rotationZ = -rotationAngleProvider()
                            scaleX = 1.18f
                            scaleY = 1.18f
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    showPicture && !photoUri.isNullOrEmpty() -> {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    icon != null -> {
                        Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(iconSize))
                    }
                    !forcePersonIcon && showFirstLetter && hasName -> {
                        Text(
                            text = name.trim().take(1).uppercase(),
                            fontSize = letterFontSize,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                            lineHeight = letterFontSize
                        )
                    }
                    else -> {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = contentColor, modifier = Modifier.size(iconSize))
                    }
                }
            }
        }
    }
}

internal fun resolveRivoAvatarShapeAndSpin(
    name: String,
    photoUri: String?,
    pfpShapeKey: String,
    animatePfpShape: Boolean,
    disableRotation: Boolean,
    isExpressive: Boolean,
    explicitShape: Shape = CircleShape,
    size: androidx.compose.ui.unit.Dp? = null
): Pair<Shape, Boolean> {
    val hasName = name.trim().isNotEmpty()
    val shapeKeys = com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry.parseShapeKeys(pfpShapeKey)
    val effectiveShapeKey = if (shapeKeys.size <= 1) {
        shapeKeys.firstOrNull() ?: "circle"
    } else {
        val hashKey = if (hasName) name else (photoUri ?: "unknown_caller")
        val idx = abs(hashKey.hashCode()) % shapeKeys.size
        shapeKeys[idx]
    }
    val isExpressivePfp = com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry.isExpressive(effectiveShapeKey) &&
        effectiveShapeKey != "circle" &&
        effectiveShapeKey != "square"
    val shouldAnimateRotation = !disableRotation && animatePfpShape && isExpressivePfp
    val resolvedShape = when {
        explicitShape != CircleShape -> explicitShape
        effectiveShapeKey == "square" -> RoundedCornerShape(
            if (size != null) (size.value * 0.35f).coerceIn(8f, 28f).dp else 16.dp
        )
        effectiveShapeKey != "circle" -> com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry.getShape(effectiveShapeKey)
        isExpressive -> {
            val avatarShapeList = com.coolappstore.everdialer.by.svhp.view.theme.expressive.PetalMaterialShapes.avatarShapes
            val key = if (hasName) name else (photoUri ?: "unknown_caller")
            val idx = abs(key.hashCode()) % avatarShapeList.size
            avatarShapeList[idx].toShape()
        }
        else -> explicitShape
    }
    return resolvedShape to shouldAnimateRotation
}
