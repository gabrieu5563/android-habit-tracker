package com.example.tracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [TrackerEntity::class, DailyResponseEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TrackerDatabase : RoomDatabase() {
    abstract fun trackerDao(): TrackerDao

    /** Reclaims free SQLite pages after a tracker and its cascading response rows are deleted. */
    suspend fun compactAfterTrackerDeletion() = withContext(Dispatchers.IO) {
        runCatching {
            openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { }
        }
        runCatching {
            openHelper.writableDatabase.execSQL("VACUUM")
        }
        Unit
    }

    companion object {
        @Volatile
        private var INSTANCE: TrackerDatabase? = null

        fun getInstance(context: Context): TrackerDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrackerDatabase::class.java,
                    "tracker-database"
                ).build().also { INSTANCE = it }
            }
    }
}
