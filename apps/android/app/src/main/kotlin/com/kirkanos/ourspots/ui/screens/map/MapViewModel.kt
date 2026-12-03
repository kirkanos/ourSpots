package com.kirkanos.ourspots.ui.screens.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.SpotFilter
import com.kirkanos.ourspots.data.SpotsRepository
import com.kirkanos.ourspots.network.dto.SpotDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MapUiState(
    val loading: Boolean = true,
    val spots: List<SpotDto> = emptyList(),
    val selected: SpotDto? = null,
    val error: String? = null,
)

class MapViewModel(private val spotsRepository: SpotsRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            spotsRepository.search(SpotFilter())
                .onSuccess { spots -> _uiState.value = _uiState.value.copy(loading = false, spots = spots) }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        error = "Stellplätze konnten nicht geladen werden.",
                    )
                }
        }
    }

    fun select(spot: SpotDto?) {
        _uiState.value = _uiState.value.copy(selected = spot)
    }
}
