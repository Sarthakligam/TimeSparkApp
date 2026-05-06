package com.example.balance

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.constraintlayout.widget.Group
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.TimeUnit

class DashboardFragment : Fragment() {

    private lateinit var appsRecyclerView: RecyclerView
    private lateinit var permissionGroup: Group
    private lateinit var contentGroup: Group
    private lateinit var grantPermissionButton: Button
    private lateinit var totalUsageTextView: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        appsRecyclerView = view.findViewById(R.id.appsRecyclerView)
        permissionGroup = view.findViewById(R.id.permissionGroup)
        contentGroup = view.findViewById(R.id.contentGroup)
        grantPermissionButton = view.findViewById(R.id.grantPermissionButton)
        totalUsageTextView = view.findViewById(R.id.totalUsageTextView)


        grantPermissionButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        if (hasUsageStatsPermission()) {
            permissionGroup.visibility = View.GONE
            contentGroup.visibility = View.VISIBLE
            displayAppUsageStats()
        } else {
            permissionGroup.visibility = View.VISIBLE
            contentGroup.visibility = View.GONE
        }
    }

    private fun hasUsageStatsPermission(): Boolean {
        val appOps = requireContext().getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            requireContext().packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun displayAppUsageStats() {
        val usageStatsManager = requireContext().getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val packageManager = requireContext().packageManager

        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.DAYS.toMillis(1) // Last 24 hours

        val usageStatsList = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )

        val appUsageList = mutableListOf<AppUsageInfo>()
        var totalScreenTime: Long = 0

        // Filter out apps with no usage time and system apps
        val filteredList = usageStatsList.filter {
            it.totalTimeInForeground > 0 &&
                    packageManager.getLaunchIntentForPackage(it.packageName) != null
        }

        for (usageStats in filteredList) {
            totalScreenTime += usageStats.totalTimeInForeground
        }

        // Sort by usage time and take top 5
        val sortedList = filteredList.sortedByDescending { it.totalTimeInForeground }.take(5)

        for (usageStats in sortedList) {
            try {
                val appName = packageManager.getApplicationLabel(
                    packageManager.getApplicationInfo(usageStats.packageName, 0)
                ).toString()
                val appIcon = packageManager.getApplicationIcon(usageStats.packageName)
                val usageTime = formatUsageTime(usageStats.totalTimeInForeground)

                // Calculate percentage relative to total usage
                val progress = if (totalScreenTime > 0) {
                    (usageStats.totalTimeInForeground * 100 / totalScreenTime).toInt()
                } else {
                    0
                }

                appUsageList.add(AppUsageInfo(appName, usageTime, progress, appIcon))
            } catch (e: PackageManager.NameNotFoundException) {
                // Ignore apps that might have been uninstalled
            }
        }

        appsRecyclerView.layoutManager = LinearLayoutManager(context)
        appsRecyclerView.adapter = AppUsageAdapter(appUsageList)
        totalUsageTextView.text = formatUsageTime(totalScreenTime)
    }

    private fun formatUsageTime(millis: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        return if (hours > 0) {
            "${hours}h ${minutes}m"
        } else {
            "${minutes}m"
        }
    }
}

