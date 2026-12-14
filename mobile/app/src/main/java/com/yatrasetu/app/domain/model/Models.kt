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

// 6. config/cab_pricing
data class CabPricingConfig(
    val hatchbackPerKm: Int = 13,
    val sedanPerKm: Int = 16,
    val innovaPerKm: Int = 22,
    val shortDriverAllowance: Int = 150,
    val longDriverAllowance: Int = 300
)

// 7. live_crowd/{templeId}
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
            "HEAVY" -> "Heavy Surge · ~${if (waitMins >= 120) "2h+" else "${waitMins}m"} wait"
            "MODERATE" -> "Moderate · ~${waitMins}m wait"
            else -> "Quiet · ~${waitMins}m wait"
        }
}

// 8. users/{uid}
data class CoTraveler(
    val name: String = "",
    val age: Int = 30,
    val isSenior: Boolean = age >= 60
)

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val homeStation: String = "Visakhapatnam (VSKP)",
    val language: String = "en",
    val coTravelers: List<CoTraveler> = emptyList()
)

// 9. bookings/{bookingId}
data class BookingRecord(
    val bookingId: String = "",
    val uid: String = "",
    val userName: String = "",
    val templeId: String = "",
    val serviceType: String = "DARSHAN", // DARSHAN|TRAIN|STAY|CAB|BUS|FLIGHT
    val title: String = "",
    val subtitle: String = "",
    val travelDate: String = "",
    val slotTime: String = "",
    val devoteeCount: Int = 1,
    val hasSeniors: Boolean = false,
    val amountInr: Int = 0,
    val status: String = "CONFIRMED",
    val qrPayload: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// 10. trips/{tripId}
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

// Exact AWS Lambda API Contract
data class LambdaPlanRequest(
    val originCity: String,
    val originCoords: List<Double>? = null, // Optional [lng, lat]
    val templeIds: List<String>,
    val adults: Int,
    val hasSeniors: Boolean,
    val maxBudgetInr: Int
)

data class LambdaPlanResponse(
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
