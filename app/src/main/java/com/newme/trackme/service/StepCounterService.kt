package com.newme.trackme.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import com.newme.trackme.data.local.dao.StepsDao
import com.newme.trackme.data.local.entity.StepsEntity
import com.newme.trackme.notification.NotificationHelper
import com.newme.trackme.util.Constants
import com.newme.trackme.util.DateUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class StepCounterService : Service(), SensorEventListener {

    @Inject lateinit var stepsDao: StepsDao
    @Inject lateinit var notificationHelper: NotificationHelper

    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private lateinit var sensorManager: SensorManager
    private lateinit var prefs: SharedPreferences

    private var stepSensor: Sensor? = null
    private var totalStepsFromSensor = 0         // raw cumulative steps from sensor
    private var stepsAtMidnight      = 0         // baseline reset at midnight
    private var currentDaySteps      = 0         // steps today
    private var goalAlertSentToday   = false

    override fun onCreate() {
        super.onCreate()
        prefs         = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor    = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        notificationHelper.createNotificationChannels()
        checkMidnightReset()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(
            Constants.NOTIF_ID_STEPS,
            notificationHelper.buildStepsNotification(0)
        )

        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        return START_STICKY
    }

    // ─── Sensor Callback ──────────────────────────────────────────────────────

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (event.sensor.type != Sensor.TYPE_STEP_COUNTER) return

        totalStepsFromSensor = event.values[0].toInt()

        // if first time running — set baseline to current sensor value
        // so we start counting from 0 today
        if (!prefs.contains("steps_at_midnight")) {
            prefs.edit()
                .putInt("steps_at_midnight", totalStepsFromSensor)
                .putString(Constants.PREF_LAST_STEP_DATE, DateUtils.today())
                .apply()
            stepsAtMidnight = totalStepsFromSensor
        }

        checkMidnightReset()
        currentDaySteps = (totalStepsFromSensor - stepsAtMidnight).coerceAtLeast(0)

        serviceScope.launch { saveSteps(currentDaySteps) }
        updateForegroundNotification(currentDaySteps)
        checkStepGoalAlert(currentDaySteps)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    // ─── Midnight Reset ───────────────────────────────────────────────────────
    private fun checkMidnightReset() {
        val today    = DateUtils.today()
        val lastDate = prefs.getString(Constants.PREF_LAST_STEP_DATE, null)

        when {
            // first time ever running — set baseline to current sensor value
            lastDate == null -> {
                stepsAtMidnight = totalStepsFromSensor
                currentDaySteps = 0
                prefs.edit()
                    .putString(Constants.PREF_LAST_STEP_DATE, today)
                    .putInt("steps_at_midnight", totalStepsFromSensor)
                    .apply()
            }

            // new day — reset baseline
            lastDate != today -> {
                stepsAtMidnight    = totalStepsFromSensor
                currentDaySteps    = 0
                goalAlertSentToday = false
                prefs.edit()
                    .putString(Constants.PREF_LAST_STEP_DATE, today)
                    .putInt("steps_at_midnight", totalStepsFromSensor)
                    .apply()
            }

            // same day — restore saved baseline
            else -> {
                stepsAtMidnight = prefs.getInt("steps_at_midnight", totalStepsFromSensor)
            }
        }
    }

    // ─── Room Save ────────────────────────────────────────────────────────────

    private suspend fun saveSteps(steps: Int) {
        val entity = StepsEntity(
            date      = DateUtils.today(),
            stepCount = steps,
            isSynced  = false
        )
        stepsDao.upsert(entity)
    }

    // ─── Notifications ────────────────────────────────────────────────────────

    private fun updateForegroundNotification(steps: Int) {
        val notification = notificationHelper.buildStepsNotification(steps)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE)
                as android.app.NotificationManager
        manager.notify(Constants.NOTIF_ID_STEPS, notification)
    }

    private fun checkStepGoalAlert(steps: Int) {
        val today        = DateUtils.today()
        val alertSentOn  = prefs.getString(Constants.PREF_STEPS_ALERT_SENT, "")

        // only send once per day
        if (alertSentOn == today) return

        if (steps >= Constants.STEP_GOAL) {
            notificationHelper.sendStepGoalAlert(steps)
            prefs.edit()
                .putString(Constants.PREF_STEPS_ALERT_SENT, today)
                .apply()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        serviceScope.launch { }.cancel()
    }
}