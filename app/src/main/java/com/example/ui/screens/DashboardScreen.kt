package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BatteryHealthStatus
import com.example.data.model.DiagnosticClassification
import com.example.ui.components.AmoledCard
import com.example.ui.components.BatteryHeroGauge
import com.example.ui.components.MetricMiniTile
import com.example.ui.components.StatusPill
import com.example.ui.components.formatDurationMinutes
import com.example.ui.viewmodel.SmartBatteryUiState
import kotlin.math.abs

@Composable
fun DashboardScreen(
    state: SmartBatteryUiState,
    onRefresh: () -> Unit,
    onSmartOptimize: () -> Unit,
    onBatteryDoctor: () -> Unit,
    onFastCharging: () -> Unit,
    onChargingAnimation: () -> Unit,
    onBatteryModes: () -> Unit,
    onBatteryReports: () -> Unit,
    onIconStudio: () -> Unit,
    onHeatProtection: () -> Unit,
    onAppUsage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snap = state.snapshot
    val unavailable = stringResource(R.string.status_unavailable)
    val accent = when {
        snap.temperatureC >= state.preferences.heatAlertThresholdC -> MaterialTheme.colorScheme.error
        snap.isFastChargingDetected -> MaterialTheme.colorScheme.secondary
        snap.levelPercent <= 15 && !snap.isCharging -> MaterialTheme.colorScheme.error
        snap.levelPercent <= 30 && !snap.isCharging -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }

    val statusText = when {
        snap.isFull -> stringResource(R.string.status_full)
        snap.isFastChargingDetected -> stringResource(R.string.status_fast_charging)
        snap.isCharging -> stringResource(R.string.status_charging)
        else -> stringResource(R.string.status_discharging)
    }

    val sourceText = if (snap.isCharging) snap.chargingSource.name else "BATTERY"
    val etaText = snap.estimatedMinutesRemaining?.let { formatDurationMinutes(it) } ?: unavailable
    val tempText = if (snap.temperatureC > 0f) "${"%.1f".format(snap.temperatureC)}°C" else unavailable
    val voltageText = if (snap.voltageMv > 0) "${"%.2f".format(snap.voltageMv / 1000f)} V" else unavailable
    val currentText = snap.currentNowMa?.let { "${"%.0f".format(abs(it))} mA" } ?: unavailable
    val powerText = snap.powerWatts?.let { "${"%.1f".format(it)} W" } ?: unavailable
    val healthText = when (snap.healthStatus) {
        BatteryHealthStatus.GOOD -> "Good"
        BatteryHealthStatus.OVERHEAT -> "Overheat"
        BatteryHealthStatus.DEAD -> "Fault"
        BatteryHealthStatus.OVER_VOLTAGE -> "Over Volt"
        BatteryHealthStatus.COLD -> "Cold"
        BatteryHealthStatus.UNSPECIFIED_FAILURE -> "Failure"
        BatteryHealthStatus.UNKNOWN -> unavailable
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${snap.manufacturer} ${snap.model}".trim().ifBlank { "Universal Android" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                        text = stringResource(R.string.label_offline_badge),
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("dashboard_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh battery data",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Hero telemetry gauge card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.10f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BatteryHeroGauge(
                            levelPercent = snap.levelPercent,
                            accent = accent,
                            subtitle = statusText,
                            secondaryInfo = if (snap.isCharging) "$sourceText • ETA $etaText" else "Mode: ${state.preferences.activeMode.id.replace('_', ' ').uppercase()}"
                        )

                        Spacer(Modifier.height(18.dp))

                        // Live sensor strip (Temperature, Voltage, Current, Power)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricMiniTile(
                                label = stringResource(R.string.label_temperature),
                                value = tempText,
                                icon = Icons.Filled.Thermostat,
                                accent = if (snap.temperatureC >= state.preferences.heatAlertThresholdC) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                            MetricMiniTile(
                                label = stringResource(R.string.label_voltage),
                                value = voltageText,
                                icon = Icons.Filled.ElectricMeter,
                                accent = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricMiniTile(
                                label = stringResource(R.string.label_current),
                                value = currentText,
                                icon = Icons.Filled.Power,
                                accent = accent,
                                modifier = Modifier.weight(1f)
                            )
                            MetricMiniTile(
                                label = stringResource(R.string.label_power),
                                value = powerText,
                                icon = Icons.Filled.Bolt,
                                accent = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Secondary live status chips (Health, Source, ETA, Cycles/Consumption)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniTile(
                    label = stringResource(R.string.label_health),
                    value = healthText,
                    icon = Icons.Filled.HealthAndSafety,
                    accent = if (snap.healthStatus == BatteryHealthStatus.GOOD) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniTile(
                    label = stringResource(R.string.label_source),
                    value = sourceText,
                    icon = Icons.Filled.BatteryChargingFull,
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniTile(
                    label = stringResource(R.string.label_eta),
                    value = etaText,
                    icon = Icons.Filled.Schedule,
                    accent = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Primary CTA: Smart Optimize
        item {
            Surface(
                onClick = onSmartOptimize,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_smart_optimize"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
                                    RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.action_smart_optimize),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = "${state.recommendations.size} local recommendations ready",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // Prominent Action Grid (remaining 6 requested dashboard buttons)
        item {
            Text(
                text = "Battery Command Center",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardActionTile(
                    title = stringResource(R.string.action_battery_doctor),
                    subtitle = state.doctorReport?.classification?.name?.replace('_', ' ') ?: "Diagnose",
                    icon = Icons.Filled.MedicalServices,
                    accent = when (state.doctorReport?.classification) {
                        DiagnosticClassification.HIGH_TEMPERATURE -> MaterialTheme.colorScheme.error
                        DiagnosticClassification.NEEDS_ATTENTION,
                        DiagnosticClassification.POSSIBLE_DEGRADATION -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    },
                    testTag = "btn_battery_doctor",
                    onClick = onBatteryDoctor,
                    modifier = Modifier.weight(1f)
                )
                DashboardActionTile(
                    title = stringResource(R.string.action_fast_charging),
                    subtitle = if (snap.isCharging) powerText else "Live Monitor",
                    icon = Icons.Filled.Bolt,
                    accent = MaterialTheme.colorScheme.secondary,
                    testTag = "btn_fast_charging",
                    onClick = onFastCharging,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardActionTile(
                    title = stringResource(R.string.action_charging_animation),
                    subtitle = state.preferences.animationConfig.style.displayName,
                    icon = Icons.Filled.Palette,
                    accent = Color(state.preferences.animationConfig.accentColorHex),
                    testTag = "btn_charging_animation",
                    onClick = onChargingAnimation,
                    modifier = Modifier.weight(1f)
                )
                DashboardActionTile(
                    title = stringResource(R.string.action_battery_modes),
                    subtitle = state.preferences.activeMode.id.replace('_', ' ').replaceFirstChar { it.uppercase() },
                    icon = Icons.Filled.Tune,
                    accent = MaterialTheme.colorScheme.tertiary,
                    testTag = "btn_battery_modes",
                    onClick = onBatteryModes,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardActionTile(
                    title = stringResource(R.string.action_battery_reports),
                    subtitle = "${state.recentSamples.size} local samples",
                    icon = Icons.Filled.Analytics,
                    accent = MaterialTheme.colorScheme.primary,
                    testTag = "btn_battery_reports",
                    onClick = onBatteryReports,
                    modifier = Modifier.weight(1f)
                )
                DashboardActionTile(
                    title = stringResource(R.string.action_icon_studio),
                    subtitle = state.preferences.iconStudioConfig.style.displayName,
                    icon = Icons.Filled.Widgets,
                    accent = MaterialTheme.colorScheme.secondary,
                    testTag = "btn_icon_studio",
                    onClick = onIconStudio,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Compact Thermal & Consumption Summary Card
        item {
            val dailyRate = state.dailyReport?.avgDropPerHour
            AmoledCard(onClick = onHeatProtection) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.Thermostat,
                            contentDescription = null,
                            tint = if (snap.temperatureC >= state.preferences.heatAlertThresholdC) {
                                MaterialTheme.colorScheme.error
                            } else MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.action_heat_protection),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Current $tempText • Limit ${state.preferences.heatAlertThresholdC.toInt()}°C",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    StatusPill(
                        text = if (snap.temperatureC >= state.preferences.heatAlertThresholdC) "WARM" else "SAFE",
                        color = if (snap.temperatureC >= state.preferences.heatAlertThresholdC) {
                            MaterialTheme.colorScheme.error
                        } else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            val dailyRate = state.dailyReport?.avgDropPerHour
            AmoledCard(onClick = onAppUsage) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.BatteryAlert,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Consumption & App Usage",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = dailyRate?.let { "Avg drain ~${"%.1f".format(it)}%/hr" }
                                    ?: "Collecting real local discharge trend",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = if (state.hasUsagePermission) "READY" else "GRANT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Subtle developer tag footer
        item {
            Spacer(Modifier.height(4.dp))
            com.example.ui.components.DeveloperCreditTag(
                modifier = Modifier.testTag("developer_credit_tag")
            )
        }
    }
}

@Composable
private fun DashboardActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accent.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
