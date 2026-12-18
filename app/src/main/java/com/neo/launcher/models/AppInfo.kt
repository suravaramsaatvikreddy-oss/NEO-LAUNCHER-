package com.neo.launcher.models

import java.util.Locale

data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String
) {
    val labelLower: String = label.lowercase(Locale.getDefault())
}
