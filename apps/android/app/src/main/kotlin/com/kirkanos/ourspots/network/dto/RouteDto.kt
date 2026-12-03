package com.kirkanos.ourspots.network.dto

import kotlinx.serialization.Serializable

/** Deckungsgleich mit routeOptionsSchema in packages/shared/src/schemas.ts. */
@Serializable
data class RouteOptions(
    val stageId: String? = null,
    val preference: RoutePreference = RoutePreference.RECOMMENDED,
    val avoidTollways: Boolean = false,
    val avoidFerries: Boolean = false,
    val avoidHighways: Boolean = false,
    val force: Boolean = false,
)

/** Deckungsgleich mit optimizeOptionsSchema in packages/shared/src/schemas.ts. */
@Serializable
data class OptimizeOptions(
    val stageId: String? = null,
    val keepEnds: Boolean = true,
)

/** Deckungsgleich mit RouteLegDto in packages/shared/src/types.ts. */
@Serializable
data class RouteLegDto(
    val stageId: String? = null,
    val stageTitle: String? = null,
    val distanceM: Double,
    val durationS: Double,
    val ascentM: Double = 0.0,
    val descentM: Double = 0.0,
    val geometry: String,
    val cached: Boolean = false,
)

/** Deckungsgleich mit TripRouteDto in packages/shared/src/types.ts. */
@Serializable
data class TripRouteDto(
    val tripId: String,
    val profile: String,
    val legs: List<RouteLegDto> = emptyList(),
    val totalDistanceM: Double,
    val totalDurationS: Double,
    val totalAscentM: Double = 0.0,
    val totalDescentM: Double = 0.0,
    val bbox: List<Double>? = null,
    val notes: List<String> = emptyList(),
)

/** Deckungsgleich mit OptimizeResultDto in packages/shared/src/types.ts. */
@Serializable
data class OptimizeResultDto(
    val target: String,
    val waypointIds: List<String> = emptyList(),
    val stageIds: List<String> = emptyList(),
    val distanceM: Double,
    val durationS: Double,
    val savedM: Double,
)

@Serializable
data class RoutingStatus(val configured: Boolean)
