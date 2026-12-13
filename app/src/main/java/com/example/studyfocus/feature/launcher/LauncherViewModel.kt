package com.example.studyfocus.feature.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.domain.model.AppInfo
import com.example.studyfocus.domain.model.FocusSessionState
import com.example.studyfocus.domain.repository.AppRepository
import com.example.studyfocus.domain.repository.FocusRepository
import com.example.studyfocus.platform.launcher.LauncherManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

data class LauncherUiState(
    val isFocusMode: Boolean = true,
    val profileName: String = "Deep Focus",
    val remainingTimeFormatted: String = "45:00",
    val progress: Float = 1.0f,
    val searchQuery: String = "",
    val allowedApps: List<AppInfo> = emptyList(),
    val allApps: List<AppInfo> = emptyList(),
    val isDefaultLauncher: Boolean = false
)

@HiltViewModel
class LauncherViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val launcherManager: LauncherManager,
    private val focusRepository: FocusRepository
) : ViewModel() {

    private val _isFocusMode = MutableStateFlow(true)
    val isFocusMode: StateFlow<Boolean> = _isFocusMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val uiState: StateFlow<LauncherUiState> = combine(
        _isFocusMode,
        _searchQuery,
        focusRepository.sessionState,
        appRepository.getInstalledApps()
    ) { isFocus, query, sessionState, apps ->
        val filteredApps = if (query.isBlank()) {
            apps
        } else {
            apps.filter { it.name.contains(query, ignoreCase = true) }
        }

        val allowedApps = filteredApps.filter { it.isAllowed }

        val remainingFormatted = when (sessionState) {
            is FocusSessionState.Active -> formatSeconds(sessionState.remainingSeconds)
            is FocusSessionState.Completed -> "00:00"
            is FocusSessionState.Idle -> "00:00"
        }

        val profile = when (sessionState) {
            is FocusSessionState.Active -> sessionState.profileName
            else -> "Deep Focus"
        }

        val progress = when (sessionState) {
            is FocusSessionState.Active -> sessionState.progress
            else -> 0f
        }

        LauncherUiState(
            isFocusMode = isFocus,
            profileName = profile,
            remainingTimeFormatted = remainingFormatted,
            progress = progress,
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

    fun endSession(onEnded: (Int) -> Unit) {
        viewModelScope.launch {
            val session = focusRepository.endSessionEarly()
            onEnded(session?.actualDurationMinutes ?: 0)
        }
    }

    private fun formatSeconds(seconds: Long): String {
        val m = seconds / 60
        val s = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", m, s)
    }
}
