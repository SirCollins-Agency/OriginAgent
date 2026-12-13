package io.originlabs.originagent.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val OriginDarkColors = darkColorScheme(
    primary = OriginMint,
    onPrimary = OriginBackground,
    secondary = OriginIndigo,
    onSecondary = OriginBackground,
    tertiary = OriginAmber,
    onTertiary = OriginBackground,
    background = OriginBackground,
    onBackground = OriginTextPrimary,
    surface = OriginSurface,
    onSurface = OriginTextPrimary,
    surfaceVariant = OriginSurfaceElevated,
    onSurfaceVariant = OriginTextSecondary,
    outline = OriginBorder,
)

private val OriginLightColors = lightColorScheme(
    primary = OriginMintDeep,
    onPrimary = OriginLightSurface,
    secondary = OriginIndigoDeep,
    onSecondary = OriginLightSurface,
    tertiary = OriginAmberDeep,
    onTertiary = OriginLightSurface,
    background = OriginLightBackground,
    onBackground = OriginInk,
    surface = OriginLightSurface,
    onSurface = OriginInk,
    surfaceVariant = OriginLightSurfaceElevated,
    onSurfaceVariant = OriginInkSecondary,
    outline = OriginLightBorder,
)

@Composable
fun OriginAgentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) OriginDarkColors else OriginLightColors,
        typography = OriginTypography,
        content = content,
    )
}
