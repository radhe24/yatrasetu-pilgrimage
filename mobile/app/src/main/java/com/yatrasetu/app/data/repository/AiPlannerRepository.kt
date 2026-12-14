package com.yatrasetu.app.data.repository

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.yatrasetu.app.data.local.PreferencesManager
import com.yatrasetu.app.data.remote.TripPlannerApi
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.LambdaPlanRequest
import com.yatrasetu.app.domain.model.LambdaPlanResponse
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
    private val gson = Gson()

    suspend fun generatePlan(request: LambdaPlanRequest): Result<LambdaPlanResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val endpoint = preferencesManager.lambdaEndpointUrl.first()
                val response = try {
                    tripPlannerApi.planYatra(endpoint, request)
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

        // Also issue passes for legs if user saves the complete Yatra
        plan.days.forEach { day ->
            day.legs.forEach { leg ->
                bookItineraryLeg(
                    uid = uid,
                    userName = userName,
                    travelDate = "${plan.recommendedDates} (Day ${day.dayNumber})".trim(),
                    adults = request.adults,
                    hasSeniors = request.hasSeniors,
                    leg = leg
                )
            }
        }

        return Result.success(trip)
    }
}
