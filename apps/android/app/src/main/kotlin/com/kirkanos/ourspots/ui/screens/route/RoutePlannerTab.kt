package com.kirkanos.ourspots.ui.screens.route

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kirkanos.ourspots.data.AppContainer
import com.kirkanos.ourspots.data.ourSpotsViewModelFactory
import com.kirkanos.ourspots.network.dto.RoutePreference
import com.kirkanos.ourspots.network.dto.StageInput
import com.kirkanos.ourspots.network.dto.WaypointInput
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.ui.components.LocationPicker
import com.kirkanos.ourspots.ui.components.LocationValue
import com.kirkanos.ourspots.ui.components.NeutralBadge
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.util.FileDownloader
import com.kirkanos.ourspots.util.Formatters
import kotlinx.coroutines.launch

@Composable
fun RoutePlannerTab(tripId: String, canEdit: Boolean, container: AppContainer, modifier: Modifier = Modifier) {
    val viewModel: RoutePlannerViewModel = viewModel(factory = ourSpotsViewModelFactory(container))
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

    var editing by remember { mutableStateOf<String?>(null) } // "start" | "end" | "via" | null

    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Start und Ziel", style = MaterialTheme.typography.titleSmall)
                        if (canEdit) OutlinedButton(onClick = { viewModel.setShowStages(!uiState.showStages) }) { Text("Etappen") }
                    }

                    EndpointRow(
                        label = "Start", point = uiState.start, canEdit = canEdit, editing = editing == "start",
                        homeName = uiState.home?.name,
                        onTakeHome = { viewModel.useHomeFor("start") },
                        onEdit = { editing = if (editing == "start") null else "start" },
                        onClear = viewModel::clearStart,
                    )
                    if (editing == "start") {
                        PointEditor(
                            container = container,
                            initial = uiState.start,
                            onSubmit = { name, lat, lon, address -> viewModel.setStart(name, lat, lon, address); editing = null },
                            onCancel = { editing = null },
                        )
                    }

                    EndpointRow(
                        label = "Ziel", point = uiState.end, canEdit = canEdit, editing = editing == "end",
                        homeName = uiState.home?.name,
                        onTakeHome = { viewModel.useHomeFor("end") },
                        onEdit = { editing = if (editing == "end") null else "end" },
                        onClear = viewModel::clearEnd,
                        extra = if (canEdit && uiState.start != null) {
                            { OutlinedButton(onClick = viewModel::copyStartToEnd) { Text("Wie Start") } }
                        } else null,
                    )
                    if (editing == "end") {
                        PointEditor(
                            container = container,
                            initial = uiState.end,
                            onSubmit = { name, lat, lon, address -> viewModel.setEnd(name, lat, lon, address); editing = null },
                            onCancel = { editing = null },
                        )
                    }

                    if (uiState.home == null && canEdit) {
                        Text(
                            "Hinterlege dein Zuhause in den Einstellungen, dann steht es hier für Start und Ziel auf Knopfdruck bereit.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    RouteMap(
                        start = uiState.start, vias = uiState.vias, end = uiState.end,
                        stages = uiState.stages, route = uiState.route,
                        modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)),
                    )

                    if (uiState.showStages && canEdit) {
                        StageEditor(
                            stages = uiState.stages,
                            dirty = uiState.stagesDirty,
                            saving = uiState.savingStages,
                            error = uiState.saveStagesError,
                            container = container,
                            onUpdate = viewModel::updateStage,
                            onMove = viewModel::moveStage,
                            onRemove = viewModel::removeStage,
                            onAdd = viewModel::addStage,
                            onSave = viewModel::saveStages,
                            onDiscard = viewModel::discardStages,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Zwischenziele", style = MaterialTheme.typography.titleSmall)
                        if (canEdit) {
                            OutlinedButton(onClick = { editing = if (editing == "via") null else "via" }) {
                                Icon(OurSpotsIcons.Plus, contentDescription = null); Text(" Zwischenziel")
                            }
                        }
                    }
                    Text(
                        "Stopps, die zu keiner Etappe gehören – etwa eine Fähre oder ein Tankstopp.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (editing == "via") {
                        PointEditor(
                            container = container,
                            initial = null,
                            onSubmit = { name, lat, lon, address -> viewModel.addVia(name, lat, lon, address); editing = null },
                            onCancel = { editing = null },
                        )
                    }
                    if (uiState.vias.isEmpty() && editing != "via") {
                        Text("Keine Zwischenziele.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    uiState.vias.forEachIndexed { index, wp ->
                        ViaRow(
                            wp = wp, index = index, count = uiState.vias.size, canEdit = canEdit, stages = uiState.stages,
                            onMove = { delta -> viewModel.moveVia(index, delta) },
                            onToggleLocked = { viewModel.toggleViaLocked(index) },
                            onRemove = { viewModel.removeVia(index) },
                            onStageChange = { stageId -> viewModel.setViaStage(index, stageId) },
                        )
                    }

                    if (canEdit && uiState.dirty) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = viewModel::saveWaypoints, enabled = !uiState.savingWaypoints) {
                                Text(if (uiState.savingWaypoints) "Wird gespeichert …" else "Start, Ziel und Zwischenziele speichern")
                            }
                            OutlinedButton(onClick = viewModel::discardWaypoints) { Text("Verwerfen") }
                        }
                    }
                    uiState.saveWaypointsError?.let { ErrorState(it) }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Straßenroute", style = MaterialTheme.typography.titleSmall)

                    if (!uiState.routingConfigured) {
                        Text(
                            "Für die Routenberechnung fehlt der OpenRouteService-Schlüssel (ORS_API_KEY).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    Text("Streckenwahl", style = MaterialTheme.typography.labelMedium)
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoutePreference.entries.forEach { pref ->
                            FilterChip(selected = uiState.preference == pref, onClick = { viewModel.setPreference(pref) }, label = { Text(pref.label) })
                        }
                    }
                    Text("Meiden", style = MaterialTheme.typography.labelMedium)
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = uiState.avoidTollways, onClick = viewModel::toggleAvoidTollways, label = { Text("Mautstraßen") })
                        FilterChip(selected = uiState.avoidFerries, onClick = viewModel::toggleAvoidFerries, label = { Text("Fähren") })
                        FilterChip(selected = uiState.avoidHighways, onClick = viewModel::toggleAvoidHighways, label = { Text("Autobahnen") })
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = viewModel::calculateRoute,
                            enabled = !uiState.calculating && uiState.draft.size >= 2 && !uiState.dirty && !uiState.stagesDirty,
                        ) {
                            Icon(OurSpotsIcons.Route, contentDescription = null)
                            Text(if (uiState.calculating) " Wird berechnet …" else " Route berechnen")
                        }
                        if (canEdit) {
                            OutlinedButton(
                                onClick = viewModel::optimize,
                                enabled = !uiState.optimizing && uiState.canOptimize && !uiState.dirty && !uiState.stagesDirty,
                            ) { Text(if (uiState.optimizing) "Wird gesucht …" else "Reihenfolge optimieren") }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            scope.launch { exportAndShare(context, container, tripId, "gpx") }
                        }) { Text("GPX") }
                        OutlinedButton(onClick = {
                            scope.launch { exportAndShare(context, container, tripId, "kml") }
                        }) { Text("KML") }
                    }

                    if (uiState.dirty || uiState.stagesDirty) {
                        Text(
                            "Erst die Änderungen speichern – sonst würde die Route zur alten Reihenfolge berechnet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    uiState.calculateError?.let { ErrorState(it) }
                    uiState.optimizeError?.let { ErrorState(it) }

                    uiState.proposal?.let { proposal ->
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "Vorschlag für eine neue Reihenfolge der ${if (proposal.target == "stages") "Etappen" else "Zwischenziele"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    if (proposal.savedM > 0) {
                                        "Das spart etwa ${Formatters.km(proposal.savedM)} gegenüber der jetzigen Reihenfolge."
                                    } else {
                                        "Die jetzige Reihenfolge ist bereits so gut wie die vorgeschlagene."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = viewModel::applyProposal) { Text("Übernehmen") }
                                    OutlinedButton(onClick = viewModel::dismissProposal) { Text("Verwerfen") }
                                }
                            }
                        }
                    }

                    uiState.route?.let { route ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            NeutralBadge(Formatters.km(route.totalDistanceM))
                            NeutralBadge(Formatters.durationFromMinutes((route.totalDurationS / 60).toInt()))
                            if (route.totalAscentM > 0) {
                                NeutralBadge("↑ ${route.totalAscentM.toInt()} m · ↓ ${route.totalDescentM.toInt()} m")
                            }
                            NeutralBadge(if (route.profile == "driving-hgv") "mit Wohnmobil-Maßen" else "ohne Fahrzeugmaße")
                        }
                        route.notes.forEach { note ->
                            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (route.legs.size > 1) {
                            route.legs.forEachIndexed { index, leg ->
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(leg.stageTitle ?: "Etappe ${index + 1}", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "${Formatters.km(leg.distanceM)} · ${Formatters.durationFromMinutes((leg.durationS / 60).toInt())}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun exportAndShare(context: android.content.Context, container: AppContainer, tripId: String, format: String) {
    val url = "${com.kirkanos.ourspots.BuildConfig.API_BASE_URL}trips/$tripId/export.$format"
    FileDownloader.download(context, container.apiClient.okHttpClient, url, "reise.$format").onSuccess { uri ->
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (format == "gpx") "application/gpx+xml" else "application/vnd.google-earth.kml+xml"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Route teilen"))
    }
}

@Composable
private fun EndpointRow(
    label: String,
    point: WaypointInput?,
    canEdit: Boolean,
    editing: Boolean,
    homeName: String?,
    onTakeHome: () -> Unit,
    onEdit: () -> Unit,
    onClear: () -> Unit,
    extra: (@Composable () -> Unit)? = null,
) {
    Column {
        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            if (canEdit) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (homeName != null) OutlinedButton(onClick = onTakeHome) { Text(homeName) }
                    OutlinedButton(onClick = onEdit) { Text(if (editing) "Abbrechen" else if (point != null) "Ändern" else "Ort wählen") }
                    extra?.invoke()
                    if (point != null) IconButton(onClick = onClear) { Icon(OurSpotsIcons.Trash, contentDescription = "$label entfernen") }
                }
            }
        }
        if (point != null) {
            Text("${point.name} · ${point.address ?: Formatters.coords(point.lat, point.lon)}", style = MaterialTheme.typography.bodyMedium)
        } else {
            Text("Noch nicht festgelegt.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PointEditor(
    container: AppContainer,
    initial: WaypointInput?,
    onSubmit: (name: String, lat: Double, lon: Double, address: String?) -> Unit,
    onCancel: () -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var position by remember {
        mutableStateOf(initial?.let { LocationValue(it.lat, it.lon, it.address) })
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = name, onValueChange = { name = it }, label = { Text("Bezeichnung") },
            placeholder = { Text("z. B. Fähre Dagebüll") }, modifier = Modifier.fillMaxWidth(),
        )
        LocationPicker(value = position, geocodeRepository = container.geocodeRepository, onChange = { position = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    position?.let { p ->
                        onSubmit(name.trim().ifBlank { p.address?.substringBefore(",")?.trim() ?: "Ziel" }, p.lat, p.lon, p.address)
                    }
                },
                enabled = position != null,
            ) { Text("Übernehmen") }
            OutlinedButton(onClick = onCancel) { Text("Abbrechen") }
        }
    }
}

@Composable
private fun ViaRow(
    wp: WaypointInput,
    index: Int,
    count: Int,
    canEdit: Boolean,
    stages: List<StageInput>,
    onMove: (Int) -> Unit,
    onToggleLocked: () -> Unit,
    onRemove: () -> Unit,
    onStageChange: (String?) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(wp.name, style = MaterialTheme.typography.bodyMedium)
                    if (wp.locked) NeutralBadge("fest")
                }
                Text(
                    stageLabel(stages, wp.stageId) + (wp.address?.let { " · $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (canEdit) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleLocked) { Text(if (wp.locked) "🔒" else "🔓") }
                    IconButton(onClick = { onMove(-1) }, enabled = index > 0) { Text("↑") }
                    IconButton(onClick = { onMove(1) }, enabled = index < count - 1) { Text("↓") }
                    IconButton(onClick = onRemove) { Icon(OurSpotsIcons.Trash, contentDescription = "Zwischenziel entfernen") }
                }
            }
        }
        if (canEdit && stages.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(androidx.compose.foundation.rememberScrollState())
                    .padding(bottom = 4.dp),
            ) {
                FilterChip(selected = wp.stageId == null, onClick = { onStageChange(null) }, label = { Text("ohne Etappe") })
                Spacer(Modifier.size(6.dp))
                stages.forEachIndexed { i, stage ->
                    FilterChip(
                        selected = wp.stageId == stage.id,
                        onClick = { stage.id?.let(onStageChange) },
                        label = { Text(stage.title ?: "Etappe ${i + 1}") },
                    )
                    Spacer(Modifier.size(6.dp))
                }
            }
        }
    }
}

