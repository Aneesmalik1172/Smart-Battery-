package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SmartBatteryApp
import com.example.data.local.AlertEventEntity
import com.example.data.local.BatterySampleEntity
import com.example.data.local.ChargingSessionEntity
import com.example.data.local.OptimizationLogEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppUsageEntry
import com.example.data.model.BatteryModeType
import com.example.data.model.BatterySnapshot
import com.example.data.model.ChargingAnimationConfig
import com.example.data.model.DailyReportSummary
import com.example.data.model.DoctorReport
import com.example.data.model.IconStudioConfig
import com.example.data.model.OptimizationAction
import com.example.data.model.OptimizationActionType
import com.example.data.model.OptimizationResult
import com.example.data.model.UserPreferences
import com.example.data.monitor.BatteryDoctorEngine
import com.example.data.monitor.SmartOptimizationEngine
import com.example.widget.BatteryStatusWidget
import com.example.workers.BatteryMonitorWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SmartBatteryUiState(
    val snapshot: BatterySnapshot = BatterySnapshot(),
    val preferences: UserPreferences = UserPreferences(),
    val recentSamples: List<BatterySampleEntity> = emptyList(),
    val chargingSessions: List<ChargingSessionEntity> = emptyList(),
    val optimizationLogs: List<OptimizationLogEntity> = emptyList(),
    val alertEvents: List<AlertEventEntity> = emptyList(),
    val doctorReport: DoctorReport? = null,
    val recommendations: List<OptimizationAction> = emptyList(),
    val lastOptimizationResult: OptimizationResult? = null,
    val appUsageList: List<AppUsageEntry> = emptyList(),
    val hasUsagePermission: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val dailyReport: DailyReportSummary? = null,
    val weeklyReport: DailyReportSummary? = null,
    val statusMessage: String? = null
)

class SmartBatteryViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SmartBatteryApp
    private val container = app.container

    private val _snapshot = MutableStateFlow(container.batteryMonitorEngine.readCurrentSnapshot())
    private val _lastOptResult = MutableStateFlow<OptimizationResult?>(null)
    private val _appUsage = MutableStateFlow<List<AppUsageEntry>>(emptyList())
    private val _hasUsagePerm = MutableStateFlow(container.usageStatsRepository.hasUsageStatsPermission())
    private val _hasNotifPerm = MutableStateFlow(container.notificationHelper.hasNotificationPermission())
    private val _dailyReport = MutableStateFlow<DailyReportSummary?>(null)
    private val _weeklyReport = MutableStateFlow<DailyReportSummary?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)

    private val prefsFlow = container.preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    private val samplesFlow = container.batteryRepository.observeRecentSamples(120)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val sessionsFlow = container.batteryRepository.observeChargingSessions(40)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val optLogsFlow = container.batteryRepository.observeOptimizationLogs(25)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val alertsFlow = container.batteryRepository.observeAlertEvents(30)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<SmartBatteryUiState> = combine(
        combine(_snapshot, prefsFlow, samplesFlow, sessionsFlow) { snap, prefs, samples, sessions ->
            Quad(snap, prefs, samples, sessions)
        },
        combine(optLogsFlow, alertsFlow, _lastOptResult, _appUsage) { logs, alerts, optRes, usage ->
            Quad(logs, alerts, optRes, usage)
        },
        combine(_hasUsagePerm, _hasNotifPerm, _dailyReport, _weeklyReport, _statusMessage) { u, n, d, w, msg ->
            Quint(u, n, d, w, msg)
        }
    ) { first, second, third ->
        val snap = first.a
        val prefs = first.b
        val samples = first.c
        val hasUsage = third.a
        val doctor = BatteryDoctorEngine.analyze(snap, samples, prefs.heatAlertThresholdC)
        val recs = SmartOptimizationEngine.generateRecommendations(snap, prefs, hasUsage)

        SmartBatteryUiState(
            snapshot = snap,
            preferences = prefs,
            recentSamples = samples,
            chargingSessions = first.d,
            optimizationLogs = second.a,
            alertEvents = second.b,
            doctorReport = doctor,
            recommendations = recs,
            lastOptimizationResult = second.c,
            appUsageList = second.d,
            hasUsagePermission = hasUsage,
            hasNotificationPermission = third.b,
            dailyReport = third.c,
            weeklyReport = third.d,
            statusMessage = third.e
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SmartBatteryUiState())

    init {
        viewModelScope.launch {
            container.batteryMonitorEngine.observeBatteryChanges().collect { snap ->
                _snapshot.value = snap
                withContext(Dispatchers.IO) {
                    container.batteryRepository.recordSample(snap, minIntervalMs = 60_000L)
                    val prefs = prefsFlow.value
                    if (prefs.iconStudioConfig.showNotificationIndicator) {
                        container.notificationHelper.updateIndicatorNotification(snap, prefs.iconStudioConfig)
                    }
                }
            }
        }
        refreshPermissionsAndUsage()
        refreshReports()
    }

    fun refreshSnapshot() {
        val snap = container.batteryMonitorEngine.readCurrentSnapshot()
        _snapshot.value = snap
        viewModelScope.launch(Dispatchers.IO) {
            container.batteryRepository.recordSample(snap, minIntervalMs = 10_000L)
            BatteryStatusWidget.updateAllWidgets(app)
        }
    }

    fun refreshPermissionsAndUsage() {
        val usageGranted = container.usageStatsRepository.hasUsageStatsPermission()
        val notifGranted = container.notificationHelper.hasNotificationPermission()
        _hasUsagePerm.value = usageGranted
        _hasNotifPerm.value = notifGranted
        if (usageGranted) {
            viewModelScope.launch(Dispatchers.IO) {
                val stats = container.usageStatsRepository.getRecentAppUsage(24L)
                _appUsage.value = stats
            }
        } else {
            _appUsage.value = emptyList()
        }
    }

    fun refreshReports() {
        viewModelScope.launch(Dispatchers.IO) {
            _dailyReport.value = container.batteryRepository.buildReportSummary(1)
            _weeklyReport.value = container.batteryRepository.buildReportSummary(7)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            container.preferencesRepository.setOnboardingCompleted(true)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            container.preferencesRepository.setLanguage(language)
        }
    }

    fun setBatteryMode(mode: BatteryModeType) {
        viewModelScope.launch {
            container.preferencesRepository.setActiveMode(mode)
            _statusMessage.value = "${mode.id.replace('_', ' ').replaceFirstChar { it.uppercase() }} mode activated"
        }
    }

    fun setBackgroundMonitoring(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesRepository.setBackgroundMonitoring(enabled)
            if (enabled) BatteryMonitorWorker.schedule(app) else BatteryMonitorWorker.cancel(app)
        }
    }

    fun setHeatAlertSettings(enabled: Boolean, thresholdC: Float) {
        viewModelScope.launch {
            container.preferencesRepository.setHeatAlertSettings(enabled, thresholdC)
        }
    }

    fun setDrainAlarmSettings(enabled: Boolean, thresholdPerHour: Float) {
        viewModelScope.launch {
            container.preferencesRepository.setDrainAlarmSettings(enabled, thresholdPerHour)
        }
    }

    fun setChargingReminderSettings(enabled: Boolean, targetPercent: Int) {
        viewModelScope.launch {
            container.preferencesRepository.setChargingReminderSettings(enabled, targetPercent)
        }
    }

    fun setLowBatteryAlertPercent(percent: Int) {
        viewModelScope.launch {
            container.preferencesRepository.setLowBatteryAlertPercent(percent)
        }
    }

    fun setRetentionDays(days: Int) {
        viewModelScope.launch {
            container.preferencesRepository.setRetentionDays(days)
            container.batteryRepository.pruneOldRecords(days)
        }
    }

    fun updateAnimationConfig(config: ChargingAnimationConfig) {
        viewModelScope.launch {
            container.preferencesRepository.updateAnimationConfig(config)
        }
    }

    fun updateIconStudioConfig(config: IconStudioConfig) {
        viewModelScope.launch {
            container.preferencesRepository.updateIconStudioConfig(config)
            if (config.showNotificationIndicator) {
                container.notificationHelper.updateIndicatorNotification(_snapshot.value, config)
            } else {
                container.notificationHelper.cancelIndicatorNotification()
            }
            BatteryStatusWidget.updateAllWidgets(app)
        }
    }

    fun runSmartOptimize() {
        viewModelScope.launch {
            val snap = container.batteryMonitorEngine.readCurrentSnapshot()
            _snapshot.value = snap
            val prefs = prefsFlow.value
            val applied = mutableListOf<String>()

            if (prefs.activeMode == BatteryModeType.NORMAL) {
                container.preferencesRepository.setActiveMode(BatteryModeType.SMART_SAVER)
                applied.add("Switched to Smart Saver profile")
            }
            if (!prefs.heatAlertsEnabled) {
                container.preferencesRepository.setHeatAlertSettings(true, prefs.heatAlertThresholdC)
                applied.add("Enabled heat protection warnings")
            }
            if (!prefs.drainAlarmEnabled) {
                container.preferencesRepository.setDrainAlarmSettings(true, prefs.drainThresholdPerHour)
                applied.add("Enabled unusual drain alarm")
            }

            if (applied.isEmpty()) {
                applied.add("Local monitoring & safety profiles already active")
            }

            val recs = SmartOptimizationEngine.generateRecommendations(snap, prefs, _hasUsagePerm.value)
            container.batteryRepository.logOptimization(
                beforeLevel = snap.levelPercent,
                beforeTempC = snap.temperatureC,
                modeApplied = BatteryModeType.SMART_SAVER.name,
                actionsSummary = applied.joinToString(" • "),
                recommendationsCount = recs.size
            )
            _lastOptResult.value = OptimizationResult(
                beforeLevel = snap.levelPercent,
                beforeTempC = snap.temperatureC,
                beforePowerSave = snap.isPowerSaveMode,
                appliedActions = applied,
                recommendationsCount = recs.size,
                note = "Supported local optimizations applied. Use the Android settings buttons below for system Battery Saver, brightness, and per-app limits."
            )
            refreshReports()
        }
    }

    fun performOptimizationAction(action: OptimizationAction) {
        when (action.actionType) {
            OptimizationActionType.ENABLE_SMART_SAVER_PROFILE -> setBatteryMode(BatteryModeType.SMART_SAVER)
            OptimizationActionType.ENABLE_HEAT_ALERTS -> setHeatAlertSettings(true, prefsFlow.value.heatAlertThresholdC)
            OptimizationActionType.ENABLE_DRAIN_ALARM -> setDrainAlarmSettings(true, prefsFlow.value.drainThresholdPerHour)
            OptimizationActionType.OPEN_POWER_SAVER_SETTINGS -> openSystemIntent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
            OptimizationActionType.OPEN_DISPLAY_SETTINGS,
            OptimizationActionType.OPEN_BRIGHTNESS_HINT -> openSystemIntent(Settings.ACTION_DISPLAY_SETTINGS)
            OptimizationActionType.OPEN_BATTERY_OPTIMIZATION_SETTINGS ->
                openSystemIntent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            OptimizationActionType.OPEN_APP_USAGE_ACCESS -> openSystemIntent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        }
    }

    fun openSystemIntent(action: String) {
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { app.startActivity(intent) }.onFailure {
            runCatching {
                app.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            container.batteryRepository.clearAllHistory()
            _dailyReport.value = container.batteryRepository.buildReportSummary(1)
            _weeklyReport.value = container.batteryRepository.buildReportSummary(7)
            _statusMessage.value = "Local battery history cleared"
        }
    }

    fun exportReportCsv(daysBack: Int, onReady: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val csv = container.batteryRepository.exportReportCsv(daysBack)
            withContext(Dispatchers.Main) { onReady(csv) }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
    private data class Quint<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
}
