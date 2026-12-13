package com.example.studyfocus.platform.notifications

import android.content.Intent

interface DndManager {
    fun hasNotificationPolicyAccess(): Boolean
    fun createNotificationPolicyAccessIntent(): Intent
    suspend fun enableDnd(): Boolean
    suspend fun disableDnd(): Boolean
}
