package com.kirkanos.ourspots.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kirkanos.ourspots.data.OutboxRepository
import kotlinx.coroutines.launch

/**
 * Kompakter Hinweis auf die Outbox – das Gegenstueck zu OfflineSettings.tsx,
 * nur ohne eigene Einstellungsseite: Dieser Prototyp zeigt ihn direkt dort,
 * wo offline erfasste Stellplaetze auftauchen koennen.
 */
@Composable
fun OutboxStatusBanner(outboxRepository: OutboxRepository, modifier: Modifier = Modifier) {
    val snapshot by outboxRepository.snapshot.collectAsState()
    val scope = rememberCoroutineScope()

    if (snapshot.pending == 0 && snapshot.failed == 0 && snapshot.lastError == null) return

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                run {
                    val einheit = if (snapshot.pending == 1) "Änderung wartet" else "Änderungen warten"
                    when {
                        snapshot.syncing -> "Wird synchronisiert …"
                        snapshot.failed > 0 -> "${snapshot.pending} warten · ${snapshot.failed} abgelehnt"
                        snapshot.lastError != null -> "${snapshot.pending} $einheit (${snapshot.lastError})"
                        else -> "${snapshot.pending} $einheit auf Netz"
                    }
                },
                style = MaterialTheme.typography.bodySmall,
            )
            if (snapshot.failed > 0) {
                TextButton(onClick = { scope.launch { outboxRepository.discardFailed() } }) {
                    Text("Verwerfen")
                }
            }
        }
    }
}
