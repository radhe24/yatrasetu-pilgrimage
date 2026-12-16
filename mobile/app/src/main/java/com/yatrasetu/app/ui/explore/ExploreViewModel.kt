package com.yatrasetu.app.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.local.PreferencesManager
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.data.seed.FirestoreSeeder
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.CircuitPreset
import com.yatrasetu.app.domain.model.CrowdAlertItem
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.PilgrimGuide
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.domain.model.Temple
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

data class ExploreUiState(
    val temples: List<Temple> = emptyList(),
    val filteredTemples: List<Temple> = emptyList(),
    val popularTemples: List<Temple> = emptyList(),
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

    val uiState: StateFlow<ExploreUiState> = combine(
        combine(
            catalogRepository.observeTemples(),
            catalogRepository.observeLiveCrowdMap(),
            catalogRepository.observeStays(),
            catalogRepository.observeGuides()
        ) { t, c, s, g -> CatalogHomeBundle(t, c, s, g) },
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

    private data class CatalogHomeBundle(
        val temples: List<Temple>,
        val crowdMap: Map<String, LiveCrowd>,
        val stays: List<Stay>,
        val guides: List<PilgrimGuide>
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
