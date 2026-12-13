package io.originlabs.originagent.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Origin Design Language — colour tokens.
 *
 * The canvas is close to neutral, the way the calmest premium interfaces are:
 * depth comes from layered surfaces and a single mint signal, not a rainbow.
 * Sky, violet, amber and rose are semantic accents, used sparingly.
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
    canvasTop = Color(0xFF09090B),
    canvasBottom = Color(0xFF101014),
    surface = Color(0xFF141418),
    surfaceRaised = Color(0xFF1C1C22),
    surfaceSunken = Color(0xFF0D0D11),
    overlay = Color(0xF20A0A0D),
    line = Color(0xFF2A2A33),
    lineSoft = Color(0x12FFFFFF),
    lineBright = Color(0x26FFFFFF),
    text = Color(0xFFF7F7F8),
    textSecondary = Color(0xFFB4B4BE),
    textMuted = Color(0xFF8A8A96),
    textOnAccent = Color(0xFF06110D),
    mint = Color(0xFF5FE3C0),
    sky = Color(0xFF7CA7FF),
    violet = Color(0xFFB49CFF),
    rose = Color(0xFFFF8FA3),
    amber = Color(0xFFFFC978),
    isDark = true,
)

val LightOriginPalette = OriginPalette(
    canvasTop = Color(0xFFF8F8F9),
    canvasBottom = Color(0xFFF0F0F3),
    surface = Color(0xFFFFFFFF),
    surfaceRaised = Color(0xFFF4F4F6),
    surfaceSunken = Color(0xFFEAEAEE),
    overlay = Color(0xF2FFFFFF),
    line = Color(0xFFDADAE1),
    lineSoft = Color(0x14000000),
    lineBright = Color(0x24000000),
    text = Color(0xFF111114),
    textSecondary = Color(0xFF4B4B54),
    textMuted = Color(0xFF70707A),
    textOnAccent = Color(0xFFFFFFFF),
    mint = Color(0xFF0E8A72),
    sky = Color(0xFF2F63C8),
    violet = Color(0xFF6A4BCB),
    rose = Color(0xFFBE2942),
    amber = Color(0xFF93600F),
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
