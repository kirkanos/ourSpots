package com.kirkanos.ourspots.network

import com.kirkanos.ourspots.network.dto.OptimizeOptions
import com.kirkanos.ourspots.network.dto.OptimizeResultDto
import com.kirkanos.ourspots.network.dto.RouteOptions
import com.kirkanos.ourspots.network.dto.RoutingStatus
import com.kirkanos.ourspots.network.dto.TripRouteDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface RoutingApi {
    @GET("routing/status")
    suspend fun status(): RoutingStatus

    @POST("trips/{id}/route")
    suspend fun route(@Path("id") tripId: String, @Body options: RouteOptions): TripRouteDto

    @POST("trips/{id}/route/optimize")
    suspend fun optimize(@Path("id") tripId: String, @Body options: OptimizeOptions): OptimizeResultDto
}
