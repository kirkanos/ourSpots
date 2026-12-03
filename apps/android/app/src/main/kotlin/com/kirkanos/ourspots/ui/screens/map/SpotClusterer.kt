package com.kirkanos.ourspots.ui.screens.map

import com.kirkanos.ourspots.network.dto.SpotDto
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import kotlin.math.sqrt

data class SpotCluster(val position: GeoPoint, val spots: List<SpotDto>) {
    val isSingle: Boolean get() = spots.size == 1
}

/**
 * Einfaches Einzeldurchlauf-Clustering nach Bildschirmabstand – derselbe
 * direkte Weg wie bei ClusterLayer.tsx im Web: eine Wrapper-Bibliothek lohnt
 * sich fuer die paar Dutzend Punkte dieser App nicht, und osmdroid bringt
 * anders als Leaflet.markercluster ohnehin keine eigene Clusterung mit.
 */
fun clusterSpots(mapView: MapView, spots: List<SpotDto>, pixelRadius: Double = 60.0): List<SpotCluster> {
    if (spots.isEmpty()) return emptyList()
    val projection = mapView.projection

    data class Point(val spot: SpotDto, val x: Double, val y: Double)
    val points = spots.map { spot ->
        val out = android.graphics.Point()
        projection.toPixels(GeoPoint(spot.lat, spot.lon), out)
        Point(spot, out.x.toDouble(), out.y.toDouble())
    }

    val remaining = points.toMutableList()
    val clusters = mutableListOf<SpotCluster>()
    while (remaining.isNotEmpty()) {
        val seed = remaining.removeAt(0)
        val group = mutableListOf(seed)
        val iterator = remaining.iterator()
        while (iterator.hasNext()) {
            val candidate = iterator.next()
            val dx = candidate.x - seed.x
            val dy = candidate.y - seed.y
            if (sqrt(dx * dx + dy * dy) <= pixelRadius) {
                group.add(candidate)
                iterator.remove()
            }
        }
        val avgLat = group.sumOf { it.spot.lat } / group.size
        val avgLon = group.sumOf { it.spot.lon } / group.size
        clusters.add(SpotCluster(GeoPoint(avgLat, avgLon), group.map { it.spot }))
    }
    return clusters
}
