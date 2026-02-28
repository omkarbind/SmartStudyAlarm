package com.om.project.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.om.project.data.local.dao.AlarmDao
import com.om.project.data.local.entity.AlarmEntity

/**
 * The Room database for this application.
 * Version 1 – single table: alarms.
 */
@Database(
    entities = [AlarmEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AlarmDatabase : RoomDatabase() {

    /** Provide access to the AlarmDao. */
    abstract fun alarmDao(): AlarmDao

    companion object {
        const val DATABASE_NAME = "smart_study_alarm_db"
    }
}
