package com.om.project.data.local.dao

import androidx.room.*
import com.om.project.data.local.entity.AlarmEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the alarms table.
 * All queries that return lists are exposed as Flow for reactivity.
 */
@Dao
interface AlarmDao {

    /** Observe all alarms ordered by trigger time ascending. */
    @Query("SELECT * FROM alarms ORDER BY time ASC")
    fun getAllAlarms(): Flow<List<AlarmEntity>>

    /** Fetch a single alarm by its primary key. */
    @Query("SELECT * FROM alarms WHERE id = :id LIMIT 1")
    suspend fun getAlarmById(id: Int): AlarmEntity?

    /**
     * Insert a new alarm. Using REPLACE strategy so that if the same id
     * is provided, it will update the record.
     * @return the row ID of the inserted alarm.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: AlarmEntity): Long

    /** Update an existing alarm record. */
    @Update
    suspend fun updateAlarm(alarm: AlarmEntity)

    /** Delete an alarm by its id. */
    @Query("DELETE FROM alarms WHERE id = :id")
    suspend fun deleteAlarmById(id: Int)

    /** Fetch all alarms that are currently enabled. */
    @Query("SELECT * FROM alarms WHERE is_enabled = 1")
    suspend fun getEnabledAlarms(): List<AlarmEntity>
}
