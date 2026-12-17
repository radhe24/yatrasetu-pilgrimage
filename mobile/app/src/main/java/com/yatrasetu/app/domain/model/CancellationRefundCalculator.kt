package com.yatrasetu.app.domain.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

data class RefundSlabTier(
    val id: String,
    val windowLabel: String,
    val refundPercentLabel: String,
    val description: String,
    val isCurrentTier: Boolean
)

data class CancellationRefundQuote(
    val bookingId: String,
    val paidAmountInr: Int,
    val refundPercent: Int,
    val cancellationFeeInr: Int,
    val refundAmountInr: Int,
    val hoursRemaining: Double,
    val timeRemainingLabel: String,
    val policyTierLabel: String,
    val refundStatusCode: String, // REFUND_INITIATED | NO_REFUND | CANCELLED_UNPAID
    val refundTimelineNote: String,
    val serviceReleaseNote: String,
    val slabBreakdown: List<RefundSlabTier>
)

object CancellationRefundCalculator {

    private const val GRACE_WINDOW_MS = 30L * 60L * 1000L

    fun computeQuote(
        booking: BookingRecord,
        nowMillis: Long = System.currentTimeMillis()
    ): CancellationRefundQuote {
        val svc = ServiceType.fromCode(booking.serviceType)
        val serviceNote = when (svc) {
            ServiceType.DARSHAN -> "Your temple darshan slot & headcount will be released immediately back to the live queue."
            ServiceType.TRAIN -> "PNR berth allocation will be canceled and seat returned to railway quota."
            ServiceType.BUS -> "Reserved bus seat will be released immediately for waiting pilgrims."
            ServiceType.FLIGHT -> "Airline e-ticket sector cancellation & PNR release will be processed."
            ServiceType.STAY -> "Room allocation will be freed and stay host notified automatically."
            ServiceType.CAB -> "Assigned captain dispatch will be canceled with instant intimation."
        }

        val targetEpoch = estimateTravelEpochMillis(booking.travelDate, booking.slotTime, nowMillis)
        val rawHoursRemaining = if (targetEpoch != null) {
            (targetEpoch - nowMillis) / 3_600_000.0
        } else {
            72.0 // Flexible / undated future trip defaults safely to 48+ hr slab
        }
        val hoursRemaining = rawHoursRemaining.coerceAtLeast(0.0)
        val timeLabel = formatRemainingTime(rawHoursRemaining)

        // Unpaid / Free bookings incur zero fee and zero refund
        if (booking.amountInr <= 0 || booking.isPaymentPending) {
            return CancellationRefundQuote(
                bookingId = booking.bookingId,
                paidAmountInr = 0,
                refundPercent = 100,
                cancellationFeeInr = 0,
                refundAmountInr = 0,
                hoursRemaining = hoursRemaining,
                timeRemainingLabel = timeLabel,
                policyTierLabel = if (booking.isPaymentPending) {
                    "Unpaid Pending Booking · Free Cancel"
                } else {
                    "Free Entry Pass · No Charge"
                },
                refundStatusCode = "CANCELLED_UNPAID",
                refundTimelineNote = if (booking.isPaymentPending) {
                    "No UPI payment was captured; canceling releases your reservation immediately with ₹0 charge."
                } else {
                    "This was a free pilgrim booking; no fee applies."
                },
                serviceReleaseNote = serviceNote,
                slabBreakdown = buildSlabBreakdown(activeTierId = "FREE")
            )
        }

        val paid = booking.amountInr.coerceAtLeast(0)
        val withinGrace = booking.createdAt in 1L..nowMillis &&
            (nowMillis - booking.createdAt) <= GRACE_WINDOW_MS &&
            hoursRemaining >= 2.0

        val (tierId, tierLabel, refundPct) = when {
            withinGrace -> Triple(
                "GRACE",
                "Instant Grace Window (≤30 mins of booking)",
                100
            )
            hoursRemaining >= 48.0 -> Triple(
                "48H_PLUS",
                "Early Cancellation (48+ hrs before schedule)",
                90
            )
            hoursRemaining >= 24.0 -> Triple(
                "24H_48H",
                "Standard Cancellation (24–48 hrs before schedule)",
                75
            )
            hoursRemaining >= 4.0 -> Triple(
                "4H_24H",
                "Same-Day Cancellation (4–24 hrs before schedule)",
                50
            )
            else -> Triple(
                "UNDER_4H",
                "Last-Minute Cancellation (<4 hrs / post-start)",
                0
            )
        }

        val fee = when (refundPct) {
            100 -> 0
            0 -> paid
            else -> {
                val pctFee = (paid * ((100 - refundPct) / 100.0)).roundToInt()
                if (paid >= 50) maxOf(pctFee, 20).coerceAtMost(paid) else pctFee.coerceIn(0, paid)
            }
        }
        val refund = (paid - fee).coerceAtLeast(0)
        val statusCode = if (refund > 0) "REFUND_INITIATED" else "NO_REFUND"
        val timelineNote = when {
            refund > 0 && booking.upiAppUsed.isNotBlank() ->
                "₹$refund will be credited back via ${booking.upiAppUsed} within 2–4 hours."
            refund > 0 ->
                "₹$refund refund initiated to your original payment source (2–4 hours)."
            else ->
                "No refund is applicable within 4 hours of scheduled time; your slot will still be released."
        }

        return CancellationRefundQuote(
            bookingId = booking.bookingId,
            paidAmountInr = paid,
            refundPercent = refundPct,
            cancellationFeeInr = fee,
            refundAmountInr = refund,
            hoursRemaining = hoursRemaining,
            timeRemainingLabel = timeLabel,
            policyTierLabel = tierLabel,
            refundStatusCode = statusCode,
            refundTimelineNote = timelineNote,
            serviceReleaseNote = serviceNote,
            slabBreakdown = buildSlabBreakdown(activeTierId = tierId)
        )
    }

