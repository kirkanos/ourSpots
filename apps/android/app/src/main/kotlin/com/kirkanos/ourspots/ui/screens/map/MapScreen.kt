package com.kirkanos.ourspots.ui.screens.map

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.kirkanos.ourspots.data.OutboxRepository
import com.kirkanos.ourspots.network.dto.SpotDto
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.OutboxStatusBanner
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.ui.theme.OurSpotsTheme
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

private val GERMANY_CENTER = GeoPoint(51.1657, 10.4515)

@Composable
fun MapScreen(
    viewModel: MapViewModel,
    onSpotSelected: (String) -> Unit,
    onCapture: () -> Unit,
    outboxRepository: OutboxRepository,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    var query by remember { mutableStateOf("") }
    val context = LocalContext.current

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { granted -> hasLocationPermission = granted }

    val filteredSpots = remember(uiState.spots, query) {
        if (query.isBlank()) {
            uiState.spots
        } else {
            uiState.spots.filter { it.name.contains(query, ignoreCase = true) }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        OsmMapView(
            spots = filteredSpots,
            hasLocationPermission = hasLocationPermission,
            onMarkerTap = viewModel::select,
            onClusterTap = { /* Zoom passiert schon beim Antippen in OsmMapView. */ },
            modifier = Modifier.fillMaxSize(),
        )

        if (uiState.loading) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
            ) {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        }

        uiState.error?.let { message ->
            ErrorState(message = message, onRetry = viewModel::load, modifier = Modifier.align(Alignment.Center))
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("${uiState.spots.size} Stellplätze durchsuchen") },
                    leadingIcon = { Icon(OurSpotsIcons.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                IconButton(
                    onClick = {
                        if (!hasLocationPermission) {
                            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                    },
                ) {
                    Icon(OurSpotsIcons.Crosshair, contentDescription = "Eigenen Standort zeigen")
                }
            }
        }

        OutboxStatusBanner(
            outboxRepository = outboxRepository,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 76.dp, start = 16.dp, end = 16.dp),
        )

        FloatingActionButton(
            onClick = onCapture,
            containerColor = OurSpotsTheme.extraColors.accentWarm,
            contentColor = OurSpotsTheme.extraColors.accentWarmContrast,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(OurSpotsIcons.Plus, contentDescription = "Hier bin ich")
        }

        uiState.selected?.let { spot ->
            SelectedSpotCard(
                spot = spot,
                onOpen = { onSpotSelected(spot.id) },
                onDismiss = { viewModel.select(null) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .padding(bottom = 72.dp),
            )
        }
    }
}

@Composable
private fun SelectedSpotCard(
    spot: SpotDto,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp,
        onClick = onOpen,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(spot.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    listOfNotNull(spot.type.label, spot.address).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(OurSpotsIcons.Close, contentDescription = "Schließen")
            }
        }
    }
}

@Composable
private fun OsmMapView(
    spots: List<SpotDto>,
    hasLocationPermission: Boolean,
    onMarkerTap: (SpotDto) -> Unit,
    onClusterTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val currentOnMarkerTap = rememberUpdatedState(onMarkerTap)
    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(5.5)
            controller.setCenter(GERMANY_CENTER)
        }
    }

    var locationOverlay by remember { mutableStateOf<MyLocationNewOverlay?>(null) }
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission && locationOverlay == null) {
            val overlay = MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
            overlay.enableMyLocation()
            mapView.overlays.add(overlay)
            locationOverlay = overlay
        }
    }

    androidx.compose.ui.viewinterop.AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            view.overlays.removeAll { it is Marker }
            val clusters = clusterSpots(view, spots)
            clusters.forEach { cluster ->
                val marker = Marker(view)
                marker.position = cluster.position
                if (cluster.isSingle) {
                    val spot = cluster.spots.first()
                    marker.icon = MarkerIcons.pin(context, spot.type)
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    marker.title = spot.name
                    marker.setOnMarkerClickListener { _, _ ->
                        currentOnMarkerTap.value(spot)
                        true
                    }
                } else {
                    marker.icon = MarkerIcons.cluster(context, cluster.spots.size)
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    marker.setOnMarkerClickListener { _, mapViewRef ->
                        mapViewRef.controller.animateTo(cluster.position)
                        mapViewRef.controller.zoomIn()
                        onClusterTap()
                        true
                    }
                }
                view.overlays.add(marker)
            }
            view.invalidate()
        },
    )
}

/** Fuer die Detailkarte in SpotDetailScreen: ein einzelner Punkt ohne Clustering. */
@Composable
fun StaticSpotMap(spot: SpotDto, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    androidx.compose.ui.viewinterop.AndroidView(
        modifier = modifier,
        factory = {
            Configuration.getInstance().userAgentValue = context.packageName
            MapView(it).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(false)
                val point = GeoPoint(spot.lat, spot.lon)
                controller.setZoom(14.0)
                controller.setCenter(point)
                val marker = Marker(this)
                marker.position = point
                marker.icon = MarkerIcons.pin(it, spot.type)
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                overlays.add(marker)
            }
        },
    )
}
