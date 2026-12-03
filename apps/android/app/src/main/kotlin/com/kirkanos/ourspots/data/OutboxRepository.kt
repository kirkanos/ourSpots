package com.kirkanos.ourspots.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.SpotDto
import com.kirkanos.ourspots.network.dto.SpotInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException

data class OutboxSnapshot(val pending: Int = 0, val failed: Int = 0, val syncing: Boolean = false, val lastError: String? = null)

/**
 * Portierung von offline/outbox.ts: Schreibvorgaenge, die offline nicht
 * durchkommen, landen hier und werden gesendet, sobald wieder Netz da ist.
 */
class OutboxRepository(
    private val context: Context,
    private val api: ApiClient,
    private val scope: CoroutineScope,
) {
    private val store = OutboxStore(context)
    private val _snapshot = MutableStateFlow(OutboxSnapshot())
    val snapshot: StateFlow<OutboxSnapshot> = _snapshot

    private var running = false

    init {
        scope.launch { publish() }
        scope.launch { flush() }
        watchConnectivity()
    }

    private fun watchConnectivity() {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val request = NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build()
        manager.registerNetworkCallback(
            request,
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    scope.launch { flush() }
                }
            },
        )
    }

    suspend fun pendingSpots(): List<SpotDto> = store.pendingSpots()
    suspend fun pendingSpot(id: String): SpotDto? = store.pendingSpot(id)

    suspend fun queueSpot(id: String, input: SpotInput, optimistic: SpotDto): SpotDto {
        store.queueSpot(id, input, optimistic)
        publish()
        scope.launch { flush() }
        return optimistic
    }

    suspend fun queuePhoto(spotId: String, file: File, mimeType: String) {
        store.queuePhoto(spotId, file.absolutePath, file.name)
        publish()
        scope.launch { flush() }
    }

    suspend fun discardFailed() {
        store.discardFailed()
        publish(lastError = null)
    }

    private suspend fun publish(lastError: String? = _snapshot.value.lastError, syncing: Boolean = _snapshot.value.syncing) {
        val entries = store.entries()
        _snapshot.value = OutboxSnapshot(
            pending = entries.count { it.failedReason == null },
            failed = entries.count { it.failedReason != null },
            syncing = syncing,
            lastError = lastError,
        )
    }

    /** Ueberfaehrt die Warteschlange der Reihe nach – bei einem Netzfehler wird abgebrochen, bei einer Ablehnung weitergemacht. */
    suspend fun flush() {
        if (running) return
        running = true
        publish(syncing = true, lastError = null)
        try {
            val entries = store.entries().filter { it.failedReason == null }.sortedBy { it.createdAt }
            for (entry in entries) {
                try {
                    send(entry)
                    store.remove(entry)
                } catch (e: HttpException) {
                    if (e.code() in 400..499) {
                        store.markAttempt(entry.id, e.message() ?: "Abgelehnt (${e.code()})")
                        continue
                    }
                    publish(syncing = false, lastError = "Server nicht erreichbar")
                    return
                } catch (e: IOException) {
                    publish(syncing = false, lastError = "Kein Netz")
                    return
                }
            }
            publish(syncing = false)
        } finally {
            running = false
        }
    }

    private suspend fun send(entry: OutboxEntry) {
        if (entry.kind == "spot") {
            val input = entry.input ?: return
            api.spotsApi.upsert(entry.spotId, input)
            return
        }
        val photoId = entry.photoId ?: return
        val photo = store.pendingPhoto(photoId) ?: return
        val file = File(photo.filePath)
        if (!file.exists()) return
        val body = file.asRequestBody("image/jpeg".toMediaType())
        val part = MultipartBody.Part.createFormData("file", photo.filename, body)
        api.spotsApi.uploadPhoto(photo.spotId, part)
        file.delete()
    }
}
