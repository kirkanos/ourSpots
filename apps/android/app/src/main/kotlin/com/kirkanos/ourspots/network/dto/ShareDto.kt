package com.kirkanos.ourspots.network.dto

import kotlinx.serialization.Serializable

/** Deckungsgleich mit shareLinkInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class ShareLinkInput(
    val expiresAt: String? = null,
    val includePhotos: Boolean = true,
)

/** Deckungsgleich mit ShareLinkDto in packages/shared/src/types.ts. */
@Serializable
data class ShareLinkDto(
    val id: String,
    val token: String,
    val url: String,
    val expiresAt: String? = null,
    val includePhotos: Boolean = true,
    val revokedAt: String? = null,
    val createdAt: String? = null,
)

@Serializable
data class PublicWaypointDto(
    val seq: Int,
    val kind: WaypointKind,
    val name: String,
    val lat: Double,
    val lon: Double,
)

@Serializable
data class PublicSpotDto(
    val id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val type: SpotType,
    val visitedAt: String? = null,
    val rating: Int? = null,
    val pricePerNight: Double? = null,
    val notes: String? = null,
    val amenities: List<Amenity> = emptyList(),
    val photoIds: List<String> = emptyList(),
)

/** Deckungsgleich mit PublicTripDto in packages/shared/src/types.ts – weder Teilen-Link noch Entdecken-Eintrag tragen private Notizen. */
@Serializable
data class PublicTripDto(
    val title: String,
    val description: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val ownerName: String,
    val includePhotos: Boolean = true,
    val waypoints: List<PublicWaypointDto> = emptyList(),
    val spots: List<PublicSpotDto> = emptyList(),
)

/** Deckungsgleich mit PublicTripListeDto in packages/shared/src/types.ts. */
@Serializable
data class PublicTripListeDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val ownerName: String,
    val spotCount: Int = 0,
    val distanceM: Double? = null,
)
