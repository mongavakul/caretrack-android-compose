package com.caretrack.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.caretrack.app.core.database.dao.ActivityRecordDao
import com.caretrack.app.core.database.dao.HealthReadingDao
import com.caretrack.app.core.database.dao.ReminderDao
import com.caretrack.app.core.database.entity.ActivityRecordEntity
import com.caretrack.app.core.database.entity.HealthReadingEntity
import com.caretrack.app.core.database.entity.ReminderEntity

@Database(
    entities = [
        HealthReadingEntity::class,
        ReminderEntity::class,
        ActivityRecordEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class CareTrackDatabase : RoomDatabase() {
    abstract fun healthReadingDao(): HealthReadingDao
    abstract fun reminderDao(): ReminderDao
    abstract fun activityRecordDao(): ActivityRecordDao

    companion object {
        const val DATABASE_NAME = "caretrack.db"
    }
}
