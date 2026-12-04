package com.kirkanos.ourspots.network

import com.kirkanos.ourspots.network.dto.StageBulkInput
import com.kirkanos.ourspots.network.dto.StageDto
import com.kirkanos.ourspots.network.dto.TripDto
import com.kirkanos.ourspots.network.dto.TripInput
import com.kirkanos.ourspots.network.dto.TripMemberInput
import com.kirkanos.ourspots.network.dto.VehicleDto
import com.kirkanos.ourspots.network.dto.VehicleInput
import com.kirkanos.ourspots.network.dto.WaypointBulkInput
import com.kirkanos.ourspots.network.dto.WaypointDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface TripsApi {
    @GET("trips")
    suspend fun list(): List<TripDto>

    @GET("trips/{id}")
    suspend fun get(@Path("id") id: String): TripDto

    /** Anlegen und Bearbeiten laufen beide ueber PUT mit vom Client erzeugter ID. */
    @PUT("trips/{id}")
    suspend fun upsert(@Path("id") id: String, @Body input: TripInput): TripDto

    @DELETE("trips/{id}")
    suspend fun remove(@Path("id") id: String)

    @retrofit2.http.POST("trips/{id}/members")
    suspend fun addMember(@Path("id") id: String, @Body input: TripMemberInput)

    @DELETE("trips/{id}/members/{userId}")
    suspend fun removeMember(@Path("id") id: String, @Path("userId") userId: String)

    @GET("trips/{id}/stages")
    suspend fun stages(@Path("id") id: String): List<StageDto>

    @PUT("trips/{id}/stages")
    suspend fun replaceStages(@Path("id") id: String, @Body body: StageBulkInput): List<StageDto>

    @GET("trips/{id}/waypoints")
    suspend fun waypoints(@Path("id") id: String): List<WaypointDto>

    @PUT("trips/{id}/waypoints")
    suspend fun replaceWaypoints(@Path("id") id: String, @Body body: WaypointBulkInput): List<WaypointDto>
}

interface VehiclesApi {
    @GET("vehicles")
    suspend fun list(): List<VehicleDto>

    /** Anlegen und Bearbeiten laufen beide ueber PUT mit vom Client erzeugter ID. */
    @PUT("vehicles/{id}")
    suspend fun upsert(@Path("id") id: String, @Body input: VehicleInput): VehicleDto

    @DELETE("vehicles/{id}")
    suspend fun remove(@Path("id") id: String)
}
