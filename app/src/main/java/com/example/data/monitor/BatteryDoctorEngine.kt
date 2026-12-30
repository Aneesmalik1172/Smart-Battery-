package com.example.data.monitor

import com.example.data.local.BatterySampleEntity
import com.example.data.model.BatteryHealthStatus
import com.example.data.model.BatterySnapshot
import com.example.data.model.DiagnosticClassification
import com.example.data.model.DiagnosticFinding
import com.example.data.model.DoctorReport

/**
 * Fully offline, deterministic local rules-based Battery Health Doctor.
 * Never fabricates battery health percentages or claims to repair physical wear.
 */
object BatteryDoctorEngine {

    fun analyze(
        snapshot: BatterySnapshot,
        recentSamples: List<BatterySampleEntity>,
        heatThresholdC: Float
    ): DoctorReport {
        val findings = mutableListOf<DiagnosticFinding>()
        val unavailable = mutableListOf<String>()
        var penalty = 0
        var hasCriticalHeat = false
        var hasDegradationSignal = false

        // 1. OS Health Status Check
        when (snapshot.healthStatus) {
            BatteryHealthStatus.GOOD -> {
                findings.add(
                    DiagnosticFinding(
                        id = "health_good",
                        title = "System Health Flag: Good",
                        detail = "Android BatteryManager reports no hardware fault flags.",
                        recommendation = "Continue avoiding prolonged heat exposure above ${heatThresholdC.toInt()}°C.",
                        severity = DiagnosticClassification.NORMAL
                    )
                )
            }
            BatteryHealthStatus.OVERHEAT -> {
                hasCriticalHeat = true
                penalty += 35
                findings.add(
                    DiagnosticFinding(
                        id = "health_overheat",
                        title = "Battery Overheat Flag Detected",
                        detail = "System health reports OVERHEAT at ${"%.1f".format(snapshot.temperatureC)}°C.",
                        recommendation = "Pause charging or heavy gaming and move the device to a cooler, shaded surface.",
                        severity = DiagnosticClassification.HIGH_TEMPERATURE
                    )
                )
            }
            BatteryHealthStatus.DEAD,
            BatteryHealthStatus.UNSPECIFIED_FAILURE,
            BatteryHealthStatus.OVER_VOLTAGE -> {
                hasDegradationSignal = true
                penalty += 40
                findings.add(
                    DiagnosticFinding(
                        id = "health_fault",
                        title = "Hardware Fault Indicator: ${snapshot.healthStatus.name}",
                        detail = "The device reported an abnormal battery health state.",
                        recommendation = "Stop using damaged chargers/cables and have the battery inspected by a certified service center.",
                        severity = DiagnosticClassification.POSSIBLE_DEGRADATION
                    )
                )
            }
            BatteryHealthStatus.COLD -> {
                penalty += 15
                findings.add(
                    DiagnosticFinding(
                        id = "health_cold",
                        title = "Low Battery Temperature",
                        detail = "Battery is cold (${"%.1f".format(snapshot.temperatureC)}°C), which temporarily reduces capacity.",
                        recommendation = "Allow the phone to warm gently to room temperature before fast charging.",
                        severity = DiagnosticClassification.NEEDS_ATTENTION
                    )
                )
            }
            BatteryHealthStatus.UNKNOWN -> {
                unavailable.add("Android battery health flag")
            }
        }

        // 2. Temperature Check
        if (snapshot.temperatureC > 0f) {
            when {
                snapshot.temperatureC >= heatThresholdC + 3f -> {
                    hasCriticalHeat = true
                    penalty += 30
                    findings.add(
                        DiagnosticFinding(
                            id = "temp_high",
                            title = "High Battery Temperature (${"%.1f".format(snapshot.temperatureC)}°C)",
                            detail = "Current reading exceeds your safe alert limit (${heatThresholdC.toInt()}°C).",
                            recommendation = "Remove thick cases during charging, close demanding games, and lower screen brightness.",
                            severity = DiagnosticClassification.HIGH_TEMPERATURE
                        )
                    )
                }
                snapshot.temperatureC >= heatThresholdC -> {
                    penalty += 15
                    findings.add(
                        DiagnosticFinding(
                            id = "temp_warm",
                            title = "Elevated Temperature (${"%.1f".format(snapshot.temperatureC)}°C)",
                            detail = "Battery is warming toward the upper comfort range.",
                            recommendation = "Avoid using the phone on soft surfaces like beds or pillows while plugged in.",
                            severity = DiagnosticClassification.NEEDS_ATTENTION
                        )
                    )
                }
                else -> {
                    findings.add(
                        DiagnosticFinding(
                            id = "temp_normal",
                            title = "Temperature Normal (${"%.1f".format(snapshot.temperatureC)}°C)",
                            detail = "Within typical lithium-ion operating bounds.",
                            recommendation = "Ideal thermal condition for charging and daily use.",
                            severity = DiagnosticClassification.NORMAL
                        )
                    )
                }
            }
        } else {
            unavailable.add("Temperature sensor reading")
        }

        // 3. Voltage Check
        if (snapshot.voltageMv > 0) {
            when {
                snapshot.voltageMv >= 4550 -> {
                    penalty += 20
                    findings.add(
                        DiagnosticFinding(
                            id = "volt_high",
                            title = "High Cell Voltage (${snapshot.voltageMv} mV)",
                            detail = "Reading is higher than typical single-cell Li-ion nominal ceiling.",
                            recommendation = "Monitor closely and verify charger compatibility.",
                            severity = DiagnosticClassification.NEEDS_ATTENTION
                        )
                    )
                }
                snapshot.voltageMv < 3400 && snapshot.levelPercent > 15 -> {
                    hasDegradationSignal = true
                    penalty += 25
                    findings.add(
                        DiagnosticFinding(
                            id = "volt_sag",
                            title = "Unusual Voltage Sag (${snapshot.voltageMv} mV)",
                            detail = "Voltage appears low relative to ${snapshot.levelPercent}% charge.",
                            recommendation = "Cell wear can cause voltage drops under load. Track over multiple cycles.",
                            severity = DiagnosticClassification.POSSIBLE_DEGRADATION
                        )
                    )
                }
                else -> {
                    findings.add(
                        DiagnosticFinding(
                            id = "volt_ok",
                            title = "Voltage Stable (${snapshot.voltageMv} mV)",
                            detail = "Consistent with current charge level (${snapshot.levelPercent}%).",
                            recommendation = "No voltage anomalies detected.",
                            severity = DiagnosticClassification.NORMAL
                        )
                    )
                }
            }
        } else {
            unavailable.add("Battery voltage reading")
        }

        // 4. Cycle Count Check (Android 14+ when manufacturer exposes it)
        if (snapshot.cycleCount != null) {
            when {
                snapshot.cycleCount >= 800 -> {
                    hasDegradationSignal = true
                    penalty += 25
                    findings.add(
                        DiagnosticFinding(
                            id = "cycles_high",
                            title = "High Cycle Count (${snapshot.cycleCount} cycles)",
                            detail = "Most smartphone Li-ion cells retain ~80% original capacity around 500–800 cycles.",
                            recommendation = "If screen-on time has noticeably dropped, consider battery servicing.",
                            severity = DiagnosticClassification.POSSIBLE_DEGRADATION
                        )
                    )
                }
                snapshot.cycleCount >= 500 -> {
                    penalty += 10
                    findings.add(
                        DiagnosticFinding(
                            id = "cycles_mid",
                            title = "Moderate Cycle Count (${snapshot.cycleCount} cycles)",
                            detail = "Normal mid-life aging expected on smartphone batteries.",
                            recommendation = "Use 20–80% charging reminders to slow future chemical wear.",
                            severity = DiagnosticClassification.NEEDS_ATTENTION
                        )
                    )
                }
                else -> {
                    findings.add(
                        DiagnosticFinding(
                            id = "cycles_low",
                            title = "Low Cycle Count (${snapshot.cycleCount} cycles)",
                            detail = "Battery has relatively low cumulative charge wear.",
                            recommendation = "Keep avoiding deep 0% discharges when convenient.",
                            severity = DiagnosticClassification.NORMAL
                        )
                    )
                }
            }
        } else {
            unavailable.add("Charge cycle count (not exposed by OS/OEM)")
        }

        // 5. Historical Discharge Rate Check
        val dischargingSamples = recentSamples.filter { !it.isCharging }.sortedBy { it.timestampMs }
        if (dischargingSamples.size >= 3) {
            val first = dischargingSamples.first()
            val last = dischargingSamples.last()
            val hours = (last.timestampMs - first.timestampMs) / 3_600_000f
            val drop = first.levelPercent - last.levelPercent
            if (hours >= 0.5f && drop > 0) {
                val dropPerHour = drop / hours
                if (dropPerHour > 18f) {
                    penalty += 20
                    findings.add(
                        DiagnosticFinding(
                            id = "drain_fast",
                            title = "Rapid Discharge Observed (${"%.1f".format(dropPerHour)}%/hr)",
                            detail = "Recent local samples show accelerated battery drain.",
                            recommendation = "Check App Usage Analyzer for heavy foreground apps or disable unused connectivity.",
                            severity = DiagnosticClassification.NEEDS_ATTENTION
                        )
                    )
                }
            }
        } else {
            unavailable.add("Multi-hour drain history (still collecting)")
        }

        if (snapshot.designCapacityMah == null) {
            unavailable.add("Design capacity (mAh)")
        }
        if (snapshot.currentNowMa == null) {
            unavailable.add("Live current sensor (mA)")
        }

        val classification = when {
            snapshot.temperatureC <= 0f && snapshot.voltageMv <= 0 &&
                snapshot.healthStatus == BatteryHealthStatus.UNKNOWN ->
                DiagnosticClassification.INSUFFICIENT_DATA
            hasCriticalHeat -> DiagnosticClassification.HIGH_TEMPERATURE
            hasDegradationSignal -> DiagnosticClassification.POSSIBLE_DEGRADATION
            penalty >= 15 -> DiagnosticClassification.NEEDS_ATTENTION
            else -> DiagnosticClassification.NORMAL
        }

        val score = if (classification == DiagnosticClassification.INSUFFICIENT_DATA) {
            null
        } else {
            (100 - penalty).coerceIn(20, 100)
        }

        val summary = when (classification) {
            DiagnosticClassification.NORMAL ->
                "Observed sensors look healthy. Note: Android does not expose lab-grade cell wear to third-party apps."
            DiagnosticClassification.NEEDS_ATTENTION ->
                "Minor thermal, aging, or discharge items deserve attention. Follow the recommendations below."
            DiagnosticClassification.HIGH_TEMPERATURE ->
                "Battery temperature is above safe operating comfort. Let the device cool before continued heavy use."
            DiagnosticClassification.POSSIBLE_DEGRADATION ->
                "Hardware indicators suggest possible battery wear. Software cannot physically repair cell degradation."
            DiagnosticClassification.INSUFFICIENT_DATA ->
                "This device returned limited diagnostic metrics. Keep Smart Battery running locally to build trends."
        }

        return DoctorReport(
            classification = classification,
            score = score,
            summary = summary,
            findings = findings,
            unavailableMetrics = unavailable
        )
    }
}
