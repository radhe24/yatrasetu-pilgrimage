package com.yatrasetu.app.domain.model

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val greeting: String
) {
    ENGLISH("en", "English", "Namaste"),
    TELUGU("te", "తెలుగు", "నమస్కారం"),
    HINDI("hi", "हिन्दी", "नमस्ते"),
    TAMIL("ta", "தமிழ்", "வணக்கம்");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class ServiceType(val label: String, val code: String) {
    DARSHAN("Temple Darshan", "DARSHAN"),
    TRAIN("Trains", "TRAIN"),
    STAY("Stays & Dharamshalas", "STAY"),
    CAB("Inter-Temple Cabs", "CAB"),
    BUS("Buses", "BUS"),
    FLIGHT("Flights", "FLIGHT");

    companion object {
        fun fromCode(code: String): ServiceType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DARSHAN
    }
}

// 1. temples/{templeId}
data class Temple(
    val id: String = "",
    val name: String = "",
    val city: String = "",
    val state: String = "",
    val hubStation: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val darshanTimings: String = "",
    val dressCode: String = "",
    val capacity: Int = 1000,
    val specialDarshanInr: Int = 300,
    val dailySlotsAvailable: Int = 500,
    val imageUrl: String = "",
    val description: String = "",
    val crowdForecast: Map<String, String> = emptyMap()
)

// 1b. temples/{templeId}/time_slots/{slotId} (managed live by CCTV Admin Console & booked by Mobile)
data class TempleTimeSlot(
    val id: String = "",
    val label: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val capacity: Int = 200,
    val bookedCount: Int = 0,
    val checkedInCount: Int = 0,
    val status: String = "Open" // Open | Filling Fast | Full | Closed
) {
    val remainingSeats: Int
        get() = (capacity - bookedCount).coerceAtLeast(0)

    val isClosedOrFull: Boolean
        get() = status.equals("Closed", ignoreCase = true) ||
            status.equals("Full", ignoreCase = true) ||
            remainingSeats <= 0

    val timeRangeLabel: String
        get() = if (startTime.isNotBlank() && endTime.isNotBlank()) {
            "$startTime – $endTime · $label"
        } else {
            label
        }
}

// 2. trains/{trainId}
data class Train(
    val id: String = "",
    val trainNo: String = "",
    val name: String = "",
    val fromCity: String = "",
    val fromCode: String = "",
    val toCity: String = "",
    val toCode: String = "",
    val depTime: String = "",
    val arrTime: String = "",
    val duration: String = "",
    val runDays: List<String> = emptyList(),
    val fares: Map<String, Int> = emptyMap(),
    val seatsLeft: Map<String, Int> = emptyMap()
)

// 3. buses/{busId}
data class Bus(
    val id: String = "",
    val operator: String = "",
    val busType: String = "",
    val fromCity: String = "",
    val toCity: String = "",
    val depTime: String = "",
    val arrTime: String = "",
    val durationHrs: Double = 0.0,
    val fare: Int = 0,
    val seatsLeft: Int = 0
)

// 4. flights/{flightId}
data class Flight(
    val id: String = "",
    val airline: String = "",
    val flightNo: String = "",
    val fromCity: String = "",
    val fromIata: String = "",
    val toCity: String = "",
    val toIata: String = "",
    val depTime: String = "",
    val arrTime: String = "",
    val durationMins: Int = 0,
    val fare: Int = 0,
    val stops: Int = 0
)

// 5. stays/{stayId}
data class Stay(
    val id: String = "",
    val templeId: String = "",
    val city: String = "",
    val name: String = "",
    val category: String = "DHARAMSHALA", // "DHARAMSHALA" | "BUDGET_HOTEL"
    val distanceToTempleM: Int = 350,
    val pricePerNight: Int = 500,
    val pureVeg: Boolean = true,
    val seniorFriendly: Boolean = true,
    val rating: Double = 4.5,
    val roomsAvailable: Int = 12
)

// 6. guides/{guideId}
data class PilgrimGuide(
    val id: String = "",
    val name: String = "",
    val templeId: String = "",
    val city: String = "",
    val languages: List<String> = emptyList(),
    val experienceYrs: Int = 5,
    val specialty: String = "",
    val feeInr: Int = 500,
    val rating: Double = 4.8,
    val verified: Boolean = true
)

// 7. config/cab_pricing
data class CabPricingConfig(
    val hatchbackPerKm: Int = 13,
    val sedanPerKm: Int = 16,
    val innovaPerKm: Int = 22,
    val shortDriverAllowance: Int = 150,
    val longDriverAllowance: Int = 300
)

// 8. live_crowd/{templeId}
data class LiveCrowd(
    val templeId: String = "",
    val inCount: Int = 0,
    val outCount: Int = 0,
    val netInside: Int = 0,
    val capacity: Int = 1000,
    val waitMins: Int = 18,
    val status: String = "LOW", // "LOW" | "MODERATE" | "HEAVY"
    val updatedAt: Long = 0L
) {
    val occupancyFraction: Float
        get() = (netInside.toFloat() / capacity.coerceAtLeast(1)).coerceIn(0f, 1f)

    val occupancyPercent: Int
        get() = (occupancyFraction * 100).toInt()

    val badgeLabel: String
        get() = when (status.uppercase()) {
            "HEAVY" -> "High Crowd"
            "MODERATE" -> "Medium Crowd"
            else -> "Low Crowd"
        }

    val detailedLabel: String
        get() = when (status.uppercase()) {
            "HEAVY" -> "High Crowd · ~${if (waitMins >= 120) "2h+" else "${waitMins}m"} wait"
            "MODERATE" -> "Medium Crowd · ~${waitMins}m wait"
            else -> "Low Crowd · ~${waitMins}m wait"
        }
}

// 9. users/{uid}
data class CoTraveler(
    val name: String = "",
    val age: Int = 30,
    val isSenior: Boolean = age >= 60
)

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val phoneNumber: String = "",
    val age: Int = 0,
    val emergencyContact: String = "",
    val homeStation: String = "Visakhapatnam (VSKP)",
    val language: String = "en",
    val role: String = "PILGRIM", // PILGRIM | TEMPLE_ADMIN | SECURITY_STAFF
    val coTravelers: List<CoTraveler> = emptyList()
)

