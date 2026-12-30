package com.example.ui.animations

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AnimationStyle
import com.example.data.model.ChargingAnimationConfig
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChargingAnimationStage(
    config: ChargingAnimationConfig,
    levelPercent: Int,
    voltageMv: Int,
    currentNowMa: Float?,
    powerWatts: Float?,
    temperatureC: Float,
    estimatedMinutes: Long?,
    isCharging: Boolean,
    isPreview: Boolean,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Lifecycle awareness: pause animation ticking when screen is off or activity is paused
    val lifecycleOwner = LocalLifecycleOwner.current
    var isActive by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isActive = event.targetState.isAtLeast(Lifecycle.State.STARTED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val accent = when (config.style) {
        AnimationStyle.BLUE_ENERGY -> Color(0xFF00E5FF)
        AnimationStyle.LIGHTNING_ENERGY -> Color(0xFF00E5FF)
        AnimationStyle.HOLOGRAPHIC_3D -> Color(0xFF00E5FF)
        AnimationStyle.MINIMAL_WHITE -> PureWhite
        AnimationStyle.GALAXY_STYLE -> Color(0xFFE040FB)
        AnimationStyle.FIRE_ENERGY -> Color(0xFFFF9800)
        else -> Color(config.accentColorHex)
    }

    val cycleMs = (3200f / config.speedMultiplier.coerceIn(0.4f, 2.5f)).toInt()
    val phase: Float
    val pulse: Float
    if (isActive) {
        val transition = rememberInfiniteTransition(label = "smart_charging_anim")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = cycleMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
        val pl by transition.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.14f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (cycleMs * 0.55f).toInt(), easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        phase = p
        pulse = pl
    } else {
        phase = 0f
        pulse = 1f
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(isActive) {
        while (isActive) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val clockText = remember(nowMs) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs))
    }
    val dateText = remember(nowMs) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMs))
    }

    val baseBg = when (config.style) {
        AnimationStyle.NEON_CIRCLE,
        AnimationStyle.LIQUID_BATTERY,
        AnimationStyle.DIGITAL_CLOCK,
        AnimationStyle.MINIMAL_WHITE,
        AnimationStyle.PARTICLE_ENERGY -> Color(config.backgroundColorHex)
        else -> Color.Black
    }

    val boltTint = when (config.style) {
        AnimationStyle.MINIMAL_WHITE,
        AnimationStyle.BLUE_ENERGY,
        AnimationStyle.GALAXY_STYLE -> PureWhite
        AnimationStyle.FIRE_ENERGY -> Color(0xFFFFD54F)
        else -> accent
    }

    val showBoltInCenter = config.style !in setOf(
        AnimationStyle.LIGHTNING_ENERGY,
        AnimationStyle.LIQUID_BATTERY,
        AnimationStyle.HOLOGRAPHIC_3D
    )

    val centerPercentYFraction = when (config.style) {
        AnimationStyle.NEON_CIRCLE -> 0.40f
        AnimationStyle.LIGHTNING_ENERGY -> 0.68f
        AnimationStyle.LIQUID_BATTERY -> 0.69f
        AnimationStyle.HOLOGRAPHIC_3D -> 0.70f
        AnimationStyle.DIGITAL_CLOCK -> 0.49f
        AnimationStyle.BLUE_ENERGY -> 0.39f
        AnimationStyle.MINIMAL_WHITE -> 0.41f
        AnimationStyle.PARTICLE_ENERGY -> 0.37f
        AnimationStyle.GALAXY_STYLE -> 0.57f
        AnimationStyle.FIRE_ENERGY -> 0.39f
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
            .then(
                if (onDismiss != null) {
                    Modifier.clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { onDismiss() }
                } else Modifier
            )
    ) {
        val totalHeight = maxHeight

        // Full-screen continuous procedural animation canvas for all 10 styles
        ChargingAnimationCanvas(
            style = config.style,
            levelPercent = levelPercent.coerceIn(0, 100),
            accent = Color(config.accentColorHex),
            phase = phase,
            pulse = pulse,
            intensity = config.effectsIntensity,
            modifier = Modifier.fillMaxSize()
        )

        // Top digital clock (prominent for Digital Clock style, compact pill otherwise)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = if (config.style == AnimationStyle.DIGITAL_CLOCK) 56.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isPreview) {
                Surface(
                    color = accent.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "PREVIEW • ${config.style.number}. ${config.style.displayName.uppercase()}",
                        color = PureWhite,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            if (config.showClock || config.style == AnimationStyle.DIGITAL_CLOCK) {
                Text(
                    text = clockText,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = if (config.style == AnimationStyle.DIGITAL_CLOCK) 68.sp else 26.sp,
                    color = PureWhite,
                    letterSpacing = if (config.style == AnimationStyle.DIGITAL_CLOCK) 2.sp else 1.sp
                )
                Text(
                    text = dateText,
                    style = if (config.style == AnimationStyle.DIGITAL_CLOCK) {
                        MaterialTheme.typography.titleMedium
                    } else {
                        MaterialTheme.typography.labelSmall
                    },
                    color = PureWhite.copy(alpha = 0.78f)
                )
            }
        }

        // Exact positioned Bolt + Percentage + Status text matching reference image
        if (config.showPercentage) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = totalHeight * centerPercentYFraction - 46.dp)
            ) {
                if (showBoltInCenter) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = boltTint,
                        modifier = Modifier.size(if (config.style == AnimationStyle.DIGITAL_CLOCK) 24.dp else 28.dp)
                    )
                }
                Text(
                    text = "$levelPercent%",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (config.style == AnimationStyle.DIGITAL_CLOCK) 38.sp else 48.sp,
                    color = PureWhite
                )
                Text(
                    text = if (isCharging) "Charging..." else if (isPreview) "Preview Mode" else "Connected",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = PureWhite.copy(alpha = 0.85f)
                )
            }
        }

        // Bottom live telemetry strip (real Android sensor readings only in live mode!)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .fillMaxWidth()
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (config.showWatts && powerWatts != null) {
                    TelemetryChip("POWER", "${"%.1f".format(powerWatts)} W", accent)
                }
                if (config.showCurrent && currentNowMa != null) {
                    TelemetryChip("CURRENT", "${"%.0f".format(abs(currentNowMa))} mA", PureWhite)
                }
                if (config.showVoltage && voltageMv > 0) {
                    TelemetryChip("VOLT", "${"%.2f".format(voltageMv / 1000f)} V", PureWhite)
                }
                if (config.showTemperature && temperatureC > 0f) {
                    TelemetryChip(
                        "TEMP",
                        "${"%.1f".format(temperatureC)}°C",
                        if (temperatureC >= 42f) Color(0xFFFF5252) else Color(0xFF80D8FF)
                    )
                }
                if (config.showEstimatedTime && estimatedMinutes != null && estimatedMinutes > 0L) {
                    val h = estimatedMinutes / 60
                    val m = estimatedMinutes % 60
                    val eta = if (h > 0) "${h}h ${m}m" else "${m}m"
                    TelemetryChip("ETA", eta, accent)
                }
            }
            if (onDismiss != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Tap anywhere to dismiss",
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
private fun TelemetryChip(label: String, value: String, accent: Color) {
    Surface(
        color = Color.Black.copy(alpha = 0.48f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.68f),
                fontSize = 9.sp
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = accent
            )
        }
    }
}

