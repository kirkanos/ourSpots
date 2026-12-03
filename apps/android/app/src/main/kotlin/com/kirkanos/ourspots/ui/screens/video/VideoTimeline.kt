package com.kirkanos.ourspots.ui.screens.video

data class VideoZustand(val anteil: Double, val stationName: String?, val gefahreneM: Double)

/**
 * Vereinfachtes Gegenstueck zu baueZeitachse()/zustandBei() in timeline.ts –
 * ohne Kamerakurve: konstantes Tempo laut `sekundenProHundertKm`, Pausen an
 * den Stationen. Das reicht fuer eine Vorschau, die zeigt, wo die Reise
 * entlangfuehrt und wo sie haelt.
 */
fun buildTimeline(
    track: VideoTrack,
    stations: List<VideoStation>,
    sekundenProHundertKm: Double,
    haltSekunden: Double,
    haltProStation: List<Double>,
): Pair<Double, (Double) -> VideoZustand> {
    val driveSecondsTotal = (track.lengthM / 1000.0 / 100.0) * sekundenProHundertKm
    val sorted = stations.sortedBy { it.anteil }

    data class Seg(val fromTime: Double, val toTime: Double, val fromAnteil: Double, val toAnteil: Double, val pauseAt: VideoStation?)

    val segs = mutableListOf<Seg>()
    var cursor = 0.0
    var previousAnteil = 0.0

    sorted.forEachIndexed { index, station ->
        val driveSeg = (station.anteil - previousAnteil) * driveSecondsTotal
        if (driveSeg > 0) {
            segs.add(Seg(cursor, cursor + driveSeg, previousAnteil, station.anteil, null))
            cursor += driveSeg
        }
        val halt = haltProStation.getOrNull(index) ?: if (station.etappenziel) haltSekunden else 0.0
        if (halt > 0) {
            segs.add(Seg(cursor, cursor + halt, station.anteil, station.anteil, station))
            cursor += halt
        }
        previousAnteil = station.anteil
    }
    if (previousAnteil < 1.0) {
        segs.add(Seg(cursor, cursor + (1.0 - previousAnteil) * driveSecondsTotal, previousAnteil, 1.0, null))
        cursor += (1.0 - previousAnteil) * driveSecondsTotal
    }

    val gesamtdauer = cursor.coerceAtLeast(0.1)

    fun zustandBei(zeit: Double): VideoZustand {
        val t = zeit.coerceIn(0.0, gesamtdauer)
        val seg = segs.firstOrNull { t <= it.toTime } ?: segs.lastOrNull()
        val anteil = when {
            seg == null -> 0.0
            seg.pauseAt != null -> seg.fromAnteil
            seg.toTime - seg.fromTime <= 0 -> seg.toAnteil
            else -> seg.fromAnteil + (seg.toAnteil - seg.fromAnteil) * ((t - seg.fromTime) / (seg.toTime - seg.fromTime))
        }
        val stationName = seg?.pauseAt?.name
            ?: sorted.lastOrNull { it.anteil <= anteil && it.etappenziel }?.takeIf { it.anteil == anteil }?.name
        return VideoZustand(anteil, stationName, anteil * track.lengthM)
    }

    return gesamtdauer to ::zustandBei
}
