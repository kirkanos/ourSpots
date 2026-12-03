package com.kirkanos.ourspots.data

import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.Amenity
import com.kirkanos.ourspots.network.dto.SpotDto
import com.kirkanos.ourspots.network.dto.SpotInput
import com.kirkanos.ourspots.network.dto.SpotType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.IOException
import java.util.UUID

/** Spiegelt die Filterleiste der Stellplatzliste im Web (SpotsPage.tsx). */
data class SpotFilter(
    val query: String = "",
    val type: SpotType? = null,
    val minRating: Int? = null,
    val maxPrice: Double? = null,
    val amenities: Set<Amenity> = emptySet(),
) {
    val activeCount: Int
        get() = listOfNotNull(type, minRating, maxPrice).size + amenities.size +
            if (query.isNotBlank()) 1 else 0
}

/** Ergebnis eines Speicherversuchs: online durchgereicht oder offline in die Outbox vorgemerkt. */
sealed interface SpotSaveOutcome {
    data class Saved(val spot: SpotDto) : SpotSaveOutcome
    data class Queued(val spot: SpotDto) : SpotSaveOutcome
}

class SpotsRepository(
    private val api: ApiClient,
    private val outboxRepository: OutboxRepository,
) {
    suspend fun search(filter: SpotFilter): Result<List<SpotDto>> {
        val pending = outboxRepository.pendingSpots()
        return runCatching {
            api.spotsApi.search(
                q = filter.query.ifBlank { null },
                type = filter.type?.name?.lowercase(),
                minRating = filter.minRating,
                maxPrice = filter.maxPrice,
                amenities = filter.amenities.map { it.name.lowercase() },
            ).items
        }.fold(
            onSuccess = { items -> Result.success(mergePending(items, pending) { matchesFilter(it, filter) }) },
            onFailure = { e ->
                if (e is IOException && pending.isNotEmpty()) {
                    Result.success(mergePending(emptyList(), pending) { matchesFilter(it, filter) })
                } else {
                    Result.failure(e)
                }
            },
        )
    }

    suspend fun get(id: String): Result<SpotDto> =
        runCatching { api.spotsApi.get(id) }.fold(
            onSuccess = { Result.success(it) },
            onFailure = { e ->
                outboxRepository.pendingSpot(id)?.let { Result.success(it) } ?: Result.failure(e)
            },
        )

    /** Fuer den "Stellplaetze"-Tab der Reise-Detailansicht. */
    suspend fun forTrip(tripId: String): Result<List<SpotDto>> {
        val pending = outboxRepository.pendingSpots()
        return runCatching {
            api.spotsApi.search(tripId = tripId, sort = "visitedAt", order = "asc", limit = 200).items
        }.fold(
            onSuccess = { items -> Result.success(mergePending(items, pending) { it.tripId == tripId }) },
            onFailure = { e ->
                if (e is IOException && pending.isNotEmpty()) {
                    Result.success(mergePending(emptyList(), pending) { it.tripId == tripId })
                } else {
                    Result.failure(e)
                }
            },
        )
    }

    /**
     * Legt einen Stellplatz an oder aendert ihn. Schlaegt der Versuch an einem
     * Netzfehler fehl (nicht an einer inhaltlichen Ablehnung), landet er in der
     * Outbox und wird optimistisch so angezeigt, als waere er schon da.
     */
    suspend fun save(id: String?, input: SpotInput): Result<SpotSaveOutcome> {
        val spotId = id ?: UUID.randomUUID().toString()
        return runCatching { api.spotsApi.upsert(spotId, input) }.fold(
            onSuccess = { Result.success(SpotSaveOutcome.Saved(it)) },
            onFailure = { e ->
                if (e is IOException) {
                    val optimistic = optimisticSpot(spotId, input)
                    Result.success(SpotSaveOutcome.Queued(outboxRepository.queueSpot(spotId, input, optimistic)))
                } else {
                    Result.failure(e)
                }
            },
        )
    }

    /** Laedt ein Foto hoch oder merkt es fuer die Outbox vor, wenn gerade kein Netz da ist. */
    suspend fun uploadPhoto(spotId: String, file: File): Result<Boolean> =
        runCatching {
            val body = file.asRequestBody("image/jpeg".toMediaType())
            val part = MultipartBody.Part.createFormData("file", file.name, body)
            api.spotsApi.uploadPhoto(spotId, part)
        }.fold(
            onSuccess = { Result.success(true) },
            onFailure = { e ->
                if (e is IOException) {
                    outboxRepository.queuePhoto(spotId, file, "image/jpeg")
                    Result.success(false)
                } else {
                    Result.failure(e)
                }
            },
        )

    private fun matchesFilter(spot: SpotDto, filter: SpotFilter): Boolean {
        if (filter.type != null && spot.type != filter.type) return false
        if (filter.query.isNotBlank()) {
            val needle = filter.query.lowercase()
            val haystack = "${spot.name} ${spot.address ?: ""} ${spot.notes ?: ""}".lowercase()
            if (!haystack.contains(needle)) return false
        }
        return true
    }

    /** Noch nicht uebertragene Stellplaetze in die Serverantwort einweben – wie mergePending() in hooks.ts. */
    private fun mergePending(server: List<SpotDto>, pending: List<SpotDto>, matches: (SpotDto) -> Boolean): List<SpotDto> {
        val relevant = pending.filter(matches)
        if (relevant.isEmpty()) return server
        val known = server.map { it.id }.toSet()
        val extra = relevant.filterNot { known.contains(it.id) }
        return extra + server
    }

    private fun optimisticSpot(id: String, input: SpotInput): SpotDto {
        val now = java.time.Instant.now().toString()
        return SpotDto(
            id = id, tripId = input.tripId, name = input.name, lat = input.lat, lon = input.lon,
            address = input.address, country = input.country, type = input.type, visitedAt = input.visitedAt,
            nights = input.nights, rating = input.rating, pricePerNight = input.pricePerNight,
            currency = input.currency, notes = input.notes, isPrivateNote = input.isPrivateNote,
            source = input.source, amenities = input.amenities, photos = emptyList(),
            createdAt = now, updatedAt = now,
        )
    }
}
