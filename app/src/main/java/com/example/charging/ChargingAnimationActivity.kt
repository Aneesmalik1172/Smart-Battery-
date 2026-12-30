package com.example.charging

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.SmartBatteryApp
import com.example.data.model.UserPreferences
import com.example.ui.animations.ChargingAnimationStage
import com.example.ui.theme.SmartBatteryTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class ChargingAnimationActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PREVIEW_MODE = "extra_preview_mode"
    }

    private var disconnectReceiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }

        val app = application as SmartBatteryApp
        val isPreview = intent.getBooleanExtra(EXTRA_PREVIEW_MODE, false)
        val initialPrefs = runCatching {
            runBlocking { app.container.preferencesRepository.preferencesFlow.first() }
        }.getOrDefault(UserPreferences())

        if (initialPrefs.animationConfig.keepScreenOnWhileAnimating) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        val lp = window.attributes
        lp.screenBrightness = initialPrefs.animationConfig.brightnessFraction.coerceIn(0.15f, 1.0f)
        window.attributes = lp

        if (!isPreview && initialPrefs.animationConfig.autoDismissOnDisconnect) {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    if (intent?.action == Intent.ACTION_POWER_DISCONNECTED) {
                        finish()
                    }
                }
            }
            val filter = IntentFilter(Intent.ACTION_POWER_DISCONNECTED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                registerReceiver(receiver, filter)
            }
            disconnectReceiver = receiver
        }

        setContent {
            SmartBatteryTheme {
                val prefs by app.container.preferencesRepository.preferencesFlow
                    .collectAsState(initial = initialPrefs)
                val snap by app.container.batteryMonitorEngine.observeBatteryChanges()
                    .collectAsState(initial = app.container.batteryMonitorEngine.readCurrentSnapshot())

                ChargingAnimationStage(
                    config = prefs.animationConfig,
                    levelPercent = snap.levelPercent,
                    voltageMv = snap.voltageMv,
                    currentNowMa = snap.currentNowMa,
                    powerWatts = snap.powerWatts,
                    temperatureC = snap.temperatureC,
                    estimatedMinutes = snap.estimatedMinutesRemaining,
                    isCharging = snap.isCharging,
                    isPreview = isPreview,
                    onDismiss = { finish() }
                )
            }
        }
    }

    override fun onDestroy() {
        disconnectReceiver?.let { runCatching { unregisterReceiver(it) } }
        disconnectReceiver = null
        super.onDestroy()
    }
}
