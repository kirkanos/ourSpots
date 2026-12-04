package com.kirkanos.ourspots.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kirkanos.ourspots.data.GeocodeRepository
import com.kirkanos.ourspots.data.OutboxRepository
import com.kirkanos.ourspots.network.dto.VehicleDto
import com.kirkanos.ourspots.network.dto.VehicleInput
import com.kirkanos.ourspots.ui.components.LocationPicker
import com.kirkanos.ourspots.ui.components.LocationValue
import com.kirkanos.ourspots.ui.components.OutboxStatusBanner
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    geocodeRepository: GeocodeRepository,
    outboxRepository: OutboxRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Einstellungen") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(OurSpotsIcons.Back, contentDescription = "Zurück")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                SettingsCard {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(uiState.user?.displayName ?: "", style = MaterialTheme.typography.titleMedium)
                        uiState.user?.email?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = viewModel::logout) { Text("Abmelden") }
                    }
                }
            }

            item {
                OutboxStatusBanner(outboxRepository = outboxRepository, modifier = Modifier.fillMaxWidth())
            }

            item {
                HomeSection(
                    home = uiState.user?.home,
                    editing = uiState.editingHome,
                    saving = uiState.savingHome,
                    error = uiState.homeError,
                    geocodeRepository = geocodeRepository,
                    onEdit = { viewModel.editHome(true) },
                    onCancel = { viewModel.editHome(false) },
                    onClear = viewModel::clearHome,
                    onSave = viewModel::saveHome,
                )
            }

            item {
                SettingsCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Fahrzeuge", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { viewModel.editVehicle(VehicleEditTarget.New) }) {
                            Icon(OurSpotsIcons.Plus, contentDescription = null)
                            Text(" Fahrzeug")
                        }
                    }
                    Text(
                        "Höhe, Breite, Länge und Gewicht fließen in die Routenberechnung ein.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (uiState.vehicles.isEmpty() && uiState.editingVehicle == null) {
                        Text("Noch kein Fahrzeug hinterlegt.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    uiState.vehicles.forEach { vehicle ->
                        VehicleRow(
                            vehicle = vehicle,
                            onEdit = { viewModel.editVehicle(VehicleEditTarget.Existing(vehicle)) },
                            onDelete = { viewModel.removeVehicle(vehicle.id) },
                        )
                    }
                    uiState.editingVehicle?.let { target ->
                        VehicleEditor(
                            target = target,
                            saving = uiState.savingVehicle,
                            error = uiState.vehicleError,
                            onCancel = { viewModel.editVehicle(null) },
                            onSave = viewModel::saveVehicle,
                        )
                    }
                }
            }

            item {
                ImportSection(
                    trips = uiState.trips,
                    tripId = uiState.importTripId,
                    importing = uiState.importing,
                    result = uiState.importResult,
                    error = uiState.importError,
                    onTripSelected = viewModel::selectImportTrip,
                    onFileChosen = viewModel::importFile,
                )
            }

            if (uiState.isAdmin) {
                item {
                    AdminSection(
                        users = uiState.adminUsers,
                        onSetRole = viewModel::setRole,
                    )
                }
            } else if (uiState.einrichtungOffen) {
                item {
                    EinrichtungSection(
                        claiming = uiState.claimingAdmin,
                        error = uiState.claimError,
                        onClaim = viewModel::claimAdmin,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            content()
        }
    }
}

@Composable
private fun HomeSection(
    home: com.kirkanos.ourspots.network.dto.HomeDto?,
    editing: Boolean,
    saving: Boolean,
    error: String?,
    geocodeRepository: GeocodeRepository,
    onEdit: () -> Unit,
    onCancel: () -> Unit,
    onClear: () -> Unit,
    onSave: (com.kirkanos.ourspots.network.dto.HomeInput) -> Unit,
) {
    SettingsCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Zuhause", style = MaterialTheme.typography.titleMedium)
            if (!editing) {
                TextButton(onClick = onEdit) { Text(if (home != null) "Ändern" else "Festlegen") }
            }
        }
        Text(
            "Von hier starten die meisten Reisen, und hierhin führen sie zurück.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (!editing) {
            if (home != null) {
                Column {
                    Text(home.name, fontWeight = FontWeight.Bold)
                    Text(home.address ?: Formatters.coords(home.lat, home.lon), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onClear) { Text("Entfernen") }
            } else {
                Text("Noch keine Heimatadresse hinterlegt.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            var name by remember { mutableStateOf(home?.name ?: "Zuhause") }
            var position by remember {
                mutableStateOf(home?.let { LocationValue(it.lat, it.lon, it.address) })
            }
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Bezeichnung") }, modifier = Modifier.fillMaxWidth())
            LocationPicker(value = position, geocodeRepository = geocodeRepository, onChange = { position = it }, modifier = Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { position?.let { onSave(com.kirkanos.ourspots.network.dto.HomeInput(name.trim(), it.lat, it.lon, it.address)) } },
                    enabled = !saving && position != null && name.isNotBlank(),
                ) { Text(if (saving) "Wird gespeichert …" else "Speichern") }
                OutlinedButton(onClick = onCancel) { Text("Abbrechen") }
            }
        }
    }
}

