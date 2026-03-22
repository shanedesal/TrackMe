package com.newme.trackme.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.newme.trackme.R
import com.newme.trackme.presentation.main.MainActivity
import com.newme.trackme.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    // ─── Create Channels ──────────────────────────────────────────────────────

    fun createNotificationChannels() {
        val screenTimeChannel = NotificationChannel(
            Constants.CHANNEL_SCREEN_TIME,
            "Screen Time Tracking",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows while screen time is being tracked"
            setShowBadge(false)
        }

        val stepsChannel = NotificationChannel(
            Constants.CHANNEL_STEPS,
            "Step Tracking",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows while steps are being tracked"
            setShowBadge(false)
        }

        val alertsChannel = NotificationChannel(
            Constants.CHANNEL_ALERTS,
            "Alerts",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Screen time and step goal alerts"
            setShowBadge(true)
        }

        notificationManager.createNotificationChannels(
            listOf(screenTimeChannel, stepsChannel, alertsChannel)
        )
    }

    // ─── Foreground Notifications ─────────────────────────────────────────────

    fun buildScreenTimeNotification(totalDurationMs: Long): Notification {
        val hours   = totalDurationMs / 3_600_000
        val minutes = (totalDurationMs % 3_600_000) / 60_000

        return NotificationCompat.Builder(context, Constants.CHANNEL_SCREEN_TIME)
            .setContentTitle("Screen Time")
            .setContentText("Today: ${hours}h ${minutes}m")
            .setSmallIcon(R.drawable.ic_screen_time)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(buildMainActivityIntent())
            .build()
    }

    fun buildStepsNotification(stepCount: Int): Notification {
        return NotificationCompat.Builder(context, Constants.CHANNEL_STEPS)
            .setContentTitle("Step Tracker")
            .setContentText("Today: $stepCount / ${Constants.STEP_GOAL} steps")
            .setSmallIcon(R.drawable.ic_steps)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(buildMainActivityIntent())
            .build()
    }

    // ─── Alert Notifications ──────────────────────────────────────────────────

    fun sendScreenTimeLimitAlert(totalDurationMs: Long) {
        val hours   = totalDurationMs / 3_600_000
        val minutes = (totalDurationMs % 3_600_000) / 60_000

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_ALERTS)
            .setContentTitle("Screen Time Limit Reached")
            .setContentText("You've used your device for ${hours}h ${minutes}m today")
            .setSmallIcon(R.drawable.ic_screen_time)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(buildMainActivityIntent())
            .build()

        notificationManager.notify(Constants.NOTIF_ID_SCREEN_ALERT, notification)
    }

    fun sendStepGoalAlert(stepCount: Int) {
        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_ALERTS)
            .setContentTitle("Step Goal Reached!")
            .setContentText("You've reached $stepCount steps today. Great job!")
            .setSmallIcon(R.drawable.ic_steps)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(buildMainActivityIntent())
            .build()

        notificationManager.notify(Constants.NOTIF_ID_STEPS_ALERT, notification)
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private fun buildMainActivityIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}