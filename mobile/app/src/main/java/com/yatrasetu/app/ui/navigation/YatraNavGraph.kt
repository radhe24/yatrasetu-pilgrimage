package com.yatrasetu.app.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yatrasetu.app.data.repository.UserSession
import com.yatrasetu.app.di.AppContainer
import com.yatrasetu.app.domain.model.AppLanguage
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.components.FloatingPillBottomBar
import com.yatrasetu.app.ui.components.TopLevelTab
import com.yatrasetu.app.ui.explore.ExploreScreen
import com.yatrasetu.app.ui.explore.ExploreViewModel
import com.yatrasetu.app.ui.explore.TempleDetailScreen
import com.yatrasetu.app.ui.planner.AiPlannerViewModel
import com.yatrasetu.app.ui.planner.AiYatraWizardScreen
import com.yatrasetu.app.ui.planner.SmartItineraryScreen
import com.yatrasetu.app.ui.profile.ProfileSheet
import com.yatrasetu.app.ui.profile.ProfileViewModel
import com.yatrasetu.app.ui.services.BusBookingScreen
import com.yatrasetu.app.ui.services.CabBookingScreen
import com.yatrasetu.app.ui.services.DarshanBookingScreen
import com.yatrasetu.app.ui.services.FlightBookingScreen
import com.yatrasetu.app.ui.services.ServicesHubScreen
import com.yatrasetu.app.ui.services.ServicesViewModel
import com.yatrasetu.app.ui.services.StayBookingScreen
import com.yatrasetu.app.ui.services.TrainBookingScreen
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.trips.MyTripsScreen
import com.yatrasetu.app.ui.trips.MyTripsViewModel

object YatraRoutes {
    const val EXPLORE = "explore"
    const val SERVICES = "services"
    const val AI_YATRA = "ai_yatra"
    const val MY_TRIPS = "my_trips"
    const val TEMPLE_DETAIL = "temple_detail/{templeId}"
    const val SERVICE_BOOKING = "service_booking/{serviceCode}?templeId={templeId}"
    const val PROFILE = "profile"

    fun templeDetail(templeId: String) = "temple_detail/$templeId"
    fun serviceBooking(serviceType: ServiceType, templeId: String = "") =
        "service_booking/${serviceType.code}?templeId=$templeId"
}

