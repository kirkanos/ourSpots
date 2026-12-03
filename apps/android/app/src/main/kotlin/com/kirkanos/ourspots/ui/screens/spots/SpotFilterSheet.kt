package com.kirkanos.ourspots.ui.screens.spots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kirkanos.ourspots.data.SpotFilter
import com.kirkanos.ourspots.network.dto.Amenity
import com.kirkanos.ourspots.network.dto.SpotType

/** Spiegelt die Filterleiste in SpotsPage.tsx: Art, Mindestbewertung, Hoechstpreis, Ausstattung. */
@Composable
fun SpotFilterSheet(
    filter: SpotFilter,
    onApply: (SpotFilter) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var type by remember(filter) { mutableStateOf(filter.type) }
    var minRating by remember(filter) { mutableStateOf(filter.minRating) }
    var maxPriceText by remember(filter) { mutableStateOf(filter.maxPrice?.toString() ?: "") }
    var amenities by remember(filter) { mutableStateOf(filter.amenities) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Filter", style = MaterialTheme.typography.titleMedium)

        Text("Art", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = type == null, onClick = { type = null }, label = { Text("Alle") })
            SpotType.entries.forEach { candidate ->
                FilterChip(
                    selected = type == candidate,
                    onClick = { type = if (type == candidate) null else candidate },
                    label = { Text(candidate.label) },
                )
            }
        }

        Text("Mindestbewertung", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = minRating == null, onClick = { minRating = null }, label = { Text("Egal") })
            (1..5).forEach { stars ->
                FilterChip(
                    selected = minRating == stars,
                    onClick = { minRating = if (minRating == stars) null else stars },
                    label = { Text("$stars★") },
                )
            }
        }

        OutlinedTextField(
            value = maxPriceText,
            onValueChange = { maxPriceText = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Höchstpreis pro Nacht (€)") },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Ausstattung", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Amenity.entries.forEach { amenity ->
                FilterChip(
                    selected = amenity in amenities,
                    onClick = {
                        amenities = if (amenity in amenities) amenities - amenity else amenities + amenity
                    },
                    label = { Text(amenity.label) },
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f)) {
                Text("Filter zurücksetzen")
            }
            androidx.compose.material3.Button(
                onClick = {
                    onApply(
                        filter.copy(
                            type = type,
                            minRating = minRating,
                            maxPrice = maxPriceText.toDoubleOrNull(),
                            amenities = amenities,
                        ),
                    )
                },
                modifier = Modifier.weight(1f),
            ) {
                Text("Anwenden")
            }
        }
    }
}
