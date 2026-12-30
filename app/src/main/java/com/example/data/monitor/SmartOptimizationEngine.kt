package com.example.data.monitor

import com.example.data.model.BatteryModeType
import com.example.data.model.BatterySnapshot
import com.example.data.model.OptimizationAction
import com.example.data.model.OptimizationActionType
import com.example.data.model.UserPreferences

/**
 * Generates honest, Android-supported battery optimization proposals.
 * Never claims that a third-party app can force-stop all background apps.
 */
object SmartOptimizationEngine {

    fun generateRecommendations(
        snapshot: BatterySnapshot,
        prefs: UserPreferences,
        hasUsagePermission: Boolean
    ): List<OptimizationAction> {
        val actions = mutableListOf<OptimizationAction>()

        if (!snapshot.isPowerSaveMode && (snapshot.levelPercent <= 35 || prefs.activeMode != BatteryModeType.NORMAL)) {
            actions.add(
                OptimizationAction(
                    id = "enable_system_saver",
                    title = "Enable Android Battery Saver",
                    description = "System Battery Saver limits background sync and visual effects natively.",
                    category = "Power Mode",
                    isSupportedDirectly = false,
                    actionType = OptimizationActionType.OPEN_POWER_SAVER_SETTINGS
                )
            )
        }

        actions.add(
            OptimizationAction(
                id = "adjust_display_brightness",
                title = "Lower Display Brightness & Timeout",
                description = "Screen backlight is usually the largest single energy consumer. Set 30–60s timeout.",
                category = "Display",
                isSupportedDirectly = false,
                actionType = OptimizationActionType.OPEN_DISPLAY_SETTINGS
            )
        )

        if (prefs.activeMode == BatteryModeType.NORMAL) {
            actions.add(
                OptimizationAction(
                    id = "switch_smart_saver",
                    title = "Activate Smart Saver Profile",
                    description = "Applies Smart Battery local alert thresholds and power-saving guidance.",
                    category = "Profile",
                    isSupportedDirectly = true,
                    actionType = OptimizationActionType.ENABLE_SMART_SAVER_PROFILE
                )
            )
        }

        if (!prefs.heatAlertsEnabled) {
            actions.add(
                OptimizationAction(
                    id = "enable_heat_alerts",
                    title = "Turn On Heat Protection Alerts",
                    description = "Warns locally if battery temperature crosses ${prefs.heatAlertThresholdC.toInt()}°C.",
                    category = "Thermal Safety",
                    isSupportedDirectly = true,
                    actionType = OptimizationActionType.ENABLE_HEAT_ALERTS
                )
            )
        }

        if (!prefs.drainAlarmEnabled) {
            actions.add(
                OptimizationAction(
                    id = "enable_drain_alarm",
                    title = "Enable Unusual Drain Alarm",
                    description = "Monitors periodic samples to flag abnormally steep battery drops.",
                    category = "Monitoring",
                    isSupportedDirectly = true,
                    actionType = OptimizationActionType.ENABLE_DRAIN_ALARM
                )
            )
        }

        actions.add(
            OptimizationAction(
                id = "review_app_restrictions",
                title = "Review Per-App Battery Limits",
                description = "Third-party apps cannot force-stop other apps. Restrict heavy apps via Android settings.",
                category = "Background Apps",
                isSupportedDirectly = false,
                actionType = OptimizationActionType.OPEN_BATTERY_OPTIMIZATION_SETTINGS
            )
        )

        if (!hasUsagePermission) {
            actions.add(
                OptimizationAction(
                    id = "grant_usage_access",
                    title = "Enable Usage Stats Access",
                    description = "Unlocks the local App Usage Analyzer so you can identify high screen-time apps.",
                    category = "Diagnostics",
                    isSupportedDirectly = false,
                    actionType = OptimizationActionType.OPEN_APP_USAGE_ACCESS
                )
            )
        }

        return actions
    }
}
