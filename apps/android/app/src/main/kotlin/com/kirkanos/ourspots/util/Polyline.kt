package com.kirkanos.ourspots.util

/** Kotlin-Portierung von decodePolyline in packages/shared/src/polyline.ts (Google-Format, Praezision 5). */
object PolylineCodec {
    fun decode(encoded: String, precision: Int = 5): List<Pair<Double, Double>> {
        val factor = Math.pow(10.0, precision.toDouble())
        val points = mutableListOf<Pair<Double, Double>>()
        var index = 0
        var lat = 0
        var lon = 0

        fun decodeValue(): Int {
            var result = 0
            var shift = 0
            var byte: Int
            do {
                byte = encoded[index++].code - 63
                result = result or ((byte and 0x1f) shl shift)
                shift += 5
            } while (byte >= 0x20 && index < encoded.length)
            return if (result and 1 != 0) (result shr 1).inv() else result shr 1
        }

        while (index < encoded.length) {
            lat += decodeValue()
            lon += decodeValue()
            points.add(lat / factor to lon / factor)
        }
        return points
    }
}
