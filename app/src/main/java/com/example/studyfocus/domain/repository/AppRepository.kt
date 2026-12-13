package com.example.studyfocus.domain.repository

import com.example.studyfocus.domain.model.AppInfo
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun getInstalledApps(): Flow<List<AppInfo>>
    suspend fun setAppAllowed(packageName: String, isAllowed: Boolean)
}
