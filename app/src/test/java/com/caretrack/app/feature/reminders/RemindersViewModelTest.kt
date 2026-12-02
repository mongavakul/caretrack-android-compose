package com.caretrack.app.feature.reminders

import com.caretrack.app.core.notification.ReminderNotifier
import com.caretrack.app.domain.model.Reminder
import com.caretrack.app.domain.usecase.SaveReminderUseCase
import com.caretrack.app.testing.FakeReminderRepository
import com.caretrack.app.testing.MainDispatcherRule
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RemindersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeReminderNotifier : ReminderNotifier {
        var scheduledCount = 0
        var cancelledCount = 0
        override fun scheduleReminderNotification(reminder: Reminder) {
            scheduledCount++
        }

        override fun cancelReminderNotification(reminderId: Long) {
            cancelledCount++
        }
    }

    @Test
    fun `create, complete, and delete reminder updates state accurately`() = runTest {
        val repository = FakeReminderRepository()
        val notifier = FakeReminderNotifier()
        val viewModel = RemindersViewModel(
            reminderRepository = repository,
            saveReminderUseCase = SaveReminderUseCase(repository),
            notificationHelper = notifier
        )

        // Create reminder
        viewModel.openAddEditor()
        viewModel.updateEditorTitle("Take Evening BP")
        viewModel.updateEditorDescription("Quiet seated measurement")
        viewModel.saveEditorReminder()

        assertThat(viewModel.uiState.value.editorState.isOpen).isFalse()
        assertThat(viewModel.uiState.value.upcomingReminders).hasSize(1)
        assertThat(notifier.scheduledCount).isEqualTo(1)
        val created = viewModel.uiState.value.upcomingReminders.first()
        assertThat(created.title).isEqualTo("Take Evening BP")

        // Complete reminder
        viewModel.toggleCompleted(created)
        assertThat(viewModel.uiState.value.upcomingReminders).isEmpty()
        assertThat(viewModel.uiState.value.completedReminders).hasSize(1)
        assertThat(viewModel.uiState.value.completedReminders.first().isCompleted).isTrue()
        assertThat(notifier.cancelledCount).isEqualTo(1)

        // Delete reminder
        viewModel.deleteReminder(created.id)
        assertThat(viewModel.uiState.value.upcomingReminders).isEmpty()
        assertThat(viewModel.uiState.value.completedReminders).isEmpty()
        assertThat(notifier.cancelledCount).isEqualTo(2)
    }

    @Test
    fun `empty reminder title sets validation error`() = runTest {
        val repository = FakeReminderRepository()
        val viewModel = RemindersViewModel(
            reminderRepository = repository,
            saveReminderUseCase = SaveReminderUseCase(repository),
            notificationHelper = FakeReminderNotifier()
        )

        viewModel.openAddEditor()
        viewModel.updateEditorTitle("   ")
        viewModel.saveEditorReminder()

        assertThat(viewModel.uiState.value.editorState.isOpen).isTrue()
        assertThat(viewModel.uiState.value.editorState.validationError).contains("cannot be empty")
    }
}
