package com.caretrack.app.feature.dashboard

import com.caretrack.app.domain.model.ActivityRecord
import com.caretrack.app.domain.model.HealthReading
import com.caretrack.app.domain.model.MetricType
import com.caretrack.app.domain.model.Reminder
import com.caretrack.app.domain.model.UserPreferences
import com.caretrack.app.domain.model.UserProfile
import com.caretrack.app.domain.usecase.EvaluateHealthStatusUseCase
import com.caretrack.app.domain.usecase.GetDashboardSummaryUseCase
import com.caretrack.app.testing.FakeActivityRepository
import com.caretrack.app.testing.FakeHealthReadingRepository
import com.caretrack.app.testing.FakeReminderRepository
import com.caretrack.app.testing.FakeUserPreferencesRepository
import com.caretrack.app.testing.MainDispatcherRule
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `dashboard loads profile, metric snapshots, activity, and reminders`() = runTest {
        val now = System.currentTimeMillis()
        val readingRepo = FakeHealthReadingRepository(
            listOf(
                HealthReading(1L, MetricType.HEART_RATE, 72.0, timestampMillis = now),
                HealthReading(2L, MetricType.BLOOD_PRESSURE, 118.0, 76.0, timestampMillis = now - 1000),
                HealthReading(3L, MetricType.OXYGEN_SATURATION, 98.0, timestampMillis = now - 2000),
                HealthReading(4L, MetricType.WEIGHT, 71.5, timestampMillis = now - 3000)
            )
        )
        val reminderRepo = FakeReminderRepository(
            listOf(
                Reminder(1L, "Evening Check", scheduledAtMillis = now + 3600_000, isCompleted = false),
                Reminder(2L, "Morning Done", scheduledAtMillis = now - 3600_000, isCompleted = true)
            )
        )
        val activityRepo = FakeActivityRepository(
            listOf(
                ActivityRecord(1L, LocalDate.now().toEpochDay(), steps = 7650, distanceKm = 5.8, activeMinutes = 49)
            )
        )
        val prefsRepo = FakeUserPreferencesRepository(
            UserPreferences(profile = UserProfile(name = "Priya Sharma", email = "priya@example.com", age = 31))
        )

        val viewModel = DashboardViewModel(
            GetDashboardSummaryUseCase(
                healthReadingRepository = readingRepo,
                reminderRepository = reminderRepo,
                activityRepository = activityRepo,
                userPreferencesRepository = prefsRepo,
                evaluateHealthStatusUseCase = EvaluateHealthStatusUseCase()
            )
        )

        val state = viewModel.uiState.value
        assertThat(state).isInstanceOf(DashboardUiState.Success::class.java)
        val success = state as DashboardUiState.Success
        assertThat(success.userProfile.firstName).isEqualTo("Priya")
        assertThat(success.metricSnapshots).hasSize(4)
        assertThat(success.upcomingRemindersCount).isEqualTo(1)
        assertThat(success.todayActivity?.steps).isEqualTo(7650)
        assertThat(success.recentReadings).hasSize(4)
    }

    @Test
    fun `dashboard emits error state when upstream repository fails`() = runTest {
        val readingRepo = FakeHealthReadingRepository().apply {
            shouldThrowOnObserve = IllegalStateException("Database unavailable")
        }
        val viewModel = DashboardViewModel(
            GetDashboardSummaryUseCase(
                healthReadingRepository = readingRepo,
                reminderRepository = FakeReminderRepository(),
                activityRepository = FakeActivityRepository(),
                userPreferencesRepository = FakeUserPreferencesRepository(),
                evaluateHealthStatusUseCase = EvaluateHealthStatusUseCase()
            )
        )

        val state = viewModel.uiState.value
        assertThat(state).isInstanceOf(DashboardUiState.Error::class.java)
        assertThat((state as DashboardUiState.Error).message).contains("Database unavailable")
    }
}
