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
import android.util.Log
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

    private var stepSensor: Sensor?          = null
    private var totalStepsFromSensor: Int    = 0
    private var stepsAtMidnight: Int         = 0
    private var currentDaySteps: Int         = 0
    private var goalAlertSentToday: Boolean  = false
    private var baselineInitialized: Boolean = false  // ← single flag, replaces isFirstReading

    override fun onCreate() {
        super.onCreate()
        prefs         = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor    = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        notificationHelper.createNotificationChannels()
        // do NOT touch prefs or baseline here — wait for first sensor reading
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

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (event.sensor.type != Sensor.TYPE_STEP_COUNTER) return

        totalStepsFromSensor = event.values[0].toInt()

        // initialize baseline on very first sensor reading
        if (!baselineInitialized) {
            initializeBaseline()
            baselineInitialized = true
        }

        // check if day changed
        handleDayChange()

        currentDaySteps = (totalStepsFromSensor - stepsAtMidnight).coerceAtLeast(0)

        Log.d("StepCounter", "Raw: $totalStepsFromSensor | Baseline: $stepsAtMidnight | Today: $currentDaySteps")

        serviceScope.launch { saveSteps(currentDaySteps) }
        updateForegroundNotification(currentDaySteps)
        checkStepGoalAlert(currentDaySteps)
    }

    private fun initializeBaseline() {
        val today         = DateUtils.today()
        val savedDate     = prefs.getString(Constants.PREF_LAST_STEP_DATE, null)
        val savedBaseline = prefs.getInt("steps_at_midnight", -1)

        when {
            // fresh install, clear data, OR invalid baseline (0 on first reading is wrong)
            savedDate == null || savedBaseline == -1 || savedBaseline == 0 -> {
                Log.d("StepCounter", "Fresh install — setting baseline to $totalStepsFromSensor")
                stepsAtMidnight = totalStepsFromSensor
                saveBaseline(today, totalStepsFromSensor)
            }

            // same day and valid baseline saved
            savedDate == today && savedBaseline > 0 -> {
                Log.d("StepCounter", "Same day — restoring baseline $savedBaseline")
                stepsAtMidnight = savedBaseline
            }

            // new day since last saved
            savedDate != today -> {
                Log.d("StepCounter", "New day — resetting baseline to $totalStepsFromSensor")
                stepsAtMidnight    = totalStepsFromSensor
                goalAlertSentToday = false
                saveBaseline(today, totalStepsFromSensor)
            }
        }
    }

    private fun handleDayChange() {
        val today     = DateUtils.today()
        val savedDate = prefs.getString(Constants.PREF_LAST_STEP_DATE, today)

        if (savedDate != today) {
            Log.d("StepCounter", "Day changed — resetting baseline")
            stepsAtMidnight    = totalStepsFromSensor
            currentDaySteps    = 0
            goalAlertSentToday = false
            saveBaseline(today, totalStepsFromSensor)
        }
    }

    private fun saveBaseline(date: String, baseline: Int) {
        prefs.edit()
            .putString(Constants.PREF_LAST_STEP_DATE, date)
            .putInt("steps_at_midnight", baseline)
            .apply()
    }

    private suspend fun saveSteps(steps: Int) {
        stepsDao.upsert(
            StepsEntity(
                date      = DateUtils.today(),
                stepCount = steps,
                isSynced  = false
            )
        )
    }

    private fun updateForegroundNotification(steps: Int) {
        val notification = notificationHelper.buildStepsNotification(steps)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE)
                as android.app.NotificationManager
        manager.notify(Constants.NOTIF_ID_STEPS, notification)
    }

    private fun checkStepGoalAlert(steps: Int) {
        val today       = DateUtils.today()
        val alertSentOn = prefs.getString(Constants.PREF_STEPS_ALERT_SENT, "")
        if (alertSentOn == today) return
        if (steps >= Constants.STEP_GOAL) {
            notificationHelper.sendStepGoalAlert(steps)
            prefs.edit()
                .putString(Constants.PREF_STEPS_ALERT_SENT, today)
                .apply()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        serviceScope.launch { }.cancel()
    }
}