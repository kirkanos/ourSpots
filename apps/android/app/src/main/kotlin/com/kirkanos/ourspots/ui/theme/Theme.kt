package com.kirkanos.ourspots.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Zweiter Akzent und Sterne-Gold – die beiden Farben, fuer die Material3 keine eigene Rolle kennt. */
data class OurSpotsExtraColors(
    val accentWarm: Color,
    val accentWarmContrast: Color,
    val starGold: Color,
    val surfaceAlt: Color,
)

private val LocalOurSpotsExtraColors = staticCompositionLocalOf {
    OurSpotsExtraColors(
        accentWarm = OurSpotsPalette.accentWarmLight,
        accentWarmContrast = OurSpotsPalette.accentWarmContrastLight,
        starGold = OurSpotsPalette.starGoldLight,
        surfaceAlt = OurSpotsPalette.surfaceAltLight,
    )
}

object OurSpotsTheme {
    val extraColors: OurSpotsExtraColors
        @Composable get() = LocalOurSpotsExtraColors.current
}

@Composable
fun OurSpotsAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = OurSpotsPalette.accentDark,
            onPrimary = OurSpotsPalette.accentContrastDark,
            secondary = OurSpotsPalette.accentDark,
            onSecondary = OurSpotsPalette.accentContrastDark,
            tertiary = OurSpotsPalette.accentWarmDark,
            onTertiary = OurSpotsPalette.accentWarmContrastDark,
            background = OurSpotsPalette.bgDark,
            onBackground = OurSpotsPalette.textDark,
            surface = OurSpotsPalette.surfaceDark,
            onSurface = OurSpotsPalette.textDark,
            surfaceVariant = OurSpotsPalette.surfaceAltDark,
            onSurfaceVariant = OurSpotsPalette.textMutedDark,
            outline = OurSpotsPalette.borderDark,
            error = OurSpotsPalette.dangerDark,
        )
    } else {
        lightColorScheme(
            primary = OurSpotsPalette.accentLight,
            onPrimary = OurSpotsPalette.accentContrastLight,
            secondary = OurSpotsPalette.accentLight,
            onSecondary = OurSpotsPalette.accentContrastLight,
            tertiary = OurSpotsPalette.accentWarmLight,
            onTertiary = OurSpotsPalette.accentWarmContrastLight,
            background = OurSpotsPalette.bgLight,
            onBackground = OurSpotsPalette.textLight,
            surface = OurSpotsPalette.surfaceLight,
            onSurface = OurSpotsPalette.textLight,
            surfaceVariant = OurSpotsPalette.surfaceAltLight,
            onSurfaceVariant = OurSpotsPalette.textMutedLight,
            outline = OurSpotsPalette.borderLight,
            error = OurSpotsPalette.dangerLight,
        )
    }

    val extraColors = if (darkTheme) {
        OurSpotsExtraColors(
            accentWarm = OurSpotsPalette.accentWarmDark,
            accentWarmContrast = OurSpotsPalette.accentWarmContrastDark,
            starGold = OurSpotsPalette.starGoldDark,
            surfaceAlt = OurSpotsPalette.surfaceAltDark,
        )
    } else {
        OurSpotsExtraColors(
            accentWarm = OurSpotsPalette.accentWarmLight,
            accentWarmContrast = OurSpotsPalette.accentWarmContrastLight,
            starGold = OurSpotsPalette.starGoldLight,
            surfaceAlt = OurSpotsPalette.surfaceAltLight,
        )
    }

    CompositionLocalProvider(LocalOurSpotsExtraColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ourSpotsTypography(),
            content = content,
        )
    }
}
