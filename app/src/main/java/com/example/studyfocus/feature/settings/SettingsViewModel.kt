package com.example.studyfocus.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.platform.launcher.LauncherManager
import com.example.studyfocus.platform.notifications.DndManager
import com.example.studyfocus.platform.usage.UsageMonitorManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext

data class SettingsUiState(
    val hasDndAccess: Boolean = false,
    val hasUsageAccess: Boolean = false,
    val isDefaultLauncher: Boolean = false,
    val hasPostNotifications: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dndManager: DndManager,
    private val usageMonitorManager: UsageMonitorManager,
    private val launcherManager: LauncherManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        refreshPermissions()
    }

    fun refreshPermissions() {
        viewModelScope.launch {
            val hasPostNotifs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true

            _uiState.value = SettingsUiState(
                hasDndAccess = dndManager.hasNotificationPolicyAccess(),
                hasUsageAccess = usageMonitorManager.hasUsageAccess(),
                isDefaultLauncher = launcherManager.isDefaultLauncher(),
                hasPostNotifications = hasPostNotifs
            )
        }
    }
}
