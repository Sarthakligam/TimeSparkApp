package com.example.balance

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.TimeUnit

class AppLimitAdapter(private val appList: List<AppLimitInfo>) :
    RecyclerView.Adapter<AppLimitAdapter.AppLimitViewHolder>() {

    interface OnSetLimitClickListener {
        fun onSetLimitClicked(appLimitInfo: AppLimitInfo)
    }

    var listener: OnSetLimitClickListener? = null

    class AppLimitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val appIcon: ImageView = itemView.findViewById(R.id.appIcon)
        val appName: TextView = itemView.findViewById(R.id.appName)
        val usageTime: TextView = itemView.findViewById(R.id.usageTime)
        val limitText: TextView = itemView.findViewById(R.id.limitText)
        val setLimitButton: Button = itemView.findViewById(R.id.setLimitButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppLimitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app_limit, parent, false)
        return AppLimitViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppLimitViewHolder, position: Int) {
        val currentApp = appList[position]
        holder.appIcon.setImageDrawable(currentApp.icon)
        holder.appName.text = currentApp.name
        holder.usageTime.text = "Used for: ${currentApp.usageTime}"

        if (currentApp.limitTime > 0) {
            val hours = TimeUnit.MILLISECONDS.toHours(currentApp.limitTime)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(currentApp.limitTime) % 60
            holder.limitText.text = "Limit: ${hours}h ${minutes}m"
        } else {
            holder.limitText.text = "No limit set"
        }

        holder.setLimitButton.setOnClickListener {
            listener?.onSetLimitClicked(currentApp)
        }
    }

    override fun getItemCount() = appList.size
}

