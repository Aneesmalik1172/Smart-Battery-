package com.example.ui.animations

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * STYLE 1: Neon Circle
 * Glowing emerald circular ring rotating smoothly with outward electric plasma wisps
 * and flowing green silk waves across the bottom.
 */
internal fun DrawScope.drawNeonCircleStyle(
    levelFraction: Float,
    accent: Color,
    phase: Float,
    pulse: Float,
    intensity: Float
) {
    val cx = size.width / 2f
    val cy = size.height * 0.40f
    val minDim = minOf(size.width, size.height)
    val radius = minDim * 0.30f

    // Radial neon aura behind ring
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accent.copy(alpha = 0.25f * pulse * intensity.coerceAtMost(1.3f)),
                accent.copy(alpha = 0.06f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = radius * 1.95f
        ),
        radius = radius * 1.95f,
        center = Offset(cx, cy)
    )

    // Electric plasma tendrils crackling outward from the ring perimeter
    val wispCount = (8 * intensity).toInt().coerceIn(4, 14)
    for (i in 0 until wispCount) {
        val baseAngle = (i.toFloat() / wispCount) * 2f * PI.toFloat() + phase * 2f * PI.toFloat() * 0.45f
        val start = Offset(
            cx + radius * 0.98f * cos(baseAngle),
            cy + radius * 0.98f * sin(baseAngle)
        )
        val spread = radius * (1.28f + 0.16f * sin(phase * 6f * PI.toFloat() + i))
        val end = Offset(
            cx + spread * cos(baseAngle + 0.18f),
            cy + spread * sin(baseAngle + 0.18f)
        )
        drawForkedLightning(
            start = start,
            end = end,
            outerColor = accent,
            jitterAmount = radius * 0.13f,
            seed = i * 17 + (phase * 8f).toInt(),
            segments = 5,
            alphaScale = 0.55f * intensity.coerceAtMost(1.3f),
            drawBranch = false
        )
    }

    // Main multi-layer neon ring (full ring subtle + bright progress sweep)
    drawGlowRing(
        cx = cx,
        cy = cy,
        radius = radius,
        sweepAngle = 360f,
        color = accent,
        strokeWidth = minDim * 0.025f,
        trackAlpha = 0.2f
    )
    // Bright rotating energy arc overlay
    drawGlowRing(
        cx = cx,
        cy = cy,
        radius = radius,
        sweepAngle = (360f * levelFraction).coerceAtLeast(36f),
        startAngle = -90f + phase * 360f,
        color = accent,
        coreColor = Color.White,
        strokeWidth = minDim * 0.032f,
        trackAlpha = 0f
    )

    // Bottom flowing emerald silk waves
    drawSilkWaves(
        color = accent,
        secondaryColor = Color(0xFF00C853),
        phase = phase,
        intensity = intensity,
        baseYFraction = 0.87f,
        amplitudeFraction = 0.038f,
        waveLayers = 5
    )
}

/**
 * STYLE 2: Lightning Energy
 * Electric blue-violet storm backdrop, dual-tone forked lightning bolts (cyan left, violet right),
 * rounded neon blue battery silhouette with glowing lime-yellow bolt inside.
 */