private fun stageLabel(stages: List<StageInput>, stageId: String?): String {
    if (stageId == null) return "ohne Etappe"
    val index = stages.indexOfFirst { it.id == stageId }
    if (index < 0) return "ohne Etappe"
    return stages[index].title ?: "Etappe ${index + 1}"
}

@Composable
private fun StageEditor(
    stages: List<StageInput>,
    dirty: Boolean,
    saving: Boolean,
    error: String?,
    container: AppContainer,
    onUpdate: (Int, (StageInput) -> StageInput) -> Unit,
    onMove: (Int, Int) -> Unit,
    onRemove: (Int) -> Unit,
    onAdd: () -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
) {
    var locating by remember { mutableStateOf<Int?>(null) }

    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Etappen", style = MaterialTheme.typography.titleSmall)
            Text(
                "Eine Etappe ist ein Rastort auf dem Weg. Die Reise führt vom Start über die Etappen der Reihe nach zum Ziel.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            stages.forEachIndexed { index, stage ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = stage.title ?: "", onValueChange = { v -> onUpdate(index) { it.copy(title = v.ifBlank { null }) } },
                            placeholder = { Text("Etappe ${index + 1}") }, singleLine = true, modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { onMove(index, -1) }, enabled = index > 0) { Text("↑") }
                        IconButton(onClick = { onMove(index, 1) }, enabled = index < stages.size - 1) { Text("↓") }
                        IconButton(onClick = { onRemove(index) }) { Icon(OurSpotsIcons.Trash, contentDescription = "Etappe entfernen") }
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (stage.lat != null) stage.address ?: Formatters.coords(stage.lat, stage.lon!!) else "Kein Rastort festgelegt – diese Etappe wird übersprungen.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedButton(onClick = { locating = if (locating == index) null else index }) {
                            Text(if (locating == index) "Fertig" else if (stage.lat != null) "Ort ändern" else "Ort wählen")
                        }
                    }
                    if (locating == index) {
                        LocationPicker(
                            value = stage.lat?.let { LocationValue(it, stage.lon!!, stage.address) },
                            geocodeRepository = container.geocodeRepository,
                            onChange = { v ->
                                onUpdate(index) {
                                    it.copy(
                                        lat = v.lat, lon = v.lon, address = v.address ?: it.address,
                                        title = it.title ?: v.address?.substringBefore(",")?.trim(),
                                    )
                                }
                            },
                        )
                    }
                }
            }
            error?.let { ErrorState(it) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onAdd) { Icon(OurSpotsIcons.Plus, contentDescription = null); Text(" Etappe") }
                Button(onClick = onSave, enabled = !saving && dirty) { Text(if (saving) "Wird gespeichert …" else "Etappen speichern") }
                if (dirty) OutlinedButton(onClick = onDiscard) { Text("Verwerfen") }
            }
        }
    }
}
