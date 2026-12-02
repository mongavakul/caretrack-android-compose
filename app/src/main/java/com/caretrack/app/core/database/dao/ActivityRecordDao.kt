package com.caretrack.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.caretrack.app.core.database.entity.ActivityRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityRecordDao {
    @Query("SELECT * FROM activity_records ORDER BY epochDay ASC LIMIT 7")
    fun observeWeekly(): Flow<List<ActivityRecordEntity>>

    @Query("SELECT COUNT(*) FROM activity_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<ActivityRecordEntity>)
}
