package com.example.ui.animations

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * STYLE 6: Blue Energy
 * Intense glowing cobalt/cyan double-ring wrapped in swirling plasma arcs and flying sparks,
 * above perspective concentric glowing blue energy ripples on the floor.
 */
internal fun DrawScope.drawBlueEnergyStyle(
    levelFraction: Float,
    phase: Float,
    pulse: Float,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.39f
    val minDim = minOf(w, h)
    val radius = minDim * 0.29f
    val cobalt = Color(0xFF2979FF)
    val cyan = Color(0xFF00E5FF)

    // Soft cosmic blue aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(cobalt.copy(alpha = 0.32f * pulse), cyan.copy(alpha = 0.1f), Color.Transparent),
            center = Offset(cx, cy),
            radius = radius * 1.9f
        ),
        radius = radius * 1.9f,
        center = Offset(cx, cy)
    )

    // Swirling electric plasma arcs orbiting the ring
    for (i in 0..3) {
        val r = radius * (1.03f + (i % 2) * 0.08f)
        val dir = if (i % 2 == 0) 1f else -1f
        drawArc(
            color = (if (i % 2 == 0) cyan else cobalt).copy(alpha = 0.55f * intensity.coerceAtMost(1.3f)),
            startAngle = phase * 360f * dir + i * 90f,
            sweepAngle = 120f + 50f * sin(phase * 4f * PI.toFloat() + i),
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = 6f + i * 1.5f, cap = StrokeCap.Round)
        )
    }

    // Main double-layer glowing blue circle
    drawGlowRing(
        cx = cx,
        cy = cy,
        radius = radius,
        sweepAngle = 360f,
        color = cobalt,
        coreColor = cyan,
        strokeWidth = minDim * 0.028f,
        trackAlpha = 0.12f
    )
    drawGlowRing(
        cx = cx,
        cy = cy,
        radius = radius * 0.93f,
        sweepAngle = (360f * levelFraction).coerceAtLeast(36f),
        startAngle = -90f + phase * 360f,
        color = cyan,
        coreColor = Color.White,
        strokeWidth = minDim * 0.015f,
        trackAlpha = 0f
    )

    // Orbiting blue energy sparks
    val sparkCount = (26 * intensity).toInt().coerceIn(10, 42)
    for (i in 0 until sparkCount) {
        val a = hashFloat(i * 19) * 2f * PI.toFloat() + phase * 2f * PI.toFloat() * (0.4f + hashFloat(i * 7) * 0.5f)
        val dist = radius * (1.06f + hashFloat(i * 29) * 0.42f)
        val sx = cx + dist * cos(a)
        val sy = cy + dist * sin(a)
        val tw = sin(phase * 6f * PI.toFloat() + i).coerceAtLeast(0.15f)
        drawCircle(
            color = if (i % 2 == 0) cyan.copy(alpha = tw * 0.85f) else Color.White.copy(alpha = tw * 0.7f),
            radius = 2f + (i % 3) * 1.3f,
            center = Offset(sx, sy)
        )
    }

    // Concentric glowing perspective floor ripples
    drawPerspectiveFloorRings(
        cx = cx,
        cy = h * 0.85f,
        maxRadiusX = w * 0.42f,
        maxRadiusY = h * 0.068f,
        color = cobalt,
        coreColor = cyan,
        phase = phase,
        count = 5
    )
}

/**
 * STYLE 7: Minimal White
 * Pure AMOLED black, sleek white/silver circular progress ring with gliding light shimmer,
 * and elegant translucent white silk waves at the bottom.
 */
internal fun DrawScope.drawMinimalWhiteStyle(
    levelFraction: Float,
    phase: Float,
    pulse: Float,
    intensity: Float
) {
    val cx = size.width / 2f
    val cy = size.height * 0.41f
    val minDim = minOf(size.width, size.height)
    val radius = minDim * 0.29f

    // Very soft alabaster halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.08f * pulse), Color.Transparent),
            center = Offset(cx, cy),
            radius = radius * 1.5f
        ),
        radius = radius * 1.5f,
        center = Offset(cx, cy)
    )

    // Charcoal track ring
    drawCircle(
        color = Color(0xFF3A3A3A),
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = minDim * 0.025f)
    )

    // Smooth pure white progress arc
    drawGlowRing(
        cx = cx,
        cy = cy,
        radius = radius,
        sweepAngle = (360f * levelFraction).coerceAtLeast(24f),
        startAngle = -90f,
        color = Color(0xFFE2E8F0),
        coreColor = Color.White,
        strokeWidth = minDim * 0.024f,
        trackAlpha = 0f
    )

    // Moving white shimmer highlight gliding gracefully around the ring
    val shimmerAngle = (-90f + phase * 360f) * (PI.toFloat() / 180f)
    val sx = cx + radius * cos(shimmerAngle)
    val sy = cy + radius * sin(shimmerAngle)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.9f), Color.Transparent),
            center = Offset(sx, sy),
            radius = minDim * 0.055f
        ),
        radius = minDim * 0.055f,
        center = Offset(sx, sy)
    )

    // Translucent layered silver/white silk waves along the bottom
    drawSilkWaves(
        color = Color.White.copy(alpha = 0.72f),
        secondaryColor = Color(0xFF94A3B8),
        phase = phase,
        intensity = intensity * 0.85f,
        baseYFraction = 0.86f,
        amplitudeFraction = 0.036f,
        waveLayers = 4
    )
}

