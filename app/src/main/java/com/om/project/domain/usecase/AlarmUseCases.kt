package com.om.project.domain.usecase

import com.om.project.domain.model.AlarmModel
import com.om.project.domain.repository.AlarmRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Use-case: observe all alarms as a reactive stream. */
class GetAllAlarmsUseCase @Inject constructor(
    private val repository: AlarmRepository
) {
    operator fun invoke(): Flow<List<AlarmModel>> = repository.getAllAlarms()
}

/** Use-case: fetch a single alarm by id. */
class GetAlarmByIdUseCase @Inject constructor(
    private val repository: AlarmRepository
) {
    suspend operator fun invoke(id: Int): AlarmModel? = repository.getAlarmById(id)
}

/** Use-case: add a new alarm and return its generated id. */
class AddAlarmUseCase @Inject constructor(
    private val repository: AlarmRepository
) {
    suspend operator fun invoke(alarm: AlarmModel): Long = repository.insertAlarm(alarm)
}

/** Use-case: update an existing alarm. */
class UpdateAlarmUseCase @Inject constructor(
    private val repository: AlarmRepository
) {
    suspend operator fun invoke(alarm: AlarmModel) = repository.updateAlarm(alarm)
}

/** Use-case: delete an alarm by id. */
class DeleteAlarmUseCase @Inject constructor(
    private val repository: AlarmRepository
) {
    suspend operator fun invoke(id: Int) = repository.deleteAlarm(id)
}

/** Use-case: get all enabled alarms (for reboot rescheduling). */
class GetEnabledAlarmsUseCase @Inject constructor(
    private val repository: AlarmRepository
) {
    suspend operator fun invoke(): List<AlarmModel> = repository.getEnabledAlarms()
}
