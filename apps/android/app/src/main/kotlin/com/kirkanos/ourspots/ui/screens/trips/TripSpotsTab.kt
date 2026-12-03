package com.kirkanos.ourspots.ui.screens.trips

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.SpotsRepository
import com.kirkanos.ourspots.network.dto.SpotDto
import com.kirkanos.ourspots.ui.components.EmptyState
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TripSpotsUiState(
    val loading: Boolean = true,
    val spots: List<SpotDto> = emptyList(),
    val error: String? = null,
)

/** Spiegelt TripSpots in TripDetailPage.tsx – die Stellplaetze dieser Reise. */
class TripSpotsViewModel(private val spotsRepository: SpotsRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TripSpotsUiState())
    val uiState: StateFlow<TripSpotsUiState> = _uiState

    private var requestedTripId: String? = null

    fun load(tripId: String) {
        if (requestedTripId == tripId && !_uiState.value.loading) return
        requestedTripId = tripId
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            spotsRepository.forTrip(tripId).fold(
                onSuccess = { spots -> _uiState.update { it.copy(loading = false, spots = spots) } },
                onFailure = { _uiState.update { it.copy(loading = false, error = "Stellplätze konnten nicht geladen werden.") } },
            )
        }
    }
}

@Composable
fun TripSpotsTab(
    tripId: String,
    viewModel: TripSpotsViewModel,
    onOpenSpot: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(tripId) { viewModel.load(tripId) }
    val uiState by viewModel.uiState.collectAsState()

    when {
        uiState.loading -> LoadingState(modifier = modifier.fillMaxSize())
        uiState.error != null -> ErrorState(uiState.error!!, modifier = modifier.fillMaxSize())
        uiState.spots.isEmpty() -> EmptyState(
            "Zu dieser Reise ist noch kein Stellplatz erfasst.",
            modifier = modifier.fillMaxSize(),
        )
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(uiState.spots, key = { it.id }) { spot ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenSpot(spot.id) },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(spot.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(
                            Formatters.date(spot.visitedAt),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
