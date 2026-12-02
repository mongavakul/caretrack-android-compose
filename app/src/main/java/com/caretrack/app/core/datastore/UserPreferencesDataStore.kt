package com.caretrack.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.caretrack.app.domain.model.AppThemeMode
import com.caretrack.app.domain.model.NotificationPreferences
import com.caretrack.app.domain.model.UserPreferences
import com.caretrack.app.domain.model.UserProfile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.careTrackDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "caretrack_preferences"
)

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore: DataStore<Preferences> get() = context.careTrackDataStore

    val preferencesFlow: Flow<UserPreferences> = dataStore.data.map { prefs ->
        val themeName = prefs[KEY_THEME_MODE] ?: AppThemeMode.SYSTEM.name
        val themeMode = runCatching { AppThemeMode.valueOf(themeName) }
            .getOrDefault(AppThemeMode.SYSTEM)

        UserPreferences(
            profile = UserProfile(
                name = prefs[KEY_USER_NAME] ?: "Alex Morgan",
                email = prefs[KEY_USER_EMAIL] ?: "alex.morgan@caretrack.demo",
                age = prefs[KEY_USER_AGE] ?: 34
            ),
            themeMode = themeMode,
            notifications = NotificationPreferences(
                remindersEnabled = prefs[KEY_REMINDERS_ENABLED] ?: true,
                dailyCheckInEnabled = prefs[KEY_DAILY_CHECKIN_ENABLED] ?: true
            )
        )
    }

    suspend fun updateProfile(profile: UserProfile) {
        dataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = profile.name.trim()
            prefs[KEY_USER_EMAIL] = profile.email.trim()
            prefs[KEY_USER_AGE] = profile.age
        }
    }

    suspend fun updateThemeMode(themeMode: AppThemeMode) {
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateNotificationPreferences(notifications: NotificationPreferences) {
        dataStore.edit { prefs ->
            prefs[KEY_REMINDERS_ENABLED] = notifications.remindersEnabled
            prefs[KEY_DAILY_CHECKIN_ENABLED] = notifications.dailyCheckInEnabled
        }
    }

    suspend fun isInitialSeedCompleted(): Boolean {
        return dataStore.data.map { prefs ->
            prefs[KEY_INITIAL_SEED_COMPLETED] ?: false
        }.first()
    }

    suspend fun markInitialSeedCompleted() {
        dataStore.edit { prefs ->
            prefs[KEY_INITIAL_SEED_COMPLETED] = true
        }
    }

    private companion object {
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        val KEY_USER_AGE = intPreferencesKey("user_age")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val KEY_DAILY_CHECKIN_ENABLED = booleanPreferencesKey("daily_checkin_enabled")
        val KEY_INITIAL_SEED_COMPLETED = booleanPreferencesKey("initial_seed_completed")
    }
}
