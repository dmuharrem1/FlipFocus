package com.flipfocus.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = Alpenglow,
    onPrimary = SummitNight,
    secondary = GlacierBlue,
    onSecondary = Snow,
    tertiary = GoldenHour,
    onTertiary = SummitNight,
    background = SummitNight,
    onBackground = Snow,
    surface = SummitNight,
    onSurface = Snow,
    surfaceVariant = NightSurface,
    onSurfaceVariant = Fog,
    outline = NightOutline
)

private val LightColors = lightColorScheme(
    primary = GlacierBlue,
    onPrimary = Snow,
    secondary = Alpenglow,
    onSecondary = SummitNight,
    tertiary = GoldenHour,
    onTertiary = SummitNight,
    background = Snow,
    onBackground = SummitNight,
    surface = Snow,
    onSurface = SummitNight,
    surfaceVariant = SnowSurface,
    onSurfaceVariant = Granite,
    outline = SnowOutline
)

@Composable
fun FlipFocusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}