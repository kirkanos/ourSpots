package com.kirkanos.ourspots.ui.screens.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.TripsRepository
import com.kirkanos.ourspots.network.dto.TripDto
import com.kirkanos.ourspots.network.dto.TripInput
import com.kirkanos.ourspots.network.dto.TripStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TripsListUiState(
    val loading: Boolean = true,
    val trips: List<TripDto> = emptyList(),
    val error: String? = null,
    val creating: Boolean = false,
    val title: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val saveIssue: String? = null,
    val saving: Boolean = false,
)

/** Spiegelt TripsPage.tsx: Liste eigener und geteilter Reisen plus Anlegen-Formular. */
class TripsListViewModel(private val repository: TripsRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TripsListUiState())
    val uiState: StateFlow<TripsListUiState> = _uiState

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            repository.list().fold(
                onSuccess = { trips -> _uiState.update { it.copy(loading = false, trips = trips) } },
                onFailure = { e -> _uiState.update { it.copy(loading = false, error = e.message ?: "Reisen konnten nicht geladen werden") } },
            )
        }
    }

    fun setCreating(value: Boolean) {
        _uiState.update { it.copy(creating = value, saveIssue = null) }
    }

    fun updateTitle(value: String) = _uiState.update { it.copy(title = value) }
    fun updateStartDate(value: String) = _uiState.update { it.copy(startDate = value) }
    fun updateEndDate(value: String) = _uiState.update { it.copy(endDate = value) }

    fun create() {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(saveIssue = "Titel darf nicht leer sein") }
            return
        }
        val input = TripInput(
            title = state.title.trim(),
            startDate = state.startDate.ifBlank { null },
            endDate = state.endDate.ifBlank { null },
            status = TripStatus.PLANNED,
        )
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, saveIssue = null) }
            repository.create(input).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(saving = false, creating = false, title = "", startDate = "", endDate = "")
                    }
                    load()
                },
                onFailure = { e ->
                    _uiState.update { it.copy(saving = false, saveIssue = e.message ?: "Reise konnte nicht angelegt werden") }
                },
            )
        }
    }
}
