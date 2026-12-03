package com.kirkanos.ourspots.network.dto

import kotlinx.serialization.Serializable

/** Deckungsgleich mit GeocodeResultDto in packages/shared/src/types.ts. */
@Serializable
data class GeocodeResultDto(
    val displayName: String,
    val lat: Double,
    val lon: Double,
    val type: String? = null,
    val country: String? = null,
    val boundingBox: List<Double>? = null,
)
