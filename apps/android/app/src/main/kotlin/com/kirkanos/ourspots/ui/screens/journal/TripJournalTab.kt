package com.kirkanos.ourspots.ui.screens.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kirkanos.ourspots.data.AppContainer
import com.kirkanos.ourspots.data.ourSpotsViewModelFactory
import com.kirkanos.ourspots.network.dto.DiaryEntryDto
import com.kirkanos.ourspots.network.dto.DiaryEntryInput
import com.kirkanos.ourspots.network.dto.ExpenseCategory
import com.kirkanos.ourspots.network.dto.ExpenseDto
import com.kirkanos.ourspots.network.dto.ExpenseInput
import com.kirkanos.ourspots.network.dto.FuelLogDto
import com.kirkanos.ourspots.network.dto.FuelLogInput
import com.kirkanos.ourspots.network.dto.TripStatsDto
import com.kirkanos.ourspots.ui.components.DateField
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.ui.components.NeutralBadge
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

@Composable
fun TripJournalTab(tripId: String, canEdit: Boolean, container: AppContainer, modifier: Modifier = Modifier) {
    val viewModel: TripJournalViewModel = viewModel(factory = ourSpotsViewModelFactory(container))
    LaunchedEffect(tripId) { viewModel.load(tripId) }
    val uiState by viewModel.uiState.collectAsState()

    when {
        uiState.loading -> LoadingState(modifier = modifier.fillMaxSize())
        uiState.error != null -> ErrorState(uiState.error!!, modifier = modifier.fillMaxSize())
        else -> LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { DiarySection(uiState.diary, canEdit, uiState.savingDiary, uiState.diaryError, viewModel::saveDiary, viewModel::removeDiary) }
            item { FuelSection(uiState.fuel, canEdit, uiState.savingFuel, uiState.fuelError, viewModel::saveFuel, viewModel::removeFuel) }
            item { ExpenseSection(uiState.expenses, canEdit, uiState.savingExpense, uiState.expenseError, viewModel::saveExpense, viewModel::removeExpense) }
        }
    }
}

// --- Tagebuch ----------------------------------------------------------------