    fun estimateTravelEpochMillis(
        travelDate: String,
        slotTime: String,
        nowMillis: Long
    ): Long? {
        val rawDate = travelDate.trim()
        val rawSlot = slotTime.trim()

        if (rawDate.contains("Now", ignoreCase = true) || rawSlot.contains("Now", ignoreCase = true)) {
            return nowMillis + (15L * 60_000L)
        }

        val baseCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val resolvedDayCal: Calendar? = when {
            rawDate.startsWith("Today", ignoreCase = true) -> baseCal.clone() as Calendar
            rawDate.startsWith("Tomorrow", ignoreCase = true) -> (baseCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, 1)
            }
            else -> parseDateToken(rawDate, baseCal)
        }

        val targetCal = resolvedDayCal ?: return null
        val (hour, minute) = parseSlotStartHourMinute(rawSlot) ?: (9 to 0)
        targetCal.set(Calendar.HOUR_OF_DAY, hour)
        targetCal.set(Calendar.MINUTE, minute)
        targetCal.set(Calendar.SECOND, 0)
        targetCal.set(Calendar.MILLISECOND, 0)
        return targetCal.timeInMillis
    }

    private fun parseDateToken(rawDate: String, referenceCal: Calendar): Calendar? {
        // Handle multi-day strings like "2026-12-20 - 2026-12-22 · Day 2"
        val clean = rawDate
            .substringBefore("·")
            .substringBefore(" - ")
            .trim()
        if (clean.isBlank() || clean.contains("Flexible", ignoreCase = true)) return null

        val patternsWithYear = listOf(
            "yyyy-MM-dd",
            "dd MMM yyyy",
            "d MMM yyyy",
            "MMM dd, yyyy",
            "MMM d, yyyy",
            "dd/MM/yyyy",
            "dd-MM-yyyy"
        )
        for (pattern in patternsWithYear) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(clean)
            }.getOrNull()
            if (parsed != null) {
                return Calendar.getInstance().apply { time = parsed }
            }
        }

        val patternsNoYear = listOf("EEE, dd MMM", "dd MMM", "d MMM", "MMM dd", "MMM d")
        for (pattern in patternsNoYear) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(clean)
            }.getOrNull()
            if (parsed != null) {
                val cal = Calendar.getInstance().apply { time = parsed }
                cal.set(Calendar.YEAR, referenceCal.get(Calendar.YEAR))
                // Handle Dec -> Jan year rollover
                if (cal.timeInMillis < referenceCal.timeInMillis - (180L * 86_400_000L)) {
                    cal.add(Calendar.YEAR, 1)
                }
                return cal
            }
        }
        return null
    }

    private fun parseSlotStartHourMinute(slotTime: String): Pair<Int, Int>? {
        val regex = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)?""", RegexOption.IGNORE_CASE)
        val match = regex.find(slotTime) ?: return when {
            slotTime.contains("Morning", ignoreCase = true) -> 6 to 0
            slotTime.contains("Afternoon", ignoreCase = true) || slotTime.contains("Midday", ignoreCase = true) -> 12 to 0
            slotTime.contains("Evening", ignoreCase = true) -> 17 to 30
            slotTime.contains("Night", ignoreCase = true) -> 20 to 0
            else -> null
        }
        var hr = match.groupValues[1].toIntOrNull() ?: return null
        val min = match.groupValues[2].toIntOrNull() ?: 0
        val amPm = match.groupValues[3].uppercase()
        if (amPm == "PM" && hr in 1..11) hr += 12
        if (amPm == "AM" && hr == 12) hr = 0
        return hr.coerceIn(0, 23) to min.coerceIn(0, 59)
    }

    private fun formatRemainingTime(rawHours: Double): String {
        if (rawHours <= 0.0) return "Schedule time passed / active"
        val totalMins = (rawHours * 60.0).roundToInt().coerceAtLeast(1)
        val days = totalMins / (24 * 60)
        val hrs = (totalMins % (24 * 60)) / 60
        val mins = totalMins % 60
        return when {
            days > 0 -> "$days day${if (days > 1) "s" else ""} ${hrs}h left before start"
            hrs > 0 -> "${hrs}h ${mins}m left before start"
            else -> "${mins}m left before start"
        }
    }

    private fun buildSlabBreakdown(activeTierId: String): List<RefundSlabTier> {
        if (activeTierId == "FREE") {
            return listOf(
                RefundSlabTier(
                    id = "FREE",
                    windowLabel = "Free / Unpaid Reservation",
                    refundPercentLabel = "₹0 Fee",
                    description = "Instant release with zero deduction",
                    isCurrentTier = true
                )
            )
        }
        return listOf(
            RefundSlabTier(
                id = "GRACE",
                windowLabel = "≤ 30 mins after booking",
                refundPercentLabel = "100% Refund",
                description = "Full refund if canceled at least 2 hrs before start",
                isCurrentTier = activeTierId == "GRACE"
            ),
            RefundSlabTier(
                id = "48H_PLUS",
                windowLabel = "48+ hrs before start",
                refundPercentLabel = "90% Refund",
                description = "10% standard processing deduction",
                isCurrentTier = activeTierId == "48H_PLUS"
            ),
            RefundSlabTier(
                id = "24H_48H",
                windowLabel = "24 – 48 hrs before start",
                refundPercentLabel = "75% Refund",
                description = "25% cancellation fee applies",
                isCurrentTier = activeTierId == "24H_48H"
            ),
            RefundSlabTier(
                id = "4H_24H",
                windowLabel = "4 – 24 hrs before start",
                refundPercentLabel = "50% Refund",
                description = "50% same-day cancellation fee applies",
                isCurrentTier = activeTierId == "4H_24H"
            ),
            RefundSlabTier(
                id = "UNDER_4H",
                windowLabel = "Less than 4 hrs / active",
                refundPercentLabel = "0% Refund",
                description = "Non-refundable window; slot released cleanly",
                isCurrentTier = activeTierId == "UNDER_4H"
            )
        )
    }
}
