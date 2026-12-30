package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.AnimationStyle
import com.example.data.model.ChargingAnimationConfig
import com.example.ui.animations.ChargingAnimationCanvas
import com.example.ui.animations.ChargingAnimationStage
import com.example.ui.components.AmoledCard
import com.example.ui.theme.AccentPresetColors
import com.example.ui.theme.AnimationBackgroundPresets
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.SmartBatteryUiState

@Composable
fun AnimationGalleryScreen(
    state: SmartBatteryUiState,
    onUpdateConfig: (ChargingAnimationConfig) -> Unit,
    onPreviewFullScreen: (AnimationStyle) -> Unit
) {
    val config = state.preferences.animationConfig
    var showFavoriteOnly by remember { mutableStateOf(false) }

    // Pause gallery mini-animations when screen is off or backgrounded
    val lifecycleOwner = LocalLifecycleOwner.current
    var isActive by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isActive = event.targetState.isAtLeast(Lifecycle.State.STARTED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val phase: Float
    val pulse: Float
    if (isActive) {
        val transition = rememberInfiniteTransition(label = "gallery_preview")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
            label = "p"
        )
        val pl by transition.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
            label = "pl"
        )
        phase = p
        pulse = pl
    } else {
        phase = 0f
        pulse = 1f
    }

    val displayedStyles = remember(showFavoriteOnly, config.favoriteStyle) {
        if (showFavoriteOnly) listOf(config.favoriteStyle) else AnimationStyle.entries
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Animation Studio",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "10 full-screen charging animations • Live previews",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = config.enabled,
                    onCheckedChange = { onUpdateConfig(config.copy(enabled = it)) },
                    modifier = Modifier.testTag("animation_master_toggle")
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showFavoriteOnly,
                    onClick = { showFavoriteOnly = false },
                    label = { Text("All Styles (10)") }
                )
                FilterChip(
                    selected = showFavoriteOnly,
                    onClick = { showFavoriteOnly = true },
                    leadingIcon = {
                        Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Favourite") }
                )
            }
        }

        // All 10 styles in paired dark preview cards matching the reference image
        items(displayedStyles.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { style ->
                    val isSelected = config.style == style
                    val isFav = config.favoriteStyle == style
                    val accent = when (style) {
                        AnimationStyle.BLUE_ENERGY,
                        AnimationStyle.LIGHTNING_ENERGY,
                        AnimationStyle.HOLOGRAPHIC_3D -> Color(0xFF00E5FF)
                        AnimationStyle.MINIMAL_WHITE -> PureWhite
                        AnimationStyle.GALAXY_STYLE -> Color(0xFFE040FB)
                        AnimationStyle.FIRE_ENERGY -> Color(0xFFFF9800)
                        else -> Color(config.accentColorHex)
                    }
                    val samplePct = when (style) {
                        AnimationStyle.NEON_CIRCLE -> 85
                        AnimationStyle.LIGHTNING_ENERGY -> 87
                        AnimationStyle.LIQUID_BATTERY -> 80
                        AnimationStyle.HOLOGRAPHIC_3D -> 92
                        AnimationStyle.DIGITAL_CLOCK -> 75
                        AnimationStyle.BLUE_ENERGY -> 90
                        AnimationStyle.MINIMAL_WHITE -> 78
                        AnimationStyle.PARTICLE_ENERGY -> 88
                        AnimationStyle.GALAXY_STYLE -> 91
                        AnimationStyle.FIRE_ENERGY -> 84
                    }
                    Surface(
                        onClick = { onUpdateConfig(config.copy(style = style)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("anim_style_${style.id}"),
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF05070B),
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) accent else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                ChargingAnimationCanvas(
                                    style = style,
                                    levelPercent = samplePct,
                                    accent = Color(config.accentColorHex),
                                    phase = phase,
                                    pulse = pulse,
                                    intensity = config.effectsIntensity,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Mini reference-accurate readout inside preview card
                                val showOverlayPct = style !in setOf(
                                    AnimationStyle.LIGHTNING_ENERGY,
                                    AnimationStyle.LIQUID_BATTERY,
                                    AnimationStyle.HOLOGRAPHIC_3D
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .align(
                                            if (showOverlayPct) Alignment.Center else Alignment.BottomCenter
                                        )
                                        .padding(
                                            bottom = if (showOverlayPct) 16.dp else 28.dp,
                                            top = if (style == AnimationStyle.DIGITAL_CLOCK) 18.dp else 0.dp
                                        )
                                ) {
                                    if (style == AnimationStyle.DIGITAL_CLOCK) {
                                        Text(
                                            text = "12:45",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = PureWhite
                                        )
                                    }
                                    if (showOverlayPct) {
                                        Icon(
                                            Icons.Filled.Bolt,
                                            contentDescription = null,
                                            tint = if (style == AnimationStyle.MINIMAL_WHITE) PureWhite else accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = "$samplePct%",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = PureWhite
                                    )
                                }

                                // Top-left favourite star button
                                IconButton(
                                    onClick = { onUpdateConfig(config.copy(favoriteStyle = style)) },
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .testTag("fav_anim_${style.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = "Set favourite animation",
                                        tint = if (isFav) Color(0xFFFFD54F) else PureWhite.copy(alpha = 0.7f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Top-right selected badge
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(22.dp)
                                            .background(accent, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            tint = Color.Black,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${style.number}. ${style.displayName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                maxLines = 1
                            )
                            Text(
                                text = style.tagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.68f),
                                maxLines = 1
                            )
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                onClick = { onPreviewFullScreen(style) },
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = 0.22f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("preview_anim_${style.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Preview",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // Customization Panel
        item {
            AmoledCard {
                Text(
                    text = "Customize Charging Experience",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))

                Text("Accent Color", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AccentPresetColors) { hex ->
                        val selected = config.accentColorHex == hex
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { onUpdateConfig(config.copy(accentColorHex = hex)) }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text("Background Color", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AnimationBackgroundPresets) { hex ->
                        val selected = config.backgroundColorHex == hex
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { onUpdateConfig(config.copy(backgroundColorHex = hex)) }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Animation Speed (${"%.1f".format(config.speedMultiplier)}x)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = config.speedMultiplier,
                    onValueChange = { onUpdateConfig(config.copy(speedMultiplier = it)) },
                    valueRange = 0.5f..2.0f
                )

                Text(
                    text = "Effects Intensity (${(config.effectsIntensity * 100).toInt()}%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = config.effectsIntensity,
                    onValueChange = { onUpdateConfig(config.copy(effectsIntensity = it)) },
                    valueRange = 0.5f..1.4f
                )

                Text(
                    text = "Brightness Override (${(config.brightnessFraction * 100).toInt()}%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = config.brightnessFraction,
                    onValueChange = { onUpdateConfig(config.copy(brightnessFraction = it)) },
                    valueRange = 0.2f..1.0f
                )

                Spacer(Modifier.height(6.dp))
                ToggleSettingRow("Show Percentage", config.showPercentage) {
                    onUpdateConfig(config.copy(showPercentage = it))
                }
                ToggleSettingRow("Show Charging Watts", config.showWatts) {
                    onUpdateConfig(config.copy(showWatts = it))
                }
                ToggleSettingRow("Show Voltage", config.showVoltage) {
                    onUpdateConfig(config.copy(showVoltage = it))
                }
                ToggleSettingRow("Show Current (mA)", config.showCurrent) {
                    onUpdateConfig(config.copy(showCurrent = it))
                }
                ToggleSettingRow("Show Battery Temp", config.showTemperature) {
                    onUpdateConfig(config.copy(showTemperature = it))
                }
                ToggleSettingRow("Show Digital Clock", config.showClock) {
                    onUpdateConfig(config.copy(showClock = it))
                }
                ToggleSettingRow("Show Estimated Time", config.showEstimatedTime) {
                    onUpdateConfig(config.copy(showEstimatedTime = it))
                }
                ToggleSettingRow("Stop on Charger Disconnect", config.autoDismissOnDisconnect) {
                    onUpdateConfig(config.copy(autoDismissOnDisconnect = it))
                }
                ToggleSettingRow("Keep Screen On While Animating", config.keepScreenOnWhileAnimating) {
                    onUpdateConfig(config.copy(keepScreenOnWhileAnimating = it))
                }
            }
        }

        item {
            Button(
                onClick = { onPreviewFullScreen(config.style) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("launch_full_preview_btn"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Preview Selected Full-Screen", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun AnimationPreviewScreen(
    style: AnimationStyle,
    state: SmartBatteryUiState,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var useSampleReadings by remember { mutableStateOf(true) }
    val samplePct = when (style) {
        AnimationStyle.NEON_CIRCLE -> 85
        AnimationStyle.LIGHTNING_ENERGY -> 87
        AnimationStyle.LIQUID_BATTERY -> 80
        AnimationStyle.HOLOGRAPHIC_3D -> 92
        AnimationStyle.DIGITAL_CLOCK -> 75
        AnimationStyle.BLUE_ENERGY -> 90
        AnimationStyle.MINIMAL_WHITE -> 78
        AnimationStyle.PARTICLE_ENERGY -> 88
        AnimationStyle.GALAXY_STYLE -> 91
        AnimationStyle.FIRE_ENERGY -> 84
    }
    val baseConfig = state.preferences.animationConfig.copy(style = style)

    Box(modifier = Modifier.fillMaxSize()) {
        ChargingAnimationStage(
            config = baseConfig,
            levelPercent = if (useSampleReadings) samplePct else state.snapshot.levelPercent,
            voltageMv = if (useSampleReadings) 4280 else state.snapshot.voltageMv,
            currentNowMa = if (useSampleReadings) 3100f else state.snapshot.currentNowMa,
            powerWatts = if (useSampleReadings) 27.4f else state.snapshot.powerWatts,
            temperatureC = if (useSampleReadings) 33.8f else state.snapshot.temperatureC,
            estimatedMinutes = if (useSampleReadings) 22L else state.snapshot.estimatedMinutesRemaining,
            isCharging = if (useSampleReadings) true else state.snapshot.isCharging,
            isPreview = true,
            onDismiss = onDismiss
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 112.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = useSampleReadings,
                onClick = { useSampleReadings = true },
                label = { Text("Sample Data ($samplePct%)") }
            )
            FilterChip(
                selected = !useSampleReadings,
                onClick = { useSampleReadings = false },
                label = { Text("Live Device") }
            )
        }
    }
}
