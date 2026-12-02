package com.caretrack.app.domain.repository

import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricType
import kotlinx.coroutines.flow.Flow

interface HealthReadingRepository {
    fun observeAllReadings(): Flow<List<HealthReading>>
    fun observeReadingsByMetric(metricType: MetricType): Flow<List<HealthReading>>
    fun observeRecentReadings(limit: Int): Flow<List<HealthReading>>
    suspend fun getReadingById(id: Long): HealthReading?
    suspend fun insertReading(reading: HealthReading): Long
    suspend fun updateReading(reading: HealthReading)
    suspend fun deleteReading(id: Long)
}
