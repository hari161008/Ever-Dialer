package com.coolappstore.everdialer.by.svhp.view.theme.expressive

import android.graphics.Matrix
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath

/**
 * Normalizes an Android Path so that its bounds are perfectly centered within [targetWidth]
 * and [targetHeight] and scaled to occupy [fillFraction] of the minimum dimension.
 * This guarantees consistent visual size across all 32 shapes everywhere in the app.
 */
fun normalizePath(
    path: AndroidPath,
    targetWidth: Float,
    targetHeight: Float,
    fillFraction: Float = 0.96f
) {
    val bounds = RectF()
    path.computeBounds(bounds, true)
    if (bounds.width() <= 0f || bounds.height() <= 0f) return
    val maxDim = maxOf(bounds.width(), bounds.height())
    val targetDim = minOf(targetWidth, targetHeight) * fillFraction
    val scale = targetDim / maxDim
    val matrix = Matrix()
    matrix.postTranslate(-bounds.centerX(), -bounds.centerY())
    matrix.postScale(scale, scale)
    matrix.postTranslate(targetWidth / 2f, targetHeight / 2f)
    path.transform(matrix)
}

/**
 * Converts a [RoundedPolygon] into a Compose [Shape] with optional pre-rotation and scaling,
 * automatically normalized to maintain identical visual avatar size.
 */
fun RoundedPolygon.toPfpShape(
    rotationDegrees: Float = 0f,
    scaleX: Float = 1f,
    scaleY: Float = 1f
): Shape {
    return GenericShape { size, _ ->
        val androidPath = this@toPfpShape.toPath()
        val matrix = Matrix()
        if (scaleX != 1f || scaleY != 1f) {
            matrix.postScale(scaleX, scaleY)
        }
        if (rotationDegrees != 0f) {
            matrix.postRotate(rotationDegrees)
        }
        androidPath.transform(matrix)
        normalizePath(androidPath, size.width, size.height, 0.96f)
        this.addPath(androidPath.asComposePath())
    }
}

/**
 * Metadata and Shape holder for PFP Shapes.
 */
data class PfpShapeItem(
    val key: String,
    val label: String,
    val isExpressive: Boolean = true,
    private val shapeBuilder: () -> Shape
) {
    val shape: Shape by lazy { shapeBuilder() }
}

/**
 * Complete library of 32 PFP Shapes:
 * - 2 Standard: Circle (Default), Square
 * - 30 Material 3 Expressive Shapes
 */
object PfpShapeRegistry {

    // 1. Diamond (rounded)
    val Diamond = PfpShapeItem("diamond", "Diamond") {
        RoundedPolygon(numVertices = 4, rounding = CornerRounding(0.28f, 0.55f))
            .toPfpShape(rotationDegrees = 45f)
    }

