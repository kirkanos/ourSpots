package com.kirkanos.ourspots.data

import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.HomeInput
import com.kirkanos.ourspots.network.dto.UserDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

sealed interface SessionState {
    data object Checking : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val user: UserDto) : SessionState
}

class AuthRepository(private val api: ApiClient, private val appContext: Context) {
    private val _session = MutableStateFlow<SessionState>(SessionState.Checking)
    val session: StateFlow<SessionState> = _session

    /** Fuer Vergleiche wie "bin ich das?" in Mitglieder- oder Mitreisenden-Listen. */
    fun currentUserId(): String? = (_session.value as? SessionState.LoggedIn)?.user?.id

    /** Beim App-Start pruefen, ob die gespeicherte Session-Cookie noch gilt. */
    suspend fun restoreSession() {
        runCatching { api.authApi.me() }
            .onSuccess { _session.value = SessionState.LoggedIn(it) }
            .onFailure { _session.value = SessionState.LoggedOut }
    }

    suspend fun devLoginAvailable(): Boolean =
        runCatching { api.authApi.config().devLogin }.getOrDefault(false)

    suspend fun devLogin(): Result<UserDto> =
        runCatching {
            api.authApi.devLogin()
            val user = api.authApi.me()
            _session.value = SessionState.LoggedIn(user)
            user
        }

    /**
     * Meldet auch bei Authelia ab, sonst landet der naechste Login-Klick sofort
     * wieder in einer aktiven SSO-Sitzung (wie in Layout.tsx fuers Web). Die App
     * selbst ist zu diesem Zeitpunkt schon auf den Login-Screen gewechselt (der
     * Session-Wechsel oben raeumt die ganze eingeloggte Oberflaeche samt dieses
     * Aufrufers weg) – die Abmeldung bei Authelia laeuft deshalb losgeloest davon,
     * in einer eigenen, unsichtbaren WebView: Custom Tabs teilen ihren
     * Cookie-Speicher nicht mit dem App-Prozess, eine WebView schon.
     */
    suspend fun logout() {
        val endSessionUrl = runCatching { api.authApi.logout() }.getOrNull()?.endSessionUrl
        api.cookieJar.clear()
        _session.value = SessionState.LoggedOut
        if (endSessionUrl != null) {
            withContext(Dispatchers.Main) { endAutheliaSsoSession(appContext, endSessionUrl) }
        }
    }

    suspend fun setHome(input: HomeInput): Result<UserDto> =
        runCatching { api.authApi.setHome(input) }.onSuccess { _session.value = SessionState.LoggedIn(it) }

    suspend fun clearHome(): Result<UserDto> =
        runCatching { api.authApi.clearHome() }.onSuccess { _session.value = SessionState.LoggedIn(it) }
}

private fun endAutheliaSsoSession(context: Context, url: String) {
    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String?) {
            view.destroy()
        }
    }
    webView.loadUrl(url)
}
