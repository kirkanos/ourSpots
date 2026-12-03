package com.kirkanos.ourspots.ui.screens.spots

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.SpotFilter
import com.kirkanos.ourspots.data.SpotsRepository
import com.kirkanos.ourspots.network.dto.SpotDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SpotsListUiState(
    val loading: Boolean = true,
    val spots: List<SpotDto> = emptyList(),
    val filter: SpotFilter = SpotFilter(),
    val filterSheetOpen: Boolean = false,
    val error: String? = null,
)

class SpotsListViewModel(private val spotsRepository: SpotsRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SpotsListUiState())
    val uiState: StateFlow<SpotsListUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            spotsRepository.search(_uiState.value.filter)
                .onSuccess { spots -> _uiState.value = _uiState.value.copy(loading = false, spots = spots) }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        error = "Stellplätze konnten nicht geladen werden.",
                    )
                }
        }
    }

    fun updateFilter(filter: SpotFilter) {
        _uiState.value = _uiState.value.copy(filter = filter)
        load()
    }

    fun setFilterSheetOpen(open: Boolean) {
        _uiState.value = _uiState.value.copy(filterSheetOpen = open)
    }
}
