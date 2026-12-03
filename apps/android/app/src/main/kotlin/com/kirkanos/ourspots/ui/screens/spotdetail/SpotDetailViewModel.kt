package com.kirkanos.ourspots.ui.screens.spotdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.SpotsRepository
import com.kirkanos.ourspots.network.dto.SpotDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SpotDetailUiState(
    val loading: Boolean = true,
    val spot: SpotDto? = null,
    val error: String? = null,
)

class SpotDetailViewModel(private val spotsRepository: SpotsRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SpotDetailUiState())
    val uiState: StateFlow<SpotDetailUiState> = _uiState.asStateFlow()

    private var requestedId: String? = null

    fun load(id: String) {
        if (requestedId == id && !_uiState.value.loading) return
        requestedId = id
        viewModelScope.launch {
            _uiState.value = SpotDetailUiState(loading = true)
            spotsRepository.get(id)
                .onSuccess { spot -> _uiState.value = SpotDetailUiState(loading = false, spot = spot) }
                .onFailure {
                    _uiState.value = SpotDetailUiState(
                        loading = false,
                        error = "Stellplatz konnte nicht geladen werden.",
                    )
                }
        }
    }

    fun retry() {
        requestedId?.let { id ->
            requestedId = null
            load(id)
        }
    }
}
