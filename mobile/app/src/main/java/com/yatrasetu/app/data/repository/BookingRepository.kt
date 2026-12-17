package com.yatrasetu.app.data.repository

import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.domain.model.BookingCartItem
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.CancellationRefundCalculator
import com.yatrasetu.app.domain.model.CancellationRefundQuote
import com.yatrasetu.app.domain.model.PaymentTransaction
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.TravelerInfo
import com.yatrasetu.app.domain.model.TripRecord
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.roundToInt

class BookingRepository {
    companion object {
        const val MERCHANT_UPI_NUMBER = "9381254685"
        const val MERCHANT_UPI_ID = "9381254685@ybl"
        const val PAYMENT_TIMER_DURATION_MS = 5L * 60L * 1000L // 5 minutes
    }

    init {
        AppConfig.ensureFirestorePersistence()
    }

    private val db get() = Firebase.firestore
    private val gson = Gson()

    // Optimistic local state merged with live Firestore snapshots for zero-lag real-time UI
    private val localBookingsById = MutableStateFlow<Map<String, BookingRecord>>(emptyMap())
    private val localTripsById = MutableStateFlow<Map<String, TripRecord>>(emptyMap())
    private val localPaymentsById = MutableStateFlow<Map<String, PaymentTransaction>>(emptyMap())

    fun observeUserBookings(uid: String): Flow<List<BookingRecord>> {
        if (uid.isBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())
        val remoteFlow = callbackFlow {
            val reg = db.collection("bookings")
                .whereEqualTo("uid", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents
                        ?.mapNotNull { it.toBookingRecord() }
                        .orEmpty()
                    trySend(list)
                }
            awaitClose { reg.remove() }
        }
        return combine(remoteFlow, localBookingsById) { remote, local ->
            val merged = linkedMapOf<String, BookingRecord>()
            remote.forEach { merged[it.bookingId] = it }
            local.values.filter { it.uid == uid }.forEach { localItem ->
                val existing = merged[localItem.bookingId]
                if (existing == null || localItem.isCanceled || localItem.isCompleted ||
                    stageRank(localItem.effectiveStage) >= stageRank(existing.effectiveStage) ||
                    (localItem.isPaidOrFree && existing.isPaymentPending)
                ) {
                    merged[localItem.bookingId] = localItem
                }
            }
            merged.values.sortedByDescending { it.createdAt }
        }
    }

    fun observeUserPayments(uid: String): Flow<List<PaymentTransaction>> {
        if (uid.isBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())
        val remoteFlow = callbackFlow {
            val reg = db.collection("payments")
                .whereEqualTo("uid", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents
                        ?.mapNotNull { it.toPaymentTransaction() }
                        .orEmpty()
                    trySend(list)
                }
            awaitClose { reg.remove() }
        }
        return combine(remoteFlow, localPaymentsById) { remote, local ->
            val merged = linkedMapOf<String, PaymentTransaction>()
            remote.forEach { merged[it.paymentId] = it }
            local.values.filter { it.uid == uid }.forEach { localPay ->
                val existing = merged[localPay.paymentId]
                if (existing == null || paymentRank(localPay.status) >= paymentRank(existing.status)) {
                    merged[localPay.paymentId] = localPay
                }
            }
            merged.values.sortedByDescending { it.createdAt }
        }
    }

    fun observeUserTrips(uid: String): Flow<List<TripRecord>> {
        if (uid.isBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())
        val remoteFlow = callbackFlow {
            val reg = db.collection("trips")
                .whereEqualTo("uid", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents
                        ?.mapNotNull { it.toTripRecord() }
                        .orEmpty()
                    trySend(list)
                }
            awaitClose { reg.remove() }
        }
        return combine(remoteFlow, localTripsById) { remote, local ->
            val merged = linkedMapOf<String, TripRecord>()
            remote.forEach { merged[it.tripId] = it }
            local.values.filter { it.uid == uid }.forEach { merged[it.tripId] = it }
            merged.values.sortedByDescending { it.createdAt }
        }
    }

    data class CheckoutSessionCreated(
        val payment: PaymentTransaction,
        val bookings: List<BookingRecord>
    )

