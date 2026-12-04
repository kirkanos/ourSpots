package com.kirkanos.ourspots.ui.screens.login

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.kirkanos.ourspots.BuildConfig
import com.kirkanos.ourspots.network.PersistentCookieJar
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import okhttp3.Cookie
import okhttp3.HttpUrl.Companion.toHttpUrl

/** Name des Session-Cookies – deckungsgleich mit SESSION_COOKIE in apps/api/src/auth/auth.constants.ts. */
private const val SESSION_COOKIE_NAME = "ourspots_sid"

/**
 * Durchlaeuft den serverseitigen OIDC-Flow (/auth/login -> Authelia -> /auth/callback)
 * in einer WebView und uebernimmt danach das dort gesetzte Session-Cookie in den
 * OkHttp-CookieJar der App.
 *
 * Custom Tabs waeren hier keine Option: ihr Cookie-Speicher ist vom App-Prozess
 * getrennt, eine eingebettete WebView teilt sich die globale CookieManager-Instanz
 * aber mit jedem WebView im Prozess – genau das macht die Uebernahme moeglich, ohne
 * dass das Backend je ein Token an den Client ausliefern muesste.
 */
@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthWebViewScreen(
    cookieJar: PersistentCookieJar,
    onFinished: (success: Boolean, message: String?) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val apiUrl = remember { BuildConfig.API_BASE_URL.toHttpUrl() }
    val origin = remember { apiUrl.newBuilder().encodedPath("/").build().toString().removeSuffix("/") }
    val apiHost = apiUrl.host
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val currentOnFinished by rememberUpdatedState(onFinished)

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Anmelden") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(OurSpotsIcons.Close, contentDescription = "Abbrechen")
                    }
                },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView,
                                request: WebResourceRequest,
                            ): Boolean {
                                val url = request.url
                                val leftTheApi = url.host == apiHost && url.path?.startsWith("/api/") != true
                                if (request.isForMainFrame && leftTheApi) {
                                    val cookieHeader = CookieManager.getInstance().getCookie(origin)
                                    val sessionValue = extractSessionCookie(cookieHeader)
                                    if (sessionValue != null) {
                                        cookieJar.saveFromResponse(
                                            apiUrl,
                                            listOf(
                                                Cookie.Builder()
                                                    .name(SESSION_COOKIE_NAME)
                                                    .value(sessionValue)
                                                    .domain(apiHost)
                                                    .path("/")
                                                    .build(),
                                            ),
                                        )
                                        currentOnFinished(true, null)
                                    } else {
                                        currentOnFinished(false, errorMessageFor(url))
                                    }
                                    return true
                                }
                                return false
                            }

                            override fun onPageFinished(view: WebView, url: String?) {
                                loading = false
                            }
                        }
                        loadUrl("$origin/api/auth/login?returnTo=%2F")
                    }
                },
            )
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center).padding(24.dp))
            }
        }
    }
}

private fun extractSessionCookie(cookieHeader: String?): String? =
    cookieHeader
        ?.split(";")
        ?.map { it.trim() }
        ?.firstOrNull { it.startsWith("$SESSION_COOKIE_NAME=") }
        ?.substringAfter("=")

private fun errorMessageFor(url: Uri): String =
    url.getQueryParameter("error")?.let { "Authelia hat die Anmeldung abgelehnt: $it" }
        ?: "Die Anmeldung ist fehlgeschlagen oder abgelaufen. Bitte erneut versuchen."
