package com.kirkanos.ourspots.ui.screens.entdecken

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.kirkanos.ourspots.network.dto.PublicTripDto
import com.kirkanos.ourspots.ui.screens.map.MarkerIcons
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

/** Route und Stellplaetze einer oeffentlichen Reise – wie BaseMap in PublicTripPage.tsx, nur ohne Popups. */
@Composable
fun PublicTripMap(trip: PublicTripDto, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
        }
    }

    androidx.compose.ui.viewinterop.AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            view.overlays.clear()
            val points = mutableListOf<GeoPoint>()

            if (trip.waypoints.size > 1) {
                val line = Polyline(view).apply {
                    outlinePaint.color = android.graphics.Color.parseColor("#1F6F5C")
                    outlinePaint.strokeWidth = 6f
                    outlinePaint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(14f, 10f), 0f)
                }
                val linePoints = trip.waypoints.sortedBy { it.seq }.map { GeoPoint(it.lat, it.lon) }
                line.setPoints(linePoints)
                view.overlays.add(line)
            }

            trip.waypoints.sortedBy { it.seq }.forEachIndexed { index, wp ->
                val marker = Marker(view)
                marker.position = GeoPoint(wp.lat, wp.lon)
                marker.icon = MarkerIcons.waypoint(context, index + 1, wp.kind.name.lowercase())
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                view.overlays.add(marker)
                points.add(marker.position)
            }
            trip.spots.forEach { spot ->
                val marker = Marker(view)
                marker.position = GeoPoint(spot.lat, spot.lon)
                marker.icon = MarkerIcons.pin(context, spot.type)
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                marker.title = spot.name
                view.overlays.add(marker)
                points.add(marker.position)
            }

            if (points.isNotEmpty()) {
                val bbox = BoundingBox.fromGeoPoints(points)
                view.post { view.zoomToBoundingBox(bbox, true, 48) }
            }
            view.invalidate()
        },
    )
}