    suspend fun createCheckoutSession(
        uid: String,
        fallbackUserName: String,
        items: List<BookingCartItem>,
        travelers: List<TravelerInfo>,
        serviceMetadataByItemId: Map<String, Map<String, String>>,
        contactPhone: String,
        contactEmail: String,
        selectedUpiApp: String
    ): Result<CheckoutSessionCreated> = runCatching {
        require(items.isNotEmpty()) { "Cart is empty. Add at least one service to checkout." }

        val now = System.currentTimeMillis()
        val payHash = abs((uid + now + items.sumOf { it.totalPriceInr }).hashCode())
        val paySuffix = (payHash % 900_000 + 100_000).toString()
        val paymentId = "PAY-$paySuffix"

        val baseFareTotal = items.sumOf { it.totalPriceInr.coerceAtLeast(0) }
        val taxesAndFeesTotal = if (baseFareTotal > 0) {
            (baseFareTotal * 0.03).roundToInt().coerceIn(18, 240)
        } else {
            0
        }
        val grandTotal = baseFareTotal + taxesAndFeesTotal
        val isFreeBooking = grandTotal <= 0

        val primaryTravelerName = travelers.firstOrNull()?.fullName?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: fallbackUserName.ifBlank { "Traveler" }
        val travelersJson = gson.toJson(travelers)

        val records = items.mapIndexed { idx, item ->
            val service = ServiceType.fromCode(item.serviceType)
            val hashVal = abs((uid + item.title + idx + now).hashCode())
            val suffix = (hashVal % 900_000 + 100_000).toString()
            val bookingId = "YS-${service.code.take(3)}-$suffix"
            val otpDigits = (hashVal % 9000 + 1000).toString()

            val mergedMeta = buildMap {
                putAll(item.serviceDetails)
                serviceMetadataByItemId[item.itemId]?.let { putAll(it) }
            }
            val metaJson = gson.toJson(mergedMeta)

            val (initialStage, otpCode, partner, eta) = buildInitialTracking(
                serviceType = service,
                hashVal = hashVal,
                suffix = suffix,
                otpDigits = otpDigits,
                slotTime = item.slotTime,
                hasSeniors = item.hasSeniors || travelers.any { it.age >= 60 },
                serviceMeta = mergedMeta
            )

            val itemFeeShare = if (baseFareTotal > 0 && idx == 0) taxesAndFeesTotal else 0
            val itemTotalAmount = item.totalPriceInr + itemFeeShare
            val qrPayload =
                "PILGRIM|ID:$bookingId|PAY:$paymentId|SVC:${service.code}|T:${item.templeId.ifBlank { "ANY" }}|OTP:$otpCode|DT:${item.travelDate}|PAX:${item.quantity}|AMT:$itemTotalAmount"

            BookingRecord(
                bookingId = bookingId,
                uid = uid,
                userName = primaryTravelerName,
                templeId = item.templeId,
                serviceType = service.code,
                title = item.title,
                subtitle = item.subtitle,
                travelDate = item.travelDate,
                slotTime = item.slotTime,
                devoteeCount = travelers.size.coerceAtLeast(item.quantity),
                hasSeniors = item.hasSeniors || travelers.any { it.age >= 60 },
                amountInr = itemTotalAmount,
                status = if (isFreeBooking) "CONFIRMED" else "PENDING_PAYMENT",
                qrPayload = qrPayload,
                createdAt = now + idx,
                liveStage = if (isFreeBooking) initialStage else "PAYMENT_PENDING",
                otpCode = otpCode,
                assignedPartner = partner,
                etaLabel = if (isFreeBooking) eta else "Awaiting UPI Payment (05:00)",
                paymentStatus = if (isFreeBooking) "FREE" else "UNPAID_PENDING",
                paymentId = paymentId,
                upiAppUsed = if (isFreeBooking) "Free Pass" else selectedUpiApp,
                paidToNumber = if (isFreeBooking) "" else MERCHANT_UPI_NUMBER,
                travelersJson = travelersJson,
                serviceMetadataJson = metaJson,
                contactPhone = contactPhone,
                contactEmail = contactEmail,
                baseFareInr = item.totalPriceInr,
                taxesAndFeesInr = itemFeeShare
            )
        }

        val payment = PaymentTransaction(
            paymentId = paymentId,
            uid = uid,
            bookingIds = records.map { it.bookingId },
            baseFareInr = baseFareTotal,
            taxesAndFeesInr = taxesAndFeesTotal,
            totalAmountInr = grandTotal,
            payeeNumber = MERCHANT_UPI_NUMBER,
            upiId = MERCHANT_UPI_ID,
            upiAppSelected = if (isFreeBooking) "Free Pass" else selectedUpiApp,
            status = if (isFreeBooking) "PAID" else "PENDING_TIMER",
            txnRef = if (isFreeBooking) "FREE-$paySuffix" else "",
            contactPhone = contactPhone,
            contactEmail = contactEmail,
            expiresAtEpoch = now + PAYMENT_TIMER_DURATION_MS,
            paidAtEpoch = if (isFreeBooking) now else 0L,
            createdAt = now
        )

        persistPayment(payment)
        records.forEach { record ->
            saveBookingRecord(record).getOrThrow()
            if (isFreeBooking) {
                syncTempleDarshanTicketToDb(record)
            }
        }

        CheckoutSessionCreated(payment = payment, bookings = records)
    }

    suspend fun markPaymentRedirected(
        payment: PaymentTransaction,
        upiAppName: String
    ): PaymentTransaction {
        val updated = payment.copy(
            upiAppSelected = upiAppName,
            status = if (payment.status == "PAID") "PAID" else "REDIRECTED"
        )
        persistPayment(updated)
        return updated
    }

    suspend fun markPaymentFailed(
        payment: PaymentTransaction,
        upiAppName: String,
        statusLabel: String
    ): PaymentTransaction {
        val updated = payment.copy(
            upiAppSelected = upiAppName,
            status = if (statusLabel == "PENDING") "PENDING_BANK" else "FAILED"
        )
        persistPayment(updated)
        return updated
    }

