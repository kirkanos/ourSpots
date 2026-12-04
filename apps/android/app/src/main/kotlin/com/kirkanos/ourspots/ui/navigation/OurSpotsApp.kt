package com.kirkanos.ourspots.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kirkanos.ourspots.BuildConfig
import com.kirkanos.ourspots.OurSpotsApplication
import com.kirkanos.ourspots.data.AuthRepository
import com.kirkanos.ourspots.data.SessionState
import com.kirkanos.ourspots.data.ourSpotsViewModelFactory
import com.kirkanos.ourspots.ui.components.LoadingState
import com.kirkanos.ourspots.ui.icons.OurSpotsIcons
import com.kirkanos.ourspots.ui.icons.OurSpotsLogo
import com.kirkanos.ourspots.ui.screens.login.LoginScreen
import com.kirkanos.ourspots.ui.screens.login.LoginViewModel
import com.kirkanos.ourspots.ui.screens.map.MapScreen
import com.kirkanos.ourspots.ui.screens.map.MapViewModel
import com.kirkanos.ourspots.ui.screens.spotdetail.SpotDetailScreen
import com.kirkanos.ourspots.ui.screens.spotdetail.SpotDetailViewModel
import com.kirkanos.ourspots.ui.screens.spots.SpotsListScreen
import com.kirkanos.ourspots.ui.screens.spots.SpotsListViewModel
import com.kirkanos.ourspots.ui.screens.entdecken.EntdeckenListScreen
import com.kirkanos.ourspots.ui.screens.entdecken.EntdeckenListViewModel
import com.kirkanos.ourspots.ui.screens.entdecken.EntdeckenTripScreen
import com.kirkanos.ourspots.ui.screens.entdecken.EntdeckenTripViewModel
import com.kirkanos.ourspots.ui.screens.trips.TripDetailScreen
import com.kirkanos.ourspots.ui.screens.trips.TripDetailViewModel
import com.kirkanos.ourspots.ui.screens.trips.TripsListScreen
import com.kirkanos.ourspots.ui.screens.trips.TripsListViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

private sealed class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    data object Karte : Tab("karte", "Karte", OurSpotsIcons.Map)
    data object Plaetze : Tab("plaetze", "Plätze", OurSpotsIcons.List)
    data object Reisen : Tab("reisen", "Reisen", OurSpotsIcons.Route)
    data object Entdecken : Tab("entdecken", "Entdecken", OurSpotsIcons.Compass)
    data object Erfassen : Tab("erfassen", "Erfassen", OurSpotsIcons.Plus)
}

private val tabs = listOf(Tab.Karte, Tab.Plaetze, Tab.Reisen, Tab.Entdecken, Tab.Erfassen)
private const val SPOT_DETAIL_ROUTE = "stellplatz/{spotId}"
private const val TRIP_DETAIL_ROUTE = "reise/{tripId}"
private const val ENTDECKEN_DETAIL_ROUTE = "entdecken/{tripId}"

/** Zeigt an, ob die konfigurierte API ueberhaupt im lokalen Netz liegt (Debug-Build
 *  gegen 10.0.2.2/localhost) – nur dann verlangt Android ab API 37 die eigene
 *  Laufzeit-Berechtigung android.permission.ACCESS_LOCAL_NETWORK. Gegen die echte
 *  HTTPS-Domain im Release-Build ist das kein lokales Netz und die Abfrage entfaellt. */
private val apiTargetsLocalNetwork: Boolean by lazy {
    val host = Uri.parse(BuildConfig.API_BASE_URL).host
    host == "10.0.2.2" || host == "localhost" || host == "127.0.0.1"
}

@Composable
private fun LocalNetworkPermissionGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val permissionName = "android.permission.ACCESS_LOCAL_NETWORK"
    val needsPermission = Build.VERSION.SDK_INT >= 37 && apiTargetsLocalNetwork

    var granted by remember {
        mutableStateOf(
            !needsPermission ||
                ContextCompat.checkSelfPermission(context, permissionName) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted -> granted = isGranted }

    if (granted) {
        content()
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        OurSpotsLogo(modifier = Modifier.height(48.dp))
        Spacer(Modifier.height(16.dp))
        Text("Zugriff aufs lokale Netz", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Dieser Debug-Build spricht mit der Entwicklungs-API auf deinem Rechner " +
                "im selben WLAN – Android verlangt dafür seit Kurzem eine eigene Erlaubnis.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { launcher.launch(permissionName) }) {
            Text("Erlauben")
        }
    }
}

@Composable
fun OurSpotsApp() {
    LocalNetworkPermissionGate {
        OurSpotsAppContent()
    }
}

