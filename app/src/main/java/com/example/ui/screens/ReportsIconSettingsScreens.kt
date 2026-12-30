package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BatteryIconStyle
import com.example.data.model.IconStudioConfig
import com.example.ui.components.AmoledCard
import com.example.ui.components.MetricMiniTile
import com.example.ui.components.SimpleLineTrendChart
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatDurationMinutes
import com.example.ui.theme.AccentPresetColors
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.SmartBatteryUiState

@Composable
fun BatteryReportsScreen(
    state: SmartBatteryUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onExportCsv: (Int, (String) -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var showWeekly by remember { mutableStateOf(false) }
    val summary = if (showWeekly) state.weeklyReport else state.dailyReport
    val levelTrend = state.recentSamples.map { it.levelPercent.toFloat() }.reversed()
    val tempTrend = state.recentSamples.map { it.temperatureC }.filter { it > 0f }.reversed()

    LaunchedEffect(Unit) { onRefresh() }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.action_battery_reports),
            subtitle = "Local daily & weekly summaries stored offline",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = !showWeekly,
                        onClick = { showWeekly = false },
                        label = { Text("Daily Report") },
                        modifier = Modifier.testTag("report_daily_tab")
                    )
                    FilterChip(
                        selected = showWeekly,
                        onClick = { showWeekly = true },
                        label = { Text("Weekly Report") },
                        modifier = Modifier.testTag("report_weekly_tab")
                    )
                }
            }

            item {
                AmoledCard {
                    Text(
                        text = summary?.dateLabel ?: if (showWeekly) "Last 7 Days" else "Last 24 Hours",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricMiniTile(
                            label = "Samples",
                            value = (summary?.sampleCount ?: 0).toString(),
                            icon = Icons.Filled.Info,
                            accent = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniTile(
                            label = "Sessions",
                            value = (summary?.chargingSessionsCount ?: 0).toString(),
                            icon = Icons.Filled.Bolt,
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricMiniTile(
                            label = "Charge Time",
                            value = formatDurationMinutes(summary?.totalChargingMinutes ?: 0L),
                            icon = Icons.Filled.Bolt,
                            accent = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniTile(
                            label = "Peak Temp",
                            value = if ((summary?.maxTempC ?: 0f) > 0f) "${"%.1f".format(summary?.maxTempC)}°C" else "N/A",
                            icon = Icons.Filled.Info,
                            accent = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Level range: ${summary?.minLevel ?: 0}% – ${summary?.maxLevel ?: 0}% • Optimizations: ${summary?.optimizationsCount ?: 0}" +
                            (summary?.avgDropPerHour?.let { " • Avg drain: ${"%.1f".format(it)}%/hr" }.orEmpty()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                AmoledCard {
                    Text("Battery Level Trend", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    SimpleLineTrendChart(
                        values = levelTrend,
                        accent = MaterialTheme.colorScheme.primary,
                        unitSuffix = "%",
                        emptyMessage = "Record at least 2 battery snapshots to visualize level trends."
                    )
                }
            }

            item {
                AmoledCard {
                    Text("Temperature History", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    SimpleLineTrendChart(
                        values = tempTrend,
                        accent = MaterialTheme.colorScheme.tertiary,
                        unitSuffix = "°C",
                        emptyMessage = "Temperature curve appears after collecting local readings."
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        onExportCsv(if (showWeekly) 7 else 1) { csv ->
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, "Smart Battery Report")
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(share, "Export Local Report"))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("export_report_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Export Offline CSV Report")
                }
            }
        }
    }
}

@Composable
fun BatteryIconStudioScreen(
    state: SmartBatteryUiState,
    onBack: () -> Unit,
    onUpdateConfig: (IconStudioConfig) -> Unit
) {
    BackHandler(onBack = onBack)
    val config = state.preferences.iconStudioConfig
    val accent = Color(config.accentColorHex)
    val level = state.snapshot.levelPercent

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.action_icon_studio),
            subtitle = "Customize widget & notification battery indicator",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AmoledCard(borderColor = accent.copy(alpha = 0.45f)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatusPill(text = config.style.displayName.uppercase(), color = accent)
                        Spacer(Modifier.height(18.dp))
                        Box(
                            modifier = Modifier.size(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val frac = level / 100f
                                when (config.style) {
                                    BatteryIconStyle.CLASSIC -> {
                                        drawRoundRect(
                                            color = accent.copy(alpha = 0.8f),
                                            topLeft = Offset(size.width * 0.22f, size.height * 0.14f),
                                            size = Size(size.width * 0.56f, size.height * 0.78f),
                                            cornerRadius = CornerRadius(20f, 20f),
                                            style = Stroke(width = 8f)
                                        )
                                        drawRoundRect(
                                            color = accent,
                                            topLeft = Offset(size.width * 0.38f, size.height * 0.06f),
                                            size = Size(size.width * 0.24f, size.height * 0.08f),
                                            cornerRadius = CornerRadius(8f, 8f)
                                        )
                                        val fillH = (size.height * 0.66f) * frac
                                        drawRoundRect(
                                            color = accent,
                                            topLeft = Offset(
                                                size.width * 0.28f,
                                                size.height * 0.86f - fillH
                                            ),
                                            size = Size(size.width * 0.44f, fillH),
                                            cornerRadius = CornerRadius(12f, 12f)
                                        )
                                    }
                                    BatteryIconStyle.CIRCULAR -> {
                                        drawCircle(color = accent.copy(alpha = 0.18f), style = Stroke(14f))
                                        drawArc(
                                            color = accent,
                                            startAngle = -90f,
                                            sweepAngle = 360f * frac,
                                            useCenter = false,
                                            style = Stroke(14f, cap = StrokeCap.Round)
                                        )
                                    }
                                    BatteryIconStyle.MINIMAL -> {
                                        drawRoundRect(
                                            color = accent.copy(alpha = 0.2f),
                                            topLeft = Offset(10f, size.height * 0.4f),
                                            size = Size(size.width - 20f, size.height * 0.2f),
                                            cornerRadius = CornerRadius(30f, 30f)
                                        )
                                        drawRoundRect(
                                            color = accent,
                                            topLeft = Offset(10f, size.height * 0.4f),
                                            size = Size((size.width - 20f) * frac, size.height * 0.2f),
                                            cornerRadius = CornerRadius(30f, 30f)
                                        )
                                    }
                                    BatteryIconStyle.LIGHTNING,
                                    BatteryIconStyle.DIGITAL -> {
                                        drawCircle(color = accent.copy(alpha = 0.16f))
                                        drawCircle(color = accent.copy(alpha = 0.6f), style = Stroke(4f))
                                    }
                                }
                            }
                            if (config.showPercentage) {
                                Text(
                                    text = "$level%",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    color = if (config.style == BatteryIconStyle.CLASSIC && level >= 45) PureWhite else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Note: Third-party apps cannot replace Android's native status bar icon. Changes apply to your Smart Battery Home-Screen Widget and optional Notification Indicator.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                AmoledCard {
                    Text("Indicator Style", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BatteryIconStyle.entries) { st ->
                            FilterChip(
                                selected = config.style == st,
                                onClick = { onUpdateConfig(config.copy(style = st)) },
                                label = { Text(st.displayName) },
                                modifier = Modifier.testTag("icon_style_${st.id}")
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text("Color Theme", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Percentage Text", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = config.showPercentage,
                            onCheckedChange = { onUpdateConfig(config.copy(showPercentage = it)) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notification Bar Indicator", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Persistent low-priority status card (supported)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = config.showNotificationIndicator,
                            onCheckedChange = { onUpdateConfig(config.copy(showNotificationIndicator = it)) },
                            modifier = Modifier.testTag("icon_notification_toggle")
                        )
                    }
                }
            }

            item {
                AmoledCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Add Home-Screen Widget", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Long-press your home screen → Widgets → Smart Battery to pin your customized live battery badge. It automatically updates with the style and color chosen above.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    state: SmartBatteryUiState,
    onOpenLanguage: () -> Unit,
    onOpenPermissions: () -> Unit,
    onToggleBgMonitoring: (Boolean) -> Unit,
    onToggleChargingAnimation: (Boolean) -> Unit,
    onToggleHeatAlerts: (Boolean) -> Unit,
    onSetRetentionDays: (Int) -> Unit,
    onClearHistory: () -> Unit
) {
    val prefs = state.preferences
    var showClearConfirm by remember { mutableStateOf(false) }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear Local History?") },
            text = { Text("This deletes all stored battery samples, charging sessions, alerts, and optimization logs on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearHistory()
                    showClearConfirm = false
                }) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Offline-first configuration, privacy & device compatibility",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            AmoledCard(onClick = onOpenLanguage, modifier = Modifier.testTag("settings_language_row")) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${prefs.language.nativeName}${if (prefs.language.isRtl) " (RTL)" else ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }

        item {
            AmoledCard(onClick = onOpenPermissions, modifier = Modifier.testTag("settings_permissions_row")) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_permissions), style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Usage stats & notifications explained",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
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
                        Text(stringResource(R.string.settings_bg_monitoring), style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Low-power WorkManager sampling every 15 min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = prefs.backgroundMonitoringEnabled, onCheckedChange = onToggleBgMonitoring)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Charging Animation Trigger", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = prefs.animationConfig.enabled, onCheckedChange = onToggleChargingAnimation)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Heat Protection Alerts", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = prefs.heatAlertsEnabled, onCheckedChange = onToggleHeatAlerts)
                }
                Spacer(Modifier.height(10.dp))
                Text("History Retention", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7, 14, 30).forEach { days ->
                        FilterChip(
                            selected = prefs.recordRetentionDays == days,
                            onClick = { onSetRetentionDays(days) },
                            label = { Text("${days}d") }
                        )
                    }
                }
            }
        }

        item {
            AmoledCard(onClick = { showClearConfirm = true }, modifier = Modifier.testTag("settings_clear_history")) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.settings_clear_history),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Erase all Room database records locally",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            AmoledCard {
                Text(stringResource(R.string.settings_about), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Smart Battery v1.0 • 100% Offline\nCompatible with Samsung, Google Pixel, Xiaomi/Redmi, OPPO, Vivo, Realme, OnePlus, Motorola, Infinix, Tecno, and Nothing devices.\n\nOEM Note: Some manufacturers restrict background activity launches or hide charge cycle count & live current sensors. Always allow auto-start / unrestricted battery if you want automatic charging animations after screen lock.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                com.example.ui.components.DeveloperCreditTag()
            }
        }
    }
}

@Composable
fun LanguageSelectionScreen(
    currentLanguage: AppLanguage,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.settings_language),
            subtitle = "Includes RTL layout for Urdu & Arabic",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(AppLanguage.entries) { lang ->
                val selected = lang == currentLanguage
                Surface(
                    onClick = { onSelectLanguage(lang) },
                    modifier = Modifier.fillMaxWidth().testTag("lang_option_${lang.code}"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = lang.nativeName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (lang.isRtl) "Right-to-Left (RTL)" else "Left-to-Right (LTR)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionsExplanationScreen(
    state: SmartBatteryUiState,
    onBack: () -> Unit,
    onRefreshPermissions: () -> Unit,
    onOpenSystemIntent: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onRefreshPermissions() }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = stringResource(R.string.settings_permissions),
            subtitle = "Transparent least-privilege access",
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text("Notifications", style = MaterialTheme.typography.titleMedium)
                        }
                        StatusPill(
                            text = if (state.hasNotificationPermission) "GRANTED" else "OFF",
                            color = if (state.hasNotificationPermission) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Used only for local heat warnings, unusual drain alarms, charging target reminders, and the optional Battery Indicator notification.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!state.hasNotificationPermission) {
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onOpenSystemIntent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            }
                        }) {
                            Text("Grant Notifications")
                        }
                    }
                }
            }

            item {
                AmoledCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(10.dp))
                            Text("Usage Stats Access", style = MaterialTheme.typography.titleMedium)
                        }
                        StatusPill(
                            text = if (state.hasUsagePermission) "GRANTED" else "OFF",
                            color = if (state.hasUsagePermission) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Optional permission enabling the local App Usage Analyzer. Smart Battery reads foreground duration strictly on-device and has NO internet permission.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = { onOpenSystemIntent(Settings.ACTION_USAGE_ACCESS_SETTINGS) }) {
                        Text("Open Usage Access Settings")
                    }
                }
            }

            item {
                AmoledCard {
                    Text("No Internet • No Storage • No Root", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "This app intentionally omits INTERNET, READ_MEDIA_IMAGES, READ_EXTERNAL_STORAGE, and root requests. All history stays exclusively in local Room SQLite storage.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
