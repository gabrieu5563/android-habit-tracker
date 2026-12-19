package com.example.tracker.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Single source of truth for every app-owned color.
 * Change the values here to recolor the app; palettes below reuse the same color values.
 */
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
    // Calendar colors are declared once and reused by both palettes.
    val calendarRed = Color(0xFFD94B4B)
    val calendarOrange = Color(0xFFE78B38)
    val calendarYellow = Color(0xFFE5C94A)
    val calendarGreen = Color(0xFF67A66D)
    val calendarDarkGreen = Color(0xFF286442)
    val error = calendarRed

    val calendarGradient = listOf(
        calendarRed,
        calendarOrange,
        calendarYellow,
        calendarGreen,
        calendarDarkGreen
    )
    val calendarBinary = listOf(calendarRed, calendarGreen)

    // All tracker-card controls share this subtle button treatment.
    val cardButtonBackground = surfaceVariant
    val cardButtonContent = onSurface
}
