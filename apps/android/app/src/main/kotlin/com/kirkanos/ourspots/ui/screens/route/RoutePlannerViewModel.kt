package com.kirkanos.ourspots.ui.screens.route

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.AuthRepository
import com.kirkanos.ourspots.data.RoutingRepository
import com.kirkanos.ourspots.data.SessionState
import com.kirkanos.ourspots.data.TripsRepository
import com.kirkanos.ourspots.network.dto.HomeDto
import com.kirkanos.ourspots.network.dto.OptimizeOptions
import com.kirkanos.ourspots.network.dto.OptimizeResultDto
import com.kirkanos.ourspots.network.dto.RouteOptions
import com.kirkanos.ourspots.network.dto.RoutePreference
import com.kirkanos.ourspots.network.dto.StageDto
import com.kirkanos.ourspots.network.dto.StageInput
import com.kirkanos.ourspots.network.dto.TripRouteDto
import com.kirkanos.ourspots.network.dto.WaypointDto
import com.kirkanos.ourspots.network.dto.WaypointInput
import com.kirkanos.ourspots.network.dto.WaypointKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class RoutePlannerUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val start: WaypointInput? = null,
    val vias: List<WaypointInput> = emptyList(),
    val end: WaypointInput? = null,
    val dirty: Boolean = false,
    val savingWaypoints: Boolean = false,
    val saveWaypointsError: String? = null,
    val stages: List<StageInput> = emptyList(),
    val stagesDirty: Boolean = false,
    val savingStages: Boolean = false,
    val saveStagesError: String? = null,
    val showStages: Boolean = false,
    val home: HomeDto? = null,
    val routingConfigured: Boolean = true,
    val preference: RoutePreference = RoutePreference.RECOMMENDED,
    val avoidTollways: Boolean = false,
    val avoidFerries: Boolean = false,
    val avoidHighways: Boolean = false,
    val route: TripRouteDto? = null,
    val calculating: Boolean = false,
    val calculateError: String? = null,
    val optimizing: Boolean = false,
    val optimizeError: String? = null,
    val proposal: OptimizeResultDto? = null,
) {
    val draft: List<WaypointInput>
        get() {
            val list = listOfNotNull(start) + vias + listOfNotNull(end)
            return list.mapIndexed { index, wp ->
                wp.copy(
                    seq = index,
                    kind = when {
                        wp === start -> WaypointKind.START
                        wp === end -> WaypointKind.END
                        else -> WaypointKind.VIA
                    },
                )
            }
        }

    val canOptimize: Boolean
        get() {
            val stageStops = stages.count { it.lat != null }
            return if (stageStops >= 2) start != null && end != null else vias.size >= 2
        }
}

