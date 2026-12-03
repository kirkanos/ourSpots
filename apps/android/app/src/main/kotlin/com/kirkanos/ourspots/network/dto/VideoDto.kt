package com.kirkanos.ourspots.network.dto

import kotlinx.serialization.Serializable

/** Deckungsgleich mit kamerapunktSchema in packages/shared/src/schemas.ts. */
@Serializable
data class Kamerapunkt(
    val anteil: Double,
    val zoom: Double,
    val neigung: Double,
    val tempo: Double = 1.0,
    val drehung: Double = 0.0,
    val halt: Double = 0.0,
    val foto: String? = null,
)

/**
 * Deckungsgleich mit videoEinstellungenSchema in packages/shared/src/schemas.ts.
 *
 * `kameraPunkte` bleibt in diesem Prototyp immer leer – statt eines eigenen
 * Keyframe-Editors zeigt die App nur eine vereinfachte 2D-Vorschau entlang der
 * Route (osmdroid kennt kein 3D-Gelaende); der eigentliche Renderer im
 * Backend-Container fuellt ohne Punkte eine Standardfahrt.
 */
@Serializable
data class VideoEinstellungen(
    val sekundenProHundertKm: Double,
    val haltSekunden: Double,
    val vorspannSekunden: Double,
    val abspannSekunden: Double,
    val fahrtZoom: Double,
    val haltZoom: Double,
    val neigung: Double,
    val kameraDrehtMit: Boolean,
    val haltProStation: List<Double> = emptyList(),
    val schildProStation: List<Boolean> = emptyList(),
    val fotoProStation: List<String?> = emptyList(),
    val kameraPunkte: List<Kamerapunkt> = emptyList(),
)

/** Deckungsgleich mit videoInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class VideoInput(
    val stil: VideoStil = VideoStil.LIBERTY,
    val marker: VideoMarker = VideoMarker.WOHNMOBIL,
    val gelaende: Boolean = true,
    val ueberhoehung: Double = 3.0,
    val ruhigeBeschriftung: Boolean = true,
    val einstellungen: VideoEinstellungen,
    val groesse: VideoGroesse = VideoGroesse.HD,
    val titel: Boolean = false,
    val schluss: Boolean = false,
    val musik: String? = null,
    val musikLautstaerke: Double = 0.35,
    val bilderProSekunde: Int = 25,
)

/** Deckungsgleich mit VideoJobDto in packages/shared/src/types.ts. */
@Serializable
data class VideoJobDto(
    val id: String,
    val tripId: String,
    val status: VideoJobStatus,
    val bilder: Int = 0,
    val bilderGesamt: Int = 0,
    val bytes: Long = 0,
    val dauerS: Double = 0.0,
    val fehler: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class VideoStatus(val configured: Boolean)

@Serializable
data class VideoMusikVorhanden(val vorhanden: Boolean)
