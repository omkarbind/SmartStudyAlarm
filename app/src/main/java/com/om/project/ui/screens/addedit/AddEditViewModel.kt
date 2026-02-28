package com.om.project.ui.screens.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.om.project.alarm.AlarmScheduler
import com.om.project.domain.model.AlarmCategory
import com.om.project.domain.model.AlarmModel
import com.om.project.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

/**
 * ViewModel for Add / Edit Alarm screen.
 * When [alarmId] is null we're adding; otherwise editing.
 */
@HiltViewModel
class AddEditViewModel @Inject constructor(
    private val getAlarmByIdUseCase : GetAlarmByIdUseCase,
    private val addAlarmUseCase     : AddAlarmUseCase,
    private val updateAlarmUseCase  : UpdateAlarmUseCase,
    private val alarmScheduler      : AlarmScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    /** Load an existing alarm for editing. */
    fun loadAlarm(id: Int) {
        viewModelScope.launch {
            val alarm = getAlarmByIdUseCase(id)
            alarm?.let {
                val cal = Calendar.getInstance().apply { timeInMillis = it.timeInMillis }
                _uiState.update { _ ->
                    AddEditUiState(
                        alarmId    = it.id,
                        hour       = cal.get(Calendar.HOUR_OF_DAY),
                        minute     = cal.get(Calendar.MINUTE),
                        subject    = it.subject,
                        category   = it.category,
                        isEnabled  = it.isEnabled,
                        isEditMode = true
                    )
                }
            }
        }
    }

    fun onHourChanged(hour: Int)         = _uiState.update { it.copy(hour = hour) }
    fun onMinuteChanged(minute: Int)     = _uiState.update { it.copy(minute = minute) }
    fun onSubjectChanged(subject: String)= _uiState.update { it.copy(subject = subject) }
    fun onCategoryChanged(cat: AlarmCategory) = _uiState.update { it.copy(category = cat) }

    /** Validate and save the alarm, then schedule it. */
    fun saveAlarm(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.subject.isBlank()) {
            _uiState.update { it.copy(subjectError = "Subject cannot be empty") }
            return
        }

        viewModelScope.launch {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, state.hour)
                set(Calendar.MINUTE,      state.minute)
                set(Calendar.SECOND,      0)
                set(Calendar.MILLISECOND, 0)
                // If time is in the past, schedule for tomorrow
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val alarm = AlarmModel(
                id           = state.alarmId ?: 0,
                timeInMillis = cal.timeInMillis,
                subject      = state.subject.trim(),
                category     = state.category,
                isEnabled    = true
            )

            if (state.isEditMode) {
                updateAlarmUseCase(alarm)
                alarmScheduler.cancel(alarm)
                alarmScheduler.schedule(alarm)
            } else {
                val newId = addAlarmUseCase(alarm).toInt()
                alarmScheduler.schedule(alarm.copy(id = newId))
            }

            onSuccess()
        }
    }

    fun clearSubjectError() = _uiState.update { it.copy(subjectError = null) }
}

data class AddEditUiState(
    val alarmId      : Int?          = null,
    val hour         : Int           = 8,
    val minute       : Int           = 0,
    val subject      : String        = "",
    val category     : AlarmCategory = AlarmCategory.Study,
    val isEnabled    : Boolean       = true,
    val isEditMode   : Boolean       = false,
    val subjectError : String?       = null
)
