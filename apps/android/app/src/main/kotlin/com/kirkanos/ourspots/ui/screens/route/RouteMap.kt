package com.kirkanos.ourspots.ui.screens.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.kirkanos.ourspots.network.dto.StageInput
import com.kirkanos.ourspots.network.dto.TripRouteDto
import com.kirkanos.ourspots.network.dto.WaypointInput
import com.kirkanos.ourspots.ui.screens.map.MarkerIcons
import com.kirkanos.ourspots.util.PolylineCodec
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

private val LEG_COLORS = listOf(
    android.graphics.Color.parseColor("#1F6F5C"),
    android.graphics.Color.parseColor("#2F6F9E"),
    android.graphics.Color.parseColor("#9E6B2F"),
    android.graphics.Color.parseColor("#7A3F8F"),
    android.graphics.Color.parseColor("#2F9E7E"),
    android.graphics.Color.parseColor("#B3261E"),
)

/** Vorschau von Start/Ziel/Zwischenzielen und, sobald berechnet, der echten Strassenroute. */
@Composable
fun RouteMap(
    start: WaypointInput?,
    vias: List<WaypointInput>,
    end: WaypointInput?,
    stages: List<StageInput>,
    route: TripRouteDto?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(6.0)
            controller.setCenter(GeoPoint(51.1657, 10.4515))
        }
    }

    androidx.compose.ui.viewinterop.AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            view.overlays.clear()
            val points = mutableListOf<GeoPoint>()
            var markerIndex = 1

            start?.let {
                val marker = Marker(view)
                marker.position = GeoPoint(it.lat, it.lon)
                marker.icon = MarkerIcons.waypoint(context, markerIndex++, "start")
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                view.overlays.add(marker)
                points.add(marker.position)
            }
            val stageStops = stages.filter { it.lat != null }
            if (stageStops.isNotEmpty()) {
                stageStops.forEach { stage ->
                    val marker = Marker(view)
                    marker.position = GeoPoint(stage.lat!!, stage.lon!!)
                    marker.icon = MarkerIcons.waypoint(context, markerIndex++, "stage")
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    view.overlays.add(marker)
                    points.add(marker.position)
                }
            } else {
                vias.forEach { wp ->
                    val marker = Marker(view)
                    marker.position = GeoPoint(wp.lat, wp.lon)
                    marker.icon = MarkerIcons.waypoint(context, markerIndex++, "via")
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    view.overlays.add(marker)
                    points.add(marker.position)
                }
            }
            end?.let {
                val marker = Marker(view)
                marker.position = GeoPoint(it.lat, it.lon)
                marker.icon = MarkerIcons.waypoint(context, markerIndex, "end")
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                view.overlays.add(marker)
                points.add(marker.position)
            }

            if (route != null && route.legs.isNotEmpty()) {
                route.legs.forEachIndexed { index, leg ->
                    val line = Polyline(view).apply {
                        outlinePaint.color = LEG_COLORS[index % LEG_COLORS.size]
                        outlinePaint.strokeWidth = 10f
                        outlinePaint.alpha = (0.85 * 255).toInt()
                    }
                    line.setPoints(PolylineCodec.decode(leg.geometry).map { (lat, lon) -> GeoPoint(lat, lon) })
                    view.overlays.add(line)
                }
            } else if (points.size > 1) {
                val line = Polyline(view).apply {
                    outlinePaint.color = android.graphics.Color.parseColor("#8A9490")
                    outlinePaint.strokeWidth = 6f
                    outlinePaint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(18f, 14f), 0f)
                }
                line.setPoints(points)
                view.overlays.add(line)
            }

            if (points.isNotEmpty()) {
                val bbox = org.osmdroid.util.BoundingBox.fromGeoPoints(points)
                view.post { view.zoomToBoundingBox(bbox, true, 48) }
            }
            view.invalidate()
        },
    )
}
