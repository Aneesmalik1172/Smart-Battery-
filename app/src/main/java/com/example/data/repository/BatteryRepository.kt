package com.example.data.repository

import com.example.data.local.AlertEventEntity
import com.example.data.local.BatteryDao
import com.example.data.local.BatterySampleEntity
import com.example.data.local.ChargingSessionEntity
import com.example.data.local.OptimizationLogEntity
import com.example.data.model.BatterySnapshot
import com.example.data.model.DailyReportSummary
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class BatteryRepository(private val dao: BatteryDao) {

    fun observeRecentSamples(limit: Int = 120): Flow<List<BatterySampleEntity>> =
        dao.observeRecentSamples(limit)

    fun observeSamplesSince(sinceMs: Long): Flow<List<BatterySampleEntity>> =
        dao.observeSamplesSince(sinceMs)

    fun observeChargingSessions(limit: Int = 40): Flow<List<ChargingSessionEntity>> =
        dao.observeChargingSessions(limit)

    fun observeOptimizationLogs(limit: Int = 30): Flow<List<OptimizationLogEntity>> =
        dao.observeOptimizationLogs(limit)

    fun observeAlertEvents(limit: Int = 40): Flow<List<AlertEventEntity>> =
        dao.observeAlertEvents(limit)

    suspend fun recordSample(snapshot: BatterySnapshot, minIntervalMs: Long = 60_000L) {
        val latest = dao.getLatestSample()
        val shouldInsert = latest == null ||
            (snapshot.timestampMs - latest.timestampMs) >= minIntervalMs ||
            latest.levelPercent != snapshot.levelPercent ||
            latest.isCharging != snapshot.isCharging ||
            kotlin.math.abs(latest.temperatureC - snapshot.temperatureC) >= 1.0f

        if (shouldInsert) {
            dao.insertSample(
                BatterySampleEntity(
                    timestampMs = snapshot.timestampMs,
                    levelPercent = snapshot.levelPercent,
                    isCharging = snapshot.isCharging,
                    chargingSource = snapshot.chargingSource.name,
                    temperatureC = snapshot.temperatureC,
                    voltageMv = snapshot.voltageMv,
                    currentNowMa = snapshot.currentNowMa,
                    powerWatts = snapshot.powerWatts,
                    healthStatus = snapshot.healthStatus.name
                )
            )
        }

        syncChargingSession(snapshot)
    }

    suspend fun syncChargingSession(snapshot: BatterySnapshot) {
        val openSession = dao.getOpenChargingSession()
        if (snapshot.isCharging) {
            if (openSession == null) {
                dao.insertChargingSession(
                    ChargingSessionEntity(
                        startTimestampMs = snapshot.timestampMs,
                        endTimestampMs = null,
                        startLevel = snapshot.levelPercent,
                        endLevel = snapshot.levelPercent,
                        chargingSource = snapshot.chargingSource.name,
                        peakTemperatureC = snapshot.temperatureC,
                        peakPowerWatts = snapshot.powerWatts,
                        averageCurrentMa = snapshot.currentNowMa,
                        durationMinutes = 0
                    )
                )
            } else {
                val durationMin = TimeUnit.MILLISECONDS.toMinutes(
                    (snapshot.timestampMs - openSession.startTimestampMs).coerceAtLeast(0L)
                )
                val maxWatts = when {
                    openSession.peakPowerWatts == null -> snapshot.powerWatts
                    snapshot.powerWatts == null -> openSession.peakPowerWatts
                    else -> maxOf(openSession.peakPowerWatts, snapshot.powerWatts)
                }
                dao.updateChargingSession(
                    openSession.copy(
                        endLevel = snapshot.levelPercent,
                        peakTemperatureC = maxOf(openSession.peakTemperatureC, snapshot.temperatureC),
                        peakPowerWatts = maxWatts,
                        averageCurrentMa = snapshot.currentNowMa ?: openSession.averageCurrentMa,
                        durationMinutes = durationMin
                    )
                )
            }
        } else if (openSession != null) {
            val durationMin = TimeUnit.MILLISECONDS.toMinutes(
                (snapshot.timestampMs - openSession.startTimestampMs).coerceAtLeast(0L)
            )
            dao.updateChargingSession(
                openSession.copy(
                    endTimestampMs = snapshot.timestampMs,
                    endLevel = snapshot.levelPercent,
                    peakTemperatureC = maxOf(openSession.peakTemperatureC, snapshot.temperatureC),
                    durationMinutes = durationMin
                )
            )
        }
    }

    suspend fun logOptimization(
        beforeLevel: Int,
        beforeTempC: Float,
        modeApplied: String,
        actionsSummary: String,
        recommendationsCount: Int
    ) {
        dao.insertOptimizationLog(
            OptimizationLogEntity(
                timestampMs = System.currentTimeMillis(),
                beforeLevel = beforeLevel,
                beforeTempC = beforeTempC,
                modeApplied = modeApplied,
                actionsSummary = actionsSummary,
                recommendationsCount = recommendationsCount
            )
        )
    }

    suspend fun logAlert(
        type: String,
        title: String,
        message: String,
        levelPercent: Int,
        temperatureC: Float
    ) {
        dao.insertAlertEvent(
            AlertEventEntity(
                timestampMs = System.currentTimeMillis(),
                type = type,
                title = title,
                message = message,
                levelPercent = levelPercent,
                temperatureC = temperatureC
            )
        )
    }

    suspend fun buildReportSummary(daysBack: Int): DailyReportSummary {
        val sinceMs = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(daysBack.toLong())
        val samples = dao.getSamplesSince(sinceMs)
        val sessions = dao.getChargingSessionsSince(sinceMs)
        val optimizations = dao.getOptimizationLogsSince(sinceMs)

        val label = if (daysBack == 1) "Last 24 Hours" else "Last $daysBack Days"
        if (samples.isEmpty()) {
            return DailyReportSummary(
                dateLabel = label,
                sampleCount = 0,
                minLevel = 0,
                maxLevel = 0,
                avgTempC = 0f,
                maxTempC = 0f,
                chargingSessionsCount = sessions.size,
                totalChargingMinutes = sessions.sumOf { it.durationMinutes },
                optimizationsCount = optimizations.size,
                avgDropPerHour = null
            )
        }

        val validTemps = samples.map { it.temperatureC }.filter { it > 0f }
        val avgTemp = if (validTemps.isNotEmpty()) validTemps.average().toFloat() else 0f
        val maxTemp = validTemps.maxOrNull() ?: 0f

        // Compute average discharging drop rate per hour from consecutive non-charging pairs
        var totalDrop = 0f
        var totalHours = 0f
        for (i in 1 until samples.size) {
            val prev = samples[i - 1]
            val curr = samples[i]
            if (!prev.isCharging && !curr.isCharging && curr.levelPercent <= prev.levelPercent) {
                val dtHours = (curr.timestampMs - prev.timestampMs) / 3_600_000f
                if (dtHours in 0.05f..12f) {
                    totalDrop += (prev.levelPercent - curr.levelPercent)
                    totalHours += dtHours
                }
            }
        }
        val avgDropPerHour = if (totalHours >= 0.25f) totalDrop / totalHours else null

        return DailyReportSummary(
            dateLabel = label,
            sampleCount = samples.size,
            minLevel = samples.minOf { it.levelPercent },
            maxLevel = samples.maxOf { it.levelPercent },
            avgTempC = avgTemp,
            maxTempC = maxTemp,
            chargingSessionsCount = sessions.size,
            totalChargingMinutes = sessions.sumOf { it.durationMinutes },
            optimizationsCount = optimizations.size,
            avgDropPerHour = avgDropPerHour
        )
    }

    suspend fun exportReportCsv(daysBack: Int): String {
        val sinceMs = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(daysBack.toLong())
        val samples = dao.getSamplesSince(sinceMs)
        val sessions = dao.getChargingSessionsSince(sinceMs)
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

        return buildString {
            appendLine("# Smart Battery Offline Report (Last $daysBack days)")
            appendLine("timestamp,level_percent,is_charging,source,temperature_c,voltage_mv,current_ma,power_w,health")
            samples.forEach { s ->
                appendLine(
                    listOf(
                        fmt.format(Date(s.timestampMs)),
                        s.levelPercent,
                        s.isCharging,
                        s.chargingSource,
                        "%.1f".format(Locale.US, s.temperatureC),
                        s.voltageMv,
                        s.currentNowMa?.let { "%.0f".format(Locale.US, it) } ?: "",
                        s.powerWatts?.let { "%.2f".format(Locale.US, it) } ?: "",
                        s.healthStatus
                    ).joinToString(",")
                )
            }
            appendLine()
            appendLine("# Charging Sessions")
            appendLine("start,start_level,end_level,source,peak_temp_c,peak_power_w,duration_min")
            sessions.forEach { c ->
                appendLine(
                    listOf(
                        fmt.format(Date(c.startTimestampMs)),
                        c.startLevel,
                        c.endLevel,
                        c.chargingSource,
                        "%.1f".format(Locale.US, c.peakTemperatureC),
                        c.peakPowerWatts?.let { "%.2f".format(Locale.US, it) } ?: "",
                        c.durationMinutes
                    ).joinToString(",")
                )
            }
        }
    }

    suspend fun pruneOldRecords(retentionDays: Int) {
        val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(retentionDays.toLong())
        dao.deleteSamplesOlderThan(cutoff)
        dao.deleteChargingSessionsOlderThan(cutoff)
        dao.deleteOptimizationLogsOlderThan(cutoff)
        dao.deleteAlertsOlderThan(cutoff)
    }

    suspend fun clearAllHistory() {
        dao.clearSamples()
        dao.clearSessions()
        dao.clearOptimizationLogs()
        dao.clearAlerts()
    }
}