internal fun DrawScope.drawLightningEnergyStyle(
    levelFraction: Float,
    accent: Color,
    phase: Float,
    pulse: Float,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.36f
    val minDim = minOf(w, h)

    // Blue-to-violet cosmic storm wash
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF02081F),
                Color(0xFF071A4E),
                Color(0xFF150A3E),
                Color(0xFF003B73)
            )
        )
    )
    // Right violet storm flash
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF9C27B0).copy(alpha = 0.36f * pulse), Color.Transparent),
            center = Offset(w * 0.86f, h * 0.24f),
            radius = w * 0.72f
        ),
        radius = w * 0.72f,
        center = Offset(w * 0.86f, h * 0.24f)
    )
    // Bottom bright cyan horizon plasma glow
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color(0xFF00E5FF).copy(alpha = 0.42f * pulse)),
            startY = h * 0.76f,
            endY = h
        ),
        topLeft = Offset(0f, h * 0.76f),
        size = Size(w, h * 0.24f)
    )

    // Ambient storm stars/sparks
    val starCount = (28 * intensity).toInt().coerceIn(10, 42)
    for (i in 0 until starCount) {
        val sx = hashFloat(i * 11 + 3) * w
        val sy = hashFloat(i * 23 + 7) * h
        val twinkle = (sin(phase * 6f * PI.toFloat() + i) * 0.5f + 0.5f)
        drawCircle(
            color = if (i % 3 == 0) Color(0xFFE1BEE7).copy(alpha = twinkle * 0.7f)
            else Color(0xFF80D8FF).copy(alpha = twinkle * 0.75f),
            radius = 1.5f + (i % 3) * 1.1f,
            center = Offset(sx, sy)
        )
    }

    // Dramatic forked lightning bolts around the battery
    val tick = (phase * 10f).toInt()
    drawForkedLightning(
        start = Offset(w * 0.08f, h * 0.04f),
        end = Offset(w * 0.24f, h * 0.52f),
        outerColor = Color(0xFF00E5FF),
        jitterAmount = w * 0.14f,
        seed = 10 + tick,
        alphaScale = 0.92f * intensity.coerceAtMost(1.2f)
    )
    drawForkedLightning(
        start = Offset(w * 0.92f, h * 0.03f),
        end = Offset(w * 0.68f, h * 0.48f),
        outerColor = Color(0xFFD500F9),
        jitterAmount = w * 0.15f,
        seed = 44 + tick,
        alphaScale = 0.95f * intensity.coerceAtMost(1.2f)
    )
    drawForkedLightning(
        start = Offset(w * 0.52f, h * 0.56f),
        end = Offset(w * 0.14f, h * 0.96f),
        outerColor = Color(0xFF00B0FF),
        jitterAmount = w * 0.14f,
        seed = 77 + tick,
        alphaScale = 0.85f * intensity.coerceAtMost(1.2f)
    )

    // Glowing rounded neon blue battery silhouette
    val bw = minDim * 0.34f
    val bh = minDim * 0.50f
    val left = cx - bw / 2f
    val top = cy - bh / 2f
    val corner = minDim * 0.045f

    // Terminal cap
    drawRoundRect(
        color = Color(0xFF00B0FF),
        topLeft = Offset(cx - bw * 0.22f, top - minDim * 0.048f),
        size = Size(bw * 0.44f, minDim * 0.042f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    // Inner dark battery fill
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF03235C).copy(alpha = 0.85f), Color(0xFF011234).copy(alpha = 0.92f)),
            startY = top,
            endY = top + bh
        ),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(corner, corner)
    )
    // Multi-layer blue neon outline
    drawRoundRect(
        color = Color(0xFF00B0FF).copy(alpha = 0.25f),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 22f)
    )
    drawRoundRect(
        color = Color(0xFF00E5FF),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 8f)
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.85f),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 2.5f)
    )

    // Subtle charge level glow bar inside bottom
    val fillH = (bh - 16f) * levelFraction
    if (fillH > 4f) {
        drawRoundRect(
            color = accent.copy(alpha = 0.16f),
            topLeft = Offset(left + 8f, top + bh - 8f - fillH),
            size = Size(bw - 16f, fillH),
            cornerRadius = CornerRadius(corner * 0.7f, corner * 0.7f)
        )
    }

    // Bright glowing lime-yellow lightning bolt inside battery
    val boltPath = Path().apply {
        moveTo(cx + bw * 0.08f, cy - bh * 0.28f)
        lineTo(cx - bw * 0.20f, cy + bh * 0.03f)
        lineTo(cx + bw * 0.02f, cy + bh * 0.03f)
        lineTo(cx - bw * 0.10f, cy + bh * 0.29f)
        lineTo(cx + bw * 0.22f, cy - bh * 0.05f)
        lineTo(cx - bw * 0.01f, cy - bh * 0.05f)
        close()
    }
    drawPath(boltPath, color = Color(0xFF76FF03).copy(alpha = 0.45f * pulse), style = Stroke(width = 16f))
    drawPath(boltPath, color = Color(0xFFC6FF00))
    drawPath(boltPath, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = 2f))
}

