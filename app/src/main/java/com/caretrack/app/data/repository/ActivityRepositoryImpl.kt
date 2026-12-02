package com.caretrack.app.data.repository

import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.core.database.dao.ActivityRecordDao
import com.caretrack.app.data.mapper.toDomain
import com.caretrack.app.data.mapper.toEntity
import com.caretrack.app.data.source.ActivityDataSource
import com.caretrack.app.domain.model.ActivityRecord
import com.caretrack.app.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActivityRepositoryImpl @Inject constructor(
    private val dao: ActivityRecordDao,
    private val activityDataSource: ActivityDataSource
) : ActivityRepository {

    override fun observeWeeklyActivity(): Flow<List<ActivityRecord>> =
        dao.observeWeekly().map { entities -> entities.map { it.toDomain() } }

    override suspend fun syncActivitySource() {
        val fresh = activityDataSource.fetchWeeklyActivity()
        dao.insertAll(fresh.map { it.toEntity() })
        CareTrackLogger.d(TAG, "Synced ${fresh.size} activity records from modular ActivityDataSource")
    }

    companion object {
        private const val TAG = "ActivityRepo"
    }
}
