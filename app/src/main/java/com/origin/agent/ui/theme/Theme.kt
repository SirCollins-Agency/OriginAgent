package com.origin.agent.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = OriginLightPrimary,
    onPrimary = OriginLightOnPrimary,
    primaryContainer = OriginLightPrimaryContainer,
    onPrimaryContainer = OriginLightOnPrimaryContainer,
    secondary = OriginLightSecondary,
    onSecondary = OriginLightOnSecondary,
    secondaryContainer = OriginLightSecondaryContainer,
    onSecondaryContainer = OriginLightOnSecondaryContainer,
    tertiary = OriginLightTertiary,
    onTertiary = OriginLightOnTertiary,
    background = OriginLightBackground,
    onBackground = OriginLightOnBackground,
    surface = OriginLightSurface,
    onSurface = OriginLightOnSurface,
    surfaceVariant = OriginLightSurfaceVariant,
    onSurfaceVariant = OriginLightOnSurfaceVariant,
    outline = OriginLightOutline,
    outlineVariant = OriginLightOutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = OriginDarkPrimary,
    onPrimary = OriginDarkOnPrimary,
    primaryContainer = OriginDarkPrimaryContainer,
    onPrimaryContainer = OriginDarkOnPrimaryContainer,
    secondary = OriginDarkSecondary,
    onSecondary = OriginDarkOnSecondary,
    secondaryContainer = OriginDarkSecondaryContainer,
    onSecondaryContainer = OriginDarkOnSecondaryContainer,
    tertiary = OriginDarkTertiary,
    onTertiary = OriginDarkOnTertiary,
    background = OriginDarkBackground,
    onBackground = OriginDarkOnBackground,
    surface = OriginDarkSurface,
    onSurface = OriginDarkOnSurface,
    surfaceVariant = OriginDarkSurfaceVariant,
    onSurfaceVariant = OriginDarkOnSurfaceVariant,
    outline = OriginDarkOutline,
    outlineVariant = OriginDarkOutlineVariant,
)

@Composable
fun OriginAgentTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+ but we default to brand theme for identity.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = OriginTypography,
        content = content
    )
}
