package com.kirkanos.ourspots.data

import android.content.Context
import com.kirkanos.ourspots.network.dto.SpotDto
import com.kirkanos.ourspots.network.dto.SpotInput
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class OutboxEntry(
    val id: String,
    val kind: String, // "spot" | "photo"
    val spotId: String,
    val createdAt: Long,
    val attempts: Int = 0,
    val failedReason: String? = null,
    val input: SpotInput? = null,
    val photoId: String? = null,
)

@Serializable
data class PendingPhoto(val id: String, val spotId: String, val filePath: String, val filename: String)

@Serializable
private data class OutboxState(
    val entries: List<OutboxEntry> = emptyList(),
    val pendingSpots: Map<String, SpotDto> = emptyMap(),
    val pendingPhotos: Map<String, PendingPhoto> = emptyMap(),
)

/**
 * Dasselbe Prinzip wie offline/db.ts im Web, nur ohne IndexedDB: Fuer die
 * Handvoll Eintraege, die dieser Prototyp je anhaeuft, genuegt ein einzelner
 * JSON-Blob in SharedPreferences (wie schon bei PersistentCookieJar) statt
 * Room mit eigenem Annotationsprozessor.
 */
class OutboxStore(context: Context) {
    private val prefs = context.getSharedPreferences("outbox", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()

    private fun read(): OutboxState {
        val raw = prefs.getString(KEY, null) ?: return OutboxState()
        return runCatching { json.decodeFromString(OutboxState.serializer(), raw) }.getOrDefault(OutboxState())
    }

    private fun write(state: OutboxState) {
        prefs.edit().putString(KEY, json.encodeToString(OutboxState.serializer(), state)).apply()
    }

    suspend fun entries(): List<OutboxEntry> = mutex.withLock { read().entries }

    suspend fun pendingSpots(): List<SpotDto> = mutex.withLock { read().pendingSpots.values.toList() }

    suspend fun pendingSpot(id: String): SpotDto? = mutex.withLock { read().pendingSpots[id] }

    suspend fun queueSpot(id: String, input: SpotInput, optimistic: SpotDto) = mutex.withLock {
        val state = read()
        val entry = OutboxEntry(id = "spot:$id", kind = "spot", spotId = id, createdAt = System.currentTimeMillis(), input = input)
        write(
            state.copy(
                entries = state.entries.filterNot { it.id == entry.id } + entry,
                pendingSpots = state.pendingSpots + (id to optimistic),
            ),
        )
    }

    suspend fun queuePhoto(spotId: String, filePath: String, filename: String): String = mutex.withLock {
        val state = read()
        val photoId = java.util.UUID.randomUUID().toString()
        val entry = OutboxEntry(
            id = "photo:$photoId", kind = "photo", spotId = spotId,
            createdAt = System.currentTimeMillis(), photoId = photoId,
        )
        write(
            state.copy(
                entries = state.entries + entry,
                pendingPhotos = state.pendingPhotos + (photoId to PendingPhoto(photoId, spotId, filePath, filename)),
            ),
        )
        photoId
    }

    suspend fun pendingPhoto(photoId: String): PendingPhoto? = mutex.withLock { read().pendingPhotos[photoId] }

    suspend fun markAttempt(entryId: String, failedReason: String?) = mutex.withLock {
        val state = read()
        write(
            state.copy(
                entries = state.entries.map {
                    if (it.id == entryId) it.copy(attempts = it.attempts + 1, failedReason = failedReason) else it
                },
            ),
        )
    }

    suspend fun remove(entry: OutboxEntry) = mutex.withLock {
        val state = read()
        write(
            state.copy(
                entries = state.entries.filterNot { it.id == entry.id },
                pendingSpots = if (entry.kind == "spot") state.pendingSpots - entry.spotId else state.pendingSpots,
                pendingPhotos = if (entry.photoId != null) state.pendingPhotos - entry.photoId else state.pendingPhotos,
            ),
        )
    }

    suspend fun discardFailed() = mutex.withLock {
        val state = read()
        val failed = state.entries.filter { it.failedReason != null }
        write(
            state.copy(
                entries = state.entries.filterNot { it.failedReason != null },
                pendingSpots = state.pendingSpots - failed.filter { it.kind == "spot" }.map { it.spotId }.toSet(),
                pendingPhotos = state.pendingPhotos - failed.mapNotNull { it.photoId }.toSet(),
            ),
        )
    }

    private companion object {
        const val KEY = "state"
    }
}
