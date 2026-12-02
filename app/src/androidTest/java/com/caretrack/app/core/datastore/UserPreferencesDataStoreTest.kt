package com.caretrack.app.core.datastore

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.caretrack.app.domain.model.AppThemeMode
import com.caretrack.app.domain.model.NotificationPreferences
import com.caretrack.app.domain.model.UserProfile
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserPreferencesDataStoreTest {

    @Test
    fun profileThemeAndNotificationsPersistInDataStore() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dataStore = UserPreferencesDataStore(context)

        val updatedProfile = UserProfile(name = "Test Patient", email = "patient@caretrack.dev", age = 29)
        dataStore.updateProfile(updatedProfile)
        dataStore.updateThemeMode(AppThemeMode.DARK)
        dataStore.updateNotificationPreferences(
            NotificationPreferences(remindersEnabled = false, dailyCheckInEnabled = true)
        )

        val loaded = dataStore.preferencesFlow.first()
        assertThat(loaded.profile).isEqualTo(updatedProfile)
        assertThat(loaded.themeMode).isEqualTo(AppThemeMode.DARK)
        assertThat(loaded.notifications.remindersEnabled).isFalse()
        assertThat(loaded.notifications.dailyCheckInEnabled).isTrue()
    }
}
