package com.caretrack.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.caretrack.app.core.database.entity.HealthReadingEntity
import com.caretrack.app.domain.model.MetricType
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthReadingDao {
    @Query("SELECT * FROM health_readings ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<HealthReadingEntity>>

    @Query("SELECT * FROM health_readings WHERE metricType = :metricType ORDER BY timestampMillis DESC")
    fun observeByMetric(metricType: MetricType): Flow<List<HealthReadingEntity>>

    @Query("SELECT * FROM health_readings ORDER BY timestampMillis DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<HealthReadingEntity>>

    @Query("SELECT * FROM health_readings WHERE id = :id")
    suspend fun getById(id: Long): HealthReadingEntity?

    @Query("SELECT COUNT(*) FROM health_readings")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reading: HealthReadingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(readings: List<HealthReadingEntity>)

    @Update
    suspend fun update(reading: HealthReadingEntity)

    @Query("DELETE FROM health_readings WHERE id = :id")
    suspend fun deleteById(id: Long)
}
