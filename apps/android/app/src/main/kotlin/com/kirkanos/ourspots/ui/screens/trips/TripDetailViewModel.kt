package com.kirkanos.ourspots.ui.screens.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.TripsRepository
import com.kirkanos.ourspots.data.VehiclesRepository
import com.kirkanos.ourspots.network.dto.TripDto
import com.kirkanos.ourspots.network.dto.TripInput
import com.kirkanos.ourspots.network.dto.TripMemberInput
import com.kirkanos.ourspots.network.dto.TripRole
import com.kirkanos.ourspots.network.dto.VehicleDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TripDetailUiState(
    val loading: Boolean = true,
    val trip: TripDto? = null,
    val error: String? = null,
    val vehicles: List<VehicleDto> = emptyList(),
    val savingSettings: Boolean = false,
    val settingsIssue: String? = null,
    val deleting: Boolean = false,
    val deleteError: String? = null,
    val memberBusy: Boolean = false,
    val memberError: String? = null,
)

/** Rund um die Reise selbst: Stammdaten, Mitreisende, Loeschen – die Tab-Inhalte haben eigene ViewModels. */
class TripDetailViewModel(
    private val tripsRepository: TripsRepository,
    private val vehiclesRepository: VehiclesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TripDetailUiState())
    val uiState: StateFlow<TripDetailUiState> = _uiState.asStateFlow()

    private var requestedId: String? = null

    fun load(tripId: String) {
        if (requestedId == tripId && !_uiState.value.loading) return
        requestedId = tripId
        viewModelScope.launch {
            _uiState.value = TripDetailUiState(loading = true)
            val tripResult = tripsRepository.get(tripId)
            val vehicles = vehiclesRepository.list().getOrDefault(emptyList())
            tripResult.fold(
                onSuccess = { trip -> _uiState.value = TripDetailUiState(loading = false, trip = trip, vehicles = vehicles) },
                onFailure = {
                    _uiState.value = TripDetailUiState(loading = false, error = "Reise konnte nicht geladen werden.")
                },
            )
        }
    }

    fun retry() {
        requestedId?.let { id -> requestedId = null; load(id) }
    }

    fun saveSettings(input: TripInput, onDone: () -> Unit) {
        val tripId = _uiState.value.trip?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(savingSettings = true, settingsIssue = null) }
            tripsRepository.update(tripId, input).fold(
                onSuccess = { trip ->
                    _uiState.update { it.copy(savingSettings = false, trip = trip) }
                    onDone()
                },
                onFailure = { e ->
                    _uiState.update { it.copy(savingSettings = false, settingsIssue = e.message ?: "Speichern fehlgeschlagen") }
                },
            )
        }
    }

    fun deleteTrip(onDeleted: () -> Unit) {
        val tripId = _uiState.value.trip?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(deleting = true, deleteError = null) }
            tripsRepository.remove(tripId).fold(
                onSuccess = { onDeleted() },
                onFailure = { e -> _uiState.update { it.copy(deleting = false, deleteError = e.message ?: "Löschen fehlgeschlagen") } },
            )
        }
    }

    fun addMember(email: String, role: TripRole) {
        val tripId = _uiState.value.trip?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(memberBusy = true, memberError = null) }
            tripsRepository.addMember(tripId, TripMemberInput(email, role)).fold(
                onSuccess = {
                    _uiState.update { it.copy(memberBusy = false) }
                    retry()
                },
                onFailure = { e -> _uiState.update { it.copy(memberBusy = false, memberError = e.message ?: "Hinzufügen fehlgeschlagen") } },
            )
        }
    }

    fun removeMember(userId: String) {
        val tripId = _uiState.value.trip?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(memberBusy = true) }
            tripsRepository.removeMember(tripId, userId).fold(
                onSuccess = {
                    _uiState.update { it.copy(memberBusy = false) }
                    retry()
                },
                onFailure = { _uiState.update { it.copy(memberBusy = false) } },
            )
        }
    }
}
