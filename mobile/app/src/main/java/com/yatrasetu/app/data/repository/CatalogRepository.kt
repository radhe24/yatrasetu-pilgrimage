package com.yatrasetu.app.data.repository

import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.data.seed.FirestoreSeeder
import com.yatrasetu.app.domain.model.Bus
import com.yatrasetu.app.domain.model.CabPricingConfig
import com.yatrasetu.app.domain.model.Flight
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.PilgrimGuide
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.domain.model.TempleTimeSlot
import com.yatrasetu.app.domain.model.Train
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class CatalogRepository {
    init {
        AppConfig.ensureFirestorePersistence()
    }

    private val db get() = Firebase.firestore

    fun observeTemples(): Flow<List<Temple>> = callbackFlow {
        val reg = db.collection("temples").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(FirestoreSeeder.temples)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { it.toTemple() }.orEmpty()
            trySend(if (list.isNotEmpty()) list else FirestoreSeeder.temples)
        }
        awaitClose { reg.remove() }
    }

    fun observeLiveCrowdMap(): Flow<Map<String, LiveCrowd>> = callbackFlow {
        val reg = db.collection("live_crowd").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyMap())
                return@addSnapshotListener
            }
            val map = buildMap {
                snapshot?.documents?.forEach { doc ->
                    val crowd = doc.toLiveCrowd()
                    put(crowd.templeId, crowd)
                }
            }
            trySend(map)
        }
        awaitClose { reg.remove() }
    }

    /**
     * Streams live darshan time slots from `temples/{templeId}/time_slots` managed by the Admin/CCTV VMS console.
     * Reflects admin edits, closures, capacity updates, and booked counts in real time.
     */
    fun observeTempleTimeSlots(templeId: String): Flow<List<TempleTimeSlot>> {
        if (templeId.isBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())
        return callbackFlow {
            val reg = db.collection("temples")
                .document(templeId)
                .collection("time_slots")
                .orderBy("startTime", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val slots = snapshot?.documents
                        ?.mapNotNull { it.toTempleTimeSlot() }
                        .orEmpty()
                    trySend(slots)
                }
            awaitClose { reg.remove() }
        }
    }

    /**
     * Creates starter slots ONLY if `temples/{templeId}/time_slots` is completely empty,
     * never overwriting admin-modified slot schedules or booked counts.
     */
    suspend fun seedStarterTimeSlotsIfEmpty(templeId: String, templeCapacity: Int = 500): Result<Boolean> =
        runCatching {
            if (templeId.isBlank()) return@runCatching false
            val slotsCol = db.collection("temples").document(templeId).collection("time_slots")
            val existing = withTimeoutOrNull(2_500L) { slotsCol.limit(1).get().await() }
            if (existing != null && !existing.isEmpty) {
                return@runCatching false
            }
            val cap = templeCapacity.coerceAtLeast(100)
            val starters = listOf(
                mapOf(
                    "id" to "slot_morning",
                    "label" to "Morning Suprabhata Darshan",
                    "startTime" to "06:00",
                    "endTime" to "09:00",
                    "capacity" to maxOf(50, (cap * 0.4).toInt()),
                    "bookedCount" to 0,
                    "checkedInCount" to 0,
                    "status" to "Open",
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                mapOf(
                    "id" to "slot_midday",
                    "label" to "Midday General Darshan",
                    "startTime" to "10:00",
                    "endTime" to "14:00",
                    "capacity" to maxOf(50, (cap * 0.5).toInt()),
                    "bookedCount" to 0,
                    "checkedInCount" to 0,
                    "status" to "Open",
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                mapOf(
                    "id" to "slot_evening",
                    "label" to "Evening Sandhya Aarti",
                    "startTime" to "17:30",
                    "endTime" to "20:30",
                    "capacity" to maxOf(50, (cap * 0.4).toInt()),
                    "bookedCount" to 0,
                    "checkedInCount" to 0,
                    "status" to "Open",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val batch = db.batch()
            starters.forEach { slot ->
                batch.set(slotsCol.document(slot["id"] as String), slot, SetOptions.merge())
            }
            withTimeoutOrNull(2_500L) { batch.commit().await() }
            true
        }

    suspend fun ensureAllTempleSlotsSeeded(temples: List<Temple>) {
        temples.forEach { temple ->
            runCatching {
                seedStarterTimeSlotsIfEmpty(temple.id, temple.capacity)
            }
        }
    }

    fun observeTrains(): Flow<List<Train>> = callbackFlow {
        val reg = db.collection("trains").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(FirestoreSeeder.trains)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { it.toTrain() }.orEmpty()
                .sortedBy { it.depTime }
            trySend(if (list.isNotEmpty()) list else FirestoreSeeder.trains)
        }
        awaitClose { reg.remove() }
    }

    fun observeBuses(): Flow<List<Bus>> = callbackFlow {
        val reg = db.collection("buses").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(FirestoreSeeder.buses)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { it.toBus() }.orEmpty()
                .sortedBy { it.fare }
            trySend(if (list.isNotEmpty()) list else FirestoreSeeder.buses)
        }
        awaitClose { reg.remove() }
    }

    fun observeFlights(): Flow<List<Flight>> = callbackFlow {
        val reg = db.collection("flights").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(FirestoreSeeder.flights)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { it.toFlight() }.orEmpty()
                .sortedBy { it.fare }
            trySend(if (list.isNotEmpty()) list else FirestoreSeeder.flights)
        }
        awaitClose { reg.remove() }
    }

    fun observeStays(templeId: String? = null): Flow<List<Stay>> = callbackFlow {
        val query = if (!templeId.isNullOrBlank()) {
            db.collection("stays").whereEqualTo("templeId", templeId)
        } else {
            db.collection("stays")
        }
        val reg = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                val fallback = FirestoreSeeder.stays.filter { templeId.isNullOrBlank() || it.templeId == templeId }
                trySend(fallback)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { it.toStay() }.orEmpty()
                .sortedBy { it.pricePerNight }
            val fallback = FirestoreSeeder.stays.filter { templeId.isNullOrBlank() || it.templeId == templeId }
            trySend(if (list.isNotEmpty()) list else fallback)
        }
        awaitClose { reg.remove() }
    }

    fun observeGuides(): Flow<List<PilgrimGuide>> = callbackFlow {
        val reg = db.collection("guides").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(FirestoreSeeder.guides)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { it.toGuide() }.orEmpty()
            trySend(if (list.isNotEmpty()) list else FirestoreSeeder.guides)
        }
        awaitClose { reg.remove() }
    }

    fun observeCabPricing(): Flow<CabPricingConfig> = callbackFlow {
        val reg = db.collection("config").document("cab_pricing")
            .addSnapshotListener { doc, _ ->
                if (doc != null && doc.exists()) {
                    trySend(
                        CabPricingConfig(
                            hatchbackPerKm = (doc.getLong("hatchbackPerKm") ?: 13L).toInt(),
                            sedanPerKm = (doc.getLong("sedanPerKm") ?: 16L).toInt(),
                            innovaPerKm = (doc.getLong("innovaPerKm") ?: 22L).toInt(),
                            shortDriverAllowance = (doc.getLong("shortDriverAllowance") ?: 150L).toInt(),
                            longDriverAllowance = (doc.getLong("longDriverAllowance") ?: 300L).toInt()
                        )
                    )
                } else {
                    trySend(CabPricingConfig())
                }
            }
        awaitClose { reg.remove() }
    }

    suspend fun simulateCrowdUpdate(
        templeId: String,
        capacity: Int,
        targetStatus: String
    ): Result<Unit> = runCatching {
        val cap = capacity.coerceAtLeast(100)
        val (netInside, waitMins, status) = when (targetStatus.uppercase()) {
            "HEAVY" -> Triple((cap * 0.91).toInt(), 132, "HEAVY")
            "MODERATE" -> Triple((cap * 0.54).toInt(), 46, "MODERATE")
            else -> Triple((cap * 0.21).toInt(), 14, "LOW")
        }
        val outCount = (cap * 0.45).toInt()
        val inCount = netInside + outCount
        val task = db.collection("live_crowd").document(templeId)
            .set(
                mapOf(
                    "temple_id" to templeId,
                    "in_count" to inCount,
                    "out_count" to outCount,
                    "net_inside" to netInside,
                    "capacity" to cap,
                    "wait_mins" to waitMins,
                    "status" to status,
                    "updated_at" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            )
        kotlinx.coroutines.withTimeoutOrNull(2_500L) { task.await() }
    }

    private fun DocumentSnapshot.toTemple(): Temple? {
        val idVal = getString("id") ?: id
        val nameVal = getString("name") ?: return null
        val rawForecast = get("crowdForecast") as? Map<*, *> ?: emptyMap<Any, Any>()
        val forecast = buildMap {
            rawForecast.forEach { (k, v) ->
                val ks = k as? String
                val vs = v as? String
                if (ks != null && vs != null) put(ks, vs)
            }
        }
        return Temple(
            id = idVal,
            name = nameVal,
            city = getString("city") ?: "",
            state = getString("state") ?: "",
            hubStation = getString("hubStation") ?: "",
            lat = getDouble("lat") ?: 0.0,
            lng = getDouble("lng") ?: 0.0,
            darshanTimings = getString("darshanTimings") ?: "",
            dressCode = getString("dressCode") ?: "",
            capacity = (getLong("capacity") ?: 1000L).toInt(),
            specialDarshanInr = (getLong("specialDarshanInr") ?: 300L).toInt(),
            dailySlotsAvailable = (getLong("dailySlotsAvailable") ?: 500L).toInt(),
            imageUrl = getString("imageUrl") ?: "",
            description = getString("description") ?: "",
            crowdForecast = forecast
        )
    }

    private fun DocumentSnapshot.toTempleTimeSlot(): TempleTimeSlot? {
        val labelVal = getString("label") ?: return null
        return TempleTimeSlot(
            id = getString("id") ?: id,
            label = labelVal,
            startTime = getString("startTime") ?: "",
            endTime = getString("endTime") ?: "",
            capacity = (getLong("capacity") ?: 200L).toInt(),
            bookedCount = (getLong("bookedCount") ?: 0L).toInt(),
            checkedInCount = (getLong("checkedInCount") ?: 0L).toInt(),
            status = getString("status") ?: "Open"
        )
    }

    private fun DocumentSnapshot.toLiveCrowd(): LiveCrowd {
        val templeIdVal = getString("temple_id") ?: id
        val cap = (getLong("capacity") ?: 1000L).toInt()
        val net = (getLong("net_inside") ?: 0L).toInt()
        val wait = (getLong("wait_mins") ?: 15L).toInt()
        val statusVal = getString("status") ?: "LOW"
        return LiveCrowd(
            templeId = templeIdVal,
            inCount = (getLong("in_count") ?: 0L).toInt(),
            outCount = (getLong("out_count") ?: 0L).toInt(),
            netInside = net,
            capacity = cap,
            waitMins = wait,
            status = statusVal,
            updatedAt = getLong("updated_at") ?: 0L
        )
    }

    private fun DocumentSnapshot.toTrain(): Train? {
        val nameVal = getString("name") ?: return null
        val rawDays = get("runDays") as? List<*> ?: emptyList<Any>()
        val rawFares = get("fares") as? Map<*, *> ?: emptyMap<Any, Any>()
        val rawSeats = get("seatsLeft") as? Map<*, *> ?: emptyMap<Any, Any>()
        return Train(
            id = getString("id") ?: id,
            trainNo = getString("trainNo") ?: "",
            name = nameVal,
            fromCity = getString("fromCity") ?: "",
            fromCode = getString("fromCode") ?: "",
            toCity = getString("toCity") ?: "",
            toCode = getString("toCode") ?: "",
            depTime = getString("depTime") ?: "",
            arrTime = getString("arrTime") ?: "",
            duration = getString("duration") ?: "",
            runDays = rawDays.mapNotNull { it as? String },
            fares = rawFares.entries.mapNotNull { (k, v) ->
                val ks = k as? String ?: return@mapNotNull null
                val vi = (v as? Number)?.toInt() ?: return@mapNotNull null
                ks to vi
            }.toMap(),
            seatsLeft = rawSeats.entries.mapNotNull { (k, v) ->
                val ks = k as? String ?: return@mapNotNull null
                val vi = (v as? Number)?.toInt() ?: return@mapNotNull null
                ks to vi
            }.toMap()
        )
    }

    private fun DocumentSnapshot.toBus(): Bus? {
        val operatorVal = getString("operator") ?: return null
        return Bus(
            id = getString("id") ?: id,
            operator = operatorVal,
            busType = getString("busType") ?: "",
            fromCity = getString("fromCity") ?: "",
            toCity = getString("toCity") ?: "",
            depTime = getString("depTime") ?: "",
            arrTime = getString("arrTime") ?: "",
            durationHrs = getDouble("durationHrs") ?: 0.0,
            fare = (getLong("fare") ?: 0L).toInt(),
            seatsLeft = (getLong("seatsLeft") ?: 0L).toInt()
        )
    }

    private fun DocumentSnapshot.toFlight(): Flight? {
        val airlineVal = getString("airline") ?: return null
        return Flight(
            id = getString("id") ?: id,
            airline = airlineVal,
            flightNo = getString("flightNo") ?: "",
            fromCity = getString("fromCity") ?: "",
            fromIata = getString("fromIata") ?: "",
            toCity = getString("toCity") ?: "",
            toIata = getString("toIata") ?: "",
            depTime = getString("depTime") ?: "",
            arrTime = getString("arrTime") ?: "",
            durationMins = (getLong("durationMins") ?: 0L).toInt(),
            fare = (getLong("fare") ?: 0L).toInt(),
            stops = (getLong("stops") ?: 0L).toInt()
        )
    }

    private fun DocumentSnapshot.toStay(): Stay? {
        val nameVal = getString("name") ?: return null
        return Stay(
            id = getString("id") ?: id,
            templeId = getString("templeId") ?: "",
            city = getString("city") ?: "",
            name = nameVal,
            category = getString("category") ?: "DHARAMSHALA",
            distanceToTempleM = (getLong("distanceToTempleM") ?: 350L).toInt(),
            pricePerNight = (getLong("pricePerNight") ?: 500L).toInt(),
            pureVeg = getBoolean("pureVeg") ?: true,
            seniorFriendly = getBoolean("seniorFriendly") ?: true,
            rating = getDouble("rating") ?: 4.5,
            roomsAvailable = (getLong("roomsAvailable") ?: 10L).toInt()
        )
    }

    private fun DocumentSnapshot.toGuide(): PilgrimGuide? {
        val nameVal = getString("name") ?: return null
        val langs = (get("languages") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
        return PilgrimGuide(
            id = getString("id") ?: id,
            name = nameVal,
            templeId = getString("templeId") ?: "",
            city = getString("city") ?: "",
            languages = langs,
            experienceYrs = (getLong("experienceYrs") ?: 5L).toInt(),
            specialty = getString("specialty") ?: "",
            feeInr = (getLong("feeInr") ?: 500L).toInt(),
            rating = getDouble("rating") ?: 4.8,
            verified = getBoolean("verified") ?: true
        )
    }
}
