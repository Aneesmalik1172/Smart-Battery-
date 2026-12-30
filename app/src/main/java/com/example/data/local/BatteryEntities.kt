package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "battery_samples")
data class BatterySampleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val levelPercent: Int,
    val isCharging: Boolean,
    val chargingSource: String,
    val temperatureC: Float,
    val voltageMv: Int,
    val currentNowMa: Float?,
    val powerWatts: Float?,
    val healthStatus: String
)

@Entity(tableName = "charging_sessions")
data class ChargingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTimestampMs: Long,
    val endTimestampMs: Long? = null,
    val startLevel: Int,
    val endLevel: Int,
    val chargingSource: String,
    val peakTemperatureC: Float,
    val peakPowerWatts: Float?,
    val averageCurrentMa: Float?,
    val durationMinutes: Long = 0
)

@Entity(tableName = "optimization_logs")
data class OptimizationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val beforeLevel: Int,
    val beforeTempC: Float,
    val modeApplied: String,
    val actionsSummary: String,
    val recommendationsCount: Int
)

@Entity(tableName = "alert_events")
data class AlertEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val type: String, // "HEAT", "DRAIN", "CHARGE_LIMIT", "LOW_BATTERY"
    val title: String,
    val message: String,
    val levelPercent: Int,
    val temperatureC: Float
)