// 10. bookings/{bookingId}
data class BookingRecord(
    val bookingId: String = "",
    val uid: String = "",
    val userName: String = "",
    val templeId: String = "",
    val serviceType: String = "DARSHAN", // DARSHAN|TRAIN|STAY|CAB|BUS|FLIGHT|GUIDE
    val title: String = "",
    val subtitle: String = "",
    val travelDate: String = "",
    val slotTime: String = "",
    val devoteeCount: Int = 1,
    val hasSeniors: Boolean = false,
    val amountInr: Int = 0,
    val status: String = "CONFIRMED",
    val qrPayload: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val liveStage: String = "",
    val otpCode: String = "",
    val assignedPartner: String = "",
    val etaLabel: String = "",
    val paymentStatus: String = "PAID", // UNPAID_PENDING | PAID | FREE | CANCELLED
    val paymentId: String = "",
    val upiAppUsed: String = "",
    val paidToNumber: String = "",
    val travelersJson: String = "",
    val serviceMetadataJson: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val baseFareInr: Int = 0,
    val taxesAndFeesInr: Int = 0,
    val refundAmountInr: Int = 0,
    val cancellationFeeInr: Int = 0,
    val refundPercent: Int = 0,
    val cancellationReason: String = "",
    val cancellationPolicyTier: String = "",
    val canceledAt: Long = 0L,
    val refundStatus: String = "" // "" | REFUND_INITIATED | NO_REFUND | CANCELLED_UNPAID
) {
    val isCanceled: Boolean
        get() = status.equals("CANCELLED", ignoreCase = true) ||
            status.equals("CANCELED", ignoreCase = true) ||
            paymentStatus.equals("CANCELLED", ignoreCase = true) ||
            refundStatus.equals("REFUND_INITIATED", ignoreCase = true)

    val isCompleted: Boolean
        get() = status.equals("COMPLETED", ignoreCase = true) ||
            status.equals("PAST", ignoreCase = true) ||
            liveStage.equals("COMPLETED", ignoreCase = true)

    val isPaymentPending: Boolean
        get() = !isCanceled &&
            (paymentStatus.equals("UNPAID_PENDING", ignoreCase = true) ||
                status.equals("PENDING_PAYMENT", ignoreCase = true))

    val isPaidOrFree: Boolean
        get() = amountInr <= 0 ||
            paymentStatus.equals("PAID", ignoreCase = true) ||
            paymentStatus.equals("FREE", ignoreCase = true) ||
            !isPaymentPending

    val isQrUnlocked: Boolean
        get() = !isCanceled && !isPaymentPending

    val isLiveActive: Boolean
        get() = !isCanceled && !isCompleted

    val effectiveStage: String
        get() = when {
            isCanceled -> "CANCELLED"
            isPaymentPending -> "PAYMENT_PENDING"
            isCompleted -> "COMPLETED"
            liveStage.isNotBlank() -> liveStage.uppercase()
            serviceType.equals("CAB", ignoreCase = true) -> "DRIVER_ASSIGNED"
            serviceType.equals("STAY", ignoreCase = true) -> "CHECKIN_READY"
            serviceType.equals("TRAIN", ignoreCase = true) ||
                serviceType.equals("BUS", ignoreCase = true) ||
                serviceType.equals("FLIGHT", ignoreCase = true) -> "TICKET_CONFIRMED"
            else -> "PASS_ACTIVE"
        }

    val stageDisplayLabel: String
        get() = when (effectiveStage) {
            "PAYMENT_PENDING" -> "PAYMENT PENDING"
            "DRIVER_ASSIGNED" -> "DRIVER EN ROUTE"
            "DRIVER_ARRIVED" -> "CAB ARRIVED · SHARE OTP"
            "IN_PROGRESS" -> "RIDE IN PROGRESS"
            "TICKET_CONFIRMED" -> "TICKET CONFIRMED"
            "BOARDING_OPEN" -> "BOARDING NOW"
            "CHECKIN_READY" -> "CHECK-IN READY"
            "CHECKED_IN" -> "CHECKED IN"
            "PASS_ACTIVE" -> "PASS ACTIVE"
            "AT_GATE" -> "AT GATE / VERIFIED"
            "COMPLETED" -> "COMPLETED"
            "CANCELLED" -> "CANCELED"
            else -> status.uppercase()
        }

    val stageProgress: Float
        get() = when (effectiveStage) {
            "PAYMENT_PENDING" -> 0.15f
            "DRIVER_ASSIGNED", "TICKET_CONFIRMED", "CHECKIN_READY", "PASS_ACTIVE" -> 0.34f
            "DRIVER_ARRIVED", "BOARDING_OPEN", "AT_GATE" -> 0.66f
            "IN_PROGRESS", "CHECKED_IN" -> 0.85f
            "COMPLETED" -> 1.0f
            else -> 0.25f
        }

    val nextStageActionLabel: String?
        get() = when (effectiveStage) {
            "DRIVER_ASSIGNED" -> "Driver Arrived"
            "DRIVER_ARRIVED" -> "Start Ride"
            "IN_PROGRESS" -> "Complete Ride"
            "TICKET_CONFIRMED" -> "Start Boarding"
            "BOARDING_OPEN" -> "Boarded · On Trip"
            "CHECKIN_READY" -> "Check In Now"
            "CHECKED_IN" -> "Complete Stay"
            "PASS_ACTIVE" -> "Check In at Gate"
            "AT_GATE" -> "Mark Completed"
            else -> null
        }

    val effectiveOtpCode: String
        get() = otpCode.ifBlank {
            val digits = kotlin.math.abs(bookingId.hashCode()) % 9000 + 1000
            when (serviceType.uppercase()) {
                "CAB" -> "OTP $digits"
                "STAY" -> "PIN $digits"
                "TRAIN", "BUS", "FLIGHT" -> "PNR ${bookingId.takeLast(4).uppercase()}${(digits % 90 + 10)}"
                else -> "GATE $digits"
            }
        }
}

