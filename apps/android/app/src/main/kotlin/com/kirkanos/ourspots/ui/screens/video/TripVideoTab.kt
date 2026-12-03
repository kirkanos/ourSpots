package com.kirkanos.ourspots.ui.screens.video

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kirkanos.ourspots.data.AppContainer
import com.kirkanos.ourspots.data.ourSpotsViewModelFactory
import com.kirkanos.ourspots.network.dto.VideoGroesse
import com.kirkanos.ourspots.network.dto.VideoJobStatus
import com.kirkanos.ourspots.network.dto.VideoMarker
import com.kirkanos.ourspots.network.dto.VideoStil
import com.kirkanos.ourspots.network.videoFileUrl
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.util.FileDownloader
import com.kirkanos.ourspots.util.Formatters
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun TripVideoTab(tripId: String, container: AppContainer, modifier: Modifier = Modifier) {
    val viewModel: TripVideoViewModel = viewModel(factory = ourSpotsViewModelFactory(container))
    LaunchedEffect(tripId) { viewModel.load(tripId) }
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (uiState.loading) {
        LoadingState(modifier = modifier.fillMaxSize())
        return
    }
    if (uiState.error != null) {
        ErrorState(uiState.error!!, modifier = modifier.fillMaxSize())
        return
    }

    val musikLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val file = File(context.cacheDir, "musik-upload.mp3")
        context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } }
        viewModel.uploadMusik(file)
    }

    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Reisevideo", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Vereinfachte 2D-Vorschau der Fahrt. Das eigentliche Video rendert der Server in 3D mit Gelände – diese Vorschau zeigt nur Route, Stationen und Tempo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    val track = uiState.track
                    if (track == null) {
                        Text(
                            "Für die Vorschau braucht es eine berechnete Route mit mindestens einer Etappe (siehe Tab „Route“).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        val zustand = uiState.zustand!!
                        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp))) {
                            VideoPreviewMap(track = track, stations = uiState.stations, zustand = zustand, marker = uiState.marker, modifier = Modifier.fillMaxSize())
                            Surface(
                                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    zustand.stationName?.let { Text(it, style = MaterialTheme.typography.labelMedium) }
                                    Text(Formatters.km(zustand.gefahreneM), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = viewModel::togglePlay) {
                                Text(if (uiState.laeuft) "Pause" else if (uiState.zeit >= uiState.gesamtdauer && uiState.gesamtdauer > 0) "Von vorn" else "Abspielen")
                            }
                            Slider(
                                value = uiState.zeit.toFloat(),
                                onValueChange = { viewModel.seek(it.toDouble()) },
                                valueRange = 0f..uiState.gesamtdauer.toFloat().coerceAtLeast(0.1f),
                                modifier = Modifier.weight(1f),
                            )
                            Text("%.0f/%.0f s".format(uiState.zeit, uiState.gesamtdauer), style = MaterialTheme.typography.labelSmall)
                        }

                        Text("Stationen", style = MaterialTheme.typography.titleSmall)
                        uiState.stations.forEachIndexed { index, station ->
                            val schild = uiState.schildProStation.getOrNull(index) ?: (station.anteil > 0)
                            val halt = uiState.haltProStation.getOrNull(index) ?: if (station.etappenziel) uiState.haltSekunden else 0.0
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Checkbox(checked = schild, onCheckedChange = { viewModel.setStationSchild(index, it) })
                                Text(station.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Slider(
                                    value = halt.toFloat(), onValueChange = { viewModel.setStationHalt(index, it.toDouble()) },
                                    valueRange = 0f..10f, modifier = Modifier.weight(1f),
                                )
                                Text("${halt.toInt()} s", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Text("Kartenstil", style = MaterialTheme.typography.labelMedium)
                        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VideoStil.entries.forEach { s -> FilterChip(selected = uiState.stil == s, onClick = { viewModel.setStil(s) }, label = { Text(s.label) }) }
                        }
                        Text("Marker", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VideoMarker.entries.forEach { m -> FilterChip(selected = uiState.marker == m, onClick = { viewModel.setMarker(m) }, label = { Text(m.label) }) }
                        }

                        Text("Sekunden je 100 km: ${uiState.sekundenProHundertKm.toInt()}", style = MaterialTheme.typography.labelMedium)
                        Slider(value = uiState.sekundenProHundertKm.toFloat(), onValueChange = { viewModel.setTempo(it.toDouble()) }, valueRange = 1f..30f)

                        Text("Halt je Station: ${uiState.haltSekunden.toInt()} s", style = MaterialTheme.typography.labelMedium)
                        Slider(value = uiState.haltSekunden.toFloat(), onValueChange = { viewModel.setHaltSekunden(it.toDouble()) }, valueRange = 0f..10f)

                        Text("Neigung: ${uiState.neigung.toInt()}°", style = MaterialTheme.typography.labelMedium)
                        Slider(value = uiState.neigung.toFloat(), onValueChange = { viewModel.setNeigung(it.toDouble()) }, valueRange = 0f..80f)

                        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = uiState.gelaende, onClick = viewModel::toggleGelaende, label = { Text("3D-Gelände") })
                            FilterChip(selected = uiState.ruhigeBeschriftung, onClick = viewModel::toggleRuhigeBeschriftung, label = { Text("Ruhige Beschriftung") })
                            FilterChip(selected = uiState.kameraDrehtMit, onClick = viewModel::toggleKameraDrehtMit, label = { Text("Kamera dreht mit") })
                        }
                        if (uiState.gelaende) {
                            Text("Überhöhung: ${uiState.ueberhoehung.toInt()}×", style = MaterialTheme.typography.labelMedium)
                            Slider(value = uiState.ueberhoehung.toFloat(), onValueChange = { viewModel.setUeberhoehung(it.toDouble()) }, valueRange = 1f..8f)
                        }
                    }
                }
            }
        }

        if (uiState.configured && uiState.track != null) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Video erzeugen", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Gerendert wird auf dem Server – das dauert ein Vielfaches der Videolänge.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Text("Auflösung", style = MaterialTheme.typography.labelMedium)
                        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VideoGroesse.entries.forEach { g ->
                                FilterChip(selected = uiState.groesse == g, onClick = { viewModel.setGroesse(g) }, label = { Text(g.label) }, enabled = !uiState.laeuftGerade)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = uiState.titel, onClick = viewModel::toggleTitel, label = { Text("Titeltafel") }, enabled = !uiState.laeuftGerade)
                            FilterChip(selected = uiState.schluss, onClick = viewModel::toggleSchluss, label = { Text("Schlussbilanz") }, enabled = !uiState.laeuftGerade)
                        }

                        Text("Musik", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = uiState.musik == null, onClick = { viewModel.setMusik(null) }, label = { Text("ohne Musik") })
                            if (uiState.musikVorhanden) {
                                FilterChip(selected = uiState.musik == "eigene", onClick = { viewModel.setMusik("eigene") }, label = { Text("eigene Datei") })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { musikLauncher.launch("audio/*") }, enabled = !uiState.uploadingMusik) {
                                Text(if (uiState.uploadingMusik) "Wird hochgeladen …" else if (uiState.musikVorhanden) "Musik ersetzen" else "Musik hochladen")
                            }
                            if (uiState.musikVorhanden) {
                                OutlinedButton(onClick = viewModel::removeMusik) { Text("Entfernen") }
                            }
                        }
                        if (uiState.musik != null) {
                            Text("Lautstärke: ${(uiState.musikLautstaerke * 100).toInt()} %", style = MaterialTheme.typography.labelMedium)
                            Slider(value = uiState.musikLautstaerke.toFloat(), onValueChange = { viewModel.setMusikLautstaerke(it.toDouble()) }, valueRange = 0f..1f)
                        }

                        uiState.jobError?.let { ErrorState(it) }

                        when (uiState.job?.status) {
                            VideoJobStatus.WARTEND, VideoJobStatus.LAEUFT -> {
                                val job = uiState.job!!
                                val progress = if (job.bilderGesamt > 0) job.bilder.toFloat() / job.bilderGesamt else 0f
                                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                                Text(
                                    if (job.status == VideoJobStatus.WARTEND) "Wartet auf den Renderer …" else "Bild ${job.bilder} von ${job.bilderGesamt}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                OutlinedButton(onClick = viewModel::removeVideo) { Text("Abbrechen") }
                            }
                            VideoJobStatus.FEHLER -> {
                                Text("Das Rendern ist gescheitert: ${uiState.job?.fehler ?: "unbekannter Fehler"}", color = MaterialTheme.colorScheme.error)
                                Button(onClick = viewModel::startVideo, enabled = !uiState.starting) { Text("Video erzeugen") }
                            }
                            VideoJobStatus.FERTIG -> {
                                val job = uiState.job!!
                                Text(
                                    "Fertig: ${job.dauerS.toInt()} s, ${(job.bytes / 1024.0 / 1024.0).let { "%.1f".format(it) }} MB",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = {
                                        scope.launch {
                                            FileDownloader.download(context, container.apiClient.okHttpClient, videoFileUrl(tripId), "reisevideo-$tripId.mp4")
                                                .onSuccess { uri ->
                                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                                        setDataAndType(uri, "video/mp4")
                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                    }
                                                    context.startActivity(intent)
                                                }
                                        }
                                    }) { Text("Herunterladen & ansehen") }
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            FileDownloader.download(context, container.apiClient.okHttpClient, videoFileUrl(tripId), "reisevideo-$tripId.mp4")
                                                .onSuccess { uri ->
                                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "video/mp4"
                                                        putExtra(Intent.EXTRA_STREAM, uri)
                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                    }
                                                    context.startActivity(Intent.createChooser(intent, "Video teilen"))
                                                }
                                        }
                                    }) { Text("Teilen") }
                                    OutlinedButton(onClick = viewModel::removeVideo) { Text("Verwerfen") }
                                }
                            }
                            else -> {
                                Button(onClick = viewModel::startVideo, enabled = !uiState.starting) {
                                    Text(if (uiState.starting) "Wird gestartet …" else "Video erzeugen")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
