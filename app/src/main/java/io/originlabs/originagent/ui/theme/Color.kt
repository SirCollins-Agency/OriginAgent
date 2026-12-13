package io.originlabs.originagent.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Origin Design Language — colour tokens.
 *
 * The palette is built around an aurora trio (mint, sky, violet) over a deep
 * canvas, with a true light counterpart. Colour carries meaning and depth,
 * never decoration for its own sake: mint means live/local, violet means
 * intelligence, amber means attention, rose means destructive.
 *
 * UI code reads tokens through [ODL], which resolves to the active palette, so
 * every surface responds to light and dark mode.
 */
data class OriginPalette(
    val canvasTop: Color,
    val canvasBottom: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceSunken: Color,
    val overlay: Color,
    val line: Color,
    val lineSoft: Color,
    val lineBright: Color,
    val text: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textOnAccent: Color,
    val mint: Color,
    val sky: Color,
    val violet: Color,
    val rose: Color,
    val amber: Color,
    val isDark: Boolean,
)

val DarkOriginPalette = OriginPalette(
    canvasTop = Color(0xFF06070C),
    canvasBottom = Color(0xFF090B12),
    surface = Color(0xFF10131D),
    surfaceRaised = Color(0xFF161A27),
    surfaceSunken = Color(0xFF0B0E16),
    overlay = Color(0xE60B0E16),
    line = Color(0xFF232A3C),
    lineSoft = Color(0x14FFFFFF),
    lineBright = Color(0x33FFFFFF),
    text = Color(0xFFF3F6FD),
    textSecondary = Color(0xFFA8B2CA),
    textMuted = Color(0xFF7D879E),
    textOnAccent = Color(0xFF04110D),
    mint = Color(0xFF63E6C4),
    sky = Color(0xFF74A9FF),
    violet = Color(0xFFA78BFA),
    rose = Color(0xFFFF94A8),
    amber = Color(0xFFFFC77D),
    isDark = true,
)

val LightOriginPalette = OriginPalette(
    canvasTop = Color(0xFFF6F7FB),
    canvasBottom = Color(0xFFEDF0F7),
    surface = Color(0xFFFFFFFF),
    surfaceRaised = Color(0xFFF1F3F9),
    surfaceSunken = Color(0xFFE7EAF2),
    overlay = Color(0xF2FFFFFF),
    line = Color(0xFFD7DCE8),
    lineSoft = Color(0x14000000),
    lineBright = Color(0x26000000),
    text = Color(0xFF111420),
    textSecondary = Color(0xFF465067),
    textMuted = Color(0xFF626C80),
    textOnAccent = Color(0xFFFFFFFF),
    mint = Color(0xFF0C7F6B),
    sky = Color(0xFF2D63C8),
    violet = Color(0xFF6247C9),
    rose = Color(0xFFB3243B),
    amber = Color(0xFF8A5A0B),
    isDark = false,
)

val LocalOriginPalette = staticCompositionLocalOf { DarkOriginPalette }

object ODL {
    val Void: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.canvasTop
    val Abyss: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.canvasBottom
    val Surface: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.surface
    val SurfaceRaised: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.surfaceRaised
    val SurfaceSunken: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.surfaceSunken
    val Overlay: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.overlay

    val Line: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.line
    val LineSoft: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.lineSoft
    val LineBright: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.lineBright

    val Text: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.text
    val TextSecondary: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.textSecondary
    val TextMuted: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.textMuted
    val TextOnAccent: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.textOnAccent

    val Mint: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.mint
    val Sky: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.sky
    val Violet: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.violet
    val Rose: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.rose
    val Amber: Color @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.amber

    val isDark: Boolean @Composable @ReadOnlyComposable get() = LocalOriginPalette.current.isDark
}