/**
 * STYLE 3: Liquid Battery
 * Realistic 3D glass cylinder filled smoothly with glowing emerald liquid matching real %,
 * animated sloshing meniscus, rising bubbles, metallic cap, and bottom green silk waves.
 */
internal fun DrawScope.drawLiquidBatteryStyle(
    levelFraction: Float,
    accent: Color,
    phase: Float,
    pulse: Float,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.34f
    val minDim = minOf(w, h)
    val bw = minDim * 0.40f
    val bh = minDim * 0.58f
    val left = cx - bw / 2f
    val top = cy - bh / 2f
    val capH = bh * 0.075f
    val rx = bw / 2f
    val ellipseH = bw * 0.16f

    // Floor contact glow directly under battery
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.40f * pulse), Color.Transparent),
            center = Offset(cx, top + bh + 10f),
            radius = bw * 0.85f
        ),
        topLeft = Offset(cx - bw * 0.85f, top + bh - ellipseH * 1.4f),
        size = Size(bw * 1.7f, ellipseH * 3.2f)
    )

    // Battery glass body clip path
    val clipShape = Path().apply {
        addRoundRect(
            RoundRect(
                left = left,
                top = top,
                right = left + bw,
                bottom = top + bh,
                cornerRadius = CornerRadius(rx * 0.45f, ellipseH)
            )
        )
    }

    clipPath(clipShape) {
        // Glass interior dark reflection gradient
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF1F2937).copy(alpha = 0.55f),
                    Color(0xFF050A12).copy(alpha = 0.9f),
                    Color(0xFF1F2937).copy(alpha = 0.5f)
                ),
                startX = left,
                endX = left + bw
            ),
            topLeft = Offset(left, top),
            size = Size(bw, bh)
        )

        // Glowing emerald liquid fill synced to real battery %
        val safeFrac = levelFraction.coerceIn(0.03f, 0.96f)
        val liquidTop = top + bh * (1f - safeFrac)
        val waveAmp = ellipseH * 0.35f * intensity.coerceAtMost(1.3f)
        val liquidPath = Path().apply {
            moveTo(left, top + bh)
            lineTo(left, liquidTop)
            val steps = 28
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val x = left + bw * t
                val y = liquidTop + sin(t * 2f * PI.toFloat() + phase * 2f * PI.toFloat()) * waveAmp
                lineTo(x, y)
            }
            lineTo(left + bw, top + bh)
            close()
        }
        drawPath(
            path = liquidPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFB9F6CA),
                    accent,
                    Color(0xFF00C853),
                    Color(0xFF007A33)
                ),
                startY = liquidTop,
                endY = top + bh
            )
        )

        // Glossy elliptical liquid meniscus surface
        drawOval(
            color = Color(0xFFCCFF90).copy(alpha = 0.65f),
            topLeft = Offset(left + 6f, liquidTop - ellipseH * 0.32f),
            size = Size(bw - 12f, ellipseH * 0.64f)
        )

        // Animated rising liquid bubbles
        val bubbleCount = (14 * intensity).toInt().coerceIn(6, 22)
        for (i in 0 until bubbleCount) {
            val bProg = (phase * (0.7f + hashFloat(i * 7) * 0.8f) + hashFloat(i * 19)) % 1f
            val bx = left + bw * (0.15f + hashFloat(i * 31) * 0.70f) +
                sin(bProg * 4f * PI.toFloat() + i) * 5f
            val by = (top + bh - 8f) - bProg * (top + bh - liquidTop - 8f).coerceAtLeast(10f)
            val br = 2.5f + hashFloat(i * 13) * 6.5f
            if (by > liquidTop + 4f) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f * (1f - bProg * 0.5f)),
                    radius = br,
                    center = Offset(bx, by),
                    style = Stroke(width = 1.6f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = br * 0.32f,
                    center = Offset(bx - br * 0.3f, by - br * 0.3f)
                )
            }
        }

        // Glass specular vertical streaks
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.28f),
                    Color.White.copy(alpha = 0.04f),
                    Color.Transparent
                ),
                startX = left + bw * 0.06f,
                endX = left + bw * 0.22f
            ),
            topLeft = Offset(left + bw * 0.06f, top),
            size = Size(bw * 0.16f, bh)
        )
        drawRect(
            color = Color.White.copy(alpha = 0.18f),
            topLeft = Offset(left + bw * 0.84f, top),
            size = Size(bw * 0.045f, bh)
        )
    }

    // Crisp outer glass cylinder border + top/bottom ellipse rims
    drawRoundRect(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(rx * 0.45f, ellipseH),
        style = Stroke(width = 3.2f)
    )
    drawOval(
        color = Color.White.copy(alpha = 0.38f),
        topLeft = Offset(left + 4f, top + 2f),
        size = Size(bw - 8f, ellipseH * 0.85f),
        style = Stroke(width = 2.2f)
    )

    // Metallic chrome top battery cap
    val capW = bw * 0.38f
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF475569), Color(0xFFE2E8F0), Color(0xFF64748B), Color(0xFFCBD5E1))
        ),
        topLeft = Offset(cx - capW / 2f, top - capH * 0.72f),
        size = Size(capW, capH),
        cornerRadius = CornerRadius(12f, 12f)
    )

    // Bottom green silk waves
    drawSilkWaves(
        color = accent,
        secondaryColor = Color(0xFF69F0AE),
        phase = phase,
        intensity = intensity,
        baseYFraction = 0.89f,
        amplitudeFraction = 0.032f,
        waveLayers = 4
    )
}

