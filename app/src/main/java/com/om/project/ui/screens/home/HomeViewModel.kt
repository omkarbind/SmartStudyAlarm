package com.om.project.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.om.project.alarm.AlarmScheduler
import com.om.project.domain.model.AlarmModel
import com.om.project.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Home screen.
 * Manages the list of alarms and handles enable/disable/delete actions.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getAllAlarmsUseCase   : GetAllAlarmsUseCase,
    private val updateAlarmUseCase   : UpdateAlarmUseCase,
    private val deleteAlarmUseCase   : DeleteAlarmUseCase,
    private val alarmScheduler       : AlarmScheduler
) : ViewModel() {

    // ── UI State ─────────────────────────────────────────────────────
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Collect alarms from DB and update state
        viewModelScope.launch {
            getAllAlarmsUseCase()
                .catch { e ->
                    _uiState.update { it.copy(errorMessage = e.message) }
                }
                .collect { alarms ->
                    _uiState.update { it.copy(alarms = alarms, isLoading = false) }
                }
        }
    }

    // ── Actions ───────────────────────────────────────────────────────

    /** Toggle the enabled state of an alarm, and schedule or cancel it accordingly. */
    fun toggleAlarm(alarm: AlarmModel) {
        viewModelScope.launch {
            val updated = alarm.copy(isEnabled = !alarm.isEnabled)
            updateAlarmUseCase(updated)

            if (updated.isEnabled) {
                alarmScheduler.schedule(updated)
            } else {
                alarmScheduler.cancel(alarm)
            }
        }
    }

    /** Delete an alarm and cancel its scheduled trigger. */
    fun deleteAlarm(alarm: AlarmModel) {
        viewModelScope.launch {
            alarmScheduler.cancel(alarm)
            deleteAlarmUseCase(alarm.id)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

/** Immutable UI state for the Home screen. */
data class HomeUiState(
    val alarms       : List<AlarmModel> = emptyList(),
    val isLoading    : Boolean          = true,
    val errorMessage : String?          = null
)
