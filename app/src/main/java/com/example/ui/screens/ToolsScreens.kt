package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BatteryModeType
import com.example.ui.components.AmoledCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.SmartBatteryUiState

@Composable
fun MonitorHubScreen(
    state: SmartBatteryUiState,
    onOpenFastCharging: () -> Unit,
    onOpenChargingAssistant: () -> Unit,
    onOpenHeatProtection: () -> Unit,
    onOpenAppUsage: () -> Unit,
    onOpenBatteryModes: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.nav_monitor),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Live charging, thermal safety, usage & power profiles",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
        }

        item {
            HubRowCard(
                title = stringResource(R.string.action_fast_charging),
                subtitle = state.snapshot.powerWatts?.let { "${"%.1f".format(it)} W live • ${state.chargingSessions.size} sessions" }
                    ?: "Real-time voltage, current & charging log",
                icon = Icons.Filled.Bolt,
                accent = MaterialTheme.colorScheme.secondary,
                testTag = "hub_fast_charging",
                onClick = onOpenFastCharging
            )
        }
        item {
            HubRowCard(
                title = stringResource(R.string.action_charging_assistant),
                subtitle = "Reminders at ${state.preferences.chargingReminderPercent}% • Low alert ${state.preferences.lowBatteryAlertPercent}%",
                icon = Icons.Filled.NotificationsActive,
                accent = MaterialTheme.colorScheme.primary,
                testTag = "hub_charging_assistant",
                onClick = onOpenChargingAssistant
            )
        }
        item {
            HubRowCard(
                title = stringResource(R.string.action_heat_protection),
                subtitle = if (state.snapshot.temperatureC > 0f) {
                    "${"%.1f".format(state.snapshot.temperatureC)}°C • Alert limit ${state.preferences.heatAlertThresholdC.toInt()}°C"
                } else "Thermal warnings & temperature trend",
                icon = Icons.Filled.Thermostat,
                accent = if (state.snapshot.temperatureC >= state.preferences.heatAlertThresholdC) {
                    MaterialTheme.colorScheme.error
                } else MaterialTheme.colorScheme.tertiary,
                testTag = "hub_heat_protection",
                onClick = onOpenHeatProtection
            )
        }
        item {
            HubRowCard(
                title = stringResource(R.string.action_app_usage),
                subtitle = if (state.hasUsagePermission) {
                    "${state.appUsageList.size} active apps in last 24h"
                } else "Requires Usage Access permission",
                icon = Icons.Filled.Apps,
                accent = MaterialTheme.colorScheme.secondary,
                testTag = "hub_app_usage",
                onClick = onOpenAppUsage
            )
        }
        item {
            HubRowCard(
                title = stringResource(R.string.action_battery_modes),
                subtitle = "Active: ${state.preferences.activeMode.id.replace('_', ' ').uppercase()}",
                icon = Icons.Filled.BatterySaver,
                accent = MaterialTheme.colorScheme.primary,
                testTag = "hub_battery_modes",
                onClick = onOpenBatteryModes
            )
        }
        if (state.alertEvents.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Local Alerts",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(state.alertEvents.take(5), key = { it.id }) { alert ->
                AmoledCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (alert.type == "HEAT") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                        )
                        StatusPill(
                            text = "${alert.levelPercent}%",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = alert.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HubRowCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    AmoledCard(
        modifier = Modifier.testTag(testTag),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(accent.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ChargingAssistantScreen(
    state: SmartBatteryUiState,
    onBack: () -> Unit,
    onUpdateChargeReminder: (Boolean, Int) -> Unit,
    onUpdateLowBattery: (Int) -> Unit,
    onUpdateDrainAlarm: (Boolean, Float) -> Unit
) {
    BackHandler(onBack = onBack)
    val prefs = state.preferences

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.action_charging_assistant),
            subtitle = "Reminders, drain alarm & healthy charging habits",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AmoledCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Charge Target Reminder",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Notify when charging reaches ${prefs.chargingReminderPercent}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.chargingReminderEnabled,
                            onCheckedChange = { onUpdateChargeReminder(it, prefs.chargingReminderPercent) }
                        )
                    }
                    Slider(
                        value = prefs.chargingReminderPercent.toFloat(),
                        onValueChange = { onUpdateChargeReminder(prefs.chargingReminderEnabled, it.toInt()) },
                        valueRange = 60f..100f,
                        steps = 7
                    )
                }
            }

            item {
                AmoledCard {
                    Text(
                        text = "Low Battery Warning (${prefs.lowBatteryAlertPercent}%)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Alerts locally before deep discharge.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = prefs.lowBatteryAlertPercent.toFloat(),
                        onValueChange = { onUpdateLowBattery(it.toInt()) },
                        valueRange = 10f..40f,
                        steps = 5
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
                                text = "Unusual Battery Drain Alarm",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Flag discharge above ${prefs.drainThresholdPerHour.toInt()}%/hr",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.drainAlarmEnabled,
                            onCheckedChange = { onUpdateDrainAlarm(it, prefs.drainThresholdPerHour) }
                        )
                    }
                    Slider(
                        value = prefs.drainThresholdPerHour,
                        onValueChange = { onUpdateDrainAlarm(prefs.drainAlarmEnabled, it) },
                        valueRange = 6f..30f,
                        steps = 11
                    )
                }
            }

            item {
                AmoledCard {
                    Text(
                        text = "Android Hardware Capability Note",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Standard Android apps cannot electrically disconnect a physical charger or directly control charging amperage. Smart Battery sends timely reminders so you can unplug safely.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private data class ModeDisplayInfo(
    val type: BatteryModeType,
    val title: String,
    val summary: String,
    val icon: ImageVector,
    val accent: Color,
    val tips: String
)

@Composable
fun BatteryModesScreen(
    state: SmartBatteryUiState,
    onBack: () -> Unit,
    onSelectMode: (BatteryModeType) -> Unit,
    onOpenSystemPowerSaver: () -> Unit
) {
    BackHandler(onBack = onBack)
    val modes = listOf(
        ModeDisplayInfo(
            BatteryModeType.NORMAL,
            "Normal Mode",
            "Balanced everyday usage with standard monitoring alerts.",
            Icons.Filled.ElectricBolt,
            MaterialTheme.colorScheme.primary,
            "Default brightness • 42°C heat alert • Standard notifications"
        ),
        ModeDisplayInfo(
            BatteryModeType.SMART_SAVER,
            "Smart Saver Mode",
            "Lowers alert tolerance and recommends system Battery Saver.",
            Icons.Filled.BatterySaver,
            MaterialTheme.colorScheme.secondary,
            "30–60s screen timeout recommended • High-drain alarm active"
        ),
        ModeDisplayInfo(
            BatteryModeType.ULTRA_SAVER,
            "Ultra Saver Mode",
            "Maximum guidance for critical low-battery endurance.",
            Icons.Filled.PowerSettingsNew,
            MaterialTheme.colorScheme.error,
            "Suggests native Android Ultra/Battery Saver, dark mode & minimal apps"
        ),
        ModeDisplayInfo(
            BatteryModeType.NIGHT,
            "Night Mode",
            "Overnight standby tips and charge target monitoring.",
            Icons.Filled.DarkMode,
            MaterialTheme.colorScheme.tertiary,
            "Pairs well with 80% charging reminder & low animation brightness"
        ),
        ModeDisplayInfo(
            BatteryModeType.GAMING,
            "Gaming Mode",
            "Focused thermal and drain monitoring during heavy sessions.",
            Icons.Filled.SportsEsports,
            MaterialTheme.colorScheme.secondary,
            "Watch temperature closely while gaming; avoid fast-charging at peak load"
        )
    )

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.action_battery_modes),
            subtitle = "Choose your local battery management profile",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(modes, key = { it.type.id }) { mode ->
                val isSelected = state.preferences.activeMode == mode.type
                Surface(
                    onClick = { onSelectMode(mode.type) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mode_card_${mode.type.id}"),
                    shape = RoundedCornerShape(22.dp),
                    color = if (isSelected) mode.accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) mode.accent else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = mode.icon, contentDescription = null, tint = mode.accent)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = mode.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Active mode",
                                    tint = mode.accent
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = mode.tips,
                            style = MaterialTheme.typography.labelSmall,
                            color = mode.accent
                        )
                    }
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onOpenSystemPowerSaver,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open Native Android Battery Saver Settings")
                }
            }
        }
    }
}

