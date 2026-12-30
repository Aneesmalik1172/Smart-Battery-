package com.example.ui.animations

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun hashFloat(seed: Int): Float {
    var x = seed * 374761393 + 668265263
    x = (x xor (x shr 13)) * 1274126177
    x = x xor (x shr 16)
    return ((x and 0x7FFFFFFF).toFloat() / 0x7FFFFFFF.toFloat())
}

/**
 * Draws layered luminous neon silk/ribbon waves along the bottom portion of the screen.
 */
internal fun DrawScope.drawSilkWaves(
    color: Color,
    secondaryColor: Color,
    phase: Float,
    intensity: Float,
    baseYFraction: Float = 0.85f,
    amplitudeFraction: Float = 0.036f,
    waveLayers: Int = 5
) {
    val w = size.width
    val h = size.height
    val baseY = h * baseYFraction
    val amp = h * amplitudeFraction * intensity.coerceIn(0.4f, 1.5f)

    // Soft bottom glow bed
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, color.copy(alpha = 0.22f * intensity.coerceAtMost(1.2f))),
            startY = baseY - amp * 2.2f,
            endY = h
        ),
        topLeft = Offset(0f, baseY - amp * 2.2f),
        size = Size(w, h - (baseY - amp * 2.2f))
    )

    for (layer in 0 until waveLayers) {
        val layerFrac = layer.toFloat() / waveLayers.coerceAtLeast(1)
        val freq = 1.6f + layer * 0.45f
        val speedSign = if (layer % 2 == 0) 1f else -1f
        val phaseShift = phase * 2f * PI.toFloat() * speedSign + layer * 1.15f
        val localAmp = amp * (0.65f + 0.55f * layerFrac)
        val yOffset = (layer - waveLayers / 2f) * (amp * 0.38f)

        val linePath = Path()
        val fillPath = Path()
        val steps = 36
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = w * t
            val y = baseY + yOffset +
                sin(t * freq * 2f * PI.toFloat() + phaseShift) * localAmp +
                cos(t * (freq * 0.7f) * 2f * PI.toFloat() - phaseShift * 0.6f) * (localAmp * 0.4f)
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(w, h)
        fillPath.close()

        val c = if (layer % 2 == 0) color else secondaryColor
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    c.copy(alpha = (0.09f + 0.04f * layerFrac) * intensity.coerceAtMost(1.3f)),
                    Color.Transparent
                ),
                startY = baseY - localAmp,
                endY = h
            )
        )
        drawPath(
            path = linePath,
            color = c.copy(alpha = (0.28f + 0.25f * layerFrac) * intensity.coerceAtMost(1.25f)),
            style = Stroke(width = 2.2f + layer * 0.8f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Draws concentric 3D perspective glowing rings on the floor plane.
 */
internal fun DrawScope.drawPerspectiveFloorRings(
    cx: Float,
    cy: Float,
    maxRadiusX: Float,
    maxRadiusY: Float,
    color: Color,
    coreColor: Color,
    phase: Float,
    count: Int = 5
) {
    // Ground ambient glow
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.32f), color.copy(alpha = 0.06f), Color.Transparent),
            center = Offset(cx, cy),
            radius = maxRadiusX * 1.15f
        ),
        topLeft = Offset(cx - maxRadiusX * 1.15f, cy - maxRadiusY * 1.4f),
        size = Size(maxRadiusX * 2.3f, maxRadiusY * 2.8f)
    )

    for (i in 0 until count) {
        val t = ((i.toFloat() / count) + phase * 0.45f) % 1f
        val rx = maxRadiusX * (0.22f + t * 0.82f)
        val ry = maxRadiusY * (0.22f + t * 0.82f)
        val alpha = sin(t * PI).toFloat().coerceIn(0.15f, 1f)
        drawOval(
            color = color.copy(alpha = alpha * 0.42f),
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = 7f)
        )
        drawOval(
            color = coreColor.copy(alpha = alpha * 0.85f),
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = 2.2f)
        )
    }
}

/**
 * Draws a jagged glowing forked lightning bolt between two points with animated flicker.
 */
