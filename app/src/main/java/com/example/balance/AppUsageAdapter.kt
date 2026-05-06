package com.example.balance

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AppUsageAdapter(private val appList: List<AppUsageInfo>) :
    RecyclerView.Adapter<AppUsageAdapter.AppViewHolder>() {

    // This class holds the views for a single item in our list
    // It's like a cache for the views that make up a row
    class AppViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val appIcon: ImageView = itemView.findViewById(R.id.appIcon)
        val appName: TextView = itemView.findViewById(R.id.appName)
        val usageTime: TextView = itemView.findViewById(R.id.usageTime)
        val usageProgressBar: ProgressBar = itemView.findViewById(R.id.usageProgressBar)
    }

    // This function is called when RecyclerView needs a new ViewHolder
    // It inflates our item_app_usage layout
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app_usage, parent, false)
        return AppViewHolder(view)
    }

    // This function returns the total number of items in our list
    override fun getItemCount(): Int {
        return appList.size
    }

    // This function is called to display the data at a specific position
    // It binds the app data to the views in the ViewHolder
    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val currentApp = appList[position]

        holder.appIcon.setImageDrawable(currentApp.icon) // Use setImageDrawable for Drawable
        holder.appName.text = currentApp.name
        holder.usageTime.text = currentApp.usageTime
        holder.usageProgressBar.progress = currentApp.progressPercentage
    }
}

