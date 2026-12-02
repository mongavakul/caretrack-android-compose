package com.caretrack.app.testing

import com.caretrack.app.domain.model.ActivityRecord
import com.caretrack.app.domain.model.AppThemeMode
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.domain.model.NotificationPreferences
import com.caretrack.app.domain.model.Reminder
import com.caretrack.app.domain.model.UserPreferences
import com.caretrack.app.domain.model.UserProfile
import com.caretrack.app.domain.repository.ActivityRepository
import com.caretrack.app.domain.repository.HealthReadingRepository
import com.caretrack.app.domain.repository.ReminderRepository
import com.caretrack.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeHealthReadingRepository(
    initialReadings: List<HealthReading> = emptyList()
) : HealthReadingRepository {

    private var nextId = (initialReadings.maxOfOrNull { it.id } ?: 0L) + 1L
    private val readingsFlow = MutableStateFlow(initialReadings)
    var shouldThrowOnObserve: Throwable? = null

    override fun observeAllReadings(): Flow<List<HealthReading>> =
        readingsFlow.map { list ->
            shouldThrowOnObserve?.let { throw it }
            list.sortedByDescending { it.timestampMillis }
        }

    override fun observeReadingsByMetric(metricType: MetricType): Flow<List<HealthReading>> =
        readingsFlow.map { list ->
            list.filter { it.metricType == metricType }
                .sortedByDescending { it.timestampMillis }
        }

    override fun observeRecentReadings(limit: Int): Flow<List<HealthReading>> =
        readingsFlow.map { list ->
            list.sortedByDescending { it.timestampMillis }.take(limit)
        }

    override suspend fun getReadingById(id: Long): HealthReading? =
        readingsFlow.value.firstOrNull { it.id == id }

    override suspend fun insertReading(reading: HealthReading): Long {
        val id = if (reading.id == 0L) nextId++ else reading.id
        val saved = reading.copy(id = id)
        readingsFlow.update { current -> current + saved }
        return id
    }

    override suspend fun updateReading(reading: HealthReading) {
        readingsFlow.update { current ->
            current.map { if (it.id == reading.id) reading else it }
        }
    }

    override suspend fun deleteReading(id: Long) {
        readingsFlow.update { current -> current.filterNot { it.id == id } }
    }
}

class FakeReminderRepository(
    initialReminders: List<Reminder> = emptyList()
) : ReminderRepository {

    private var nextId = (initialReminders.maxOfOrNull { it.id } ?: 0L) + 1L
    private val remindersFlow = MutableStateFlow(initialReminders)

    override fun observeUpcomingReminders(): Flow<List<Reminder>> =
        remindersFlow.map { list ->
            list.filter { !it.isCompleted }.sortedBy { it.scheduledAtMillis }
        }

    override fun observeCompletedReminders(): Flow<List<Reminder>> =
        remindersFlow.map { list ->
            list.filter { it.isCompleted }.sortedByDescending { it.completedAtMillis ?: 0L }
        }

    override suspend fun getReminderById(id: Long): Reminder? =
        remindersFlow.value.firstOrNull { it.id == id }

    override suspend fun insertReminder(reminder: Reminder): Long {
        val id = if (reminder.id == 0L) nextId++ else reminder.id
        val saved = reminder.copy(id = id)
        remindersFlow.update { it + saved }
        return id
    }

    override suspend fun updateReminder(reminder: Reminder) {
        remindersFlow.update { list ->
            list.map { if (it.id == reminder.id) reminder else it }
        }
    }

    override suspend fun setReminderCompleted(id: Long, completed: Boolean) {
        remindersFlow.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(
                        isCompleted = completed,
                        completedAtMillis = if (completed) System.currentTimeMillis() else null
                    )
                } else {
                    it
                }
            }
        }
    }

    override suspend fun deleteReminder(id: Long) {
        remindersFlow.update { list -> list.filterNot { it.id == id } }
    }
}

class FakeActivityRepository(
    initialRecords: List<ActivityRecord> = emptyList()
) : ActivityRepository {

    private val recordsFlow = MutableStateFlow(initialRecords)

    override fun observeWeeklyActivity(): Flow<List<ActivityRecord>> = recordsFlow

    override suspend fun syncActivitySource() = Unit
}

class FakeUserPreferencesRepository(
    initialPreferences: UserPreferences = UserPreferences()
) : UserPreferencesRepository {

    private val prefsFlow = MutableStateFlow(initialPreferences)

    override fun observePreferences(): Flow<UserPreferences> = prefsFlow

    override suspend fun updateProfile(profile: UserProfile) {
        prefsFlow.update { it.copy(profile = profile) }
    }

    override suspend fun updateThemeMode(themeMode: AppThemeMode) {
        prefsFlow.update { it.copy(themeMode = themeMode) }
    }

    override suspend fun updateNotificationPreferences(preferences: NotificationPreferences) {
        prefsFlow.update { it.copy(notifications = preferences) }
    }
}
