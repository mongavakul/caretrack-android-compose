package com.caretrack.app.domain.usecase

import com.caretrack.app.core.common.ValidationResult
import com.caretrack.app.domain.model.Reminder
import com.caretrack.app.domain.repository.ReminderRepository
import javax.inject.Inject

class SaveReminderUseCase @Inject constructor(
    private val repository: ReminderRepository
) {
    fun validate(title: String, scheduledAtMillis: Long): ValidationResult {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult.Invalid("Reminder title cannot be empty.")
        }
        if (trimmed.length > 80) {
            return ValidationResult.Invalid("Reminder title must be 80 characters or fewer.")
        }
        if (scheduledAtMillis <= 0L) {
            return ValidationResult.Invalid("Select a valid date and time.")
        }
        return ValidationResult.Valid
    }

    suspend operator fun invoke(reminder: Reminder): Result<Long> {
        val validation = validate(reminder.title, reminder.scheduledAtMillis)
        if (validation is ValidationResult.Invalid) {
            return Result.failure(IllegalArgumentException(validation.message))
        }

        val normalized = reminder.copy(
            title = reminder.title.trim(),
            description = reminder.description.trim()
        )
        return runCatching {
            if (normalized.id == 0L) {
                repository.insertReminder(normalized)
            } else {
                repository.updateReminder(normalized)
                normalized.id
            }
        }
    }
}
