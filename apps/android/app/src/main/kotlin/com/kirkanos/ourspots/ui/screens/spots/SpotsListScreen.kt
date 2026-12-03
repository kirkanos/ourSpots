package com.kirkanos.ourspots.ui.screens.spots

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kirkanos.ourspots.data.SpotFilter
import com.kirkanos.ourspots.network.dto.SpotDto
import com.kirkanos.ourspots.network.photoUrl
import com.kirkanos.ourspots.ui.components.EmptyState
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.ui.components.NeutralBadge
import com.kirkanos.ourspots.ui.components.StarRating
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.ui.screens.map.MarkerIcons
import com.kirkanos.ourspots.ui.theme.OurSpotsFonts
import com.kirkanos.ourspots.util.Formatters

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SpotsListScreen(
    viewModel: SpotsListViewModel,
    onOpenSpot: (String) -> Unit,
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
            Text("Stellplätze", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = { /* Anlegen folgt in einem spaeteren Prototyp. */ }, enabled = false) {
                Icon(OurSpotsIcons.Plus, contentDescription = null)
                Spacer(Modifier.size(4.dp))
                Text("Neu")
            }
        }

        OutlinedTextField(
            value = uiState.filter.query,
            onValueChange = { viewModel.updateFilter(uiState.filter.copy(query = it)) },
            placeholder = { Text("Nach Name oder Adresse suchen") },
            leadingIcon = { Icon(OurSpotsIcons.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = { viewModel.setFilterSheetOpen(true) }) {
                Icon(OurSpotsIcons.Filter, contentDescription = null)
                Spacer(Modifier.size(4.dp))
                Text(
                    if (uiState.filter.activeCount > 0) "Filter (${uiState.filter.activeCount})" else "Filter",
                )
            }
            Text(
                "${uiState.spots.size} Stellplätze",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.loading -> LoadingState()
                uiState.error != null -> ErrorState(uiState.error!!, onRetry = viewModel::load)
                uiState.spots.isEmpty() -> EmptyState("Keine Stellplätze gefunden.")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.spots, key = { it.id }) { spot ->
                        SpotCard(spot = spot, onClick = { onOpenSpot(spot.id) })
                    }
                }
            }
        }
    }

    if (uiState.filterSheetOpen) {
        ModalBottomSheet(onDismissRequest = { viewModel.setFilterSheetOpen(false) }) {
            SpotFilterSheet(
                filter = uiState.filter,
                onApply = {
                    viewModel.updateFilter(it)
                    viewModel.setFilterSheetOpen(false)
                },
                onReset = {
                    viewModel.updateFilter(SpotFilter(query = uiState.filter.query))
                    viewModel.setFilterSheetOpen(false)
                },
            )
        }
    }
}

@Composable
private fun SpotCard(spot: SpotDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            val thumbnail = spot.photos.firstOrNull()
            if (thumbnail != null) {
                AsyncImage(
                    model = photoUrl(thumbnail.id),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)),
                )
            } else {
                val typeColor = Color(MarkerIcons.colorFor(spot.type))
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.linearGradient(listOf(typeColor.copy(alpha = 0.3f), typeColor)),
                        ),
                )
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        spot.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    StarRating(rating = spot.rating)
                }
                Text(
                    listOfNotNull(spot.type.label, spot.address).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.size(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        Formatters.date(spot.visitedAt),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = OurSpotsFonts.monoFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    spot.pricePerNight?.let {
                        NeutralBadge(Formatters.money(it, spot.currency))
                    }
                }
            }
        }
    }
}
