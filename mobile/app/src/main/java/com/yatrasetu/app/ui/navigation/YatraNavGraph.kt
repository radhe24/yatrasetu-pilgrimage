package com.yatrasetu.app.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import com.yatrasetu.app.domain.model.BookingCartItem
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.checkout.CheckoutCartScreen
import com.yatrasetu.app.ui.checkout.CheckoutViewModel
import com.yatrasetu.app.ui.community.CommunityScreen
import com.yatrasetu.app.ui.community.CommunityViewModel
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
import com.yatrasetu.app.ui.trips.BookingStatusFilter
import com.yatrasetu.app.ui.trips.CancelBookingScreen
import com.yatrasetu.app.ui.trips.MyTripsScreen
import com.yatrasetu.app.ui.trips.MyTripsViewModel

object YatraRoutes {
    const val EXPLORE = "explore"
    const val SERVICES = "services"
    const val AI_YATRA = "ai_yatra"
    const val MY_TRIPS = "my_trips"
    const val COMMUNITY = "community"
    const val TEMPLE_DETAIL = "temple_detail/{templeId}"
    const val SERVICE_BOOKING = "service_booking/{serviceCode}?templeId={templeId}"
    const val CHECKOUT_CART = "checkout_cart"
    const val CANCEL_BOOKING = "cancel_booking/{bookingId}"
    const val PROFILE = "profile"

    fun templeDetail(templeId: String) = "temple_detail/$templeId"
    fun serviceBooking(serviceType: ServiceType, templeId: String = "") =
        "service_booking/${serviceType.code}?templeId=$templeId"
    fun cancelBooking(bookingId: String) = "cancel_booking/$bookingId"
}

