package com.example.tracker.logic

import com.example.tracker.model.CalendarMode
import com.example.tracker.model.CalendarRange
import com.example.tracker.model.DailyResponse
import com.example.tracker.model.Response
import com.example.tracker.model.Tracker
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/** A null bucket means the date has no saved answer and must be shown in grey. */
data class CalendarDayState(
    val date: LocalDate,
    val response: Response?,
    val daysSinceTrackedResponse: Int?,
    val bucketIndex: Int?
) {
    val isAnswered: Boolean get() = response != null
}

object CalendarCalculator {
    fun rangeFor(range: CalendarRange, today: LocalDate = LocalDate.now()): ClosedRange<LocalDate> =
        when (range) {
            CalendarRange.YEAR_TO_DATE -> LocalDate.of(today.year, 1, 1)..today
            CalendarRange.MONTH_TO_DATE -> today.withDayOfMonth(1)..today
            CalendarRange.PREVIOUS_MONTH -> {
                val first = today.withDayOfMonth(1).minusMonths(1)
                first..first.with(TemporalAdjusters.lastDayOfMonth())
            }
            CalendarRange.PREVIOUS_YEAR -> {
                val first = LocalDate.of(today.year - 1, 1, 1)
                first..LocalDate.of(today.year - 1, 12, 31)
            }
        }

    /**
     * Calculate colour buckets for dates with an explicit saved response.
     * Unanswered dates remain null/grey and do not reset the tracked-event clock.
     *
     * Historical responses can be entered after a tracker is created, so the
     * visible range must not be truncated at tracker.createdOn. When a saved
     * response predates tracker creation, use that earliest response as the
     * effective start of the tracked history. Otherwise, use tracker.createdOn.
     */
    fun calculate(
        tracker: Tracker,
        responses: List<DailyResponse>,
        range: ClosedRange<LocalDate>
    ): List<CalendarDayState> {
        val responseByDate = responses
            .asSequence()
            .filter { it.trackerId == tracker.id }
            .associateBy { it.date }

        val start = range.start
        val result = mutableListOf<CalendarDayState>()

        // If the user backfilled history before creating this tracker, that
        // earliest entry becomes the start of its timeline. This keeps those
        // entries visible and gives later responses a stable day-count origin.
        val effectiveStartDate = minOf(
            tracker.createdOn,
            responseByDate.keys.minOrNull() ?: tracker.createdOn
        )

        // A selected month/year must still remember an event before the visible range.
        // Otherwise the first visible answered days would incorrectly restart at the range boundary.
        var lastTrackedDate = responseByDate.values
            .asSequence()
            .filter { it.date.isBefore(start) && it.response == tracker.trackedResponse }
            .maxByOrNull { it.date }
            ?.date
            ?: effectiveStartDate
        var date = start
        while (!date.isAfter(range.endInclusive)) {
            val response = responseByDate[date]?.response
            if (response == tracker.trackedResponse) {
                lastTrackedDate = date
            }

            if (response == null) {
                result += CalendarDayState(
                    date = date,
                    response = null,
                    daysSinceTrackedResponse = null,
                    bucketIndex = null
                )
            } else {
                val daysSince = ChronoUnit.DAYS.between(lastTrackedDate, date).toInt().coerceAtLeast(0)
                result += CalendarDayState(
                    date = date,
                    response = response,
                    daysSinceTrackedResponse = daysSince,
                    bucketIndex = bucketFor(tracker, daysSince)
                )
            }
            date = date.plusDays(1)
        }
        return result
    }

    /** GitHub-like columns: each inner list is Monday through Sunday. */
    fun weeksForRange(range: ClosedRange<LocalDate>): List<List<LocalDate>> {
        val firstMonday = range.start.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val lastSunday = range.endInclusive.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        val weeks = mutableListOf<List<LocalDate>>()
        var weekStart = firstMonday
        while (!weekStart.isAfter(lastSunday)) {
            weeks += (0L..6L).map { weekStart.plusDays(it) }
            weekStart = weekStart.plusWeeks(1)
        }
        return weeks
    }

    private fun bucketFor(tracker: Tracker, daysSince: Int): Int = when (tracker.mode) {
        CalendarMode.BINARY -> if (daysSince <= tracker.binaryThresholdDays.coerceAtLeast(0)) 0 else 1
        CalendarMode.GRADIENT -> when {
            daysSince <= 0 -> 0
            daysSince <= tracker.threshold1Days.coerceAtLeast(0) -> 1
            daysSince <= tracker.threshold2Days.coerceAtLeast(tracker.threshold1Days) -> 2
            daysSince <= tracker.threshold3Days.coerceAtLeast(tracker.threshold2Days) -> 3
            else -> 4
        }
    }
}
