package com.newme.trackme.service

import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.IBinder
import com.newme.trackme.data.local.dao.ScreenTimeDao
import com.newme.trackme.data.local.entity.ScreenTimeEntity
import com.newme.trackme.notification.NotificationHelper
import com.newme.trackme.util.Constants
import com.newme.trackme.util.DateUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ScreenTimeService : Service() {

    @Inject lateinit var screenTimeDao: ScreenTimeDao
    @Inject lateinit var notificationHelper: NotificationHelper

    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private lateinit var prefs: SharedPreferences
    private lateinit var usageStatsManager: UsageStatsManager

    override fun onCreate() {
        super.onCreate()
        prefs = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        notificationHelper.createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(
            Constants.NOTIF_ID_SCREEN_TIME,
            notificationHelper.buildScreenTimeNotification(0L)
        )

        // clean up old data on every service start
        serviceScope.launch {
            screenTimeDao.deleteOtherThanToday(DateUtils.today())
        }

        startCollecting()
        return START_STICKY
    }

    private fun startCollecting() {
        serviceScope.launch {
            while (true) {
                collectAndSave()
                delay(Constants.SCREEN_TIME_INTERVAL_MS)
            }
        }
    }

    // service/ScreenTimeService.kt
    private suspend fun collectAndSave() {
        val today      = DateUtils.today()
        val startOfDay = DateUtils.startOfDayMillis()
        val endOfDay   = System.currentTimeMillis()

        val usageStats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startOfDay,
            endOfDay
        )

        if (usageStats.isNullOrEmpty()) return

        // system packages to exclude
        val excludedPackages = setOf(
            "android",
            "com.android.systemui",
            "com.android.settings",
            "com.android.launcher",
            "com.android.launcher3",
            "com.google.android.launcher",
            "com.sec.android.app.launcher",    // Samsung
            "com.miui.home",                   // Xiaomi
            "com.huawei.android.launcher",     // Huawei
            "com.oppo.launcher",               // Oppo
            "com.vivo.launcher",               // Vivo
            "com.oneplus.launcher",            // OnePlus
            "com.android.phone",
            "com.android.server.telecom",
            "com.google.android.gms",
            "com.google.android.gsf",
            "com.android.inputmethod.latin",
            "com.google.android.inputmethod.latin"
        )

        val entities = usageStats
            .filter { stats ->
                stats.totalTimeInForeground > 0 &&
                        stats.totalTimeInForeground < 24 * 60 * 60 * 1000L && // sanity check — less than 24hrs
                        stats.packageName != packageName &&                     // exclude TrackMe itself
                        !excludedPackages.contains(stats.packageName) &&
                        !stats.packageName.startsWith("com.android.") &&
                        !stats.packageName.startsWith("android.")
            }
            .map { stats ->
                val appLabel = runCatching {
                    packageManager
                        .getApplicationLabel(
                            packageManager.getApplicationInfo(stats.packageName, 0)
                        ).toString()
                }.getOrDefault(stats.packageName)

                ScreenTimeEntity(
                    packageName      = stats.packageName,
                    appLabel         = appLabel,
                    usageDurationMs  = stats.totalTimeInForeground,
                    date             = today,
                    lastTimeUsed     = stats.lastTimeUsed,
                    isSynced         = false
                )
            }

        entities.forEach { entity ->
            screenTimeDao.upsertByPackageAndDate(
                packageName     = entity.packageName,
                appLabel        = entity.appLabel,
                usageDurationMs = entity.usageDurationMs,
                date            = entity.date,
                lastTimeUsed    = entity.lastTimeUsed,
                isSynced        = entity.isSynced
            )
        }

        val totalDuration = entities.sumOf { it.usageDurationMs }
        updateForegroundNotification(totalDuration)
        checkScreenTimeAlert(totalDuration)
    }

    private fun updateForegroundNotification(totalDurationMs: Long) {
        val notification = notificationHelper.buildScreenTimeNotification(totalDurationMs)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE)
                as android.app.NotificationManager
        manager.notify(Constants.NOTIF_ID_SCREEN_TIME, notification)
    }

    private fun checkScreenTimeAlert(totalDurationMs: Long) {
        val today       = DateUtils.today()
        val alertSentOn = prefs.getString(Constants.PREF_SCREEN_ALERT_SENT, "")

        // only send once per day
        if (alertSentOn == today) return

        if (totalDurationMs >= Constants.SCREEN_TIME_LIMIT_MS) {
            notificationHelper.sendScreenTimeLimitAlert(totalDurationMs)
            prefs.edit()
                .putString(Constants.PREF_SCREEN_ALERT_SENT, today)
                .apply()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.launch { }.cancel()
    }
}