package com.yatrasetu.app.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.local.PreferencesManager
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.data.seed.FirestoreSeeder
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.Bus
import com.yatrasetu.app.domain.model.CircuitPreset
import com.yatrasetu.app.domain.model.CrowdAlertItem
import com.yatrasetu.app.domain.model.Flight
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.PilgrimGuide
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.domain.model.Train
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ExploreFilter(val label: String) {
    ALL("All Shrines"),
    QUIET("Low Crowd"),
    FREE_DARSHAN("Free Darshan"),
    SOUTH("South India"),
    NORTH("North India")
}

enum class SearchResultKind(val label: String) {
    TEMPLE("Temple"),
    STAY("Hotel"),
    TRAIN("Train"),
    BUS("Bus"),
    FLIGHT("Flight"),
    DARSHAN("Darshan"),
    CAB("Cab / Ride"),
    GUIDE("Guide")
}

data class SearchDropdownResult(
    val id: String,
    val kind: SearchResultKind,
    val title: String,
    val subtitle: String,
    val priceOrBadge: String = "",
    val imageUrl: String? = null,
    val templeId: String = "",
    val serviceType: ServiceType? = null
)

data class ExploreUiState(
    val temples: List<Temple> = emptyList(),
    val filteredTemples: List<Temple> = emptyList(),
    val popularTemples: List<Temple> = emptyList(),
    val searchResults: List<SearchDropdownResult> = emptyList(),
    val liveCrowdMap: Map<String, LiveCrowd> = emptyMap(),
    val allStays: List<Stay> = emptyList(),
    val guides: List<PilgrimGuide> = emptyList(),
    val liveAlerts: List<CrowdAlertItem> = emptyList(),
    val activeTickets: List<BookingRecord> = emptyList(),
    val activeTicketForDialog: BookingRecord? = null,
    val searchQuery: String = "",
    val selectedFilter: ExploreFilter = ExploreFilter.ALL,
    val isSeeding: Boolean = false,
    val seedMessage: String? = null,
    val circuits: List<CircuitPreset> = defaultCircuits
)

private val SouthStates = setOf("Andhra Pradesh", "Telangana", "Tamil Nadu", "Karnataka", "Kerala")

private val defaultCircuits = listOf(
    CircuitPreset(
        id = "tirupati_trio",
        title = "Tirupati & Chittoor Divine Trio",
        subtitle = "Tirupati · Srikalahasti · Kanipakam",
        durationDays = 3,
        startingInr = 4600,
        templeIds = listOf("tirupati", "srikalahasti", "kanipakam"),
        badge = "MOST SERENE",
        imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d9/Tirumala_Venkateswara_temple_entrance_09062015.JPG/960px-Tirumala_Venkateswara_temple_entrance_09062015.JPG"
    ),
    CircuitPreset(
        id = "kashi_ayodhya",
        title = "Kashi & Ayodhya Ram–Shiva Corridor",
        subtitle = "Varanasi · Ayodhya Dham",
        durationDays = 3,
        startingInr = 6800,
        templeIds = listOf("kashi", "ayodhya"),
        badge = "SACRED CORRIDOR",
        imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/f/ff/Shri_Kashi_Vishwanath_Temple.jpg/960px-Shri_Kashi_Vishwanath_Temple.jpg"
    )
)

