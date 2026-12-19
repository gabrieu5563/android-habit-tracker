package com.example.tracker.ui.theme

import androidx.compose.ui.graphics.Color

/** Single source of truth for the app palette, including calendar cells. */
object TrackerColors {
    val background = Color(0xFF101418)
    val surface = Color(0xFF171D23)
    val surfaceVariant = Color(0xFF26313A)
    val calendarEmpty = Color(0xFF3A4652)
    val primary = Color(0xFF9CCBFF)
    val secondary = Color(0xFFB7C9E2)
    val tertiary = Color(0xFFE6B5D5)
    val onSurface = Color(0xFFE3E8EF)
    val onSurfaceVariant = Color(0xFFB8C2CC)

    val calendarGradient = listOf(
        Color(0xFFD94B4B),
        Color(0xFFE78B38),
        Color(0xFFE5C94A),
        Color(0xFF67A66D),
        Color(0xFF286442)
    )
    val calendarBinary = listOf(Color(0xFFD94B4B), Color(0xFF67A66D))
}
