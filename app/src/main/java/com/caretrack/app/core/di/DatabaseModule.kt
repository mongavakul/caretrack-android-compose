package com.caretrack.app.core.di

import android.content.Context
import androidx.room.Room
import com.caretrack.app.core.database.CareTrackDatabase
import com.caretrack.app.core.database.dao.ActivityRecordDao
import com.caretrack.app.core.database.dao.HealthReadingDao
import com.caretrack.app.core.database.dao.ReminderDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideCareTrackDatabase(
        @ApplicationContext context: Context
    ): CareTrackDatabase {
        return Room.databaseBuilder(
            context,
            CareTrackDatabase::class.java,
            CareTrackDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideHealthReadingDao(database: CareTrackDatabase): HealthReadingDao =
        database.healthReadingDao()

    @Provides
    fun provideReminderDao(database: CareTrackDatabase): ReminderDao =
        database.reminderDao()

    @Provides
    fun provideActivityRecordDao(database: CareTrackDatabase): ActivityRecordDao =
        database.activityRecordDao()
}
