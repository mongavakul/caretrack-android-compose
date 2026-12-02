package com.caretrack.app.data.repository

import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.core.database.dao.HealthReadingDao
import com.caretrack.app.data.mapper.toDomain
import com.caretrack.app.data.mapper.toEntity
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.domain.repository.HealthReadingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthReadingRepositoryImpl @Inject constructor(
    private val dao: HealthReadingDao
) : HealthReadingRepository {

    override fun observeAllReadings(): Flow<List<HealthReading>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeReadingsByMetric(metricType: MetricType): Flow<List<HealthReading>> =
        dao.observeByMetric(metricType).map { entities -> entities.map { it.toDomain() } }

    override fun observeRecentReadings(limit: Int): Flow<List<HealthReading>> =
        dao.observeRecent(limit).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getReadingById(id: Long): HealthReading? =
        dao.getById(id)?.toDomain()

    override suspend fun insertReading(reading: HealthReading): Long {
        val insertedId = dao.insert(reading.toEntity())
        CareTrackLogger.d(TAG, "Inserted reading id=$insertedId metric=${reading.metricType}")
        return insertedId
    }

    override suspend fun updateReading(reading: HealthReading) {
        dao.update(reading.toEntity())
        CareTrackLogger.d(TAG, "Updated reading id=${reading.id} metric=${reading.metricType}")
    }

    override suspend fun deleteReading(id: Long) {
        dao.deleteById(id)
        CareTrackLogger.d(TAG, "Deleted reading id=$id")
    }

    companion object {
        private const val TAG = "HealthReadingRepo"
    }
}
