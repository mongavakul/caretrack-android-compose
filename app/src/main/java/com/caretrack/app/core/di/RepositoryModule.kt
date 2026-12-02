package com.caretrack.app.core.di

import com.caretrack.app.core.notification.ReminderNotificationHelper
import com.caretrack.app.core.notification.ReminderNotifier
import com.caretrack.app.data.repository.ActivityRepositoryImpl
import com.caretrack.app.data.repository.HealthReadingRepositoryImpl
import com.caretrack.app.data.repository.ReminderRepositoryImpl
import com.caretrack.app.data.repository.UserPreferencesRepositoryImpl
import com.caretrack.app.data.source.ActivityDataSource
import com.caretrack.app.data.source.MockActivityDataSource
import com.caretrack.app.domain.repository.ActivityRepository
import com.caretrack.app.domain.repository.HealthReadingRepository
import com.caretrack.app.domain.repository.ReminderRepository
import com.caretrack.app.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHealthReadingRepository(
        impl: HealthReadingRepositoryImpl
    ): HealthReadingRepository

    @Binds
    @Singleton
    abstract fun bindReminderRepository(
        impl: ReminderRepositoryImpl
    ): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindActivityRepository(
        impl: ActivityRepositoryImpl
    ): ActivityRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindActivityDataSource(
        impl: MockActivityDataSource
    ): ActivityDataSource

    @Binds
    @Singleton
    abstract fun bindReminderNotifier(
        impl: ReminderNotificationHelper
    ): ReminderNotifier
}