@Composable
fun YatraMainShell(
    appContainer: AppContainer,
    userSession: UserSession,
    language: AppLanguage,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val exploreViewModel: ExploreViewModel = viewModel(
        factory = ExploreViewModel.Factory(
            catalogRepository = appContainer.catalogRepository,
            firestoreSeeder = appContainer.firestoreSeeder
        )
    )
    val exploreState by exploreViewModel.uiState.collectAsStateWithLifecycle()

    val servicesViewModel: ServicesViewModel = viewModel(
        key = "services_${userSession.uid}",
        factory = ServicesViewModel.Factory(
            uid = userSession.uid,
            userName = userSession.name,
            catalogRepository = appContainer.catalogRepository,
            bookingRepository = appContainer.bookingRepository
        )
    )
    val servicesState by servicesViewModel.uiState.collectAsStateWithLifecycle()

    val aiPlannerViewModel: AiPlannerViewModel = viewModel(
        key = "planner_${userSession.uid}",
        factory = AiPlannerViewModel.Factory(
            uid = userSession.uid,
            userName = userSession.name,
            catalogRepository = appContainer.catalogRepository,
            aiPlannerRepository = appContainer.aiPlannerRepository
        )
    )
    val plannerState by aiPlannerViewModel.uiState.collectAsStateWithLifecycle()

    val myTripsViewModel: MyTripsViewModel = viewModel(
        key = "trips_${userSession.uid}",
        factory = MyTripsViewModel.Factory(
            uid = userSession.uid,
            bookingRepository = appContainer.bookingRepository
        )
    )
    val myTripsState by myTripsViewModel.uiState.collectAsStateWithLifecycle()

    val profileViewModel: ProfileViewModel = viewModel(
        key = "profile_${userSession.uid}",
        factory = ProfileViewModel.Factory(
            uid = userSession.uid,
            authRepository = appContainer.authRepository,
            catalogRepository = appContainer.catalogRepository,
            firestoreSeeder = appContainer.firestoreSeeder,
            preferencesManager = appContainer.preferencesManager
        )
    )
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val showBottomBar = currentRoute in TopLevelTab.entries.map { it.route }

    val navigateToTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = WarmSandstoneIvory,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                FloatingPillBottomBar(
                    currentRoute = currentRoute,
                    onTabSelected = { tab -> navigateToTopLevel(tab.route) }
                )
            }
        }
    ) { innerPadding ->
        val topInset = innerPadding.calculateTopPadding()
        NavHost(
            navController = navController,
            startDestination = YatraRoutes.EXPLORE,
            modifier = Modifier.padding(top = topInset)
        ) {
            composable(YatraRoutes.EXPLORE) {
                ExploreScreen(
                    uiState = exploreState,
                    userName = userSession.name,
                    language = language,
                    onSearchQueryChange = exploreViewModel::onSearchQueryChange,
                    onSelectFilter = exploreViewModel::onSelectFilter,
                    onInitializeCatalog = exploreViewModel::initializeCatalog,
                    onOpenProfile = { navController.navigate(YatraRoutes.PROFILE) },
                    onOpenAiPlanner = { presetIds ->
                        if (presetIds.isNotEmpty()) {
                            aiPlannerViewModel.preselectTemples(presetIds)
                        }
                        navigateToTopLevel(YatraRoutes.AI_YATRA)
                    },
                    onOpenService = { serviceType ->
                        navController.navigate(YatraRoutes.serviceBooking(serviceType))
                    },
                    onOpenTempleDetail = { templeId ->
                        navController.navigate(YatraRoutes.templeDetail(templeId))
                    }
                )
            }

            composable(
                route = YatraRoutes.TEMPLE_DETAIL,
                arguments = listOf(navArgument("templeId") { type = NavType.StringType })
            ) { entry ->
                val templeId = entry.arguments?.getString("templeId").orEmpty()
                val temple = exploreState.temples.firstOrNull { it.id == templeId }
                val crowd = exploreState.liveCrowdMap[templeId]
                val nearbyStays = exploreState.allStays.filter { it.templeId == templeId }
                TempleDetailScreen(
                    temple = temple,
                    liveCrowd = crowd,
                    nearbyStays = nearbyStays,
                    onBack = { navController.popBackStack() },
                    onBookDarshan = { tid ->
                        navController.navigate(YatraRoutes.serviceBooking(ServiceType.DARSHAN, tid))
                    },
                    onAddToAiYatra = { tid ->
                        aiPlannerViewModel.addTempleOrPreselect(tid)
                        navigateToTopLevel(YatraRoutes.AI_YATRA)
                    },
                    onBookStay = { tid ->
                        navController.navigate(YatraRoutes.serviceBooking(ServiceType.STAY, tid))
                    }
                )
            }

            composable(YatraRoutes.SERVICES) {
                ServicesHubScreen(
                    uiState = servicesState,
                    onSelectService = { serviceType ->
                        navController.navigate(YatraRoutes.serviceBooking(serviceType))
                    }
                )
            }

            composable(
                route = YatraRoutes.SERVICE_BOOKING,
                arguments = listOf(
                    navArgument("serviceCode") { type = NavType.StringType },
                    navArgument("templeId") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { entry ->
                val serviceCode = entry.arguments?.getString("serviceCode") ?: "DARSHAN"
                val templeId = entry.arguments?.getString("templeId").orEmpty()
                val service = ServiceType.fromCode(serviceCode)

                val navigateToTrips: () -> Unit = {
                    navigateToTopLevel(YatraRoutes.MY_TRIPS)
                }

                when (service) {
                    ServiceType.DARSHAN -> DarshanBookingScreen(
                        uiState = servicesState,
                        initialTempleId = templeId,
                        onBack = { navController.popBackStack() },
                        onSubmitBooking = servicesViewModel::submitBooking,
                        onDismissConfirmation = servicesViewModel::clearConfirmedBooking,
                        onGoToTrips = navigateToTrips
                    )
                    ServiceType.TRAIN -> TrainBookingScreen(
                        uiState = servicesState,
                        onBack = { navController.popBackStack() },
                        onSubmitBooking = servicesViewModel::submitBooking,
                        onDismissConfirmation = servicesViewModel::clearConfirmedBooking,
                        onGoToTrips = navigateToTrips
                    )
                    ServiceType.STAY -> StayBookingScreen(
                        uiState = servicesState,
                        initialTempleId = templeId,
                        onBack = { navController.popBackStack() },
                        onSubmitBooking = servicesViewModel::submitBooking,
                        onDismissConfirmation = servicesViewModel::clearConfirmedBooking,
                        onGoToTrips = navigateToTrips
                    )
                    ServiceType.CAB -> CabBookingScreen(
                        uiState = servicesState,
                        onBack = { navController.popBackStack() },
                        onSubmitBooking = servicesViewModel::submitBooking,
                        onDismissConfirmation = servicesViewModel::clearConfirmedBooking,
                        onGoToTrips = navigateToTrips
                    )
                    ServiceType.BUS -> BusBookingScreen(
                        uiState = servicesState,
                        onBack = { navController.popBackStack() },
                        onSubmitBooking = servicesViewModel::submitBooking,
                        onDismissConfirmation = servicesViewModel::clearConfirmedBooking,
                        onGoToTrips = navigateToTrips
                    )
                    ServiceType.FLIGHT -> FlightBookingScreen(
                        uiState = servicesState,
                        onBack = { navController.popBackStack() },
                        onSubmitBooking = servicesViewModel::submitBooking,
                        onDismissConfirmation = servicesViewModel::clearConfirmedBooking,
                        onGoToTrips = navigateToTrips
                    )
                }
            }

            composable(YatraRoutes.AI_YATRA) {
                val activePlan = plannerState.planResponse
                if (activePlan == null) {
                    AiYatraWizardScreen(
                        uiState = plannerState,
                        onOriginCitySelected = aiPlannerViewModel::setOriginCity,
                        onToggleTemple = aiPlannerViewModel::toggleTemple,
                        onMoveSelectedTemple = aiPlannerViewModel::moveSelectedTemple,
                        onPreferredModeChange = aiPlannerViewModel::setPreferredMode,
                        onTravelPaceChange = aiPlannerViewModel::setTravelPace,
                        onAdultsChange = aiPlannerViewModel::setAdults,
                        onHasSeniorsChange = aiPlannerViewModel::setHasSeniors,
                        onBudgetChange = aiPlannerViewModel::setMaxBudgetInr,
                        onGeneratePlan = aiPlannerViewModel::generatePlan,
                        onBuildManualPlan = aiPlannerViewModel::buildManualDraftPlan
                    )
                } else {
                    SmartItineraryScreen(
                        plan = activePlan,
                        uiState = plannerState,
                        onEditInputs = aiPlannerViewModel::backToWizard,
                        onResetToOriginal = aiPlannerViewModel::resetPlanToOriginal,
                        onMoveLegWithinDay = aiPlannerViewModel::moveLegWithinDay,
                        onMoveLegToDay = aiPlannerViewModel::moveLegToDay,
                        onMoveDay = aiPlannerViewModel::moveDay,
                        onUpdateLeg = aiPlannerViewModel::updateLeg,
                        onAddLegToDay = aiPlannerViewModel::addLegToDay,
                        onRemoveLeg = aiPlannerViewModel::removeLeg,
                        onAddDay = { aiPlannerViewModel.addDay() },
                        onUpdateTripDates = aiPlannerViewModel::updateTripDates,
                        onUpdateDayTitle = aiPlannerViewModel::updateDayTitle,
                        onBookSingleLeg = aiPlannerViewModel::bookSingleLeg,
                        onDismissBookedLegDialog = aiPlannerViewModel::dismissBookedLegDialog,
                        onSaveCompleteYatra = aiPlannerViewModel::saveCompleteYatra,
                        onViewMyTrips = { navigateToTopLevel(YatraRoutes.MY_TRIPS) }
                    )
                }
            }

            composable(YatraRoutes.MY_TRIPS) {
                MyTripsScreen(
                    uiState = myTripsState,
                    onSelectFilter = myTripsViewModel::selectFilter,
                    onOpenPassDialog = myTripsViewModel::openPassDialog,
                    onDismissPassDialog = myTripsViewModel::dismissPassDialog,
                    onCancelBooking = myTripsViewModel::cancelBooking,
                    onOpenServices = { navigateToTopLevel(YatraRoutes.SERVICES) },
                    onOpenAiPlanner = { navigateToTopLevel(YatraRoutes.AI_YATRA) }
                )
            }

            composable(YatraRoutes.PROFILE) {
                ProfileSheet(
                    userSession = userSession,
                    uiState = profileState,
                    onBack = { navController.popBackStack() },
                    onAddCoTraveler = profileViewModel::addCoTraveler,
                    onRemoveCoTraveler = profileViewModel::removeCoTraveler,
                    onSaveLambdaUrl = profileViewModel::saveLambdaEndpointUrl,
                    onResetLambdaUrl = profileViewModel::resetLambdaEndpointUrl,
                    onSeedFirestore = profileViewModel::seedOrResetFirestore,
                    onSimulateCrowd = profileViewModel::simulateCrowd,
                    onSignOut = onSignOut
                )
            }
        }
    }
}
