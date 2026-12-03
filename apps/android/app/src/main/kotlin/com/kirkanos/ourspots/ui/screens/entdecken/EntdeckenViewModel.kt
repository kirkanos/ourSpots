package com.kirkanos.ourspots.ui.screens.entdecken

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.PublicRepository
import com.kirkanos.ourspots.network.dto.PublicTripDto
import com.kirkanos.ourspots.network.dto.PublicTripListeDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EntdeckenListUiState(val loading: Boolean = true, val trips: List<PublicTripListeDto> = emptyList(), val error: String? = null)

/** Spiegelt EntdeckenPage.tsx: oeffentlich geteilte Reisen, ohne Anmeldung sichtbar. */
class EntdeckenListViewModel(private val repository: PublicRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(EntdeckenListUiState())
    val uiState: StateFlow<EntdeckenListUiState> = _uiState

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            repository.liste().fold(
                onSuccess = { trips -> _uiState.update { it.copy(loading = false, trips = trips) } },
                onFailure = { _uiState.update { it.copy(loading = false, error = "Reisen konnten nicht geladen werden.") } },
            )
        }
    }
}

data class EntdeckenTripUiState(val loading: Boolean = true, val trip: PublicTripDto? = null, val error: String? = null)

class EntdeckenTripViewModel(private val repository: PublicRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(EntdeckenTripUiState())
    val uiState: StateFlow<EntdeckenTripUiState> = _uiState

    private var requested: String? = null

    fun load(id: String) {
        if (requested == id) return
        requested = id
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            repository.reise(id).fold(
                onSuccess = { trip -> _uiState.update { it.copy(loading = false, trip = trip) } },
                onFailure = { _uiState.update { it.copy(loading = false, error = "Diese Reise gibt es hier nicht. Sie wurde nicht öffentlich geteilt oder inzwischen wieder zurückgezogen.") } },
            )
        }
    }
}