@Composable
fun AppUsageAnalyzerScreen(
    state: SmartBatteryUiState,
    onBack: () -> Unit,
    onRequestUsageAccess: () -> Unit,
    onRefresh: () -> Unit
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.action_app_usage),
            subtitle = "Screen-on foreground time via UsageStatsManager",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AmoledCard(borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Usage Time vs. Battery mAh",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Android restricts exact per-app battery mAh metrics from third-party apps. This analyzer displays real foreground usage duration so you can spot heavy apps honestly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!state.hasUsagePermission) {
                item {
                    AmoledCard {
                        Text(
                            text = "Usage Access Permission Required",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Grant Usage Access for Smart Battery in Android Settings to read local app screen time. Data never leaves your device.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onRequestUsageAccess,
                            modifier = Modifier.fillMaxWidth().testTag("grant_usage_access_btn")
                        ) {
                            Text("Open Usage Access Settings")
                        }
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Last 24 Hours (${state.appUsageList.size} apps)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        OutlinedButton(onClick = onRefresh) {
                            Text("Refresh")
                        }
                    }
                }
                if (state.appUsageList.isEmpty()) {
                    item {
                        AmoledCard {
                            Text(
                                text = "No foreground app usage recorded in the last 24 hours yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(state.appUsageList, key = { it.packageName }) { entry ->
                        AmoledCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.appName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = entry.launchHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = formatDurationMs(entry.totalTimeForegroundMs),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
