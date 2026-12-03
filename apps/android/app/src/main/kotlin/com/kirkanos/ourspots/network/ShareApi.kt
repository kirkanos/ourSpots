package com.kirkanos.ourspots.network

import com.kirkanos.ourspots.network.dto.PublicTripDto
import com.kirkanos.ourspots.network.dto.PublicTripListeDto
import com.kirkanos.ourspots.network.dto.ShareLinkDto
import com.kirkanos.ourspots.network.dto.ShareLinkInput
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Oeffentliche Teilen-Links fuer eine Reise (ShareController in apps/api). */
interface ShareApi {
    @GET("trips/{id}/share")
    suspend fun list(@Path("id") tripId: String): List<ShareLinkDto>

    @POST("trips/{id}/share")
    suspend fun create(@Path("id") tripId: String, @Body input: ShareLinkInput): ShareLinkDto

    @DELETE("share/{token}")
    suspend fun revoke(@Path("token") token: String)

    /** Ohne Anmeldung erreichbar – fuer eine Vorschau des eigenen Links waere das auch ohne Cookie nutzbar. */
    @GET("public/{token}")
    suspend fun publicTrip(@Path("token") token: String): PublicTripDto
}

/** Die Entdecken-Ansicht: oeffentliche Reisen, ohne Anmeldung (PublicController, @Controller('entdecken')). */
interface PublicApi {
    @GET("entdecken/trips")
    suspend fun liste(): List<PublicTripListeDto>

    @GET("entdecken/trips/{id}")
    suspend fun reise(@Path("id") id: String): PublicTripDto
}
