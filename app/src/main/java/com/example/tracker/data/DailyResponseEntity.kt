package com.example.tracker.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.example.tracker.model.DailyResponse
import com.example.tracker.model.Response
import java.time.LocalDate

@Entity(
    tableName = "daily_responses",
    primaryKeys = ["trackerId", "dateEpochDay"],
    foreignKeys = [
        ForeignKey(
            entity = TrackerEntity::class,
            parentColumns = ["id"],
            childColumns = ["trackerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("trackerId")]
)
data class DailyResponseEntity(
    val trackerId: Long,
    val dateEpochDay: Long,
    val response: String
)

fun DailyResponseEntity.toModel(): DailyResponse = DailyResponse(
    trackerId = trackerId,
    date = LocalDate.ofEpochDay(dateEpochDay),
    response = runCatching { Response.valueOf(response) }.getOrDefault(Response.NEGATIVE)
)
