package com.kirkanos.ourspots.network.dto

import kotlinx.serialization.Serializable

/** Deckungsgleich mit PhotoDto in packages/shared/src/types.ts. */
@Serializable
data class PhotoDto(
    val id: String,
    val spotId: String? = null,
    val width: Int,
    val height: Int,
    val sortIndex: Int = 0,
)

/** Deckungsgleich mit SpotDto in packages/shared/src/types.ts. */
@Serializable
data class SpotDto(
    val id: String,
    val tripId: String? = null,
    val name: String,
    val lat: Double,
    val lon: Double,
    val address: String? = null,
    val country: String? = null,
    val type: SpotType = SpotType.STELLPLATZ,
    val visitedAt: String? = null,
    val nights: Int? = null,
    val rating: Int? = null,
    val pricePerNight: Double? = null,
    val currency: String = "EUR",
    val notes: String? = null,
    val isPrivateNote: Boolean = false,
    val source: SpotSource = SpotSource.MANUAL,
    val amenities: List<Amenity> = emptyList(),
    val photos: List<PhotoDto> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

/** Deckungsgleich mit spotInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class SpotInput(
    val tripId: String? = null,
    val name: String,
    val lat: Double,
    val lon: Double,
    val address: String? = null,
    val country: String? = null,
    val type: SpotType = SpotType.STELLPLATZ,
    val visitedAt: String? = null,
    val nights: Int? = null,
    val rating: Int? = null,
    val pricePerNight: Double? = null,
    val currency: String = "EUR",
    val notes: String? = null,
    val isPrivateNote: Boolean = false,
    val source: SpotSource = SpotSource.MANUAL,
    val amenities: List<Amenity> = emptyList(),
)

/**
 * Entspricht PagedResult<SpotDto> – ohne Generics, das deckt in diesem
 * Prototyp nur die Stellplatzliste ab.
 */
@Serializable
data class SpotsPage(
    val items: List<SpotDto>,
    val nextCursor: String? = null,
    val total: Int? = null,
)

@Serializable
data class HomeDto(
    val name: String,
    val lat: Double,
    val lon: Double,
    val address: String? = null,
)

/** Deckungsgleich mit UserDto in packages/shared/src/types.ts. */
@Serializable
data class UserDto(
    val id: String,
    val email: String? = null,
    val displayName: String,
    val avatarUrl: String? = null,
    val role: String = "user",
    val home: HomeDto? = null,
)

@Serializable
data class HomeInput(
    val name: String,
    val lat: Double,
    val lon: Double,
    val address: String? = null,
)

@Serializable
data class AuthConfig(
    val devLogin: Boolean,
    val issuer: String,
)

/** Antwort von POST /auth/logout. */
@Serializable
data class LogoutResultDto(
    val ok: Boolean = true,
    val endSessionUrl: String? = null,
)

/** Deckungsgleich mit ImportResultDto in packages/shared/src/types.ts. */
@Serializable
data class ImportResultDto(
    val imported: Int,
    val skipped: Int,
    val messages: List<String> = emptyList(),
)

/** Deckungsgleich mit AdminUserDto in packages/shared/src/types.ts. */
@Serializable
data class AdminUserDto(
    val id: String,
    val email: String? = null,
    val displayName: String,
    val role: String,
    val canRenderVideo: Boolean,
    val createdAt: String,
    val lastLoginAt: String? = null,
    val ownedTrips: Int = 0,
)

@Serializable
data class AdminRolleInput(
    val userId: String,
    val role: String,
    val canRenderVideo: Boolean,
)

@Serializable
data class EinrichtungStatusDto(val offen: Boolean)

@Serializable
data class EinrichtungInput(val token: String)
