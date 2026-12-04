package com.kirkanos.ourspots.ui.screens.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.AdminRepository
import com.kirkanos.ourspots.data.AuthRepository
import com.kirkanos.ourspots.data.ImportRepository
import com.kirkanos.ourspots.data.SessionState
import com.kirkanos.ourspots.data.TripsRepository
import com.kirkanos.ourspots.data.VehiclesRepository
import com.kirkanos.ourspots.network.dto.AdminUserDto
import com.kirkanos.ourspots.network.dto.HomeInput
import com.kirkanos.ourspots.network.dto.ImportResultDto
import com.kirkanos.ourspots.network.dto.TripDto
import com.kirkanos.ourspots.network.dto.UserDto
import com.kirkanos.ourspots.network.dto.VehicleDto
import com.kirkanos.ourspots.network.dto.VehicleInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface VehicleEditTarget {
    data object New : VehicleEditTarget
    data class Existing(val vehicle: VehicleDto) : VehicleEditTarget
}

data class SettingsUiState(
    val user: UserDto? = null,
    val vehicles: List<VehicleDto> = emptyList(),
    val trips: List<TripDto> = emptyList(),
    val editingHome: Boolean = false,
    val savingHome: Boolean = false,
    val homeError: String? = null,
    val editingVehicle: VehicleEditTarget? = null,
    val savingVehicle: Boolean = false,
    val vehicleError: String? = null,
    val importTripId: String? = null,
    val importing: Boolean = false,
    val importResult: ImportResultDto? = null,
    val importError: String? = null,
    val isAdmin: Boolean = false,
    val einrichtungOffen: Boolean = false,
    val claimingAdmin: Boolean = false,
    val claimError: String? = null,
    val adminUsers: List<AdminUserDto> = emptyList(),
)

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val vehiclesRepository: VehiclesRepository,
    private val tripsRepository: TripsRepository,
    private val importRepository: ImportRepository,
    private val adminRepository: AdminRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        val currentUser = (authRepository.session.value as? SessionState.LoggedIn)?.user
        _uiState.value = _uiState.value.copy(user = currentUser, isAdmin = currentUser?.role == "admin")
        viewModelScope.launch {
            vehiclesRepository.list().onSuccess { vehicles -> _uiState.value = _uiState.value.copy(vehicles = vehicles) }
            tripsRepository.list().onSuccess { trips -> _uiState.value = _uiState.value.copy(trips = trips) }
            if (_uiState.value.isAdmin) loadAdminUsers() else {
                adminRepository.einrichtungOffen().onSuccess { offen ->
                    _uiState.value = _uiState.value.copy(einrichtungOffen = offen)
                }
            }
        }
    }

    private suspend fun loadAdminUsers() {
        adminRepository.users().onSuccess { users -> _uiState.value = _uiState.value.copy(adminUsers = users) }
    }

    // --- Zuhause -------------------------------------------------------------

    fun editHome(open: Boolean) {
        _uiState.value = _uiState.value.copy(editingHome = open, homeError = null)
    }

    fun saveHome(input: HomeInput) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(savingHome = true, homeError = null)
            authRepository.setHome(input)
                .onSuccess { user -> _uiState.value = _uiState.value.copy(user = user, savingHome = false, editingHome = false) }
                .onFailure { _uiState.value = _uiState.value.copy(savingHome = false, homeError = it.message ?: "Konnte nicht gespeichert werden.") }
        }
    }

    fun clearHome() {
        viewModelScope.launch {
            authRepository.clearHome().onSuccess { user -> _uiState.value = _uiState.value.copy(user = user) }
        }
    }

    // --- Fahrzeuge -------------------------------------------------------------

    fun editVehicle(target: VehicleEditTarget?) {
        _uiState.value = _uiState.value.copy(editingVehicle = target, vehicleError = null)
    }

    fun saveVehicle(input: VehicleInput) {
        val target = _uiState.value.editingVehicle ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(savingVehicle = true, vehicleError = null)
            val result = when (target) {
                is VehicleEditTarget.New -> vehiclesRepository.create(input)
                is VehicleEditTarget.Existing -> vehiclesRepository.update(target.vehicle.id, input)
            }
            result
                .onSuccess {
                    vehiclesRepository.list().onSuccess { vehicles -> _uiState.value = _uiState.value.copy(vehicles = vehicles) }
                    _uiState.value = _uiState.value.copy(savingVehicle = false, editingVehicle = null)
                }
                .onFailure { _uiState.value = _uiState.value.copy(savingVehicle = false, vehicleError = it.message ?: "Konnte nicht gespeichert werden.") }
        }
    }

    fun removeVehicle(id: String) {
        viewModelScope.launch {
            vehiclesRepository.remove(id).onSuccess {
                vehiclesRepository.list().onSuccess { vehicles -> _uiState.value = _uiState.value.copy(vehicles = vehicles) }
            }
        }
    }

    // --- Import -------------------------------------------------------------

    fun selectImportTrip(tripId: String?) {
        _uiState.value = _uiState.value.copy(importTripId = tripId)
    }

    fun importFile(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(importing = true, importError = null, importResult = null)
            importRepository.import(uri, _uiState.value.importTripId)
                .onSuccess { result -> _uiState.value = _uiState.value.copy(importing = false, importResult = result) }
                .onFailure { _uiState.value = _uiState.value.copy(importing = false, importError = it.message ?: "Import fehlgeschlagen.") }
        }
    }

    // --- Nutzerverwaltung -------------------------------------------------------------

    fun claimAdmin(token: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(claimingAdmin = true, claimError = null)
            adminRepository.beanspruchen(token)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(claimingAdmin = false, isAdmin = true, einrichtungOffen = false)
                    loadAdminUsers()
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(claimingAdmin = false, claimError = it.message ?: "Token ungültig.")
                }
        }
    }

    fun setRole(userId: String, role: String, canRenderVideo: Boolean) {
        viewModelScope.launch {
            adminRepository.setzeRolle(userId, role, canRenderVideo)
                .onSuccess { users -> _uiState.value = _uiState.value.copy(adminUsers = users) }
        }
    }

    // --- Abmelden -------------------------------------------------------------

    /** AuthRepository.logout() beendet nebenbei auch die Authelia-SSO-Sitzung (siehe dort). */
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}
