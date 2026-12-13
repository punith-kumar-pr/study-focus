package com.example.studyfocus.feature.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyfocus.domain.repository.FocusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FocusConfigViewModel @Inject constructor(
    private val focusRepository: FocusRepository
) : ViewModel() {

    fun startSession(
        durationMinutes: Int,
        profileName: String,
        dndEnabled: Boolean,
        distractionMonitoring: Boolean,
        onStarted: () -> Unit
    ) {
        viewModelScope.launch {
            focusRepository.startSession(
                durationMinutes = durationMinutes,
                profileName = profileName,
                dndEnabled = dndEnabled,
                distractionMonitoring = distractionMonitoring
            )
            onStarted()
        }
    }
}