    suspend fun completePaymentTransaction(
        payment: PaymentTransaction,
        bookings: List<BookingRecord>,
        upiAppName: String,
        utrOrRef: String = ""
    ): Result<CheckoutSessionCreated> = runCatching {
        val now = System.currentTimeMillis()
        val resolvedRef = utrOrRef.trim().ifBlank {
            "UPI${abs((payment.paymentId + now).hashCode()) % 900_000_000 + 100_000_000}"
        }
        val paidPayment = payment.copy(
            upiAppSelected = upiAppName,
            payeeNumber = MERCHANT_UPI_NUMBER,
            upiId = MERCHANT_UPI_ID,
            status = "PAID",
            txnRef = resolvedRef,
            paidAtEpoch = now
        )

        val updatedBookings = bookings.map { record ->
            val service = ServiceType.fromCode(record.serviceType)
            val hashVal = abs((record.bookingId + now).hashCode())
            val suffix = (hashVal % 900_000 + 100_000).toString()
            val otpDigits = (hashVal % 9000 + 1000).toString()
            val (confirmedStage, _, _, eta) = buildInitialTracking(
                serviceType = service,
                hashVal = hashVal,
                suffix = suffix,
                otpDigits = otpDigits,
                slotTime = record.slotTime,
                hasSeniors = record.hasSeniors,
                serviceMeta = emptyMap()
            )
            record.copy(
                status = "CONFIRMED",
                paymentStatus = "PAID",
                upiAppUsed = upiAppName,
                paidToNumber = MERCHANT_UPI_NUMBER,
                liveStage = confirmedStage,
                etaLabel = eta
            )
        }

        persistPayment(paidPayment)
        updatedBookings.forEach { record ->
            saveBookingRecord(record).getOrThrow()
            syncTempleDarshanTicketToDb(record)
        }

        // Mirror latest payment summary on users/{uid} so DB stays synced regardless of rule propagation
        val userPaySync = db.collection("users").document(payment.uid)
            .set(
                mapOf(
                    "lastPaymentId" to paidPayment.paymentId,
                    "lastPaymentStatus" to "PAID",
                    "lastPaymentAmountInr" to paidPayment.totalAmountInr,
                    "lastPayeeNumber" to MERCHANT_UPI_NUMBER,
                    "lastPaymentTxnRef" to resolvedRef,
                    "lastPaidAt" to now
                ),
                SetOptions.merge()
            )
        withTimeoutOrNull(2_500L) { userPaySync.await() }

        CheckoutSessionCreated(payment = paidPayment, bookings = updatedBookings)
    }

    suspend fun markPaymentExpired(
        payment: PaymentTransaction,
        bookings: List<BookingRecord>
    ) {
        val expiredPayment = payment.copy(status = "EXPIRED")
        persistPayment(expiredPayment)
        bookings.forEach { b ->
            val cancelled = b.copy(
                status = "CANCELLED",
                paymentStatus = "EXPIRED",
                liveStage = "CANCELLED",
                etaLabel = "Session timed out (05:00)"
            )
            saveBookingRecord(cancelled)
        }
    }

    suspend fun createBooking(
        uid: String,
        userName: String,
        templeId: String,
        serviceType: ServiceType,
        title: String,
        subtitle: String,
        travelDate: String,
        slotTime: String,
        devoteeCount: Int,
        hasSeniors: Boolean,
        amountInr: Int
    ): Result<BookingRecord> = runCatching {
        val now = System.currentTimeMillis()
        val hashVal = abs((uid + title + now).hashCode())
        val suffix = (hashVal % 900_000 + 100_000).toString()
        val bookingId = "YS-${serviceType.code.take(3)}-$suffix"
        val otpDigits = (hashVal % 9000 + 1000).toString()

        val (initialStage, otpCode, partner, eta) = buildInitialTracking(
            serviceType = serviceType,
            hashVal = hashVal,
            suffix = suffix,
            otpDigits = otpDigits,
            slotTime = slotTime,
            hasSeniors = hasSeniors,
            serviceMeta = emptyMap()
        )

        val qrPayload =
            "PILGRIM|ID:$bookingId|SVC:${serviceType.code}|T:${templeId.ifBlank { "ANY" }}|OTP:$otpCode|DT:$travelDate|PAX:$devoteeCount|AMT:$amountInr"

        val record = BookingRecord(
            bookingId = bookingId,
            uid = uid,
            userName = userName.ifBlank { "Traveler" },
            templeId = templeId,
            serviceType = serviceType.code,
            title = title,
            subtitle = subtitle,
            travelDate = travelDate,
            slotTime = slotTime,
            devoteeCount = devoteeCount,
            hasSeniors = hasSeniors,
            amountInr = amountInr,
            status = "CONFIRMED",
            qrPayload = qrPayload,
            createdAt = now,
            liveStage = initialStage,
            otpCode = otpCode,
            assignedPartner = partner,
            etaLabel = eta,
            paymentStatus = if (amountInr <= 0) "FREE" else "PAID",
            baseFareInr = amountInr,
            taxesAndFeesInr = 0
        )

        saveBookingRecord(record).getOrThrow()
        record
    }

