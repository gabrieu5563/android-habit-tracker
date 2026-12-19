package com.example.tracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackerDao {
    @Query("SELECT * FROM trackers ORDER BY displayOrder ASC, id ASC")
    fun observeTrackers(): Flow<List<TrackerEntity>>

    @Query("SELECT * FROM daily_responses ORDER BY dateEpochDay ASC")
    fun observeAllResponses(): Flow<List<DailyResponseEntity>>

    @Query("SELECT * FROM trackers ORDER BY displayOrder ASC, id ASC")
    suspend fun getAllTrackers(): List<TrackerEntity>

    @Query("SELECT * FROM trackers WHERE id = :trackerId LIMIT 1")
    suspend fun getTrackerById(trackerId: Long): TrackerEntity?

    @Query("SELECT * FROM daily_responses WHERE trackerId = :trackerId AND dateEpochDay = :dateEpochDay LIMIT 1")
    suspend fun getDailyResponse(trackerId: Long, dateEpochDay: Long): DailyResponseEntity?

    @Insert
    suspend fun insertTracker(tracker: TrackerEntity): Long

    @Update
    suspend fun updateTracker(tracker: TrackerEntity)

    // Room's foreign-key CASCADE removes this tracker's daily_responses rows as well.
    @Query("DELETE FROM trackers WHERE id = :trackerId")
    suspend fun deleteTracker(trackerId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDailyResponse(response: DailyResponseEntity)

    /** Atomic insert for notification actions: never replace an answer already saved for that date. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDailyResponseIfAbsent(response: DailyResponseEntity): Long

    @Query("DELETE FROM daily_responses WHERE trackerId = :trackerId AND dateEpochDay = :dateEpochDay")
    suspend fun clearDailyResponse(trackerId: Long, dateEpochDay: Long)

    @Query("UPDATE trackers SET displayOrder = :newOrder WHERE id = :trackerId")
    suspend fun updateDisplayOrder(trackerId: Long, newOrder: Int)

    @Query("SELECT COUNT(*) FROM trackers")
    suspend fun countTrackers(): Int
}
