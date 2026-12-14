package com.yatrasetu.app.data.repository

import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.TripRecord
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

class BookingRepository {
    init {
        AppConfig.ensureFirestorePersistence()
    }

    private val db get() = Firebase.firestore

    fun observeUserBookings(uid: String): Flow<List<BookingRecord>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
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
                    .sortedByDescending { it.createdAt }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeUserTrips(uid: String): Flow<List<TripRecord>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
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
                    .sortedByDescending { it.createdAt }
                trySend(list)
            }
        awaitClose { reg.remove() }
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
        val suffix = (abs((uid + title + now).hashCode()) % 900_000 + 100_000).toString()
        val bookingId = "YS-${serviceType.code.take(3)}-$suffix"
        val qrPayload = "YATRASETU|ID:$bookingId|SVC:${serviceType.code}|T:${templeId.ifBlank { "NONE" }}|DT:$travelDate|PAX:$devoteeCount|SR:$hasSeniors|AMT:$amountInr"

        val record = BookingRecord(
            bookingId = bookingId,
            uid = uid,
            userName = userName.ifBlank { "Pilgrim" },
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
            createdAt = now
        )

        saveBookingRecord(record).getOrThrow()
        record
    }

    suspend fun saveBookingRecord(record: BookingRecord): Result<Unit> = runCatching {
        db.collection("bookings").document(record.bookingId)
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
                    "createdAt" to record.createdAt
                ),
                SetOptions.merge()
            )
            .await()
    }

    suspend fun cancelBooking(bookingId: String): Result<Unit> = runCatching {
        db.collection("bookings").document(bookingId)
            .set(mapOf("status" to "CANCELLED"), SetOptions.merge())
            .await()
    }

    suspend fun saveTripRecord(trip: TripRecord): Result<Unit> = runCatching {
        db.collection("trips").document(trip.tripId)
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
            .await()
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
}
