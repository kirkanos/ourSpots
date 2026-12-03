package com.kirkanos.ourspots.ui.screens.entdecken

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kirkanos.ourspots.network.dto.PublicTripListeDto
import com.kirkanos.ourspots.ui.components.EmptyState
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.ui.components.NeutralBadge
import com.kirkanos.ourspots.util.Formatters

@Composable
fun EntdeckenListScreen(viewModel: EntdeckenListViewModel, onOpenTrip: (String) -> Unit, modifier: Modifier = Modifier) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Reisen entdecken", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Öffentlich geteilte Wohnmobil-Reisen mit Route, Stationen und Fotos.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        when {
            uiState.loading -> LoadingState()
            uiState.error != null -> ErrorState(uiState.error!!, onRetry = viewModel::load)
            uiState.trips.isEmpty() -> EmptyState("Hier ist noch nichts öffentlich. Wer angemeldet ist, kann eigene Reisen in den Reisedaten freigeben.")
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(uiState.trips, key = { it.id }) { trip -> EntdeckenCard(trip, onClick = { onOpenTrip(trip.id) }) }
            }
        }
    }
}

@Composable
private fun EntdeckenCard(trip: PublicTripListeDto, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(trip.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (trip.startDate != null || trip.endDate != null) NeutralBadge(Formatters.dateRange(trip.startDate, trip.endDate))
                trip.distanceM?.let { NeutralBadge(Formatters.km(it)) }
                if (trip.spotCount > 0) NeutralBadge("${trip.spotCount} Stellplätze")
            }
            trip.description?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("von ${trip.ownerName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
