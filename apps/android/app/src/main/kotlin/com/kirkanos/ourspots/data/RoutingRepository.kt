package com.kirkanos.ourspots.data

import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.OptimizeOptions
import com.kirkanos.ourspots.network.dto.OptimizeResultDto
import com.kirkanos.ourspots.network.dto.RouteOptions
import com.kirkanos.ourspots.network.dto.TripRouteDto

class RoutingRepository(private val api: ApiClient) {
    suspend fun status(): Result<Boolean> =
        runCatching { api.routingApi.status().configured }

    suspend fun route(tripId: String, options: RouteOptions): Result<TripRouteDto> =
        runCatching { api.routingApi.route(tripId, options) }

    suspend fun optimize(tripId: String, options: OptimizeOptions): Result<OptimizeResultDto> =
        runCatching { api.routingApi.optimize(tripId, options) }
}
