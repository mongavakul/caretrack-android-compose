package com.caretrack.app.domain.repository

import com.caretrack.app.domain.model.ActivityRecord
import kotlinx.coroutines.flow.Flow

interface ActivityRepository {
    fun observeWeeklyActivity(): Flow<List<ActivityRecord>>
    suspend fun syncActivitySource()
}