/**
 * STYLE 4: 3D Holographic
 * Futuristic translucent cyan 3D battery cylinder, emerald internal energy core,
 * tilted rotating cyan orbit ring, and concentric glowing projector rings underneath.
 */
internal fun DrawScope.drawHolographic3DStyle(
    levelFraction: Float,
    accent: Color,
    phase: Float,
    pulse: Float,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.31f
    val minDim = minOf(w, h)
    val bw = minDim * 0.34f
    val bh = minDim * 0.48f
    val left = cx - bw / 2f
    val top = cy - bh / 2f
    val ellipseH = bw * 0.2f
    val cyan = Color(0xFF00E5FF)

    // Deep cyber navy gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF010612), Color(0xFF021632), Color(0xFF01091C))
        )
    )

    // Concentric holographic projector rings beneath battery base
    val baseY = top + bh + minDim * 0.07f
    drawPerspectiveFloorRings(
        cx = cx,
        cy = baseY,
        maxRadiusX = minDim * 0.38f,
        maxRadiusY = minDim * 0.11f,
        color = cyan,
        coreColor = Color.White,
        phase = phase,
        count = 4
    )

    // Subtle vertical holographic projection beam
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, cyan.copy(alpha = 0.16f * pulse), cyan.copy(alpha = 0.04f)),
            startY = top - bh * 0.12f,
            endY = baseY
        ),
        topLeft = Offset(left - 18f, top - bh * 0.12f),
        size = Size(bw + 36f, baseY - (top - bh * 0.12f))
    )

    // Translucent cyan holographic battery body
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                cyan.copy(alpha = 0.26f),
                Color(0xFF001C3D).copy(alpha = 0.55f),
                cyan.copy(alpha = 0.26f)
            ),
            startX = left,
            endX = left + bw
        ),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(bw * 0.22f, ellipseH)
    )

    // Emerald energy fill inside holographic tank
    val fillH = (bh * 0.84f) * levelFraction.coerceIn(0.06f, 1f)
    val fillTop = top + bh - bh * 0.08f - fillH
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF69F0AE).copy(alpha = 0.85f), accent.copy(alpha = 0.6f), cyan.copy(alpha = 0.45f)),
            startY = fillTop,
            endY = top + bh
        ),
        topLeft = Offset(left + 12f, fillTop),
        size = Size(bw - 24f, fillH),
        cornerRadius = CornerRadius(bw * 0.14f, ellipseH * 0.5f)
    )
    // Glowing top meniscus ellipse of energy core
    drawOval(
        color = Color(0xFFB9F6CA).copy(alpha = 0.85f),
        topLeft = Offset(left + 12f, fillTop - ellipseH * 0.22f),
        size = Size(bw - 24f, ellipseH * 0.44f)
    )

    // Glowing cyan outline & cap
    drawRoundRect(
        color = cyan.copy(alpha = 0.35f),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(bw * 0.22f, ellipseH),
        style = Stroke(width = 14f)
    )
    drawRoundRect(
        color = cyan,
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(bw * 0.22f, ellipseH),
        style = Stroke(width = 3.2f)
    )
    val capW = bw * 0.36f
    drawRoundRect(
        color = cyan.copy(alpha = 0.78f),
        topLeft = Offset(cx - capW / 2f, top - bh * 0.06f),
        size = Size(capW, bh * 0.055f),
        cornerRadius = CornerRadius(10f, 10f)
    )

    // Orbiting tilted elliptical ring around mid-battery
    val orbitRx = bw * 0.92f
    val orbitRy = bh * 0.11f
    val orbitCy = cy + bh * 0.04f
    drawOval(
        color = cyan.copy(alpha = 0.35f * intensity.coerceAtMost(1.2f)),
        topLeft = Offset(cx - orbitRx, orbitCy - orbitRy),
        size = Size(orbitRx * 2f, orbitRy * 2f),
        style = Stroke(width = 7f)
    )
    drawOval(
        color = Color.White.copy(alpha = 0.85f),
        topLeft = Offset(cx - orbitRx, orbitCy - orbitRy),
        size = Size(orbitRx * 2f, orbitRy * 2f),
        style = Stroke(width = 2.2f)
    )
    // Bright orbiting photon bead
    val beadAngle = phase * 2f * PI.toFloat()
    val bx = cx + orbitRx * cos(beadAngle)
    val by = orbitCy + orbitRy * sin(beadAngle)
    drawCircle(color = cyan.copy(alpha = 0.45f), radius = 16f, center = Offset(bx, by))
    drawCircle(color = Color.White, radius = 5.5f, center = Offset(bx, by))

    // Faint floor rings near bottom edge
    drawPerspectiveFloorRings(
        cx = cx,
        cy = h * 0.90f,
        maxRadiusX = w * 0.48f,
        maxRadiusY = h * 0.08f,
        color = Color(0xFF1E88E5),
        coreColor = cyan,
        phase = (phase + 0.5f) % 1f,
        count = 3
    )
}

