package com.flipfocus.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MountainColors = darkColorScheme(
    primary = Sand,
    onPrimary = Ground,
    secondary = Mist,
    onSecondary = Ground,
    secondaryContainer = Color.White,
    onSecondaryContainer = Ground,
    background = Ground,
    onBackground = Color.White,
    surface = Ground,
    onSurface = Color.White,
    surfaceVariant = Pine,
    onSurfaceVariant = Mist,
    outline = GlassBorder
)

@Composable
fun FlipFocusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MountainColors,
        typography = Typography,
        content = content
    )
}