package com.kirkanos.ourspots.network.dto

import kotlinx.serialization.Serializable

/** Deckungsgleich mit UserKurzDto in packages/shared/src/types.ts. */
@Serializable
data class UserKurzDto(
    val id: String,
    val email: String? = null,
    val displayName: String,
    val avatarUrl: String? = null,
)

/** Deckungsgleich mit TripMemberDto in packages/shared/src/types.ts. */
@Serializable
data class TripMemberDto(
    val userId: String,
    val role: TripRole,
    val user: UserKurzDto,
)

/** Deckungsgleich mit TripDto in packages/shared/src/types.ts. */
@Serializable
data class TripDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val status: TripStatus = TripStatus.PLANNED,
    val isPublic: Boolean = false,
    val vehicleId: String? = null,
    val coverPhotoId: String? = null,
    val ownerId: String,
    val myRole: TripRole,
    val spotCount: Int = 0,
    val members: List<TripMemberDto> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

/** Deckungsgleich mit tripInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class TripInput(
    val title: String,
    val description: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val status: TripStatus = TripStatus.PLANNED,
    val vehicleId: String? = null,
    val isPublic: Boolean = false,
)

/** Deckungsgleich mit tripMemberInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class TripMemberInput(
    val email: String,
    val role: TripRole,
)

/** Deckungsgleich mit VehicleDto in packages/shared/src/types.ts. */
@Serializable
data class VehicleDto(
    val id: String,
    val name: String,
    val heightM: Double? = null,
    val widthM: Double? = null,
    val lengthM: Double? = null,
    val weightT: Double? = null,
    val axles: Int? = null,
    val consumptionL100km: Double? = null,
)

/** Deckungsgleich mit vehicleInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class VehicleInput(
    val name: String,
    val heightM: Double? = null,
    val widthM: Double? = null,
    val lengthM: Double? = null,
    val weightT: Double? = null,
    val axles: Int? = null,
    val consumptionL100km: Double? = null,
)

/** Deckungsgleich mit StageDto in packages/shared/src/types.ts. */
@Serializable
data class StageDto(
    val id: String,
    val tripId: String,
    val seq: Int,
    val title: String? = null,
    val date: String? = null,
    val notes: String? = null,
    val lat: Double? = null,
    val lon: Double? = null,
    val address: String? = null,
)

/** Deckungsgleich mit stageInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class StageInput(
    val id: String? = null,
    val seq: Int,
    val title: String? = null,
    val date: String? = null,
    val notes: String? = null,
    val lat: Double? = null,
    val lon: Double? = null,
    val address: String? = null,
)

@Serializable
data class StageBulkInput(val stages: List<StageInput>)

/** Deckungsgleich mit WaypointDto in packages/shared/src/types.ts. */
@Serializable
data class WaypointDto(
    val id: String,
    val tripId: String,
    val stageId: String? = null,
    val seq: Int,
    val kind: WaypointKind = WaypointKind.VIA,
    val name: String,
    val lat: Double,
    val lon: Double,
    val address: String? = null,
    val plannedArrival: String? = null,
    val plannedNights: Int? = null,
    val locked: Boolean = false,
)

/** Deckungsgleich mit waypointInputSchema in packages/shared/src/schemas.ts. */
@Serializable
data class WaypointInput(
    val id: String? = null,
    val stageId: String? = null,
    val seq: Int,
    val kind: WaypointKind = WaypointKind.VIA,
    val name: String,
    val lat: Double,
    val lon: Double,
    val address: String? = null,
    val plannedArrival: String? = null,
    val plannedNights: Int? = null,
    val locked: Boolean = false,
)

@Serializable
data class WaypointBulkInput(val waypoints: List<WaypointInput>)
