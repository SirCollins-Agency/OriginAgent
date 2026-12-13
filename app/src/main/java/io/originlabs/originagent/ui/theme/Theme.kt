package io.originlabs.originagent.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val OriginDarkScheme = darkColorScheme(
    primary = DarkOriginPalette.mint,
    onPrimary = DarkOriginPalette.textOnAccent,
    primaryContainer = DarkOriginPalette.mint.copy(alpha = 0.16f),
    onPrimaryContainer = DarkOriginPalette.mint,
    secondary = DarkOriginPalette.sky,
    onSecondary = DarkOriginPalette.textOnAccent,
    secondaryContainer = DarkOriginPalette.sky.copy(alpha = 0.16f),
    onSecondaryContainer = DarkOriginPalette.sky,
    tertiary = DarkOriginPalette.violet,
    onTertiary = DarkOriginPalette.textOnAccent,
    tertiaryContainer = DarkOriginPalette.violet.copy(alpha = 0.16f),
    onTertiaryContainer = DarkOriginPalette.violet,
    background = DarkOriginPalette.canvasTop,
    onBackground = DarkOriginPalette.text,
    surface = DarkOriginPalette.surface,
    onSurface = DarkOriginPalette.text,
    surfaceVariant = DarkOriginPalette.surfaceRaised,
    onSurfaceVariant = DarkOriginPalette.textSecondary,
    surfaceContainerLowest = DarkOriginPalette.surfaceSunken,
    surfaceContainerLow = DarkOriginPalette.surface,
    surfaceContainer = DarkOriginPalette.surfaceRaised,
    surfaceContainerHigh = DarkOriginPalette.surfaceRaised,
    surfaceContainerHighest = DarkOriginPalette.surfaceRaised,
    outline = DarkOriginPalette.line,
    outlineVariant = DarkOriginPalette.lineSoft,
    error = DarkOriginPalette.rose,
    onError = DarkOriginPalette.canvasTop,
)

private val OriginLightScheme = lightColorScheme(
    primary = LightOriginPalette.mint,
    onPrimary = LightOriginPalette.textOnAccent,
    primaryContainer = LightOriginPalette.mint.copy(alpha = 0.12f),
    onPrimaryContainer = LightOriginPalette.mint,
    secondary = LightOriginPalette.sky,
    onSecondary = LightOriginPalette.textOnAccent,
    secondaryContainer = LightOriginPalette.sky.copy(alpha = 0.12f),
    onSecondaryContainer = LightOriginPalette.sky,
    tertiary = LightOriginPalette.violet,
    onTertiary = LightOriginPalette.textOnAccent,
    tertiaryContainer = LightOriginPalette.violet.copy(alpha = 0.12f),
    onTertiaryContainer = LightOriginPalette.violet,
    background = LightOriginPalette.canvasTop,
    onBackground = LightOriginPalette.text,
    surface = LightOriginPalette.surface,
    onSurface = LightOriginPalette.text,
    surfaceVariant = LightOriginPalette.surfaceRaised,
    onSurfaceVariant = LightOriginPalette.textSecondary,
    surfaceContainerLowest = LightOriginPalette.canvasTop,
    surfaceContainerLow = LightOriginPalette.surface,
    surfaceContainer = LightOriginPalette.surfaceRaised,
    surfaceContainerHigh = LightOriginPalette.surfaceRaised,
    surfaceContainerHighest = LightOriginPalette.surfaceRaised,
    outline = LightOriginPalette.line,
    outlineVariant = LightOriginPalette.lineSoft,
    error = LightOriginPalette.rose,
    onError = LightOriginPalette.textOnAccent,
)

val OriginShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun OriginAgentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkOriginPalette else LightOriginPalette
    CompositionLocalProvider(LocalOriginPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) OriginDarkScheme else OriginLightScheme,
            typography = OriginTypography,
            shapes = OriginShapes,
            content = content,
        )
    }
}
