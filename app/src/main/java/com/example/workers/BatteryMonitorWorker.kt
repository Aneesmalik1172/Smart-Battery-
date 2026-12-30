package com.example.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.SmartBatteryApp
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class BatteryMonitorWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? SmartBatteryApp ?: return Result.success()
        val container = app.container
        val prefs = container.preferencesRepository.preferencesFlow.first()

        if (!prefs.backgroundMonitoringEnabled) return Result.success()

        val snapshot = container.batteryMonitorEngine.readCurrentSnapshot()
        container.batteryRepository.recordSample(snapshot, minIntervalMs = 0L)

        // Heat warning check
        if (prefs.heatAlertsEnabled && snapshot.temperatureC >= prefs.heatAlertThresholdC) {
            container.notificationHelper.postHeatWarning(snapshot.temperatureC, prefs.heatAlertThresholdC)
            container.batteryRepository.logAlert(
                type = "HEAT",
                title = "High Temperature",
                message = "${"%.1f".format(snapshot.temperatureC)}°C exceeded ${prefs.heatAlertThresholdC.toInt()}°C limit.",
                levelPercent = snapshot.levelPercent,
                temperatureC = snapshot.temperatureC
            )
        }

        // Charge reminder check
        if (prefs.chargingReminderEnabled && snapshot.isCharging && snapshot.levelPercent >= prefs.chargingReminderPercent) {
            container.notificationHelper.postChargeReminder(snapshot.levelPercent, prefs.chargingReminderPercent)
        }

        // Low battery check
        if (!snapshot.isCharging && snapshot.levelPercent in 1..prefs.lowBatteryAlertPercent) {
            container.notificationHelper.postLowBatteryAlert(snapshot.levelPercent)
        }

        // Drain anomaly check over recent 2 hours
        if (prefs.drainAlarmEnabled && !snapshot.isCharging) {
            val report = container.batteryRepository.buildReportSummary(daysBack = 1)
            val rate = report.avgDropPerHour
            if (rate != null && rate >= prefs.drainThresholdPerHour) {
                container.notificationHelper.postDrainAlarm(rate, snapshot.levelPercent)
                container.batteryRepository.logAlert(
                    type = "DRAIN",
                    title = "Unusual Battery Drain",
                    message = "Observed ${"%.1f".format(rate)}%/hr drain rate.",
                    levelPercent = snapshot.levelPercent,
                    temperatureC = snapshot.temperatureC
                )
            }
        }

        // Optional status notification indicator
        if (prefs.iconStudioConfig.showNotificationIndicator) {
            container.notificationHelper.updateIndicatorNotification(snapshot, prefs.iconStudioConfig)
        }

        // Automatic low-overhead cleanup of old records
        container.batteryRepository.pruneOldRecords(prefs.recordRetentionDays)

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "smartbattery_periodic_monitor"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<BatteryMonitorWorker>(15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
