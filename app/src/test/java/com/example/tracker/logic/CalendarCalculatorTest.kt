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
    fun `backfilled responses before tracker creation are included`() {
        val historicalDate = createdOn.minusDays(2)
        val responses = listOf(
            DailyResponse(1L, historicalDate, Response.POSITIVE)
        )

        val states = CalendarCalculator.calculate(
            tracker = tracker,
            responses = responses,
            range = createdOn.minusDays(3)..createdOn
        )

        val historicalState = states.first { it.date == historicalDate }
        assertEquals(Response.POSITIVE, historicalState.response)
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
