package com.example.data.model

enum class ChargingSource {
    AC,
    USB,
    WIRELESS,
    DOCK,
    NONE,
    UNKNOWN
}

enum class BatteryHealthStatus {
    GOOD,
    OVERHEAT,
    DEAD,
    OVER_VOLTAGE,
    UNSPECIFIED_FAILURE,
    COLD,
    UNKNOWN
}

enum class DiagnosticClassification {
    NORMAL,
    NEEDS_ATTENTION,
    HIGH_TEMPERATURE,
    POSSIBLE_DEGRADATION,
    INSUFFICIENT_DATA
}

enum class BatteryModeType(val id: String) {
    NORMAL("normal"),
    SMART_SAVER("smart_saver"),
    ULTRA_SAVER("ultra_saver"),
    NIGHT("night"),
    GAMING("gaming")
}

enum class AnimationStyle(val id: String, val number: Int, val displayName: String, val tagline: String) {
    NEON_CIRCLE("neon_circle", 1, "Neon Circle", "Glowing ring & plasma waves"),
    LIGHTNING_ENERGY("lightning_energy", 2, "Lightning Energy", "Dual-tone storm bolts"),
    LIQUID_BATTERY("liquid_battery", 3, "Liquid Battery", "3D glass fill & bubbles"),
    HOLOGRAPHIC_3D("holographic_3d", 4, "3D Holographic", "Cyber cylinder & base rings"),
    DIGITAL_CLOCK("digital_clock", 5, "Digital Clock", "Real-time AMOLED clock"),
    BLUE_ENERGY("blue_energy", 6, "Blue Energy", "Swirling plasma & floor ripples"),
    MINIMAL_WHITE("minimal_white", 7, "Minimal White", "Pure ring & silk waves"),
    PARTICLE_ENERGY("particle_energy", 8, "Particle Energy", "Rising photon fountain"),
    GALAXY_STYLE("galaxy_style", 9, "Galaxy Style", "Spiral cosmos & horizon"),
    FIRE_ENERGY("fire_energy", 10, "Fire Energy", "Blazing flame ring & embers");

    companion object {
        fun fromId(id: String): AnimationStyle = entries.firstOrNull { it.id == id } ?: NEON_CIRCLE
    }
}

enum class BatteryIconStyle(val id: String, val displayName: String) {
    CLASSIC("classic", "Classic"),
    CIRCULAR("circular", "Circular"),
    MINIMAL("minimal", "Minimal"),
    LIGHTNING("lightning", "Lightning"),
    DIGITAL("digital", "Digital");

