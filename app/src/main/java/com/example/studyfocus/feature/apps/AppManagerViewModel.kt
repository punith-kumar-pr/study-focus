package com.example.studyfocus.feature.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.domain.model.AppInfo
import com.example.studyfocus.domain.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppManagerViewModel @Inject constructor(
    private val appRepository: AppRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AppManagerUiState>(AppManagerUiState.Loading)
    val uiState: StateFlow<AppManagerUiState> = _uiState.asStateFlow()

    init {
        appRepository.getInstalledApps()
            .onEach { apps ->
                _uiState.value = AppManagerUiState.Success(apps)
            }
            .catch { e ->
                _uiState.value = AppManagerUiState.Error(e.message ?: "An error occurred")
            }
            .launchIn(viewModelScope)
    }

    fun toggleAppAllowed(packageName: String, isAllowed: Boolean) {
        viewModelScope.launch {
            appRepository.setAppAllowed(packageName, isAllowed)
        }
    }
}

sealed interface AppManagerUiState {
    data object Loading : AppManagerUiState
    data class Success(val apps: List<AppInfo>) : AppManagerUiState
    data class Error(val message: String) : AppManagerUiState
}
