package com.caretrack.app.core.database

import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.core.database.dao.ActivityRecordDao
import com.caretrack.app.core.database.dao.HealthReadingDao
import com.caretrack.app.core.database.dao.ReminderDao
import com.caretrack.app.core.database.entity.ActivityRecordEntity
import com.caretrack.app.core.database.entity.HealthReadingEntity
import com.caretrack.app.core.database.entity.ReminderEntity
import com.caretrack.app.core.datastore.UserPreferencesDataStore
import com.caretrack.app.domain.model.MetricType
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Seeds initial sample data once on fresh installation so dashboards, charts,
 * and reminders are immediately meaningful while remaining clearly labeled as sample data.
 */
@Singleton
class DatabaseSeeder @Inject constructor(
    private val healthReadingDao: HealthReadingDao,
    private val reminderDao: ReminderDao,
    private val activityRecordDao: ActivityRecordDao,
    private val userPreferencesDataStore: UserPreferencesDataStore
) {
    suspend fun seedIfNeeded() {
        if (userPreferencesDataStore.isInitialSeedCompleted()) {
            return
        }

        val now = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        if (healthReadingDao.count() == 0) {
            val sampleReadings = buildSampleReadings(today, zone)
            healthReadingDao.insertAll(sampleReadings)
        }

        if (reminderDao.count() == 0) {
            val sampleReminders = buildSampleReminders(now)
            reminderDao.insertAll(sampleReminders)
        }

        if (activityRecordDao.count() == 0) {
            val sampleActivity = buildSampleActivity(today)
            activityRecordDao.insertAll(sampleActivity)
        }

        userPreferencesDataStore.markInitialSeedCompleted()
        CareTrackLogger.i(TAG, "Initial sample dataset seeded successfully.")
    }

    private fun buildSampleReadings(today: LocalDate, zone: ZoneId): List<HealthReadingEntity> {
        fun millisDaysAgo(daysAgo: Long, hour: Int, minute: Int = 0): Long {
            return today.minusDays(daysAgo)
                .atTime(hour, minute)
                .atZone(zone)
                .toInstant()
                .toEpochMilli()
        }

        val readings = mutableListOf<HealthReadingEntity>()

        // Heart Rate (resting morning readings across 45 days)
        val hrValues = listOf(
            42L to 75.0,
            28L to 73.0,
            21L to 74.0,
            14L to 71.0,
            10L to 76.0,
            6L to 72.0,
            5L to 70.0,
            4L to 74.0,
            3L to 71.0,
            2L to 69.0,
            1L to 73.0,
            0L to 71.0
        )
        hrValues.forEach { (daysAgo, bpm) ->
            readings += HealthReadingEntity(
                metricType = MetricType.HEART_RATE,
                primaryValue = bpm,
                timestampMillis = millisDaysAgo(daysAgo, hour = 8, minute = 15),
                notes = "Sample resting check-in",
                isSampleData = true
            )
        }

        // Blood Pressure (systolic / diastolic across 40 days)
        val bpValues = listOf(
            40L to (124.0 to 80.0),
            25L to (122.0 to 78.0),
            16L to (120.0 to 78.0),
            6L to (121.0 to 79.0),
            4L to (119.0 to 77.0),
            2L to (117.0 to 75.0),
            1L to (120.0 to 78.0),
            0L to (118.0 to 76.0)
        )
        bpValues.forEach { (daysAgo, pair) ->
            readings += HealthReadingEntity(
                metricType = MetricType.BLOOD_PRESSURE,
                primaryValue = pair.first,
                secondaryValue = pair.second,
                timestampMillis = millisDaysAgo(daysAgo, hour = 8, minute = 30),
                notes = "Sample morning cuff check",
                isSampleData = true
            )
        }

        // Oxygen Saturation (SpO2 %)
        val spo2Values = listOf(
            35L to 97.0,
            20L to 98.0,
            11L to 98.0,
            5L to 97.0,
            3L to 98.0,
            2L to 99.0,
            1L to 98.0,
            0L to 98.0
        )
        spo2Values.forEach { (daysAgo, pct) ->
            readings += HealthReadingEntity(
                metricType = MetricType.OXYGEN_SATURATION,
                primaryValue = pct,
                timestampMillis = millisDaysAgo(daysAgo, hour = 9, minute = 0),
                notes = "Sample pulse oximeter log",
                isSampleData = true
            )
        }

        // Weight (kg across 45 days)
        val weightValues = listOf(
            45L to 73.1,
            32L to 72.7,
            21L to 72.3,
            14L to 72.0,
            6L to 71.8,
            4L to 71.6,
            2L to 71.5,
            0L to 71.4
        )
        weightValues.forEach { (daysAgo, kg) ->
            readings += HealthReadingEntity(
                metricType = MetricType.WEIGHT,
                primaryValue = kg,
                timestampMillis = millisDaysAgo(daysAgo, hour = 7, minute = 20),
                notes = "Sample morning weigh-in",
                isSampleData = true
            )
        }

        return readings
    }

    private fun buildSampleReminders(now: Long): List<ReminderEntity> {
        val hourMs = 3_600_000L
        val dayMs = 86_400_000L
        return listOf(
            ReminderEntity(
                title = "Evening Blood Pressure Check",
                description = "Rest quietly for 5 minutes before taking a seated sample log.",
                scheduledAtMillis = now + 3 * hourMs,
                isCompleted = false,
                createdAtMillis = now - dayMs
            ),
            ReminderEntity(
                title = "Hydration & Afternoon Walk",
                description = "Drink 250 ml water and aim for a brisk 15-minute walk.",
                scheduledAtMillis = now + 18 * hourMs,
                isCompleted = false,
                createdAtMillis = now - dayMs
            ),
            ReminderEntity(
                title = "Weekly Weight Check-In",
                description = "Log morning weight to keep weekly trend charts updated.",
                scheduledAtMillis = now + 2 * dayMs,
                isCompleted = false,
                createdAtMillis = now - 2 * dayMs
            ),
            ReminderEntity(
                title = "Morning Resting Heart Rate",
                description = "Completed sample morning check-in.",
                scheduledAtMillis = now - 6 * hourMs,
                isCompleted = true,
                completedAtMillis = now - 5 * hourMs,
                createdAtMillis = now - 2 * dayMs
            )
        )
    }

    private fun buildSampleActivity(today: LocalDate): List<ActivityRecordEntity> {
        val stepsList = listOf(6420, 8340, 7890, 9120, 5680, 10240, 7650)
        val activeMinutesList = listOf(38, 52, 46, 61, 31, 68, 49)
        return (6 downTo 0).mapIndexed { index, daysAgo ->
            val steps = stepsList[index]
            val distanceKm = ((steps * 0.00076) * 10.0).toInt() / 10.0
            ActivityRecordEntity(
                epochDay = today.minusDays(daysAgo.toLong()).toEpochDay(),
                steps = steps,
                distanceKm = distanceKm,
                activeMinutes = activeMinutesList[index],
                stepGoal = 8_000,
                isMockData = true
            )
        }
    }

    companion object {
        private const val TAG = "DatabaseSeeder"
    }
}
