package com.example.studyfocus.platform.usage

import android.content.Context
import android.content.Intent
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

    override fun startMonitoring(sessionId: Long) {
        monitorJob?.cancel()
        if (!usageMonitorManager.hasUsageAccess()) return

        monitorJob = monitorScope.launch {
            while (isActive) {
                delay(2000L)
                val foregroundPkg = usageMonitorManager.getForegroundAppPackage() ?: continue
                val myPkg = context.packageName

                if (foregroundPkg == myPkg) continue

                val allowedPkgs = allowedAppDao.getAllowedPackages().first().toSet()
                if (!allowedPkgs.contains(foregroundPkg)) {
                    // Log distraction attempt
                    focusEventDao.insert(
                        FocusEventEntity(
                            sessionId = sessionId,
                            timestampMillis = System.currentTimeMillis(),
                            packageName = foregroundPkg
                        )
                    )

                    // Gracefully redirect user back to StudyFocus launcher
                    val returnIntent = Intent(context, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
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
    }
}