    suspend fun saveBookingRecord(record: BookingRecord): Result<Unit> = runCatching {
        localBookingsById.update { it + (record.bookingId to record) }
        val writeTask = db.collection("bookings").document(record.bookingId)
            .set(
                mapOf(
                    "bookingId" to record.bookingId,
                    "uid" to record.uid,
                    "userName" to record.userName,
                    "templeId" to record.templeId,
                    "serviceType" to record.serviceType,
                    "title" to record.title,
                    "subtitle" to record.subtitle,
                    "travelDate" to record.travelDate,
                    "slotTime" to record.slotTime,
                    "devoteeCount" to record.devoteeCount,
                    "hasSeniors" to record.hasSeniors,
                    "amountInr" to record.amountInr,
                    "status" to record.status,
                    "qrPayload" to record.qrPayload,
                    "createdAt" to record.createdAt,
                    "liveStage" to record.liveStage,
                    "otpCode" to record.otpCode,
                    "assignedPartner" to record.assignedPartner,
                    "etaLabel" to record.etaLabel,
                    "paymentStatus" to record.paymentStatus,
                    "paymentId" to record.paymentId,
                    "upiAppUsed" to record.upiAppUsed,
                    "paidToNumber" to record.paidToNumber,
                    "travelersJson" to record.travelersJson,
                    "serviceMetadataJson" to record.serviceMetadataJson,
                    "contactPhone" to record.contactPhone,
                    "contactEmail" to record.contactEmail,
                    "baseFareInr" to record.baseFareInr,
                    "taxesAndFeesInr" to record.taxesAndFeesInr,
                    "refundAmountInr" to record.refundAmountInr,
                    "cancellationFeeInr" to record.cancellationFeeInr,
                    "refundPercent" to record.refundPercent,
                    "cancellationReason" to record.cancellationReason,
                    "cancellationPolicyTier" to record.cancellationPolicyTier,
                    "canceledAt" to record.canceledAt,
                    "refundStatus" to record.refundStatus
                ),
                SetOptions.merge()
            )
        withTimeoutOrNull(2_500L) { writeTask.await() }
    }

    private suspend fun persistPayment(payment: PaymentTransaction) {
        localPaymentsById.update { it + (payment.paymentId to payment) }
        val task = db.collection("payments").document(payment.paymentId)
            .set(
                mapOf(
                    "paymentId" to payment.paymentId,
                    "uid" to payment.uid,
                    "bookingIds" to payment.bookingIds,
                    "baseFareInr" to payment.baseFareInr,
                    "taxesAndFeesInr" to payment.taxesAndFeesInr,
                    "totalAmountInr" to payment.totalAmountInr,
                    "payeeNumber" to payment.payeeNumber,
                    "upiId" to payment.upiId,
                    "upiAppSelected" to payment.upiAppSelected,
                    "status" to payment.status,
                    "txnRef" to payment.txnRef,
                    "contactPhone" to payment.contactPhone,
                    "contactEmail" to payment.contactEmail,
                    "expiresAtEpoch" to payment.expiresAtEpoch,
                    "paidAtEpoch" to payment.paidAtEpoch,
                    "createdAt" to payment.createdAt
                ),
                SetOptions.merge()
            )
        withTimeoutOrNull(2_500L) { task.await() }
    }

    suspend fun advanceBookingStage(current: BookingRecord): Result<BookingRecord> = runCatching {
        if (current.isPaymentPending) return@runCatching current
        val (nextStage, nextStatus, nextEta) = when (current.effectiveStage) {
            "DRIVER_ASSIGNED" -> Triple("DRIVER_ARRIVED", "CONFIRMED", "Captain at pickup · Share ${current.effectiveOtpCode}")
            "DRIVER_ARRIVED" -> Triple("IN_PROGRESS", "CONFIRMED", "On trip · Live GPS active")
            "IN_PROGRESS" -> Triple("COMPLETED", "COMPLETED", "Ride completed")
            "TICKET_CONFIRMED" -> Triple("BOARDING_OPEN", "CONFIRMED", "Boarding open now")
            "BOARDING_OPEN" -> Triple("COMPLETED", "COMPLETED", "Journey completed")
            "CHECKIN_READY" -> Triple("CHECKED_IN", "CONFIRMED", "Room checked in")
            "CHECKED_IN" -> Triple("COMPLETED", "COMPLETED", "Stay completed")
            "PASS_ACTIVE" -> Triple("AT_GATE", "CONFIRMED", "QR verified at gate")
            "AT_GATE" -> Triple("COMPLETED", "COMPLETED", "Completed")
            else -> Triple("COMPLETED", "COMPLETED", "Completed")
        }

        val updated = current.copy(
            liveStage = nextStage,
            status = nextStatus,
            etaLabel = nextEta
        )
        localBookingsById.update { it + (updated.bookingId to updated) }
        val writeTask = db.collection("bookings").document(updated.bookingId)
            .set(
                mapOf(
                    "liveStage" to updated.liveStage,
                    "status" to updated.status,
                    "etaLabel" to updated.etaLabel
                ),
                SetOptions.merge()
            )
        withTimeoutOrNull(2_500L) { writeTask.await() }
        if (updated.serviceType.equals("DARSHAN", ignoreCase = true) && updated.templeId.isNotBlank()) {
            val nextTicketStatus = when (updated.liveStage) {
                "AT_GATE" -> "Checked-In"
                "COMPLETED" -> "Exited"
                else -> null
            }
            if (nextTicketStatus != null) {
                syncTempleTicketStatusToDb(updated.templeId, updated.bookingId, nextTicketStatus)
            }
        }
        updated
    }

    suspend fun findBookingById(bookingId: String): BookingRecord? {
        if (bookingId.isBlank()) return null
        return localBookingsById.value[bookingId] ?: withTimeoutOrNull(2_500L) {
            db.collection("bookings").document(bookingId).get().await().toBookingRecord()
        }
    }

