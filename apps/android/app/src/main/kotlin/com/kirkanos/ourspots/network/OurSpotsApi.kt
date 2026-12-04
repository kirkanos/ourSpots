package com.kirkanos.ourspots.network

import com.kirkanos.ourspots.network.dto.AuthConfig
import com.kirkanos.ourspots.network.dto.HomeInput
import com.kirkanos.ourspots.network.dto.LogoutResultDto
import com.kirkanos.ourspots.network.dto.PhotoDto
import com.kirkanos.ourspots.network.dto.SpotDto
import com.kirkanos.ourspots.network.dto.SpotInput
import com.kirkanos.ourspots.network.dto.SpotsPage
import com.kirkanos.ourspots.network.dto.UserDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApi {
    @GET("auth/config")
    suspend fun config(): AuthConfig

    @POST("auth/dev-login")
    suspend fun devLogin()

    @POST("auth/logout")
    suspend fun logout(): LogoutResultDto

    @GET("auth/me")
    suspend fun me(): UserDto

    @PUT("me/home")
    suspend fun setHome(@Body input: HomeInput): UserDto

    @DELETE("me/home")
    suspend fun clearHome(): UserDto
}

/**
 * Deckt genau die Felder von spotQuerySchema ab, die der Filter-Screen dieses
 * Prototyps anbietet – Umkreissuche und Kartenausschnitt fehlen noch.
 */
interface SpotsApi {
    @GET("spots")
    suspend fun search(
        @Query("q") q: String? = null,
        @Query("type") type: String? = null,
        @Query("minRating") minRating: Int? = null,
        @Query("maxPrice") maxPrice: Double? = null,
        @Query("amenities") amenities: List<String> = emptyList(),
        @Query("tripId") tripId: String? = null,
        @Query("sort") sort: String = "visitedAt",
        @Query("order") order: String = "desc",
        @Query("limit") limit: Int = 200,
    ): SpotsPage

    @GET("spots/{id}")
    suspend fun get(@Path("id") id: String): SpotDto

    /** Anlegen und Bearbeiten laufen beide ueber PUT mit vom Client erzeugter ID (wie bei Reisen). */
    @PUT("spots/{id}")
    suspend fun upsert(@Path("id") id: String, @Body input: SpotInput): SpotDto

    @Multipart
    @POST("spots/{id}/photos")
    suspend fun uploadPhoto(@Path("id") id: String, @Part file: MultipartBody.Part): PhotoDto
}
