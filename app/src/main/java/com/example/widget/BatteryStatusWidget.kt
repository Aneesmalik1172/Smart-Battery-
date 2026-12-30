package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.SmartBatteryApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class BatteryStatusWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_POWER_CONNECTED ||
            intent.action == Intent.ACTION_POWER_DISCONNECTED
        ) {
            updateAllWidgets(context)
        }
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, BatteryStatusWidget::class.java))
            ids.forEach { updateWidget(context, manager, it) }
        }

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int
        ) {
            val app = context.applicationContext as? SmartBatteryApp ?: return
            val snapshot = app.container.batteryMonitorEngine.readCurrentSnapshot()
            val prefs = runCatching {
                runBlocking { app.container.preferencesRepository.preferencesFlow.first() }
            }.getOrNull()

            val accent = prefs?.iconStudioConfig?.accentColorHex?.toInt()
                ?: Color.parseColor("#00E676")
            val styleName = prefs?.iconStudioConfig?.style?.displayName?.uppercase() ?: "CLASSIC"
            val showPct = prefs?.iconStudioConfig?.showPercentage ?: true

            val views = RemoteViews(context.packageName, R.layout.widget_battery_status)
            views.setTextViewText(
                R.id.widget_level,
                if (showPct) "${snapshot.levelPercent}%" else if (snapshot.isCharging) "CHG" else "BAT"
            )
            views.setTextColor(R.id.widget_level, accent)

            val statusText = when {
                snapshot.isFull -> "Fully Charged"
                snapshot.isFastChargingDetected -> "Fast Charging"
                snapshot.isCharging -> "Charging • ${snapshot.chargingSource.name}"
                else -> "Smart Battery"
            }
            views.setTextViewText(R.id.widget_status, statusText)

            val tempText = if (snapshot.temperatureC > 0f) {
                "${"%.1f".format(snapshot.temperatureC)}°C"
            } else {
                "--°C"
            }
            views.setTextViewText(R.id.widget_temp, tempText)
            views.setTextViewText(R.id.widget_style_badge, styleName)

            val launchIntent = Intent(context, MainActivity::class.java)
            val pi = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pi)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
