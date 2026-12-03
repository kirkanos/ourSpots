package com.kirkanos.ourspots.network

import com.kirkanos.ourspots.network.dto.GeocodeResultDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodeApi {
    @GET("geocode")
    suspend fun search(@Query("q") q: String, @Query("limit") limit: Int = 8): List<GeocodeResultDto>

    @GET("reverse")
    suspend fun reverse(@Query("lat") lat: Double, @Query("lon") lon: Double): GeocodeResultDto?
}
