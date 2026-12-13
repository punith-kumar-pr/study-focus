package com.example.studyfocus.platform.launcher

import android.content.Intent

interface LauncherManager {
    fun isDefaultLauncher(): Boolean
    fun createRequestDefaultLauncherIntent(): Intent
    fun launchApp(packageName: String): Boolean
    fun enableLauncherComponent(enabled: Boolean)
    fun isLauncherComponentEnabled(): Boolean
}
