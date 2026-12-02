package com.caretrack.app.data.source

import com.caretrack.app.domain.model.ActivityRecord
import java.time.LocalDate
import javax.inject.Inject

/**
 * Abstraction over external activity providers.
 * Designed so a Google Health Connect implementation can replace [MockActivityDataSource]
 * without touching repositories, ViewModels, or UI layers.
 */
interface ActivityDataSource {
    suspend fun fetchWeeklyActivity(today: LocalDate = LocalDate.now()): List<ActivityRecord>
}

class MockActivityDataSource @Inject constructor() : ActivityDataSource {
    override suspend fun fetchWeeklyActivity(today: LocalDate): List<ActivityRecord> {
        val stepsList = listOf(6420, 8340, 7890, 9120, 5680, 10240, 7650)
        val activeMinutesList = listOf(38, 52, 46, 61, 31, 68, 49)
        return (6 downTo 0).mapIndexed { index, daysAgo ->
            val steps = stepsList[index]
            val distanceKm = ((steps * 0.00076) * 10.0).toInt() / 10.0
            ActivityRecord(
                epochDay = today.minusDays(daysAgo.toLong()).toEpochDay(),
                steps = steps,
                distanceKm = distanceKm,
                activeMinutes = activeMinutesList[index],
                stepGoal = 8_000,
                isMockData = true
            )
        }
    }
}
