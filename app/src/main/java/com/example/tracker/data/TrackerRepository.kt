package com.example.tracker.data

import com.example.tracker.model.DailyResponse
import com.example.tracker.model.Response
import com.example.tracker.model.TrackerSettings
import com.example.tracker.model.TrackerWithResponses
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class TrackerRepository(private val database: TrackerDatabase) {
    private val dao = database.trackerDao()
    fun observeTrackersWithResponses(): Flow<List<TrackerWithResponses>> =
        combine(dao.observeTrackers(), dao.observeAllResponses()) { trackerEntities, responseEntities ->
            val allResponses = responseEntities.map(DailyResponseEntity::toModel)
            trackerEntities.map { entity ->
                val tracker = entity.toModel()
                TrackerWithResponses(
                    tracker = tracker,
                    responses = allResponses.filter { it.trackerId == tracker.id }
                )
            }
        }

    suspend fun createTracker(settings: TrackerSettings): Long {
        val clean = settings.cleanedOrNull() ?: return -1L
        return dao.insertTracker(
            TrackerEntity(
                name = clean.name,
                positiveText = clean.positiveText,
                negativeText = clean.negativeText,
                mode = clean.mode.name,
                polarity = clean.polarity.name,
                notificationEnabled = clean.notificationEnabled,
                notificationHour = clean.notificationHour,
                notificationMinute = clean.notificationMinute,
                threshold1Days = clean.threshold1Days,
                threshold2Days = clean.threshold2Days,
                threshold3Days = clean.threshold3Days,
                binaryThresholdDays = clean.binaryThresholdDays,
                daysSinceText = clean.daysSinceText,
                displayOrder = dao.countTrackers(),
                createdOnEpochDay = LocalDate.now().toEpochDay()
            )
        )
    }

    suspend fun updateTracker(trackerId: Long, settings: TrackerSettings) {
        val clean = settings.cleanedOrNull() ?: return
        val existing = dao.getTrackerById(trackerId) ?: return
        dao.updateTracker(
            existing.copy(
                name = clean.name,
                positiveText = clean.positiveText,
                negativeText = clean.negativeText,
                mode = clean.mode.name,
                polarity = clean.polarity.name,
                notificationEnabled = clean.notificationEnabled,
                notificationHour = clean.notificationHour,
                notificationMinute = clean.notificationMinute,
                threshold1Days = clean.threshold1Days,
                threshold2Days = clean.threshold2Days,
                threshold3Days = clean.threshold3Days,
                binaryThresholdDays = clean.binaryThresholdDays,
                daysSinceText = clean.daysSinceText
            )
        )
    }

    suspend fun deleteTracker(trackerId: Long) {
        dao.deleteTracker(trackerId)
        // The FK cascade removes child responses; VACUUM also returns unused pages to storage.
        database.compactAfterTrackerDeletion()
    }

    suspend fun recordResponse(trackerId: Long, date: LocalDate, response: Response) {
        dao.saveDailyResponse(
            DailyResponseEntity(
                trackerId = trackerId,
                dateEpochDay = date.toEpochDay(),
                response = response.name
            )
        )
    }

    suspend fun clearResponse(trackerId: Long, date: LocalDate) {
        dao.clearDailyResponse(trackerId, date.toEpochDay())
    }

    suspend fun reorderTrackers(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id -> dao.updateDisplayOrder(id, index) }
    }

    private fun TrackerSettings.cleanedOrNull(): TrackerSettings? {
        val cleanName = name.trim()
        val cleanPositive = positiveText.trim()
        val cleanNegative = negativeText.trim()
        val cleanDaysSinceText = daysSinceText.trim()
        if (cleanName.isEmpty() || cleanPositive.isEmpty() || cleanNegative.isEmpty() ||
            cleanDaysSinceText.isEmpty()
        ) return null
        return copy(
            name = cleanName,
            positiveText = cleanPositive,
            negativeText = cleanNegative,
            daysSinceText = cleanDaysSinceText,
            notificationHour = notificationHour.coerceIn(0, 23),
            notificationMinute = notificationMinute.coerceIn(0, 59),
            threshold1Days = threshold1Days.coerceAtLeast(0),
            threshold2Days = threshold2Days.coerceAtLeast(threshold1Days),
            threshold3Days = threshold3Days.coerceAtLeast(threshold2Days),
            // Binary mode always changes state immediately after day zero; no user threshold.
            binaryThresholdDays = 0
        )
    }
}
