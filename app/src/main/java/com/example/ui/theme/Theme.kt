package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Warm paper light scheme (Standard representation)
private val LightColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    secondary = AccentSage,
    tertiary = AccentPink,
    background = BgWarm,
    surface = SurfaceWarm,
    onPrimary = Color.White,
    onSecondary = TextPrimaryWarm,
    onTertiary = TextPrimaryWarm,
    onBackground = TextPrimaryWarm,
    onSurface = TextPrimaryWarm,
    surfaceVariant = BgWarm,
    onSurfaceVariant = TextSecondaryWarm,
    outline = BorderWarm
)

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = Color(0xFF1C1A17), // Cozy dark warm paper
    surface = Color(0xFF282521),
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFFEDE7DF),
    onSurface = Color(0xFFEDE7DF),
    surfaceVariant = Color(0xFF1C1A17),
    onSurfaceVariant = Color(0xFFC7BCB0),
    outline = Color(0xFF3D372E)
)

@Composable
fun VietMoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