/**
 * STYLE 5: Digital Clock
 * Clean AMOLED black with real-time large digital clock (drawn in HUD),
 * crisp green progress ring in the middle, and flowing emerald silk waves at bottom.
 */
internal fun DrawScope.drawDigitalClockStyle(
    levelFraction: Float,
    accent: Color,
    phase: Float,
    pulse: Float,
    intensity: Float
) {
    val cx = size.width / 2f
    val cy = size.height * 0.49f
    val minDim = minOf(size.width, size.height)
    val radius = minDim * 0.24f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.14f * pulse), Color.Transparent),
            center = Offset(cx, cy),
            radius = radius * 1.6f
        ),
        radius = radius * 1.6f,
        center = Offset(cx, cy)
    )

    // Muted track ring + glowing emerald progress arc
    drawCircle(
        color = Color(0xFF1F2937),
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = minDim * 0.026f)
    )
    drawGlowRing(
        cx = cx,
        cy = cy,
        radius = radius,
        sweepAngle = (360f * levelFraction).coerceAtLeast(18f),
        startAngle = -90f,
        color = accent,
        coreColor = accent,
        strokeWidth = minDim * 0.028f,
        trackAlpha = 0f
    )

    // Flowing emerald silk waves at the bottom
    drawSilkWaves(
        color = accent,
        secondaryColor = Color(0xFF00C853),
        phase = phase,
        intensity = intensity,
        baseYFraction = 0.85f,
        amplitudeFraction = 0.036f,
        waveLayers = 5
    )
}
