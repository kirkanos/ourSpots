package com.kirkanos.ourspots.data

import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.PublicTripDto
import com.kirkanos.ourspots.network.dto.PublicTripListeDto
import com.kirkanos.ourspots.network.dto.ShareLinkDto
import com.kirkanos.ourspots.network.dto.ShareLinkInput

class ShareRepository(private val api: ApiClient) {
    suspend fun list(tripId: String): Result<List<ShareLinkDto>> =
        runCatching { api.shareApi.list(tripId) }

    suspend fun create(tripId: String, includePhotos: Boolean): Result<ShareLinkDto> =
        runCatching { api.shareApi.create(tripId, ShareLinkInput(includePhotos = includePhotos)) }

    suspend fun revoke(token: String): Result<Unit> =
        runCatching { api.shareApi.revoke(token) }

    suspend fun publicTrip(token: String): Result<PublicTripDto> =
        runCatching { api.shareApi.publicTrip(token) }
}

/** Die "Entdecken"-Ansicht: oeffentlich sichtbare Reisen anderer Nutzer, ohne Anmeldung. */
class PublicRepository(private val api: ApiClient) {
    suspend fun liste(): Result<List<PublicTripListeDto>> =
        runCatching { api.publicApi.liste() }

    suspend fun reise(id: String): Result<PublicTripDto> =
        runCatching { api.publicApi.reise(id) }
}
