package com.kirkanos.ourspots.data

import android.content.Context
import com.kirkanos.ourspots.network.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Einfacher Dienst-Container statt Hilt/Dagger: fuer die Handvoll Abhaengigkeiten
 * dieses Prototyps lohnt sich ein Annotation-Processor-Framework noch nicht.
 */
class AppContainer(context: Context) {
    /** Lebt so lange wie die App – fuer Arbeiten, die keinen ViewModel-Besitzer haben (Outbox-Sync). */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val apiClient = ApiClient(context)
    val authRepository = AuthRepository(apiClient)
    val outboxRepository = OutboxRepository(context.applicationContext, apiClient, appScope)
    val spotsRepository = SpotsRepository(apiClient, outboxRepository)
    val tripsRepository = TripsRepository(apiClient)
    val vehiclesRepository = VehiclesRepository(apiClient)
    val routingRepository = RoutingRepository(apiClient)
    val journalRepository = JournalRepository(apiClient)
    val shareRepository = ShareRepository(apiClient)
    val publicRepository = PublicRepository(apiClient)
    val videoRepository = VideoRepository(apiClient)
    val geocodeRepository = GeocodeRepository(apiClient)
}
