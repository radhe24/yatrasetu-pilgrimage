package com.yatrasetu.app.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.repository.AiPlannerRepository
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.domain.model.BookingCartItem
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.Bus
import com.yatrasetu.app.domain.model.Flight
import com.yatrasetu.app.domain.model.LambdaMemberProfile
import com.yatrasetu.app.domain.model.LambdaPlanRequest
import com.yatrasetu.app.domain.model.LambdaPlanResponse
import com.yatrasetu.app.domain.model.LambdaRerouteDayInput
import com.yatrasetu.app.domain.model.LambdaRerouteRequest
import com.yatrasetu.app.domain.model.LambdaTripDay
import com.yatrasetu.app.domain.model.LambdaTripLeg
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.domain.model.Train
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

data class PlannerMemberDraft(
    val memberIndex: Int,
    val gender: String = "Male", // "Male" | "Female" | "Other"
    val age: Int = 32
) {
    val ageCategory: String
        get() = when {
            age < 12 -> "Child"
            age >= 60 -> "Senior"
            else -> "Adult"
        }
}

data class AiPlannerInputState(
    val originCity: String = "Visakhapatnam",
    val startDate: String = "2026-12-20",
    val selectedTempleIds: List<String> = listOf("tirupati", "srikalahasti"),
    val customPlaces: List<String> = emptyList(),
    val totalDays: Int = 3,
    val templesPerDay: Int = 2,
    val memberProfiles: List<PlannerMemberDraft> = listOf(
        PlannerMemberDraft(memberIndex = 1, gender = "Male", age = 34),
        PlannerMemberDraft(memberIndex = 2, gender = "Female", age = 31)
    ),
    val maxBudgetInr: Int = 18000,
    val preferredMode: String = "Smart Mix",
    val travelPace: String = "Relaxed",
    val accommodationType: String = "Standard Family",
    val wheelchairOrPalkiNeeded: Boolean = false,
    val pureVegMealsOnly: Boolean = true,
    val includeLocalGuide: Boolean = false,
    val specialNotes: String = ""
) {
    val totalMembers: Int
        get() = memberProfiles.size.coerceAtLeast(1)

    val maleCount: Int
        get() = memberProfiles.count { it.gender.equals("Male", ignoreCase = true) }

    val femaleCount: Int
        get() = memberProfiles.count { it.gender.equals("Female", ignoreCase = true) }

    val seniorsCount: Int
        get() = memberProfiles.count { it.age >= 60 }

    val childrenCount: Int
        get() = memberProfiles.count { it.age < 12 }

    val adults: Int
        get() = memberProfiles.count { it.age >= 12 }.coerceAtLeast(1)

    val hasSeniors: Boolean
        get() = seniorsCount > 0

    val ages: List<Int>
        get() = memberProfiles.map { it.age }
}

data class AiPlannerUiState(
    val temples: List<Temple> = emptyList(),
    val liveCrowdMap: Map<String, LiveCrowd> = emptyMap(),
    val trains: List<Train> = emptyList(),
    val buses: List<Bus> = emptyList(),
    val flights: List<Flight> = emptyList(),
    val stays: List<Stay> = emptyList(),
    val input: AiPlannerInputState = AiPlannerInputState(),
    val isGenerating: Boolean = false,
    val isRerouting: Boolean = false,
    val planResponse: LambdaPlanResponse? = null,
    val hasOriginalAiPlan: Boolean = false,
    val isPlanCustomized: Boolean = false,
    val errorMessage: String? = null,
    val bookedLegKeys: Set<String> = emptySet(),
    val latestBookedLeg: BookingRecord? = null,
    val isSavingTrip: Boolean = false,
    val savedTripMessage: String? = null,
    val rerouteStatusMessage: String? = null,
    val lastSentRequestJson: String = "",
    val lastRerouteRequestJson: String = ""
)

