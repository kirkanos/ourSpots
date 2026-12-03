package com.kirkanos.ourspots.data

import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface SessionState {
    data object Checking : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val user: UserDto) : SessionState
}

class AuthRepository(private val api: ApiClient) {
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

    suspend fun logout() {
        runCatching { api.authApi.logout() }
        api.cookieJar.clear()
        _session.value = SessionState.LoggedOut
    }
}