/**
 * STYLE 8: Particle Energy
 * Glowing emerald circle surrounded by dense glowing particles, fed by a dramatic
 * ascending vertical energy fountain rising from a radiant green core at the bottom.
 */
internal fun DrawScope.drawParticleEnergyStyle(
    levelFraction: Float,
    accent: Color,
    phase: Float,
    pulse: Float,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.37f
    val minDim = minOf(w, h)
    val radius = minDim * 0.28f

    // Bottom radiant green fountain pool
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFB9F6CA).copy(alpha = 0.55f * pulse),
                accent.copy(alpha = 0.35f),
                Color.Transparent
            ),
            center = Offset(cx, h * 0.96f),
            radius = w * 0.56f
        ),
        topLeft = Offset(cx - w * 0.56f, h * 0.72f),
        size = Size(w * 1.12f, h * 0.45f)
    )

    // Ascending vertical photon stream streaks rising from bottom into the ring
    val streakCount = (34 * intensity).toInt().coerceIn(14, 52)
    for (i in 0 until streakCount) {
        val xNorm = (hashFloat(i * 13 + 5) - 0.5f) * 2f
        val funnel = 0.52f // tighter near ring
        val prog = (phase * (0.65f + hashFloat(i * 17) * 0.9f) + hashFloat(i * 23)) % 1f
        val py = h - prog * (h - cy + radius * 0.6f)
        val px = cx + xNorm * w * (0.34f * (1f - prog * (1f - funnel)))
        val alpha = sin(prog * PI).toFloat().coerceIn(0f, 1f)
        val streakLen = 14f + (i % 5) * 8f

        drawLine(
            color = accent.copy(alpha = alpha * 0.55f),
            start = Offset(px, py + streakLen),
            end = Offset(px, py),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = if (i % 3 == 0) Color.White.copy(alpha = alpha * 0.85f) else accent.copy(alpha = alpha * 0.9f),
            radius = 2.2f + (i % 3) * 1.2f,
            center = Offset(px, py)
        )
    }

    // Main glowing neon green circle
    drawGlowRing(
        cx = cx,
        cy = cy,
        radius = radius,
        sweepAngle = 360f,
        color = accent,
        coreColor = Color.White,
        strokeWidth = minDim * 0.025f,
        trackAlpha = 0.16f
    )
    drawGlowRing(
        cx = cx,
        cy = cy,
        radius = radius,
        sweepAngle = (360f * levelFraction).coerceAtLeast(36f),
        startAngle = -90f + phase * 360f,
        color = Color(0xFFB9F6CA),
        coreColor = Color.White,
        strokeWidth = minDim * 0.012f,
        trackAlpha = 0f
    )

    // Halo of glowing orbiting motes around the circle
    val haloCount = (38 * intensity).toInt().coerceIn(16, 60)
    for (i in 0 until haloCount) {
        val ang = hashFloat(i * 43) * 2f * PI.toFloat() + phase * 2f * PI.toFloat() * (0.2f + hashFloat(i * 11) * 0.4f)
        val dist = radius * (1.02f + hashFloat(i * 37) * 0.48f)
        val mx = cx + dist * cos(ang)
        val my = cy + dist * sin(ang)
        val tw = sin(phase * 5f * PI.toFloat() + i * 0.9f) * 0.5f + 0.5f
        drawCircle(
            color = if (i % 4 == 0) Color.White.copy(alpha = tw * 0.85f) else accent.copy(alpha = tw * 0.85f),
            radius = 1.8f + (i % 4) * 1.1f,
            center = Offset(mx, my)
        )
    }
}

/**
 * STYLE 9: Galaxy Style
 * Deep indigo-violet cosmic night sky, twinkling starfield, tilted rotating spiral galaxy
 * with glowing golden-white core and purple/blue arms, above dark layered mountain silhouettes.
 */