@Composable
fun YatraMainShell(
    appContainer: AppContainer,
    userSession: UserSession,
    language: AppLanguage,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val exploreViewModel: ExploreViewModel = viewModel(
        key = "explore_${userSession.uid}",
        factory = ExploreViewModel.Factory(
            uid = userSession.uid,
            userName = userSession.name,
            catalogRepository = appContainer.catalogRepository,
            bookingRepository = appContainer.bookingRepository,
            firestoreSeeder = appContainer.firestoreSeeder,
            preferencesManager = appContainer.preferencesManager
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
            bookingRepository = appContainer.bookingRepository,
            catalogRepository = appContainer.catalogRepository
        )
    )
    val myTripsState by myTripsViewModel.uiState.collectAsStateWithLifecycle()

    val communityViewModel: CommunityViewModel = viewModel(
        key = "community_${userSession.uid}",
        factory = CommunityViewModel.Factory(
            uid = userSession.uid,
            userName = userSession.name,
            communityRepository = appContainer.communityRepository,
            catalogRepository = appContainer.catalogRepository
        )
    )
    val communityState by communityViewModel.uiState.collectAsStateWithLifecycle()

    val profileViewModel: ProfileViewModel = viewModel(
        key = "profile_${userSession.uid}",
        factory = ProfileViewModel.Factory(
            uid = userSession.uid,
            authRepository = appContainer.authRepository,
            catalogRepository = appContainer.catalogRepository,
            bookingRepository = appContainer.bookingRepository,
            communityRepository = appContainer.communityRepository,
            firestoreSeeder = appContainer.firestoreSeeder,
            preferencesManager = appContainer.preferencesManager
        )
    )
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val checkoutViewModel: CheckoutViewModel = viewModel(
        key = "checkout_${userSession.uid}",
        factory = CheckoutViewModel.Factory(
            uid = userSession.uid,
            userSession = userSession,
            cartRepository = appContainer.cartRepository,
            bookingRepository = appContainer.bookingRepository
        )
    )
    val checkoutState by checkoutViewModel.uiState.collectAsStateWithLifecycle()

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

    val openCartCheckout: () -> Unit = {
        checkoutViewModel.openCartCheckout()
        navController.navigate(YatraRoutes.CHECKOUT_CART)
    }

    val toCartItem: (
        templeId: String,
        serviceType: ServiceType,
        title: String,
        subtitle: String,
        travelDate: String,
        slotTime: String,
        devoteeCount: Int,
        hasSeniors: Boolean,
        amountInr: Int
    ) -> BookingCartItem = { tid, svc, title, sub, dt, slot, pax, sen, amt ->
        val safePax = pax.coerceAtLeast(1)
        BookingCartItem(
            uid = userSession.uid,
            templeId = tid,
            serviceType = svc.code,
            title = title,
            subtitle = sub,
            travelDate = dt,
            slotTime = slot,
            quantity = safePax,
            hasSeniors = sen,
            unitPriceInr = (amt / safePax).coerceAtLeast(0),
            totalPriceInr = amt.coerceAtLeast(0)
        )
    }

    val startServiceCheckout: (
        String, ServiceType, String, String, String, String, Int, Boolean, Int
    ) -> Unit = { tid, svc, title, sub, dt, slot, pax, sen, amt ->
        val item = toCartItem(tid, svc, title, sub, dt, slot, pax, sen, amt)
        checkoutViewModel.startDirectBookingFlow(item) {
            navController.navigate(YatraRoutes.CHECKOUT_CART)
        }
    }

    val addServiceToCart: (
        String, ServiceType, String, String, String, String, Int, Boolean, Int
    ) -> Unit = { tid, svc, title, sub, dt, slot, pax, sen, amt ->
        val wasEditing = checkoutViewModel.hasPendingEditCartItem()
        val item = toCartItem(tid, svc, title, sub, dt, slot, pax, sen, amt)
        checkoutViewModel.addItemToCart(item) {
            Toast.makeText(
                context,
                if (wasEditing) "Updated ${svc.label} in Cart" else "Added ${svc.label} to Booking Cart",
                Toast.LENGTH_SHORT
            ).show()
            if (wasEditing) {
                navController.popBackStack()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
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
        NavHost(
            navController = navController,
            startDestination = YatraRoutes.EXPLORE,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(YatraRoutes.EXPLORE) {
                ExploreScreen(
                    uiState = exploreState,
                    userName = userSession.name,
                    language = language,
                    onSearchQueryChange = exploreViewModel::onSearchQueryChange,
                    onSelectFilter = exploreViewModel::onSelectFilter,
                    onInitializeCatalog = exploreViewModel::initializeCatalog,
                    onOpenAiPlanner = { presetIds ->
                        if (presetIds.isNotEmpty()) {
                            aiPlannerViewModel.preselectTemples(presetIds)
                        }
                        navigateToTopLevel(YatraRoutes.AI_YATRA)
                    },
                    onOpenService = { serviceType ->
                        navController.navigate(YatraRoutes.serviceBooking(serviceType))
                    },
                    onOpenServiceWithTemple = { serviceType, tid ->
                        navController.navigate(YatraRoutes.serviceBooking(serviceType, tid))
                    },
                    onOpenAllServicesHub = {
                        navController.navigate(YatraRoutes.SERVICES)
                    },
                    onOpenMyBookings = {
                        navigateToTopLevel(YatraRoutes.MY_TRIPS)
                    },
                    onOpenTempleDetail = { templeId ->
                        navController.navigate(YatraRoutes.templeDetail(templeId))
                    },
                    onBookGuide = { guide, date ->
                        val item = toCartItem(
                            guide.templeId,
                            ServiceType.DARSHAN,
                            "Guide · ${guide.name}",
                            "${guide.city} · ${guide.languages.joinToString(", ")} · ${guide.specialty}",
                            date.ifBlank { "Tomorrow" },
                            "08:00 AM – 12:00 PM",
                            1,
                            false,
                            guide.feeInr
                        )
                        checkoutViewModel.startDirectBookingFlow(item) {
                            navController.navigate(YatraRoutes.CHECKOUT_CART)
                        }
                    },
                    onAdvanceTicketStage = exploreViewModel::advanceTicketStage,
                    onCancelTicket = { bookingId ->
                        exploreViewModel.dismissTicketDialog()
                        navController.navigate(YatraRoutes.cancelBooking(bookingId))
                    },
                    onOpenTicketDialog = exploreViewModel::openTicketDialog,
                    onDismissTicketDialog = exploreViewModel::dismissTicketDialog,
                    cartCount = checkoutState.cartCount,
                    onOpenCart = openCartCheckout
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
                    cartCount = checkoutState.cartCount,
                    onBack = { navController.popBackStack() },
                    onOpenCart = openCartCheckout,
                    onSelectService = { serviceType ->
                        navController.navigate(YatraRoutes.serviceBooking(serviceType))
                    },
                    onOpenTripPlanner = {
                        navigateToTopLevel(YatraRoutes.AI_YATRA)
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

                when (service) {
                    ServiceType.DARSHAN -> DarshanBookingScreen(
                        uiState = servicesState,
                        initialTempleId = templeId,
                        cartCount = checkoutState.cartCount,
                        onOpenCart = openCartCheckout,
                        onTempleSelected = servicesViewModel::selectDarshanTemple,
                        onSeedStarterSlotsIfEmpty = servicesViewModel::seedStarterSlotsIfEmpty,
                        onBack = {
                            checkoutViewModel.clearPendingEditCartItem()
                            navController.popBackStack()
                        },
                        onSubmitDarshanWithSlot = { tid, title, sub, dt, slotId, slotLabel, slotTiming, pax, sen, amt ->
                            val item = toCartItem(tid, ServiceType.DARSHAN, title, sub, dt, slotTiming, pax, sen, amt)
                                .copy(
                                    serviceDetails = mapOf(
                                        "slotId" to slotId,
                                        "slotLabel" to slotLabel,
                                        "Queue" to if (sen) "Senior Priority Queue" else "Special Entry"
                                    )
                                )
                            checkoutViewModel.startDirectBookingFlow(item) {
                                navController.navigate(YatraRoutes.CHECKOUT_CART)
                            }
                        },
                        onAddDarshanToCartWithSlot = { tid, title, sub, dt, slotId, slotLabel, slotTiming, pax, sen, amt ->
                            val wasEditing = checkoutViewModel.hasPendingEditCartItem()
                            val item = toCartItem(tid, ServiceType.DARSHAN, title, sub, dt, slotTiming, pax, sen, amt)
                                .copy(
                                    serviceDetails = mapOf(
                                        "slotId" to slotId,
                                        "slotLabel" to slotLabel,
                                        "Queue" to if (sen) "Senior Priority Queue" else "Special Entry"
                                    )
                                )
                            checkoutViewModel.addItemToCart(item) {
                                Toast.makeText(
                                    context,
                                    if (wasEditing) "Updated Darshan ($slotLabel) in Cart" else "Added Darshan ($slotLabel) to Cart",
                                    Toast.LENGTH_SHORT
                                ).show()
                                if (wasEditing) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    )
                    ServiceType.TRAIN -> TrainBookingScreen(
                        uiState = servicesState,
                        cartCount = checkoutState.cartCount,
                        onOpenCart = openCartCheckout,
                        onBack = {
                            checkoutViewModel.clearPendingEditCartItem()
                            navController.popBackStack()
                        },
                        onSubmitBooking = startServiceCheckout,
                        onAddToCart = addServiceToCart
                    )
                    ServiceType.STAY -> StayBookingScreen(
                        uiState = servicesState,
                        initialTempleId = templeId,
                        cartCount = checkoutState.cartCount,
                        onOpenCart = openCartCheckout,
                        onBack = {
                            checkoutViewModel.clearPendingEditCartItem()
                            navController.popBackStack()
                        },
                        onSubmitBooking = startServiceCheckout,
                        onAddToCart = addServiceToCart
                    )
                    ServiceType.CAB -> CabBookingScreen(
                        uiState = servicesState,
                        cartCount = checkoutState.cartCount,
                        onOpenCart = openCartCheckout,
                        onBack = {
                            checkoutViewModel.clearPendingEditCartItem()
                            navController.popBackStack()
                        },
                        onSubmitBooking = startServiceCheckout,
                        onAddToCart = addServiceToCart
                    )
                    ServiceType.BUS -> BusBookingScreen(
                        uiState = servicesState,
                        cartCount = checkoutState.cartCount,
                        onOpenCart = openCartCheckout,
                        onBack = {
                            checkoutViewModel.clearPendingEditCartItem()
                            navController.popBackStack()
                        },
                        onSubmitBooking = startServiceCheckout,
                        onAddToCart = addServiceToCart
                    )
                    ServiceType.FLIGHT -> FlightBookingScreen(
                        uiState = servicesState,
                        cartCount = checkoutState.cartCount,
                        onOpenCart = openCartCheckout,
                        onBack = {
                            checkoutViewModel.clearPendingEditCartItem()
                            navController.popBackStack()
                        },
                        onSubmitBooking = startServiceCheckout,
                        onAddToCart = addServiceToCart
                    )
                }
            }

            composable(YatraRoutes.CHECKOUT_CART) {
                CheckoutCartScreen(
                    uiState = checkoutState,
                    onBack = { navController.popBackStack() },
                    onNavigateStep = checkoutViewModel::backToStep,
                    onRemoveCartItem = checkoutViewModel::removeCartItem,
                    onEditCartItem = { item ->
                        checkoutViewModel.beginEditCartItem(item.itemId)
                        navController.navigate(
                            YatraRoutes.serviceBooking(
                                ServiceType.fromCode(item.serviceType),
                                item.templeId
                            )
                        )
                    },
                    onClearCart = checkoutViewModel::clearCart,
                    onProceedToDetails = checkoutViewModel::proceedToDetailsStep,
                    onUpdatePhone = checkoutViewModel::updateContactPhone,
                    onUpdateEmail = checkoutViewModel::updateContactEmail,
                    onUpdateTraveler = checkoutViewModel::updateTraveler,
                    onAddTraveler = checkoutViewModel::addTraveler,
                    onRemoveTraveler = checkoutViewModel::removeTraveler,
                    onUpdateServiceMeta = checkoutViewModel::updateServiceMetadata,
                    onSelectUpiApp = checkoutViewModel::selectUpiApp,
                    onUpdateVpaSuffix = checkoutViewModel::updateVpaSuffix,
                    onStartPaymentTimer = checkoutViewModel::createCheckoutSessionAndStartTimer,
                    onUpiAppRedirected = checkoutViewModel::onUpiAppRedirected,
                    onUpiResultReceived = checkoutViewModel::handleUpiPaymentResult,
                    onPaymentLaunchBlocked = checkoutViewModel::reportPaymentLaunchBlocked,
                    onRestartExpiredTimer = checkoutViewModel::restartExpiredSession,
                    onOpenPassDialog = {},
                    onGoToBookings = {
                        navController.popBackStack(YatraRoutes.EXPLORE, inclusive = false)
                        navigateToTopLevel(YatraRoutes.MY_TRIPS)
                    },
                    onBrowseServices = {
                        navController.navigate(YatraRoutes.SERVICES)
                    }
                )
            }

            composable(YatraRoutes.AI_YATRA) {
                val activePlan = plannerState.planResponse
                if (activePlan == null) {
                    AiYatraWizardScreen(
                        uiState = plannerState,
                        onOriginCitySelected = aiPlannerViewModel::setOriginCity,
                        onStartDateChange = aiPlannerViewModel::setStartDate,
                        onToggleTemple = aiPlannerViewModel::toggleTemple,
                        onMoveSelectedTemple = aiPlannerViewModel::moveSelectedTemple,
                        onAddCustomPlace = aiPlannerViewModel::addCustomPlace,
                        onRemoveCustomPlace = aiPlannerViewModel::removeCustomPlace,
                        onTotalDaysChange = aiPlannerViewModel::setTotalDays,
                        onTemplesPerDayChange = aiPlannerViewModel::setTemplesPerDay,
                        onTotalMembersChange = aiPlannerViewModel::setTotalMembers,
                        onAdjustMaleCount = aiPlannerViewModel::adjustMaleCount,
                        onAdjustFemaleCount = aiPlannerViewModel::adjustFemaleCount,
                        onUpdateMemberAge = aiPlannerViewModel::updateMemberAge,
                        onUpdateMemberGender = aiPlannerViewModel::updateMemberGender,
                        onPreferredModeChange = aiPlannerViewModel::setPreferredMode,
                        onTravelPaceChange = aiPlannerViewModel::setTravelPace,
                        onAccommodationTypeChange = aiPlannerViewModel::setAccommodationType,
                        onWheelchairChange = aiPlannerViewModel::setWheelchairOrPalki,
                        onPureVegChange = aiPlannerViewModel::setPureVegMealsOnly,
                        onIncludeGuideChange = aiPlannerViewModel::setIncludeLocalGuide,
                        onSpecialNotesChange = aiPlannerViewModel::setSpecialNotes,
                        onBudgetChange = aiPlannerViewModel::setMaxBudgetInr,
                        onGeneratePlan = aiPlannerViewModel::generatePlan,
                        onBuildManualPlan = aiPlannerViewModel::buildManualDraftPlan
                    )
                } else {
                    SmartItineraryScreen(
                        plan = activePlan,
                        uiState = plannerState,
                        cartCount = checkoutState.cartCount,
                        onOpenCart = openCartCheckout,
                        onEditInputs = aiPlannerViewModel::backToWizard,
                        onResetToOriginal = aiPlannerViewModel::resetPlanToOriginal,
                        onOptimizeWithAi = aiPlannerViewModel::generatePlan,
                        onRerouteWithAws = { aiPlannerViewModel.rerouteWithAwsNow("User requested route recalculation") },
                        onMoveLegWithinDay = aiPlannerViewModel::moveLegWithinDay,
                        onMoveLegToDay = aiPlannerViewModel::moveLegToDay,
                        onUpdateLeg = aiPlannerViewModel::updateLeg,
                        onAddLegToDay = aiPlannerViewModel::addLegToDay,
                        onRemoveLeg = aiPlannerViewModel::removeLeg,
                        onAddDay = { aiPlannerViewModel.addDay() },
                        onUpdateTripDates = aiPlannerViewModel::updateTripDates,
                        onUpdateDayTitle = aiPlannerViewModel::updateDayTitle,
                        onBookSingleLeg = { _, travelDate, leg ->
                            val legSvc = ServiceType.fromCode(leg.legType)
                            val item = toCartItem(
                                leg.inventoryDocId.orEmpty(),
                                legSvc,
                                leg.title,
                                leg.subtitle,
                                travelDate.ifBlank { activePlan.recommendedDates },
                                leg.durationMins?.let { "${it}m leg" } ?: "Scheduled",
                                plannerState.input.adults,
                                plannerState.input.hasSeniors,
                                leg.costInr
                            )
                            checkoutViewModel.startDirectBookingFlow(item) {
                                navController.navigate(YatraRoutes.CHECKOUT_CART)
                            }
                        },
                        onAddTripToCartAndCheckout = {
                            val (tripKey, items) = aiPlannerViewModel.buildCartItemsForCurrentPlan()
                            if (items.isNotEmpty()) {
                                checkoutViewModel.addTripItemsToCartAndOpen(items, tripKey) {
                                    navController.navigate(YatraRoutes.CHECKOUT_CART)
                                }
                            }
                        },
                        onSaveCompleteYatra = aiPlannerViewModel::saveCompleteYatra,
                        onViewMyTrips = { navigateToTopLevel(YatraRoutes.MY_TRIPS) }
                    )
                }
            }

            composable(YatraRoutes.MY_TRIPS) {
                MyTripsScreen(
                    uiState = myTripsState,
                    cartCount = checkoutState.cartCount,
                    onSelectCategory = myTripsViewModel::selectCategory,
                    onSelectStatusFilter = myTripsViewModel::selectStatusFilter,
                    onOpenPassDialog = myTripsViewModel::openPassDialog,
                    onDismissPassDialog = myTripsViewModel::dismissPassDialog,
                    onAdvanceBookingStage = myTripsViewModel::advanceBookingStage,
                    onCancelBooking = { bookingId ->
                        myTripsViewModel.dismissPassDialog()
                        navController.navigate(YatraRoutes.cancelBooking(bookingId))
                    },
                    onPayPendingBooking = { pendingBooking ->
                        checkoutViewModel.resumePendingPayment(pendingBooking) {
                            navController.navigate(YatraRoutes.CHECKOUT_CART)
                        }
                    },
                    onOpenCart = openCartCheckout,
                    onOpenService = { serviceType ->
                        navController.navigate(YatraRoutes.serviceBooking(serviceType))
                    },
                    onOpenAllServices = {
                        navController.navigate(YatraRoutes.SERVICES)
                    },
                    onOpenTripPlanner = {
                        navigateToTopLevel(YatraRoutes.AI_YATRA)
                    }
                )
            }

            composable(
                route = YatraRoutes.CANCEL_BOOKING,
                arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
            ) { entry ->
                val bookingId = entry.arguments?.getString("bookingId").orEmpty()
                val targetBooking = myTripsState.bookings.firstOrNull { it.bookingId == bookingId }
                    ?: exploreState.activeTickets.firstOrNull { it.bookingId == bookingId }
                val imgUrl = targetBooking?.templeId?.let { tid -> myTripsState.templeImageById[tid] }
                CancelBookingScreen(
                    booking = targetBooking,
                    templeImageUrl = imgUrl,
                    onBack = { navController.popBackStack() },
                    onConfirmCancel = myTripsViewModel::confirmCancelWithRefund,
                    onDoneAfterCancel = {
                        myTripsViewModel.selectStatusFilter(BookingStatusFilter.CANCELED)
                        navController.popBackStack()
                    }
                )
            }

            composable(YatraRoutes.COMMUNITY) {
                val effectiveCommunityName = com.yatrasetu.app.domain.model.RolePermissions.anonymizeIdentity(
                    uid = userSession.uid,
                    realName = userSession.name,
                    incognitoEnabled = profileState.uiSettings.incognitoModeEnabled
                )
                CommunityScreen(
                    uiState = communityState,
                    currentUid = userSession.uid,
                    userName = effectiveCommunityName,
                    onSearchQueryChange = communityViewModel::onSearchQueryChange,
                    onSortChange = communityViewModel::onSortChange,
                    onCreatePost = communityViewModel::createPost,
                    onToggleLike = communityViewModel::toggleLike,
                    onAddComment = communityViewModel::addComment,
                    onSubmitHelpRequest = communityViewModel::submitHelpRequest,
                    onClearHelpStatus = communityViewModel::clearHelpStatusMessage
                )
            }

            composable(YatraRoutes.PROFILE) {
                ProfileSheet(
                    userSession = userSession,
                    uiState = profileState,
                    onSetDarkMode = profileViewModel::setDarkMode,
                    onSetNotifications = profileViewModel::setNotificationsEnabled,
                    onSetAccessibility = profileViewModel::setAccessibilityLargeText,
                    onSetIncognitoMode = profileViewModel::setIncognitoMode,
                    onSelectLanguage = profileViewModel::setLanguage,
                    onUpdatePersonalInfo = profileViewModel::updatePersonalInfo,
                    onUpdateVerifiedId = profileViewModel::updateVerifiedId,
                    onAddCoTraveler = profileViewModel::addCoTraveler,
                    onRemoveCoTraveler = profileViewModel::removeCoTraveler,
                    onSaveLambdaUrl = profileViewModel::saveLambdaEndpointUrl,
                    onResetLambdaUrl = profileViewModel::resetLambdaEndpointUrl,
                    onSeedFirestore = profileViewModel::seedOrResetFirestore,
                    onSimulateCrowd = profileViewModel::simulateCrowd,
                    onSendFeedback = profileViewModel::sendFeedback,
                    onClearFeedback = profileViewModel::clearFeedback,
                    onOpenTripPlanner = { navigateToTopLevel(YatraRoutes.AI_YATRA) },
                    onSignOut = onSignOut
                )
            }
        }
    }
}
