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

private val OriginLightScheme = lightColorScheme(
    primary = OdlPrimaryLight,
    onPrimary = OdlOnPrimaryLight,
    primaryContainer = OdlPrimaryContainerLight,
    onPrimaryContainer = OdlOnPrimaryContainerLight,
    secondary = OdlSecondaryLight,
    onSecondary = OdlOnSecondaryLight,
    secondaryContainer = OdlSecondaryContainerLight,
    onSecondaryContainer = OdlOnSecondaryContainerLight,
    tertiary = OdlTertiaryLight,
    onTertiary = OdlOnTertiaryLight,
    tertiaryContainer = OdlTertiaryContainerLight,
    onTertiaryContainer = OdlOnTertiaryContainerLight,
    background = OdlBackgroundLight,
    onBackground = OdlOnBackgroundLight,
    surface = OdlSurfaceLight,
    onSurface = OdlOnSurfaceLight,
    surfaceVariant = OdlSurfaceVariantLight,
    onSurfaceVariant = OdlOnSurfaceVariantLight,
    outline = OdlOutlineLight,
    outlineVariant = OdlOutlineVariantLight,
    error = OdlErrorLight,
    onError = OdlOnErrorLight,
    errorContainer = OdlErrorContainerLight,
    onErrorContainer = OdlOnErrorContainerLight,
)

private val OriginDarkScheme = darkColorScheme(
    primary = OdlPrimaryDark,
    onPrimary = OdlOnPrimaryDark,
    primaryContainer = OdlPrimaryContainerDark,
    onPrimaryContainer = OdlOnPrimaryContainerDark,
    secondary = OdlSecondaryDark,
    onSecondary = OdlOnSecondaryDark,
    secondaryContainer = OdlSecondaryContainerDark,
    onSecondaryContainer = OdlOnSecondaryContainerDark,
    tertiary = OdlTertiaryDark,
    onTertiary = OdlOnTertiaryDark,
    tertiaryContainer = OdlTertiaryContainerDark,
    onTertiaryContainer = OdlOnTertiaryContainerDark,
    background = OdlBackgroundDark,
    onBackground = OdlOnBackgroundDark,
    surface = OdlSurfaceDark,
    onSurface = OdlOnSurfaceDark,
    surfaceVariant = OdlSurfaceVariantDark,
    onSurfaceVariant = OdlOnSurfaceVariantDark,
    outline = OdlOutlineDark,
    outlineVariant = OdlOutlineVariantDark,
    error = OdlErrorDark,
    onError = OdlOnErrorDark,
    errorContainer = OdlErrorContainerDark,
    onErrorContainer = OdlOnErrorContainerDark,
)

@Composable
fun OriginTheme(
    themeMode: String = "System",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemInDarkTheme()
    }
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        dark -> OriginDarkScheme
        else -> OriginLightScheme
    }
    MaterialTheme(colorScheme = colorScheme, typography = OriginTypography, content = content)
}
