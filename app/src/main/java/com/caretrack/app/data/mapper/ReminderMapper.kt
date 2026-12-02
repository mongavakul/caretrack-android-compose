package com.caretrack.app.data.mapper

import com.caretrack.app.core.database.entity.ReminderEntity
import com.caretrack.app.domain.model.Reminder

fun ReminderEntity.toDomain(): Reminder = Reminder(
    id = id,
    title = title,
    description = description,
    scheduledAtMillis = scheduledAtMillis,
    isCompleted = isCompleted,
    completedAtMillis = completedAtMillis,
    createdAtMillis = createdAtMillis
)

fun Reminder.toEntity(): ReminderEntity = ReminderEntity(
    id = id,
    title = title,
    description = description,
    scheduledAtMillis = scheduledAtMillis,
    isCompleted = isCompleted,
    completedAtMillis = completedAtMillis,
    createdAtMillis = createdAtMillis
)
