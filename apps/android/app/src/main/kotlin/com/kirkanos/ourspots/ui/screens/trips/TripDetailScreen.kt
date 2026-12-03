package com.kirkanos.ourspots.ui.screens.trips

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kirkanos.ourspots.data.AppContainer
import com.kirkanos.ourspots.network.dto.TripDto
import com.kirkanos.ourspots.network.dto.TripInput
import com.kirkanos.ourspots.network.dto.TripRole
import com.kirkanos.ourspots.network.dto.TripStatus
import com.kirkanos.ourspots.ui.components.DateField
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.ui.components.NeutralBadge
import com.kirkanos.ourspots.ui.components.WarmBadge
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.ui.screens.journal.TripJournalTab
import com.kirkanos.ourspots.ui.screens.journal.TripStatsTab
import com.kirkanos.ourspots.ui.screens.route.RoutePlannerTab
import com.kirkanos.ourspots.ui.screens.share.SharePanelTab
import com.kirkanos.ourspots.ui.screens.video.TripVideoTab
import com.kirkanos.ourspots.util.Formatters

private enum class TripTab(val label: String) {
    ROUTE("Route"),
    VIDEO("Video"),
    PLAETZE("Stellplätze"),
    TAGEBUCH("Tagebuch"),
    KOSTEN("Kosten"),
    TEILEN("Teilen"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    tripId: String,
    container: AppContainer,
    viewModel: TripDetailViewModel,
    onBack: () -> Unit,
    onOpenSpot: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(tripId) { viewModel.load(tripId) }
    val uiState by viewModel.uiState.collectAsState()
    var tab by rememberSaveable { mutableStateOf(TripTab.ROUTE) }
    var confirmDelete by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(uiState.trip?.title ?: "Reise") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(OurSpotsIcons.Back, contentDescription = "Zurück") }
                },
                actions = {
                    if (uiState.trip?.myRole == TripRole.OWNER) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(OurSpotsIcons.Trash, contentDescription = "Reise löschen")
                        }
                    }
                },
            )
        },
    ) { padding ->
        when {
            uiState.loading -> LoadingState(modifier = Modifier.padding(padding))
            uiState.error != null -> ErrorState(uiState.error!!, onRetry = viewModel::retry, modifier = Modifier.padding(padding))
            uiState.trip != null -> {
                val trip = uiState.trip!!
                val canEdit = trip.myRole != TripRole.VIEWER
                val isOwner = trip.myRole == TripRole.OWNER
                val tabs = TripTab.entries.filter { it != TripTab.TEILEN || isOwner }

                Column(modifier = Modifier.padding(padding).fillMaxSize()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (trip.status == TripStatus.ACTIVE) WarmBadge(trip.status.label) else NeutralBadge(trip.status.label)
                            Text(
                                Formatters.dateRange(trip.startDate, trip.endDate),
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = com.kirkanos.ourspots.ui.theme.OurSpotsFonts.monoFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (!isOwner) NeutralBadge("geteilt mit dir")
                        }
                        trip.description?.takeIf { it.isNotBlank() }?.let {
                            Spacer(Modifier.size(8.dp))
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (canEdit) {
                            Spacer(Modifier.size(8.dp))
                            TripSettingsEditor(trip = trip, viewModel = viewModel)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        tabs.forEach { entry ->
                            FilterChip(selected = tab == entry, onClick = { tab = entry }, label = { Text(entry.label) })
                        }
                    }
                    Spacer(Modifier.size(12.dp))

                    when (tab) {
                        TripTab.ROUTE -> RoutePlannerTab(
                            tripId = tripId,
                            canEdit = canEdit,
                            container = container,
                            modifier = Modifier.fillMaxSize(),
                        )
                        TripTab.VIDEO -> TripVideoTab(
                            tripId = tripId,
                            container = container,
                            modifier = Modifier.fillMaxSize(),
                        )
                        TripTab.PLAETZE -> {
                            val spotsViewModel: TripSpotsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                                factory = com.kirkanos.ourspots.data.ourSpotsViewModelFactory(container),
                            )
                            TripSpotsTab(tripId = tripId, viewModel = spotsViewModel, onOpenSpot = onOpenSpot, modifier = Modifier.fillMaxSize())
                        }
                        TripTab.TAGEBUCH -> TripJournalTab(
                            tripId = tripId,
                            canEdit = canEdit,
                            container = container,
                            modifier = Modifier.fillMaxSize(),
                        )
                        TripTab.KOSTEN -> TripStatsTab(
                            tripId = tripId,
                            container = container,
                            modifier = Modifier.fillMaxSize(),
                        )
                        TripTab.TEILEN -> Column(modifier = Modifier.fillMaxSize()) {
                            SharePanelTab(tripId = tripId, container = container)
                            MemberSettings(trip = trip, viewModel = viewModel, meId = container.authRepository.currentUserId())
                        }
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        val trip = uiState.trip
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Reise löschen?") },
            text = { Text("„${trip?.title}“ löschen? Zugeordnete Stellplätze bleiben erhalten.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.deleteTrip(onDeleted = onBack)
                }) { Text("Löschen") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Abbrechen") } },
        )
    }
}

@Composable
private fun TripSettingsEditor(trip: TripDto, viewModel: TripDetailViewModel) {
    var open by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsState()

    if (!open) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { open = true }) { Text("Reisedaten bearbeiten") }
            trip.vehicleId?.let { id -> uiState.vehicles.find { it.id == id }?.let { NeutralBadge(it.name) } }
        }
        return
    }

    var title by remember { mutableStateOf(trip.title) }
    var description by remember { mutableStateOf(trip.description ?: "") }
    var startDate by remember { mutableStateOf(trip.startDate ?: "") }
    var endDate by remember { mutableStateOf(trip.endDate ?: "") }
    var status by remember { mutableStateOf(trip.status) }
    var vehicleId by remember { mutableStateOf(trip.vehicleId) }
    var isPublic by remember { mutableStateOf(trip.isPublic) }

    Surface(shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Reisedaten", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titel") }, modifier = Modifier.fillMaxWidth())
            DateField("Beginn", startDate, { startDate = it })
            DateField("Ende", endDate, { endDate = it })

            Text("Status", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TripStatus.entries.forEach { s ->
                    FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s.label) })
                }
            }

            if (uiState.vehicles.isNotEmpty()) {
                Text("Fahrzeug", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = vehicleId == null, onClick = { vehicleId = null }, label = { Text("Kein Fahrzeug") })
                    uiState.vehicles.forEach { v ->
                        FilterChip(selected = vehicleId == v.id, onClick = { vehicleId = v.id }, label = { Text(v.name) })
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Beschreibung") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )

            if (trip.myRole == TripRole.OWNER) {
                FilterChip(selected = isPublic, onClick = { isPublic = !isPublic }, label = { Text("Öffentlich sichtbar") })
                Text(
                    if (isPublic) {
                        "Diese Reise erscheint unter „Entdecken“ und ist ohne Anmeldung zu sehen – mit Route, Stationen und Fotos, aber ohne Notizen."
                    } else {
                        "Nur du und die Mitreisenden sehen diese Reise."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            uiState.settingsIssue?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    viewModel.saveSettings(
                        TripInput(
                            title = title.trim(),
                            description = description.ifBlank { null },
                            startDate = startDate.ifBlank { null },
                            endDate = endDate.ifBlank { null },
                            status = status,
                            vehicleId = vehicleId,
                            isPublic = isPublic,
                        ),
                        onDone = { open = false },
                    )
                }, enabled = !uiState.savingSettings) { Text(if (uiState.savingSettings) "Wird gespeichert …" else "Speichern") }
                OutlinedButton(onClick = { open = false }) { Text("Abbrechen") }
            }
        }
    }
}

