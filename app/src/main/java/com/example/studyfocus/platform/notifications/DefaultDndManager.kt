package com.example.studyfocus.platform.notifications

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultDndManager @Inject constructor(
    @ApplicationContext private val context: Context
) : DndManager {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private var previousInterruptionFilter: Int? = null

    override fun hasNotificationPolicyAccess(): Boolean {
        return notificationManager.isNotificationPolicyAccessGranted
    }

    override fun createNotificationPolicyAccessIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    override fun enableDnd(): Boolean {
        if (!hasNotificationPolicyAccess()) return false
        return try {
            previousInterruptionFilter = notificationManager.currentInterruptionFilter
            notificationManager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun disableDnd(): Boolean {
        if (!hasNotificationPolicyAccess()) return false
        return try {
            val filterToRestore = previousInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
            notificationManager.setInterruptionFilter(filterToRestore)
            previousInterruptionFilter = null
            true
        } catch (e: Exception) {
            false
        }
    }
}
