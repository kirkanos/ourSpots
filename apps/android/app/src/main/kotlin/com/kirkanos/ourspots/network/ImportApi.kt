package com.kirkanos.ourspots.network

import com.kirkanos.ourspots.network.dto.ImportResultDto
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/** Stellplaetze aus GPX/KML/CSV uebernehmen (ImportController in apps/api). */
interface ImportApi {
    @Multipart
    @POST("import")
    suspend fun importSpots(
        @Part file: MultipartBody.Part,
        @Part tripId: MultipartBody.Part?,
    ): ImportResultDto
}
