package com.example.balance

import android.graphics.drawable.Drawable

data class AppLimitInfo(
    val packageName: String,
    val name: String,
    val usageTime: String,
    var limitTime: Long, // Time in milliseconds, 0 if not set
    val icon: Drawable
)
