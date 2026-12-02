package com.caretrack.app.data.mapper

import com.caretrack.app.core.database.entity.HealthReadingEntity
import com.caretrack.app.domain.model.HealthReading

fun HealthReadingEntity.toDomain(): HealthReading = HealthReading(
    id = id,
    metricType = metricType,
    primaryValue = primaryValue,
    secondaryValue = secondaryValue,
    timestampMillis = timestampMillis,
    notes = notes,
    isSampleData = isSampleData
)

fun HealthReading.toEntity(): HealthReadingEntity = HealthReadingEntity(
    id = id,
    metricType = metricType,
    primaryValue = primaryValue,
    secondaryValue = secondaryValue,
    timestampMillis = timestampMillis,
    notes = notes,
    isSampleData = isSampleData
)
