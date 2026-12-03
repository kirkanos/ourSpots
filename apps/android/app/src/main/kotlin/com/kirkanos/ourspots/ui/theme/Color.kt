package com.kirkanos.ourspots.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Dieselben Farb-Tokens wie apps/web/src/styles.css – Werte 1:1 uebernommen,
 * damit Web und Android optisch zusammengehoeren.
 */
object OurSpotsPalette {
    // Licht
    val bgLight = Color(0xFFF6F3EC)
    val surfaceLight = Color(0xFFFFFFFF)
    val surfaceAltLight = Color(0xFFFBF9F5)
    val borderLight = Color(0xFFE0D9CC)
    val textLight = Color(0xFF1C2320)
    val textMutedLight = Color(0xFF6B7570)
    val accentLight = Color(0xFF1F6F5C)
    val accentContrastLight = Color(0xFFFFFFFF)
    val accentWarmLight = Color(0xFFA85F41)
    val accentWarmContrastLight = Color(0xFFFFFFFF)
    val dangerLight = Color(0xFFB3261E)
    val starGoldLight = Color(0xFF9A6B00)

    // Dunkel
    val bgDark = Color(0xFF12160F)
    val surfaceDark = Color(0xFF1B211C)
    val surfaceAltDark = Color(0xFF222A23)
    val borderDark = Color(0xFF333D35)
    val textDark = Color(0xFFE8ECE7)
    val textMutedDark = Color(0xFF9AA79D)
    val accentDark = Color(0xFF2F9E7E)
    val accentContrastDark = Color(0xFF07120E)
    val accentWarmDark = Color(0xFFE2996D)
    val accentWarmContrastDark = Color(0xFF241008)
    val dangerDark = Color(0xFFF2B8B5)
    val starGoldDark = Color(0xFFE0C068)

    /** Farben der Stellplatz-Pins auf der Karte, aus markerIcons.ts. */
    val spotTypeColors = mapOf(
        "stellplatz" to Color(0xFF1F6F5C),
        "campingplatz" to Color(0xFF2F6F9E),
        "wildcamping" to Color(0xFF7A5C1F),
        "parkplatz" to Color(0xFF5B5F66),
        "sonstiges" to Color(0xFF6B4A7A),
    )
}
