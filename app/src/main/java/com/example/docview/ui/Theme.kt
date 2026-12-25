package com.example.docview.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    secondary = Color(0xFFCC8BF0),
    error = Color(0xFFF48FB1),
    surface = Color(0xFF1B1B1F),
    background = Color(0xFF121214),
    onPrimary = Color(0xFF000000),
    onSecondary = Color(0xFF000000),
    onError = Color(0xFF000000),
    outline = Color(0xFF4A4A50)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3A7BD5),
    secondary = Color(0xFF9B5DE5),
    error = Color(0xFFB3261E),
    outline = Color(0xFFB0B0B0)
)

@Composable
fun DocViewTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
