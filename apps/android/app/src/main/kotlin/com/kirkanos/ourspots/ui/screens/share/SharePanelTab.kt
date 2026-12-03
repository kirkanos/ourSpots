package com.kirkanos.ourspots.ui.screens.share

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kirkanos.ourspots.data.AppContainer
import com.kirkanos.ourspots.data.ourSpotsViewModelFactory
import com.kirkanos.ourspots.network.dto.ShareLinkDto
import com.kirkanos.ourspots.ui.components.ErrorState
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.util.Formatters
import kotlinx.coroutines.launch

@Composable
fun SharePanelTab(tripId: String, container: AppContainer, modifier: Modifier = Modifier) {
    val viewModel: SharePanelViewModel = viewModel(factory = ourSpotsViewModelFactory(container))
    LaunchedEffect(tripId) { viewModel.load(tripId) }
    val uiState by viewModel.uiState.collectAsState()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var copied by remember { mutableStateOf<String?>(null) }
    var revokeTarget by remember { mutableStateOf<ShareLinkDto?>(null) }

    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Reise teilen", style = MaterialTheme.typography.titleSmall)
            Text(
                "Wer den Link hat, sieht Route, Stellplätze und Bewertungen – ohne Konto und ohne Bearbeitungsrechte. Als privat markierte Notizen werden nie mitgeteilt.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            when {
                uiState.loading -> LoadingState()
                uiState.error != null -> ErrorState(uiState.error!!)
                else -> {
                    if (uiState.links.isEmpty()) {
                        Text("Es gibt noch keinen Link.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    uiState.links.forEach { link ->
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(link.url, style = MaterialTheme.typography.bodySmall, fontFamily = com.kirkanos.ourspots.ui.theme.OurSpotsFonts.monoFamily, modifier = Modifier.weight(1f))
                                Row {
                                    OutlinedButton(onClick = {
                                        clipboard.setText(AnnotatedString(link.url))
                                        copied = link.url
                                    }) { Text(if (copied == link.url) "Kopiert" else "Kopieren") }
                                    IconButton(onClick = {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, link.url)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Reise teilen"))
                                    }) { Icon(OurSpotsIcons.Share, contentDescription = "Teilen") }
                                    IconButton(onClick = { revokeTarget = link }) {
                                        Icon(OurSpotsIcons.Trash, contentDescription = "Link widerrufen")
                                    }
                                }
                            }
                            Text(
                                "erstellt am ${Formatters.date(link.createdAt?.take(10))} · ${if (link.includePhotos) "mit Fotos" else "ohne Fotos"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = uiState.includePhotos, onCheckedChange = viewModel::setIncludePhotos)
                        Text("Fotos mitteilen")
                    }

                    uiState.createError?.let { ErrorState(it) }

                    Button(onClick = viewModel::create, enabled = !uiState.creating) {
                        Text(if (uiState.creating) "Wird erstellt …" else "Link erstellen")
                    }
                }
            }
        }
    }

    revokeTarget?.let { link ->
        AlertDialog(
            onDismissRequest = { revokeTarget = null },
            title = { Text("Link widerrufen?") },
            text = { Text("Er funktioniert danach für niemanden mehr.") },
            confirmButton = {
                TextButton(onClick = { viewModel.revoke(link.token); revokeTarget = null }) { Text("Widerrufen") }
            },
            dismissButton = { TextButton(onClick = { revokeTarget = null }) { Text("Abbrechen") } },
        )
    }
}
