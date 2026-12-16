package com.yatrasetu.app.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.repository.AiPlannerRepository
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.Bus
import com.yatrasetu.app.domain.model.Flight
import com.yatrasetu.app.domain.model.LambdaPlanRequest
import com.yatrasetu.app.domain.model.LambdaPlanResponse
import com.yatrasetu.app.domain.model.LambdaTripDay
import com.yatrasetu.app.domain.model.LambdaTripLeg
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.domain.model.Train
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AiPlannerInputState(
    val originCity: String = "Visakhapatnam",
    val selectedTempleIds: List<String> = listOf("tirupati", "srikalahasti", "kanipakam"),
    val adults: Int = 2,
    val hasSeniors: Boolean = true,
    val maxBudgetInr: Int = 14000,
    val preferredMode: String = "Smart Mix",
    val travelPace: String = "Relaxed"
)

data class AiPlannerUiState(
    val temples: List<Temple> = emptyList(),
    val liveCrowdMap: Map<String, LiveCrowd> = emptyMap(),
    val trains: List<Train> = emptyList(),
    val buses: List<Bus> = emptyList(),
    val flights: List<Flight> = emptyList(),
    val stays: List<Stay> = emptyList(),
    val input: AiPlannerInputState = AiPlannerInputState(),
    val isGenerating: Boolean = false,
    val planResponse: LambdaPlanResponse? = null,
    val hasOriginalAiPlan: Boolean = false,
    val isPlanCustomized: Boolean = false,
    val errorMessage: String? = null,
    val bookedLegKeys: Set<String> = emptySet(),
    val latestBookedLeg: BookingRecord? = null,
    val isSavingTrip: Boolean = false,
    val savedTripMessage: String? = null
)

