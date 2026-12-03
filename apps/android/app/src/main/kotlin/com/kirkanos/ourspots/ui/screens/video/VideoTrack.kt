package com.kirkanos.ourspots.ui.screens.video

import com.kirkanos.ourspots.network.dto.RouteLegDto
import com.kirkanos.ourspots.network.dto.StageInput
import com.kirkanos.ourspots.network.dto.WaypointDto
import com.kirkanos.ourspots.util.PolylineCodec
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Vereinfachte Kotlin-Portierung von video/track.ts und video/reisedaten.ts –
 * ohne die Kamerakurve, die dieser Prototyp nicht nachbaut (siehe
 * TripVideoTab.kt). Was bleibt, reicht fuer eine flache 2D-Vorschau: eine
 * durchgehende Strecke mit Streckenanteilen und benannte Stationen darauf.
 */

data class LatLon(val lat: Double, val lon: Double)

private const val EARTH_RADIUS_M = 6_371_008.8

fun distanceM(a: LatLon, b: LatLon): Double {
    val rad = Math.PI / 180
    val dLat = (b.lat - a.lat) * rad
    val dLon = (b.lon - a.lon) * rad
    val lat1 = a.lat * rad
    val lat2 = b.lat * rad
    val h = sin(dLat / 2).let { it * it } + cos(lat1) * cos(lat2) * sin(dLon / 2).let { it * it }
    return 2 * EARTH_RADIUS_M * asin(min(1.0, sqrt(h)))
}

class VideoTrack(val points: List<LatLon>, private val cumulative: List<Double>, val lengthM: Double) {
    fun anteilVon(index: Int): Double = if (lengthM == 0.0) 0.0 else cumulative[index] / lengthM

    /** Ort auf der Strecke bei einem Streckenanteil 0..1, linear zwischen zwei Punkten. */
    fun ortBei(anteil: Double): LatLon {
        if (points.isEmpty()) return LatLon(0.0, 0.0)
        if (points.size == 1 || lengthM == 0.0) return points[0]
        val ziel = anteil.coerceIn(0.0, 1.0) * lengthM
        var i = cumulative.indexOfLast { it <= ziel }.coerceAtLeast(0)
        if (i >= points.size - 1) i = points.size - 2
        val a = points[i]
        val b = points.getOrElse(i + 1) { a }
        val segment = cumulative.getOrElse(i + 1) { cumulative[i] } - cumulative[i]
        val t = if (segment > 0) (ziel - cumulative[i]) / segment else 0.0
        return LatLon(a.lat + (b.lat - a.lat) * t, a.lon + (b.lon - a.lon) * t)
    }

    /** Anteil des naechstgelegenen Streckenpunkts zu einem Ort, plus dessen Entfernung. */
    fun anteilNahe(ort: LatLon): Pair<Double, Double> {
        if (points.isEmpty() || lengthM == 0.0) return 0.0 to Double.MAX_VALUE
        var bestIndex = 0
        var best = Double.MAX_VALUE
        points.forEachIndexed { index, p ->
            val d = distanceM(ort, p)
            if (d < best) { best = d; bestIndex = index }
        }
        return anteilVon(bestIndex) to best
    }
}

data class VideoStation(val name: String, val ort: LatLon, val anteil: Double, val etappenziel: Boolean)

fun buildTrack(legs: List<RouteLegDto>): VideoTrack? {
    val points = mutableListOf<LatLon>()
    for (leg in legs) {
        val decoded = PolylineCodec.decode(leg.geometry).map { (lat, lon) -> LatLon(lat, lon) }
        if (decoded.isNotEmpty()) {
            points.addAll(if (points.isNotEmpty()) decoded.drop(1) else decoded)
        }
    }
    if (points.size < 2) return null
    val cumulative = mutableListOf(0.0)
    for (i in 1 until points.size) cumulative.add(cumulative[i - 1] + distanceM(points[i - 1], points[i]))
    val length = cumulative.last()
    if (length == 0.0) return null
    return VideoTrack(points, cumulative, length)
}

private const val NAHE_GENUG_M = 2000.0
private const val DIESELBE_STATION_M = 500.0

fun buildStations(track: VideoTrack, stages: List<StageInput>, waypoints: List<WaypointDto>, legs: List<RouteLegDto>): List<VideoStation> {
    val benannt = stages.filter { it.lat != null }.map { (it.title ?: "Etappe") to LatLon(it.lat!!, it.lon!!) } +
        waypoints.map { it.name to LatLon(it.lat, it.lon) }

    fun nameFuer(ort: LatLon, ersatz: String): String {
        var bester = ersatz
        var beste = NAHE_GENUG_M
        for ((name, benannterOrt) in benannt) {
            val d = distanceM(ort, benannterOrt)
            if (d < beste) { beste = d; bester = name }
        }
        return bester
    }

    val stationen = mutableListOf(VideoStation(nameFuer(track.points.first(), "Start"), track.points.first(), 0.0, false))

    // Grenzen je Teilroute: Punktindex, an dem die naechste Etappe beginnt.
    var offset = 0
    for ((i, leg) in legs.withIndex()) {
        val decoded = PolylineCodec.decode(leg.geometry)
        val legPointCount = if (offset == 0) decoded.size else (decoded.size - 1).coerceAtLeast(0)
        offset += legPointCount
        val bisIndex = (offset - 1).coerceIn(0, track.points.size - 1)
        if (bisIndex <= 0) continue
        val ort = track.points[bisIndex]
        stationen.add(VideoStation(nameFuer(ort, leg.stageTitle ?: "Ziel ${i + 1}"), ort, track.anteilVon(bisIndex), true))
    }
    if (stationen.size > 1) {
        stationen[stationen.size - 1] = stationen.last().copy(anteil = 1.0)
    }

    for (wp in waypoints) {
        val ort = LatLon(wp.lat, wp.lon)
        val (anteil, abstand) = track.anteilNahe(ort)
        if (abstand > NAHE_GENUG_M) continue
        val schonDa = stationen.any { distanceM(it.ort, ort) < DIESELBE_STATION_M }
        if (schonDa) continue
        stationen.add(VideoStation(wp.name, track.ortBei(anteil), anteil, false))
    }

    return stationen.sortedBy { it.anteil }
}
