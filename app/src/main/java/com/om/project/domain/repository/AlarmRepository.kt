package com.om.project.domain.repository

import com.om.project.domain.model.AlarmModel
import kotlinx.coroutines.flow.Flow

/**
 * Domain-layer contract for alarm data operations.
 * The data layer provides the actual implementation.
 */
interface AlarmRepository {

    /** Stream of all alarms, sorted by time. */
    fun getAllAlarms(): Flow<List<AlarmModel>>

    /** Fetch a single alarm by its id. Returns null if not found. */
    suspend fun getAlarmById(id: Int): AlarmModel?

    /**
     * Insert a new alarm.
     * @return the auto-generated row ID (used as alarm id).
     */
    suspend fun insertAlarm(alarm: AlarmModel): Long

    /** Update an existing alarm record. */
    suspend fun updateAlarm(alarm: AlarmModel)

    /** Delete an alarm by its id. */
    suspend fun deleteAlarm(id: Int)

    /** Fetch all currently enabled alarms (used for rescheduling after reboot). */
    suspend fun getEnabledAlarms(): List<AlarmModel>
}
