package com.caretrack.app.domain.repository

import com.caretrack.app.domain.model.Reminder
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun observeUpcomingReminders(): Flow<List<Reminder>>
    fun observeCompletedReminders(): Flow<List<Reminder>>
    suspend fun getReminderById(id: Long): Reminder?
    suspend fun insertReminder(reminder: Reminder): Long
    suspend fun updateReminder(reminder: Reminder)
    suspend fun setReminderCompleted(id: Long, completed: Boolean)
    suspend fun deleteReminder(id: Long)
}
