package com.kirkanos.ourspots.util

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

/**
 * Laedt eine authentifizierte Datei (Session-Cookie) herunter und legt sie im
 * app-eigenen Downloads-Ordner ab – dort braucht es keine Laufzeit-Berechtigung,
 * anders als im oeffentlichen Download-Verzeichnis. Die zurueckgegebene Uri
 * ist eine FileProvider-Uri, die sich direkt teilen oder oeffnen laesst.
 */
object FileDownloader {
    suspend fun download(
        context: Context,
        okHttpClient: OkHttpClient,
        url: String,
        fileName: String,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder().url(url).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("HTTP ${response.code}")
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: error("Kein Speicherort verfügbar")
                dir.mkdirs()
                val file = File(dir, fileName)
                response.body.byteStream().use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            }
        }
    }
}
