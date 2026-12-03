package com.kirkanos.ourspots.ui.screens.spotform

import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.StarRatingInput
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.util.Formatters
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SpotFormScreen(
    viewModel: SpotFormViewModel,
    onSaved: (spotId: String, offline: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }

    fun doLocate() {
        val manager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as? LocationManager
        val provider = when {
            manager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true -> LocationManager.GPS_PROVIDER
            manager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true -> LocationManager.NETWORK_PROVIDER
            else -> null
        }
        if (!hasLocationPermission || manager == null || provider == null) {
            viewModel.locateFailed("Der Standort konnte nicht ermittelt werden.")
            return
        }
        @Suppress("MissingPermission")
        val last = manager.getLastKnownLocation(provider)
        if (last == null) {
            viewModel.locateFailed("Der Standort konnte nicht ermittelt werden.")
        } else {
            viewModel.locate(last.latitude, last.longitude, last.accuracy.toInt())
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasLocationPermission = granted
        if (granted) doLocate() else viewModel.locateFailed("Der Zugriff auf den Standort wurde abgelehnt.")
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission) doLocate() else permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) pendingPhotoFile?.let { viewModel.addPhoto(it.absolutePath) }
        pendingPhotoFile = null
    }

    LaunchedEffect(uiState.savedSpotId) {
        uiState.savedSpotId?.let { onSaved(it, uiState.savedOffline) }
    }

    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Hier bin ich", style = MaterialTheme.typography.headlineSmall) }

        item {
            when (val gps = uiState.gps) {
                is GpsState.Locating -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    Text("Standort wird ermittelt …", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                is GpsState.Error -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(gps.message, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = {
                        viewModel.retryLocate()
                        if (hasLocationPermission) doLocate() else permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }) {
                        Icon(OurSpotsIcons.Crosshair, contentDescription = null)
                        Text(" Nochmal versuchen")
                    }
                }
                is GpsState.Ready -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text(
                                Formatters.coords(gps.lat, gps.lon),
                                fontFamily = com.kirkanos.ourspots.ui.theme.OurSpotsFonts.monoFamily,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                "Genauigkeit ca. ${gps.accuracyM} m",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(onClick = {
                            viewModel.retryLocate()
                            doLocate()
                        }) {
                            Icon(OurSpotsIcons.Crosshair, contentDescription = null)
                            Text(" Neu messen")
                        }
                    }
                    uiState.address?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }

        item {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::updateName,
                label = { Text("Name") },
                placeholder = { Text("Wird sonst aus dem Datum gebildet") },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Art", style = MaterialTheme.typography.labelMedium)
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.kirkanos.ourspots.network.dto.SpotType.entries.forEach { t ->
                        FilterChip(selected = uiState.type == t, onClick = { viewModel.updateType(t) }, label = { Text(t.label) })
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = uiState.nights,
                onValueChange = viewModel::updateNights,
                label = { Text("Nächte") },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            Column {
                Text("Bewertung", style = MaterialTheme.typography.labelMedium)
                StarRatingInput(rating = uiState.rating, onRatingChange = viewModel::updateRating)
            }
        }

        if (uiState.trips.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Zur Reise", style = MaterialTheme.typography.labelMedium)
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = uiState.tripId == null, onClick = { viewModel.updateTrip(null) }, label = { Text("Keiner Reise zuordnen") })
                        uiState.trips.forEach { trip ->
                            FilterChip(selected = uiState.tripId == trip.id, onClick = { viewModel.updateTrip(trip.id) }, label = { Text(trip.title) })
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    val file = File(File(context.filesDir, "captures").apply { mkdirs() }, "foto-${System.currentTimeMillis()}.jpg")
                    pendingPhotoFile = file
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    cameraLauncher.launch(uri)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(OurSpotsIcons.Camera, contentDescription = null)
                Text(
                    if (uiState.photos.isEmpty()) " Fotos aufnehmen" else " ${uiState.photos.size} ${if (uiState.photos.size == 1) "Foto" else "Fotos"} aufgenommen",
                )
            }
        }

        uiState.saveError?.let { item { ErrorState(it) } }
        uiState.uploadNote?.let { item { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } }

        item {
            Button(
                onClick = viewModel::submit,
                enabled = uiState.gps is GpsState.Ready && !uiState.saving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (uiState.saving) "Wird gespeichert …" else "Stellplatz speichern")
            }
        }
    }
}
