package com.example.balance

import android.graphics.drawable.Drawable

data class FocusAppInfo(
    val packageName: String,
    val name: String,
    val icon: Drawable,
    var isSelected: Boolean = false
)
