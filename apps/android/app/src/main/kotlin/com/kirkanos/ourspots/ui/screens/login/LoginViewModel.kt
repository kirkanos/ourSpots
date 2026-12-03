package com.kirkanos.ourspots.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val checkingDevLogin: Boolean = true,
    val devLoginAvailable: Boolean = false,
    val loggingIn: Boolean = false,
    val error: String? = null,
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val available = authRepository.devLoginAvailable()
            _uiState.value = _uiState.value.copy(checkingDevLogin = false, devLoginAvailable = available)
        }
    }

    fun devLogin() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loggingIn = true, error = null)
            authRepository.devLogin()
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        loggingIn = false,
                        error = "Anmeldung fehlgeschlagen: ${it.message ?: "unbekannter Fehler"}",
                    )
                }
            // Bei Erfolg wechselt authRepository.session auf LoggedIn, das uebernimmt die Navigation.
        }
    }
}
