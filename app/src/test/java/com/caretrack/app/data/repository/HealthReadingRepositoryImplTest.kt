package com.caretrack.app.data.repository

import com.caretrack.app.core.database.dao.HealthReadingDao
import com.caretrack.app.core.database.entity.HealthReadingEntity
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricType
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Test

class HealthReadingRepositoryImplTest {

    private class FakeHealthReadingDao : HealthReadingDao {
        private var nextId = 1L
        private val items = MutableStateFlow<List<HealthReadingEntity>>(emptyList())

        override fun observeAll(): Flow<List<HealthReadingEntity>> =
            items.map { it.sortedByDescending { e -> e.timestampMillis } }

        override fun observeByMetric(metricType: MetricType): Flow<List<HealthReadingEntity>> =
            items.map { list ->
                list.filter { it.metricType == metricType }
                    .sortedByDescending { it.timestampMillis }
            }

        override fun observeRecent(limit: Int): Flow<List<HealthReadingEntity>> =
            items.map { it.sortedByDescending { e -> e.timestampMillis }.take(limit) }

        override suspend fun getById(id: Long): HealthReadingEntity? =
            items.value.firstOrNull { it.id == id }

        override suspend fun count(): Int = items.value.size

        override suspend fun insert(reading: HealthReadingEntity): Long {
            val id = if (reading.id == 0L) nextId++ else reading.id
            val entity = reading.copy(id = id)
            items.update { list -> list.filterNot { it.id == id } + entity }
            return id
        }

        override suspend fun insertAll(readings: List<HealthReadingEntity>) {
            readings.forEach { insert(it) }
        }

        override suspend fun update(reading: HealthReadingEntity) {
            items.update { list -> list.map { if (it.id == reading.id) reading else it } }
        }

        override suspend fun deleteById(id: Long) {
            items.update { list -> list.filterNot { it.id == id } }
        }
    }

    @Test
    fun `repository inserts, updates, filters by metric, and deletes readings`() = runTest {
        val repository = HealthReadingRepositoryImpl(FakeHealthReadingDao())

        val hrId = repository.insertReading(
            HealthReading(
                metricType = MetricType.HEART_RATE,
                primaryValue = 68.0,
                timestampMillis = 1000L
            )
        )
        repository.insertReading(
            HealthReading(
                metricType = MetricType.OXYGEN_SATURATION,
                primaryValue = 99.0,
                timestampMillis = 2000L
            )
        )

        assertThat(repository.observeAllReadings().first()).hasSize(2)
        assertThat(repository.observeReadingsByMetric(MetricType.HEART_RATE).first()).hasSize(1)

        val loaded = repository.getReadingById(hrId)!!
        repository.updateReading(loaded.copy(primaryValue = 72.0))
        assertThat(repository.getReadingById(hrId)?.primaryValue).isEqualTo(72.0)

        repository.deleteReading(hrId)
        assertThat(repository.getReadingById(hrId)).isNull()
        assertThat(repository.observeAllReadings().first()).hasSize(1)
    }
}