internal fun DrawScope.drawGalaxyStyle(
    levelFraction: Float,
    phase: Float,
    pulse: Float,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val galaxyCy = h * 0.28f
    val minDim = minOf(w, h)

    // Deep cosmic gradient sky
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF040212),
                Color(0xFF140B38),
                Color(0xFF281663),
                Color(0xFF3E298A),
                Color(0xFF120B2B)
            )
        )
    )

    // Twinkling multi-colored starfield
    val stars = (55 * intensity).toInt().coerceIn(22, 85)
    for (i in 0 until stars) {
        val sx = hashFloat(i * 17 + 1) * w
        val sy = hashFloat(i * 31 + 9) * (h * 0.82f)
        val twinkle = sin(phase * 4f * PI.toFloat() + i * 1.3f) * 0.45f + 0.55f
        val starCol = when (i % 4) {
            0 -> Color(0xFFFFF8E1)
            1 -> Color(0xFFBBDEFB)
            2 -> Color(0xFFE1BEE7)
            else -> Color.White
        }
        drawCircle(
            color = starCol.copy(alpha = twinkle * 0.85f),
            radius = 1.1f + (i % 3) * 0.9f,
            center = Offset(sx, sy)
        )
    }

    // Tilted rotating spiral galaxy
    rotate(degrees = -26f, pivot = Offset(cx, galaxyCy)) {
        val rx = minDim * 0.46f
        val ry = minDim * 0.21f

        // Outer cosmic violet/blue nebula halo
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD54F).copy(alpha = 0.55f * pulse),
                    Color(0xFFD500F9).copy(alpha = 0.34f),
                    Color(0xFF2979FF).copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = Offset(cx, galaxyCy),
                radius = rx
            ),
            topLeft = Offset(cx - rx, galaxyCy - ry * 1.35f),
            size = Size(rx * 2f, ry * 2.7f)
        )

        // Procedural swirling spiral arms made of star clusters
        val armParticles = (120 * intensity).toInt().coerceIn(50, 160)
        for (i in 0 until armParticles) {
            val arm = i % 2
            val t = (i.toFloat() / armParticles)
            val spiralAngle = t * 3.8f * PI.toFloat() + arm * PI.toFloat() + phase * 2f * PI.toFloat() * 0.35f
            val jitter = (hashFloat(i * 19 + 7) - 0.5f) * 0.28f
            val distX = (t * 0.95f + jitter * 0.4f).coerceIn(0f, 1.05f) * rx
            val distY = (t * 0.95f + jitter * 0.4f).coerceIn(0f, 1.05f) * ry
            val px = cx + distX * cos(spiralAngle)
            val py = galaxyCy + distY * sin(spiralAngle)
            val col = when {
                t < 0.22f -> Color(0xFFFFF8E1)
                t < 0.50f -> Color(0xFFFFAB40)
                t < 0.75f -> Color(0xFFE040FB)
                else -> Color(0xFF40C4FF)
            }
            drawCircle(
                color = col.copy(alpha = (1f - t * 0.55f) * 0.85f),
                radius = 1.6f + hashFloat(i * 23) * 3.8f,
                center = Offset(px, py)
            )
        }

        // Bright galactic golden-white core
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFFFE082), Color(0xFFFF7043).copy(alpha = 0.4f), Color.Transparent),
                center = Offset(cx, galaxyCy),
                radius = rx * 0.32f
            ),
            topLeft = Offset(cx - rx * 0.32f, galaxyCy - ry * 0.4f),
            size = Size(rx * 0.64f, ry * 0.8f)
        )
    }

    // Subtle cosmic charge progress arc beneath galaxy
    val barW = w * 0.56f
    val barY = h * 0.70f
    drawLine(
        color = Color.White.copy(alpha = 0.16f),
        start = Offset(cx - barW / 2f, barY),
        end = Offset(cx + barW / 2f, barY),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    drawLine(
        brush = Brush.horizontalGradient(listOf(Color(0xFF40C4FF), Color(0xFFE040FB), Color(0xFFFFD54F))),
        start = Offset(cx - barW / 2f, barY),
        end = Offset(cx - barW / 2f + barW * levelFraction, barY),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )

    // Layered dark mountain horizon silhouettes
    drawMountainHorizon(
        baseTopFraction = 0.79f,
        backColor = Color(0xFF1F1642),
        frontColor = Color(0xFF0A061C),
        ridgeGlowColor = Color(0xFF7C4DFF),
        seed = 12
    )
}

/**
 * STYLE 10: Fire Energy
 * Blazing animated fire ring with flickering golden-orange-crimson flame tongues leaping upward,
 * rising embers, and a jagged dark volcanic horizon with molten lava energy erupting toward the ring.
 */
