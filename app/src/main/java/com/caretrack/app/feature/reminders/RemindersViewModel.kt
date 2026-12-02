package com.caretrack.app.feature.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caretrack.app.core.common.CareTrackLogger
import com.caretrack.app.core.common.DateTimeUtils
import com.caretrack.app.core.common.ValidationResult
import com.caretrack.app.core.notification.ReminderNotifier
import com.caretrack.app.domain.model.Reminder
import com.caretrack.app.domain.repository.ReminderRepository
import com.caretrack.app.domain.usecase.SaveReminderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val saveReminderUseCase: SaveReminderUseCase,
    private val notificationHelper: ReminderNotifier
) : ViewModel() {

    private val _uiState = MutableStateFlow(RemindersUiState())
    val uiState: StateFlow<RemindersUiState> = _uiState.asStateFlow()

    init {
        observeReminders()
    }

    fun observeReminders() {
        viewModelScope.launch {
            combine(
                reminderRepository.observeUpcomingReminders(),
                reminderRepository.observeCompletedReminders()
            ) { upcoming, completed ->
                upcoming to completed
            }
                .catch { throwable ->
                    CareTrackLogger.e(TAG, "Failed to observe reminders", throwable)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load reminders."
                        )
                    }
                }
                .collect { (upcoming, completed) ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            upcomingReminders = upcoming,
                            completedReminders = completed,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun selectTab(tab: ReminderFilterTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun openAddEditor() {
        val defaultTime = LocalTime.now().plusHours(1).withSecond(0).withNano(0)
        _uiState.update {
            it.copy(
                editorState = ReminderEditorState(
                    isOpen = true,
                    editingId = 0L,
                    title = "",
                    description = "",
                    date = LocalDate.now(),
                    time = defaultTime,
                    validationError = null
                )
            )
        }
    }

    fun openEditEditor(reminder: Reminder) {
        val localDateTime = DateTimeUtils.toLocalDateTime(reminder.scheduledAtMillis)
        _uiState.update {
            it.copy(
                editorState = ReminderEditorState(
                    isOpen = true,
                    editingId = reminder.id,
                    title = reminder.title,
                    description = reminder.description,
                    date = localDateTime.toLocalDate(),
                    time = localDateTime.toLocalTime().withSecond(0).withNano(0),
                    validationError = null
                )
            )
        }
    }

    fun dismissEditor() {
        _uiState.update { it.copy(editorState = ReminderEditorState(isOpen = false)) }
    }

    fun updateEditorTitle(title: String) {
        _uiState.update {
            it.copy(editorState = it.editorState.copy(title = title, validationError = null))
        }
    }

    fun updateEditorDescription(description: String) {
        _uiState.update {
            it.copy(editorState = it.editorState.copy(description = description))
        }
    }

    fun updateEditorDate(date: LocalDate) {
        _uiState.update {
            it.copy(editorState = it.editorState.copy(date = date, validationError = null))
        }
    }

    fun updateEditorTime(time: LocalTime) {
        _uiState.update {
            it.copy(editorState = it.editorState.copy(time = time, validationError = null))
        }
    }

    fun saveEditorReminder() {
        val editor = _uiState.value.editorState
        val scheduledAtMillis = DateTimeUtils.toEpochMillis(editor.date, editor.time)
        val validation = saveReminderUseCase.validate(editor.title, scheduledAtMillis)
        if (validation is ValidationResult.Invalid) {
            _uiState.update {
                it.copy(editorState = it.editorState.copy(validationError = validation.message))
            }
            return
        }

        viewModelScope.launch {
            val reminder = Reminder(
                id = editor.editingId,
                title = editor.title.trim(),
                description = editor.description.trim(),
                scheduledAtMillis = scheduledAtMillis,
                isCompleted = false
            )
            saveReminderUseCase(reminder)
                .onSuccess { savedId ->
                    notificationHelper.scheduleReminderNotification(reminder.copy(id = savedId))
                    _uiState.update {
                        it.copy(
                            selectedTab = ReminderFilterTab.UPCOMING,
                            editorState = ReminderEditorState(isOpen = false)
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            editorState = it.editorState.copy(
                                validationError = throwable.message ?: "Unable to save reminder."
                            )
                        )
                    }
                }
        }
    }

    fun toggleCompleted(reminder: Reminder) {
        val targetCompleted = !reminder.isCompleted
        viewModelScope.launch {
            runCatching {
                reminderRepository.setReminderCompleted(reminder.id, targetCompleted)
                if (targetCompleted) {
                    notificationHelper.cancelReminderNotification(reminder.id)
                } else {
                    notificationHelper.scheduleReminderNotification(reminder.copy(isCompleted = false))
                }
            }.onFailure { throwable ->
                CareTrackLogger.e(TAG, "Failed to toggle reminder id=${reminder.id}", throwable)
            }
        }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch {
            runCatching {
                reminderRepository.deleteReminder(id)
                notificationHelper.cancelReminderNotification(id)
            }.onFailure { throwable ->
                CareTrackLogger.e(TAG, "Failed to delete reminder id=$id", throwable)
            }
        }
    }

    companion object {
        private const val TAG = "RemindersViewModel"
    }
}
