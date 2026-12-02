package com.caretrack.app.data.repository

import com.caretrack.app.core.datastore.UserPreferencesDataStore
import com.caretrack.app.domain.model.AppThemeMode
import com.caretrack.app.domain.model.NotificationPreferences
import com.caretrack.app.domain.model.UserPreferences
import com.caretrack.app.domain.model.UserProfile
import com.caretrack.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: UserPreferencesDataStore
) : UserPreferencesRepository {

    override fun observePreferences(): Flow<UserPreferences> = dataStore.preferencesFlow

    override suspend fun updateProfile(profile: UserProfile) {
        dataStore.updateProfile(profile)
    }

    override suspend fun updateThemeMode(themeMode: AppThemeMode) {
        dataStore.updateThemeMode(themeMode)
    }

    override suspend fun updateNotificationPreferences(preferences: NotificationPreferences) {
        dataStore.updateNotificationPreferences(preferences)
    }
}
