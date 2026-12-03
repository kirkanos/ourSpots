package com.kirkanos.ourspots.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale
import kotlin.math.roundToInt

/** Spiegelt apps/web/src/lib/format.ts, damit beide Oberflaechen gleich anzeigen. */
object Formatters {
    private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.GERMANY)

    fun date(iso: String?): String {
        if (iso.isNullOrBlank()) return "–"
        return runCatching {
            val datum = if (iso.contains("T")) {
                LocalDateTime.parse(iso.substringBefore("Z").substringBefore("+")).toLocalDate()
            } else {
                LocalDate.parse(iso)
            }
            dateFormat.format(datum)
        }.getOrDefault("–")
    }

    fun money(value: Double?, currency: String = "EUR"): String {
        if (value == null) return "–"
        val format = NumberFormat.getCurrencyInstance(Locale.GERMANY)
        runCatching { format.currency = Currency.getInstance(currency) }
        return format.format(value)
    }

    fun coords(lat: Double, lon: Double): String =
        "%.5f, %.5f".format(Locale.US, lat, lon)

    /** „4 h 20 min“ wie formatDuration in format.ts, aus Minuten statt Sekunden. */
    fun durationFromMinutes(totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours == 0 -> "$minutes min"
            minutes == 0 -> "$hours h"
            else -> "$hours h $minutes min"
        }
    }

    fun km(meters: Double): String {
        val kmValue = meters / 1000
        return if (kmValue < 10) {
            "%.1f km".format(Locale.GERMANY, kmValue)
        } else {
            "${kmValue.roundToInt()} km"
        }
    }

    /** Spiegelt formatDateRange in format.ts. */
    fun dateRange(from: String?, to: String?): String = when {
        from.isNullOrBlank() && to.isNullOrBlank() -> "Ohne Zeitraum"
        !from.isNullOrBlank() && !to.isNullOrBlank() -> "${date(from)} – ${date(to)}"
        !from.isNullOrBlank() -> "ab ${date(from)}"
        else -> "bis ${date(to)}"
    }

    fun liters(value: Double): String =
        "%.1f l".format(Locale.GERMANY, value)

    /** Heutiges Datum als JJJJ-MM-TT in lokaler Zeit. */
    fun todayIso(): String = LocalDate.now().toString()
}
