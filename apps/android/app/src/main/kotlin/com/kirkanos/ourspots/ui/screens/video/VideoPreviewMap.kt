package com.kirkanos.ourspots.ui.screens.video

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.kirkanos.ourspots.network.dto.VideoMarker
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

/** Flache 2D-Vorschau der Fahrt – Ersatz fuer die 3D-WebGL-Szene (siehe VideoEinstellungen). */
@Composable
fun VideoPreviewMap(
    track: VideoTrack,
    stations: List<VideoStation>,
    zustand: VideoZustand,
    marker: VideoMarker,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)
        }
    }

    androidx.compose.ui.viewinterop.AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            view.overlays.clear()

            val route = Polyline(view).apply {
                outlinePaint.color = android.graphics.Color.parseColor("#1F6F5C")
                outlinePaint.strokeWidth = 7f
            }
            // Eine rohe GPS-Spur hat oft tausende Punkte; fuer eine kleine Vorschau-Karte
            // reicht eine ausgeduennte Linie - das haelt osmdroid beim Zeichnen schnell.
            val everyNth = (track.points.size / 400).coerceAtLeast(1)
            val thinned = track.points.filterIndexed { index, _ -> index % everyNth == 0 }
            route.setPoints(thinned.map { GeoPoint(it.lat, it.lon) })
            view.overlays.add(route)

            stations.forEach { station ->
                val m = Marker(view)
                m.position = GeoPoint(station.ort.lat, station.ort.lon)
                m.icon = VideoMarkerIcons.station(context, station.etappenziel)
                m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                m.title = station.name
                view.overlays.add(m)
            }

            val fahrzeug = Marker(view)
            val position = track.ortBei(zustand.anteil)
            fahrzeug.position = GeoPoint(position.lat, position.lon)
            fahrzeug.icon = VideoMarkerIcons.vehicle(context, marker)
            fahrzeug.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            view.overlays.add(fahrzeug)

            if (view.zoomLevelDouble < 3) {
                val bbox = org.osmdroid.util.BoundingBox.fromGeoPoints(track.points.map { GeoPoint(it.lat, it.lon) })
                // osmdroid braucht fuer diese Berechnung die tatsaechliche Groesse der
                // View; direkt nach dem Einhaengen ist die noch 0x0, und darauf haengt
                // sich zoomToBoundingBox bei manchen Geraeten auf. Erst zeichnen lassen,
                // dann zoomen.
                if (view.width > 0 && view.height > 0) {
                    view.zoomToBoundingBox(bbox, false, 32)
                } else {
                    view.post { if (view.width > 0 && view.height > 0) view.zoomToBoundingBox(bbox, false, 32) }
                }
            }
            view.controller.animateTo(fahrzeug.position)
            view.invalidate()
        },
    )
}

private object VideoMarkerIcons {
    fun vehicle(context: android.content.Context, marker: VideoMarker): android.graphics.drawable.Drawable {
        val density = context.resources.displayMetrics.density
        val size = (26 * density).toInt()
        val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val center = size / 2f
        val color = when (marker) {
            VideoMarker.PUNKT -> android.graphics.Color.parseColor("#A85F41")
            VideoMarker.AUTO -> android.graphics.Color.parseColor("#2F6F9E")
            VideoMarker.WOHNMOBIL -> android.graphics.Color.parseColor("#1F6F5C")
        }
        canvas.drawCircle(center, center, center - 2 * density, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
        })
        canvas.drawCircle(center, center, center - 2 * density, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            this.color = android.graphics.Color.WHITE
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 2.4f * density
        })
        return android.graphics.drawable.BitmapDrawable(context.resources, bitmap)
    }

    fun station(context: android.content.Context, etappenziel: Boolean): android.graphics.drawable.Drawable {
        val density = context.resources.displayMetrics.density
        val size = (14 * density).toInt()
        val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val center = size / 2f
        canvas.drawCircle(center, center, center - density, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = if (etappenziel) android.graphics.Color.parseColor("#9E6B2F") else android.graphics.Color.parseColor("#8A9490")
        })
        return android.graphics.drawable.BitmapDrawable(context.resources, bitmap)
    }
}
