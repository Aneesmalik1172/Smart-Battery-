package com.example.di

import android.content.Context
import com.example.data.local.PreferencesRepository
import com.example.data.local.SmartBatteryDatabase
import com.example.data.monitor.BatteryMonitorEngine
import com.example.data.monitor.UsageStatsRepository
import com.example.data.repository.BatteryRepository
import com.example.notifications.BatteryNotificationHelper

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: SmartBatteryDatabase = SmartBatteryDatabase.getInstance(appContext)
    val batteryRepository: BatteryRepository = BatteryRepository(database.batteryDao())
    val preferencesRepository: PreferencesRepository = PreferencesRepository(appContext)
    val batteryMonitorEngine: BatteryMonitorEngine = BatteryMonitorEngine(appContext)
    val usageStatsRepository: UsageStatsRepository = UsageStatsRepository(appContext)
    val notificationHelper: BatteryNotificationHelper = BatteryNotificationHelper(appContext)
}
