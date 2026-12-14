package com.yatrasetu.app.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.data.seed.FirestoreSeeder
import com.yatrasetu.app.domain.model.CircuitPreset
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.domain.model.Temple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ExploreFilter(val label: String) {
    ALL("All Shrines"),
    QUIET("Quiet Now"),
    FREE_DARSHAN("Free Darshan"),
    SOUTH("South India"),
    NORTH("North India")
}

data class ExploreUiState(
    val temples: List<Temple> = emptyList(),
    val filteredTemples: List<Temple> = emptyList(),
    val liveCrowdMap: Map<String, LiveCrowd> = emptyMap(),
    val allStays: List<Stay> = emptyList(),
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
        id = "coastal_andhra",
        title = "Coastal Andhra Devotion Trail",
        subtitle = "Simhachalam · Annavaram · Bhadrachalam",
        durationDays = 3,
        startingInr = 3900,
        templeIds = listOf("simhachalam", "annavaram", "bhadrachalam"),
        badge = "SENIOR FRIENDLY",
        imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7f/Sri_Varaha_Lakshmi_Narasimha_temple%2C_Simhachalam.jpg/960px-Sri_Varaha_Lakshmi_Narasimha_temple%2C_Simhachalam.jpg"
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
    ),
    CircuitPreset(
        id = "madurai_rameswaram",
        title = "Madurai & Rameswaram Jyotirlinga Trail",
        subtitle = "Madurai · Rameswaram Island",
        durationDays = 3,
        startingInr = 5200,
        templeIds = listOf("madurai", "rameswaram"),
        badge = "CHAR DHAM SOUTH",
        imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e8/Madurai_Meenakshi_Amman_Temple.jpg/960px-Madurai_Meenakshi_Amman_Temple.jpg"
    )
)

class ExploreViewModel(
    private val catalogRepository: CatalogRepository,
    private val firestoreSeeder: FirestoreSeeder
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(ExploreFilter.ALL)
    private val isSeeding = MutableStateFlow(false)
    private val seedMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ExploreUiState> = combine(
        catalogRepository.observeTemples(),
        catalogRepository.observeLiveCrowdMap(),
        catalogRepository.observeStays(),
        combine(searchQuery, selectedFilter) { q, f -> q to f },
        combine(isSeeding, seedMessage) { s, m -> s to m }
    ) { temples, crowdMap, stays, (query, filter), (seeding, message) ->
        val trimmed = query.trim()
        val filtered = temples.filter { temple ->
            val matchesQuery = trimmed.isEmpty() ||
                temple.name.contains(trimmed, ignoreCase = true) ||
                temple.city.contains(trimmed, ignoreCase = true) ||
                temple.state.contains(trimmed, ignoreCase = true) ||
                temple.hubStation.contains(trimmed, ignoreCase = true)

            val matchesFilter = when (filter) {
                ExploreFilter.ALL -> true
                ExploreFilter.QUIET -> crowdMap[temple.id]?.status.equals("LOW", ignoreCase = true)
                ExploreFilter.FREE_DARSHAN -> temple.specialDarshanInr == 0
                ExploreFilter.SOUTH -> temple.state in SouthStates
                ExploreFilter.NORTH -> temple.state !in SouthStates
            }
            matchesQuery && matchesFilter
        }
        ExploreUiState(
            temples = temples,
            filteredTemples = filtered,
            liveCrowdMap = crowdMap,
            allStays = stays,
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

    fun initializeCatalog() {
        if (isSeeding.value) return
        viewModelScope.launch {
            isSeeding.value = true
            seedMessage.value = null
            firestoreSeeder.seedAll().fold(
                onSuccess = { count ->
                    seedMessage.value = "Initialized $count Firestore catalog & crowd docs."
                },
                onFailure = { err ->
                    seedMessage.value = err.localizedMessage ?: "Failed to initialize Firestore catalog."
                }
            )
            isSeeding.value = false
        }
    }

    class Factory(
        private val catalogRepository: CatalogRepository,
        private val firestoreSeeder: FirestoreSeeder
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ExploreViewModel(catalogRepository, firestoreSeeder) as T
        }
    }
}
