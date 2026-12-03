package com.kirkanos.ourspots.ui.screens.trips

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kirkanos.ourspots.network.dto.TripDto
import com.kirkanos.ourspots.network.dto.TripStatus
import com.kirkanos.ourspots.ui.components.DateField
import com.kirkanos.ourspots.ui.components.EmptyState
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.ui.components.NeutralBadge
import com.kirkanos.ourspots.ui.components.WarmBadge
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsListScreen(
    viewModel: TripsListViewModel,
    onOpenTrip: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Reisen", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = { viewModel.setCreating(true) }) {
                Icon(OurSpotsIcons.Plus, contentDescription = null)
                Spacer(Modifier.size(4.dp))
                Text("Neue Reise")
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.loading -> LoadingState()
                uiState.error != null -> ErrorState(uiState.error!!, onRetry = viewModel::load)
                uiState.trips.isEmpty() -> EmptyState(
                    "Noch keine Reise. Leg eine Reise an, um Route, Zwischenziele und Stellplätze an einem Ort zu haben.",
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.trips, key = { it.id }) { trip ->
                        TripCard(trip = trip, onClick = { onOpenTrip(trip.id) })
                    }
                }
            }
        }
    }

    if (uiState.creating) {
        ModalBottomSheet(onDismissRequest = { viewModel.setCreating(false) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Neue Reise", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::updateTitle,
                    label = { Text("Titel") },
                    placeholder = { Text("z. B. Nordsee im Frühjahr") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                DateField("Beginn", uiState.startDate, viewModel::updateStartDate)
                DateField("Ende", uiState.endDate, viewModel::updateEndDate)
                uiState.saveIssue?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = viewModel::create, enabled = !uiState.saving) {
                        Text(if (uiState.saving) "Wird angelegt …" else "Reise anlegen")
                    }
                    OutlinedButton(onClick = { viewModel.setCreating(false) }) { Text("Abbrechen") }
                }
                Spacer(Modifier.size(8.dp))
            }
        }
    }
}

@Composable
private fun TripCard(trip: TripDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    trip.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                if (trip.status == TripStatus.ACTIVE) {
                    WarmBadge(trip.status.label)
                } else {
                    NeutralBadge(trip.status.label)
                }
            }
            Text(
                Formatters.dateRange(trip.startDate, trip.endDate),
                style = MaterialTheme.typography.labelMedium,
                fontFamily = com.kirkanos.ourspots.ui.theme.OurSpotsFonts.monoFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NeutralBadge(
                    if (trip.spotCount == 1) "1 Stellplatz" else "${trip.spotCount} Stellplätze",
                )
                if (trip.myRole != com.kirkanos.ourspots.network.dto.TripRole.OWNER) {
                    NeutralBadge("geteilt mit dir")
                }
            }
        }
    }
}