    suspend fun cancelBookingWithRefund(
        bookingId: String,
        quote: CancellationRefundQuote,
        reason: String = "User requested cancellation"
    ): Result<BookingRecord> = runCatching {
        val now = System.currentTimeMillis()
        val existingRecord = findBookingById(bookingId)
            ?: error("Booking $bookingId not found.")

        val resolvedEta = if (quote.refundAmountInr > 0) {
            "Canceled · Refund ₹${quote.refundAmountInr} (${quote.refundPercent}%)"
        } else if (quote.paidAmountInr > 0) {
            "Canceled · No refund (<4h rule)"
        } else {
            "Canceled"
        }

        val updatedRecord = existingRecord.copy(
            status = "CANCELLED",
            paymentStatus = "CANCELLED",
            liveStage = "CANCELLED",
            etaLabel = resolvedEta,
            refundAmountInr = quote.refundAmountInr,
            cancellationFeeInr = quote.cancellationFeeInr,
            refundPercent = quote.refundPercent,
            cancellationReason = reason.trim().ifBlank { "User requested cancellation" },
            cancellationPolicyTier = quote.policyTierLabel,
            canceledAt = now,
            refundStatus = quote.refundStatusCode
        )

        localBookingsById.update { it + (bookingId to updatedRecord) }

        val writeTask = db.collection("bookings").document(bookingId)
            .set(
                mapOf(
                    "status" to updatedRecord.status,
                    "paymentStatus" to updatedRecord.paymentStatus,
                    "liveStage" to updatedRecord.liveStage,
                    "etaLabel" to updatedRecord.etaLabel,
                    "refundAmountInr" to updatedRecord.refundAmountInr,
                    "cancellationFeeInr" to updatedRecord.cancellationFeeInr,
                    "refundPercent" to updatedRecord.refundPercent,
                    "cancellationReason" to updatedRecord.cancellationReason,
                    "cancellationPolicyTier" to updatedRecord.cancellationPolicyTier,
                    "canceledAt" to updatedRecord.canceledAt,
                    "refundStatus" to updatedRecord.refundStatus
                ),
                SetOptions.merge()
            )
        withTimeoutOrNull(2_500L) { writeTask.await() }

        if (existingRecord.paymentId.isNotBlank()) {
            val payRefundTask = db.collection("payments").document(existingRecord.paymentId)
                .set(
                    mapOf(
                        "refundStatus" to quote.refundStatusCode,
                        "lastRefundBookingId" to bookingId,
                        "lastRefundAmountInr" to quote.refundAmountInr,
                        "lastCancellationFeeInr" to quote.cancellationFeeInr,
                        "refundUpdatedAt" to now
                    ),
                    SetOptions.merge()
                )
            withTimeoutOrNull(2_500L) { payRefundTask.await() }
        }

        if (existingRecord.uid.isNotBlank()) {
            val userRefundTask = db.collection("users").document(existingRecord.uid)
                .set(
                    mapOf(
                        "lastRefundBookingId" to bookingId,
                        "lastRefundAmountInr" to quote.refundAmountInr,
                        "lastRefundStatus" to quote.refundStatusCode,
                        "lastRefundAt" to now
                    ),
                    SetOptions.merge()
                )
            withTimeoutOrNull(2_500L) { userRefundTask.await() }
        }

        if (existingRecord.serviceType.equals("DARSHAN", ignoreCase = true) &&
            existingRecord.templeId.isNotBlank()
        ) {
            cancelTempleDarshanTicketInDb(existingRecord.templeId, bookingId)
        }

        updatedRecord
    }

    suspend fun cancelBooking(bookingId: String): Result<Unit> = runCatching {
        val existing = findBookingById(bookingId)
            ?: error("Booking $bookingId not found.")
        val quote = CancellationRefundCalculator.computeQuote(existing)
        cancelBookingWithRefund(bookingId, quote, "User requested cancellation").getOrThrow()
        Unit
    }

