package com.kirkanos.ourspots.data

import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.VideoInput
import com.kirkanos.ourspots.network.dto.VideoJobDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class VideoRepository(private val api: ApiClient) {
    suspend fun configured(): Result<Boolean> = runCatching { api.videoApi.status().configured }

    suspend fun jobStatus(tripId: String): Result<VideoJobDto?> =
        runCatching { api.videoApi.jobStatus(tripId) }

    suspend fun start(tripId: String, input: VideoInput): Result<VideoJobDto> =
        runCatching { api.videoApi.start(tripId, input) }

    suspend fun remove(tripId: String): Result<Unit> = runCatching { api.videoApi.remove(tripId) }

    suspend fun musikVorhanden(tripId: String): Result<Boolean> =
        runCatching { api.videoApi.musikVorhanden(tripId).vorhanden }

    suspend fun musikHochladen(tripId: String, datei: File, mimeType: String): Result<Unit> =
        runCatching {
            val body = datei.asRequestBody(mimeType.toMediaType())
            val part = MultipartBody.Part.createFormData("file", datei.name, body)
            api.videoApi.musikHochladen(tripId, part)
        }

    suspend fun musikLoeschen(tripId: String): Result<Unit> =
        runCatching { api.videoApi.musikLoeschen(tripId) }
}
