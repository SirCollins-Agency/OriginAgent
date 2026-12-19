package com.origin.agent.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Origin palette — exact brand colors borrowed from Origin Browser mobile app (this environment),
 * extended into a full light/dark system for Origin Agent.
 * Source of truth: /root/projects/Origin-Browser/app/src/main/java/cc/origin/browser/ui/Theme.kt
 */
object OriginColors {
    val Void = Color(0xFF070A08)
    val Deep = Color(0xFF0B120E)
    val Surface = Color(0xFF101812)
    val SurfaceHigh = Color(0xFF17221A)
    val Line = Color(0xFF243127)
    val Ivory = Color(0xFFF2EEE3)
    val Muted = Color(0xFF9BAA9D)
    val Lime = Color(0xFFB9F26D)
    val Moss = Color(0xFF7FA98B)
    val Copper = Color(0xFFD8A46A)
    val Danger = Color(0xFFFF8A80)
}

// Light scheme (derived from same brand DNA)
val OdlPrimaryLight = Color(0xFF3D6A2A)        // grounded lime/moss for light contrast
val OdlOnPrimaryLight = Color(0xFFF7FBEF)
val OdlPrimaryContainerLight = Color(0xFFDCEFC2)
val OdlOnPrimaryContainerLight = Color(0xFF10210A)

val OdlSecondaryLight = Color(0xFF7A5A35)      // copper earth
val OdlOnSecondaryLight = Color(0xFFFFF8F2)
val OdlSecondaryContainerLight = Color(0xFFF3E2CC)
val OdlOnSecondaryContainerLight = Color(0xFF2A1A0A)

val OdlTertiaryLight = Color(0xFF4E7A62)       // moss
val OdlOnTertiaryLight = Color(0xFFF3FBF7)
val OdlTertiaryContainerLight = Color(0xFFD7EADF)
val OdlOnTertiaryContainerLight = Color(0xFF112218)

val OdlBackgroundLight = Color(0xFFF6F4EE)      // warm ivory paper
val OdlOnBackgroundLight = Color(0xFF171A16)
val OdlSurfaceLight = Color(0xFFFCFAF5)
val OdlOnSurfaceLight = Color(0xFF171A16)
val OdlSurfaceVariantLight = Color(0xFFE7EAE2)
val OdlOnSurfaceVariantLight = Color(0xFF444A43)
val OdlOutlineLight = Color(0xFF8A9388)
val OdlOutlineVariantLight = Color(0xFFC7D0C4)
val OdlErrorLight = Color(0xFFBA4A42)
val OdlOnErrorLight = Color(0xFFFFFFFF)
val OdlErrorContainerLight = Color(0xFFFFDAD6)
val OdlOnErrorContainerLight = Color(0xFF410002)

// Dark scheme (exact Origin Browser palette)
val OdlPrimaryDark = OriginColors.Lime
val OdlOnPrimaryDark = OriginColors.Deep
val OdlPrimaryContainerDark = OriginColors.SurfaceHigh
val OdlOnPrimaryContainerDark = OriginColors.Lime

val OdlSecondaryDark = OriginColors.Copper
val OdlOnSecondaryDark = OriginColors.Deep
val OdlSecondaryContainerDark = OriginColors.SurfaceHigh
val OdlOnSecondaryContainerDark = OriginColors.Copper

val OdlTertiaryDark = OriginColors.Moss
val OdlOnTertiaryDark = OriginColors.Deep
val OdlTertiaryContainerDark = Color(0xFF22352A)
val OdlOnTertiaryContainerDark = Color(0xFFD6EADF)

val OdlBackgroundDark = OriginColors.Void
val OdlOnBackgroundDark = OriginColors.Ivory
val OdlSurfaceDark = OriginColors.Surface
val OdlOnSurfaceDark = OriginColors.Ivory
val OdlSurfaceVariantDark = OriginColors.SurfaceHigh
val OdlOnSurfaceVariantDark = OriginColors.Muted
val OdlOutlineDark = Color(0xFF6F7E73)
val OdlOutlineVariantDark = OriginColors.Line
val OdlErrorDark = OriginColors.Danger
val OdlOnErrorDark = OriginColors.Deep
val OdlErrorContainerDark = Color(0xFF5A1E1A)
val OdlOnErrorContainerDark = Color(0xFFFFDAD6)

// OFIS signal accents (brand-consistent)
val OriginAura = OriginColors.Lime
val OriginAura2 = OriginColors.Moss
val OriginEmber = OriginColors.Copper
