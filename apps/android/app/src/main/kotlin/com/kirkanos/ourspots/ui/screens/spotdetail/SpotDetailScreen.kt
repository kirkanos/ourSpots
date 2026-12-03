package com.kirkanos.ourspots.ui.screens.spotdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.kirkanos.ourspots.network.dto.SpotDto
import com.kirkanos.ourspots.network.photoUrl
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.ui.components.NeutralBadge
import com.kirkanos.ourspots.ui.components.StarRating
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.ui.screens.map.StaticSpotMap
import com.kirkanos.ourspots.ui.theme.OurSpotsFonts
import com.kirkanos.ourspots.util.Formatters

@Composable
fun SpotDetailScreen(
    spotId: String,
    viewModel: SpotDetailViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(spotId) { viewModel.load(spotId) }
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(uiState.spot?.name ?: "Stellplatz") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(OurSpotsIcons.Back, contentDescription = "Zurück")
                    }
                },
            )
        },
    ) { padding ->
        when {
            uiState.loading -> LoadingState(modifier = Modifier.padding(padding))
            uiState.error != null -> ErrorState(
                uiState.error!!,
                onRetry = viewModel::retry,
                modifier = Modifier.padding(padding),
            )
            uiState.spot != null -> SpotDetailContent(spot = uiState.spot!!, modifier = Modifier.padding(padding))
        }
    }
}

@Composable
private fun SpotDetailContent(spot: SpotDto, modifier: Modifier = Modifier) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeutralBadge(spot.type.label)
                StarRating(rating = spot.rating)
            }
        }

        item {
            StaticSpotMap(
                spot = spot,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
        }

        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FactRow("Übernachtet am", Formatters.date(spot.visitedAt))
                    FactRow("Nächte", spot.nights?.toString() ?: "–", mono = true)
                    FactRow("Preis pro Nacht", Formatters.money(spot.pricePerNight, spot.currency), mono = true)
                    FactRow("Adresse", spot.address ?: "–")
                    FactRow("Koordinaten", Formatters.coords(spot.lat, spot.lon), mono = true)
                }
            }
        }

        if (spot.amenities.isNotEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Ausstattung", style = MaterialTheme.typography.titleSmall)
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 8.dp))
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            spot.amenities.forEach { amenity -> NeutralBadge(amenity.label) }
                        }
                    }
                }
            }
        }

        if (!spot.notes.isNullOrBlank()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Notizen", style = MaterialTheme.typography.titleSmall)
                        Text(
                            spot.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }

        if (spot.photos.isNotEmpty()) {
            item {
                Text("Fotos", style = MaterialTheme.typography.titleSmall)
            }
            item {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 100.dp),
                    modifier = Modifier.height(110.dp * (spot.photos.size / 3 + 1)),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(spot.photos, key = { it.id }) { photo ->
                        AsyncImage(
                            model = photoUrl(photo.id),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FactRow(label: String, value: String, mono: Boolean = false) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = if (mono) OurSpotsFonts.monoFamily else null,
        )
    }
}