@Composable
private fun VehicleRow(vehicle: VehicleDto, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(vehicle.name, fontWeight = FontWeight.Bold)
            Text(describeVehicle(vehicle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row {
            TextButton(onClick = onEdit) { Text("Bearbeiten") }
            IconButton(onClick = onDelete) { Icon(OurSpotsIcons.Trash, contentDescription = "Fahrzeug löschen") }
        }
    }
}

private fun describeVehicle(vehicle: VehicleDto): String {
    val parts = buildList {
        vehicle.lengthM?.let { add("$it m lang") }
        vehicle.heightM?.let { add("$it m hoch") }
        vehicle.widthM?.let { add("$it m breit") }
        vehicle.weightT?.let { add("$it t") }
        vehicle.consumptionL100km?.let { add("$it l/100 km") }
    }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ") ?: "Keine Maße hinterlegt"
}

@Composable
private fun VehicleEditor(
    target: VehicleEditTarget,
    saving: Boolean,
    error: String?,
    onCancel: () -> Unit,
    onSave: (VehicleInput) -> Unit,
) {
    val initial = (target as? VehicleEditTarget.Existing)?.vehicle
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var height by remember { mutableStateOf(initial?.heightM?.toString() ?: "") }
    var width by remember { mutableStateOf(initial?.widthM?.toString() ?: "") }
    var length by remember { mutableStateOf(initial?.lengthM?.toString() ?: "") }
    var weight by remember { mutableStateOf(initial?.weightT?.toString() ?: "") }
    var consumption by remember { mutableStateOf(initial?.consumptionL100km?.toString() ?: "") }

    fun number(value: String): Double? = value.replace(',', '.').toDoubleOrNull()

    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Bezeichnung") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Höhe (m)") }, modifier = Modifier.fillMaxWidth(0.5f))
                OutlinedTextField(value = width, onValueChange = { width = it }, label = { Text("Breite (m)") }, modifier = Modifier.fillMaxWidth())
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = length, onValueChange = { length = it }, label = { Text("Länge (m)") }, modifier = Modifier.fillMaxWidth(0.5f))
                OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Gewicht (t)") }, modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(value = consumption, onValueChange = { consumption = it }, label = { Text("Verbrauch (l/100 km)") }, modifier = Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onSave(
                            VehicleInput(
                                name = name.trim(),
                                heightM = number(height),
                                widthM = number(width),
                                lengthM = number(length),
                                weightT = number(weight),
                                consumptionL100km = number(consumption),
                            ),
                        )
                    },
                    enabled = !saving && name.isNotBlank(),
                ) { Text(if (saving) "Wird gespeichert …" else "Speichern") }
                OutlinedButton(onClick = onCancel) { Text("Abbrechen") }
            }
        }
    }
}

@Composable
private fun ImportSection(
    trips: List<com.kirkanos.ourspots.network.dto.TripDto>,
    tripId: String?,
    importing: Boolean,
    result: com.kirkanos.ourspots.network.dto.ImportResultDto?,
    error: String?,
    onTripSelected: (String?) -> Unit,
    onFileChosen: (android.net.Uri) -> Unit,
) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(onFileChosen)
    }

    SettingsCard {
        Text("Stellplätze importieren", style = MaterialTheme.typography.titleMedium)
        Text(
            "Aus GPX, KML oder CSV. Bei CSV müssen Spalten für Breiten- und Längengrad vorhanden sein.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (trips.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = tripId == null, onClick = { onTripSelected(null) }, label = { Text("Keiner Reise zuordnen") })
                trips.forEach { trip ->
                    FilterChip(selected = tripId == trip.id, onClick = { onTripSelected(trip.id) }, label = { Text(trip.title) })
                }
            }
        }
        OutlinedButton(onClick = { launcher.launch(arrayOf("*/*")) }, enabled = !importing) {
            if (importing) {
                CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp))
            }
            Text(if (importing) "Wird gelesen …" else "Datei auswählen")
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        result?.let {
            Column {
                Text("${it.imported} übernommen, ${it.skipped} übersprungen.", fontWeight = FontWeight.Bold)
                it.messages.forEach { message -> Text(message, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

@Composable
private fun AdminSection(
    users: List<com.kirkanos.ourspots.network.dto.AdminUserDto>,
    onSetRole: (userId: String, role: String, canRenderVideo: Boolean) -> Unit,
) {
    SettingsCard {
        Text("Nutzerverwaltung", style = MaterialTheme.typography.titleMedium)
        users.forEach { user ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(user.displayName, fontWeight = FontWeight.Bold)
                Text(user.email ?: "—", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = user.role == "admin",
                        onClick = { onSetRole(user.id, if (user.role == "admin") "user" else "admin", user.canRenderVideo) },
                        label = { Text("Administrator") },
                    )
                    FilterChip(
                        selected = user.canRenderVideo,
                        onClick = { onSetRole(user.id, user.role, !user.canRenderVideo) },
                        label = { Text("Video rendern") },
                    )
                }
            }
        }
    }
}

@Composable
private fun EinrichtungSection(claiming: Boolean, error: String?, onClaim: (String) -> Unit) {
    var token by remember { mutableStateOf("") }
    SettingsCard {
        Text("Diese Installation einrichten", style = MaterialTheme.typography.titleMedium)
        Text(
            "Es gibt noch keinen Administrator. Im Log des Servers steht ein Token – gib es hier ein, um die Verwaltung zu übernehmen.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(value = token, onValueChange = { token = it }, label = { Text("Einrichtungstoken") }, modifier = Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { onClaim(token.trim()) }, enabled = !claiming && token.trim().length >= 8) {
            Text(if (claiming) "Wird übernommen …" else "Administrator werden")
        }
    }
}