class AiPlannerViewModel(
    private val uid: String,
    private val userName: String,
    catalogRepository: CatalogRepository,
    private val aiPlannerRepository: AiPlannerRepository
) : ViewModel() {

    private val inputState = MutableStateFlow(AiPlannerInputState())
    private val isGenerating = MutableStateFlow(false)
    private val isRerouting = MutableStateFlow(false)
    private val planResponse = MutableStateFlow<LambdaPlanResponse?>(null)
    private val originalAiPlan = MutableStateFlow<LambdaPlanResponse?>(null)
    private val isPlanCustomized = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val bookedLegKeys = MutableStateFlow<Set<String>>(emptySet())
    private val latestBookedLeg = MutableStateFlow<BookingRecord?>(null)
    private val isSavingTrip = MutableStateFlow(false)
    private val savedTripMessage = MutableStateFlow<String?>(null)
    private val rerouteStatusMessage = MutableStateFlow<String?>(null)
    private val lastSentRequestJson = MutableStateFlow("")
    private val lastRerouteRequestJson = MutableStateFlow("")
    private val latestCatalogTemples = MutableStateFlow<List<Temple>>(emptyList())
    private var rerouteJob: Job? = null

    private val catalogFlow = combine(
        catalogRepository.observeTemples(),
        catalogRepository.observeLiveCrowdMap(),
        catalogRepository.observeTrains(),
        catalogRepository.observeBuses(),
        combine(catalogRepository.observeFlights(), catalogRepository.observeStays()) { f, s -> f to s }
    ) { temples, crowdMap, trains, buses, (flights, stays) ->
        latestCatalogTemples.value = temples
        CatalogBundle(temples, crowdMap, trains, buses, flights, stays)
    }

    private val planStatusFlow = combine(
        combine(isGenerating, isRerouting) { gen, reroute -> gen to reroute },
        planResponse,
        originalAiPlan,
        isPlanCustomized,
        errorMessage
    ) { (gen, reroute), plan, orig, custom, err ->
        PlanStatusBundle(gen, reroute, plan, orig != null, custom, err)
    }

    private val bookingStatusFlow = combine(
        bookedLegKeys,
        latestBookedLeg,
        isSavingTrip,
        savedTripMessage,
        combine(lastSentRequestJson, lastRerouteRequestJson, rerouteStatusMessage) { req, rerouteJson, statusMsg ->
            Triple(req, rerouteJson, statusMsg)
        }
    ) { keys, latest, saving, msg, (reqJson, rerouteJson, statusMsg) ->
        BookingStatusBundle(keys, latest, saving, msg, reqJson, rerouteJson, statusMsg)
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
            isRerouting = planStatus.isRerouting,
            planResponse = planStatus.planResponse,
            hasOriginalAiPlan = planStatus.hasOriginalAiPlan,
            isPlanCustomized = planStatus.isPlanCustomized,
            errorMessage = planStatus.errorMessage,
            bookedLegKeys = bookingStatus.bookedLegKeys,
            latestBookedLeg = bookingStatus.latestBookedLeg,
            isSavingTrip = bookingStatus.isSavingTrip,
            savedTripMessage = bookingStatus.savedTripMessage,
            rerouteStatusMessage = bookingStatus.rerouteStatusMessage,
            lastSentRequestJson = bookingStatus.lastSentRequestJson.ifBlank {
                aiPlannerRepository.serializeRequestPretty(buildRequestFromInput(input))
            },
            lastRerouteRequestJson = bookingStatus.lastRerouteRequestJson.ifBlank {
                planStatus.planResponse?.let { p ->
                    aiPlannerRepository.serializeRerouteRequestPretty(
                        buildRerouteRequestFromPlan(input, p, catalog.temples, "Current customized order")
                    )
                }.orEmpty()
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AiPlannerUiState())

    fun preselectTemples(templeIds: List<String>) {
        if (templeIds.isEmpty()) return
        val cleaned = templeIds.distinct().take(6)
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
            else if (curr.selectedTempleIds.size >= 6) {
                curr.copy(selectedTempleIds = curr.selectedTempleIds.drop(1) + templeId)
            } else {
                curr.copy(selectedTempleIds = curr.selectedTempleIds + templeId)
            }
        }
    }

    fun setOriginCity(city: String) {
        inputState.update { it.copy(originCity = city) }
    }

    fun setStartDate(date: String) {
        inputState.update { it.copy(startDate = date) }
    }

    fun setTotalDays(days: Int) {
        inputState.update { it.copy(totalDays = days.coerceIn(1, 14)) }
    }

    fun setTemplesPerDay(count: Int) {
        inputState.update { it.copy(templesPerDay = count.coerceIn(1, 5)) }
    }

    fun addCustomPlace(place: String) {
        val clean = place.trim()
        if (clean.isBlank()) return
        inputState.update { curr ->
            if (curr.customPlaces.any { it.equals(clean, ignoreCase = true) } || curr.customPlaces.size >= 4) {
                curr
            } else {
                curr.copy(customPlaces = curr.customPlaces + clean)
            }
        }
    }

    fun removeCustomPlace(place: String) {
        inputState.update { curr ->
            curr.copy(customPlaces = curr.customPlaces.filterNot { it == place })
        }
    }

    fun setPreferredMode(mode: String) {
        inputState.update { it.copy(preferredMode = mode) }
    }

    fun setTravelPace(pace: String) {
        inputState.update { it.copy(travelPace = pace) }
    }

    fun setAccommodationType(type: String) {
        inputState.update { it.copy(accommodationType = type) }
    }

    fun setWheelchairOrPalki(enabled: Boolean) {
        inputState.update { it.copy(wheelchairOrPalkiNeeded = enabled) }
    }

    fun setPureVegMealsOnly(enabled: Boolean) {
        inputState.update { it.copy(pureVegMealsOnly = enabled) }
    }

    fun setIncludeLocalGuide(enabled: Boolean) {
        inputState.update { it.copy(includeLocalGuide = enabled) }
    }

    fun setSpecialNotes(notes: String) {
        inputState.update { it.copy(specialNotes = notes) }
    }

    fun toggleTemple(templeId: String) {
        inputState.update { curr ->
            val current = curr.selectedTempleIds
            val updated = when {
                templeId in current -> current.filterNot { it == templeId }
                current.size < 6 -> current + templeId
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

    fun setTotalMembers(count: Int) {
        val target = count.coerceIn(1, 12)
        inputState.update { curr ->
            val currentList = curr.memberProfiles.toMutableList()
            while (currentList.size < target) {
                val nextIdx = currentList.size + 1
                val nextGender = if (nextIdx % 2 == 0) "Female" else "Male"
                currentList += PlannerMemberDraft(nextIdx, nextGender, 32)
            }
            while (currentList.size > target) {
                currentList.removeAt(currentList.lastIndex)
            }
            val reindexed = currentList.mapIndexed { idx, m -> m.copy(memberIndex = idx + 1) }
            curr.copy(memberProfiles = reindexed)
        }
    }

    fun adjustMaleCount(targetMale: Int) {
        inputState.update { curr ->
            val clampedMale = targetMale.coerceIn(0, curr.memberProfiles.size)
            val updated = curr.memberProfiles.mapIndexed { idx, m ->
                val newGender = if (idx < clampedMale) "Male" else "Female"
                m.copy(gender = newGender)
            }
            curr.copy(memberProfiles = updated)
        }
    }

    fun adjustFemaleCount(targetFemale: Int) {
        inputState.update { curr ->
            val total = curr.memberProfiles.size
            val clampedFemale = targetFemale.coerceIn(0, total)
            val maleCount = total - clampedFemale
            val updated = curr.memberProfiles.mapIndexed { idx, m ->
                val newGender = if (idx < maleCount) "Male" else "Female"
                m.copy(gender = newGender)
            }
            curr.copy(memberProfiles = updated)
        }
    }

    fun updateMemberAge(index: Int, age: Int) {
        inputState.update { curr ->
            if (index !in curr.memberProfiles.indices) return@update curr
            val updated = curr.memberProfiles.toMutableList()
            updated[index] = updated[index].copy(age = age.coerceIn(1, 99))
            curr.copy(memberProfiles = updated)
        }
    }

    fun updateMemberGender(index: Int, gender: String) {
        inputState.update { curr ->
            if (index !in curr.memberProfiles.indices) return@update curr
            val updated = curr.memberProfiles.toMutableList()
            updated[index] = updated[index].copy(gender = gender)
            curr.copy(memberProfiles = updated)
        }
    }

    fun setHasSeniors(hasSeniors: Boolean) {
        inputState.update { curr ->
            val list = curr.memberProfiles.toMutableList()
            if (list.isEmpty()) return@update curr
            if (hasSeniors) {
                if (list.none { it.age >= 60 }) {
                    val targetIdx = list.lastIndex
                    list[targetIdx] = list[targetIdx].copy(age = 64)
                }
            } else {
                list.indices.forEach { idx ->
                    if (list[idx].age >= 60) {
                        list[idx] = list[idx].copy(age = 42)
                    }
                }
            }
            curr.copy(memberProfiles = list)
        }
    }

    fun setMaxBudgetInr(budget: Int) {
        inputState.update { it.copy(maxBudgetInr = budget.coerceIn(3000, 100000)) }
    }

    fun buildRequestFromInput(input: AiPlannerInputState = inputState.value): LambdaPlanRequest {
        val trimmedOrigin = input.originCity.trim().ifBlank { "Visakhapatnam" }
        val coords = CityGeoCatalog.resolveOriginLngLat(trimmedOrigin)
        return LambdaPlanRequest(
            originCity = trimmedOrigin,
            originCoords = coords,
            templeIds = input.selectedTempleIds,
            customPlaces = input.customPlaces,
            startDate = input.startDate.trim(),
            totalDays = input.totalDays,
            templesPerDay = input.templesPerDay,
            totalMembers = input.totalMembers,
            adults = input.adults,
            childrenCount = input.childrenCount,
            seniorsCount = input.seniorsCount,
            maleCount = input.maleCount,
            femaleCount = input.femaleCount,
            ages = input.ages,
            members = input.memberProfiles.map {
                LambdaMemberProfile(
                    memberIndex = it.memberIndex,
                    gender = it.gender,
                    age = it.age,
                    ageCategory = it.ageCategory
                )
            },
            hasSeniors = input.hasSeniors,
            maxBudgetInr = input.maxBudgetInr,
            preferredTransport = input.preferredMode,
            travelPace = input.travelPace,
            accommodationType = input.accommodationType,
            wheelchairOrPalkiNeeded = input.wheelchairOrPalkiNeeded,
            pureVegMealsOnly = input.pureVegMealsOnly,
            includeLocalGuide = input.includeLocalGuide,
            specialNotes = input.specialNotes.trim()
        )
    }

    fun generatePlan() {
        val current = inputState.value
        if (current.selectedTempleIds.isEmpty() && current.customPlaces.isEmpty()) {
            errorMessage.value = "Please select at least 1 temple or add a pilgrimage place."
            return
        }
        viewModelScope.launch {
            isGenerating.value = true
            errorMessage.value = null
            savedTripMessage.value = null
            bookedLegKeys.value = emptySet()

            val request = buildRequestFromInput(current)
            lastSentRequestJson.value = aiPlannerRepository.serializeRequestPretty(request)

            aiPlannerRepository.generatePlan(request).fold(
                onSuccess = { response ->
                    planResponse.value = response
                    originalAiPlan.value = response
                    isPlanCustomized.value = false
                },
                onFailure = { err ->
                    errorMessage.value = err.localizedMessage
                        ?: "Could not reach AWS API. Check your endpoint or tap 'Build Custom Plan Manually'."
                }
            )
            isGenerating.value = false
        }
    }

    fun buildManualDraftPlan() {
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
        val stopRefs = current.selectedTempleIds + current.customPlaces
        if (stopRefs.isEmpty()) {
            errorMessage.value = "Please select at least 1 temple or custom place to plan your trip."
            return
        }
        errorMessage.value = null
        savedTripMessage.value = null
        bookedLegKeys.value = emptySet()

        val origin = current.originCity.trim().ifBlank { "Visakhapatnam" }
        val templeMap = catalog.temples.associateBy { it.id }
        val stayByTemple = catalog.stays.groupBy { it.templeId }
        val pax = current.totalMembers.coerceAtLeast(1)

        // Respect totalDays and templesPerDay
        val chunkedStops = stopRefs.chunked(current.templesPerDay.coerceAtLeast(1))
        val dayCount = maxOf(current.totalDays, chunkedStops.size).coerceIn(1, 14)

        val days = (0 until dayCount).map { dayIdx ->
            val stopsForDay = chunkedStops.getOrElse(dayIdx) { emptyList() }
            val legs = mutableListOf<LambdaTripLeg>()

            if (dayIdx == 0 && stopsForDay.isNotEmpty()) {
                val firstStopId = stopsForDay.first()
                val firstTemple = templeMap[firstStopId]
                val destCity = firstTemple?.city ?: firstStopId.replaceFirstChar { it.uppercase() }
                val matchingTrain = catalog.trains.firstOrNull {
                    it.fromCity.equals(origin, ignoreCase = true) &&
                        it.toCity.equals(destCity, ignoreCase = true)
                }
                val matchingFlight = catalog.flights.firstOrNull {
                    it.fromCity.equals(origin, ignoreCase = true) &&
                        it.toCity.equals(destCity, ignoreCase = true)
                }
                val useFlight = current.preferredMode == "Flight + Cab" && matchingFlight != null
                if (useFlight) {
                    legs += LambdaTripLeg(
                        legType = "FLIGHT",
                        inventoryDocId = matchingFlight.id,
                        title = "${matchingFlight.airline} ${matchingFlight.flightNo}",
                        subtitle = "$origin (${matchingFlight.fromIata}) -> $destCity (${matchingFlight.toIata}) · ${matchingFlight.depTime}",
                        costInr = matchingFlight.fare * pax,
                        durationMins = matchingFlight.durationMins,
                        pilgrimTip = "Seat preference synced for $pax members (${current.maleCount}M / ${current.femaleCount}F)."
                    )
                } else if (matchingTrain != null) {
                    val unitFare = matchingTrain.fares["3A"] ?: matchingTrain.fares.values.firstOrNull() ?: 650
                    legs += LambdaTripLeg(
                        legType = "TRAIN",
                        inventoryDocId = matchingTrain.id,
                        title = "${matchingTrain.trainNo} ${matchingTrain.name}",
                        subtitle = "${matchingTrain.fromCode} -> ${matchingTrain.toCode} · $pax pax · 3A Class",
                        costInr = unitFare * pax,
                        pilgrimTip = if (current.hasSeniors) "Lower berth priority requested for senior citizen." else "Tap Edit to change coach class."
                    )
                } else {
                    legs += LambdaTripLeg(
                        legType = if (current.preferredMode == "Bus") "BUS" else "TRAIN",
                        title = "$origin -> $destCity Transit",
                        subtitle = "${current.preferredMode} · $pax members (${current.maleCount}M, ${current.femaleCount}F)",
                        costInr = 750 * pax,
                        pilgrimTip = "Tap Edit to pick a live train, bus, or flight."
                    )
                }
            }

            stopsForDay.forEachIndexed { sIdx, stopId ->
                val temple = templeMap[stopId]
                val titleName = temple?.name ?: stopId.replaceFirstChar { it.uppercase() }
                val city = temple?.city ?: stopId.replaceFirstChar { it.uppercase() }
                if (dayIdx > 0 && sIdx == 0) {
                    val prevStop = chunkedStops.getOrNull(dayIdx - 1)?.lastOrNull()
                    val prevCity = prevStop?.let { templeMap[it]?.city ?: it } ?: "Previous Stop"
                    legs += LambdaTripLeg(
                        legType = "CAB",
                        title = "Inter-Temple Cab · $prevCity -> $city",
                        subtitle = if (current.hasSeniors || current.wheelchairOrPalkiNeeded) "Innova AC · Comfort & Senior Access" else "Sedan AC · $pax pax",
                        costInr = 1200,
                        pilgrimTip = "Route follows highway corridor. Drag or edit anytime."
                    )
                }

                legs += LambdaTripLeg(
                    legType = "DARSHAN",
                    inventoryDocId = temple?.id ?: stopId,
                    title = titleName,
                    subtitle = "Darshan Pass · $city · $pax devotees",
                    costInr = (temple?.specialDarshanInr ?: 200) * pax,
                    pilgrimTip = buildString {
                        append(temple?.dressCode ?: "Modest traditional attire.")
                        if (current.wheelchairOrPalkiNeeded) append(" Wheelchair/Palki desk assist requested.")
                    }
                )

                val stay = temple?.let { t -> stayByTemple[t.id]?.minByOrNull { it.pricePerNight } }
                if (stay != null && sIdx == stopsForDay.lastIndex) {
                    legs += LambdaTripLeg(
                        legType = "STAY",
                        inventoryDocId = stay.id,
                        title = stay.name,
                        subtitle = "$city · ${current.accommodationType} · $pax pax",
                        costInr = stay.pricePerNight * ((pax + 2) / 3),
                        pilgrimTip = if (current.pureVegMealsOnly) "Pure-veg Satvik meals prioritized." else "Pilgrim stay near shrine."
                    )
                }
            }

            val dayTitle = if (stopsForDay.isNotEmpty()) {
                val names = stopsForDay.map { templeMap[it]?.city ?: it }.distinct()
                names.joinToString(" & ") + " Darshan"
            } else {
                "Local Sightseeing & Return Journey"
            }
            LambdaTripDay(
                dayNumber = dayIdx + 1,
                title = dayTitle,
                legs = legs
            )
        }

        val total = days.sumOf { d -> d.legs.sumOf { it.costInr } }
        val routeOrder = stopRefs.map { templeMap[it]?.city ?: it }

        val draft = LambdaPlanResponse(
            recommendedDates = "${current.startDate.ifBlank { "Flexible" }} (${current.totalDays} Days)",
            dateReason = "${current.travelPace} ${current.totalDays}-day plan · ${current.templesPerDay} temples/day · $pax members (${current.maleCount}M/${current.femaleCount}F).",
            distanceSource = "Manual Draft & Live Road Map",
            optimizedRouteOrder = routeOrder,
            totalEstimatedInr = total,
            maxBudgetInr = current.maxBudgetInr,
            savingsInr = (current.maxBudgetInr - total).coerceAtLeast(0),
            aiDecisions = listOf(
                "Configured for $pax members (ages ${current.ages.joinToString(", ")}) over ${current.totalDays} days.",
                "Up to ${current.templesPerDay} sacred stop(s) scheduled per day under ₹${current.maxBudgetInr} budget."
            ),
            days = days
        )
        planResponse.value = draft
        originalAiPlan.value = null
        isPlanCustomized.value = true
    }

    fun backToWizard() {
        rerouteJob?.cancel()
        planResponse.value = null
        originalAiPlan.value = null
        isPlanCustomized.value = false
        savedTripMessage.value = null
        rerouteStatusMessage.value = null
    }

    fun resetPlanToOriginal() {
        rerouteJob?.cancel()
        val orig = originalAiPlan.value ?: return
        planResponse.value = orig
        isPlanCustomized.value = false
        bookedLegKeys.value = emptySet()
        savedTripMessage.value = null
        rerouteStatusMessage.value = null
    }

    fun moveLegWithinDay(dayIndex: Int, fromIndex: Int, toIndex: Int) {
        var movedTitle = ""
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            val day = days.getOrNull(dayIndex) ?: return@updatePlan plan
            val legs = day.legs.toMutableList()
            if (fromIndex !in legs.indices || toIndex !in legs.indices || fromIndex == toIndex) {
                return@updatePlan plan
            }
            val moved = legs.removeAt(fromIndex)
            movedTitle = moved.title
            legs.add(toIndex, moved)
            days[dayIndex] = day.copy(legs = legs)
            recalculatePlan(plan.copy(days = days))
        }
        if (movedTitle.isNotBlank()) {
            scheduleAwsReroute("Reordered '$movedTitle' within Day ${dayIndex + 1}")
        }
    }

    fun moveLegToDay(fromDayIndex: Int, legIndex: Int, toDayIndex: Int) {
        if (fromDayIndex == toDayIndex) return
        var movedTitle = ""
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            val sourceDay = days.getOrNull(fromDayIndex) ?: return@updatePlan plan
            val targetDay = days.getOrNull(toDayIndex) ?: return@updatePlan plan
            val sourceLegs = sourceDay.legs.toMutableList()
            if (legIndex !in sourceLegs.indices) return@updatePlan plan
            val moved = sourceLegs.removeAt(legIndex)
            movedTitle = moved.title
            days[fromDayIndex] = sourceDay.copy(legs = sourceLegs)
            days[toDayIndex] = targetDay.copy(legs = targetDay.legs + moved)
            recalculatePlan(plan.copy(days = days))
        }
        if (movedTitle.isNotBlank()) {
            scheduleAwsReroute("Moved '$movedTitle' from Day ${fromDayIndex + 1} to Day ${toDayIndex + 1}")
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
        scheduleAwsReroute("Swapped Day ${fromDayIndex + 1} and Day ${toDayIndex + 1}")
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
        scheduleAwsReroute("Updated '${updatedLeg.title}' on Day ${dayIndex + 1}")
    }

    fun addLegToDay(dayIndex: Int, newLeg: LambdaTripLeg) {
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            val day = days.getOrNull(dayIndex) ?: return@updatePlan plan
            days[dayIndex] = day.copy(legs = day.legs + newLeg)
            recalculatePlan(plan.copy(days = days))
        }
        scheduleAwsReroute("Added '${newLeg.title}' to Day ${dayIndex + 1}")
    }

    fun removeLeg(dayIndex: Int, legIndex: Int) {
        var removedTitle = ""
        updatePlan { plan ->
            val days = plan.days.toMutableList()
            val day = days.getOrNull(dayIndex) ?: return@updatePlan plan
            val legs = day.legs.toMutableList()
            if (legIndex !in legs.indices) return@updatePlan plan
            removedTitle = legs.removeAt(legIndex).title
            days[dayIndex] = day.copy(legs = legs)
            recalculatePlan(plan.copy(days = days))
        }
        if (removedTitle.isNotBlank()) {
            scheduleAwsReroute("Removed '$removedTitle' from Day ${dayIndex + 1}")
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

    fun rerouteWithAwsNow(changeSummary: String = "Manual route & cost recalculation") {
        rerouteJob?.cancel()
        rerouteJob = viewModelScope.launch {
            executeAwsReroute(changeSummary)
        }
    }

    private fun scheduleAwsReroute(changeSummary: String) {
        val currentPlan = planResponse.value ?: return
        val req = buildRerouteRequestFromPlan(
            input = inputState.value,
            plan = currentPlan,
            temples = latestCatalogTemples.value,
            changeSummary = changeSummary
        )
        lastRerouteRequestJson.value = aiPlannerRepository.serializeRerouteRequestPretty(req)
        rerouteJob?.cancel()
        rerouteJob = viewModelScope.launch {
            delay(700L)
            executeAwsReroute(changeSummary)
        }
    }

    private suspend fun executeAwsReroute(changeSummary: String) {
        val currentPlan = planResponse.value ?: return
        val currentInput = inputState.value
        val req = buildRerouteRequestFromPlan(
            input = currentInput,
            plan = currentPlan,
            temples = latestCatalogTemples.value,
            changeSummary = changeSummary
        )
        lastRerouteRequestJson.value = aiPlannerRepository.serializeRerouteRequestPretty(req)
        isRerouting.value = true
        rerouteStatusMessage.value = null

        aiPlannerRepository.reroutePlan(req).fold(
            onSuccess = { response ->
                val handlesReroute = response.action.equals("REROUTE_PLAN", ignoreCase = true) ||
                    response.dateReason.contains("reroute", ignoreCase = true) ||
                    response.distanceSource.contains("reroute", ignoreCase = true) ||
                    doesResponseFollowReorderedDays(req, response, latestCatalogTemples.value)
                if (handlesReroute) {
                    planResponse.value = response
                    isPlanCustomized.value = true
                    rerouteStatusMessage.value = "Route, cabs & fares recalculated via AWS API."
                } else {
                    // AWS Lambda has not yet added REROUTE_PLAN day-preservation; keep user's dragged order intact
                    rerouteStatusMessage.value = "Saved your new day order locally. Add 'action == REROUTE_PLAN' in AWS Lambda to recalculate cabs & costs."
                }
            },
            onFailure = { err ->
                rerouteStatusMessage.value = "Kept local reorder (${err.localizedMessage ?: "AWS reroute unavailable"})."
            }
        )
        isRerouting.value = false
    }

    fun buildRerouteRequestFromPlan(
        input: AiPlannerInputState = inputState.value,
        plan: LambdaPlanResponse,
        temples: List<Temple> = latestCatalogTemples.value,
        changeSummary: String = "Reordered stops"
    ): LambdaRerouteRequest {
        val trimmedOrigin = input.originCity.trim().ifBlank { "Visakhapatnam" }
        val templeById = temples.associateBy { it.id.lowercase() }

        val reorderedDays = plan.days.mapIndexed { idx, day ->
            val dayTempleIds = mutableListOf<String>()
            day.legs.forEach { leg ->
                val docId = leg.inventoryDocId?.trim()?.lowercase().orEmpty()
                val isTransit = leg.legType.equals("TRAIN", ignoreCase = true) ||
                    leg.legType.equals("BUS", ignoreCase = true) ||
                    leg.legType.equals("FLIGHT", ignoreCase = true) ||
                    leg.legType.equals("CAB", ignoreCase = true)
                val matched = templeById[docId]
                    ?: if (!isTransit) {
                        temples.firstOrNull { t ->
                            leg.title.contains(t.name, ignoreCase = true) ||
                                leg.title.contains(t.city, ignoreCase = true)
                        }
                    } else null
                if (matched != null && matched.id !in dayTempleIds) {
                    dayTempleIds += matched.id
                }
            }
            LambdaRerouteDayInput(
                dayNumber = idx + 1,
                title = day.title,
                templeIds = dayTempleIds,
                legs = day.legs
            )
        }

        val orderedTempleIds = reorderedDays
            .flatMap { it.templeIds }
            .ifEmpty { input.selectedTempleIds }

        return LambdaRerouteRequest(
            action = "REROUTE_PLAN",
            originCity = trimmedOrigin,
            originCoords = CityGeoCatalog.resolveOriginLngLat(trimmedOrigin),
            templeIds = orderedTempleIds,
            customPlaces = input.customPlaces,
            startDate = input.startDate.trim(),
            totalDays = reorderedDays.size.coerceAtLeast(1),
            templesPerDay = input.templesPerDay,
            totalMembers = input.totalMembers,
            adults = input.adults,
            childrenCount = input.childrenCount,
            seniorsCount = input.seniorsCount,
            maleCount = input.maleCount,
            femaleCount = input.femaleCount,
            ages = input.ages,
            hasSeniors = input.hasSeniors,
            maxBudgetInr = input.maxBudgetInr,
            preferredTransport = input.preferredMode,
            travelPace = input.travelPace,
            accommodationType = input.accommodationType,
            wheelchairOrPalkiNeeded = input.wheelchairOrPalkiNeeded,
            pureVegMealsOnly = input.pureVegMealsOnly,
            changeSummary = changeSummary,
            reorderedDays = reorderedDays
        )
    }

    private fun doesResponseFollowReorderedDays(
        req: LambdaRerouteRequest,
        resp: LambdaPlanResponse,
        temples: List<Temple>
    ): Boolean {
        if (resp.days.size != req.reorderedDays.size) return false
        val templeById = temples.associateBy { it.id.lowercase() }
        return req.reorderedDays.indices.all { i ->
            val expectedIds = req.reorderedDays[i].templeIds
            val actualIds = resp.days[i].legs.mapNotNull { leg ->
                val docId = leg.inventoryDocId?.trim()?.lowercase().orEmpty()
                templeById[docId]?.id
            }.distinct()
            expectedIds == actualIds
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
                adults = input.totalMembers,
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
            val request = buildRequestFromInput(current)
            aiPlannerRepository.saveCompleteYatra(
                uid = uid,
                userName = userName,
                request = request,
                plan = plan
            ).fold(
                onSuccess = {
                    savedTripMessage.value = "Trip plan saved! Use 'Add Trip to Cart & Checkout' to book & pay."
                },
                onFailure = { err ->
                    errorMessage.value = err.localizedMessage ?: "Failed to save Yatra."
                }
            )
            isSavingTrip.value = false
        }
    }

    fun buildCartItemsForCurrentPlan(): Pair<String, List<BookingCartItem>> {
        val plan = planResponse.value ?: return "" to emptyList()
        val current = inputState.value
        val request = buildRequestFromInput(current)
        val tripKey = "YATRA-${abs((uid + request.originCity + plan.recommendedDates).hashCode()) % 900_000 + 100_000}"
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
        val isRerouting: Boolean,
        val planResponse: LambdaPlanResponse?,
        val hasOriginalAiPlan: Boolean,
        val isPlanCustomized: Boolean,
        val errorMessage: String?
    )

    private data class BookingStatusBundle(
        val bookedLegKeys: Set<String>,
        val latestBookedLeg: BookingRecord?,
        val isSavingTrip: Boolean,
        val savedTripMessage: String?,
        val lastSentRequestJson: String,
        val lastRerouteRequestJson: String,
        val rerouteStatusMessage: String?
    )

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
