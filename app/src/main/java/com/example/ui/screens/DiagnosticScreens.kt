package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DiagnosticClassification
import com.example.data.model.OptimizationAction
import com.example.ui.components.AmoledCard
import com.example.ui.components.BatteryHeroGauge
import com.example.ui.components.MetricMiniTile
import com.example.ui.components.SimpleLineTrendChart
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatDurationMinutes
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.SmartBatteryUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun BatteryDoctorScreen(
    state: SmartBatteryUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit
) {
    BackHandler(onBack = onBack)
    val report = state.doctorReport
    val snap = state.snapshot

    val statusColor = when (report?.classification) {
        DiagnosticClassification.NORMAL -> MaterialTheme.colorScheme.primary
        DiagnosticClassification.NEEDS_ATTENTION -> MaterialTheme.colorScheme.tertiary
        DiagnosticClassification.HIGH_TEMPERATURE,
        DiagnosticClassification.POSSIBLE_DEGRADATION -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.secondary
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.action_battery_doctor),
            subtitle = "Offline local rules-based diagnostic engine",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AmoledCard(borderColor = statusColor.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(
                                text = report?.classification?.name?.replace('_', ' ') ?: "ANALYZING",
                                color = statusColor
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = report?.summary ?: "Running offline sensor checks...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = report?.score?.toString() ?: "—",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.displayMedium,
                                color = statusColor
                            )
                            Text(
                                text = "INDEX",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onRefresh,
                        modifier = Modifier.fillMaxWidth().testTag("doctor_rescan_button")
                    ) {
                        Text("Re-run Offline Diagnostics")
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricMiniTile(
                        label = stringResource(R.string.label_cycles),
                        value = snap.cycleCount?.toString() ?: "N/A",
                        icon = Icons.Filled.Schedule,
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniTile(
                        label = stringResource(R.string.label_capacity),
                        value = snap.designCapacityMah?.let { "${it.toInt()} mAh" } ?: "N/A",
                        icon = Icons.Filled.ElectricMeter,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricMiniTile(
                        label = "Chemistry",
                        value = snap.technology,
                        icon = Icons.Filled.Info,
                        accent = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniTile(
                        label = "Charge Counter",
                        value = snap.chargeCounterMah?.let { "${it.toInt()} mAh" } ?: "N/A",
                        icon = Icons.Filled.Power,
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = "Diagnostic Findings",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(report?.findings.orEmpty(), key = { it.id }) { finding ->
                val fColor = when (finding.severity) {
                    DiagnosticClassification.NORMAL -> MaterialTheme.colorScheme.primary
                    DiagnosticClassification.NEEDS_ATTENTION -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.error
                }
                AmoledCard(borderColor = fColor.copy(alpha = 0.28f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (finding.severity == DiagnosticClassification.NORMAL) {
                                Icons.Filled.CheckCircle
                            } else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = fColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = finding.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = finding.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = finding.recommendation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = fColor
                    )
                }
            }

            if (!report?.unavailableMetrics.isNullOrEmpty()) {
                item {
                    AmoledCard {
                        Text(
                            text = "Device Limitations & Unavailable Sensors",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Smart Battery never invents missing hardware data. The following were not exposed by this device/OS:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        report?.unavailableMetrics?.forEach { metric ->
                            Text(
                                text = "• $metric",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmartOptimizationScreen(
    state: SmartBatteryUiState,
    onBack: () -> Unit,
    onRunOptimize: () -> Unit,
    onPerformAction: (OptimizationAction) -> Unit
) {
    BackHandler(onBack = onBack)
    val result = state.lastOptimizationResult

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.action_smart_optimize),
            subtitle = "Supported local power actions & guidance",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AmoledCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)) {
                    Text(
                        text = "Honest System Optimization",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Third-party Android apps cannot force-stop other apps silently. Smart Battery applies supported local profiles and links directly to Android's real power controls.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onRunOptimize,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("run_smart_optimize_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Analyze & Apply Supported Optimizations", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (result != null) {
                item {
                    AmoledCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = "Optimization Summary (Before → After)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Snapshot before: ${result.beforeLevel}% • ${"%.1f".format(result.beforeTempC)}°C • System Saver: ${if (result.beforePowerSave) "ON" else "OFF"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        result.appliedActions.forEach { line ->
                            Text(
                                text = "✓ $line",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = result.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Proposed Actions (${state.recommendations.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(state.recommendations, key = { it.id }) { action ->
                AmoledCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = action.category.uppercase(),
                            color = if (action.isSupportedDirectly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (action.isSupportedDirectly) "IN-APP" else "SYSTEM",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = action.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = action.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onPerformAction(action) },
                        modifier = Modifier.testTag("opt_action_${action.id}")
                    ) {
                        Text(if (action.isSupportedDirectly) "Apply Locally" else "Open Android Setting")
                    }
                }
            }
        }
    }
}

@Composable
fun FastChargingMonitorScreen(
    state: SmartBatteryUiState,
    onBack: () -> Unit,
    onOpenAnimations: () -> Unit
) {
    BackHandler(onBack = onBack)
    val snap = state.snapshot
    val accent = if (snap.isFastChargingDetected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.action_fast_charging),
            subtitle = "Real-time wattage, voltage, current & session log",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AmoledCard(borderColor = accent.copy(alpha = 0.4f)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BatteryHeroGauge(
                            levelPercent = snap.levelPercent,
                            accent = accent,
                            subtitle = when {
                                snap.isFull -> "FULL"
                                snap.isFastChargingDetected -> "FAST CHARGING"
                                snap.isCharging -> "CHARGING"
                                else -> "NOT PLUGGED IN"
                            },
                            secondaryInfo = snap.powerWatts?.let { "${"%.2f".format(it)} W live" }
                                ?: "Source: ${snap.chargingSource.name}"
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onOpenAnimations,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Preview Charging Animation")
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricMiniTile(
                        label = stringResource(R.string.label_power),
                        value = snap.powerWatts?.let { "${"%.2f".format(it)} W" } ?: "N/A",
                        icon = Icons.Filled.Bolt,
                        accent = accent,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniTile(
                        label = stringResource(R.string.label_current),
                        value = snap.currentNowMa?.let { "${"%.0f".format(abs(it))} mA" } ?: "N/A",
                        icon = Icons.Filled.Power,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricMiniTile(
                        label = stringResource(R.string.label_voltage),
                        value = if (snap.voltageMv > 0) "${snap.voltageMv} mV" else "N/A",
                        icon = Icons.Filled.ElectricMeter,
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniTile(
                        label = stringResource(R.string.label_temperature),
                        value = if (snap.temperatureC > 0f) "${"%.1f".format(snap.temperatureC)}°C" else "N/A",
                        icon = Icons.Filled.Thermostat,
                        accent = if (snap.temperatureC >= state.preferences.heatAlertThresholdC) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                AmoledCard {
                    Text(
                        text = "Hardware Integrity Note",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Smart Battery monitors real hardware charging telemetry. No software app can physically boost charger wattage or override your phone's charging controller.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Text(
                    text = "Charging Session History",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (state.chargingSessions.isEmpty()) {
                item {
                    AmoledCard {
                        Text(
                            text = "No charging sessions recorded yet. Plug in your charger to start building real session logs locally.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(state.chargingSessions, key = { it.id }) { session ->
                    AmoledCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${session.startLevel}% → ${session.endLevel}%",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatusPill(text = session.chargingSource, color = MaterialTheme.colorScheme.secondary)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${fmt.format(Date(session.startTimestampMs))} • ${formatDurationMinutes(session.durationMinutes)} • Peak ${"%.1f".format(session.peakTemperatureC)}°C${session.peakPowerWatts?.let { " • ${"%.1f".format(it)}W" }.orEmpty()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeatProtectionScreen(
    state: SmartBatteryUiState,
    onBack: () -> Unit,
    onUpdateHeatAlert: (Boolean, Float) -> Unit
) {
    BackHandler(onBack = onBack)
    val snap = state.snapshot
    val prefs = state.preferences
    val temps = state.recentSamples
        .map { it.temperatureC }
        .filter { it > 0f }
        .reversed()
    val isHot = snap.temperatureC >= prefs.heatAlertThresholdC

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.action_heat_protection),
            subtitle = "Thermal alerts & real temperature history",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AmoledCard(
                    borderColor = if (isHot) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Current Temperature",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (snap.temperatureC > 0f) "${"%.1f".format(snap.temperatureC)}°C" else "N/A",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.displayMedium,
                                color = if (isHot) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                        StatusPill(
                            text = if (isHot) "WARNING" else "SAFE RANGE",
                            color = if (isHot) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Note: Software cannot physically cool hardware. Heat Protection monitors sensor data and alerts you before sustained heat degrades battery chemistry.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                AmoledCard {
                    Text(
                        text = "Temperature Trend",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    SimpleLineTrendChart(
                        values = temps,
                        accent = if (isHot) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                        unitSuffix = "°C",
                        emptyMessage = "Collecting temperature readings locally. Check back after a few minutes."
                    )
                }
            }

            item {
                AmoledCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "High-Temperature Alert",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Trigger warning at ${prefs.heatAlertThresholdC.toInt()}°C",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.heatAlertsEnabled,
                            onCheckedChange = { onUpdateHeatAlert(it, prefs.heatAlertThresholdC) },
                            modifier = Modifier.testTag("heat_alert_switch")
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Slider(
                        value = prefs.heatAlertThresholdC,
                        onValueChange = { onUpdateHeatAlert(prefs.heatAlertsEnabled, it) },
                        valueRange = 36f..50f,
                        steps = 13
                    )
                }
            }

            item {
                AmoledCard {
                    Text(
                        text = "Practical Heat-Reduction Habits",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    val tips = listOf(
                        "Remove thick rubber or insulated cases during fast charging.",
                        "Avoid gaming or recording 4K video while plugged into a charger.",
                        "Keep the phone away from direct sunlight and car dashboards.",
                        "Place on a cool, flat hard surface instead of blankets or pillows."
                    )
                    tips.forEach { tip ->
                        Text(
                            text = "• $tip",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}
