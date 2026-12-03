package com.kirkanos.ourspots.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.kirkanos.ourspots.R

/**
 * Fraunces fuer Ueberschriften und JetBrains Mono fuer Zahlen – dieselbe
 * Typografie-Entscheidung wie fuer die Web-Oberflaeche (styles.css). Der
 * Fliesstext bleibt bewusst bei der Systemschrift, genau wie dort.
 */
object OurSpotsFonts {
    val headingFamily = FontFamily(
        Font(
            R.font.fraunces_variable,
            weight = FontWeight.SemiBold,
            variationSettings = FontVariation.Settings(FontVariation.weight(600)),
        ),
    )

    val monoFamily = FontFamily(
        Font(
            R.font.jetbrains_mono_variable,
            weight = FontWeight.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(400)),
        ),
    )
}

@Composable
fun ourSpotsTypography(): Typography {
    val base = Typography()
    val heading = OurSpotsFonts.headingFamily
    return base.copy(
        headlineLarge = base.headlineLarge.copy(fontFamily = heading, fontWeight = FontWeight.SemiBold),
        headlineMedium = base.headlineMedium.copy(fontFamily = heading, fontWeight = FontWeight.SemiBold),
        headlineSmall = base.headlineSmall.copy(fontFamily = heading, fontWeight = FontWeight.SemiBold),
        titleLarge = base.titleLarge.copy(fontFamily = heading, fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontFamily = heading, fontWeight = FontWeight.SemiBold),
        titleSmall = base.titleSmall.copy(fontFamily = heading, fontWeight = FontWeight.SemiBold),
    )
}