// 10b. Booking Cart, Travelers & Payment Checkout Sync Models
data class TravelerInfo(
    val fullName: String = "",
    val age: Int = 30,
    val gender: String = "Male", // Male | Female | Other
    val idType: String = "Aadhaar", // Aadhaar | PAN | Passport | Driving License
    val idNumber: String = "",
    val seatOrBerthPref: String = "Any" // Lower Berth | Window | Aisle | Any
)

data class BookingCartItem(
    val itemId: String = "",
    val uid: String = "",
    val templeId: String = "",
    val serviceType: String = "DARSHAN",
    val title: String = "",
    val subtitle: String = "",
    val travelDate: String = "",
    val slotTime: String = "",
    val quantity: Int = 1,
    val hasSeniors: Boolean = false,
    val unitPriceInr: Int = 0,
    val totalPriceInr: Int = 0,
    val serviceDetails: Map<String, String> = emptyMap(),
    val sourceTripId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class PaymentTransaction(
    val paymentId: String = "",
    val uid: String = "",
    val bookingIds: List<String> = emptyList(),
    val baseFareInr: Int = 0,
    val taxesAndFeesInr: Int = 0,
    val totalAmountInr: Int = 0,
    val payeeNumber: String = "9381254685",
    val upiId: String = "9381254685@ybl",
    val upiAppSelected: String = "PhonePe",
    val status: String = "PENDING_TIMER", // PENDING_TIMER | REDIRECTED | PAID | EXPIRED | FAILED
    val txnRef: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val expiresAtEpoch: Long = 0L,
    val paidAtEpoch: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

// 11. trips/{tripId}
data class TripRecord(
    val tripId: String = "",
    val uid: String = "",
    val originCity: String = "",
    val templeIds: List<String> = emptyList(),
    val recommendedDates: String = "",
    val dateReason: String = "",
    val distanceSource: String = "",
    val optimizedRouteOrder: List<String> = emptyList(),
    val totalEstimatedInr: Int = 0,
    val maxBudgetInr: Int = 0,
    val savingsInr: Int = 0,
    val aiDecisions: List<String> = emptyList(),
    val daysJson: String = "",
    val status: String = "PLANNED",
    val createdAt: Long = System.currentTimeMillis()
)

// 12. community_posts/{postId}
data class CommunityComment(
    val id: String = "",
    val authorName: String = "",
    val text: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class CommunityPost(
    val postId: String = "",
    val uid: String = "",
    val authorName: String = "",
    val templeTag: String = "",
    val content: String = "",
    val likesCount: Int = 0,
    val likedByUids: List<String> = emptyList(),
    val comments: List<CommunityComment> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

// 13. Live Temple Alerts (derived from live_crowd + security_alerts)
data class CrowdAlertItem(
    val id: String = "",
    val templeName: String = "",
    val severity: String = "Info", // Critical | Warning | Info
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

// 14. help_requests/{requestId} (synced to temple security_alerts for CCTV Admin Console)
data class HelpRequestRecord(
    val requestId: String = "",
    val uid: String = "",
    val userName: String = "",
    val templeId: String = "",
    val templeName: String = "",
    val category: String = "Medical / Ambulance",
    val locationNote: String = "",
    val description: String = "",
    val status: String = "Active", // Active | Acknowledged | Resolved
    val createdAt: Long = System.currentTimeMillis()
)

// Exact AWS Lambda API Contract
data class LambdaMemberProfile(
    val memberIndex: Int = 1,
    val gender: String = "Male", // "Male" | "Female" | "Other"
    val age: Int = 30,
    val ageCategory: String = "Adult" // "Child" | "Adult" | "Senior"
)

data class LambdaPlanRequest(
    val action: String = "PLAN_TRIP",
    val originCity: String,
    val originCoords: List<Double>? = null, // Optional [lng, lat]
    val templeIds: List<String>,
    val customPlaces: List<String> = emptyList(),
    val startDate: String = "",
    val totalDays: Int = 3,
    val templesPerDay: Int = 2,
    val totalMembers: Int = 2,
    val adults: Int = 2,
    val childrenCount: Int = 0,
    val seniorsCount: Int = 0,
    val maleCount: Int = 1,
    val femaleCount: Int = 1,
    val ages: List<Int> = emptyList(),
    val members: List<LambdaMemberProfile> = emptyList(),
    val hasSeniors: Boolean = false,
    val maxBudgetInr: Int,
    val preferredTransport: String = "Smart Mix",
    val travelPace: String = "Relaxed",
    val accommodationType: String = "Standard Family",
    val wheelchairOrPalkiNeeded: Boolean = false,
    val pureVegMealsOnly: Boolean = true,
    val includeLocalGuide: Boolean = false,
    val specialNotes: String = ""
)

data class LambdaRerouteDayInput(
    val dayNumber: Int,
    val title: String,
    val templeIds: List<String> = emptyList(),
    val legs: List<LambdaTripLeg> = emptyList()
)

data class LambdaRerouteRequest(
    val action: String = "REROUTE_PLAN",
    val originCity: String,
    val originCoords: List<Double>? = null,
    val templeIds: List<String>,
    val customPlaces: List<String> = emptyList(),
    val startDate: String = "",
    val totalDays: Int = 3,
    val templesPerDay: Int = 2,
    val totalMembers: Int = 2,
    val adults: Int = 2,
    val childrenCount: Int = 0,
    val seniorsCount: Int = 0,
    val maleCount: Int = 1,
    val femaleCount: Int = 1,
    val ages: List<Int> = emptyList(),
    val hasSeniors: Boolean = false,
    val maxBudgetInr: Int,
    val preferredTransport: String = "Smart Mix",
    val travelPace: String = "Relaxed",
    val accommodationType: String = "Standard Family",
    val wheelchairOrPalkiNeeded: Boolean = false,
    val pureVegMealsOnly: Boolean = true,
    val changeSummary: String = "",
    val reorderedDays: List<LambdaRerouteDayInput> = emptyList()
)

data class LambdaPlanResponse(
    val action: String? = null,
    val recommendedDates: String = "",
    val dateReason: String = "",
    val distanceSource: String = "",
    val optimizedRouteOrder: List<String> = emptyList(),
    val totalEstimatedInr: Int = 0,
    val maxBudgetInr: Int = 0,
    val savingsInr: Int = 0,
    val aiDecisions: List<String> = emptyList(),
    val days: List<LambdaTripDay> = emptyList(),
    val error: String? = null
)

data class LambdaTripDay(
    val dayNumber: Int = 1,
    val title: String = "",
    val legs: List<LambdaTripLeg> = emptyList()
)

data class LambdaTripLeg(
    val legType: String = "", // TRAIN | BUS | FLIGHT | CAB | DARSHAN | STAY
    val inventoryDocId: String? = null,
    val title: String = "",
    val subtitle: String = "",
    val costInr: Int = 0,
    val distanceKm: Double? = null,
    val durationMins: Int? = null,
    val pilgrimTip: String = ""
)

/**
 * Role-based access control (RBAC) & visitor presence privacy policy helper (R4).
 * Ensures only TEMPLE_ADMIN and SECURITY_STAFF can inspect aggregate telemetry or manage alerts,
 * and strips any PII / biometric fields from presence payloads.
 */
object RolePermissions {
    val VALID_ROLES: List<String> = listOf("PILGRIM", "TEMPLE_ADMIN", "SECURITY_STAFF")
    private val FORBIDDEN_PRESENCE_PII_KEYS = setOf(
        "visitorName", "visitorUid", "faceEncoding", "phone", "phoneNumber",
        "email", "imageUrl", "aadhaar", "idNumber", "macAddress", "deviceId"
    )

    fun normalizeRole(role: String?): String {
        val upper = role?.trim()?.uppercase().orEmpty()
        return if (upper in VALID_ROLES) upper else "PILGRIM"
    }

    fun canViewAdminTelemetry(role: String?): Boolean {
        val norm = normalizeRole(role)
        return norm == "TEMPLE_ADMIN" || norm == "SECURITY_STAFF"
    }

    fun canManageSecurityAlerts(role: String?): Boolean {
        val norm = normalizeRole(role)
        return norm == "TEMPLE_ADMIN" || norm == "SECURITY_STAFF"
    }

    fun canExportPresenceData(role: String?): Boolean {
        return normalizeRole(role) == "TEMPLE_ADMIN"
    }

    fun sanitizePresencePayload(raw: Map<String, Any?>): Map<String, Any?> {
        return raw.filterKeys { key -> key !in FORBIDDEN_PRESENCE_PII_KEYS }
    }

    fun anonymizeIdentity(uid: String, realName: String, incognitoEnabled: Boolean): String {
        if (!incognitoEnabled) return realName
        val suffix = uid.takeLast(4).ifBlank { "ANON" }.uppercase()
        return "Anonymous Pilgrim #$suffix"
    }

    fun maskEmail(email: String, incognitoEnabled: Boolean): String {
        return if (incognitoEnabled) "hidden@incognito.pilgrim" else email
    }
}

data class CircuitPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationDays: Int,
    val startingInr: Int,
    val templeIds: List<String>,
    val badge: String,
    val imageUrl: String
)
