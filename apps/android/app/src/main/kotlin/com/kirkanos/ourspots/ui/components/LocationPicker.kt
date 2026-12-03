package com.kirkanos.ourspots.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.kirkanos.ourspots.data.GeocodeRepository
import com.kirkanos.ourspots.network.dto.GeocodeResultDto
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.ui.screens.map.MarkerIcons
import com.kirkanos.ourspots.util.Formatters
import kotlinx.coroutines.delay
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.MapEventsOverlay

data class LocationValue(val lat: Double, val lon: Double, val address: String? = null)

/**
 * Position festlegen – wie LocationField.tsx: eigener Standort, Adresssuche
 * oder Tippen auf die Karte, alle drei im selben Baustein.
 */
@Composable
fun LocationPicker(
    value: LocationValue?,
    geocodeRepository: GeocodeRepository,
    onChange: (LocationValue) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<GeocodeResultDto>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var locating by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            locating = true
        } else {
            locationError = "Der Zugriff auf den Standort wurde abgelehnt."
        }
    }

    LaunchedEffect(query, searchOpen) {
        if (!searchOpen || query.trim().length < 2) {
            results = emptyList()
            return@LaunchedEffect
        }
        delay(350)
        searching = true
        geocodeRepository.search(query).onSuccess { results = it }
        searching = false
    }

    LaunchedEffect(locating) {
        if (!locating) return@LaunchedEffect
        val manager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as? LocationManager
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (!hasFine || manager == null) {
            locating = false
            return@LaunchedEffect
        }
        val provider = when {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> null
        }
        if (provider == null) {
            locationError = "Dieses Gerät liefert keine Standortdaten."
            locating = false
            return@LaunchedEffect
        }
        @Suppress("MissingPermission")
        val last = manager.getLastKnownLocation(provider)
        if (last != null) {
            onChange(LocationValue(last.latitude, last.longitude))
            geocodeRepository.reverse(last.latitude, last.longitude).getOrNull()?.let {
                onChange(LocationValue(last.latitude, last.longitude, it.displayName))
            }
        } else {
            locationError = "Der Standort konnte nicht ermittelt werden."
        }
        locating = false
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                locationError = null
                val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
                if (hasFine) locating = true else permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }) {
                Icon(OurSpotsIcons.Crosshair, contentDescription = null)
                Text(if (locating) " Standort wird ermittelt …" else " Mein Standort")
            }
            OutlinedButton(onClick = { searchOpen = !searchOpen }) {
                Icon(OurSpotsIcons.Search, contentDescription = null)
                Text(" Adresse suchen")
            }
        }

        locationError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

        if (searchOpen) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Ort, Adresse oder Platzname") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (searching) CircularProgressIndicator(modifier = Modifier.padding(8.dp))
            LazyColumn(modifier = Modifier.height(if (results.size > 4) 220.dp else (results.size * 48).dp)) {
                items(results) { place ->
                    Text(
                        place.displayName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onChange(LocationValue(place.lat, place.lon, place.displayName))
                                searchOpen = false
                                query = ""
                            }
                            .padding(8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        PickerMap(
            value = value,
            onTap = { lat, lon -> onChange(LocationValue(lat, lon)) },
            modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)),
        )

        Text(
            value?.let { "Gewählte Position: ${Formatters.coords(it.lat, it.lon)}${it.address?.let { a -> " · $a" } ?: ""}" }
                ?: "Noch keine Position gewählt – tippe auf die Karte oder nutze deinen Standort.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PickerMap(value: LocationValue?, onTap: (Double, Double) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val currentOnTap = rememberUpdatedState(onTap)
    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(if (value != null) 14.0 else 5.5)
            controller.setCenter(if (value != null) GeoPoint(value.lat, value.lon) else GeoPoint(51.1657, 10.4515))
            val receiver = object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                    currentOnTap.value(p.latitude, p.longitude)
                    return true
                }
                override fun longPressHelper(p: GeoPoint): Boolean = false
            }
            overlays.add(MapEventsOverlay(receiver))
        }
    }

    androidx.compose.ui.viewinterop.AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            view.overlays.removeAll { it is Marker }
            if (value != null) {
                val marker = Marker(view)
                marker.position = GeoPoint(value.lat, value.lon)
                marker.icon = MarkerIcons.crosshair(context)
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                view.overlays.add(marker)
                view.controller.animateTo(marker.position)
            }
            view.invalidate()
        },
    )
}
