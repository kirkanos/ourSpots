package com.kirkanos.ourspots.data

import android.content.Context
import android.net.Uri
import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.ImportResultDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Stellplaetze aus einer vom Nutzer gewaehlten Datei (GPX/KML/CSV) uebernehmen.
 * Anders als beim Kamerafoto in SpotsRepository liegt die Quelle als
 * content://-Uri vor, nicht als lokale Datei – deshalb Bytes ueber den
 * ContentResolver statt ueber File.asRequestBody().
 */
class ImportRepository(private val context: Context, private val api: ApiClient) {
    suspend fun import(uri: Uri, tripId: String?): Result<ImportResultDto> = runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Die Datei konnte nicht gelesen werden.")
        val name = queryFileName(uri) ?: "import"
        val body = bytes.toRequestBody("application/octet-stream".toMediaType())
        val filePart = MultipartBody.Part.createFormData("file", name, body)
        val tripIdPart = tripId?.let {
            MultipartBody.Part.createFormData("tripId", it)
        }
        api.importApi.importSpots(filePart, tripIdPart)
    }

    private fun queryFileName(uri: Uri): String? {
        if (uri.scheme != "content") return uri.lastPathSegment
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
        }
    }
}
