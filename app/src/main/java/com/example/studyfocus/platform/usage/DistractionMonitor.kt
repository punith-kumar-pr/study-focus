package com.example.studyfocus.platform.usage

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.telecom.TelecomManager
import com.example.studyfocus.MainActivity
import com.example.studyfocus.core.database.AllowedAppDao
import com.example.studyfocus.core.database.FocusEventDao
import com.example.studyfocus.core.database.FocusEventEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DistractionMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val usageMonitorManager: UsageMonitorManager,
    private val allowedAppDao: AllowedAppDao,
    private val focusEventDao: FocusEventDao
) : DistractionManager {

    private val monitorScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var monitorJob: Job? = null
    private var lastRedirectedPackage: String? = null
    private var lastRedirectTime: Long = 0L

    override fun startMonitoring(sessionId: Long) {
        monitorJob?.cancel()
        if (!usageMonitorManager.hasUsageAccess()) return

        monitorJob = monitorScope.launch {
            while (isActive) {
                delay(2500L)
                val foregroundPkg = usageMonitorManager.getForegroundAppPackage() ?: continue

                if (isExemptPackage(foregroundPkg)) continue

                val allowedPkgs = allowedAppDao.getAllowedPackages().first().toSet()
                if (!allowedPkgs.contains(foregroundPkg)) {
                    val now = System.currentTimeMillis()
                    // Debounce: don't spam if already redirected in the last 4 seconds for the same app
                    if (foregroundPkg == lastRedirectedPackage && (now - lastRedirectTime) < 4000L) {
                        continue
                    }
                    lastRedirectedPackage = foregroundPkg
                    lastRedirectTime = now

                    // Log distraction attempt
                    focusEventDao.insert(
                        FocusEventEntity(
                            sessionId = sessionId,
                            timestampMillis = now,
                            packageName = foregroundPkg
                        )
                    )

                    // Gracefully redirect user back to StudyFocus launcher
                    val returnIntent = Intent(context, MainActivity::class.java).apply {
                        addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                        )
                    }
                    try {
                        context.startActivity(returnIntent)
                    } catch (e: Exception) {
                        // ignore
                    }
                }
            }
        }
    }

    override fun stopMonitoring() {
        monitorJob?.cancel()
        monitorJob = null
        lastRedirectedPackage = null
    }

    private fun isExemptPackage(packageName: String): Boolean {
        // Own package
        if (packageName == context.packageName) return true

        // System core components
        if (packageName == "android" ||
            packageName == "com.android.systemui" ||
            packageName == "com.android.settings" ||
            packageName.contains("permissioncontroller") ||
            packageName.contains("packageinstaller")
        ) {
            return true
        }

        // Telecom / Dialer (incoming or outgoing calls & emergency)
        try {
            val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            if (telecomManager?.defaultDialerPackage == packageName) return true
        } catch (e: Exception) {}

        // System Launchers / Recents providers
        try {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val homeActivities = context.packageManager.queryIntentActivities(
                homeIntent,
                PackageManager.MATCH_DEFAULT_ONLY
            )
            for (resolveInfo in homeActivities) {
                if (resolveInfo.activityInfo.packageName == packageName) {
                    return true
                }
            }
        } catch (e: Exception) {}

        return false
    }
}
