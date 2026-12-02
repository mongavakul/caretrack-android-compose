package com.caretrack.app.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_records",
    indices = [Index(value = ["epochDay"], unique = true)]
)
data class ActivityRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val epochDay: Long,
    val steps: Int,
    val distanceKm: Double,
    val activeMinutes: Int,
    val stepGoal: Int = 8_000,
    val isMockData: Boolean = true
)
