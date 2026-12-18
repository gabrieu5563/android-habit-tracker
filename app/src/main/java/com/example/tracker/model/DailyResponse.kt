package com.example.tracker.model

import java.time.LocalDate

data class DailyResponse(
    val trackerId: Long,
    val date: LocalDate,
    val response: Response
)

data class TrackerWithResponses(
    val tracker: Tracker,
    val responses: List<DailyResponse>
)