class AiPlannerViewModel(
    private val uid: String,
    private val userName: String,
    catalogRepository: CatalogRepository,
    private val aiPlannerRepository: AiPlannerRepository
) : ViewModel() {

    private val inputState = MutableStateFlow(AiPlannerInputState())
    private val isGenerating = MutableStateFlow(false)
    private val planResponse = MutableStateFlow<LambdaPlanResponse?>(null)
    private val originalAiPlan = MutableStateFlow<LambdaPlanResponse?>(null)
    private val isPlanCustomized = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val bookedLegKeys = MutableStateFlow<Set<String>>(emptySet())
    private val latestBookedLeg = MutableStateFlow<BookingRecord?>(null)
    private val isSavingTrip = MutableStateFlow(false)
    private val savedTripMessage = MutableStateFlow<String?>(null)
    private var userOpenedWizard = false

    private val catalogFlow = combine(
        catalogRepository.observeTemples(),
        catalogRepository.observeLiveCrowdMap(),
        catalogRepository.observeTrains(),
        catalogRepository.observeBuses(),
        combine(catalogRepository.observeFlights(), catalogRepository.observeStays()) { f, s -> f to s }
    ) { temples, crowdMap, trains, buses, (flights, stays) ->
        CatalogBundle(temples, crowdMap, trains, buses, flights, stays)
    }

    init {
        viewModelScope.launch {
            catalogFlow.collect { catalog ->
                if (!userOpenedWizard && planResponse.value == null && catalog.temples.isNotEmpty()) {
                    buildManualDraftPlanFromCatalog(catalog)
                }
            }
        }
    }

    private val planStatusFlow = combine(
        isGenerating,
        planResponse,
        originalAiPlan,
        isPlanCustomized,
        errorMessage
    ) { gen, plan, orig, custom, err ->
        PlanStatusBundle(gen, plan, orig != null, custom, err)
    }

    private val bookingStatusFlow = combine(
        bookedLegKeys,
        latestBookedLeg,
        isSavingTrip,
        savedTripMessage
    ) { keys, latest, saving, msg ->
        BookingStatusBundle(keys, latest, saving, msg)
    }

    val uiState: StateFlow<AiPlannerUiState> = combine(
        catalogFlow,
        inputState,
        planStatusFlow,
        bookingStatusFlow
    ) { catalog, input, planStatus, bookingStatus ->
        AiPlannerUiState(
            temples = catalog.temples,
            liveCrowdMap = catalog.crowdMap,
            trains = catalog.trains,
            buses = catalog.buses,
            flights = catalog.flights,
            stays = catalog.stays,
            input = input,
            isGenerating = planStatus.isGenerating,
            planResponse = planStatus.planResponse,
            hasOriginalAiPlan = planStatus.hasOriginalAiPlan,
            isPlanCustomized = planStatus.isPlanCustomized,
            errorMessage = planStatus.errorMessage,
            bookedLegKeys = bookingStatus.bookedLegKeys,
            latestBookedLeg = bookingStatus.latestBookedLeg,
            isSavingTrip = bookingStatus.isSavingTrip,
            savedTripMessage = bookingStatus.savedTripMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AiPlannerUiState())

    fun preselectTemples(templeIds: List<String>) {
        if (templeIds.isEmpty()) return
        val cleaned = templeIds.distinct().take(4)
        inputState.update { it.copy(selectedTempleIds = cleaned) }
        planResponse.value = null
        originalAiPlan.value = null
        isPlanCustomized.value = false
        errorMessage.value = null
    }

    fun addTempleOrPreselect(templeId: String) {
        if (templeId.isBlank()) return
        inputState.update { curr ->
            if (templeId in curr.selectedTempleIds) curr
            else if (curr.selectedTempleIds.size >= 4) {
                curr.copy(selectedTempleIds = curr.selectedTempleIds.drop(1) + templeId)
            } else {
                curr.copy(selectedTempleIds = curr.selectedTempleIds + templeId)
            }
        }
    }

    fun setOriginCity(city: String) {
        inputState.update { it.copy(originCity = city) }
    }

    fun setPreferredMode(mode: String) {
        inputState.update { it.copy(preferredMode = mode) }
    }

    fun setTravelPace(pace: String) {
        inputState.update { it.copy(travelPace = pace) }
    }

    fun toggleTemple(templeId: String) {
        inputState.update { curr ->
            val current = curr.selectedTempleIds
            val updated = when {
                templeId in current -> current.filterNot { it == templeId }
                current.size < 4 -> current + templeId
                else -> current.drop(1) + templeId
            }
            curr.copy(selectedTempleIds = updated)
        }
    }

    fun moveSelectedTemple(fromIndex: Int, toIndex: Int) {
        inputState.update { curr ->
            val list = curr.selectedTempleIds.toMutableList()
            if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) {
                return@update curr
            }
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            curr.copy(selectedTempleIds = list)
        }
    }

    fun setAdults(count: Int) {
        inputState.update { it.copy(adults = count.coerceIn(1, 6)) }
    }

    fun setHasSeniors(hasSeniors: Boolean) {
        inputState.update { it.copy(hasSeniors = hasSeniors) }
    }

    fun setMaxBudgetInr(budget: Int) {
        inputState.update { it.copy(maxBudgetInr = budget.coerceIn(3000, 40000)) }
    }

    fun generatePlan() {
        val current = inputState.value
        if (current.selectedTempleIds.size < 2) {
            errorMessage.value = "Please select 2 to 4 temples for AI route optimization."
            return
        }
        viewModelScope.launch {
            isGenerating.value = true
            errorMessage.value = null
            savedTripMessage.value = null
            bookedLegKeys.value = emptySet()

            val trimmedOrigin = current.originCity.trim().ifBlank { "Visakhapatnam" }
            val request = LambdaPlanRequest(
                originCity = trimmedOrigin,
                originCoords = ORIGIN_COORDS[trimmedOrigin],
                templeIds = current.selectedTempleIds,
                adults = current.adults,
                hasSeniors = current.hasSeniors,
                maxBudgetInr = current.maxBudgetInr
            )
            aiPlannerRepository.generatePlan(request).fold(
                onSuccess = { response ->
                    userOpenedWizard = false
                    planResponse.value = response
                    originalAiPlan.value = response
                    isPlanCustomized.value = false
                },
                onFailure = { err ->
                    errorMessage.value = err.localizedMessage
                        ?: "Could not reach AWS Lambda optimizer. Try 'Build Custom Plan Manually' below."
                }
            )
            isGenerating.value = false
        }
    }

    fun buildManualDraftPlan() {
        userOpenedWizard = false
        val state = uiState.value
        buildManualDraftPlanFromCatalog(
            CatalogBundle(
                temples = state.temples,
                crowdMap = state.liveCrowdMap,
                trains = state.trains,
                buses = state.buses,
                flights = state.flights,
                stays = state.stays
            )
        )
    }

    private fun buildManualDraftPlanFromCatalog(catalog: CatalogBundle) {
        val current = inputState.value
        if (current.selectedTempleIds.isEmpty()) {
            errorMessage.value = "Please select at least 1 temple to start building your plan."
            return
        }
        errorMessage.value = null
        savedTripMessage.value = null
        bookedLegKeys.value = emptySet()

        val origin = current.originCity.trim().ifBlank { "Visakhapatnam" }
        val templeMap = catalog.temples.associateBy { it.id }
        val stayByTemple = catalog.stays.groupBy { it.templeId }

        val days = current.selectedTempleIds.mapIndexed { idx, tid ->
            val temple = templeMap[tid]
            val templeName = temple?.name ?: tid.replaceFirstChar { it.uppercase() }
            val city = temple?.city ?: tid.replaceFirstChar { it.uppercase() }
            val legs = mutableListOf<LambdaTripLeg>()

            if (idx == 0) {
                val matchingTrain = catalog.trains.firstOrNull {
                    it.fromCity.equals(origin, ignoreCase = true) &&
                        it.toCity.equals(city, ignoreCase = true)
                }
                val matchingFlight = catalog.flights.firstOrNull {
                    it.fromCity.equals(origin, ignoreCase = true) &&
                        it.toCity.equals(city, ignoreCase = true)
                }
                val useFlight = current.preferredMode == "Flight + Cab" && matchingFlight != null
                if (useFlight) {
                    legs += LambdaTripLeg(
                        legType = "FLIGHT",
                        inventoryDocId = matchingFlight.id,
                        title = "${matchingFlight.airline} ${matchingFlight.flightNo}",
                        subtitle = "$origin (${matchingFlight.fromIata}) → $city (${matchingFlight.toIata}) · ${matchingFlight.depTime}",
                        costInr = matchingFlight.fare * current.adults,
                        durationMins = matchingFlight.durationMins,
                        pilgrimTip = "Tap edit to switch flight or convert to train."
                    )
                } else if (matchingTrain != null) {
                    val unitFare = matchingTrain.fares["3A"] ?: matchingTrain.fares.values.firstOrNull() ?: 650
                    legs += LambdaTripLeg(
                        legType = "TRAIN",
                        inventoryDocId = matchingTrain.id,
                        title = "${matchingTrain.trainNo} ${matchingTrain.name}",
                        subtitle = "${matchingTrain.fromCode} → ${matchingTrain.toCode} · 3A Class",
                        costInr = unitFare * current.adults,
                        pilgrimTip = if (current.hasSeniors) "Lower berth priority enabled." else "Tap edit to pick SL/2A or another train."
                    )
                } else {
                    legs += LambdaTripLeg(
                        legType = if (current.preferredMode == "Bus") "BUS" else "TRAIN",
                        title = "$origin → $city Transit",
                        subtitle = "Customize carrier, timings & fare",
                        costInr = 750 * current.adults,
                        pilgrimTip = "Tap Edit to choose a live train, bus, or flight."
                    )
                }
            } else {
                val prevCity = templeMap[current.selectedTempleIds[idx - 1]]?.city ?: "Previous Stop"
                legs += LambdaTripLeg(
                    legType = "CAB",
                    title = "Inter-Temple Cab · $prevCity → $city",
                    subtitle = if (current.hasSeniors) "Innova / Sedan AC · Comfort transfer" else "Sedan AC · Door-to-door",
                    costInr = 1200,
                    pilgrimTip = "Drag to reorder stops or tap Edit to adjust vehicle/cost."
                )
            }

            legs += LambdaTripLeg(
                legType = "DARSHAN",
                inventoryDocId = tid,
                title = templeName,
                subtitle = "Darshan Pass · $city (${temple?.darshanTimings ?: "Morning Slot"})",
                costInr = (temple?.specialDarshanInr ?: 200) * current.adults,
                pilgrimTip = temple?.dressCode ?: "Modest traditional attire recommended."
            )

            val bestStay = stayByTemple[tid]?.minByOrNull { it.pricePerNight }
            if (bestStay != null) {
                legs += LambdaTripLeg(
                    legType = "STAY",
                    inventoryDocId = bestStay.id,
                    title = bestStay.name,
                    subtitle = "$city · ${bestStay.distanceToTempleM}m to shrine · 1 night",
                    costInr = bestStay.pricePerNight,
                    pilgrimTip = if (bestStay.seniorFriendly) "Senior-friendly pure-veg trust stay." else "Pure-veg pilgrim stay."
                )
            }

            LambdaTripDay(
                dayNumber = idx + 1,
                title = "$city Darshan & Stay",
                legs = legs
            )
        }

        val total = days.sumOf { d -> d.legs.sumOf { it.costInr } }
        val routeOrder = current.selectedTempleIds.map { templeMap[it]?.city ?: it }

        val draft = LambdaPlanResponse(
            recommendedDates = "Tue – Thu (Quiet Window)",
            dateReason = "Custom ${current.travelPace.lowercase()} itinerary built in Yatra Studio — drag legs or tap Edit to overwrite any detail.",
            distanceSource = "Yatra Studio Interactive Board",
            optimizedRouteOrder = routeOrder,
            totalEstimatedInr = total,
            maxBudgetInr = current.maxBudgetInr,
            savingsInr = (current.maxBudgetInr - total).coerceAtLeast(0),
            aiDecisions = listOf(
                "Drag any leg handle to reorder your schedule.",
                "Tap Edit on any card to swap Train/Bus/Flight/Stay from live catalog or set custom pricing."
            ),
            days = days
        )
        planResponse.value = draft
        originalAiPlan.value = null
        isPlanCustomized.value = true
    }

    fun backToWizard() {
        userOpenedWizard = true
        planResponse.value = null
        originalAiPlan.value = null
        isPlanCustomized.value = false
        savedTripMessage.value = null
    }

    fun resetPlanToOriginal() {
        val orig = originalAiPlan.value ?: return
        planResponse.value = orig
        isPlanCustomized.value = false
        bookedLegKeys.value = emptySet()
        savedTripMessage.value = null
    }

    fun moveLegWithinDay(dayIndex: Int, fromIndex: Int, toIndex: Int) {
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            val day = days.getOrNull(dayIndex) ?: return@updatePlan plan
            val legs = day.legs.toMutableList()
            if (fromIndex !in legs.indices || toIndex !in legs.indices || fromIndex == toIndex) {
                return@updatePlan plan
            }
            val moved = legs.removeAt(fromIndex)
            legs.add(toIndex, moved)
            days[dayIndex] = day.copy(legs = legs)
            recalculatePlan(plan.copy(days = days))
        }
    }

    fun moveLegToDay(fromDayIndex: Int, legIndex: Int, toDayIndex: Int) {
        if (fromDayIndex == toDayIndex) return
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            val sourceDay = days.getOrNull(fromDayIndex) ?: return@updatePlan plan
            val targetDay = days.getOrNull(toDayIndex) ?: return@updatePlan plan
            val sourceLegs = sourceDay.legs.toMutableList()
            if (legIndex !in sourceLegs.indices) return@updatePlan plan
            val moved = sourceLegs.removeAt(legIndex)
            days[fromDayIndex] = sourceDay.copy(legs = sourceLegs)
            days[toDayIndex] = targetDay.copy(legs = targetDay.legs + moved)
            recalculatePlan(plan.copy(days = days))
        }
    }

    fun moveDay(fromDayIndex: Int, toDayIndex: Int) {
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            if (fromDayIndex !in days.indices || toDayIndex !in days.indices || fromDayIndex == toDayIndex) {
                return@updatePlan plan
            }
            val moved = days.removeAt(fromDayIndex)
            days.add(toDayIndex, moved)
            val renumbered = days.mapIndexed { idx, d -> d.copy(dayNumber = idx + 1) }
            recalculatePlan(plan.copy(days = renumbered))
        }
    }

    fun updateLeg(dayIndex: Int, legIndex: Int, updatedLeg: LambdaTripLeg) {
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            val day = days.getOrNull(dayIndex) ?: return@updatePlan plan
            val legs = day.legs.toMutableList()
            if (legIndex !in legs.indices) return@updatePlan plan
            legs[legIndex] = updatedLeg
            days[dayIndex] = day.copy(legs = legs)
            recalculatePlan(plan.copy(days = days))
        }
    }

    fun addLegToDay(dayIndex: Int, newLeg: LambdaTripLeg) {
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            val day = days.getOrNull(dayIndex) ?: return@updatePlan plan
            days[dayIndex] = day.copy(legs = day.legs + newLeg)
            recalculatePlan(plan.copy(days = days))
        }
    }

    fun removeLeg(dayIndex: Int, legIndex: Int) {
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            val day = days.getOrNull(dayIndex) ?: return@updatePlan plan
            val legs = day.legs.toMutableList()
            if (legIndex !in legs.indices) return@updatePlan plan
            legs.removeAt(legIndex)
            days[dayIndex] = day.copy(legs = legs)
            recalculatePlan(plan.copy(days = days))
        }
    }

    fun addDay(title: String = "Custom Pilgrimage Day") {
        updatePlan { plan ->
            val nextNum = plan.days.size + 1
            val newDay = LambdaTripDay(
                dayNumber = nextNum,
                title = title.ifBlank { "Day $nextNum Exploration" },
                legs = emptyList()
            )
            recalculatePlan(plan.copy(days = plan.days + newDay))
        }
    }

    fun updateTripDates(newDates: String) {
        if (newDates.isBlank()) return
        updatePlan { plan ->
            plan.copy(recommendedDates = newDates.trim())
        }
    }

    fun updateDayTitle(dayIndex: Int, newTitle: String) {
        if (newTitle.isBlank()) return
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            val day = days.getOrNull(dayIndex) ?: return@updatePlan plan
            days[dayIndex] = day.copy(title = newTitle.trim())
            plan.copy(days = days)
        }
    }

    private inline fun updatePlan(transform: (LambdaPlanResponse) -> LambdaPlanResponse) {
        val current = planResponse.value ?: return
        planResponse.value = transform(current)
        isPlanCustomized.value = true
        savedTripMessage.value = null
    }

    private fun recalculatePlan(plan: LambdaPlanResponse): LambdaPlanResponse {
        val total = plan.days.sumOf { d -> d.legs.sumOf { it.costInr } }
        val budget = plan.maxBudgetInr.takeIf { it > 0 } ?: inputState.value.maxBudgetInr
        val updatedRoute = plan.days.map { it.title }.filter { it.isNotBlank() }
        return plan.copy(
            totalEstimatedInr = total,
            maxBudgetInr = budget,
            savingsInr = (budget - total).coerceAtLeast(0),
            optimizedRouteOrder = if (updatedRoute.isNotEmpty()) updatedRoute else plan.optimizedRouteOrder
        )
    }

    fun bookSingleLeg(legKey: String, travelDate: String, leg: LambdaTripLeg) {
        val input = inputState.value
        viewModelScope.launch {
            aiPlannerRepository.bookItineraryLeg(
                uid = uid,
                userName = userName,
                travelDate = travelDate,
                adults = input.adults,
                hasSeniors = input.hasSeniors,
                leg = leg
            ).onSuccess { record ->
                bookedLegKeys.update { it + legKey }
                latestBookedLeg.value = record
            }.onFailure { err ->
                errorMessage.value = err.localizedMessage ?: "Failed to book leg."
            }
        }
    }

    fun dismissBookedLegDialog() {
        latestBookedLeg.value = null
    }

    fun advanceBookedLegStage(booking: BookingRecord) {
        viewModelScope.launch {
            aiPlannerRepository.advanceBookingStage(booking).onSuccess { updated ->
                latestBookedLeg.value = updated
            }
        }
    }

    fun cancelBookedLeg(bookingId: String) {
        viewModelScope.launch {
            aiPlannerRepository.cancelBooking(bookingId).onSuccess {
                latestBookedLeg.value = null
            }
        }
    }

    fun saveCompleteYatra() {
        val plan = planResponse.value ?: return
        val current = inputState.value
        if (isSavingTrip.value) return

        viewModelScope.launch {
            isSavingTrip.value = true
            val trimmedOrigin = current.originCity.trim().ifBlank { "Visakhapatnam" }
            val request = LambdaPlanRequest(
                originCity = trimmedOrigin,
                originCoords = ORIGIN_COORDS[trimmedOrigin],
                templeIds = current.selectedTempleIds,
                adults = current.adults,
                hasSeniors = current.hasSeniors,
                maxBudgetInr = current.maxBudgetInr
            )
            aiPlannerRepository.saveCompleteYatra(
                uid = uid,
                userName = userName,
                request = request,
                plan = plan
            ).fold(
                onSuccess = {
                    savedTripMessage.value = "Trip plan saved! Use 'Add All to Cart & Checkout' to book & pay."
                },
                onFailure = { err ->
                    errorMessage.value = err.localizedMessage ?: "Failed to save Yatra."
                }
            )
            isSavingTrip.value = false
        }
    }

    fun buildCartItemsForCurrentPlan(): Pair<String, List<com.yatrasetu.app.domain.model.BookingCartItem>> {
        val plan = planResponse.value ?: return "" to emptyList()
        val current = inputState.value
        val trimmedOrigin = current.originCity.trim().ifBlank { "Visakhapatnam" }
        val tripKey = "YATRA-${kotlin.math.abs((uid + trimmedOrigin + plan.recommendedDates).hashCode()) % 900_000 + 100_000}"
        val request = LambdaPlanRequest(
            originCity = trimmedOrigin,
            originCoords = ORIGIN_COORDS[trimmedOrigin],
            templeIds = current.selectedTempleIds,
            adults = current.adults,
            hasSeniors = current.hasSeniors,
            maxBudgetInr = current.maxBudgetInr
        )
        return tripKey to aiPlannerRepository.buildCartItemsFromPlan(
            uid = uid,
            tripId = tripKey,
            request = request,
            plan = plan
        )
    }

    private data class CatalogBundle(
        val temples: List<Temple>,
        val crowdMap: Map<String, LiveCrowd>,
        val trains: List<Train>,
        val buses: List<Bus>,
        val flights: List<Flight>,
        val stays: List<Stay>
    )

    private data class PlanStatusBundle(
        val isGenerating: Boolean,
        val planResponse: LambdaPlanResponse?,
        val hasOriginalAiPlan: Boolean,
        val isPlanCustomized: Boolean,
        val errorMessage: String?
    )

    private data class BookingStatusBundle(
        val bookedLegKeys: Set<String>,
        val latestBookedLeg: BookingRecord?,
        val isSavingTrip: Boolean,
        val savedTripMessage: String?
    )

    companion object {
        // [lng, lat] coordinates for preset origin hubs to skip geocoding latency on AWS Lambda
        private val ORIGIN_COORDS = mapOf(
            "Visakhapatnam" to listOf(83.2185, 17.6868),
            "Hyderabad" to listOf(78.4867, 17.3850),
            "New Delhi" to listOf(77.2090, 28.6139),
            "Chennai" to listOf(80.2707, 13.0827),
            "Bengaluru" to listOf(77.5946, 12.9716),
            "Mumbai" to listOf(72.8777, 19.0760)
        )
    }

    class Factory(
        private val uid: String,
        private val userName: String,
        private val catalogRepository: CatalogRepository,
        private val aiPlannerRepository: AiPlannerRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AiPlannerViewModel(uid, userName, catalogRepository, aiPlannerRepository) as T
        }
    }
}
