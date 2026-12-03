package com.kirkanos.ourspots.ui.screens.video

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirkanos.ourspots.data.RoutingRepository
import com.kirkanos.ourspots.data.TripsRepository
import com.kirkanos.ourspots.data.VideoRepository
import com.kirkanos.ourspots.network.dto.Kamerapunkt
import com.kirkanos.ourspots.network.dto.RouteOptions
import com.kirkanos.ourspots.network.dto.StageInput
import com.kirkanos.ourspots.network.dto.TripRouteDto
import com.kirkanos.ourspots.network.dto.VideoEinstellungen
import com.kirkanos.ourspots.network.dto.VideoGroesse
import com.kirkanos.ourspots.network.dto.VideoInput
import com.kirkanos.ourspots.network.dto.VideoJobDto
import com.kirkanos.ourspots.network.dto.VideoJobStatus
import com.kirkanos.ourspots.network.dto.VideoMarker
import com.kirkanos.ourspots.network.dto.VideoStil
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class TripVideoUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val track: VideoTrack? = null,
    val stations: List<VideoStation> = emptyList(),
    val route: TripRouteDto? = null,
    val configured: Boolean = false,
    val musikVorhanden: Boolean = false,
    // Einstellungen
    val stil: VideoStil = VideoStil.LIBERTY,
    val marker: VideoMarker = VideoMarker.WOHNMOBIL,
    val gelaende: Boolean = true,
    val ueberhoehung: Double = 3.0,
    val ruhigeBeschriftung: Boolean = true,
    val sekundenProHundertKm: Double = 8.0,
    val haltSekunden: Double = 2.0,
    val neigung: Double = 45.0,
    val kameraDrehtMit: Boolean = false,
    val groesse: VideoGroesse = VideoGroesse.HD,
    val titel: Boolean = true,
    val schluss: Boolean = true,
    val musik: String? = null,
    val musikLautstaerke: Double = 0.35,
    val bilderProSekunde: Int = 25,
    val haltProStation: List<Double> = emptyList(),
    val schildProStation: List<Boolean> = emptyList(),
    // Vorschau
    val zeit: Double = 0.0,
    val gesamtdauer: Double = 0.0,
    val laeuft: Boolean = false,
    // Renderauftrag
    val job: VideoJobDto? = null,
    val starting: Boolean = false,
    val jobError: String? = null,
    val uploadingMusik: Boolean = false,
) {
    val zustand: VideoZustand?
        get() {
            val t = track ?: return null
            val (dauer, fn) = buildTimeline(t, stations, sekundenProHundertKm, haltSekunden, haltProStation)
            return fn(zeit)
        }

    val laeuftGerade: Boolean
        get() = job?.status == VideoJobStatus.WARTEND || job?.status == VideoJobStatus.LAEUFT
}