@Composable
fun ChargingAnimationCanvas(
    style: AnimationStyle,
    levelPercent: Int,
    accent: Color,
    phase: Float,
    pulse: Float,
    intensity: Float = 1.0f,
    modifier: Modifier = Modifier
) {
    val fraction = levelPercent.coerceIn(0, 100) / 100f
    Canvas(modifier = modifier) {
        when (style) {
            AnimationStyle.NEON_CIRCLE -> drawNeonCircleStyle(fraction, accent, phase, pulse, intensity)
            AnimationStyle.LIGHTNING_ENERGY -> drawLightningEnergyStyle(fraction, accent, phase, pulse, intensity)
            AnimationStyle.LIQUID_BATTERY -> drawLiquidBatteryStyle(fraction, accent, phase, pulse, intensity)
            AnimationStyle.HOLOGRAPHIC_3D -> drawHolographic3DStyle(fraction, accent, phase, pulse, intensity)
            AnimationStyle.DIGITAL_CLOCK -> drawDigitalClockStyle(fraction, accent, phase, pulse, intensity)
            AnimationStyle.BLUE_ENERGY -> drawBlueEnergyStyle(fraction, phase, pulse, intensity)
            AnimationStyle.MINIMAL_WHITE -> drawMinimalWhiteStyle(fraction, phase, pulse, intensity)
            AnimationStyle.PARTICLE_ENERGY -> drawParticleEnergyStyle(fraction, accent, phase, pulse, intensity)
            AnimationStyle.GALAXY_STYLE -> drawGalaxyStyle(fraction, phase, pulse, intensity)
            AnimationStyle.FIRE_ENERGY -> drawFireEnergyStyle(fraction, phase, pulse, intensity)
        }
    }
}
