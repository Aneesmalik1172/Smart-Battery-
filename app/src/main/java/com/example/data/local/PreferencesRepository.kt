package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AnimationStyle
import com.example.data.model.AppLanguage
import com.example.data.model.BatteryIconStyle
import com.example.data.model.BatteryModeType
import com.example.data.model.ChargingAnimationConfig
import com.example.data.model.IconStudioConfig
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smartbattery_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LANGUAGE = stringPreferencesKey("language")
        val ACTIVE_MODE = stringPreferencesKey("active_mode")
        val BG_MONITORING = booleanPreferencesKey("bg_monitoring")
        val HEAT_THRESHOLD = floatPreferencesKey("heat_threshold_c")
        val HEAT_ALERTS = booleanPreferencesKey("heat_alerts")
        val DRAIN_ALARM = booleanPreferencesKey("drain_alarm")
        val DRAIN_THRESHOLD = floatPreferencesKey("drain_threshold_pct_hr")
        val CHARGE_REMINDER = booleanPreferencesKey("charge_reminder")
        val CHARGE_REMINDER_PCT = intPreferencesKey("charge_reminder_pct")
        val LOW_BATTERY_PCT = intPreferencesKey("low_battery_pct")
        val RETENTION_DAYS = intPreferencesKey("retention_days")

        val ANIM_ENABLED = booleanPreferencesKey("anim_enabled")
        val ANIM_STYLE = stringPreferencesKey("anim_style")
        val ANIM_FAVORITE = stringPreferencesKey("anim_favorite_style")
        val ANIM_ACCENT = longPreferencesKey("anim_accent_hex")
        val ANIM_BG = longPreferencesKey("anim_bg_hex")
        val ANIM_SPEED = floatPreferencesKey("anim_speed")
        val ANIM_EFFECTS = floatPreferencesKey("anim_effects_intensity")
        val ANIM_SHOW_PCT = booleanPreferencesKey("anim_show_pct")
        val ANIM_SHOW_WATTS = booleanPreferencesKey("anim_show_watts")
        val ANIM_SHOW_VOLTAGE = booleanPreferencesKey("anim_show_voltage")
        val ANIM_SHOW_CURRENT = booleanPreferencesKey("anim_show_current")
        val ANIM_SHOW_TEMP = booleanPreferencesKey("anim_show_temp")
        val ANIM_SHOW_CLOCK = booleanPreferencesKey("anim_show_clock")
        val ANIM_SHOW_ETA = booleanPreferencesKey("anim_show_eta")
        val ANIM_BRIGHTNESS = floatPreferencesKey("anim_brightness")
        val ANIM_AUTO_DISMISS = booleanPreferencesKey("anim_auto_dismiss")
        val ANIM_KEEP_SCREEN_ON = booleanPreferencesKey("anim_keep_screen_on")

        val ICON_STYLE = stringPreferencesKey("icon_style")
        val ICON_ACCENT = longPreferencesKey("icon_accent_hex")
        val ICON_SHOW_PCT = booleanPreferencesKey("icon_show_pct")
        val ICON_SHOW_BOLT = booleanPreferencesKey("icon_show_bolt")
        val ICON_NOTIFICATION = booleanPreferencesKey("icon_notification_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { p ->
        UserPreferences(
            onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
            language = AppLanguage.fromCode(p[Keys.LANGUAGE] ?: "en"),
            activeMode = BatteryModeType.entries.firstOrNull { it.id == p[Keys.ACTIVE_MODE] }
                ?: BatteryModeType.NORMAL,
            backgroundMonitoringEnabled = p[Keys.BG_MONITORING] ?: true,
            heatAlertThresholdC = p[Keys.HEAT_THRESHOLD] ?: 42.0f,
            heatAlertsEnabled = p[Keys.HEAT_ALERTS] ?: true,
            drainAlarmEnabled = p[Keys.DRAIN_ALARM] ?: true,
            drainThresholdPerHour = p[Keys.DRAIN_THRESHOLD] ?: 12.0f,
            chargingReminderEnabled = p[Keys.CHARGE_REMINDER] ?: true,
            chargingReminderPercent = p[Keys.CHARGE_REMINDER_PCT] ?: 80,
            lowBatteryAlertPercent = p[Keys.LOW_BATTERY_PCT] ?: 20,
            recordRetentionDays = p[Keys.RETENTION_DAYS] ?: 14,
            animationConfig = ChargingAnimationConfig(
                enabled = p[Keys.ANIM_ENABLED] ?: true,
                style = AnimationStyle.fromId(p[Keys.ANIM_STYLE] ?: AnimationStyle.NEON_CIRCLE.id),
                favoriteStyle = AnimationStyle.fromId(p[Keys.ANIM_FAVORITE] ?: AnimationStyle.NEON_CIRCLE.id),
                accentColorHex = p[Keys.ANIM_ACCENT] ?: 0xFF00E676L,
                backgroundColorHex = p[Keys.ANIM_BG] ?: 0xFF000000L,
                speedMultiplier = p[Keys.ANIM_SPEED] ?: 1.0f,
                effectsIntensity = p[Keys.ANIM_EFFECTS] ?: 1.0f,
                showPercentage = p[Keys.ANIM_SHOW_PCT] ?: true,
                showWatts = p[Keys.ANIM_SHOW_WATTS] ?: true,
                showVoltage = p[Keys.ANIM_SHOW_VOLTAGE] ?: true,
                showCurrent = p[Keys.ANIM_SHOW_CURRENT] ?: true,
                showTemperature = p[Keys.ANIM_SHOW_TEMP] ?: true,
                showClock = p[Keys.ANIM_SHOW_CLOCK] ?: true,
                showEstimatedTime = p[Keys.ANIM_SHOW_ETA] ?: true,
                brightnessFraction = p[Keys.ANIM_BRIGHTNESS] ?: 0.75f,
                autoDismissOnDisconnect = p[Keys.ANIM_AUTO_DISMISS] ?: true,
                keepScreenOnWhileAnimating = p[Keys.ANIM_KEEP_SCREEN_ON] ?: true
            ),
            iconStudioConfig = IconStudioConfig(
                style = BatteryIconStyle.fromId(p[Keys.ICON_STYLE] ?: BatteryIconStyle.CLASSIC.id),
                accentColorHex = p[Keys.ICON_ACCENT] ?: 0xFF00E676L,
                showPercentage = p[Keys.ICON_SHOW_PCT] ?: true,
                showChargingBolt = p[Keys.ICON_SHOW_BOLT] ?: true,
                showNotificationIndicator = p[Keys.ICON_NOTIFICATION] ?: false
            )
        )
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setActiveMode(mode: BatteryModeType) {
        context.dataStore.edit { it[Keys.ACTIVE_MODE] = mode.id }
    }

    suspend fun setBackgroundMonitoring(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BG_MONITORING] = enabled }
    }

    suspend fun setHeatAlertSettings(enabled: Boolean, thresholdC: Float) {
        context.dataStore.edit {
            it[Keys.HEAT_ALERTS] = enabled
            it[Keys.HEAT_THRESHOLD] = thresholdC
        }
    }

    suspend fun setDrainAlarmSettings(enabled: Boolean, thresholdPerHour: Float) {
        context.dataStore.edit {
            it[Keys.DRAIN_ALARM] = enabled
            it[Keys.DRAIN_THRESHOLD] = thresholdPerHour
        }
    }

    suspend fun setChargingReminderSettings(enabled: Boolean, targetPercent: Int) {
        context.dataStore.edit {
            it[Keys.CHARGE_REMINDER] = enabled
            it[Keys.CHARGE_REMINDER_PCT] = targetPercent
        }
    }

    suspend fun setLowBatteryAlertPercent(percent: Int) {
        context.dataStore.edit { it[Keys.LOW_BATTERY_PCT] = percent }
    }

    suspend fun setRetentionDays(days: Int) {
        context.dataStore.edit { it[Keys.RETENTION_DAYS] = days }
    }

    suspend fun updateAnimationConfig(config: ChargingAnimationConfig) {
        context.dataStore.edit {
            it[Keys.ANIM_ENABLED] = config.enabled
            it[Keys.ANIM_STYLE] = config.style.id
            it[Keys.ANIM_FAVORITE] = config.favoriteStyle.id
            it[Keys.ANIM_ACCENT] = config.accentColorHex
            it[Keys.ANIM_BG] = config.backgroundColorHex
            it[Keys.ANIM_SPEED] = config.speedMultiplier
            it[Keys.ANIM_EFFECTS] = config.effectsIntensity
            it[Keys.ANIM_SHOW_PCT] = config.showPercentage
            it[Keys.ANIM_SHOW_WATTS] = config.showWatts
            it[Keys.ANIM_SHOW_VOLTAGE] = config.showVoltage
            it[Keys.ANIM_SHOW_CURRENT] = config.showCurrent
            it[Keys.ANIM_SHOW_TEMP] = config.showTemperature
            it[Keys.ANIM_SHOW_CLOCK] = config.showClock
            it[Keys.ANIM_SHOW_ETA] = config.showEstimatedTime
            it[Keys.ANIM_BRIGHTNESS] = config.brightnessFraction
            it[Keys.ANIM_AUTO_DISMISS] = config.autoDismissOnDisconnect
            it[Keys.ANIM_KEEP_SCREEN_ON] = config.keepScreenOnWhileAnimating
        }
    }

    suspend fun updateIconStudioConfig(config: IconStudioConfig) {
        context.dataStore.edit {
            it[Keys.ICON_STYLE] = config.style.id
            it[Keys.ICON_ACCENT] = config.accentColorHex
            it[Keys.ICON_SHOW_PCT] = config.showPercentage
            it[Keys.ICON_SHOW_BOLT] = config.showChargingBolt
            it[Keys.ICON_NOTIFICATION] = config.showNotificationIndicator
        }
    }
}
