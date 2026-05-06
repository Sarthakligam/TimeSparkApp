package com.example.balance

import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import java.util.Calendar
import java.util.concurrent.TimeUnit

class AppLimitService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable
    private val checkInterval: Long = 2000 // Check every 2 seconds
    private lateinit var appLimitsPrefs: SharedPreferences
    private lateinit var focusModePrefs: SharedPreferences
    private lateinit var usageStatsManager: UsageStatsManager

    override fun onCreate() {
        super.onCreate()
        appLimitsPrefs = getSharedPreferences("AppLimits", Context.MODE_PRIVATE)
        focusModePrefs = getSharedPreferences("FocusMode", Context.MODE_PRIVATE)
        usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("AppLimitService", "Service started")
        Toast.makeText(this, "Balance monitoring started", Toast.LENGTH_SHORT).show()

        runnable = Runnable {
            checkForExceededLimits()
            handler.postDelayed(runnable, checkInterval)
        }
        handler.post(runnable)

        return START_STICKY
    }

    private fun checkForExceededLimits() {
        if (!Settings.canDrawOverlays(this)) {
            return
        }

        val foregroundApp = getForegroundApp() ?: return

        // --- Focus Mode Check ---
        val blockedApps = focusModePrefs.getStringSet("blocked_apps", null)
        if (blockedApps != null && foregroundApp in blockedApps) {
            launchBlockingActivity()
            return // If in focus mode, no need to check time limits
        }


        // --- App Time Limit Check ---
        val limit = appLimitsPrefs.getLong(foregroundApp, 0L)
        if (limit > 0) { // Check only if a limit is set
            val usageTime = getAppUsageTimeToday(foregroundApp)
            Log.d("AppLimitService", "Checking $foregroundApp | Usage Today: $usageTime ms | Limit: $limit ms")

            if (usageTime > limit) {
                launchBlockingActivity()
            }
        }
    }

    private fun launchBlockingActivity() {
        val intent = Intent(this, BlockingActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun getForegroundApp(): String? {
        var currentApp: String? = null
        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.MINUTES.toMillis(1)

        val usageStatsList = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )

        if (usageStatsList != null) {
            val sortedList = usageStatsList.sortedByDescending { it.lastTimeUsed }
            if (sortedList.isNotEmpty()) {
                currentApp = sortedList[0].packageName
            }
        }
        return currentApp
    }

    private fun getAppUsageTimeToday(packageName: String): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startTime = cal.timeInMillis
        val endTime = System.currentTimeMillis()

        val usageStatsList = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )

        for (usageStats in usageStatsList) {
            if (usageStats.packageName == packageName) {
                return usageStats.totalTimeInForeground
            }
        }
        return 0L
    }


    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
        Log.d("AppLimitService", "Service destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}

