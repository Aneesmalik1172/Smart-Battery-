package com.example.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.SmartBatteryApp
import com.example.charging.ChargingAnimationActivity
import com.example.widget.BatteryStatusWidget
import com.example.workers.BatteryMonitorWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PowerConnectionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val app = context.applicationContext as? SmartBatteryApp ?: return
        val container = app.container

        when (action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                CoroutineScope(Dispatchers.IO).launch {
                    val prefs = container.preferencesRepository.preferencesFlow.first()
                    if (prefs.backgroundMonitoringEnabled) {
                        BatteryMonitorWorker.schedule(context)
                    }
                }
            }

            Intent.ACTION_POWER_CONNECTED -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val prefs = container.preferencesRepository.preferencesFlow.first()
                        val snapshot = container.batteryMonitorEngine.readCurrentSnapshot()
                        container.batteryRepository.recordSample(snapshot, minIntervalMs = 0L)
                        BatteryStatusWidget.updateAllWidgets(context)

                        if (prefs.iconStudioConfig.showNotificationIndicator) {
                            container.notificationHelper.updateIndicatorNotification(
                                snapshot,
                                prefs.iconStudioConfig
                            )
                        }

                        if (prefs.animationConfig.enabled) {
                            val launchIntent = Intent(context, ChargingAnimationActivity::class.java).apply {
                                addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                        Intent.FLAG_ACTIVITY_NO_USER_ACTION
                                )
                                putExtra(ChargingAnimationActivity.EXTRA_PREVIEW_MODE, false)
                            }
                            runCatching { context.startActivity(launchIntent) }
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            Intent.ACTION_POWER_DISCONNECTED -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val snapshot = container.batteryMonitorEngine.readCurrentSnapshot()
                        container.batteryRepository.recordSample(snapshot, minIntervalMs = 0L)
                        BatteryStatusWidget.updateAllWidgets(context)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
