package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.BatterySnapshot
import com.example.data.model.IconStudioConfig

class BatteryNotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ALERTS = "smartbattery_alerts"
        const val CHANNEL_INDICATOR = "smartbattery_indicator"
        const val CHANNEL_CHARGING = "smartbattery_charging"

        const val ID_HEAT_ALERT = 1001
        const val ID_DRAIN_ALERT = 1002
        const val ID_CHARGE_REMINDER = 1003
        const val ID_LOW_BATTERY = 1004
        const val ID_INDICATOR = 1005
    }

    init {
        ensureChannels()
    }

    fun ensureChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val alerts = NotificationChannel(
                CHANNEL_ALERTS,
                "Battery Safety Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High temperature warnings, unusual drain alarms, and charge reminders."
            }

            val indicator = NotificationChannel(
                CHANNEL_INDICATOR,
                "Battery Indicator",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Optional compact battery status indicator notification."
                setShowBadge(false)
            }

            val charging = NotificationChannel(
                CHANNEL_CHARGING,
                "Charging Events",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Local notifications when charger connects or reaches target."
            }

            nm.createNotificationChannels(listOf(alerts, indicator, charging))
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    private fun mainPendingIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun postHeatWarning(temperatureC: Float, thresholdC: Float) {
        if (!hasNotificationPermission()) return
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_battery)
            .setContentTitle("High Battery Temperature")
            .setContentText("Battery is ${"%.1f".format(temperatureC)}°C (limit ${thresholdC.toInt()}°C). Let the device cool down.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(mainPendingIntent())
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(ID_HEAT_ALERT, notification) }
    }

    fun postDrainAlarm(dropPerHour: Float, currentLevel: Int) {
        if (!hasNotificationPermission()) return
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_battery)
            .setContentTitle("Unusual Battery Drain Detected")
            .setContentText("Draining ~${"%.1f".format(dropPerHour)}%/hr (now $currentLevel%). Tap to inspect usage.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(mainPendingIntent())
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(ID_DRAIN_ALERT, notification) }
    }

    fun postChargeReminder(levelPercent: Int, targetPercent: Int) {
        if (!hasNotificationPermission()) return
        val notification = NotificationCompat.Builder(context, CHANNEL_CHARGING)
            .setSmallIcon(R.drawable.ic_stat_battery)
            .setContentTitle("Charging Target Reached ($levelPercent%)")
            .setContentText("Reached your $targetPercent% reminder threshold. Unplugging early helps reduce long-term wear.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(mainPendingIntent())
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(ID_CHARGE_REMINDER, notification) }
    }

    fun postLowBatteryAlert(levelPercent: Int) {
        if (!hasNotificationPermission()) return
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_stat_battery)
            .setContentTitle("Low Battery ($levelPercent%)")
            .setContentText("Consider switching to Smart Saver or plugging in soon.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(mainPendingIntent())
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(ID_LOW_BATTERY, notification) }
    }

    fun updateIndicatorNotification(snapshot: BatterySnapshot, config: IconStudioConfig) {
        if (!config.showNotificationIndicator) {
            NotificationManagerCompat.from(context).cancel(ID_INDICATOR)
            return
        }
        if (!hasNotificationPermission()) return

        val status = when {
            snapshot.isFull -> "Full"
            snapshot.isFastChargingDetected -> "Fast Charging"
            snapshot.isCharging -> "Charging (${snapshot.chargingSource.name})"
            else -> "Discharging"
        }
        val wattsPart = snapshot.powerWatts?.let { " • ${"%.1f".format(it)}W" }.orEmpty()
        val tempPart = if (snapshot.temperatureC > 0f) " • ${"%.1f".format(snapshot.temperatureC)}°C" else ""
        val title = if (config.showPercentage) {
            "${snapshot.levelPercent}% • $status"
        } else {
            status
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_INDICATOR)
            .setSmallIcon(R.drawable.ic_stat_battery)
            .setContentTitle(title)
            .setContentText("${config.style.displayName} Indicator$wattsPart$tempPart")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(mainPendingIntent())
            .build()

        runCatching { NotificationManagerCompat.from(context).notify(ID_INDICATOR, notification) }
    }

    fun cancelIndicatorNotification() {
        NotificationManagerCompat.from(context).cancel(ID_INDICATOR)
    }
}
