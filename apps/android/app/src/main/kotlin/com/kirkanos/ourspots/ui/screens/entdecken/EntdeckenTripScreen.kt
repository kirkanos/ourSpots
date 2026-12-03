package com.kirkanos.ourspots.ui.screens.entdecken

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kirkanos.ourspots.network.dto.PublicSpotDto
import com.kirkanos.ourspots.network.dto.PublicTripDto
import com.kirkanos.ourspots.network.publicPhotoUrl
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.ui.components.NeutralBadge
import com.kirkanos.ourspots.ui.components.StarRating
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.util.Formatters

@Composable
fun EntdeckenTripScreen(
    tripId: String,
    viewModel: EntdeckenTripViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(tripId) { viewModel.load(tripId) }
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(uiState.trip?.title ?: "Reise") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(OurSpotsIcons.Back, contentDescription = "Zurück") } },
            )
        },
    ) { padding ->
        when {
            uiState.loading -> LoadingState(modifier = Modifier.padding(padding))
            uiState.error != null -> ErrorState(uiState.error!!, modifier = Modifier.padding(padding))
            uiState.trip != null -> PublicTripContent(trip = uiState.trip!!, herkunft = "von ${uiState.trip!!.ownerName}", modifier = Modifier.padding(padding))
        }
    }
}

@Composable
fun PublicTripContent(trip: PublicTripDto, herkunft: String, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column {
                Text(
                    Formatters.dateRange(trip.startDate, trip.endDate) + " · $herkunft",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                trip.description?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }

        if (trip.waypoints.isNotEmpty() || trip.spots.isNotEmpty()) {
            item {
                PublicTripMap(trip = trip, modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(16.dp)))
            }
        }

        item { Text("Stellplätze", style = MaterialTheme.typography.titleSmall) }
        if (trip.spots.isEmpty()) {
            item { Text("Zu dieser Reise ist kein Stellplatz erfasst.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(trip.spots, key = { it.id }) { spot -> PublicSpotCard(spot) }
    }
}

@Composable
private fun PublicSpotCard(spot: PublicSpotDto) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(spot.name, style = MaterialTheme.typography.bodyLarge)
                StarRating(rating = spot.rating)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NeutralBadge(spot.type.label)
                Text(Formatters.date(spot.visitedAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                spot.pricePerNight?.let { NeutralBadge(Formatters.money(it)) }
            }
            if (spot.amenities.isNotEmpty()) {
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    spot.amenities.forEach { NeutralBadge(it.label) }
                }
            }
            spot.notes?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            if (spot.photoIds.isNotEmpty()) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 90.dp),
                    modifier = Modifier.height(100.dp * (spot.photoIds.size / 3 + 1)),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(spot.photoIds) { photoId ->
                        AsyncImage(
                            model = publicPhotoUrl(photoId),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.aspectRatio(4f / 3f).clip(RoundedCornerShape(8.dp)),
                        )
                    }
                }
            }
        }
    }
}
