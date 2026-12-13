package com.example.studyfocus.platform.notifications

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.example.studyfocus.core.datastore.SettingsDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultDndManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore
) : DndManager {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    override fun hasNotificationPolicyAccess(): Boolean {
        return notificationManager.isNotificationPolicyAccessGranted
    }

    override fun createNotificationPolicyAccessIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    override suspend fun enableDnd(): Boolean {
        if (!hasNotificationPolicyAccess()) return false
        return try {
            val currentFilter = notificationManager.currentInterruptionFilter
            settingsDataStore.savePreviousDndFilter(currentFilter)
            notificationManager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun disableDnd(): Boolean {
        if (!hasNotificationPolicyAccess()) return false
        return try {
            val previousFilter = settingsDataStore.getPreviousDndFilter() ?: NotificationManager.INTERRUPTION_FILTER_ALL
            notificationManager.setInterruptionFilter(previousFilter)
            settingsDataStore.clearPreviousDndFilter()
            true
        } catch (e: Exception) {
            false
        }
    }
}