    companion object {
        fun fromId(id: String): BatteryIconStyle = entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class AppLanguage(val code: String, val nativeName: String, val isRtl: Boolean) {
    ENGLISH("en", "English", false),
    URDU("ur", "اردو", true),
    HINDI("hi", "हिन्दी", false),
    FRENCH("fr", "Français", false),
    ARABIC("ar", "العربية", true);

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class BatterySnapshot(
    val levelPercent: Int = 0,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val chargingSource: ChargingSource = ChargingSource.NONE,
    val temperatureC: Float = 0f,
    val voltageMv: Int = 0,
    val currentNowMa: Float? = null,
    val currentAverageMa: Float? = null,
    val powerWatts: Float? = null,
    val chargeCounterMah: Float? = null,
    val designCapacityMah: Float? = null,
    val cycleCount: Int? = null,
    val healthStatus: BatteryHealthStatus = BatteryHealthStatus.UNKNOWN,
    val technology: String = "Unknown",
    val estimatedMinutesRemaining: Long? = null,
    val isFastChargingDetected: Boolean = false,
    val isPowerSaveMode: Boolean = false,
    val isScreenInteractive: Boolean = true,
    val manufacturer: String = "",
    val model: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

data class DiagnosticFinding(
    val id: String,
    val title: String,
    val detail: String,
    val recommendation: String,
    val severity: DiagnosticClassification
)

data class DoctorReport(
    val classification: DiagnosticClassification,
    val score: Int?,
    val summary: String,
    val findings: List<DiagnosticFinding>,
    val unavailableMetrics: List<String>,
    val timestampMs: Long = System.currentTimeMillis()
)

data class OptimizationAction(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val isSupportedDirectly: Boolean,
    val actionType: OptimizationActionType,
    val isApplied: Boolean = false
)

enum class OptimizationActionType {
    OPEN_POWER_SAVER_SETTINGS,
    OPEN_DISPLAY_SETTINGS,
    OPEN_BRIGHTNESS_HINT,
    OPEN_BATTERY_OPTIMIZATION_SETTINGS,
    OPEN_APP_USAGE_ACCESS,
    ENABLE_SMART_SAVER_PROFILE,
    ENABLE_HEAT_ALERTS,
    ENABLE_DRAIN_ALARM
}

data class OptimizationResult(
    val beforeLevel: Int,
    val beforeTempC: Float,
    val beforePowerSave: Boolean,
    val appliedActions: List<String>,
    val recommendationsCount: Int,
    val note: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class AppUsageEntry(
    val packageName: String,
    val appName: String,
    val totalTimeForegroundMs: Long,
    val lastTimeUsedMs: Long,
    val launchHint: String
)

data class DailyReportSummary(
    val dateLabel: String,
    val sampleCount: Int,
    val minLevel: Int,
    val maxLevel: Int,
    val avgTempC: Float,
    val maxTempC: Float,
    val chargingSessionsCount: Int,
    val totalChargingMinutes: Long,
    val optimizationsCount: Int,
    val avgDropPerHour: Float?
)

data class ChargingAnimationConfig(
    val enabled: Boolean = true,
    val style: AnimationStyle = AnimationStyle.NEON_CIRCLE,
    val accentColorHex: Long = 0xFF00E676L,
    val backgroundColorHex: Long = 0xFF000000L,
    val favoriteStyle: AnimationStyle = AnimationStyle.NEON_CIRCLE,
    val speedMultiplier: Float = 1.0f,
    val effectsIntensity: Float = 1.0f,
    val showPercentage: Boolean = true,
    val showWatts: Boolean = true,
    val showVoltage: Boolean = true,
    val showCurrent: Boolean = true,
    val showTemperature: Boolean = true,
    val showClock: Boolean = true,
    val showEstimatedTime: Boolean = true,
    val brightnessFraction: Float = 0.75f,
    val autoDismissOnDisconnect: Boolean = true,
    val keepScreenOnWhileAnimating: Boolean = true
)

data class IconStudioConfig(
    val style: BatteryIconStyle = BatteryIconStyle.CLASSIC,
    val accentColorHex: Long = 0xFF00E676L,
    val showPercentage: Boolean = true,
    val showChargingBolt: Boolean = true,
    val showNotificationIndicator: Boolean = false
)

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val activeMode: BatteryModeType = BatteryModeType.NORMAL,
    val backgroundMonitoringEnabled: Boolean = true,
    val heatAlertThresholdC: Float = 42.0f,
    val heatAlertsEnabled: Boolean = true,
    val drainAlarmEnabled: Boolean = true,
    val drainThresholdPerHour: Float = 12.0f,
    val chargingReminderEnabled: Boolean = true,
    val chargingReminderPercent: Int = 80,
    val lowBatteryAlertPercent: Int = 20,
    val recordRetentionDays: Int = 14,
    val animationConfig: ChargingAnimationConfig = ChargingAnimationConfig(),
    val iconStudioConfig: IconStudioConfig = IconStudioConfig()
)

data class ModeProfileConfig(
    val type: BatteryModeType,
    val targetBrightnessNote: String,
    val screenTimeoutNote: String,
    val alertTempC: Float,
    val autoNotifyOnHighDrain: Boolean,
    val customNote: String
)