internal fun DrawScope.drawForkedLightning(
    start: Offset,
    end: Offset,
    outerColor: Color,
    jitterAmount: Float,
    seed: Int,
    segments: Int = 9,
    alphaScale: Float = 1f,
    drawBranch: Boolean = true
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val path = Path().apply { moveTo(start.x, start.y) }
    val branchStartIdx = 3 + (seed % 3)
    var branchPoint = start

    val normLen = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val perpX = -dy / normLen
    val perpY = dx / normLen

    for (i in 1 until segments) {
        val t = i.toFloat() / segments
        val envelope = sin(t * PI).toFloat()
        val offset = (hashFloat(seed * 31 + i * 17) - 0.5f) * 2f * jitterAmount * envelope
        val px = start.x + dx * t + perpX * offset
        val py = start.y + dy * t + perpY * offset
        path.lineTo(px, py)
        if (i == branchStartIdx) branchPoint = Offset(px, py)
    }
    path.lineTo(end.x, end.y)

    // Outer wide bloom
    drawPath(path, color = outerColor.copy(alpha = 0.22f * alphaScale), style = Stroke(width = 16f, cap = StrokeCap.Round))
    drawPath(path, color = outerColor.copy(alpha = 0.58f * alphaScale), style = Stroke(width = 6.5f, cap = StrokeCap.Round))
    drawPath(path, color = Color.White.copy(alpha = 0.92f * alphaScale), style = Stroke(width = 2.2f, cap = StrokeCap.Round))

    if (drawBranch) {
        val bDir = if (seed % 2 == 0) 1f else -1f
        val bEnd = Offset(
            branchPoint.x + perpX * jitterAmount * 1.45f * bDir + dx * 0.16f,
            branchPoint.y + perpY * jitterAmount * 1.15f * bDir + dy * 0.22f
        )
        drawForkedLightning(
            start = branchPoint,
            end = bEnd,
            outerColor = outerColor,
            jitterAmount = jitterAmount * 0.55f,
            seed = seed + 97,
            segments = 5,
            alphaScale = alphaScale * 0.72f,
            drawBranch = false
        )
    }
}

/**
 * Draws a crisp glowing electric ring with multi-layer bloom.
 */
internal fun DrawScope.drawGlowRing(
    cx: Float,
    cy: Float,
    radius: Float,
    sweepAngle: Float,
    color: Color,
    coreColor: Color = Color.White,
    strokeWidth: Float = 14f,
    startAngle: Float = -90f,
    trackAlpha: Float = 0.14f
) {
    val topLeft = Offset(cx - radius, cy - radius)
    val sz = Size(radius * 2f, radius * 2f)

    if (trackAlpha > 0f) {
        drawCircle(
            color = color.copy(alpha = trackAlpha),
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = strokeWidth * 0.9f)
        )
    }

    drawArc(
        color = color.copy(alpha = 0.18f),
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = sz,
        style = Stroke(width = strokeWidth * 2.5f, cap = StrokeCap.Round)
    )
    drawArc(
        color = color.copy(alpha = 0.55f),
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = sz,
        style = Stroke(width = strokeWidth * 1.45f, cap = StrokeCap.Round)
    )
    drawArc(
        color = color,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = sz,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
    drawArc(
        color = coreColor.copy(alpha = 0.78f),
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = sz,
        style = Stroke(width = strokeWidth * 0.34f, cap = StrokeCap.Round)
    )
}

/**
 * Draws layered dark mountain silhouettes across the bottom horizon.
 */
internal fun DrawScope.drawMountainHorizon(
    baseTopFraction: Float,
    backColor: Color,
    frontColor: Color,
    ridgeGlowColor: Color,
    seed: Int = 7
) {
    val w = size.width
    val h = size.height
    val backTop = h * baseTopFraction

    val backPath = Path().apply {
        moveTo(0f, h)
        lineTo(0f, backTop + h * 0.04f)
        val peaks = 10
        for (i in 1..peaks) {
            val x = w * (i.toFloat() / peaks)
            val variance = hashFloat(seed * 19 + i * 13) * h * 0.055f
            lineTo(x, backTop + variance)
        }
        lineTo(w, h)
        close()
    }
    drawPath(backPath, color = backColor)

    val frontTop = h * (baseTopFraction + 0.035f)
    val frontRidge = Path()
    val frontFill = Path().apply {
        moveTo(0f, h)
        lineTo(0f, frontTop + h * 0.03f)
        frontRidge.moveTo(0f, frontTop + h * 0.03f)
        val peaks = 12
        for (i in 1..peaks) {
            val x = w * (i.toFloat() / peaks)
            val variance = hashFloat(seed * 41 + i * 29) * h * 0.055f
            val y = frontTop + variance
            lineTo(x, y)
            frontRidge.lineTo(x, y)
        }
        lineTo(w, h)
        close()
    }
    drawPath(frontFill, color = frontColor)
    drawPath(frontRidge, color = ridgeGlowColor.copy(alpha = 0.45f), style = Stroke(width = 2.5f))
}
