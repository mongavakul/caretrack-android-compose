package com.caretrack.app.data.mapper

import com.caretrack.app.core.database.entity.ActivityRecordEntity
import com.caretrack.app.domain.model.ActivityRecord

fun ActivityRecordEntity.toDomain(): ActivityRecord = ActivityRecord(
    id = id,
    epochDay = epochDay,
    steps = steps,
    distanceKm = distanceKm,
    activeMinutes = activeMinutes,
    stepGoal = stepGoal,
    isMockData = isMockData
)

fun ActivityRecord.toEntity(): ActivityRecordEntity = ActivityRecordEntity(
    id = id,
    epochDay = epochDay,
    steps = steps,
    distanceKm = distanceKm,
    activeMinutes = activeMinutes,
    stepGoal = stepGoal,
    isMockData = isMockData
)
