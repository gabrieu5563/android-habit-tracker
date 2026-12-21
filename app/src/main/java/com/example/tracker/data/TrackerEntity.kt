package com.example.tracker.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tracker.model.CalendarMode
import com.example.tracker.model.Tracker
import com.example.tracker.model.TrackerPolarity
import java.time.LocalDate

@Entity(tableName = "trackers")
data class TrackerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val positiveText: String = "Yes",
    val negativeText: String = "No",
    val mode: String = CalendarMode.GRADIENT.name,
    val polarity: String = TrackerPolarity.NEGATIVE.name,
    val createdOnEpochDay: Long = LocalDate.now().toEpochDay(),
    val displayOrder: Int = 0,
    val notificationEnabled: Boolean = false,
    val notificationHour: Int = 20,
    val notificationMinute: Int = 0,
    val threshold1Days: Int = 1,
    val threshold2Days: Int = 7,
    val threshold3Days: Int = 30,
    val binaryThresholdDays: Int = 0,
    @ColumnInfo(defaultValue = "'last tracked response'")
    val daysSinceText: String = "last tracked response",
    @ColumnInfo(defaultValue = "0")
    val respondOnFollowingDay: Boolean = false
)

fun TrackerEntity.toModel(): Tracker = Tracker(
    id = id,
    name = name,
    positiveText = positiveText,
    negativeText = negativeText,
    mode = runCatching { CalendarMode.valueOf(mode) }.getOrDefault(CalendarMode.GRADIENT),
    polarity = runCatching { TrackerPolarity.valueOf(polarity) }
        .getOrDefault(TrackerPolarity.NEGATIVE),
    createdOn = LocalDate.ofEpochDay(createdOnEpochDay),
    displayOrder = displayOrder,
    notificationEnabled = notificationEnabled,
    notificationHour = notificationHour,
    notificationMinute = notificationMinute,
    threshold1Days = threshold1Days,
    threshold2Days = threshold2Days,
    threshold3Days = threshold3Days,
    binaryThresholdDays = binaryThresholdDays,
    daysSinceText = daysSinceText.trim().ifBlank { Tracker.DEFAULT_DAYS_SINCE_TEXT },
    respondOnFollowingDay = respondOnFollowingDay
)
