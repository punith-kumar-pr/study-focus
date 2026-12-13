package com.example.studyfocus.feature.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.domain.model.AppInfo
import com.example.studyfocus.domain.repository.AppRepository
import com.example.studyfocus.platform.launcher.LauncherManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class LauncherUiState(
    val isFocusMode: Boolean = false,
    val remainingTimeFormatted: String = "45:00",
    val searchQuery: String = "",
    val allowedApps: List<AppInfo> = emptyList(),
    val allApps: List<AppInfo> = emptyList(),
    val isDefaultLauncher: Boolean = false
)

@HiltViewModel
class LauncherViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val launcherManager: LauncherManager
) : ViewModel() {

    private val _isFocusMode = MutableStateFlow(true)
    val isFocusMode: StateFlow<Boolean> = _isFocusMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _remainingTimeFormatted = MutableStateFlow("45:00")
    val remainingTimeFormatted: StateFlow<String> = _remainingTimeFormatted.asStateFlow()

    val uiState: StateFlow<LauncherUiState> = combine(
        _isFocusMode,
        _searchQuery,
        _remainingTimeFormatted,
        appRepository.getInstalledApps()
    ) { isFocus, query, remainingTime, apps ->
        val filteredApps = if (query.isBlank()) {
            apps
        } else {
            apps.filter { it.name.contains(query, ignoreCase = true) }
        }

        val allowedApps = filteredApps.filter { it.isAllowed }

        LauncherUiState(
            isFocusMode = isFocus,
            remainingTimeFormatted = remainingTime,
            searchQuery = query,
            allowedApps = allowedApps,
            allApps = filteredApps,
            isDefaultLauncher = launcherManager.isDefaultLauncher()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LauncherUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun launchApp(packageName: String): Boolean {
        return launcherManager.launchApp(packageName)
    }

    fun setFocusMode(enabled: Boolean) {
        _isFocusMode.value = enabled
    }

    fun checkDefaultLauncher(): Boolean {
        return launcherManager.isDefaultLauncher()
    }
}
