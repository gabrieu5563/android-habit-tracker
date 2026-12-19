package com.example.tracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val TrackerDarkColorScheme = darkColorScheme(
    primary = TrackerColors.primary,
    secondary = TrackerColors.secondary,
    tertiary = TrackerColors.tertiary,
    background = TrackerColors.background,
    surface = TrackerColors.surface,
    surfaceVariant = TrackerColors.surfaceVariant,
    onSurface = TrackerColors.onSurface,
    onSurfaceVariant = TrackerColors.onSurfaceVariant,
    error = TrackerColors.error
)

@Composable
fun TrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TrackerDarkColorScheme,
        typography = Typography,
        content = content
    )
}
