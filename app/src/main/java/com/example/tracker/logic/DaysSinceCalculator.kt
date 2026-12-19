package com.example.tracker.logic

import com.example.tracker.model.DailyResponse
import com.example.tracker.model.Tracker
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Calculates the number of whole calendar days since the latest response selected
 * by tracker.trackedResponse. A missing matching response has no numeric age yet.
 */
object DaysSinceCalculator {
    fun calculate(
        tracker: Tracker,
        responses: List<DailyResponse>,
        today: LocalDate = LocalDate.now()
    ): Int? {
        val latestTrackedDate = responses.asSequence()
            .filter { response ->
                response.trackerId == tracker.id &&
                    response.response == tracker.trackedResponse &&
                    !response.date.isAfter(today)
            }
            .maxOfOrNull { it.date }
            ?: return null

        return ChronoUnit.DAYS.between(latestTrackedDate, today)
            .toInt()
            .coerceAtLeast(0)
    }
}
