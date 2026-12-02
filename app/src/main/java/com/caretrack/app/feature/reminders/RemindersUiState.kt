package com.caretrack.app.feature.reminders

import androidx.compose.runtime.Immutable
import com.caretrack.app.domain.model.Reminder
import java.time.LocalDate
import java.time.LocalTime

enum class ReminderFilterTab(val label: String) {
    UPCOMING("Upcoming"),
    COMPLETED("Completed")
}

@Immutable
data class ReminderEditorState(
    val isOpen: Boolean = false,
    val editingId: Long = 0L,
    val title: String = "",
    val description: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now().plusHours(1).withSecond(0).withNano(0),
    val validationError: String? = null
)

@Immutable
data class RemindersUiState(
    val isLoading: Boolean = true,
    val selectedTab: ReminderFilterTab = ReminderFilterTab.UPCOMING,
    val upcomingReminders: List<Reminder> = emptyList(),
    val completedReminders: List<Reminder> = emptyList(),
    val editorState: ReminderEditorState = ReminderEditorState(),
    val errorMessage: String? = null
)
