package com.om.project.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room database entity that maps to the "alarms" table.
 * We store the category as a String key for simplicity.
 */
@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "time")
    val time: Long,                // Epoch millis

    @ColumnInfo(name = "subject")
    val subject: String,           // "Maths", "Physics", etc.

    @ColumnInfo(name = "category")
    val category: String,          // "STUDY", "LUNCH", "BREAK", "CUSTOM"

    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = true
)
