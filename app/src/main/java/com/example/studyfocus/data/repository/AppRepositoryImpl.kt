package com.example.studyfocus.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.example.studyfocus.core.database.AllowedAppDao
import com.example.studyfocus.core.database.AllowedAppEntity
import com.example.studyfocus.domain.model.AppInfo
import com.example.studyfocus.domain.repository.AppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AppRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val allowedAppDao: AllowedAppDao
) : AppRepository {

    override fun getInstalledApps(): Flow<List<AppInfo>> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        
        // Exclude ourselves
        val myPackage = context.packageName
        
        val allApps = resolveInfos.filter { it.activityInfo.packageName != myPackage }.map { resolveInfo ->
            val packageName = resolveInfo.activityInfo.packageName
            val name = resolveInfo.loadLabel(pm).toString()
            val icon = resolveInfo.loadIcon(pm)
            
            AppInfo(
                packageName = packageName,
                name = name,
                icon = icon,
                isAllowed = false // Default, will be updated by flow
            )
        }.sortedBy { it.name.lowercase() }

        return allowedAppDao.getAllowedPackages().map { allowedPackages ->
            allApps.map { app ->
                app.copy(isAllowed = allowedPackages.contains(app.packageName))
            }
        }
    }

    override suspend fun setAppAllowed(packageName: String, isAllowed: Boolean) {
        withContext(Dispatchers.IO) {
            if (isAllowed) {
                allowedAppDao.insert(AllowedAppEntity(packageName))
            } else {
                allowedAppDao.delete(packageName)
            }
        }
    }
}
