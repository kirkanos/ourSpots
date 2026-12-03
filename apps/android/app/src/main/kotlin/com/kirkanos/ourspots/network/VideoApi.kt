package com.kirkanos.ourspots.network

import com.kirkanos.ourspots.network.dto.VideoInput
import com.kirkanos.ourspots.network.dto.VideoJobDto
import com.kirkanos.ourspots.network.dto.VideoMusikVorhanden
import com.kirkanos.ourspots.network.dto.VideoStatus
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/** Deckungsgleich mit VideoController in apps/api. Download/Musik-Wiedergabe laufen als Datei-URL (siehe Photos.kt). */
interface VideoApi {
    @GET("video/status")
    suspend fun status(): VideoStatus

    @GET("trips/{id}/video")
    suspend fun jobStatus(@Path("id") tripId: String): VideoJobDto?

    @POST("trips/{id}/video")
    suspend fun start(@Path("id") tripId: String, @Body input: VideoInput): VideoJobDto

    @DELETE("trips/{id}/video")
    suspend fun remove(@Path("id") tripId: String)

    @GET("trips/{id}/video/musik")
    suspend fun musikVorhanden(@Path("id") tripId: String): VideoMusikVorhanden

    @Multipart
    @POST("trips/{id}/video/musik")
    suspend fun musikHochladen(@Path("id") tripId: String, @Part file: MultipartBody.Part)

    @DELETE("trips/{id}/video/musik")
    suspend fun musikLoeschen(@Path("id") tripId: String)
}
