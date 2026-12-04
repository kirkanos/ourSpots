package com.kirkanos.ourspots.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Dieselben Umrisse wie apps/web/src/components/Icons.tsx (viewBox 0 0 24 24,
 * Strichstaerke 1.8, runde Enden/Ecken) – als Vektor statt als Icon-Bibliothek,
 * aus demselben Grund wie dort: ein knappes Dutzend Symbole rechtfertigt keine
 * zusaetzliche Abhaengigkeit.
 */
object OurSpotsIcons {
    private fun strokeIcon(name: String, build: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit): ImageVector =
        Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = build,
            )
            .build()

    val Plus: ImageVector = strokeIcon("Plus") {
        moveTo(12f, 5f); lineTo(12f, 19f)
        moveTo(5f, 12f); lineTo(19f, 12f)
    }

    val Crosshair: ImageVector = Builder(
        name = "Crosshair",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(19f, 12f)
            arcToRelative(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -14f, dy1 = 0f)
            arcToRelative(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 14f, dy1 = 0f)
        }
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12f, 2f); lineTo(12f, 5f)
            moveTo(12f, 19f); lineTo(12f, 22f)
            moveTo(2f, 12f); lineTo(5f, 12f)
            moveTo(19f, 12f); lineTo(22f, 12f)
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(13.5f, 12f)
            arcToRelative(1.5f, 1.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -3f, dy1 = 0f)
            arcToRelative(1.5f, 1.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 3f, dy1 = 0f)
        }
    }.build()

    val Search: ImageVector = Builder(
        name = "Search",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(17.5f, 11f)
            arcToRelative(6.5f, 6.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -13f, dy1 = 0f)
            arcToRelative(6.5f, 6.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 13f, dy1 = 0f)
        }
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(16f, 16f); lineTo(20.5f, 20.5f)
        }
    }.build()

    val Close: ImageVector = strokeIcon("Close") {
        moveTo(18f, 6f); lineTo(6f, 18f)
        moveTo(6f, 6f); lineTo(18f, 18f)
    }

    val Back: ImageVector = strokeIcon("Back") {
        moveTo(15f, 18f); lineTo(9f, 12f); lineTo(15f, 6f)
    }

    val Filter: ImageVector = strokeIcon("Filter") {
        moveTo(4f, 6f); lineTo(20f, 6f)
        moveTo(7f, 12f); lineTo(17f, 12f)
        moveTo(10f, 18f); lineTo(14f, 18f)
    }

    /** Gefaltete Landkarte, wie IconMap in Icons.tsx. */
    val Map: ImageVector = strokeIcon("Map") {
        moveTo(9f, 4f); lineTo(3f, 6f); lineTo(3f, 20f); lineTo(9f, 18f)
        lineTo(15f, 20f); lineTo(21f, 18f); lineTo(21f, 4f); lineTo(15f, 6f); close()
        moveTo(9f, 4f); lineTo(9f, 18f)
        moveTo(15f, 6f); lineTo(15f, 20f)
    }

    /** Liste mit vorangestellten Aufzaehlungspunkten, wie IconList in Icons.tsx. */
    val List: ImageVector = Builder("List", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(8f, 6f); lineTo(21f, 6f)
            moveTo(8f, 12f); lineTo(21f, 12f)
            moveTo(8f, 18f); lineTo(21f, 18f)
        }
        listOf(6f, 12f, 18f).forEach { y ->
            path(fill = SolidColor(Color.Black)) {
                moveTo(3.9f, y)
                arcToRelative(0.9f, 0.9f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -1.8f, dy1 = 0f)
                arcToRelative(0.9f, 0.9f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 1.8f, dy1 = 0f)
            }
        }
    }.build()

    /** Zwei Stationen, durch eine S-Kurve verbunden, wie IconRoute in Icons.tsx. */
    val Route: ImageVector = Builder("Route", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(8.5f, 19f)
            lineTo(14.5f, 19f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = false, dx1 = 0f, dy1 = -8f)
            lineTo(9.5f, 11f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = 0f, dy1 = -8f)
            lineTo(15.5f, 3f)
        }
        path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f) {
            moveTo(8.5f, 19f)
            arcToRelative(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -5f, dy1 = 0f)
            arcToRelative(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 5f, dy1 = 0f)
        }
        path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f) {
            moveTo(20.5f, 5f)
            arcToRelative(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -5f, dy1 = 0f)
            arcToRelative(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 5f, dy1 = 0f)
        }
        // Hinweis: Kreismittelpunkte liegen bei (6,19) und (18,5); die Pfade oben
        // starten/enden bewusst am Kreisrand (cx+-r), damit sie an die S-Kurve andocken.
    }.build()

    /** Die zehn Eckpunkte des Fuenfzack-Sterns aus IconStar in Icons.tsx. */
    private fun androidx.compose.ui.graphics.vector.PathBuilder.starOutline() {
        moveTo(12f, 3.5f)
        lineTo(14.6f, 8.8f)
        lineTo(20.5f, 9.7f)
        lineTo(16.3f, 13.8f)
        lineTo(17.3f, 19.6f)
        lineTo(12.0f, 16.8f)
        lineTo(6.7f, 19.6f)
        lineTo(7.7f, 13.8f)
        lineTo(3.5f, 9.7f)
        lineTo(9.4f, 8.8f)
        close()
    }

    val StarFilled: ImageVector = Builder("StarFilled", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.NonZero,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) { starOutline() }
    }.build()

    val StarOutline: ImageVector = Builder("StarOutline", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) { starOutline() }
    }.build()

    /** Muelleimer, wie IconTrash in Icons.tsx. */
    val Trash: ImageVector = strokeIcon("Trash") {
        moveTo(4f, 7f); lineTo(20f, 7f)
        moveTo(10f, 7f); lineTo(10f, 5f); lineTo(14f, 5f); lineTo(14f, 7f)
        moveTo(6f, 7f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(18f, 7f)
        moveTo(10f, 11f); lineTo(10f, 17f)
        moveTo(14f, 11f); lineTo(14f, 17f)
    }

    /** Schieberegler-Symbol fuer den Einstellungen-Einstieg im Kopfbereich. */
    val Settings: ImageVector = Builder("Settings", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4f, 7f); lineTo(20f, 7f)
            moveTo(4f, 12f); lineTo(20f, 12f)
            moveTo(4f, 17f); lineTo(20f, 17f)
        }
        listOf(9f to 7f, 16f to 12f, 11f to 17f).forEach { (cx, cy) ->
            path(fill = SolidColor(Color.Black)) {
                moveTo(cx + 2f, cy)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -4f, dy1 = 0f)
                arcToRelative(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 4f, dy1 = 0f)
            }
        }
    }.build()

    /** Kartennadel, wie IconPin in Icons.tsx – fuer Wegpunkte in der Routenplanung. */
    val Pin: ImageVector = Builder("Pin", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12f, 21f)
            curveTo(12f, 21f, 19f, 15.5f, 19f, 10f)
            arcToRelative(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, dx1 = -14f, dy1 = 0f)
            curveTo(5f, 15.5f, 12f, 21f, 12f, 21f)
            close()
        }
        path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f) {
            moveTo(14.5f, 10f)
            arcToRelative(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -5f, dy1 = 0f)
            arcToRelative(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 5f, dy1 = 0f)
        }
    }.build()

    /** Kamera, wie IconCamera in Icons.tsx. */
    val Camera: ImageVector = Builder("Camera", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4f, 8f); lineTo(7f, 8f); lineTo(8.5f, 6f); lineTo(15.5f, 6f); lineTo(17f, 8f); lineTo(20f, 8f)
            arcToRelative(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = 1f, dy1 = 1f)
            verticalLineToRelative(9f)
            arcToRelative(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = -1f, dy1 = 1f)
            lineTo(4f, 19f)
            arcToRelative(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = -1f, dy1 = -1f)
            lineTo(3f, 9f)
            arcToRelative(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = 1f, dy1 = -1f)
            close()
        }
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
        ) {
            moveTo(15.5f, 13f)
            arcToRelative(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -7f, dy1 = 0f)
            arcToRelative(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 7f, dy1 = 0f)
        }
    }.build()

    /** Kalenderblatt, fuer Datumsfelder. */
    val Calendar: ImageVector = Builder("Calendar", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4f, 5.5f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(-16f)
            close()
            moveTo(4f, 10f); lineTo(20f, 10f)
            moveTo(8f, 3.5f); lineTo(8f, 7f)
            moveTo(16f, 3.5f); lineTo(16f, 7f)
        }
    }.build()

    /** Kompass fuer "Entdecken" – Kreis mit Nadel, in keinem Web-Icon-Satz vorgegeben. */
    val Compass: ImageVector = Builder("Compass", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(21f, 12f)
            arcToRelative(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -18f, dy1 = 0f)
            arcToRelative(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 18f, dy1 = 0f)
        }
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.NonZero,
        ) {
            moveTo(15.5f, 8.5f); lineTo(13f, 13f); lineTo(8.5f, 15.5f); lineTo(11f, 11f); close()
        }
    }.build()

    /** Pfeil nach oben rechts aus einem Kaestchen, wie ein Teilen-Symbol. */
    val Share: ImageVector = Builder("Share", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(18f, 13f); lineTo(18f, 19f); lineTo(6f, 19f); lineTo(6f, 7f); lineTo(12f, 7f)
            moveTo(14f, 5f); lineTo(19f, 5f); lineTo(19f, 10f)
            moveTo(19f, 5f); lineTo(11f, 13f)
        }
    }.build()
}
