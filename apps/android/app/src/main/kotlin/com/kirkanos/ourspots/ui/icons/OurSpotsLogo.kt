package com.kirkanos.ourspots.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

/**
 * Dieselbe Form wie IconLogo in Icons.tsx / public/favicon.svg – Aenderungen
 * gehoeren in alle drei.
 */
@Composable
fun OurSpotsLogo(
    modifier: Modifier = Modifier,
    background: Color = MaterialTheme.colorScheme.primary,
    foreground: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Canvas(modifier = modifier.size(32.dp)) {
        val scale = size.width / 64f
        fun p(x: Float, y: Float) = Offset(x * scale, y * scale)

        drawRoundRect(
            color = background,
            cornerRadius = CornerRadius(12f * scale, 12f * scale),
        )

        val van = Path().apply {
            moveTo(p(8f, 42f).x, p(8f, 42f).y)
            lineTo(p(8f, 20f).x, p(8f, 20f).y)
            // a4 4 0 0 1 4-4 – Viertelkreisbogen von (8,20) nach (12,16)
            quadraticTo(p(8f, 16f).x, p(8f, 16f).y, p(12f, 16f).x, p(12f, 16f).y)
            lineTo(p(45f, 16f).x, p(45f, 16f).y)
            lineTo(p(55f, 27f).x, p(55f, 27f).y)
            lineTo(p(55f, 42f).x, p(55f, 42f).y)
            close()
        }
        drawPath(van, color = foreground)

        drawRect(
            color = background,
            topLeft = p(13f, 21f),
            size = Size(18f * scale, 10f * scale),
        )

        drawWheel(center = p(20f, 42f), scale = scale, background = background, foreground = foreground)
        drawWheel(center = p(46f, 42f), scale = scale, background = background, foreground = foreground)
    }
}

private fun DrawScope.drawWheel(center: Offset, scale: Float, background: Color, foreground: Color) {
    drawCircle(color = foreground, radius = 5f * scale, center = center)
    drawCircle(color = background, radius = 1.7f * scale, center = center)
}
