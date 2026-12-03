package com.kirkanos.ourspots.ui.screens.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.TypedValue
import com.kirkanos.ourspots.network.dto.SpotType

/**
 * Stellplatz-Pins und Cluster-Blasen als Canvas-Zeichnung statt Bilddatei –
 * dieselbe Idee wie der divIcon-Ansatz in markerIcons.ts, nur fuer osmdroid
 * statt Leaflet. Die Pin-Form ist bewusst 1:1 dieselbe Pfadgeometrie.
 */
object MarkerIcons {
    private val typeColors = mapOf(
        SpotType.STELLPLATZ to Color.parseColor("#1F6F5C"),
        SpotType.CAMPINGPLATZ to Color.parseColor("#2F6F9E"),
        SpotType.WILDCAMPING to Color.parseColor("#7A5C1F"),
        SpotType.PARKPLATZ to Color.parseColor("#5B5F66"),
        SpotType.SONSTIGES to Color.parseColor("#6B4A7A"),
    )

    fun colorFor(type: SpotType): Int = typeColors[type] ?: Color.parseColor("#6B4A7A")

    /** Traenenform wie spotIcon() in markerIcons.ts, viewBox 24x32 auf dp skaliert. */
    fun pin(context: Context, type: SpotType): Drawable {
        val color = colorFor(type)
        val dp = context.dpPx()
        val w = (24 * dp).toInt()
        val h = (32 * dp).toInt()
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 1.6f * dp
        }
        // Entspricht exakt dem SVG-Pfad "M12 31c0 0 10-11.5 10-19A10 10 0 1 0 2 12c0 7.5 10 19 10 19Z"
        // aus spotIcon() in markerIcons.ts.
        val path = Path().apply {
            moveTo(12f * dp, 31f * dp)
            cubicTo(12f * dp, 31f * dp, 22f * dp, 19.5f * dp, 22f * dp, 12f * dp)
            arcTo(android.graphics.RectF(2f * dp, 2f * dp, 22f * dp, 22f * dp), 0f, -180f, false)
            cubicTo(2f * dp, 19.5f * dp, 12f * dp, 31f * dp, 12f * dp, 31f * dp)
            close()
        }
        canvas.drawPath(path, fill)
        canvas.drawPath(path, stroke)
        canvas.drawCircle(12f * dp, 11f * dp, 5f * dp, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = Color.WHITE })
        return BitmapDrawable(context.resources, bitmap)
    }

    /** Gruene Blase mit Anzahl – derselbe Look wie leaflet.markercluster's Default-Theme. */
    fun cluster(context: Context, count: Int): Drawable {
        val dp = context.dpPx()
        val size = (44 * dp).toInt()
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = size / 2f

        canvas.drawCircle(center, center, center, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#331F6F5C")
        })
        canvas.drawCircle(center, center, center - 6f * dp, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F6F5C")
        })
        canvas.drawCircle(center, center, center - 6f * dp, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 2f * dp
        })

        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = 14f * dp
            isFakeBoldText = true
        }
        val textY = center - (text.descent() + text.ascent()) / 2
        canvas.drawText(count.toString(), center, textY, text)
        return BitmapDrawable(context.resources, bitmap)
    }

    private val waypointColors = mapOf(
        "start" to Color.parseColor("#2F9E7E"),
        "end" to Color.parseColor("#B3261E"),
        "stage" to Color.parseColor("#9E6B2F"),
    )

    /** Nummerierter Kreis, wie waypointIcon() in markerIcons.ts. */
    fun waypoint(context: Context, index: Int, kind: String): Drawable {
        val color = waypointColors[kind] ?: Color.parseColor("#1F6F5C")
        val dp = context.dpPx()
        val size = (26 * dp).toInt()
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = size / 2f

        canvas.drawCircle(center, center, center - 1f * dp, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 2f * dp
        })
        canvas.drawCircle(center, center, center - 2f * dp, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })

        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = 12f * dp
            isFakeBoldText = true
        }
        val textY = center - (text.descent() + text.ascent()) / 2
        canvas.drawText(index.toString(), center, textY, text)
        return BitmapDrawable(context.resources, bitmap)
    }

    /** Fadenkreuz fuer die eigene Position bzw. einen frei gesetzten Punkt, wie crosshairIcon(). */
    fun crosshair(context: Context): Drawable {
        val dp = context.dpPx()
        val size = (26 * dp).toInt()
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = size / 2f
        canvas.drawCircle(center, center, center, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.parseColor("#402F6F9E")
        })
        canvas.drawCircle(center, center, 5f * dp, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.parseColor("#2F6F9E")
        })
        canvas.drawCircle(center, center, 5f * dp, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 2f * dp
        })
        return BitmapDrawable(context.resources, bitmap)
    }

    private fun Context.dpPx(): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1f, resources.displayMetrics)
}
