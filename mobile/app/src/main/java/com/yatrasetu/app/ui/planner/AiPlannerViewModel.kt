package com.yatrasetu.app.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.repository.AiPlannerRepository
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.LambdaPlanRequest
import com.yatrasetu.app.domain.model.LambdaPlanResponse
import com.yatrasetu.app.domain.model.LambdaTripLeg
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.Temple
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AiPlannerInputState(
    val originCity: String = "Visakhapatnam",
    val selectedTempleIds: List<String> = listOf("tirupati", "srikalahasti"),
    val adults: Int = 2,
    val hasSeniors: Boolean = true,
    val maxBudgetInr: Int = 14000
)

data class AiPlannerUiState(
    val temples: List<Temple> = emptyList(),
    val liveCrowdMap: Map<String, LiveCrowd> = emptyMap(),
    val input: AiPlannerInputState = AiPlannerInputState(),
    val isGenerating: Boolean = false,
    val planResponse: LambdaPlanResponse? = null,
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
    private val errorMessage = MutableStateFlow<String?>(null)
    private val bookedLegKeys = MutableStateFlow<Set<String>>(emptySet())
    private val latestBookedLeg = MutableStateFlow<BookingRecord?>(null)
    private val isSavingTrip = MutableStateFlow(false)
    private val savedTripMessage = MutableStateFlow<String?>(null)

    private val asyncStatusFlow = combine(
        isGenerating,
        planResponse,
        errorMessage,
        combine(bookedLegKeys, latestBookedLeg) { keys, leg -> keys to leg },
        combine(isSavingTrip, savedTripMessage) { s, m -> s to m }
    ) { gen, plan, err, legsPair, savePair ->
        AsyncBundle(gen, plan, err, legsPair.first, legsPair.second, savePair.first, savePair.second)
    }

    val uiState: StateFlow<AiPlannerUiState> = combine(
        catalogRepository.observeTemples(),
        catalogRepository.observeLiveCrowdMap(),
        inputState,
        asyncStatusFlow
    ) { temples, crowdMap, input, status ->
        AiPlannerUiState(
            temples = temples,
            liveCrowdMap = crowdMap,
            input = input,
            isGenerating = status.isGenerating,
            planResponse = status.planResponse,
            errorMessage = status.errorMessage,
            bookedLegKeys = status.bookedLegKeys,
            latestBookedLeg = status.latestBookedLeg,
            isSavingTrip = status.isSavingTrip,
            savedTripMessage = status.savedTripMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AiPlannerUiState())

    fun preselectTemples(templeIds: List<String>) {
        if (templeIds.isEmpty()) return
        val cleaned = templeIds.distinct().take(3)
        inputState.update { it.copy(selectedTempleIds = cleaned) }
        planResponse.value = null
        errorMessage.value = null
    }

    fun addTempleOrPreselect(templeId: String) {
        if (templeId.isBlank()) return
        inputState.update { curr ->
            if (templeId in curr.selectedTempleIds) curr
            else if (curr.selectedTempleIds.size >= 3) {
                curr.copy(selectedTempleIds = curr.selectedTempleIds.drop(1) + templeId)
            } else {
                curr.copy(selectedTempleIds = curr.selectedTempleIds + templeId)
            }
        }
    }

    fun setOriginCity(city: String) {
        inputState.update { it.copy(originCity = city) }
    }

    fun toggleTemple(templeId: String) {
        inputState.update { curr ->
            val current = curr.selectedTempleIds
            val updated = when {
                templeId in current -> current.filterNot { it == templeId }
                current.size < 3 -> current + templeId
                else -> current.drop(1) + templeId
            }
            curr.copy(selectedTempleIds = updated)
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
            errorMessage.value = "Please select 2 or 3 temples for AI route optimization."
            return
        }
        viewModelScope.launch {
            isGenerating.value = true
            errorMessage.value = null
            savedTripMessage.value = null
            bookedLegKeys.value = emptySet()

            val request = LambdaPlanRequest(
                originCity = current.originCity,
                originCoords = ORIGIN_COORDS[current.originCity],
                templeIds = current.selectedTempleIds,
                adults = current.adults,
                hasSeniors = current.hasSeniors,
                maxBudgetInr = current.maxBudgetInr
            )
            aiPlannerRepository.generatePlan(request).fold(
                onSuccess = { response ->
                    planResponse.value = response
                },
                onFailure = { err ->
                    errorMessage.value = err.localizedMessage
                        ?: "Could not reach AWS Lambda optimizer. Check network or endpoint settings."
                }
            )
            isGenerating.value = false
        }
    }

    fun backToWizard() {
        planResponse.value = null
        savedTripMessage.value = null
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

    fun saveCompleteYatra() {
        val plan = planResponse.value ?: return
        val current = inputState.value
        if (isSavingTrip.value) return

        viewModelScope.launch {
            isSavingTrip.value = true
            val request = LambdaPlanRequest(
                originCity = current.originCity,
                originCoords = ORIGIN_COORDS[current.originCity],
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
                    val allKeys = buildSet {
                        plan.days.forEach { d ->
                            d.legs.forEachIndexed { idx, _ ->
                                add("d${d.dayNumber}_$idx")
                            }
                        }
                    }
                    bookedLegKeys.value = allKeys
                    savedTripMessage.value = "Complete Yatra & QR passes saved to My Trips!"
                },
                onFailure = { err ->
                    errorMessage.value = err.localizedMessage ?: "Failed to save Yatra."
                }
            )
            isSavingTrip.value = false
        }
    }

    private data class AsyncBundle(
        val isGenerating: Boolean,
        val planResponse: LambdaPlanResponse?,
        val errorMessage: String?,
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
