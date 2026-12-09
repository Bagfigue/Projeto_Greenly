package com.bafigueiredo.greenly.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GreenlyColors = darkColorScheme(
    primary = Color(0xFF9BCB8D),
    onPrimary = Color(0xFF17351D),
    secondary = Color(0xFFB9D7A7),
    background = Color(0xFF101A14),
    surface = Color(0xFF1B2A20),
    surfaceVariant = Color(0xFF293B2E),
    onBackground = Color(0xFFE8F0E5),
    onSurface = Color(0xFFE8F0E5),
    onSurfaceVariant = Color(0xFFB7C8B5)
)

@Composable
fun GreenlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GreenlyColors, content = content)
}