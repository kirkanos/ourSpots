package com.kirkanos.ourspots.ui.screens.share

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.ShareRepository
import com.kirkanos.ourspots.network.dto.ShareLinkDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SharePanelUiState(
    val loading: Boolean = true,
    val links: List<ShareLinkDto> = emptyList(),
    val error: String? = null,
    val includePhotos: Boolean = true,
    val creating: Boolean = false,
    val createError: String? = null,
)

/** Spiegelt SharePanel.tsx: oeffentliche Nur-Lese-Links fuer eine Reise. */
class SharePanelViewModel(private val repository: ShareRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SharePanelUiState())
    val uiState: StateFlow<SharePanelUiState> = _uiState

    private var requested: String? = null
    private var tripId: String? = null

    fun load(tripId: String) {
        this.tripId = tripId
        if (requested == tripId) return
        requested = tripId
        reload()
    }

    private fun reload() {
        val id = tripId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            repository.list(id).fold(
                onSuccess = { links -> _uiState.update { it.copy(loading = false, links = links) } },
                onFailure = { _uiState.update { it.copy(loading = false, error = "Links konnten nicht geladen werden.") } },
            )
        }
    }

    fun setIncludePhotos(value: Boolean) = _uiState.update { it.copy(includePhotos = value) }

    fun create() {
        val id = tripId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(creating = true, createError = null) }
            repository.create(id, _uiState.value.includePhotos).fold(
                onSuccess = { _uiState.update { it.copy(creating = false) }; reload() },
                onFailure = { e -> _uiState.update { it.copy(creating = false, createError = e.message ?: "Link konnte nicht erstellt werden") } },
            )
        }
    }

    fun revoke(token: String) {
        viewModelScope.launch { repository.revoke(token); reload() }
    }
}
