package com.example.data.monitor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import com.example.data.model.BatteryHealthStatus
import com.example.data.model.BatterySnapshot
import com.example.data.model.ChargingSource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs

class BatteryMonitorEngine(private val context: Context) {

    private val batteryManager: BatteryManager? =
        context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
    private val powerManager: PowerManager? =
        context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    private val cachedDesignCapacityMah: Float? by lazy { readDesignCapacitySafely() }

    fun readCurrentSnapshot(): BatterySnapshot {
        val stickyIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        return parseIntent(stickyIntent)
    }

    fun observeBatteryChanges(): Flow<BatterySnapshot> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_BATTERY_CHANGED ||
                    intent?.action == Intent.ACTION_POWER_CONNECTED ||
                    intent?.action == Intent.ACTION_POWER_DISCONNECTED ||
                    intent?.action == PowerManager.ACTION_POWER_SAVE_MODE_CHANGED
                ) {
                    trySend(readCurrentSnapshot())
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }

        // Emit immediate real reading before waiting for broadcast
        trySend(readCurrentSnapshot())

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }.conflate().distinctUntilChanged { old, new ->
        old.levelPercent == new.levelPercent &&
            old.isCharging == new.isCharging &&
            old.chargingSource == new.chargingSource &&
            abs(old.temperatureC - new.temperatureC) < 0.2f &&
            abs(old.voltageMv - new.voltageMv) < 15 &&
            old.currentNowMa == new.currentNowMa &&
            old.healthStatus == new.healthStatus &&
            old.isPowerSaveMode == new.isPowerSaveMode
    }

    private fun parseIntent(intent: Intent?): BatterySnapshot {
        if (intent == null) {
            return BatterySnapshot(
                manufacturer = Build.MANUFACTURER.orEmpty(),
                model = Build.MODEL.orEmpty(),
                isPowerSaveMode = powerManager?.isPowerSaveMode ?: false,
                isScreenInteractive = powerManager?.isInteractive ?: true
            )
        }

        val rawLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val rawScale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val levelPct = if (rawLevel >= 0 && rawScale > 0) {
            ((rawLevel * 100f) / rawScale).toInt().coerceIn(0, 100)
        } else {
            batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                ?.takeIf { it in 0..100 } ?: 0
        }

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val isFull = status == BatteryManager.BATTERY_STATUS_FULL

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val chargingSource = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> ChargingSource.AC
            BatteryManager.BATTERY_PLUGGED_USB -> ChargingSource.USB
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> ChargingSource.WIRELESS
            else -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                plugged == BatteryManager.BATTERY_PLUGGED_DOCK
            ) {
                ChargingSource.DOCK
            } else if (plugged == 0) {
                ChargingSource.NONE
            } else {
                ChargingSource.UNKNOWN
            }
        }

        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        val temperatureC = if (tempTenths != Int.MIN_VALUE) tempTenths / 10f else 0f

        val rawVoltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
        // Some legacy OEMs report volts instead of millivolts
        val voltageMv = when {
            rawVoltage in 1..15 -> rawVoltage * 1000
            rawVoltage > 0 -> rawVoltage
            else -> 0
        }

        val currentNowRaw = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val currentAvgRaw = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE)

        val currentNowMa = normalizeCurrentToMa(currentNowRaw)
        val currentAvgMa = normalizeCurrentToMa(currentAvgRaw)

        // Power in Watts = (V * A). Only compute when both voltage and current are valid.
        val powerWatts = if (voltageMv > 0 && currentNowMa != null && abs(currentNowMa) > 5f) {
            (voltageMv / 1000f) * (abs(currentNowMa) / 1000f)
        } else {
            null
        }

        val chargeCounterUah = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        val chargeCounterMah = chargeCounterUah
            ?.takeIf { it != Int.MIN_VALUE && it > 0 }
            ?.let { it / 1000f }

        val cycleCount = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            intent.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT, -1).takeIf { it >= 0 }
        } else {
            null
        }

        val healthInt = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
        val healthStatus = when (healthInt) {
            BatteryManager.BATTERY_HEALTH_GOOD -> BatteryHealthStatus.GOOD
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> BatteryHealthStatus.OVERHEAT
            BatteryManager.BATTERY_HEALTH_DEAD -> BatteryHealthStatus.DEAD
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> BatteryHealthStatus.OVER_VOLTAGE
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> BatteryHealthStatus.UNSPECIFIED_FAILURE
            BatteryManager.BATTERY_HEALTH_COLD -> BatteryHealthStatus.COLD
            else -> BatteryHealthStatus.UNKNOWN
        }

        val technology = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)
            ?.takeIf { it.isNotBlank() } ?: "Unknown"

        val estimatedMinutes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && isCharging && !isFull) {
            val ms = batteryManager?.computeChargeTimeRemaining() ?: -1L
            if (ms > 0L) (ms / 60_000L).coerceAtLeast(1L) else null
        } else {
            null
        }

        // Fast charging detection relies strictly on real available readings
        val isFastCharging = isCharging && (
            (powerWatts != null && powerWatts >= 12.0f) ||
                (chargingSource == ChargingSource.AC && currentNowMa != null && abs(currentNowMa) >= 1800f)
            )

        return BatterySnapshot(
            levelPercent = levelPct,
            isCharging = isCharging,
            isFull = isFull,
            chargingSource = chargingSource,
            temperatureC = temperatureC,
            voltageMv = voltageMv,
            currentNowMa = currentNowMa,
            currentAverageMa = currentAvgMa,
            powerWatts = powerWatts,
            chargeCounterMah = chargeCounterMah,
            designCapacityMah = cachedDesignCapacityMah,
            cycleCount = cycleCount,
            healthStatus = healthStatus,
            technology = technology,
            estimatedMinutesRemaining = estimatedMinutes,
            isFastChargingDetected = isFastCharging,
            isPowerSaveMode = powerManager?.isPowerSaveMode ?: false,
            isScreenInteractive = powerManager?.isInteractive ?: true,
            manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() },
            model = Build.MODEL.orEmpty(),
            timestampMs = System.currentTimeMillis()
        )
    }

    /**
     * Normalizes Android BATTERY_PROPERTY_CURRENT_NOW / AVERAGE to milliamps.
     * Per Android spec the value is in microamps (µA), though some OEMs report mA directly.
     */
    private fun normalizeCurrentToMa(rawValue: Int?): Float? {
        if (rawValue == null || rawValue == Int.MIN_VALUE || rawValue == 0) return null
        val absVal = abs(rawValue)
        return if (absVal > 20_000) {
            rawValue / 1000f
        } else {
            // Ambiguous range: most modern devices report >= 20_000 µA under load,
            // while rare devices report mA directly (e.g., 450, 1800).
            if (absVal > 10_000) rawValue / 1000f else rawValue.toFloat()
        }
    }

    /**
     * Attempts to read the device's design battery capacity from PowerProfile without root.
     * Returns null honestly if unavailable on the device/OS.
     */
    private fun readDesignCapacitySafely(): Float? {
        return runCatching {
            val powerProfileClass = Class.forName("com.android.internal.os.PowerProfile")
            val ctor = powerProfileClass.getConstructor(Context::class.java)
            val instance = ctor.newInstance(context)
            val method = powerProfileClass.getMethod("getBatteryCapacity")
            val value = (method.invoke(instance) as? Double)?.toFloat()
            value?.takeIf { it in 500f..15000f }
        }.getOrNull()
    }
}
