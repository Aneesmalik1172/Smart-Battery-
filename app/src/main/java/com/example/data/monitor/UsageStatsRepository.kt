package com.example.data.monitor

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import com.example.data.model.AppUsageEntry
import java.util.concurrent.TimeUnit

class UsageStatsRepository(private val context: Context) {

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun getRecentAppUsage(hoursBack: Long = 24L): List<AppUsageEntry> {
        if (!hasUsageStatsPermission()) return emptyList()
        val usageManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyList()
        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.HOURS.toMillis(hoursBack)

        val rawStats = runCatching {
            usageManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                startTime,
                endTime
            )
        }.getOrNull().orEmpty()

        val pm = context.packageManager
        val aggregated = mutableMapOf<String, Pair<Long, Long>>()
        for (stat in rawStats) {
            val fg = stat.totalTimeInForeground
            if (fg <= 0L) continue
            val existing = aggregated[stat.packageName]
            val totalFg = (existing?.first ?: 0L) + fg
            val lastUsed = maxOf(existing?.second ?: 0L, stat.lastTimeUsed)
            aggregated[stat.packageName] = totalFg to lastUsed
        }

        return aggregated.entries
            .map { (pkg, pair) ->
                val appName = resolveAppLabel(pm, pkg)
                val minutes = TimeUnit.MILLISECONDS.toMinutes(pair.first)
                val hint = when {
                    minutes >= 120 -> "Heavy screen-on usage"
                    minutes >= 45 -> "Moderate foreground time"
                    minutes >= 15 -> "Light foreground usage"
                    else -> "Brief activity"
                }
                AppUsageEntry(
                    packageName = pkg,
                    appName = appName,
                    totalTimeForegroundMs = pair.first,
                    lastTimeUsedMs = pair.second,
                    launchHint = hint
                )
            }
            .sortedByDescending { it.totalTimeForegroundMs }
            .take(30)
    }

    private fun resolveAppLabel(pm: PackageManager, packageName: String): String {
        return runCatching {
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        }.getOrDefault(packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() })
    }
}
