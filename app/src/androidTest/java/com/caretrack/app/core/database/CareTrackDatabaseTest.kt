package com.caretrack.app.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caretrack.app.core.database.entity.HealthReadingEntity
import com.caretrack.app.core.database.entity.ReminderEntity
import com.caretrack.app.domain.model.MetricType
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CareTrackDatabaseTest {

    private lateinit var database: CareTrackDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, CareTrackDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndQueryHealthReadingAndReminderPersistsInRoom() = runTest {
        val readingDao = database.healthReadingDao()
        val reminderDao = database.reminderDao()

        val readingId = readingDao.insert(
            HealthReadingEntity(
                metricType = MetricType.BLOOD_PRESSURE,
                primaryValue = 118.0,
                secondaryValue = 76.0,
                timestampMillis = 1_700_000_000_000L,
                notes = "Room test"
            )
        )
        val loadedReading = readingDao.getById(readingId)
        assertThat(loadedReading?.primaryValue).isEqualTo(118.0)
        assertThat(loadedReading?.secondaryValue).isEqualTo(76.0)

        val reminderId = reminderDao.insert(
            ReminderEntity(
                title = "Room Reminder",
                description = "Check pulse",
                scheduledAtMillis = 1_700_000_100_000L,
                isCompleted = false,
                createdAtMillis = 1_700_000_000_000L
            )
        )
        assertThat(reminderDao.observeUpcoming().first()).hasSize(1)

        reminderDao.updateCompletion(reminderId, completed = true, completedAtMillis = 1_700_000_050_000L)
        assertThat(reminderDao.observeUpcoming().first()).isEmpty()
        assertThat(reminderDao.observeCompleted().first()).hasSize(1)
    }
}