    // 2. Soft Star (8-Point)
    val SoftStar8 = PfpShapeItem("soft_star_8", "Soft Star (8-Point)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 8,
            innerRadius = 0.70f,
            rounding = CornerRounding(0.35f, 0.70f)
        ).toPfpShape()
    }

    // 3. Hexagon
    val RoundedHexagon = PfpShapeItem("rounded_hexagon", "Hexagon") {
        RoundedPolygon(numVertices = 6, rounding = CornerRounding(0.22f, 0.55f))
            .toPfpShape()
    }

    // 4. Arch (flat bottom, curved top)
    val Arch = PfpShapeItem("arch", "Arch") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val r = s / 2f
            val botR = s * 0.18f
            path.moveTo(0f, r)
            path.arcTo(RectF(0f, 0f, s, r * 2f), 180f, 180f, false)
            path.lineTo(s, s - botR)
            path.arcTo(RectF(s - botR * 2f, s - botR * 2f, s, s), 0f, 90f, false)
            path.lineTo(botR, s)
            path.arcTo(RectF(0f, s - botR * 2f, botR * 2f, s), 90f, 90f, false)
            path.close()
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 5. Octagon (distinct 8-sided shape)
    val WideHexagon = PfpShapeItem("wide_hexagon", "Octagon") {
        RoundedPolygon(numVertices = 8, rounding = CornerRounding(0.22f, 0.55f))
            .toPfpShape(rotationDegrees = 22.5f)
    }

    // 6. Bubbly Cloud (smooth unioned cumulus cloud with wide PFP center)
    val Cloud10 = PfpShapeItem("cloud_10", "Cloud") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            // Rounded base connecting left and right puffs
            path.addRoundRect(
                RectF(s * 0.04f, s * 0.48f, s * 0.96f, s * 0.82f),
                s * 0.17f, s * 0.17f,
                AndroidPath.Direction.CW
            )
            // Left puff
            val leftPuff = AndroidPath().apply {
                addCircle(s * 0.24f, s * 0.56f, s * 0.22f, AndroidPath.Direction.CW)
            }
            path.op(leftPuff, AndroidPath.Op.UNION)
            // Main top puff
            val topPuff = AndroidPath().apply {
                addCircle(s * 0.46f, s * 0.36f, s * 0.27f, AndroidPath.Direction.CW)
            }
            path.op(topPuff, AndroidPath.Op.UNION)
            // Secondary right-top puff
            val midRightPuff = AndroidPath().apply {
                addCircle(s * 0.69f, s * 0.45f, s * 0.21f, AndroidPath.Direction.CW)
            }
            path.op(midRightPuff, AndroidPath.Op.UNION)
            // Right puff
            val rightPuff = AndroidPath().apply {
                addCircle(s * 0.80f, s * 0.60f, s * 0.18f, AndroidPath.Direction.CW)
            }
            path.op(rightPuff, AndroidPath.Op.UNION)
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 7. Clover (4-Leaf)
    val Clover4 = PfpShapeItem("clover_4", "Clover (4-Leaf)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 4,
            innerRadius = 0.62f,
            rounding = CornerRounding(0.65f, 0.96f)
        ).toPfpShape(rotationDegrees = 45f)
    }

    // 8. Tilted Squircle
    val TiltedSquircle = PfpShapeItem("tilted_squircle", "Tilted Squircle") {
        RoundedPolygon(numVertices = 4, rounding = CornerRounding(0.38f, 0.85f))
            .toPfpShape(rotationDegrees = 22.5f)
    }

    // 9. Sunburst (16-Ray)
    val Sunburst16 = PfpShapeItem("sunburst_16", "Sunburst (16-Ray)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 16,
            innerRadius = 0.78f,
            rounding = CornerRounding(0.20f, 0.48f)
        ).toPfpShape()
    }

    // 10. Star (12-Point)
    val Star12 = PfpShapeItem("star_12", "Star (12-Point)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 12,
            innerRadius = 0.72f,
            rounding = CornerRounding(0.24f, 0.55f)
        ).toPfpShape()
    }

    // 11. Squircle
    val Squircle = PfpShapeItem("squircle", "Squircle") {
        RoundedPolygon(numVertices = 4, rounding = CornerRounding(0.48f, 0.90f))
            .toPfpShape()
    }

    // 12. Scallop (8-Wave)
    val Scallop8 = PfpShapeItem("scallop_8", "Scallop (8-Wave)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 8,
            innerRadius = 0.82f,
            rounding = CornerRounding(0.40f, 0.88f)
        ).toPfpShape()
    }

    // 13. Rounded Triangle (upright, plump PFP-friendly center)
    val RoundedTriangle = PfpShapeItem("rounded_triangle", "Rounded Triangle") {
        RoundedPolygon(numVertices = 3, rounding = CornerRounding(0.36f, 0.76f))
            .toPfpShape(rotationDegrees = -90f)
    }

    // 14. Flower (8-Petal)
    val Flower8 = PfpShapeItem("flower_8", "Flower (8-Petal)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 8,
            innerRadius = 0.68f,
            rounding = CornerRounding(0.58f, 0.96f)
        ).toPfpShape()
    }

    // 15. Pentagon
    val RoundedPentagon = PfpShapeItem("rounded_pentagon", "Pentagon") {
        RoundedPolygon(numVertices = 5, rounding = CornerRounding(0.26f, 0.58f))
            .toPfpShape(rotationDegrees = -18f)
    }

    // 16. Lemon / Eye (plump wide-bodied almond vesica so PFP face is clearly visible)
    val TiltedOval = PfpShapeItem("tilted_oval", "Lemon / Eye") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            path.moveTo(s * 0.04f, s * 0.50f)
            path.cubicTo(s * 0.14f, s * 0.12f, s * 0.86f, s * 0.12f, s * 0.96f, s * 0.50f)
            path.cubicTo(s * 0.86f, s * 0.88f, s * 0.14f, s * 0.88f, s * 0.04f, s * 0.50f)
            path.close()
            val matrix = Matrix()
            matrix.postRotate(-22f, s / 2f, s / 2f)
            path.transform(matrix)
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 17. Diagonal Pill (plump wide capsule so PFP face remains clearly visible)
    val DiagonalPill = PfpShapeItem("diagonal_pill", "Diagonal Pill") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val pillW = s * 0.72f
            val pillH = s * 0.98f
            val r = pillW / 2f
            val rect = RectF(-pillW / 2f, -pillH / 2f, pillW / 2f, pillH / 2f)
            path.addRoundRect(rect, r, r, AndroidPath.Direction.CW)
            val matrix = Matrix()
            matrix.postRotate(32f)
            path.transform(matrix)
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 18. Heart (full-cheeked heart with wide PFP visibility)
    val Heart = PfpShapeItem("heart", "Heart") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            path.moveTo(s * 0.50f, s * 0.93f)
            path.cubicTo(s * 0.05f, s * 0.66f, 0f, s * 0.38f, 0f, s * 0.24f)
            path.cubicTo(0f, s * 0.06f, s * 0.18f, 0f, s * 0.35f, 0f)
            path.cubicTo(s * 0.44f, 0f, s * 0.49f, s * 0.07f, s * 0.50f, s * 0.18f)
            path.cubicTo(s * 0.51f, s * 0.07f, s * 0.56f, 0f, s * 0.65f, 0f)
            path.cubicTo(s * 0.82f, 0f, s, s * 0.06f, s, s * 0.24f)
            path.cubicTo(s, s * 0.38f, s * 0.95f, s * 0.66f, s * 0.50f, s * 0.93f)
            path.close()
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 19. Pixel Square (crisp stepped corners with generous center)
    val PixelSquare = PfpShapeItem("pixel_square", "Pixel Square") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val step = s * 0.11f
            path.moveTo(step, 0f)
            path.lineTo(s - step, 0f)
            path.lineTo(s - step, step)
            path.lineTo(s, step)
            path.lineTo(s, s - step)
            path.lineTo(s - step, s - step)
            path.lineTo(s - step, s)
            path.lineTo(step, s)
            path.lineTo(step, s - step)
            path.lineTo(0f, s - step)
            path.lineTo(0f, step)
            path.lineTo(step, step)
            path.close()
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 20. Sharp Star (12-Point)
    val SharpStar12 = PfpShapeItem("sharp_star_12", "Sharp Star (12-Point)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 12,
            innerRadius = 0.66f,
            rounding = CornerRounding(0.10f, 0.25f)
        ).toPfpShape()
    }

    // 21. Double Bun (plump twin-lobe peanut capsule with wide PFP visibility)
    val DoubleBun = PfpShapeItem("double_bun", "Double Bun") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            path.moveTo(s * 0.50f, s * 0.14f)
            path.cubicTo(s * 0.68f, s * 0.04f, s * 0.96f, s * 0.14f, s * 0.96f, s * 0.50f)
            path.cubicTo(s * 0.96f, s * 0.86f, s * 0.68f, s * 0.96f, s * 0.50f, s * 0.86f)
            path.cubicTo(s * 0.32f, s * 0.96f, s * 0.04f, s * 0.86f, s * 0.04f, s * 0.50f)
            path.cubicTo(s * 0.04f, s * 0.14f, s * 0.32f, s * 0.04f, s * 0.50f, s * 0.14f)
            path.close()
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 22. Shield (arched royal shield crest with wide upper body)
    val SoftTriangle = PfpShapeItem("soft_triangle", "Shield") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            path.moveTo(s * 0.14f, s * 0.12f)
            path.quadTo(s * 0.50f, s * 0.04f, s * 0.86f, s * 0.12f)
            path.quadTo(s * 0.93f, s * 0.14f, s * 0.93f, s * 0.24f)
            path.cubicTo(s * 0.93f, s * 0.56f, s * 0.74f, s * 0.82f, s * 0.50f, s * 0.95f)
            path.cubicTo(s * 0.26f, s * 0.82f, s * 0.07f, s * 0.56f, s * 0.07f, s * 0.24f)
            path.quadTo(s * 0.07f, s * 0.14f, s * 0.14f, s * 0.12f)
            path.close()
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 23. Teardrop (Material/Adaptive circular head with crisp bottom-right corner)
    val Dome = PfpShapeItem("dome", "Teardrop") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val half = s / 2f
            val cornerR = s * 0.16f
            val radii = floatArrayOf(
                half, half,       // Top-left
                half, half,       // Top-right
                cornerR, cornerR, // Bottom-right teardrop point
                half, half        // Bottom-left
            )
            path.addRoundRect(RectF(0f, 0f, s, s), radii, AndroidPath.Direction.CW)
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 24. Star (5-Point) (plump expressive 5-point star)
    val Scallop10 = PfpShapeItem("scallop_10", "Star (5-Point)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 5,
            innerRadius = 0.60f,
            rounding = CornerRounding(0.28f, 0.65f)
        ).toPfpShape(rotationDegrees = -18f)
    }

    // 25. Cross (Plus) (plump rounded Swiss cross so PFP face fits inside)
    val Scallop12 = PfpShapeItem("scallop_12", "Cross (Plus)") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val t = s * 0.52f
            val arm = (s - t) / 2f
            val r = s * 0.16f
            val rectH = RectF(0f, arm, s, arm + t)
            val rectV = RectF(arm, 0f, arm + t, s)
            path.addRoundRect(rectH, r, r, AndroidPath.Direction.CW)
            val pathV = AndroidPath()
            pathV.addRoundRect(rectV, r, r, AndroidPath.Direction.CW)
            path.op(pathV, AndroidPath.Op.UNION)
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 26. Flower (6-Petal)
    val WavyCircle10 = PfpShapeItem("wavy_circle_10", "Flower (6-Petal)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 6,
            innerRadius = 0.68f,
            rounding = CornerRounding(0.58f, 0.94f)
        ).toPfpShape()
    }

    // 27. Organic Pebble (smooth, balanced expressive pebble)
    val SoftHexagon = PfpShapeItem("soft_hexagon", "Organic Pebble") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            path.moveTo(s * 0.34f, s * 0.06f)
            path.cubicTo(s * 0.72f, s * 0.04f, s * 0.96f, s * 0.24f, s * 0.94f, s * 0.58f)
            path.cubicTo(s * 0.92f, s * 0.88f, s * 0.66f, s * 0.96f, s * 0.36f, s * 0.92f)
            path.cubicTo(s * 0.10f, s * 0.88f, s * 0.04f, s * 0.60f, s * 0.08f, s * 0.34f)
            path.cubicTo(s * 0.11f, s * 0.16f, s * 0.20f, s * 0.07f, s * 0.34f, s * 0.06f)
            path.close()
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 28. Cushion (Pillow) (smooth Material 3 Expressive 4-corner cushion)
    val Cushion4 = PfpShapeItem("cushion_4", "Cushion") {
        RoundedPolygon.star(
            numVerticesPerRadius = 4,
            innerRadius = 0.80f,
            rounding = CornerRounding(0.45f, 0.90f)
        ).toPfpShape(rotationDegrees = 45f)
    }

    // 29. Gear (Cog) (smooth precision-rounded 8-tooth cog)
    val SoftClover4 = PfpShapeItem("soft_clover_4", "Gear (Cog)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 8,
            innerRadius = 0.78f,
            rounding = CornerRounding(0.24f, 0.55f)
        ).toPfpShape()
    }

    // 30. Medallion Stamp
    val Cookie16 = PfpShapeItem("cookie_16", "Medallion Stamp") {
        RoundedPolygon.star(
            numVerticesPerRadius = 16,
            innerRadius = 0.80f,
            rounding = CornerRounding(0.18f, 0.40f)
        ).toPfpShape()
    }

    // 31. Fan (quarter-circle sector on top-right with rounded remaining corners)
    val Fan = PfpShapeItem("fan", "Fan") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val radii = floatArrayOf(
                s * 0.10f, s * 0.10f, // Top-left
                s * 0.88f, s * 0.88f, // Top-right huge quarter-circle arc
                s * 0.12f, s * 0.12f, // Bottom-right
                s * 0.18f, s * 0.18f  // Bottom-left
            )
            path.addRoundRect(RectF(0f, 0f, s, s), radii, AndroidPath.Direction.CW)
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 32. Gem (vertical point-top rounded hexagon)
    val Gem = PfpShapeItem("gem", "Gem") {
        RoundedPolygon(numVertices = 6, rounding = CornerRounding(0.24f, 0.60f))
            .toPfpShape(rotationDegrees = 90f)
    }

    // 33. Ghost (arch top with concave wave bottom between twin rounded feet)
    val Ghost = PfpShapeItem("ghostish", "Ghost") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val r = s / 2f
            path.moveTo(0f, r)
            path.arcTo(RectF(0f, 0f, s, s), 180f, 180f, false)
            path.lineTo(s, s * 0.78f)
            path.cubicTo(s, s * 0.94f, s * 0.86f, s * 0.98f, s * 0.72f, s * 0.92f)
            path.cubicTo(s * 0.58f, s * 0.85f, s * 0.42f, s * 0.85f, s * 0.28f, s * 0.92f)
            path.cubicTo(s * 0.14f, s * 0.98f, 0f, s * 0.94f, 0f, s * 0.78f)
            path.close()
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 34. Pixel Triangle (right-pointing 11-band stepped pyramid)
    val PixelTriangle = PfpShapeItem("pixel_triangle", "Pixel Triangle") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val w = s * 0.78f
            val widths = floatArrayOf(0.24f, 0.40f, 0.56f, 0.72f, 0.86f, 1.00f, 0.86f, 0.72f, 0.56f, 0.40f, 0.24f)
            val bands = widths.size
            val bandH = s / bands
            for (i in 0 until bands) {
                val top = i * bandH
                val bot = (i + 1) * bandH
                path.addRect(0f, top, w * widths[i], bot, AndroidPath.Direction.CW)
            }
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 35. Blossom (4-Leaf) (+ oriented overlapping circular leaves)
    val FourLeafBlossom = PfpShapeItem("clover_ortho", "Blossom (4-Leaf)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 4,
            innerRadius = 0.68f,
            rounding = CornerRounding(0.65f, 0.96f)
        ).toPfpShape(rotationDegrees = 0f)
    }

    // 36. Semi Circle (smooth dome arch with flat bottom & rounded corners)
    val SemiCircle = PfpShapeItem("semi_circle", "Semi Circle") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val h = s * 0.62f
            val botR = s * 0.14f
            path.moveTo(0f, s * 0.50f)
            path.arcTo(RectF(0f, 0f, s, s), 180f, 180f, false)
            path.lineTo(s, h - botR)
            path.arcTo(RectF(s - botR * 2f, h - botR * 2f, s, h), 0f, 90f, false)
            path.lineTo(botR, h)
            path.arcTo(RectF(0f, h - botR * 2f, botR * 2f, h), 90f, 90f, false)
            path.close()
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 37. Slanted (rounded slanted parallelogram)
    val Slanted = PfpShapeItem("slanted", "Slanted") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val p0x = s * 0.16f; val p0y = s * 0.04f
            val p1x = s * 0.98f; val p1y = s * 0.04f
            val p2x = s * 0.84f; val p2y = s * 0.96f
            val p3x = s * 0.02f; val p3y = s * 0.96f
            val t = 0.22f
            path.moveTo(p0x + (p3x - p0x) * t, p0y + (p3y - p0y) * t)
            path.quadTo(p0x, p0y, p0x + (p1x - p0x) * t, p0y + (p1y - p0y) * t)
            path.lineTo(p1x + (p0x - p1x) * t, p1y + (p0y - p1y) * t)
            path.quadTo(p1x, p1y, p1x + (p2x - p1x) * t, p1y + (p2y - p1y) * t)
            path.lineTo(p2x + (p1x - p2x) * t, p2y + (p1y - p2y) * t)
            path.quadTo(p2x, p2y, p2x + (p3x - p2x) * t, p2y + (p3y - p2y) * t)
            path.lineTo(p3x + (p2x - p3x) * t, p3y + (p2y - p3y) * t)
            path.quadTo(p3x, p3y, p3x + (p0x - p3x) * t, p3y + (p0y - p3y) * t)
            path.close()
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 38. Daisy (16-Petal)
    val Daisy16 = PfpShapeItem("daisy_16", "Daisy (16-Petal)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 16,
            innerRadius = 0.58f,
            rounding = CornerRounding(0.45f, 0.85f)
        ).toPfpShape(rotationDegrees = 11.25f)
    }

    // 39. Burst (10-Point)
    val Burst10 = PfpShapeItem("soft_burst_10", "Burst (10-Point)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 10,
            innerRadius = 0.74f,
            rounding = CornerRounding(0.28f, 0.65f)
        ).toPfpShape(rotationDegrees = 18f)
    }

    // 40. Tilted Oval (smooth diagonal ellipse)
    val PlumpOval = PfpShapeItem("plump_oval", "Tilted Oval") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val rx = s * 0.49f
            val ry = s * 0.35f
            path.addOval(RectF(-rx, -ry, rx, ry), AndroidPath.Direction.CW)
            val matrix = Matrix()
            matrix.postRotate(-45f)
            path.transform(matrix)
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 41. Pixel Circle (symmetric 4-step-per-quadrant pixel circle)
    val PixelCircle = PfpShapeItem("pixel_circle", "Pixel Circle") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            path.addRect(s * 0.30f, 0f, s * 0.70f, s, AndroidPath.Direction.CW)
            path.addRect(s * 0.16f, s * 0.08f, s * 0.84f, s * 0.92f, AndroidPath.Direction.CW)
            path.addRect(s * 0.08f, s * 0.16f, s * 0.92f, s * 0.84f, AndroidPath.Direction.CW)
            path.addRect(0f, s * 0.30f, s, s * 0.70f, AndroidPath.Direction.CW)
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 42. Twin Bun (vertically stacked horizontal pills with pinched waist)
    val TwinBun = PfpShapeItem("vertical_bun", "Twin Bun") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            val pillH = s * 0.515f
            val r = pillH / 2f
            path.addRoundRect(RectF(s * 0.02f, 0f, s * 0.98f, pillH), r, r, AndroidPath.Direction.CW)
            val bottomPill = AndroidPath().apply {
                addRoundRect(RectF(s * 0.02f, s - pillH, s * 0.98f, s), r, r, AndroidPath.Direction.CW)
            }
            path.op(bottomPill, AndroidPath.Op.UNION)
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 43. Spark (16-Ray)
    val Spark16 = PfpShapeItem("spark_16", "Spark (16-Ray)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 16,
            innerRadius = 0.46f,
            rounding = CornerRounding(0.05f, 0.14f)
        ).toPfpShape()
    }

    // 44. Arch Triangle (rounded triangle with concave bottom arch)
    val ConcaveTriangle = PfpShapeItem("clam_triangle", "Arch Triangle") {
        GenericShape { size, _ ->
            val path = AndroidPath()
            val s = minOf(size.width, size.height)
            path.moveTo(s * 0.37f, s * 0.18f)
            path.quadTo(s * 0.50f, s * 0.01f, s * 0.63f, s * 0.18f)
            path.lineTo(s * 0.94f, s * 0.68f)
            path.cubicTo(s * 1.02f, s * 0.84f, s * 0.92f, s * 0.94f, s * 0.76f, s * 0.89f)
            path.cubicTo(s * 0.59f, s * 0.83f, s * 0.41f, s * 0.83f, s * 0.24f, s * 0.89f)
            path.cubicTo(s * 0.08f, s * 0.94f, -s * 0.02f, s * 0.84f, s * 0.06f, s * 0.68f)
            path.close()
            normalizePath(path, size.width, size.height, 0.96f)
            this.addPath(path.asComposePath())
        }
    }

    // 45. Cookie (9-Sided)
    val Cookie9 = PfpShapeItem("cookie_9", "Cookie (9-Sided)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 9,
            innerRadius = 0.87f,
            rounding = CornerRounding(0.42f, 0.88f)
        ).toPfpShape()
    }

    // 46. Cookie (7-Sided)
    val Cookie7 = PfpShapeItem("cookie_7", "Cookie (7-Sided)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 7,
            innerRadius = 0.85f,
            rounding = CornerRounding(0.44f, 0.88f)
        ).toPfpShape(rotationDegrees = -90f)
    }

    // 47. Cookie (6-Sided)
    val Cookie6 = PfpShapeItem("cookie_6", "Cookie (6-Sided)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 6,
            innerRadius = 0.86f,
            rounding = CornerRounding(0.44f, 0.88f)
        ).toPfpShape(rotationDegrees = 90f)
    }

    // 48. Cookie (4-Sided)
    val Cookie4 = PfpShapeItem("cookie_4", "Cookie (4-Sided)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 4,
            innerRadius = 0.68f,
            rounding = CornerRounding(0.48f, 0.90f)
        ).toPfpShape(rotationDegrees = 45f)
    }

    // 49. Cookie (12-Sided)
    val Cookie12 = PfpShapeItem("cookie_12", "Cookie (12-Sided)") {
        RoundedPolygon.star(
            numVerticesPerRadius = 12,
            innerRadius = 0.89f,
            rounding = CornerRounding(0.35f, 0.85f)
        ).toPfpShape()
    }

    // Standard Shapes
    val Circle = PfpShapeItem("circle", "Circle (Default)", isExpressive = false) { CircleShape }
    val Square = PfpShapeItem("square", "Square", isExpressive = false) { RoundedCornerShape(18.dp) }

    /**
     * All 32 shapes in organized order.
     */
    val allShapes: List<PfpShapeItem> by lazy {
        listOf(
            Circle,
            Square,
            Diamond,
            SoftStar8,
            RoundedHexagon,
            Arch,
            WideHexagon,
            Cloud10,
            Clover4,
            TiltedSquircle,
            Sunburst16,
            Star12,
            Squircle,
            Scallop8,
            RoundedTriangle,
            Flower8,
            RoundedPentagon,
            TiltedOval,
            DiagonalPill,
            Heart,
            PixelSquare,
            SharpStar12,
            DoubleBun,
            SoftTriangle,
            Dome,
            Scallop10,
            Scallop12,
            WavyCircle10,
            SoftHexagon,
            Cushion4,
            SoftClover4,
            Cookie16,
            Fan,
            Gem,
            Ghost,
            PixelTriangle,
            FourLeafBlossom,
            SemiCircle,
            Slanted,
            Daisy16,
            Burst10,
            PlumpOval,
            PixelCircle,
            TwinBun,
            Spark16,
            ConcaveTriangle,
            Cookie9,
            Cookie7,
            Cookie6,
            Cookie4,
            Cookie12
        )
    }

    private val shapesMap: Map<String, PfpShapeItem> by lazy {
        allShapes.associateBy { it.key }
    }

    fun getShapeItem(key: String): PfpShapeItem {
        return shapesMap[key] ?: Circle
    }

    fun getShape(key: String): Shape {
        return (shapesMap[key] ?: Circle).shape
    }

    fun isExpressive(key: String): Boolean {
        return shapesMap[key]?.isExpressive ?: false
    }

    fun parseShapeKeys(keysString: String): List<String> {
        val list = keysString.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return if (list.isEmpty()) listOf("circle") else list
    }

    fun getDisplayLabel(keysString: String): String {
        val keys = parseShapeKeys(keysString)
        return when {
            keys.size == 1 -> getShapeItem(keys[0]).label
            else -> "Random (${keys.size} shapes)"
        }
    }
}

