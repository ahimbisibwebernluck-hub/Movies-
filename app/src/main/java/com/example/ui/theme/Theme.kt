package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BenksDarkColorScheme = darkColorScheme(
    primary = CinemaGold,
    onPrimary = CinemaOnGold,
    primaryContainer = CinemaGoldDark,
    onPrimaryContainer = CinemaObsidian,
    secondary = CinemaCrimson,
    onSecondary = CinemaTextPrimary,
    secondaryContainer = CinemaSurfaceBright,
    onSecondaryContainer = CinemaTextPrimary,
    tertiary = CinemaTeal,
    onTertiary = CinemaObsidian,
    background = CinemaObsidian,
    onBackground = CinemaTextPrimary,
    surface = CinemaSurface,
    onSurface = CinemaTextPrimary,
    surfaceVariant = CinemaSurfaceElevated,
    onSurfaceVariant = CinemaTextSecondary,
    outline = CinemaOutline,
    outlineVariant = CinemaSurfaceBright,
    error = CinemaError,
    onError = CinemaTextPrimary
)

val BenksShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BenksTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BenksDarkColorScheme,
        typography = Typography,
        shapes = BenksShapes,
        content = content
    )
}
