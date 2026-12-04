package com.kirkanos.ourspots.data

import com.kirkanos.ourspots.network.ApiClient
import com.kirkanos.ourspots.network.dto.StageBulkInput
import com.kirkanos.ourspots.network.dto.StageDto
import com.kirkanos.ourspots.network.dto.StageInput
import com.kirkanos.ourspots.network.dto.TripDto
import com.kirkanos.ourspots.network.dto.TripInput
import com.kirkanos.ourspots.network.dto.TripMemberInput
import com.kirkanos.ourspots.network.dto.VehicleDto
import com.kirkanos.ourspots.network.dto.VehicleInput
import com.kirkanos.ourspots.network.dto.WaypointBulkInput
import com.kirkanos.ourspots.network.dto.WaypointDto
import com.kirkanos.ourspots.network.dto.WaypointInput
import java.util.UUID

class TripsRepository(private val api: ApiClient) {
    suspend fun list(): Result<List<TripDto>> = runCatching { api.tripsApi.list() }

    suspend fun get(id: String): Result<TripDto> = runCatching { api.tripsApi.get(id) }

    /** Neue Reisen bekommen ihre ID clientseitig – wie im Web per UUID, nicht per UUIDv7 (dafuer gibt es in Kotlin keine Stdlib-Funktion, und eine stabile Sortierung ist fuer diesen Prototyp nicht noetig). */
    suspend fun create(input: TripInput): Result<TripDto> =
        runCatching { api.tripsApi.upsert(UUID.randomUUID().toString(), input) }

    suspend fun update(id: String, input: TripInput): Result<TripDto> =
        runCatching { api.tripsApi.upsert(id, input) }

    suspend fun remove(id: String): Result<Unit> = runCatching { api.tripsApi.remove(id) }

    suspend fun addMember(tripId: String, input: TripMemberInput): Result<Unit> =
        runCatching { api.tripsApi.addMember(tripId, input) }

    suspend fun removeMember(tripId: String, userId: String): Result<Unit> =
        runCatching { api.tripsApi.removeMember(tripId, userId) }

    suspend fun stages(tripId: String): Result<List<StageDto>> =
        runCatching { api.tripsApi.stages(tripId) }

    suspend fun replaceStages(tripId: String, stages: List<StageInput>): Result<List<StageDto>> =
        runCatching { api.tripsApi.replaceStages(tripId, StageBulkInput(stages)) }

    suspend fun waypoints(tripId: String): Result<List<WaypointDto>> =
        runCatching { api.tripsApi.waypoints(tripId) }

    suspend fun replaceWaypoints(tripId: String, waypoints: List<WaypointInput>): Result<List<WaypointDto>> =
        runCatching { api.tripsApi.replaceWaypoints(tripId, WaypointBulkInput(waypoints)) }
}

class VehiclesRepository(private val api: ApiClient) {
    suspend fun list(): Result<List<VehicleDto>> = runCatching { api.vehiclesApi.list() }

    /** Anlegen und Bearbeiten laufen beide ueber PUT mit vom Client erzeugter ID (wie bei Reisen). */
    suspend fun create(input: VehicleInput): Result<VehicleDto> =
        runCatching { api.vehiclesApi.upsert(UUID.randomUUID().toString(), input) }

    suspend fun update(id: String, input: VehicleInput): Result<VehicleDto> =
        runCatching { api.vehiclesApi.upsert(id, input) }

    suspend fun remove(id: String): Result<Unit> = runCatching { api.vehiclesApi.remove(id) }
}
