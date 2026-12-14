package com.yatrasetu.app.data.repository

import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.domain.model.Bus
import com.yatrasetu.app.domain.model.CabPricingConfig
import com.yatrasetu.app.domain.model.Flight
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.domain.model.Train
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CatalogRepository {
    init {
        AppConfig.ensureFirestorePersistence()
    }

    private val db get() = Firebase.firestore

    fun observeTemples(): Flow<List<Temple>> = callbackFlow {
        val reg = db.collection("temples").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { it.toTemple() }.orEmpty()
                .sortedBy { it.name }
            trySend(list)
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

    fun observeTrains(): Flow<List<Train>> = callbackFlow {
        val reg = db.collection("trains").addSnapshotListener { snapshot, _ ->
            val list = snapshot?.documents?.mapNotNull { it.toTrain() }.orEmpty()
                .sortedBy { it.depTime }
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeBuses(): Flow<List<Bus>> = callbackFlow {
        val reg = db.collection("buses").addSnapshotListener { snapshot, _ ->
            val list = snapshot?.documents?.mapNotNull { it.toBus() }.orEmpty()
                .sortedBy { it.fare }
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeFlights(): Flow<List<Flight>> = callbackFlow {
        val reg = db.collection("flights").addSnapshotListener { snapshot, _ ->
            val list = snapshot?.documents?.mapNotNull { it.toFlight() }.orEmpty()
                .sortedBy { it.fare }
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeStays(templeId: String? = null): Flow<List<Stay>> = callbackFlow {
        val query = if (!templeId.isNullOrBlank()) {
            db.collection("stays").whereEqualTo("templeId", templeId)
        } else {
            db.collection("stays")
        }
        val reg = query.addSnapshotListener { snapshot, _ ->
            val list = snapshot?.documents?.mapNotNull { it.toStay() }.orEmpty()
                .sortedBy { it.pricePerNight }
            trySend(list)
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
        db.collection("live_crowd").document(templeId)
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
            .await()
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
}
