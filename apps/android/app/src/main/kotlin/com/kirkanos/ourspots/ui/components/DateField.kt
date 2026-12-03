package com.kirkanos.ourspots.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Ein Datumsfeld, das als JJJJ-MM-TT-String bindet (wie isoDate in schemas.ts)
 * und einen Material3-DatePicker als Eingabehilfe anbietet. `value` leer heisst
 * "kein Datum" – fuer optionale Felder wie Beginn/Ende einer Reise.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pickerOpen by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text("JJJJ-MM-TT") },
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
        trailingIcon = {
            androidx.compose.material3.IconButton(onClick = { pickerOpen = true }) {
                androidx.compose.material3.Icon(
                    com.kirkanos.ourspots.ui.icons.OurSpotsIcons.Calendar,
                    contentDescription = "Datum waehlen",
                )
            }
        },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )

    if (pickerOpen) {
        val initialMillis = runCatching {
            java.time.LocalDate.parse(value).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }.getOrNull()
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { pickerOpen = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        onValueChange(date.format(DateTimeFormatter.ISO_LOCAL_DATE))
                    }
                    pickerOpen = false
                }) { Text("Übernehmen") }
            },
            dismissButton = {
                TextButton(onClick = { pickerOpen = false }) { Text("Abbrechen") }
            },
        ) {
            DatePicker(state = state)
        }
    }
}
