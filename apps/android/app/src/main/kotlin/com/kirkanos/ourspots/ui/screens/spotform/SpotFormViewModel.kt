package com.kirkanos.ourspots.ui.screens.spotform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.GeocodeRepository
import com.kirkanos.ourspots.data.SpotSaveOutcome
import com.kirkanos.ourspots.data.SpotsRepository
import com.kirkanos.ourspots.data.TripsRepository
import com.kirkanos.ourspots.network.dto.SpotInput
import com.kirkanos.ourspots.network.dto.SpotSource
import com.kirkanos.ourspots.network.dto.SpotType
import com.kirkanos.ourspots.network.dto.TripDto
import com.kirkanos.ourspots.network.dto.TripStatus
import com.kirkanos.ourspots.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

sealed interface GpsState {
    data object Locating : GpsState
    data class Ready(val lat: Double, val lon: Double, val accuracyM: Int) : GpsState
    data class Error(val message: String) : GpsState
}

data class SpotFormUiState(
    val gps: GpsState = GpsState.Locating,
    val address: String? = null,
    val country: String? = null,
    val name: String = "",
    val type: SpotType = SpotType.STELLPLATZ,
    val nights: String = "1",
    val rating: Int? = null,
    val trips: List<TripDto> = emptyList(),
    val tripId: String? = null,
    val photos: List<String> = emptyList(),
    val saving: Boolean = false,
    val uploadNote: String? = null,
    val saveError: String? = null,
    val savedSpotId: String? = null,
    val savedOffline: Boolean = false,
)

/** Spiegelt CapturePage.tsx: Schnellerfassung per GPS, Name, Foto. */
class SpotFormViewModel(
    private val spotsRepository: SpotsRepository,
    private val tripsRepository: TripsRepository,
    private val geocodeRepository: GeocodeRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SpotFormUiState())
    val uiState: StateFlow<SpotFormUiState> = _uiState

    init {
        viewModelScope.launch {
            tripsRepository.list().onSuccess { trips ->
                _uiState.update {
                    it.copy(trips = trips, tripId = it.tripId ?: trips.firstOrNull { t -> t.status == TripStatus.ACTIVE }?.id)
                }
            }
        }
    }

    fun locate(lat: Double, lon: Double, accuracyM: Int) {
        _uiState.update { it.copy(gps = GpsState.Ready(lat, lon, accuracyM)) }
        viewModelScope.launch {
            geocodeRepository.reverse(lat, lon).getOrNull()?.let { place ->
                _uiState.update { state ->
                    state.copy(
                        address = place.displayName,
                        country = place.country,
                        name = state.name.ifBlank { place.displayName.substringBefore(",").trim() },
                    )
                }
            }
        }
    }

    fun locateFailed(message: String) = _uiState.update { it.copy(gps = GpsState.Error(message)) }
    fun retryLocate() = _uiState.update { it.copy(gps = GpsState.Locating) }

    fun updateName(value: String) = _uiState.update { it.copy(name = value) }
    fun updateType(value: SpotType) = _uiState.update { it.copy(type = value) }
    fun updateNights(value: String) = _uiState.update { it.copy(nights = value) }
    fun updateRating(value: Int?) = _uiState.update { it.copy(rating = value) }
    fun updateTrip(value: String?) = _uiState.update { it.copy(tripId = value) }
    fun addPhoto(path: String) = _uiState.update { it.copy(photos = it.photos + path) }

    fun submit() {
        val state = _uiState.value
        val gps = state.gps as? GpsState.Ready ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, saveError = null) }
            val input = SpotInput(
                tripId = state.tripId,
                name = state.name.trim().ifBlank { "Stellplatz vom ${Formatters.todayIso()}" },
                lat = gps.lat,
                lon = gps.lon,
                address = state.address,
                country = state.country,
                type = state.type,
                visitedAt = Formatters.todayIso(),
                nights = state.nights.toIntOrNull(),
                rating = state.rating,
                source = SpotSource.GPS,
            )
            spotsRepository.save(null, input).fold(
                onSuccess = { outcome ->
                    val spot = when (outcome) {
                        is SpotSaveOutcome.Saved -> outcome.spot
                        is SpotSaveOutcome.Queued -> outcome.spot
                    }
                    val offline = outcome is SpotSaveOutcome.Queued
                    for ((index, path) in state.photos.withIndex()) {
                        _uiState.update { it.copy(uploadNote = "Foto ${index + 1} von ${state.photos.size} wird hochgeladen …") }
                        spotsRepository.uploadPhoto(spot.id, File(path))
                    }
                    _uiState.update {
                        it.copy(saving = false, uploadNote = null, savedSpotId = spot.id, savedOffline = offline)
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(saving = false, uploadNote = null, saveError = e.message ?: "Speichern fehlgeschlagen") }
                },
            )
        }
    }
}
