package com.kirkanos.ourspots.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kirkanos.ourspots.network.PersistentCookieJar
import com.kirkanos.ourspots.ui.icons.OurSpotsLogo

@Composable
fun LoginScreen(viewModel: LoginViewModel, cookieJar: PersistentCookieJar, modifier: Modifier = Modifier) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.showWebView) {
        AuthWebViewScreen(
            cookieJar = cookieJar,
            onFinished = viewModel::onAutheliaLoginFinished,
            onCancel = viewModel::cancelAutheliaLogin,
            modifier = modifier,
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        OurSpotsLogo(modifier = Modifier.height(64.dp))
        Spacer(Modifier.height(16.dp))
        Text("OurSpots", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Reisen planen, Stellplätze sammeln und wiederfinden. Die Anmeldung läuft über deinen eigenen Authelia-Zugang.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))

        Button(onClick = viewModel::startAutheliaLogin, modifier = Modifier.fillMaxWidth()) {
            Text("Mit Authelia anmelden")
        }

        when {
            uiState.checkingDevLogin -> {
                Spacer(Modifier.height(24.dp))
                CircularProgressIndicator()
            }
            uiState.devLoginAvailable -> {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = viewModel::devLogin,
                    enabled = !uiState.loggingIn,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (uiState.loggingIn) "Melde an …" else "Lokal anmelden (Entwicklung)")
                }
                Text(
                    "Diese Abkürzung gibt es nur, weil DEV_LOGIN gesetzt ist.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }

        uiState.error?.let { error ->
            Spacer(Modifier.height(16.dp))
            Surface(color = MaterialTheme.colorScheme.errorContainer) {
                Text(
                    error,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}