@Composable
private fun MemberSettings(trip: TripDto, viewModel: TripDetailViewModel, meId: String?) {
    val uiState by viewModel.uiState.collectAsState()
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(TripRole.EDITOR) }

    if (trip.myRole != TripRole.OWNER) return

    Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.padding(16.dp).fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Mitreisende", style = MaterialTheme.typography.titleSmall)

            trip.members.forEach { member ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(member.user.displayName.ifBlank { member.user.email ?: "" } + if (member.userId == meId) " (du)" else "")
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        NeutralBadge(
                            when (member.role) {
                                TripRole.OWNER -> "Eigentümer"
                                TripRole.EDITOR -> "darf bearbeiten"
                                TripRole.VIEWER -> "nur lesen"
                            },
                        )
                        if (member.role != TripRole.OWNER) {
                            IconButton(onClick = { viewModel.removeMember(member.userId) }) {
                                Icon(OurSpotsIcons.Trash, contentDescription = "Zugriff entziehen")
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("E-Mail-Adresse") },
                placeholder = { Text("person@example.org") },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Die Person braucht ein Konto in deinem Authelia und muss sich einmal angemeldet haben.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = role == TripRole.EDITOR, onClick = { role = TripRole.EDITOR }, label = { Text("darf bearbeiten") })
                FilterChip(selected = role == TripRole.VIEWER, onClick = { role = TripRole.VIEWER }, label = { Text("nur lesen") })
            }
            uiState.memberError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(
                onClick = { viewModel.addMember(email, role); email = "" },
                enabled = email.isNotBlank() && !uiState.memberBusy,
            ) { Text("Hinzufügen") }
        }
    }
}