/** Spiegelt TripVideo.tsx, aber mit einer flachen 2D-Vorschau statt der 3D-WebGL-Szene (siehe Kommentar in VideoEinstellungen). */
class TripVideoViewModel(
    private val tripsRepository: TripsRepository,
    private val routingRepository: RoutingRepository,
    private val videoRepository: VideoRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TripVideoUiState())
    val uiState: StateFlow<TripVideoUiState> = _uiState

    private var requested: String? = null
    private var tripId: String? = null
    private var playbackJob: kotlinx.coroutines.Job? = null
    private var pollJob: kotlinx.coroutines.Job? = null

    fun load(tripId: String) {
        this.tripId = tripId
        if (requested == tripId) return
        requested = tripId
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(loading = true, error = null) }

                val configured = videoRepository.configured().getOrDefault(false)
                val musikVorhanden = videoRepository.musikVorhanden(tripId).getOrDefault(false)
                val waypoints = tripsRepository.waypoints(tripId).getOrDefault(emptyList())
                val stages = tripsRepository.stages(tripId).getOrDefault(emptyList()).map {
                    StageInput(it.id, it.seq, it.title, it.date, it.notes, it.lat, it.lon, it.address)
                }

                val route = routingRepository.route(tripId, RouteOptions()).getOrNull()

                if (route == null || waypoints.size < 2) {
                    _uiState.update {
                        it.copy(loading = false, configured = configured, musikVorhanden = musikVorhanden, route = route)
                    }
                    return@launch
                }

                val track = buildTrack(route.legs)
                if (track == null) {
                    _uiState.update { it.copy(loading = false, configured = configured, musikVorhanden = musikVorhanden, route = route) }
                    return@launch
                }
                val stations = buildStations(track, stages, waypoints, route.legs)
                val (gesamtdauer, _) = buildTimeline(track, stations, _uiState.value.sekundenProHundertKm, _uiState.value.haltSekunden, emptyList())

                _uiState.update {
                    it.copy(
                        loading = false, configured = configured, musikVorhanden = musikVorhanden,
                        route = route, track = track, stations = stations, gesamtdauer = gesamtdauer,
                    )
                }
                refreshJobStatus()
            } catch (e: Throwable) {
                _uiState.update { it.copy(loading = false, error = e.message ?: "Fehler") }
            }
        }
    }

    // --- Einstellungen -------------------------------------------------------

    fun setStil(v: VideoStil) = _uiState.update { it.copy(stil = v) }
    fun setMarker(v: VideoMarker) = _uiState.update { it.copy(marker = v) }
    fun toggleGelaende() = _uiState.update { it.copy(gelaende = !it.gelaende) }
    fun setUeberhoehung(v: Double) = _uiState.update { it.copy(ueberhoehung = v) }
    fun toggleRuhigeBeschriftung() = _uiState.update { it.copy(ruhigeBeschriftung = !it.ruhigeBeschriftung) }
    fun setTempo(v: Double) = _uiState.update { it.copy(sekundenProHundertKm = v) }
    fun setHaltSekunden(v: Double) = _uiState.update { it.copy(haltSekunden = v) }
    fun setNeigung(v: Double) = _uiState.update { it.copy(neigung = v) }
    fun toggleKameraDrehtMit() = _uiState.update { it.copy(kameraDrehtMit = !it.kameraDrehtMit) }
    fun setGroesse(v: VideoGroesse) = _uiState.update { it.copy(groesse = v) }
    fun toggleTitel() = _uiState.update { it.copy(titel = !it.titel) }
    fun toggleSchluss() = _uiState.update { it.copy(schluss = !it.schluss) }
    fun setMusik(v: String?) = _uiState.update { it.copy(musik = v) }
    fun setMusikLautstaerke(v: Double) = _uiState.update { it.copy(musikLautstaerke = v) }
    fun setBilderProSekunde(v: Int) = _uiState.update { it.copy(bilderProSekunde = v) }

    fun setStationHalt(index: Int, value: Double) {
        _uiState.update { state ->
            val list = state.stations.indices.map { i ->
                state.haltProStation.getOrNull(i) ?: if (state.stations[i].etappenziel) state.haltSekunden else 0.0
            }.toMutableList()
            list[index] = value
            state.copy(haltProStation = list)
        }
    }

    fun setStationSchild(index: Int, value: Boolean) {
        _uiState.update { state ->
            val list = state.stations.indices.map { i -> state.schildProStation.getOrNull(i) ?: (state.stations[i].anteil > 0) }.toMutableList()
            list[index] = value
            state.copy(schildProStation = list)
        }
    }

    // --- Vorschau --------------------------------------------------------------

    fun togglePlay() {
        val state = _uiState.value
        if (state.laeuft) {
            _uiState.update { it.copy(laeuft = false) }
            playbackJob?.cancel()
            return
        }
        val (dauer, _) = buildTimeline(state.track ?: return, state.stations, state.sekundenProHundertKm, state.haltSekunden, state.haltProStation)
        val startZeit = if (state.zeit >= dauer) 0.0 else state.zeit
        _uiState.update { it.copy(laeuft = true, zeit = startZeit, gesamtdauer = dauer) }
        playbackJob = viewModelScope.launch {
            var last = System.nanoTime()
            while (isActive) {
                delay(32)
                val now = System.nanoTime()
                val delta = (now - last) / 1_000_000_000.0
                last = now
                _uiState.update { s ->
                    val neu = s.zeit + delta
                    if (neu >= s.gesamtdauer) s.copy(zeit = s.gesamtdauer, laeuft = false) else s.copy(zeit = neu)
                }
                if (!_uiState.value.laeuft) break
            }
        }
    }

    fun seek(zeit: Double) {
        playbackJob?.cancel()
        val (dauer, _) = buildTimeline(_uiState.value.track ?: return, _uiState.value.stations, _uiState.value.sekundenProHundertKm, _uiState.value.haltSekunden, _uiState.value.haltProStation)
        _uiState.update { it.copy(laeuft = false, zeit = zeit.coerceIn(0.0, dauer), gesamtdauer = dauer) }
    }

    // --- Renderauftrag -----------------------------------------------------

    fun startVideo() {
        val id = tripId ?: return
        val state = _uiState.value
        val input = VideoInput(
            stil = state.stil, marker = state.marker, gelaende = state.gelaende, ueberhoehung = state.ueberhoehung,
            ruhigeBeschriftung = state.ruhigeBeschriftung,
            einstellungen = VideoEinstellungen(
                sekundenProHundertKm = state.sekundenProHundertKm, haltSekunden = state.haltSekunden,
                vorspannSekunden = if (state.titel) 3.0 else 0.0, abspannSekunden = if (state.schluss) 4.0 else 0.0,
                fahrtZoom = 10.0, haltZoom = 12.0, neigung = state.neigung, kameraDrehtMit = state.kameraDrehtMit,
                haltProStation = state.haltProStation, schildProStation = state.schildProStation,
                fotoProStation = emptyList(), kameraPunkte = emptyList<Kamerapunkt>(),
            ),
            groesse = state.groesse, titel = state.titel, schluss = state.schluss,
            musik = state.musik, musikLautstaerke = state.musikLautstaerke, bilderProSekunde = state.bilderProSekunde,
        )
        viewModelScope.launch {
            _uiState.update { it.copy(starting = true, jobError = null) }
            videoRepository.start(id, input).fold(
                onSuccess = { job -> _uiState.update { it.copy(starting = false, job = job) }; pollStatus() },
                onFailure = { e -> _uiState.update { it.copy(starting = false, jobError = e.message ?: "Konnte nicht gestartet werden") } },
            )
        }
    }

    fun removeVideo() {
        val id = tripId ?: return
        viewModelScope.launch {
            videoRepository.remove(id)
            _uiState.update { it.copy(job = null) }
        }
    }

    private fun refreshJobStatus() {
        val id = tripId ?: return
        viewModelScope.launch {
            videoRepository.jobStatus(id).getOrNull()?.let { job ->
                _uiState.update { it.copy(job = job) }
                if (job.status == VideoJobStatus.WARTEND || job.status == VideoJobStatus.LAEUFT) pollStatus()
            }
        }
    }

    private fun pollStatus() {
        val id = tripId ?: return
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive) {
                delay(2000)
                val job = videoRepository.jobStatus(id).getOrNull() ?: break
                _uiState.update { it.copy(job = job) }
                if (job.status != VideoJobStatus.WARTEND && job.status != VideoJobStatus.LAEUFT) break
            }
        }
    }

    fun uploadMusik(file: File) {
        val id = tripId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(uploadingMusik = true) }
            videoRepository.musikHochladen(id, file, "audio/mpeg")
            val vorhanden = videoRepository.musikVorhanden(id).getOrDefault(false)
            _uiState.update { it.copy(uploadingMusik = false, musikVorhanden = vorhanden) }
        }
    }

    fun removeMusik() {
        val id = tripId ?: return
        viewModelScope.launch {
            videoRepository.musikLoeschen(id)
            _uiState.update { it.copy(musikVorhanden = false, musik = if (it.musik == "eigene") null else it.musik) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
        pollJob?.cancel()
    }
}
