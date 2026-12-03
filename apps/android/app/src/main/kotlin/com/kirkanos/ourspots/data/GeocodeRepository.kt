package com.kirkanos.ourspots.data

import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.GeocodeResultDto

class GeocodeRepository(private val api: ApiClient) {
    suspend fun search(query: String): Result<List<GeocodeResultDto>> =
        runCatching { if (query.trim().length < 2) emptyList() else api.geocodeApi.search(query.trim()) }

    suspend fun reverse(lat: Double, lon: Double): Result<GeocodeResultDto?> =
        runCatching { api.geocodeApi.reverse(lat, lon) }
}
