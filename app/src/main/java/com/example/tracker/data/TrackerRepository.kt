package com.example.tracker.data

import com.example.tracker.model.CalendarMode
import com.example.tracker.model.DailyResponse
import com.example.tracker.model.TrackerWithResponses
import com.example.tracker.model.Response
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class TrackerRepository(private val dao: TrackerDao) {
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

    suspend fun createTracker(
        name: String,
        positiveText: String,
        negativeText: String,
        mode: CalendarMode
    ) {
        val cleanName = name.trim()
        val cleanPositiveText = positiveText.trim()
        val cleanNegativeText = negativeText.trim()
        if (cleanName.isEmpty() || cleanPositiveText.isEmpty() || cleanNegativeText.isEmpty()) return

        dao.insertTracker(
            TrackerEntity(
                name = cleanName,
                positiveText = cleanPositiveText,
                negativeText = cleanNegativeText,
                mode = mode.name,
                displayOrder = dao.countTrackers(),
                createdOnEpochDay = LocalDate.now().toEpochDay()
            )
        )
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
}
