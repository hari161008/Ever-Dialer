package com.coolappstore.everdialer.by.svhp.view.theme.expressive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.AppStrings
import com.coolappstore.everdialer.by.svhp.controller.util.LocalAppLanguage

/**
 * Metadata and Shape holder for Icon Shapes.
 */
data class IconShapeItem(
    val key: String,
    val label: String,
    val isDefault: Boolean = false,
    private val shapeBuilder: () -> Shape
) {
    val shape: Shape by lazy { shapeBuilder() }
}

/**
 * Registry of available icon shapes across the app.
 * Includes:
 * - "default": The app's original expressive / rounded shapes
 * - "circle": Standard circular icons
 * - "square": Sharp-cornered square icons
 * - 30 Material 3 Expressive shapes from PfpShapeRegistry
 */
object IconShapeRegistry {
    const val KEY_DEFAULT = "default"
    const val KEY_CIRCLE = "circle"
    const val KEY_SQUARE = "square"

    val Default = IconShapeItem(KEY_DEFAULT, "Default", isDefault = true) {
        RoundedCornerShape(14.dp)
    }

    val Circle = IconShapeItem(KEY_CIRCLE, "Circle") {
        CircleShape
    }

    // Square with completely sharp corners
    val Square = IconShapeItem(KEY_SQUARE, "Square") {
        RoundedCornerShape(0.dp)
    }

    /**
     * All available shapes for app icons (Default + Circle + Square + 30 expressive shapes).
     */
    val allShapes: List<IconShapeItem> by lazy {
        val list = mutableListOf<IconShapeItem>()
        list.add(Default)
        list.add(Circle)
        list.add(Square)
        PfpShapeRegistry.allShapes.forEach { pfpItem ->
            if (pfpItem.key != "circle" && pfpItem.key != "square") {
                list.add(
                    IconShapeItem(
                        key = pfpItem.key,
                        label = pfpItem.label,
                        isDefault = false
                    ) { pfpItem.shape }
                )
            }
        }
        list
    }

    private val shapesMap: Map<String, IconShapeItem> by lazy {
        allShapes.associateBy { it.key }
    }

    fun getShapeItem(key: String): IconShapeItem {
        return shapesMap[key] ?: Default
    }

    fun parseShapeKeys(keysString: String): List<String> {
        val list = keysString.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return if (list.isEmpty()) listOf(KEY_DEFAULT) else list
    }

    fun resolveShapeKey(keysString: String, seed: Any? = null): String {
        val keys = parseShapeKeys(keysString)
        if (keys.size <= 1) return keys.firstOrNull() ?: KEY_DEFAULT
        val hash = kotlin.math.abs((seed?.toString() ?: "app_icon").hashCode())
        return keys[hash % keys.size]
    }

    fun getDisplayLabel(keyOrKeys: String, isAnimate: Boolean = false, langCode: String = "en"): String {
        val keys = parseShapeKeys(keyOrKeys)
        val baseLabel = when {
            keys.size == 1 -> AppStrings.get(getShapeItem(keys[0]).label, langCode)
            else -> AppStrings.format("Random (%1\$d shapes)", langCode, keys.size)
        }
        return if (isAnimate) AppStrings.format("%1\$s · 360° Rotating", langCode, baseLabel) else baseLabel
    }

    @Composable
    fun localizedDisplayLabel(keyOrKeys: String, isAnimate: Boolean = false): String {
        return getDisplayLabel(keyOrKeys, isAnimate, LocalAppLanguage.current)
    }

    fun isExpressive(key: String): Boolean {
        return key != KEY_DEFAULT && key != KEY_CIRCLE && key != KEY_SQUARE && PfpShapeRegistry.isExpressive(key)
    }

    /**
     * Resolves the shape to apply to an icon container.
     * When [keyOrKeys] == "default", returns [defaultShape].
     * When [keyOrKeys] resolves to "square", returns sharp-cornered square (0.dp).
     */
    fun resolveShape(
        keyOrKeys: String,
        defaultShape: Shape,
        squareRadius: Dp = 0.dp,
        seed: Any? = null
    ): Shape {
        val key = resolveShapeKey(keyOrKeys, seed)
        return when (key) {
            KEY_DEFAULT -> defaultShape
            KEY_CIRCLE -> CircleShape
            KEY_SQUARE -> RoundedCornerShape(squareRadius)
            else -> PfpShapeRegistry.getShape(key)
        }
    }
}

/**
 * Animated rotating outer icon shape container with counter-rotated inner content.
 * Ensures the outer shape mask smoothly rotates 360° continuously while the inner icon
 * stays upright, stationary, and scaled by 1.18f to avoid unmasked edge gaps.
 */
@Composable
fun RotatingIconShapeContainer(
    shapeKey: String,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    animateRotation: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val isExpressive = IconShapeRegistry.isExpressive(shapeKey) ||
            (shape != null && shape != CircleShape && shape != RectangleShape && shapeKey != "square" && shapeKey != "circle" && shapeKey != "default")
    val effectiveShape = shape ?: if (shapeKey == IconShapeRegistry.KEY_SQUARE) {
        RoundedCornerShape(0.dp)
    } else if (shapeKey == IconShapeRegistry.KEY_CIRCLE) {
        CircleShape
    } else if (shapeKey == IconShapeRegistry.KEY_DEFAULT) {
        RoundedCornerShape(14.dp)
    } else {
        PfpShapeRegistry.getShape(shapeKey)
    }
    val shouldAnimate = isExpressive && animateRotation
    val rotationAngleProvider = LocalPfpRotationAngle.current

    Box(
        modifier = modifier
            .then(if (shouldAnimate) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
            .clip(effectiveShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (shouldAnimate) Modifier.graphicsLayer {
                        rotationZ = -rotationAngleProvider()
                        scaleX = 1.18f
                        scaleY = 1.18f
                    } else Modifier
                ),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}