class ExploreViewModel(
    private val uid: String,
    private val userName: String,
    private val catalogRepository: CatalogRepository,
    private val bookingRepository: BookingRepository,
    private val firestoreSeeder: FirestoreSeeder,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(ExploreFilter.ALL)
    private val isSeeding = MutableStateFlow(false)
    private val seedMessage = MutableStateFlow<String?>(null)
    private val selectedTicketIdForDialog = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            val alreadySeeded = preferencesManager.hasAutoSeededOnce.first()
            if (!alreadySeeded) {
                firestoreSeeder.seedAll().onSuccess {
                    preferencesManager.markAutoSeededOnce()
                }
            } else {
                // Ensure every temple has default DB time_slots if newly added or unseeded, without overwriting admin slots
                catalogRepository.ensureAllTempleSlotsSeeded(FirestoreSeeder.temples)
            }
        }
    }

    private val transportFlow = combine(
        catalogRepository.observeGuides(),
        catalogRepository.observeTrains(),
        catalogRepository.observeBuses(),
        catalogRepository.observeFlights()
    ) { guides, trains, buses, flights ->
        TransportBundle(guides, trains, buses, flights)
    }

    val uiState: StateFlow<ExploreUiState> = combine(
        combine(
            catalogRepository.observeTemples(),
            catalogRepository.observeLiveCrowdMap(),
            catalogRepository.observeStays(),
            transportFlow
        ) { t, c, s, trans ->
            CatalogHomeBundle(t, c, s, trans.guides, trans.trains, trans.buses, trans.flights)
        },
        bookingRepository.observeUserBookings(uid),
        combine(searchQuery, selectedFilter) { q, f -> q to f },
        combine(isSeeding, seedMessage, selectedTicketIdForDialog) { s, m, tid -> Triple(s, m, tid) }
    ) { catalog, allBookings, (query, filter), (seeding, message, dialogTicketId) ->
        val trimmed = query.trim()
        val orderedPopular = catalog.temples.sortedBy { t ->
            when (t.id) {
                "tirupati" -> 0
                "golden_temple" -> 1
                "vaishno_devi" -> 2
                "kashi" -> 3
                "ayodhya" -> 4
                else -> 10
            }
        }
        val templeById = orderedPopular.associateBy { it.id }

        val filtered = orderedPopular.filter { temple ->
            val matchesQuery = trimmed.isEmpty() ||
                temple.name.contains(trimmed, ignoreCase = true) ||
                temple.city.contains(trimmed, ignoreCase = true) ||
                temple.state.contains(trimmed, ignoreCase = true) ||
                temple.hubStation.contains(trimmed, ignoreCase = true)

            val matchesFilter = when (filter) {
                ExploreFilter.ALL -> true
                ExploreFilter.QUIET -> catalog.crowdMap[temple.id]?.status.equals("LOW", ignoreCase = true)
                ExploreFilter.FREE_DARSHAN -> temple.specialDarshanInr == 0
                ExploreFilter.SOUTH -> temple.state in SouthStates
                ExploreFilter.NORTH -> temple.state !in SouthStates
            }
            matchesQuery && matchesFilter
        }

        val searchResults = if (trimmed.isEmpty()) {
            emptyList()
        } else {
            buildList {
                // 1. Temples (with shrine photo)
                orderedPopular.filter { t ->
                    t.name.contains(trimmed, ignoreCase = true) ||
                        t.city.contains(trimmed, ignoreCase = true) ||
                        t.state.contains(trimmed, ignoreCase = true) ||
                        t.hubStation.contains(trimmed, ignoreCase = true) ||
                        trimmed.contains("temple", ignoreCase = true)
                }.take(4).forEach { temple ->
                    val crowd = catalog.crowdMap[temple.id]
                    add(
                        SearchDropdownResult(
                            id = "temple_${temple.id}",
                            kind = SearchResultKind.TEMPLE,
                            title = temple.name,
                            subtitle = "${temple.city}, ${temple.state}",
                            priceOrBadge = crowd?.let { "~${it.waitMins}m wait" } ?: temple.hubStation,
                            imageUrl = temple.imageUrl,
                            templeId = temple.id,
                            serviceType = null
                        )
                    )
                }

                // 2. Hotels & Dharamshalas (with linked shrine/stay photo)
                catalog.stays.filter { s ->
                    s.name.contains(trimmed, ignoreCase = true) ||
                        s.city.contains(trimmed, ignoreCase = true) ||
                        s.category.contains(trimmed, ignoreCase = true) ||
                        trimmed.contains("hotel", ignoreCase = true) ||
                        trimmed.contains("stay", ignoreCase = true) ||
                        trimmed.contains("room", ignoreCase = true)
                }.take(3).forEach { stay ->
                    add(
                        SearchDropdownResult(
                            id = "stay_${stay.id}",
                            kind = SearchResultKind.STAY,
                            title = stay.name,
                            subtitle = "${stay.city} · ${stay.distanceToTempleM}m to shrine",
                            priceOrBadge = "₹${stay.pricePerNight}/nt",
                            imageUrl = templeById[stay.templeId]?.imageUrl,
                            templeId = stay.templeId,
                            serviceType = ServiceType.STAY
                        )
                    )
                }

                // 3. Darshan Slots
                val matchingDarshanTemples = orderedPopular.filter { t ->
                    t.name.contains(trimmed, ignoreCase = true) ||
                        t.city.contains(trimmed, ignoreCase = true)
                }
                if (trimmed.contains("darshan", ignoreCase = true) || matchingDarshanTemples.isNotEmpty()) {
                    val target = matchingDarshanTemples.firstOrNull() ?: orderedPopular.firstOrNull()
                    if (target != null) {
                        add(
                            SearchDropdownResult(
                                id = "darshan_${target.id}",
                                kind = SearchResultKind.DARSHAN,
                                title = "Darshan Slots · ${target.name}",
                                subtitle = target.darshanTimings.ifBlank { "${target.city} Live Timings" },
                                priceOrBadge = if (target.specialDarshanInr <= 0) "Free" else "₹${target.specialDarshanInr}",
                                imageUrl = target.imageUrl,
                                templeId = target.id,
                                serviceType = ServiceType.DARSHAN
                            )
                        )
                    }
                }

                // 4. Trains
                catalog.trains.filter { tr ->
                    tr.name.contains(trimmed, ignoreCase = true) ||
                        tr.trainNo.contains(trimmed, ignoreCase = true) ||
                        tr.fromCity.contains(trimmed, ignoreCase = true) ||
                        tr.toCity.contains(trimmed, ignoreCase = true) ||
                        tr.fromCode.contains(trimmed, ignoreCase = true) ||
                        tr.toCode.contains(trimmed, ignoreCase = true) ||
                        trimmed.contains("train", ignoreCase = true) ||
                        trimmed.contains("rail", ignoreCase = true)
                }.take(3).forEach { train ->
                    add(
                        SearchDropdownResult(
                            id = "train_${train.id}",
                            kind = SearchResultKind.TRAIN,
                            title = "${train.trainNo} ${train.name}",
                            subtitle = "${train.fromCity} (${train.fromCode}) → ${train.toCity} (${train.toCode})",
                            priceOrBadge = "₹${train.fares.values.minOrNull() ?: 480}+",
                            templeId = "",
                            serviceType = ServiceType.TRAIN
                        )
                    )
                }

                // 5. Flights
                catalog.flights.filter { fl ->
                    fl.airline.contains(trimmed, ignoreCase = true) ||
                        fl.flightNo.contains(trimmed, ignoreCase = true) ||
                        fl.fromCity.contains(trimmed, ignoreCase = true) ||
                        fl.toCity.contains(trimmed, ignoreCase = true) ||
                        fl.fromIata.contains(trimmed, ignoreCase = true) ||
                        fl.toIata.contains(trimmed, ignoreCase = true) ||
                        trimmed.contains("flight", ignoreCase = true) ||
                        trimmed.contains("air", ignoreCase = true)
                }.take(2).forEach { flight ->
                    add(
                        SearchDropdownResult(
                            id = "flight_${flight.id}",
                            kind = SearchResultKind.FLIGHT,
                            title = "${flight.airline} ${flight.flightNo}",
                            subtitle = "${flight.fromCity} (${flight.fromIata}) → ${flight.toCity} (${flight.toIata})",
                            priceOrBadge = "₹${flight.fare}",
                            templeId = "",
                            serviceType = ServiceType.FLIGHT
                        )
                    )
                }

                // 6. Buses
                catalog.buses.filter { bus ->
                    bus.operator.contains(trimmed, ignoreCase = true) ||
                        bus.fromCity.contains(trimmed, ignoreCase = true) ||
                        bus.toCity.contains(trimmed, ignoreCase = true) ||
                        bus.busType.contains(trimmed, ignoreCase = true) ||
                        trimmed.contains("bus", ignoreCase = true)
                }.take(2).forEach { bus ->
                    add(
                        SearchDropdownResult(
                            id = "bus_${bus.id}",
                            kind = SearchResultKind.BUS,
                            title = bus.operator,
                            subtitle = "${bus.fromCity} → ${bus.toCity} · ${bus.busType}",
                            priceOrBadge = "₹${bus.fare}",
                            templeId = "",
                            serviceType = ServiceType.BUS
                        )
                    )
                }

                // 7. Guides
                catalog.guides.filter { g ->
                    g.name.contains(trimmed, ignoreCase = true) ||
                        g.city.contains(trimmed, ignoreCase = true) ||
                        g.specialty.contains(trimmed, ignoreCase = true) ||
                        trimmed.contains("guide", ignoreCase = true)
                }.take(2).forEach { guide ->
                    add(
                        SearchDropdownResult(
                            id = "guide_${guide.id}",
                            kind = SearchResultKind.GUIDE,
                            title = guide.name,
                            subtitle = "${guide.city} · ${guide.languages.joinToString(", ")}",
                            priceOrBadge = "₹${guide.feeInr}",
                            imageUrl = templeById[guide.templeId]?.imageUrl,
                            templeId = guide.templeId,
                            serviceType = null
                        )
                    )
                }

                // 8. Cabs / Rides (always available for matched query/city or cab keywords)
                if (trimmed.length >= 2) {
                    add(
                        SearchDropdownResult(
                            id = "cab_${trimmed.lowercase()}",
                            kind = SearchResultKind.CAB,
                            title = "Cabs, Auto & Bike Rides · $trimmed",
                            subtitle = "Instant pickup & live OTP ride pass",
                            priceOrBadge = "From ₹7/km",
                            templeId = "",
                            serviceType = ServiceType.CAB
                        )
                    )
                }
            }
        }

        val alerts = orderedPopular.mapNotNull { temple ->
            val crowd = catalog.crowdMap[temple.id] ?: return@mapNotNull null
            when (crowd.status.uppercase()) {
                "HEAVY" -> CrowdAlertItem(
                    id = "alert_${temple.id}",
                    templeName = temple.name,
                    severity = "Critical",
                    message = "High crowd surge (${crowd.occupancyPercent}% capacity, ~${crowd.waitMins}m wait). Consider off-peak slot.",
                    timestamp = crowd.updatedAt
                )
                "MODERATE" -> CrowdAlertItem(
                    id = "alert_${temple.id}",
                    templeName = temple.name,
                    severity = "Warning",
                    message = "Moderate queue flow (~${crowd.waitMins}m wait). Online QR pass recommended.",
                    timestamp = crowd.updatedAt
                )
                else -> null
            }
        }

        val activeTickets = allBookings.filter { it.isLiveActive && it.isQrUnlocked }
        val activeDialog = dialogTicketId?.let { id ->
            allBookings.firstOrNull { it.bookingId == id }
        }

        ExploreUiState(
            temples = orderedPopular,
            filteredTemples = filtered,
            popularTemples = if (trimmed.isEmpty()) orderedPopular else filtered,
            searchResults = searchResults,
            liveCrowdMap = catalog.crowdMap,
            allStays = catalog.stays,
            guides = catalog.guides,
            liveAlerts = alerts,
            activeTickets = activeTickets,
            activeTicketForDialog = activeDialog,
            searchQuery = query,
            selectedFilter = filter,
            isSeeding = seeding,
            seedMessage = message
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExploreUiState())

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onSelectFilter(filter: ExploreFilter) {
        selectedFilter.value = filter
    }

    fun bookGuide(guide: PilgrimGuide, travelDate: String) {
        viewModelScope.launch {
            bookingRepository.createBooking(
                uid = uid,
                userName = userName,
                templeId = guide.templeId,
                serviceType = ServiceType.DARSHAN,
                title = "Guide · ${guide.name}",
                subtitle = "${guide.city} · ${guide.languages.joinToString(", ")} · ${guide.specialty}",
                travelDate = travelDate.ifBlank { "Tomorrow" },
                slotTime = "08:00 AM – 12:00 PM",
                devoteeCount = 1,
                hasSeniors = false,
                amountInr = guide.feeInr
            ).onSuccess { record ->
                selectedTicketIdForDialog.value = record.bookingId
            }
        }
    }

    fun openTicketDialog(booking: BookingRecord) {
        selectedTicketIdForDialog.value = booking.bookingId
    }

    fun dismissTicketDialog() {
        selectedTicketIdForDialog.value = null
    }

    fun advanceTicketStage(booking: BookingRecord) {
        viewModelScope.launch {
            bookingRepository.advanceBookingStage(booking)
        }
    }

    fun cancelTicket(bookingId: String) {
        viewModelScope.launch {
            bookingRepository.cancelBooking(bookingId)
            if (selectedTicketIdForDialog.value == bookingId) {
                selectedTicketIdForDialog.value = null
            }
        }
    }

    fun initializeCatalog() {
        if (isSeeding.value) return
        viewModelScope.launch {
            isSeeding.value = true
            seedMessage.value = null
            firestoreSeeder.seedAll().fold(
                onSuccess = { count ->
                    seedMessage.value = "Synced $count live Firestore documents."
                },
                onFailure = { err ->
                    seedMessage.value = err.localizedMessage ?: "Failed to sync Firestore catalog."
                }
            )
            isSeeding.value = false
        }
    }

    private data class TransportBundle(
        val guides: List<PilgrimGuide>,
        val trains: List<Train>,
        val buses: List<Bus>,
        val flights: List<Flight>
    )

    private data class CatalogHomeBundle(
        val temples: List<Temple>,
        val crowdMap: Map<String, LiveCrowd>,
        val stays: List<Stay>,
        val guides: List<PilgrimGuide>,
        val trains: List<Train>,
        val buses: List<Bus>,
        val flights: List<Flight>
    )

    class Factory(
        private val uid: String,
        private val userName: String,
        private val catalogRepository: CatalogRepository,
        private val bookingRepository: BookingRepository,
        private val firestoreSeeder: FirestoreSeeder,
        private val preferencesManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ExploreViewModel(
                uid = uid,
                userName = userName,
                catalogRepository = catalogRepository,
                bookingRepository = bookingRepository,
                firestoreSeeder = firestoreSeeder,
                preferencesManager = preferencesManager
            ) as T
        }
    }
}
