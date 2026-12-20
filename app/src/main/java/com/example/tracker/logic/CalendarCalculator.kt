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
            // YTD is the rolling year ending today, including today.
            CalendarRange.YEAR_TO_DATE -> today.minusYears(1)..today
            // MTD is the complete calendar month containing today.
            CalendarRange.MONTH_TO_DATE -> {
                val first = today.withDayOfMonth(1)
                first..first.with(TemporalAdjusters.lastDayOfMonth())
            }
            CalendarRange.CURRENT_MONTH -> {
                val first = today.withDayOfMonth(1)
                first..first.with(TemporalAdjusters.lastDayOfMonth())
            }
            CalendarRange.CURRENT_YEAR -> {
                val first = LocalDate.of(today.year, 1, 1)
                first..LocalDate.of(today.year, 12, 31)
            }
        }

    /**
     * Calculate colour buckets for dates with an explicit saved response.
     * Unanswered dates remain null/grey and do not reset the tracked-event clock.
     *
     * Historical responses can be entered before a tracker is created. The
     * visible range is therefore not truncated at tracker.createdOn. Only an
     * actual response matching tracker.trackedResponse resets the event clock;
     * tracker creation itself is not treated as a tracked event.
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

        // A selected month/year must remember the latest tracked event before the
        // visible range. Do not substitute tracker.createdOn when there has never
        // been a tracked event: creation is not itself a response. Treating it as
        // one made every first answer look like a just-reset event (red in the
        // default NEGATIVE polarity), even when the answer was the opposite choice.
        var lastTrackedDate = responseByDate.values
            .asSequence()
            .filter { it.date.isBefore(start) && it.response == tracker.trackedResponse }
            .maxByOrNull { it.date }
            ?.date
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
                // When there has never been a matching event, its age is undefined.
                // Use the stale/no-event bucket without pretending tracker creation
                // was a tracked response. This gives NEGATIVE polarity its clear
                // color and POSITIVE polarity its stale color.
                val daysSince = lastTrackedDate?.let {
                    ChronoUnit.DAYS.between(it, date).toInt().coerceAtLeast(0)
                }
                val bucket = daysSince?.let { bucketFor(tracker, it) }
                    ?: bucketForNoTrackedEvent(tracker)
                result += CalendarDayState(
                    date = date,
                    response = response,
                    daysSinceTrackedResponse = daysSince,
                    bucketIndex = bucket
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

    private fun bucketForNoTrackedEvent(tracker: Tracker): Int = when (tracker.mode) {
        CalendarMode.BINARY -> 1
        CalendarMode.GRADIENT -> 4
    }

    private fun bucketFor(tracker: Tracker, daysSince: Int): Int = when (tracker.mode) {
        CalendarMode.BINARY -> if (daysSince == 0) 0 else 1
        CalendarMode.GRADIENT -> when {
            daysSince <= 0 -> 0
            daysSince <= tracker.threshold1Days.coerceAtLeast(0) -> 1
            daysSince <= tracker.threshold2Days.coerceAtLeast(tracker.threshold1Days) -> 2
            daysSince <= tracker.threshold3Days.coerceAtLeast(tracker.threshold2Days) -> 3
            else -> 4
        }
    }
}