    /**
     * Atomically writes to `temples/{templeId}/tickets/{bookingId}` and increments
     * `temples/{templeId}/time_slots/{slotId}.bookedCount` so the CCTV VMS Console
     * displays live booked counts per slot and all Mobile tickets immediately.
     */
    private suspend fun syncTempleDarshanTicketToDb(record: BookingRecord) {
        if (!record.serviceType.equals("DARSHAN", ignoreCase = true) || record.templeId.isBlank()) return
        val templeId = record.templeId
        val partySize = record.devoteeCount.coerceAtLeast(1)

        val metaMap = parseMetaMap(record.serviceMetadataJson)
        var resolvedSlotId = metaMap["slotId"].orEmpty()
        var resolvedSlotLabel = metaMap["slotLabel"].orEmpty().ifBlank { record.slotTime }

        runCatching {
            val slotsCol = db.collection("temples").document(templeId).collection("time_slots")
            if (resolvedSlotId.isBlank()) {
                val slotsSnap = withTimeoutOrNull(2_500L) {
                    slotsCol.orderBy("startTime", Query.Direction.ASCENDING).get().await()
                }
                val docs = slotsSnap?.documents.orEmpty()
                val match = docs.firstOrNull { d ->
                    val lbl = d.getString("label").orEmpty()
                    val st = d.getString("startTime").orEmpty()
                    record.slotTime.contains(lbl, ignoreCase = true) ||
                        (st.isNotBlank() && record.slotTime.contains(st))
                } ?: docs.firstOrNull { d ->
                    val st = d.getString("status").orEmpty()
                    !st.equals("Closed", ignoreCase = true) && !st.equals("Full", ignoreCase = true)
                } ?: docs.firstOrNull()

                if (match != null) {
                    resolvedSlotId = match.id
                    resolvedSlotLabel = match.getString("label").orEmpty().ifBlank { resolvedSlotLabel }
                } else {
                    resolvedSlotId = "slot_morning"
                    resolvedSlotLabel = resolvedSlotLabel.ifBlank { "Morning Suprabhata Darshan" }
                }
            }

            val slotRef = slotsCol.document(resolvedSlotId)
            val ticketRef = db.collection("temples").document(templeId)
                .collection("tickets").document(record.bookingId)

            val txTask = db.runTransaction { tx ->
                val existingTicket = tx.get(ticketRef)
                if (existingTicket.exists()) return@runTransaction

                val slotSnap = tx.get(slotRef)
                if (slotSnap.exists()) {
                    val booked = (slotSnap.getLong("bookedCount") ?: 0L).toInt()
                    val cap = (slotSnap.getLong("capacity") ?: 200L).toInt().coerceAtLeast(1)
                    val curStatus = slotSnap.getString("status") ?: "Open"
                    val nextBooked = booked + partySize
                    val nextStatus = when {
                        curStatus.equals("Closed", ignoreCase = true) -> "Closed"
                        nextBooked >= cap -> "Full"
                        nextBooked >= (cap * 0.8).toInt() -> "Filling Fast"
                        curStatus.equals("Full", ignoreCase = true) -> "Open"
                        else -> curStatus
                    }
                    tx.update(
                        slotRef,
                        mapOf(
                            "bookedCount" to nextBooked,
                            "status" to nextStatus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    if (resolvedSlotLabel.isBlank()) {
                        resolvedSlotLabel = slotSnap.getString("label") ?: resolvedSlotId
                    }
                } else {
                    // Create DB slot entry cleanly if none existed yet for this temple
                    tx.set(
                        slotRef,
                        mapOf(
                            "id" to resolvedSlotId,
                            "label" to resolvedSlotLabel.ifBlank { "Darshan Slot" },
                            "startTime" to "06:00",
                            "endTime" to "09:00",
                            "capacity" to 200,
                            "bookedCount" to partySize,
                            "checkedInCount" to 0,
                            "status" to "Open",
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                }

                val pilgrimName = record.userName.ifBlank { "Mobile Pilgrim" }.take(180)
                tx.set(
                    ticketRef,
                    mapOf(
                        "ticketCode" to record.bookingId,
                        "pilgrimName" to pilgrimName,
                        "phone" to record.contactPhone.take(40),
                        "partySize" to partySize,
                        "slotId" to resolvedSlotId,
                        "slotLabel" to resolvedSlotLabel.take(180),
                        "bookingId" to record.bookingId,
                        "source" to "Mobile App",
                        "status" to "Booked",
                        "createdAtMs" to System.currentTimeMillis(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
            }
            withTimeoutOrNull(3_000L) { txTask.await() }
        }
    }

    private suspend fun syncTempleTicketStatusToDb(
        templeId: String,
        ticketId: String,
        nextStatus: String
    ) {
        runCatching {
            val ticketRef = db.collection("temples").document(templeId).collection("tickets").document(ticketId)
            val txTask = db.runTransaction { tx ->
                val tSnap = tx.get(ticketRef)
                if (!tSnap.exists()) return@runTransaction
                val currentStatus = tSnap.getString("status") ?: "Booked"
                if (currentStatus == nextStatus) return@runTransaction
                val slotId = tSnap.getString("slotId").orEmpty()
                val partySize = (tSnap.getLong("partySize") ?: 1L).toInt().coerceAtLeast(1)

                val slotRef = if (slotId.isNotBlank()) {
                    db.collection("temples").document(templeId).collection("time_slots").document(slotId)
                } else null
                val slotSnap = slotRef?.let { tx.get(it) }

                val deltaChecked = when {
                    currentStatus == "Booked" && nextStatus == "Checked-In" -> partySize
                    currentStatus == "Checked-In" && nextStatus == "Exited" -> -partySize
                    else -> 0
                }
                tx.update(
                    ticketRef,
                    mapOf(
                        "status" to nextStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (slotRef != null && slotSnap != null && slotSnap.exists() && deltaChecked != 0) {
                    val curChecked = (slotSnap.getLong("checkedInCount") ?: 0L).toInt()
                    tx.update(
                        slotRef,
                        mapOf(
                            "checkedInCount" to (curChecked + deltaChecked).coerceAtLeast(0),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            withTimeoutOrNull(2_500L) { txTask.await() }
        }
    }

    private suspend fun cancelTempleDarshanTicketInDb(templeId: String, ticketId: String) {
        runCatching {
            val ticketRef = db.collection("temples").document(templeId).collection("tickets").document(ticketId)
            val txTask = db.runTransaction { tx ->
                val tSnap = tx.get(ticketRef)
                if (!tSnap.exists()) return@runTransaction
                val slotId = tSnap.getString("slotId").orEmpty()
                val partySize = (tSnap.getLong("partySize") ?: 1L).toInt().coerceAtLeast(1)
                val status = tSnap.getString("status") ?: "Booked"

                val slotRef = if (slotId.isNotBlank()) {
                    db.collection("temples").document(templeId).collection("time_slots").document(slotId)
                } else null
                val slotSnap = slotRef?.let { tx.get(it) }

                tx.delete(ticketRef)
                if (slotRef != null && slotSnap != null && slotSnap.exists()) {
                    val booked = (slotSnap.getLong("bookedCount") ?: 0L).toInt()
                    val checked = (slotSnap.getLong("checkedInCount") ?: 0L).toInt()
                    val cap = (slotSnap.getLong("capacity") ?: 200L).toInt().coerceAtLeast(1)
                    val curSlotStatus = slotSnap.getString("status") ?: "Open"
                    val nextBooked = (booked - partySize).coerceAtLeast(0)
                    val nextChecked = if (status == "Checked-In") (checked - partySize).coerceAtLeast(0) else checked
                    val nextSlotStatus = when {
                        curSlotStatus.equals("Closed", ignoreCase = true) -> "Closed"
                        nextBooked >= cap -> "Full"
                        nextBooked >= (cap * 0.8).toInt() -> "Filling Fast"
                        else -> "Open"
                    }
                    tx.update(
                        slotRef,
                        mapOf(
                            "bookedCount" to nextBooked,
                            "checkedInCount" to nextChecked,
                            "status" to nextSlotStatus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            withTimeoutOrNull(2_500L) { txTask.await() }
        }
    }

    private fun parseMetaMap(json: String): Map<String, String> {
        if (json.isBlank()) return emptyMap()
        val type = object : TypeToken<Map<String, String>>() {}.type
        return runCatching<Map<String, String>> { gson.fromJson(json, type) }.getOrDefault(emptyMap())
    }

    suspend fun saveTripRecord(trip: TripRecord): Result<Unit> = runCatching {
        localTripsById.update { it + (trip.tripId to trip) }
        val writeTask = db.collection("trips").document(trip.tripId)
            .set(
                mapOf(
                    "tripId" to trip.tripId,
                    "uid" to trip.uid,
                    "originCity" to trip.originCity,
                    "templeIds" to trip.templeIds,
                    "recommendedDates" to trip.recommendedDates,
                    "dateReason" to trip.dateReason,
                    "distanceSource" to trip.distanceSource,
                    "optimizedRouteOrder" to trip.optimizedRouteOrder,
                    "totalEstimatedInr" to trip.totalEstimatedInr,
                    "maxBudgetInr" to trip.maxBudgetInr,
                    "savingsInr" to trip.savingsInr,
                    "aiDecisions" to trip.aiDecisions,
                    "daysJson" to trip.daysJson,
                    "status" to trip.status,
                    "createdAt" to trip.createdAt
                ),
                SetOptions.merge()
            )
        withTimeoutOrNull(2_500L) { writeTask.await() }
    }

    private fun buildInitialTracking(
        serviceType: ServiceType,
        hashVal: Int,
        suffix: String,
        otpDigits: String,
        slotTime: String,
        hasSeniors: Boolean,
        serviceMeta: Map<String, String>
    ): Quadruple<String, String, String, String> = when (serviceType) {
        ServiceType.CAB -> {
            val drivers = listOf(
                "Ramesh K. · KA-01-YT-4821 (4.9★)",
                "Suresh V. · AP-03-TX-2910 (4.8★)",
                "Mahesh R. · TS-09-CB-7342 (4.9★)",
                "Vikram S. · DL-1C-RT-5109 (4.8★)"
            )
            Quadruple(
                "DRIVER_ASSIGNED",
                "OTP $otpDigits",
                drivers[hashVal % drivers.size],
                if (slotTime.contains("Now", ignoreCase = true)) "Captain 4 mins away" else slotTime
            )
        }
        ServiceType.TRAIN -> {
            val quota = serviceMeta["Quota"]?.takeIf { it.isNotBlank() } ?: "CNF"
            val berth = serviceMeta["Berth Preference"]?.takeIf { it.isNotBlank() } ?: "Lower"
            val coachCode = serviceMeta["Class"]?.takeIf { it.isNotBlank() } ?: "3A"
            Quadruple(
                "TICKET_CONFIRMED",
                "PNR ${suffix.take(6)}",
                "Coach $coachCode · $berth ($quota)",
                slotTime
            )
        }
        ServiceType.BUS -> {
            val deck = serviceMeta["Deck"]?.takeIf { it.isNotBlank() } ?: "Lower"
            Quadruple(
                "TICKET_CONFIRMED",
                "SEAT ${('A' + (hashVal % 4))}${(hashVal % 18) + 1}",
                "$deck Deck · Bay ${(hashVal % 6) + 1}",
                slotTime
            )
        }
        ServiceType.FLIGHT -> {
            val seatPref = serviceMeta["Seat"]?.takeIf { it.isNotBlank() } ?: "Window"
            Quadruple(
                "TICKET_CONFIRMED",
                "PNR YR$otpDigits",
                "Terminal T1 · Gate ${(hashVal % 12) + 1} · $seatPref",
                slotTime
            )
        }
        ServiceType.STAY -> {
            val roomNote = serviceMeta["Room Type"]?.takeIf { it.isNotBlank() } ?: "Deluxe"
            Quadruple(
                "CHECKIN_READY",
                "PIN $otpDigits",
                "$roomNote · Express Check-in",
                slotTime
            )
        }
        ServiceType.DARSHAN -> Quadruple(
            "PASS_ACTIVE",
            "GATE $otpDigits",
            if (hasSeniors) "Priority Senior Gate · Fast Track" else "QR Sanctum Entry Gate",
            slotTime
        )
    }

    private fun stageRank(stage: String): Int = when (stage.uppercase()) {
        "CANCELLED", "COMPLETED" -> 10
        "IN_PROGRESS", "CHECKED_IN" -> 4
        "DRIVER_ARRIVED", "BOARDING_OPEN", "AT_GATE" -> 3
        "DRIVER_ASSIGNED", "TICKET_CONFIRMED", "CHECKIN_READY", "PASS_ACTIVE" -> 2
        "PAYMENT_PENDING" -> 1
        else -> 1
    }

    private fun paymentRank(status: String): Int = when (status.uppercase()) {
        "PAID", "EXPIRED", "FAILED" -> 3
        "REDIRECTED" -> 2
        else -> 1
    }

    private fun DocumentSnapshot.toBookingRecord(): BookingRecord? {
        val bookingIdVal = getString("bookingId") ?: id
        val titleVal = getString("title") ?: return null
        return BookingRecord(
            bookingId = bookingIdVal,
            uid = getString("uid") ?: "",
            userName = getString("userName") ?: "Pilgrim",
            templeId = getString("templeId") ?: "",
            serviceType = getString("serviceType") ?: "DARSHAN",
            title = titleVal,
            subtitle = getString("subtitle") ?: "",
            travelDate = getString("travelDate") ?: "",
            slotTime = getString("slotTime") ?: "",
            devoteeCount = (getLong("devoteeCount") ?: 1L).toInt(),
            hasSeniors = getBoolean("hasSeniors") ?: false,
            amountInr = (getLong("amountInr") ?: 0L).toInt(),
            status = getString("status") ?: "CONFIRMED",
            qrPayload = getString("qrPayload") ?: bookingIdVal,
            createdAt = getLong("createdAt") ?: 0L,
            liveStage = getString("liveStage") ?: "",
            otpCode = getString("otpCode") ?: "",
            assignedPartner = getString("assignedPartner") ?: "",
            etaLabel = getString("etaLabel") ?: "",
            paymentStatus = getString("paymentStatus") ?: "PAID",
            paymentId = getString("paymentId") ?: "",
            upiAppUsed = getString("upiAppUsed") ?: "",
            paidToNumber = getString("paidToNumber") ?: "",
            travelersJson = getString("travelersJson") ?: "",
            serviceMetadataJson = getString("serviceMetadataJson") ?: "",
            contactPhone = getString("contactPhone") ?: "",
            contactEmail = getString("contactEmail") ?: "",
            baseFareInr = (getLong("baseFareInr") ?: 0L).toInt(),
            taxesAndFeesInr = (getLong("taxesAndFeesInr") ?: 0L).toInt(),
            refundAmountInr = (getLong("refundAmountInr") ?: 0L).toInt(),
            cancellationFeeInr = (getLong("cancellationFeeInr") ?: 0L).toInt(),
            refundPercent = (getLong("refundPercent") ?: 0L).toInt(),
            cancellationReason = getString("cancellationReason") ?: "",
            cancellationPolicyTier = getString("cancellationPolicyTier") ?: "",
            canceledAt = getLong("canceledAt") ?: 0L,
            refundStatus = getString("refundStatus") ?: ""
        )
    }

    private fun DocumentSnapshot.toPaymentTransaction(): PaymentTransaction? {
        val payId = getString("paymentId") ?: id
        return PaymentTransaction(
            paymentId = payId,
            uid = getString("uid") ?: "",
            bookingIds = (get("bookingIds") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            baseFareInr = (getLong("baseFareInr") ?: 0L).toInt(),
            taxesAndFeesInr = (getLong("taxesAndFeesInr") ?: 0L).toInt(),
            totalAmountInr = (getLong("totalAmountInr") ?: 0L).toInt(),
            payeeNumber = getString("payeeNumber") ?: MERCHANT_UPI_NUMBER,
            upiId = getString("upiId") ?: MERCHANT_UPI_ID,
            upiAppSelected = getString("upiAppSelected") ?: "PhonePe",
            status = getString("status") ?: "PENDING_TIMER",
            txnRef = getString("txnRef") ?: "",
            contactPhone = getString("contactPhone") ?: "",
            contactEmail = getString("contactEmail") ?: "",
            expiresAtEpoch = getLong("expiresAtEpoch") ?: 0L,
            paidAtEpoch = getLong("paidAtEpoch") ?: 0L,
            createdAt = getLong("createdAt") ?: 0L
        )
    }

    private fun DocumentSnapshot.toTripRecord(): TripRecord? {
        val tripIdVal = getString("tripId") ?: id
        val originVal = getString("originCity") ?: return null
        return TripRecord(
            tripId = tripIdVal,
            uid = getString("uid") ?: "",
            originCity = originVal,
            templeIds = (get("templeIds") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            recommendedDates = getString("recommendedDates") ?: "",
            dateReason = getString("dateReason") ?: "",
            distanceSource = getString("distanceSource") ?: "",
            optimizedRouteOrder = (get("optimizedRouteOrder") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            totalEstimatedInr = (getLong("totalEstimatedInr") ?: 0L).toInt(),
            maxBudgetInr = (getLong("maxBudgetInr") ?: 0L).toInt(),
            savingsInr = (getLong("savingsInr") ?: 0L).toInt(),
            aiDecisions = (get("aiDecisions") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            daysJson = getString("daysJson") ?: "",
            status = getString("status") ?: "PLANNED",
            createdAt = getLong("createdAt") ?: 0L
        )
    }

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )
}
