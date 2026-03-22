package com.newme.trackme.util

object Constants {

    // Notification channels
    const val CHANNEL_SCREEN_TIME    = "channel_screen_time"
    const val CHANNEL_STEPS          = "channel_steps"
    const val CHANNEL_ALERTS         = "channel_alerts"

    // Notification IDs
    const val NOTIF_ID_SCREEN_TIME   = 1001
    const val NOTIF_ID_STEPS         = 1002
    const val NOTIF_ID_SCREEN_ALERT  = 1003
    const val NOTIF_ID_STEPS_ALERT   = 1004

    // Service intervals
    const val SCREEN_TIME_INTERVAL_MS = 15 * 60 * 1000L   // 15 minutes

    // Thresholds
    const val SCREEN_TIME_LIMIT_MS   = 5 * 60 * 60 * 1000L  // 5 hours
    const val STEP_GOAL              = 10_000

    // WorkManager
    const val SYNC_WORK_NAME         = "trackme_sync_work"
    const val SYNC_INTERVAL_HOURS    = 1L

    // Preferences
    const val PREFS_NAME             = "trackme_prefs"
    const val PREF_SCREEN_ALERT_SENT = "screen_alert_sent"
    const val PREF_STEPS_ALERT_SENT  = "steps_alert_sent"
    const val PREF_LAST_STEP_DATE    = "last_step_date"
}