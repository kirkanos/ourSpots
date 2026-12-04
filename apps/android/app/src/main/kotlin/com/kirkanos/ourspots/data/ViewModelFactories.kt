package com.kirkanos.ourspots.data

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kirkanos.ourspots.ui.screens.login.LoginViewModel
import com.kirkanos.ourspots.ui.screens.map.MapViewModel
import com.kirkanos.ourspots.ui.screens.spotdetail.SpotDetailViewModel
import com.kirkanos.ourspots.ui.screens.spots.SpotsListViewModel
import com.kirkanos.ourspots.ui.screens.journal.TripJournalViewModel
import com.kirkanos.ourspots.ui.screens.journal.TripStatsViewModel
import com.kirkanos.ourspots.ui.screens.entdecken.EntdeckenListViewModel
import com.kirkanos.ourspots.ui.screens.entdecken.EntdeckenTripViewModel
import com.kirkanos.ourspots.ui.screens.route.RoutePlannerViewModel
import com.kirkanos.ourspots.ui.screens.settings.SettingsViewModel
import com.kirkanos.ourspots.ui.screens.share.SharePanelViewModel
import com.kirkanos.ourspots.ui.screens.spotform.SpotFormViewModel
import com.kirkanos.ourspots.ui.screens.video.TripVideoViewModel
import com.kirkanos.ourspots.ui.screens.trips.TripDetailViewModel
import com.kirkanos.ourspots.ui.screens.trips.TripSpotsViewModel
import com.kirkanos.ourspots.ui.screens.trips.TripsListViewModel

/**
 * Statt Hilt: eine Fabrik je Screen, die ihre Abhaengigkeiten direkt aus dem
 * AppContainer zieht. Fuer die Handvoll ViewModels dieses Prototyps reicht das.
 */
fun ourSpotsViewModelFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
    initializer { LoginViewModel(container.authRepository) }
    initializer { MapViewModel(container.spotsRepository) }
    initializer { SpotsListViewModel(container.spotsRepository) }
    initializer { SpotDetailViewModel(container.spotsRepository) }
    initializer { TripsListViewModel(container.tripsRepository) }
    initializer { TripDetailViewModel(container.tripsRepository, container.vehiclesRepository) }
    initializer { TripSpotsViewModel(container.spotsRepository) }
    initializer { RoutePlannerViewModel(container.tripsRepository, container.routingRepository, container.authRepository) }
    initializer { TripJournalViewModel(container.journalRepository) }
    initializer { TripStatsViewModel(container.journalRepository) }
    initializer { SharePanelViewModel(container.shareRepository) }
    initializer { EntdeckenListViewModel(container.publicRepository) }
    initializer { EntdeckenTripViewModel(container.publicRepository) }
    initializer { SpotFormViewModel(container.spotsRepository, container.tripsRepository, container.geocodeRepository) }
    initializer { TripVideoViewModel(container.tripsRepository, container.routingRepository, container.videoRepository) }
    initializer {
        SettingsViewModel(
            container.authRepository,
            container.vehiclesRepository,
            container.tripsRepository,
            container.importRepository,
            container.adminRepository,
        )
    }
}
