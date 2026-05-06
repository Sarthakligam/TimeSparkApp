package com.example.balance

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.constraintlayout.widget.Group
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.TimeUnit

class LimitsFragment : Fragment(), AppLimitAdapter.OnSetLimitClickListener, SetLimitDialogFragment.OnLimitSetListener {

    private lateinit var appLimitsRecyclerView: RecyclerView
    private lateinit var adapter: AppLimitAdapter
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var permissionGroup: Group
    private lateinit var contentGroup: Group
    private lateinit var grantPermissionButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        sharedPreferences = requireActivity().getSharedPreferences("AppLimits", Context.MODE_PRIVATE)
        return inflater.inflate(R.layout.fragment_limits, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        appLimitsRecyclerView = view.findViewById(R.id.appLimitsRecyclerView)
        permissionGroup = view.findViewById(R.id.permissionGroup)
        contentGroup = view.findViewById(R.id.contentGroup)
        grantPermissionButton = view.findViewById(R.id.grantPermissionButton)

        grantPermissionButton.setOnClickListener {
            // Intent to open the overlay permission settings
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${requireActivity().packageName}"))
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        // Check for permission every time the fragment is shown
        checkOverlayPermission()
    }

    private fun checkOverlayPermission() {
        if (Settings.canDrawOverlays(context)) {
            // Permission is granted, show the app list
            permissionGroup.visibility = View.GONE
            contentGroup.visibility = View.VISIBLE
            setupRecyclerView()
        } else {
            // Permission is not granted, show the permission request message
            permissionGroup.visibility = View.VISIBLE
            contentGroup.visibility = View.GONE
        }
    }

    private fun setupRecyclerView() {
        appLimitsRecyclerView.layoutManager = LinearLayoutManager(context)
        val appList = getInstalledApps()
        adapter = AppLimitAdapter(appList)
        adapter.listener = this
        appLimitsRecyclerView.adapter = adapter
    }

    override fun onSetLimitClicked(appLimitInfo: AppLimitInfo) {
        val dialog = SetLimitDialogFragment.newInstance(appLimitInfo.packageName, appLimitInfo.name)
        dialog.listener = this
        dialog.show(parentFragmentManager, "SetLimitDialog")
    }

    override fun onLimitSet(packageName: String, limitInMillis: Long) {
        with(sharedPreferences.edit()) {
            putLong(packageName, limitInMillis)
            apply()
        }
        Toast.makeText(context, "Limit saved!", Toast.LENGTH_SHORT).show()
        // Refresh the list to show the new limit
        setupRecyclerView()
    }

    private fun getInstalledApps(): List<AppLimitInfo> {
        val packageManager = requireActivity().packageManager
        val usageStatsManager = requireContext().getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.DAYS.toMillis(1)
        val usageStatsMap = usageStatsManager.queryAndAggregateUsageStats(startTime, endTime)

        val appLimitList = mutableListOf<AppLimitInfo>()

        val intent = Intent(Intent.ACTION_MAIN, null)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)
        val allApps = packageManager.queryIntentActivities(intent, 0)

        for (resolveInfo in allApps) {
            val packageName = resolveInfo.activityInfo.packageName
            val appName = resolveInfo.loadLabel(packageManager).toString()
            val appIcon = resolveInfo.loadIcon(packageManager)
            val usageTimeMillis = usageStatsMap[packageName]?.totalTimeInForeground ?: 0
            val usageTimeString = formatUsageTime(usageTimeMillis)
            val limitTime = sharedPreferences.getLong(packageName, 0L)

            appLimitList.add(AppLimitInfo(packageName, appName, usageTimeString, limitTime, appIcon))
        }
        return appLimitList.sortedBy { it.name }
    }

    private fun formatUsageTime(millis: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        return if (hours > 0) {
            "${hours}h ${minutes}m"
        } else if (minutes > 0) {
            "${minutes}m"
        } else {
            "0m"
        }
    }
}

