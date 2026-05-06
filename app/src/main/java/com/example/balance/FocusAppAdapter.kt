package com.example.balance

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FocusAppAdapter(private val appList: List<FocusAppInfo>) :
    RecyclerView.Adapter<FocusAppAdapter.FocusAppViewHolder>() {

    class FocusAppViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val appIcon: ImageView = itemView.findViewById(R.id.appIcon)
        val appName: TextView = itemView.findViewById(R.id.appName)
        val appCheckBox: CheckBox = itemView.findViewById(R.id.appCheckBox)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FocusAppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app_focus, parent, false)
        return FocusAppViewHolder(view)
    }

    override fun onBindViewHolder(holder: FocusAppViewHolder, position: Int) {
        val currentApp = appList[position]
        holder.appIcon.setImageDrawable(currentApp.icon)
        holder.appName.text = currentApp.name
        holder.appCheckBox.isChecked = currentApp.isSelected

        holder.appCheckBox.setOnCheckedChangeListener { _, isChecked ->
            currentApp.isSelected = isChecked
        }
        // Also allow clicking the whole row to toggle the checkbox
        holder.itemView.setOnClickListener {
            holder.appCheckBox.toggle()
        }
    }

    override fun getItemCount() = appList.size

    fun getSelectedApps(): List<String> {
        return appList.filter { it.isSelected }.map { it.packageName }
    }
}
