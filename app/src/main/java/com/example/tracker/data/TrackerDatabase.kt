package com.example.tracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [TrackerEntity::class, DailyResponseEntity::class],
    version = 3,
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

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE `trackers` ADD COLUMN `daysSinceText` TEXT NOT NULL DEFAULT 'last tracked response'"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE `trackers` ADD COLUMN `respondOnFollowingDay` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun getInstance(context: Context): TrackerDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TrackerDatabase::class.java,
                    "tracker-database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addMigrations(MIGRATION_2_3)
                    .build().also { INSTANCE = it }
            }
    }
}
