package com.modiprincekr.thedialer.view.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.view.theme.expressive.PetalMaterialShapes
import com.modiprincekr.thedialer.view.theme.expressive.toPfpShape

data class IconShapeOption(
    val key: String,
    val label: String
)

/**
 * Resolves the active expressive Icon Shape and Icon Size / Inner Padding scaling
 * across RivoIconBox, RivoStatCard, TopBar settings pill, Tiles, and Pickers.
 */
object IconShapeHelper {
    val allShapes: List<IconShapeOption> = listOf(
        IconShapeOption(PreferenceManager.ICON_SHAPE_CIRCLE, "Circle"),
        IconShapeOption(PreferenceManager.ICON_SHAPE_SQUIRCLE, "Squircle"),
        IconShapeOption(PreferenceManager.ICON_SHAPE_ROUNDED_SQUARE, "Rounded Square"),
        IconShapeOption(PreferenceManager.ICON_SHAPE_TEARDROP, "Teardrop"),
        IconShapeOption(PreferenceManager.ICON_SHAPE_PEBBLE, "Pebble"),
        IconShapeOption(PreferenceManager.ICON_SHAPE_HEXAGON, "Hexagon"),
        IconShapeOption(PreferenceManager.ICON_SHAPE_CLOVER, "Clover")
    )

    private val squircleShape: Shape = RoundedCornerShape(percent = 36)
    private val teardropShape: Shape = RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomStartPercent = 50,
        bottomEndPercent = 14
    )
    private val pebbleShape: Shape = RoundedCornerShape(
        topStartPercent = 42,
        topEndPercent = 28,
        bottomStartPercent = 26,
        bottomEndPercent = 44
    )
    private val hexagonShape: Shape by lazy {
        RoundedPolygon(numVertices = 6, rounding = CornerRounding(0.22f, 0.5f)).toPfpShape()
    }
    private val cloverShape: Shape by lazy {
        PetalMaterialShapes.Clover4Leaf.toShape()
    }

    fun labelFor(key: String): String =
        allShapes.firstOrNull { it.key == key }?.label ?: "Rounded Square"

    fun resolveShape(shapeKey: String, containerSize: Dp): Shape {
        return when (shapeKey) {
            PreferenceManager.ICON_SHAPE_CIRCLE -> CircleShape
            PreferenceManager.ICON_SHAPE_SQUIRCLE -> squircleShape
            PreferenceManager.ICON_SHAPE_TEARDROP -> teardropShape
            PreferenceManager.ICON_SHAPE_PEBBLE -> pebbleShape
            PreferenceManager.ICON_SHAPE_HEXAGON -> hexagonShape
            PreferenceManager.ICON_SHAPE_CLOVER -> cloverShape
            else -> RoundedCornerShape((containerSize.value * 0.28f).dp)
        }
    }

    /**
     * Scales inner icon size inversely with padding scale so lower inner padding renders larger glyph inside box.
     */
    fun scaledIconDp(baseIconSize: Dp, sizeScale: Float, innerPaddingScale: Float): Dp {
        val factor = (sizeScale / innerPaddingScale.coerceIn(0.6f, 1.4f)).coerceIn(0.6f, 1.6f)
        return (baseIconSize.value * factor).dp
    }
}