/** Spiegelt RoutePlanner.tsx: Start/Ziel/Zwischenziele, Etappen, Routenberechnung. */
class RoutePlannerViewModel(
    private val tripsRepository: TripsRepository,
    private val routingRepository: RoutingRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RoutePlannerUiState())
    val uiState: StateFlow<RoutePlannerUiState> = _uiState

    private var requestedTripId: String? = null
    private var tripId: String? = null

    fun load(tripId: String) {
        this.tripId = tripId
        if (requestedTripId == tripId) return
        requestedTripId = tripId

        val home = (authRepository.session.value as? SessionState.LoggedIn)?.user?.home
        _uiState.update { it.copy(home = home) }

        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            val waypointsResult = tripsRepository.waypoints(tripId)
            val stagesResult = tripsRepository.stages(tripId)
            val configured = routingRepository.status().getOrDefault(true)

            if (waypointsResult.isFailure || stagesResult.isFailure) {
                _uiState.update { it.copy(loading = false, error = "Route konnte nicht geladen werden.") }
                return@launch
            }

            val waypoints = waypointsResult.getOrDefault(emptyList()).sortedBy { it.seq }
            val stages = stagesResult.getOrDefault(emptyList()).sortedBy { it.seq }

            _uiState.update {
                it.copy(
                    loading = false,
                    start = waypoints.firstOrNull()?.let(::toInput),
                    end = if (waypoints.size > 1) waypoints.last().let(::toInput) else null,
                    vias = if (waypoints.size > 2) waypoints.subList(1, waypoints.size - 1).map(::toInput) else emptyList(),
                    stages = stages.map(::toStageInput),
                    routingConfigured = configured,
                )
            }
        }
    }

    private fun toInput(wp: WaypointDto): WaypointInput = WaypointInput(
        id = wp.id, stageId = wp.stageId, seq = wp.seq, kind = wp.kind, name = wp.name,
        lat = wp.lat, lon = wp.lon, address = wp.address, plannedArrival = wp.plannedArrival,
        plannedNights = wp.plannedNights, locked = wp.locked,
    )

    private fun toStageInput(s: StageDto): StageInput = StageInput(
        id = s.id, seq = s.seq, title = s.title, date = s.date, notes = s.notes,
        lat = s.lat, lon = s.lon, address = s.address,
    )

    private fun markDirty() = _uiState.update { it.copy(dirty = true) }

    fun setStart(name: String, lat: Double, lon: Double, address: String?) {
        _uiState.update { state ->
            state.copy(start = place(state.start, name, lat, lon, address))
        }
        markDirty()
    }

    fun setEnd(name: String, lat: Double, lon: Double, address: String?) {
        _uiState.update { state -> state.copy(end = place(state.end, name, lat, lon, address)) }
        markDirty()
    }

    fun clearStart() { _uiState.update { it.copy(start = null) }; markDirty() }
    fun clearEnd() { _uiState.update { it.copy(end = null) }; markDirty() }

    fun copyStartToEnd() {
        val start = _uiState.value.start ?: return
        _uiState.update { it.copy(end = place(it.end, start.name, start.lat, start.lon, start.address)) }
        markDirty()
    }

    fun useHomeFor(slot: String) {
        val home = _uiState.value.home ?: return
        if (slot == "start") setStart(home.name, home.lat, home.lon, home.address) else setEnd(home.name, home.lat, home.lon, home.address)
    }

    private fun place(previous: WaypointInput?, name: String, lat: Double, lon: Double, address: String?): WaypointInput =
        WaypointInput(
            id = previous?.id, stageId = previous?.stageId, seq = previous?.seq ?: 0,
            kind = previous?.kind ?: WaypointKind.VIA, name = name, lat = lat, lon = lon, address = address,
            plannedArrival = previous?.plannedArrival, plannedNights = previous?.plannedNights,
            locked = previous?.locked ?: false,
        )

    fun addVia(name: String, lat: Double, lon: Double, address: String?) {
        _uiState.update { it.copy(vias = it.vias + place(null, name, lat, lon, address)) }
        markDirty()
    }

    fun removeVia(index: Int) {
        _uiState.update { it.copy(vias = it.vias.filterIndexed { i, _ -> i != index }) }
        markDirty()
    }

    fun moveVia(index: Int, delta: Int) {
        _uiState.update { state ->
            val next = state.vias.toMutableList()
            val other = index + delta
            if (other !in next.indices) return@update state
            val tmp = next[index]; next[index] = next[other]; next[other] = tmp
            state.copy(vias = next)
        }
        markDirty()
    }

    fun toggleViaLocked(index: Int) {
        _uiState.update { state ->
            val next = state.vias.toMutableList()
            next[index] = next[index].copy(locked = !next[index].locked)
            state.copy(vias = next)
        }
        markDirty()
    }

    fun setViaStage(index: Int, stageId: String?) {
        _uiState.update { state ->
            val next = state.vias.toMutableList()
            next[index] = next[index].copy(stageId = stageId)
            state.copy(vias = next)
        }
        markDirty()
    }

    fun saveWaypoints() {
        val id = tripId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(savingWaypoints = true, saveWaypointsError = null) }
            tripsRepository.replaceWaypoints(id, _uiState.value.draft).fold(
                onSuccess = { _uiState.update { it.copy(savingWaypoints = false, dirty = false) } },
                onFailure = { e -> _uiState.update { it.copy(savingWaypoints = false, saveWaypointsError = e.message ?: "Speichern fehlgeschlagen") } },
            )
        }
    }

    fun discardWaypoints() { _uiState.update { it.copy(dirty = false) }; requestedTripId = null; tripId?.let(::load) }

    fun setShowStages(value: Boolean) = _uiState.update { it.copy(showStages = value) }

    fun addStage() {
        _uiState.update { it.copy(stages = it.stages + StageInput(seq = it.stages.size), stagesDirty = true) }
    }

    fun updateStage(index: Int, patch: (StageInput) -> StageInput) {
        _uiState.update { state ->
            val next = state.stages.toMutableList()
            next[index] = patch(next[index])
            state.copy(stages = next, stagesDirty = true)
        }
    }

    fun removeStage(index: Int) {
        _uiState.update { state ->
            val next = state.stages.filterIndexed { i, _ -> i != index }.mapIndexed { i, s -> s.copy(seq = i) }
            state.copy(stages = next, stagesDirty = true)
        }
    }

    fun moveStage(index: Int, delta: Int) {
        _uiState.update { state ->
            val next = state.stages.toMutableList()
            val other = index + delta
            if (other !in next.indices) return@update state
            val tmp = next[index]; next[index] = next[other]; next[other] = tmp
            state.copy(stages = next.mapIndexed { i, s -> s.copy(seq = i) }, stagesDirty = true)
        }
    }

    fun saveStages() {
        val id = tripId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(savingStages = true, saveStagesError = null) }
            tripsRepository.replaceStages(id, _uiState.value.stages).fold(
                onSuccess = { stages ->
                    _uiState.update { it.copy(savingStages = false, stagesDirty = false, stages = stages.map(::toStageInput)) }
                },
                onFailure = { e -> _uiState.update { it.copy(savingStages = false, saveStagesError = e.message ?: "Speichern fehlgeschlagen") } },
            )
        }
    }

    fun discardStages() { requestedTripId = null; tripId?.let(::load) }

    fun setPreference(value: RoutePreference) = _uiState.update { it.copy(preference = value) }
    fun toggleAvoidTollways() = _uiState.update { it.copy(avoidTollways = !it.avoidTollways) }
    fun toggleAvoidFerries() = _uiState.update { it.copy(avoidFerries = !it.avoidFerries) }
    fun toggleAvoidHighways() = _uiState.update { it.copy(avoidHighways = !it.avoidHighways) }

    fun calculateRoute() {
        val id = tripId ?: return
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(calculating = true, calculateError = null) }
            val options = RouteOptions(
                preference = state.preference,
                avoidTollways = state.avoidTollways,
                avoidFerries = state.avoidFerries,
                avoidHighways = state.avoidHighways,
            )
            routingRepository.route(id, options).fold(
                onSuccess = { route -> _uiState.update { it.copy(calculating = false, route = route) } },
                onFailure = { e -> _uiState.update { it.copy(calculating = false, calculateError = e.message ?: "Route konnte nicht berechnet werden") } },
            )
        }
    }

    fun optimize() {
        val id = tripId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(optimizing = true, optimizeError = null) }
            routingRepository.optimize(id, OptimizeOptions()).fold(
                onSuccess = { result -> _uiState.update { it.copy(optimizing = false, proposal = result) } },
                onFailure = { e -> _uiState.update { it.copy(optimizing = false, optimizeError = e.message ?: "Optimierung fehlgeschlagen") } },
            )
        }
    }

    fun dismissProposal() = _uiState.update { it.copy(proposal = null) }

    fun applyProposal() {
        val proposal = _uiState.value.proposal ?: return
        if (proposal.target == "stages") {
            val byId = _uiState.value.stages.filter { it.id != null }.associateBy { it.id }
            val next = proposal.stageIds.mapNotNull { byId[it] }
            _uiState.update { it.copy(stages = next.mapIndexed { i, s -> s.copy(seq = i) }, stagesDirty = true, showStages = true, proposal = null) }
        } else {
            val byId = _uiState.value.vias.filter { it.id != null }.associateBy { it.id }
            val next = proposal.waypointIds.mapNotNull { byId[it] }
            _uiState.update { it.copy(vias = next, dirty = true, proposal = null) }
        }
    }
}
