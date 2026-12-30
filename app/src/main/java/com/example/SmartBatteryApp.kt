package com.example

import android.app.Application
import com.example.di.AppContainer
import com.example.workers.BatteryMonitorWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SmartBatteryApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        CoroutineScope(Dispatchers.IO).launch {
            val prefs = container.preferencesRepository.preferencesFlow.first()
            if (prefs.backgroundMonitoringEnabled) {
                BatteryMonitorWorker.schedule(this@SmartBatteryApp)
            }
        }
    }
}