@Composable
private fun DiarySection(
    entries: List<DiaryEntryDto>,
    canEdit: Boolean,
    saving: Boolean,
    error: String?,
    onSave: (String?, DiaryEntryInput, () -> Unit) -> Unit,
    onRemove: (String) -> Unit,
) {
    var editing by remember { mutableStateOf<Any?>(null) } // null | "new" | DiaryEntryDto

    Card {
        SectionHeader("Reisetagebuch", canEdit) { editing = "new" }

        if (entries.isEmpty() && editing == null) {
            Muted("Noch kein Eintrag. Hier passt hin, was vom Tag bleiben soll.")
        }

        if (editing != null) {
            val initial = editing as? DiaryEntryDto
            DiaryForm(
                initial = initial, saving = saving, error = error,
                onCancel = { editing = null },
                onSubmit = { input -> onSave(initial?.id, input) { editing = null } },
            )
        }

        entries.forEach { entry ->
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text(entry.title ?: Formatters.date(entry.date), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            listOfNotNull(
                                Formatters.date(entry.date),
                                entry.odometerKm?.let { "$it km" },
                                entry.weather,
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (canEdit) {
                        Row {
                            OutlinedButton(onClick = { editing = entry }) { Text("Bearbeiten") }
                            IconButton(onClick = { onRemove(entry.id) }) { Icon(OurSpotsIcons.Trash, contentDescription = "Eintrag löschen") }
                        }
                    }
                }
                entry.text?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun DiaryForm(
    initial: DiaryEntryDto?,
    saving: Boolean,
    error: String?,
    onSubmit: (DiaryEntryInput) -> Unit,
    onCancel: () -> Unit,
) {
    var date by remember { mutableStateOf(initial?.date ?: Formatters.todayIso()) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var odometer by remember { mutableStateOf(initial?.odometerKm?.toString() ?: "") }
    var weather by remember { mutableStateOf(initial?.weather ?: "") }

    FormCard {
        DateField("Datum", date, { date = it })
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Überschrift") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = weather, onValueChange = { weather = it }, label = { Text("Wetter") }, placeholder = { Text("z. B. sonnig, 18 °C") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = odometer, onValueChange = { odometer = it }, label = { Text("Kilometerstand") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Text") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        error?.let { ErrorState(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    onSubmit(
                        DiaryEntryInput(
                            date = date, title = title.ifBlank { null }, text = text.ifBlank { null },
                            odometerKm = odometer.toIntOrNull(), weather = weather.ifBlank { null },
                        ),
                    )
                },
                enabled = !saving,
            ) { Text(if (saving) "Wird gespeichert …" else "Speichern") }
            OutlinedButton(onClick = onCancel) { Text("Abbrechen") }
        }
    }
}

// --- Tanken --------------------------------------------------------------------

@Composable
private fun FuelSection(
    logs: List<FuelLogDto>,
    canEdit: Boolean,
    saving: Boolean,
    error: String?,
    onSave: (String?, FuelLogInput, () -> Unit) -> Unit,
    onRemove: (String) -> Unit,
) {
    var open by remember { mutableStateOf(false) }

    Card {
        SectionHeader("Tankungen", canEdit) { open = true }

        if (logs.isEmpty() && !open) {
            Muted("Noch nichts eingetragen. Aus aufeinanderfolgenden Volltankungen ergibt sich der Durchschnittsverbrauch.")
        }

        if (open) {
            FuelForm(saving = saving, error = error, onCancel = { open = false }, onSubmit = { input -> onSave(null, input) { open = false } })
        }

        logs.forEach { log ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("${Formatters.date(log.date)} · ${Formatters.liters(log.liters)}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        listOfNotNull(
                            log.pricePerL?.let { "%.3f €/l".format(it) },
                            log.totalCost?.let { Formatters.money(it) },
                            log.odometerKm?.let { "$it km" },
                            if (log.isFull) "voll" else null,
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (canEdit) {
                    IconButton(onClick = { onRemove(log.id) }) { Icon(OurSpotsIcons.Trash, contentDescription = "Tankung löschen") }
                }
            }
        }
    }
}

@Composable
private fun FuelForm(saving: Boolean, error: String?, onSubmit: (FuelLogInput) -> Unit, onCancel: () -> Unit) {
    var date by remember { mutableStateOf(Formatters.todayIso()) }
    var liters by remember { mutableStateOf("") }
    var pricePerL by remember { mutableStateOf("") }
    var totalCost by remember { mutableStateOf("") }
    var odometer by remember { mutableStateOf("") }
    var isFull by remember { mutableStateOf(true) }

    FormCard {
        DateField("Datum", date, { date = it })
        OutlinedTextField(value = liters, onValueChange = { liters = it }, label = { Text("Liter") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = pricePerL, onValueChange = { pricePerL = it }, label = { Text("Preis je Liter") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = totalCost, onValueChange = { totalCost = it }, label = { Text("Gesamtpreis") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = odometer, onValueChange = { odometer = it }, label = { Text("Kilometerstand") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = isFull, onCheckedChange = { isFull = it })
            Text("Vollgetankt")
        }
        error?.let { ErrorState(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    onSubmit(
                        FuelLogInput(
                            date = date, liters = liters.toDoubleOrNull() ?: 0.0,
                            pricePerL = pricePerL.toDoubleOrNull(), totalCost = totalCost.toDoubleOrNull(),
                            odometerKm = odometer.toIntOrNull(), isFull = isFull,
                        ),
                    )
                },
                enabled = !saving,
            ) { Text(if (saving) "Wird gespeichert …" else "Speichern") }
            OutlinedButton(onClick = onCancel) { Text("Abbrechen") }
        }
    }
}

// --- Ausgaben --------------------------------------------------------------------

@Composable
private fun ExpenseSection(
    expenses: List<ExpenseDto>,
    canEdit: Boolean,
    saving: Boolean,
    error: String?,
    onSave: (String?, ExpenseInput, () -> Unit) -> Unit,
    onRemove: (String) -> Unit,
) {
    var open by remember { mutableStateOf(false) }

    Card {
        SectionHeader("Ausgaben", canEdit) { open = true }

        if (open) {
            ExpenseForm(saving = saving, error = error, onCancel = { open = false }, onSubmit = { input -> onSave(null, input) { open = false } })
        }

        if (expenses.isEmpty() && !open) {
            Muted("Noch keine Ausgaben erfasst. Sprit wird separat unter Tankungen geführt.")
        }

        expenses.forEach { expense ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    NeutralBadge(expense.category.label)
                    Text(
                        expense.note ?: Formatters.date(expense.date),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Formatters.money(expense.amount, expense.currency), style = MaterialTheme.typography.bodyMedium)
                    if (canEdit) IconButton(onClick = { onRemove(expense.id) }) { Icon(OurSpotsIcons.Trash, contentDescription = "Ausgabe löschen") }
                }
            }
        }
    }
}

@Composable
private fun ExpenseForm(saving: Boolean, error: String?, onSubmit: (ExpenseInput) -> Unit, onCancel: () -> Unit) {
    var date by remember { mutableStateOf(Formatters.todayIso()) }
    var category by remember { mutableStateOf(ExpenseCategory.STELLPLATZ) }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    FormCard {
        DateField("Datum", date, { date = it })
        Text("Kategorie", style = MaterialTheme.typography.labelMedium)
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ExpenseCategory.entries.forEach { c ->
                FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
            }
        }
        OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Betrag (€)") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Notiz") }, modifier = Modifier.fillMaxWidth())
        error?.let { ErrorState(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onSubmit(ExpenseInput(date = date, category = category, amount = amount.toDoubleOrNull() ?: 0.0, note = note.ifBlank { null })) },
                enabled = !saving,
            ) { Text("Speichern") }
            OutlinedButton(onClick = onCancel) { Text("Abbrechen") }
        }
    }
}

