package com.example.balance

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.CountDownTimer
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.TimeUnit

class FocusFragment : Fragment(), SetFocusTimeDialogFragment.OnFocusTimeSetListener {

    private lateinit var timerTextView: TextView
    private lateinit var startFocusButton: Button
    private lateinit var focusAppsRecyclerView: RecyclerView
    private lateinit var adapter: FocusAppAdapter
    private lateinit var sharedPreferences: SharedPreferences

    private var countDownTimer: CountDownTimer? = null
    private var isFocusSessionActive = false
    private var focusDurationMinutes: Int = 25

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        sharedPreferences = requireActivity().getSharedPreferences("FocusMode", Context.MODE_PRIVATE)
        return inflater.inflate(R.layout.fragment_focus, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        timerTextView = view.findViewById(R.id.timerTextView)
        startFocusButton = view.findViewById(R.id.startFocusButton)
        focusAppsRecyclerView = view.findViewById(R.id.focusAppsRecyclerView)

        setupRecyclerView()
        updateTimerDisplay()

        timerTextView.setOnClickListener {
            if (!isFocusSessionActive) {
                val dialog = SetFocusTimeDialogFragment.newInstance(focusDurationMinutes)
                dialog.listener = this
                dialog.show(parentFragmentManager, "SetFocusTimeDialog")
            }
        }

        startFocusButton.setOnClickListener {
            if (isFocusSessionActive) {
                stopFocusSession()
            } else {
                startFocusSession()
            }
        }
    }

    override fun onFocusTimeSet(minutes: Int) {
        focusDurationMinutes = minutes
        updateTimerDisplay()
    }

    private fun updateTimerDisplay() {
        timerTextView.text = String.format("%02d:00", focusDurationMinutes)
    }

    private fun setupRecyclerView() {
        focusAppsRecyclerView.layoutManager = LinearLayoutManager(context)
        val appList = getInstalledApps()
        adapter = FocusAppAdapter(appList)
        focusAppsRecyclerView.adapter = adapter
    }

    private fun startFocusSession() {
        val selectedApps = adapter.getSelectedApps()
        if (selectedApps.isEmpty()) {
            Toast.makeText(context, "Please select at least one app to block", Toast.LENGTH_SHORT).show()
            return
        }

        with(sharedPreferences.edit()) {
            putStringSet("blocked_apps", selectedApps.toSet())
            apply()
        }

        isFocusSessionActive = true
        startFocusButton.text = "Stop Focus Session"
        focusAppsRecyclerView.visibility = View.GONE

        val focusDurationMillis = TimeUnit.MINUTES.toMillis(focusDurationMinutes.toLong())
        countDownTimer = object : CountDownTimer(focusDurationMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
                timerTextView.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                stopFocusSession()
                Toast.makeText(context, "Focus session complete!", Toast.LENGTH_LONG).show()
            }
        }.start()
    }

    private fun stopFocusSession() {
        countDownTimer?.cancel()
        isFocusSessionActive = false
        updateTimerDisplay()
        startFocusButton.text = "Start Focus Session"
        focusAppsRecyclerView.visibility = View.VISIBLE

        with(sharedPreferences.edit()) {
            remove("blocked_apps")
            apply()
        }
    }

    private fun getInstalledApps(): List<FocusAppInfo> {
        val packageManager = requireActivity().packageManager
        val appList = mutableListOf<FocusAppInfo>()
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val allApps = packageManager.queryIntentActivities(intent, 0)

        for (resolveInfo in allApps) {
            val packageName = resolveInfo.activityInfo.packageName
            if (packageName == requireContext().packageName) {
                continue
            }
            val appName = resolveInfo.loadLabel(packageManager).toString()
            val appIcon = resolveInfo.loadIcon(packageManager)
            appList.add(FocusAppInfo(packageName, appName, appIcon))
        }
        return appList.sortedBy { it.name }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}

