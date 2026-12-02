package com.caretrack.app.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.caretrack.app.domain.model.MetricType

@Entity(
    tableName = "health_readings",
    indices = [
        Index(value = ["metricType", "timestampMillis"]),
        Index(value = ["timestampMillis"])
    ]
)
data class HealthReadingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val metricType: MetricType,
    val primaryValue: Double,
    val secondaryValue: Double? = null,
    val timestampMillis: Long,
    val notes: String = "",
    val isSampleData: Boolean = false
)