// --- Auswertung (Kosten) ----------------------------------------------------------

data class TripStatsUiState(val loading: Boolean = true, val stats: TripStatsDto? = null, val error: String? = null)

class TripStatsViewModel(private val repository: com.kirkanos.ourspots.data.JournalRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TripStatsUiState())
    val uiState: StateFlow<TripStatsUiState> = _uiState

    private var requested: String? = null

    fun load(tripId: String) {
        if (requested == tripId) return
        requested = tripId
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            repository.stats(tripId).fold(
                onSuccess = { stats -> _uiState.update { it.copy(loading = false, stats = stats) } },
                onFailure = { _uiState.update { it.copy(loading = false, error = "Auswertung konnte nicht geladen werden.") } },
            )
        }
    }
}

@Composable
fun TripStatsTab(tripId: String, container: AppContainer, modifier: Modifier = Modifier) {
    val viewModel: TripStatsViewModel = viewModel(factory = ourSpotsViewModelFactory(container))
    LaunchedEffect(tripId) { viewModel.load(tripId) }
    val uiState by viewModel.uiState.collectAsState()

    when {
        uiState.loading -> LoadingState(modifier = modifier.fillMaxSize())
        uiState.error != null -> ErrorState(uiState.error!!, modifier = modifier.fillMaxSize())
        uiState.stats != null -> {
            val s = uiState.stats!!
            val maxAmount = (listOf(s.fuelCost) + s.expensesByCategory.map { it.amount }).maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
            LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Card {
                        Text("Auswertung", style = MaterialTheme.typography.titleSmall)
                        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Stat("Gesamtkosten", Formatters.money(s.totalCost))
                            Stat("Strecke", s.distanceKm?.let { "${it.toInt()} km" } ?: "–")
                            Stat("Verbrauch", s.consumptionL100km?.let { "%.1f l/100 km".format(it) } ?: "–")
                            Stat("Pro Tag", s.costPerDay?.let { Formatters.money(it) } ?: "–")
                            Stat("Pro Kilometer", s.costPerKm?.let { Formatters.money(it) } ?: "–")
                            Stat("Übernachtungen", s.nights.toString())
                            Stat("Ø Bewertung", s.averageRating?.let { "%.1f von 5".format(it) } ?: "–")
                            Stat("Ø Stellplatzpreis", s.averagePricePerNight?.let { Formatters.money(it) } ?: "–")
                        }
                    }
                }
                if (s.fuelCost > 0 || s.expensesByCategory.isNotEmpty()) {
                    item {
                        Card {
                            Text("Wohin das Geld ging", style = MaterialTheme.typography.titleSmall)
                            if (s.fuelCost > 0) Bar("Sprit (${Formatters.liters(s.fuelLiters)})", s.fuelCost, maxAmount)
                            s.expensesByCategory.forEach { Bar(it.category.label, it.amount, maxAmount) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontFamily = com.kirkanos.ourspots.ui.theme.OurSpotsFonts.monoFamily)
    }
}

@Composable
private fun Bar(label: String, amount: Double, max: Double) {
    val fraction = (amount / max).toFloat().coerceIn(0.02f, 1f)
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(Formatters.money(amount), style = MaterialTheme.typography.bodySmall)
        }
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}

// --- Gemeinsame Bausteine ----------------------------------------------------------

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun FormCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun SectionHeader(title: String, canEdit: Boolean, onAdd: () -> Unit) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        if (canEdit) {
            OutlinedButton(onClick = onAdd) { Icon(OurSpotsIcons.Plus, contentDescription = null); Text(" Eintrag") }
        }
    }
}

@Composable
private fun Muted(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