internal fun DrawScope.drawFireEnergyStyle(
    levelFraction: Float,
    phase: Float,
    pulse: Float,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.39f
    val minDim = minOf(w, h)
    val radius = minDim * 0.28f

    // Warm obsidian-to-ember background
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF060201), Color(0xFF1C0600), Color(0xFF2E0B00), Color(0xFF0B0301))
        )
    )

    // Molten bottom eruption glow rising toward the ring
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFD54F).copy(alpha = 0.75f * pulse),
                Color(0xFFFF6D00).copy(alpha = 0.45f),
                Color(0xFFD50000).copy(alpha = 0.16f),
                Color.Transparent
            ),
            center = Offset(cx, h * 0.90f),
            radius = w * 0.62f
        ),
        topLeft = Offset(cx - w * 0.62f, h * 0.54f),
        size = Size(w * 1.24f, h * 0.70f)
    )

    // Outer blazing crimson aura around ring
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFF6D00).copy(alpha = 0.34f * pulse),
                Color(0xFFDD2C00).copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = radius * 1.85f
        ),
        radius = radius * 1.85f,
        center = Offset(cx, cy)
    )

    // Flickering multi-layer flame tongues around the ring (taller on top)
    val flames = (28 * intensity).toInt().coerceIn(14, 42)
    for (i in 0 until flames) {
        val baseAngle = (i.toFloat() / flames) * 2f * PI.toFloat()
        val upwardBias = (-sin(baseAngle)).coerceAtLeast(0f) // strongest at top of ring
        val flicker = sin(phase * 6f * PI.toFloat() + i * 1.7f) * 0.5f + 0.5f
        val flameLen = radius * (0.18f + upwardBias * 0.52f + flicker * 0.24f)

        val sx = cx + radius * 0.98f * cos(baseAngle)
        val sy = cy + radius * 0.98f * sin(baseAngle)
        val tx = sx + flameLen * (cos(baseAngle) * 0.38f + sin(phase * 4f * PI.toFloat() + i) * 0.12f)
        val ty = sy - flameLen * (0.72f + 0.28f * upwardBias)

        val path = Path().apply {
            val side = radius * 0.11f
            moveTo(sx - side * 0.6f, sy)
            quadraticTo(sx - side, (sy + ty) * 0.5f, tx, ty)
            quadraticTo(sx + side, (sy + ty) * 0.5f, sx + side * 0.6f, sy)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFF3D00).copy(alpha = 0.72f), Color(0xFFFFAB00).copy(alpha = 0.85f)),
                startY = ty,
                endY = sy
            )
        )
    }

    // Blazing white-gold inner fire ring
    drawGlowRing(
        cx = cx,
        cy = cy,
        radius = radius,
        sweepAngle = 360f,
        color = Color(0xFFFF6D00),
        coreColor = Color(0xFFFFF59D),
        strokeWidth = minDim * 0.028f,
        trackAlpha = 0.12f
    )
    drawGlowRing(
        cx = cx,
        cy = cy,
        radius = radius,
        sweepAngle = (360f * levelFraction).coerceAtLeast(36f),
        startAngle = -90f + phase * 360f,
        color = Color(0xFFFFD600),
        coreColor = Color.White,
        strokeWidth = minDim * 0.015f,
        trackAlpha = 0f
    )

    // Rising glowing ember particles from bottom volcano to top
    val embers = (36 * intensity).toInt().coerceIn(14, 56)
    for (i in 0 until embers) {
        val prog = (phase * (0.55f + hashFloat(i * 19) * 0.8f) + hashFloat(i * 7)) % 1f
        val sway = sin(prog * 5f * PI.toFloat() + i) * w * 0.06f
        val ex = cx + (hashFloat(i * 31) - 0.5f) * w * 0.72f + sway
        val ey = h * 0.94f - prog * (h * 0.92f)
        val alpha = sin(prog * PI).toFloat().coerceIn(0f, 1f)
        drawCircle(
            color = (if (i % 2 == 0) Color(0xFFFFD740) else Color(0xFFFF5722)).copy(alpha = alpha * 0.9f),
            radius = 1.6f + (i % 4) * 1.1f,
            center = Offset(ex, ey)
        )
    }

    // Volcanic jagged rock silhouettes with molten orange ridge glow
    drawMountainHorizon(
        baseTopFraction = 0.83f,
        backColor = Color(0xFF1F0A03),
        frontColor = Color(0xFF0A0301),
        ridgeGlowColor = Color(0xFFFF6D00),
        seed = 23
    )
}