/**
 * Animated rotating outer shape container with counter-rotated inner photo.
 * Ensures the outer shape mask smoothly rotates 360° over ~14s while the inner contact photo
 * stays upright, stationary, and scaled by 1.18f to avoid unmasked edge gaps.
 */
@Composable
fun RotatingPfpShapeContainer(
    shapeKey: String,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    animateRotation: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val isExpressive = PfpShapeRegistry.isExpressive(shapeKey) || (shape != null && shape != CircleShape && shapeKey != "square" && shapeKey != "circle")
    val effectiveShape = shape ?: PfpShapeRegistry.getShape(shapeKey)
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

/**
 * Single shared rotation angle ticker provided at the root of the app (`MainActivity`).
 * Ensures 120fps smooth scrolling with zero lag across all lists without per-item animation transitions.
 */
val LocalPfpRotationAngle = androidx.compose.runtime.compositionLocalOf<() -> Float> { { 0f } }

/**
 * CompositionLocal to disable rotation animations on avatars where nested RenderNodes could cause recursion.
 */
val LocalDisableAvatarRotation = androidx.compose.runtime.compositionLocalOf { false }

/**
 * Shared, reusable PFP Shape Chooser dialog supporting all 32 expressive shapes
 * and an animate 360° rotation toggle.
 */
@Composable
fun PfpShapeChooserDialog(
    currentShapeKey: String,
    animateRotation: Boolean,
    onAnimateRotationChange: (Boolean) -> Unit,
    onSelectShape: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String = "Choose PFP Shape"
) {
    var selectedKeys by remember(currentShapeKey) {
        mutableStateOf(PfpShapeRegistry.parseShapeKeys(currentShapeKey).toSet())
    }
    var chooseMultipleShapes by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Text(
                    if (selectedKeys.size == 1) PfpShapeRegistry.getShapeItem(selectedKeys.first()).label
                    else "${selectedKeys.size} shapes selected (randomizes per contact)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Animate Shape Rotation Toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onAnimateRotationChange(!animateRotation)
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Animate Shape Rotation"),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Smooth 360° rotating mask while contact photo stays upright"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        com.coolappstore.everdialer.by.svhp.view.components.RivoSwitch(
                            checked = animateRotation,
                            onCheckedChange = { onAnimateRotationChange(it) }
                        )
                    }
                }

                // Choose Multiple Shapes Toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val next = !chooseMultipleShapes
                                chooseMultipleShapes = next
                                if (!next && selectedKeys.size > 1) {
                                    selectedKeys = setOf(selectedKeys.first())
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose Multiple Shapes"),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Select multiple designs (randomizes per contact)"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        com.coolappstore.everdialer.by.svhp.view.components.RivoSwitch(
                            checked = chooseMultipleShapes,
                            onCheckedChange = { isChecked ->
                                chooseMultipleShapes = isChecked
                                if (!isChecked && selectedKeys.size > 1) {
                                    selectedKeys = setOf(selectedKeys.first())
                                }
                            }
                        )
                    }
                }

                // 32 Shapes Scrollable Grid
                Box(modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(PfpShapeRegistry.allShapes.size) { index ->
                            val item = PfpShapeRegistry.allShapes[index]
                            val isSelected = selectedKeys.contains(item.key)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = androidx.compose.foundation.BorderStroke(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (chooseMultipleShapes) {
                                            selectedKeys = if (isSelected) {
                                                if (selectedKeys.size > 1) selectedKeys - item.key else selectedKeys
                                            } else {
                                                selectedKeys + item.key
                                            }
                                        } else {
                                            selectedKeys = setOf(item.key)
                                        }
                                    }
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (isSelected) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(16.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(2.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        RotatingPfpShapeContainer(
                                            shapeKey = item.key,
                                            shape = item.shape,
                                            animateRotation = animateRotation && isSelected,
                                            modifier = Modifier.size(42.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.70f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSelectShape(selectedKeys.joinToString(","))
                    onDismiss()
                }
            ) {
                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel")) }
        }
    )
}

