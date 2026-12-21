package com.example.tracker.logic

import com.example.tracker.model.CalendarMode
import com.example.tracker.model.CalendarRange
import com.example.tracker.model.DailyResponse
import com.example.tracker.model.Response
import com.example.tracker.model.Tracker
import com.example.tracker.model.TrackerPolarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class CalendarCalculatorTest {
    private val createdOn = LocalDate.of(2026, 12, 19)
    private val tracker = Tracker(
        id = 1L,
        name = "Test tracker",
        positiveText = "Yes",
        negativeText = "No",
        mode = CalendarMode.GRADIENT,
        polarity = TrackerPolarity.NEGATIVE,
        createdOn = createdOn,
        displayOrder = 0,
        notificationEnabled = false,
        notificationHour = 20,
        notificationMinute = 0,
        threshold1Days = 1,
        threshold2Days = 3,
        threshold3Days = 7,
        binaryThresholdDays = 1
    )

    @Test
    fun `month to date covers the past 31 days including today`() {
        val today = LocalDate.of(2026, 12, 19)

        val range = CalendarCalculator.rangeFor(CalendarRange.MONTH_TO_DATE, today)

        assertEquals(LocalDate.of(2026, 11, 19), range.start)
        assertEquals(today, range.endInclusive)
        assertEquals(31, java.time.temporal.ChronoUnit.DAYS.between(range.start, range.endInclusive).toInt() + 1)
    }

    @Test
    fun `current month covers the complete calendar month`() {
        val today = LocalDate.of(2026, 12, 19)

        val range = CalendarCalculator.rangeFor(CalendarRange.CURRENT_MONTH, today)

        assertEquals(LocalDate.of(2026, 12, 1), range.start)
        assertEquals(LocalDate.of(2026, 12, 31), range.endInclusive)
    }

    @Test
    fun `backfilled responses before tracker creation are included`() {
        val historicalDate = createdOn.minusDays(2)
        val responses = listOf(
            DailyResponse(1L, historicalDate, Response.NEGATIVE)
        )

        val states = CalendarCalculator.calculate(
            tracker = tracker,
            responses = responses,
            range = createdOn.minusDays(3)..createdOn
        )

        val historicalState = states.first { it.date == historicalDate }
        assertEquals(Response.NEGATIVE, historicalState.response)
        assertNotNull(historicalState.bucketIndex)
        assertEquals(0, historicalState.daysSinceTrackedResponse)
    }

    @Test
    fun `later answered days use the latest tracked response and unanswered days stay grey`() {
        val firstDate = createdOn.minusDays(2)
        val trackedEventDate = createdOn.minusDays(1)
        val laterAnsweredDate = createdOn.plusDays(1)
        val responses = listOf(
            DailyResponse(1L, firstDate, Response.POSITIVE),
            DailyResponse(1L, trackedEventDate, Response.NEGATIVE),
            DailyResponse(1L, laterAnsweredDate, Response.POSITIVE)
        )

        val states = CalendarCalculator.calculate(
            tracker = tracker,
            responses = responses,
            range = firstDate..createdOn.plusDays(2)
        ).associateBy { it.date }

        val laterState = states.getValue(laterAnsweredDate)
        assertEquals(2, laterState.daysSinceTrackedResponse)
        assertEquals(2, laterState.bucketIndex)

        val unansweredState = states.getValue(createdOn)
        assertNull(unansweredState.response)
        assertNull(unansweredState.daysSinceTrackedResponse)
        assertNull(unansweredState.bucketIndex)
    }

    @Test
    fun `tracked response before selected range is used as the starting event`() {
        val trackedEventDate = createdOn.minusDays(5)
        val visibleAnsweredDate = createdOn.plusDays(2)
        val responses = listOf(
            DailyResponse(1L, trackedEventDate, Response.NEGATIVE),
            DailyResponse(1L, visibleAnsweredDate, Response.POSITIVE)
        )

        val states = CalendarCalculator.calculate(
            tracker = tracker,
            responses = responses,
            range = createdOn..createdOn.plusDays(3)
        )

        val visibleState = states.first { it.date == visibleAnsweredDate }
        assertEquals(7, visibleState.daysSinceTrackedResponse)
        assertEquals(3, visibleState.bucketIndex)
    }

    @Test
    fun `first positive answer is not mistaken for a negative event`() {
        val binaryTracker = tracker.copy(
            mode = CalendarMode.BINARY,
            polarity = TrackerPolarity.NEGATIVE,
            binaryThresholdDays = 7
        )
        val states = CalendarCalculator.calculate(
            tracker = binaryTracker,
            responses = listOf(DailyResponse(1L, createdOn, Response.POSITIVE)),
            range = createdOn..createdOn
        )

        val state = states.single()
        assertEquals(Response.POSITIVE, state.response)
        assertNull(state.daysSinceTrackedResponse)
        assertEquals(1, state.bucketIndex)
    }

    @Test
    fun `binary mode changes after day zero without another negative tracked response`() {
        val binaryTracker = tracker.copy(
            mode = CalendarMode.BINARY,
            polarity = TrackerPolarity.NEGATIVE,
            binaryThresholdDays = 0
        )
        val date0 = createdOn
        val date1 = createdOn.plusDays(1)
        val date2 = createdOn.plusDays(2)
        val responses = listOf(
            DailyResponse(1L, date0, Response.NEGATIVE),
            DailyResponse(1L, date1, Response.POSITIVE),
            DailyResponse(1L, date2, Response.POSITIVE)
        )

        val states = CalendarCalculator.calculate(
            tracker = binaryTracker,
            responses = responses,
            range = date0..date2
        ).associateBy { it.date }

        assertEquals(0, states.getValue(date0).bucketIndex)
        assertEquals(1, states.getValue(date1).bucketIndex)
        assertEquals(1, states.getValue(date2).bucketIndex)
    }

    @Test
    fun `positive polarity with no positive event uses the stale bucket`() {
        val binaryTracker = tracker.copy(
            mode = CalendarMode.BINARY,
            polarity = TrackerPolarity.POSITIVE,
            binaryThresholdDays = 0
        )
        val state = CalendarCalculator.calculate(
            tracker = binaryTracker,
            responses = listOf(DailyResponse(1L, createdOn, Response.NEGATIVE)),
            range = createdOn..createdOn
        ).single()

        assertNull(state.daysSinceTrackedResponse)
        assertEquals(1, state.bucketIndex)
        // CalendarGrid reverses bucket 1 to red for POSITIVE polarity.
    }

    @Test
    fun `binary mode reverses the palette direction when positive responses are tracked`() {
        val binaryTracker = tracker.copy(
            mode = CalendarMode.BINARY,
            polarity = TrackerPolarity.POSITIVE,
            binaryThresholdDays = 0
        )
        val eventDate = createdOn
        val laterDate = createdOn.plusDays(1)
        val responses = listOf(
            DailyResponse(1L, eventDate, Response.POSITIVE),
            DailyResponse(1L, laterDate, Response.NEGATIVE)
        )

        val states = CalendarCalculator.calculate(
            tracker = binaryTracker,
            responses = responses,
            range = eventDate..laterDate
        ).associateBy { it.date }

        assertEquals(0, states.getValue(eventDate).bucketIndex)
        assertEquals(1, states.getValue(laterDate).bucketIndex)
        // CalendarGrid reverses these two bucket indices for POSITIVE polarity:
        // the tracked event is green and a stale streak is red.
    }

    @Test
    fun `responses belonging to another tracker are ignored`() {
        val date = createdOn.minusDays(1)
        val responses = listOf(
            DailyResponse(99L, date, Response.NEGATIVE)
        )

        val states = CalendarCalculator.calculate(
            tracker = tracker,
            responses = responses,
            range = date..createdOn
        )

        val state = states.first { it.date == date }
        assertNull(state.response)
        assertNull(state.bucketIndex)
    }
}
