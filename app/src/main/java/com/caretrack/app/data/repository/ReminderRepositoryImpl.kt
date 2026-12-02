package com.caretrack.app.data.repository

import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.core.database.dao.ReminderDao
import com.caretrack.app.data.mapper.toDomain
import com.caretrack.app.data.mapper.toEntity
import com.caretrack.app.domain.model.Reminder
import com.caretrack.app.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val dao: ReminderDao
) : ReminderRepository {

    override fun observeUpcomingReminders(): Flow<List<Reminder>> =
        dao.observeUpcoming().map { list -> list.map { it.toDomain() } }

    override fun observeCompletedReminders(): Flow<List<Reminder>> =
        dao.observeCompleted().map { list -> list.map { it.toDomain() } }

    override suspend fun getReminderById(id: Long): Reminder? =
        dao.getById(id)?.toDomain()

    override suspend fun insertReminder(reminder: Reminder): Long {
        val id = dao.insert(reminder.toEntity())
        CareTrackLogger.d(TAG, "Inserted reminder id=$id title=${reminder.title}")
        return id
    }

    override suspend fun updateReminder(reminder: Reminder) {
        dao.update(reminder.toEntity())
        CareTrackLogger.d(TAG, "Updated reminder id=${reminder.id}")
    }

    override suspend fun setReminderCompleted(id: Long, completed: Boolean) {
        val completedAt = if (completed) System.currentTimeMillis() else null
        dao.updateCompletion(id = id, completed = completed, completedAtMillis = completedAt)
        CareTrackLogger.d(TAG, "Set reminder id=$id completed=$completed")
    }

    override suspend fun deleteReminder(id: Long) {
        dao.deleteById(id)
        CareTrackLogger.d(TAG, "Deleted reminder id=$id")
    }

    companion object {
        private const val TAG = "ReminderRepo"
    }
}
