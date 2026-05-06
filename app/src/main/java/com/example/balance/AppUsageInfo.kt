package com.example.balance

import android.graphics.drawable.Drawable

data class AppUsageInfo(
    val name: String,
    val usageTime: String,
    val progressPercentage: Int,
    val icon: Drawable // Changed from Int to Drawable
)

