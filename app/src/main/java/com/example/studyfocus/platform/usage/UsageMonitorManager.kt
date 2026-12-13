package com.example.studyfocus.platform.usage

import android.content.Intent

interface UsageMonitorManager {
    fun hasUsageAccess(): Boolean
    fun createUsageAccessIntent(): Intent
    fun getForegroundAppPackage(): String?
}
