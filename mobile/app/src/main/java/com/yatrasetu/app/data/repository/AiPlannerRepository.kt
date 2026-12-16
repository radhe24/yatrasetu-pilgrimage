package com.yatrasetu.app.data.repository

import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.yatrasetu.app.data.local.PreferencesManager
import com.yatrasetu.app.data.remote.TripPlannerApi
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.LambdaPlanRequest
import com.yatrasetu.app.domain.model.LambdaPlanResponse
import com.yatrasetu.app.domain.model.LambdaRerouteRequest
import com.yatrasetu.app.domain.model.LambdaTripLeg
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.TripRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import kotlin.math.abs

class AiPlannerRepository(
    private val tripPlannerApi: TripPlannerApi,
    private val preferencesManager: PreferencesManager,
    private val bookingRepository: BookingRepository
) {
    private val gson = GsonBuilder().create()
    private val prettyGson = GsonBuilder().setPrettyPrinting().create()

    suspend fun generatePlan(request: LambdaPlanRequest): Result<LambdaPlanResponse> =
        executePlannerCall { endpoint -> tripPlannerApi.planYatra(endpoint, request) }

    suspend fun reroutePlan(request: LambdaRerouteRequest): Result<LambdaPlanResponse> =
        executePlannerCall { endpoint -> tripPlannerApi.rerouteYatra(endpoint, request) }

    private suspend fun executePlannerCall(
        call: suspend (String) -> LambdaPlanResponse
    ): Result<LambdaPlanResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = preferencesManager.lambdaEndpointUrl.first()
            val response = try {
                call(endpoint)
            } catch (httpEx: HttpException) {
                val rawBody = runCatching { httpEx.response()?.errorBody()?.string() }.getOrNull()
                val serverMsg = extractServerErrorMessage(rawBody)
                val code = httpEx.code()
                val hint = if (code == 500 || code == 504) {
                    " (Check AWS Lambda timeout ≥15s & CloudWatch logs)"
                } else {
                    ""
                }
                error("AWS API HTTP $code: ${serverMsg ?: httpEx.message()}$hint")
            }
            if (!response.error.isNullOrBlank()) {
                error(response.error)
            }
            if (response.days.isEmpty()) {
                error("Optimizer returned an empty itinerary. Please adjust temples or budget and retry.")
            }
            response
        }
    }

    private fun extractServerErrorMessage(rawBody: String?): String? {
        if (rawBody.isNullOrBlank()) return null
        return runCatching {
            val obj = JsonParser.parseString(rawBody).asJsonObject
            when {
                obj.has("error") && !obj.get("error").isJsonNull -> obj.get("error").asString
                obj.has("message") && !obj.get("message").isJsonNull -> obj.get("message").asString
                else -> rawBody.take(160)
            }
        }.getOrNull() ?: rawBody.take(160)
    }

    suspend fun bookItineraryLeg(
        uid: String,
        userName: String,
        travelDate: String,
        adults: Int,
        hasSeniors: Boolean,
        leg: LambdaTripLeg
    ): Result<BookingRecord> {
        val serviceType = ServiceType.fromCode(leg.legType)
        return bookingRepository.createBooking(
            uid = uid,
            userName = userName,
            templeId = leg.inventoryDocId.orEmpty(),
            serviceType = serviceType,
            title = leg.title,
            subtitle = leg.subtitle,
            travelDate = travelDate.ifBlank { "Flexible Dates" },
            slotTime = leg.durationMins?.let { "${it}m leg" } ?: "Scheduled",
            devoteeCount = adults,
            hasSeniors = hasSeniors,
            amountInr = leg.costInr
        )
    }

    suspend fun advanceBookingStage(current: BookingRecord): Result<BookingRecord> =
        bookingRepository.advanceBookingStage(current)

    suspend fun cancelBooking(bookingId: String): Result<Unit> =
        bookingRepository.cancelBooking(bookingId)

    suspend fun saveCompleteYatra(
        uid: String,
        userName: String,
        request: LambdaPlanRequest,
        plan: LambdaPlanResponse
    ): Result<TripRecord> {
        val now = System.currentTimeMillis()
        val suffix = (abs((uid + request.originCity + now).hashCode()) % 900_000 + 100_000).toString()
        val tripId = "YATRA-$suffix"

        val trip = TripRecord(
            tripId = tripId,
            uid = uid,
            originCity = request.originCity,
            templeIds = request.templeIds,
            recommendedDates = plan.recommendedDates,
            dateReason = plan.dateReason,
            distanceSource = plan.distanceSource,
            optimizedRouteOrder = plan.optimizedRouteOrder,
            totalEstimatedInr = plan.totalEstimatedInr,
            maxBudgetInr = plan.maxBudgetInr,
            savingsInr = plan.savingsInr,
            aiDecisions = plan.aiDecisions,
            daysJson = gson.toJson(plan.days),
            status = "PLANNED",
            createdAt = now
        )

        val saveTripResult = bookingRepository.saveTripRecord(trip)
        if (saveTripResult.isFailure) {
            return Result.failure(saveTripResult.exceptionOrNull() ?: Exception("Failed to save trip."))
        }

        return Result.success(trip)
    }

    fun serializeRequestPretty(request: LambdaPlanRequest): String =
        prettyGson.toJson(request)

    fun serializeRerouteRequestPretty(request: LambdaRerouteRequest): String =
        prettyGson.toJson(request)

    fun buildCartItemsFromPlan(
        uid: String,
        tripId: String,
        request: LambdaPlanRequest,
        plan: LambdaPlanResponse
    ): List<com.yatrasetu.app.domain.model.BookingCartItem> {
        val now = System.currentTimeMillis()
        val pax = maxOf(request.totalMembers, request.adults).coerceAtLeast(1)
        val items = mutableListOf<com.yatrasetu.app.domain.model.BookingCartItem>()
        plan.days.forEach { day ->
            day.legs.forEachIndexed { legIdx, leg ->
                val svc = ServiceType.fromCode(leg.legType)
                val unit = (leg.costInr / pax).coerceAtLeast(0)
                val defaults = defaultDetailsForLeg(svc, request, day.dayNumber, leg)
                items += com.yatrasetu.app.domain.model.BookingCartItem(
                    itemId = "TRIP-${tripId.takeLast(6)}-D${day.dayNumber}-$legIdx",
                    uid = uid,
                    templeId = leg.inventoryDocId.orEmpty(),
                    serviceType = svc.code,
                    title = leg.title,
                    subtitle = leg.subtitle,
                    travelDate = "${plan.recommendedDates} · Day ${day.dayNumber}".trim(),
                    slotTime = leg.durationMins?.let { "${it}m leg" } ?: "Scheduled",
                    quantity = pax,
                    hasSeniors = request.hasSeniors,
                    unitPriceInr = unit,
                    totalPriceInr = leg.costInr.coerceAtLeast(0),
                    serviceDetails = defaults,
                    sourceTripId = tripId,
                    createdAt = now + (day.dayNumber * 10L) + legIdx
                )
            }
        }
        return items
    }

    private fun defaultDetailsForLeg(
        svc: ServiceType,
        request: LambdaPlanRequest,
        dayNumber: Int,
        leg: LambdaTripLeg
    ): Map<String, String> = when (svc) {
        ServiceType.TRAIN -> mapOf(
            "Boarding Station" to request.originCity,
            "Class" to "3A (AC 3 Tier)",
            "Quota" to if (request.hasSeniors) "Senior Citizen" else "General",
            "Berth Preference" to if (request.hasSeniors) "Lower Berth" else "Side Lower"
        )
        ServiceType.FLIGHT -> mapOf(
            "Cabin" to "Economy",
            "Baggage" to "15 kg Check-in + 7 kg Cabin",
            "Meal" to "Satvik / Veg Meal",
            "Seat" to "Window"
        )
        ServiceType.BUS -> mapOf(
            "Boarding Point" to "${request.originCity} Main Bus Terminal",
            "Deck" to if (request.hasSeniors) "Lower Sleeper" else "AC Seater Window",
            "Amenities" to "Charging Point · Live GPS"
        )
        ServiceType.STAY -> mapOf(
            "Room Type" to "Deluxe Family AC Room",
            "Check-in" to "12:00 PM (Day $dayNumber)",
            "Preference" to "Pure Veg · Early Check-in"
        )
        ServiceType.CAB -> mapOf(
            "Pickup" to "${request.originCity} / Previous Stop",
            "Drop" to leg.title,
            "Vehicle" to if (request.hasSeniors) "Innova / Sedan AC" else "Sedan AC"
        )
        ServiceType.DARSHAN -> mapOf(
            "Darshan Queue" to if (request.hasSeniors) "Senior Priority Queue" else "Special Entry",
            "Prasadam" to "1 Laddu Box Included",
            "Note" to leg.pilgrimTip.ifBlank { "Carry Govt Photo ID" }
        )
    }
}
