package com.om.project.data.repository

import com.om.project.data.local.dao.AlarmDao
import com.om.project.domain.model.AlarmModel
import com.om.project.domain.repository.AlarmRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Concrete implementation of [AlarmRepository].
 * Bridges the Room DAO with the domain layer using mapper functions.
 */
@Singleton
class AlarmRepositoryImpl @Inject constructor(
    private val dao: AlarmDao
) : AlarmRepository {

    override fun getAllAlarms(): Flow<List<AlarmModel>> =
        dao.getAllAlarms().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getAlarmById(id: Int): AlarmModel? =
        dao.getAlarmById(id)?.toDomain()

    override suspend fun insertAlarm(alarm: AlarmModel): Long =
        dao.insertAlarm(alarm.toEntity())

    override suspend fun updateAlarm(alarm: AlarmModel) =
        dao.updateAlarm(alarm.toEntity())

    override suspend fun deleteAlarm(id: Int) =
        dao.deleteAlarmById(id)

    override suspend fun getEnabledAlarms(): List<AlarmModel> =
        dao.getEnabledAlarms().map { it.toDomain() }
}