@Composable
private fun OurSpotsAppContent() {
    val context = LocalContext.current
    val container = (context.applicationContext as OurSpotsApplication).container
    val authRepository = container.authRepository
    val session by authRepository.session.collectAsState()

    LaunchedEffect(Unit) { authRepository.restoreSession() }

    when (val state = session) {
        is SessionState.Checking -> LoadingState(modifier = Modifier.fillMaxSize())
        is SessionState.LoggedOut -> {
            val viewModelFactory = ourSpotsViewModelFactory(container)
            val loginViewModel: LoginViewModel = viewModel(factory = viewModelFactory)
            LoginScreen(
                viewModel = loginViewModel,
                cookieJar = container.apiClient.cookieJar,
                modifier = Modifier.fillMaxSize(),
            )
        }
        is SessionState.LoggedIn -> MainScaffold(container = container, authRepository = authRepository)
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(container: com.kirkanos.ourspots.data.AppContainer, authRepository: AuthRepository) {
    val navController = rememberNavController()
    val viewModelFactory = ourSpotsViewModelFactory(container)

    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OurSpotsLogo(modifier = Modifier.height(24.dp))
                        Text("OurSpots")
                    }
                },
                actions = {
                    androidx.compose.material3.IconButton(onClick = { navController.navigate("einstellungen") }) {
                        Icon(OurSpotsIcons.Settings, contentDescription = "Einstellungen")
                    }
                },
            )
        },
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = backStackEntry?.destination
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Karte.route,
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            composable(Tab.Karte.route) {
                val viewModel: MapViewModel = viewModel(factory = viewModelFactory)
                MapScreen(
                    viewModel = viewModel,
                    onSpotSelected = { id -> navController.navigate("stellplatz/$id") },
                    onCapture = { navController.navigate(Tab.Erfassen.route) },
                    outboxRepository = container.outboxRepository,
                )
            }
            composable(Tab.Plaetze.route) {
                val viewModel: SpotsListViewModel = viewModel(factory = viewModelFactory)
                SpotsListScreen(
                    viewModel = viewModel,
                    onOpenSpot = { id -> navController.navigate("stellplatz/$id") },
                    onCreateNew = {
                        navController.navigate(Tab.Erfassen.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(Tab.Reisen.route) {
                val tripsViewModel: TripsListViewModel = viewModel(factory = viewModelFactory)
                TripsListScreen(
                    viewModel = tripsViewModel,
                    onOpenTrip = { id -> navController.navigate("reise/$id") },
                )
            }
            composable(Tab.Entdecken.route) {
                val entdeckenViewModel: EntdeckenListViewModel = viewModel(factory = viewModelFactory)
                EntdeckenListScreen(
                    viewModel = entdeckenViewModel,
                    onOpenTrip = { id -> navController.navigate("entdecken/$id") },
                )
            }
            composable(Tab.Erfassen.route) {
                val spotFormViewModel: com.kirkanos.ourspots.ui.screens.spotform.SpotFormViewModel = viewModel(factory = viewModelFactory)
                com.kirkanos.ourspots.ui.screens.spotform.SpotFormScreen(
                    viewModel = spotFormViewModel,
                    onSaved = { spotId, _ -> navController.navigate("stellplatz/$spotId") { popUpTo(Tab.Karte.route) } },
                )
            }
            composable(SPOT_DETAIL_ROUTE) { backStackEntry ->
                val spotId = backStackEntry.arguments?.getString("spotId") ?: return@composable
                val viewModel: SpotDetailViewModel = viewModel(factory = viewModelFactory)
                SpotDetailScreen(
                    spotId = spotId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(TRIP_DETAIL_ROUTE) { backStackEntry ->
                val tripId = backStackEntry.arguments?.getString("tripId") ?: return@composable
                val tripDetailViewModel: TripDetailViewModel = viewModel(factory = viewModelFactory)
                TripDetailScreen(
                    tripId = tripId,
                    container = container,
                    viewModel = tripDetailViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenSpot = { id -> navController.navigate("stellplatz/$id") },
                )
            }
            composable(ENTDECKEN_DETAIL_ROUTE) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("tripId") ?: return@composable
                val entdeckenTripViewModel: EntdeckenTripViewModel = viewModel(factory = viewModelFactory)
                EntdeckenTripScreen(
                    tripId = id,
                    viewModel = entdeckenTripViewModel,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("einstellungen") {
                val settingsViewModel: com.kirkanos.ourspots.ui.screens.settings.SettingsViewModel =
                    viewModel(factory = viewModelFactory)
                com.kirkanos.ourspots.ui.screens.settings.SettingsScreen(
                    viewModel = settingsViewModel,
                    geocodeRepository = container.geocodeRepository,
                    outboxRepository = container.outboxRepository,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
