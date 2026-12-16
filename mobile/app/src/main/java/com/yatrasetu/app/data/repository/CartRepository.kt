package com.yatrasetu.app.data.repository

import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yatrasetu.app.config.AppConfig
import com.yatrasetu.app.data.local.PreferencesManager
import com.yatrasetu.app.domain.model.BookingCartItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs

class CartRepository(
    private val preferencesManager: PreferencesManager
) {
    init {
        AppConfig.ensureFirestorePersistence()
    }

    private val db get() = Firebase.firestore
    private val gson = Gson()
    private val cartListType = object : TypeToken<List<BookingCartItem>>() {}.type

    // Instant in-memory state backed by DataStore + Firestore (`cart_items` & `users/{uid}`)
    private val localCartByUid = MutableStateFlow<Map<String, List<BookingCartItem>>>(emptyMap())

    fun observeCart(uid: String): Flow<List<BookingCartItem>> {
        if (uid.isBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())

        val firestoreCartFlow = callbackFlow {
            val reg = db.collection("cart_items")
                .whereEqualTo("uid", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snapshot?.documents
                        ?.mapNotNull { it.toCartItem() }
                        .orEmpty()
                    trySend(list)
                }
            awaitClose { reg.remove() }
        }

        val userDocCartFlow = callbackFlow {
            val reg = db.collection("users").document(uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null || !snapshot.exists()) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val json = snapshot.getString("cartItemsJson").orEmpty()
                    val parsed = parseCartJson(json)
                    trySend(parsed)
                }
            awaitClose { reg.remove() }
        }

        return combine(
            firestoreCartFlow,
            userDocCartFlow,
            preferencesManager.cartCacheJson(uid),
            localCartByUid
        ) { colItems, userItems, cachedJson, localMap ->
            val localList = localMap[uid]
            if (localList != null) {
                localList.sortedByDescending { it.createdAt }
            } else {
                val cachedList = parseCartJson(cachedJson)
                val merged = linkedMapOf<String, BookingCartItem>()
                cachedList.forEach { merged[it.itemId] = it }
                userItems.forEach { merged[it.itemId] = it }
                colItems.forEach { merged[it.itemId] = it }
                merged.values.sortedByDescending { it.createdAt }
            }
        }
    }

    suspend fun addCartItem(item: BookingCartItem): Result<BookingCartItem> = runCatching {
        val now = System.currentTimeMillis()
        val id = item.itemId.ifBlank {
            val hash = abs((item.uid + item.title + item.serviceType + now).hashCode())
            "CART-${item.serviceType.take(3)}-${(hash % 900_000 + 100_000)}"
        }
        val finalized = item.copy(itemId = id, createdAt = if (item.createdAt > 0L) item.createdAt else now)
        val current = loadCurrentList(finalized.uid)
        val updated = (current.filterNot { it.itemId == finalized.itemId } + finalized)
            .sortedByDescending { it.createdAt }

        persistCartList(finalized.uid, updated, addedOrUpdated = listOf(finalized))
        finalized
    }

    suspend fun addAllCartItems(
        uid: String,
        items: List<BookingCartItem>,
        replaceSourceTripId: String? = null
    ): Result<List<BookingCartItem>> = runCatching {
        if (uid.isBlank() || items.isEmpty()) return@runCatching emptyList()
        val baseTime = System.currentTimeMillis()
        val finalized = items.mapIndexed { idx, raw ->
            val id = raw.itemId.ifBlank {
                val hash = abs((uid + raw.title + idx + baseTime).hashCode())
                "CART-${raw.serviceType.take(3)}-${(hash % 900_000 + 100_000)}"
            }
            raw.copy(
                itemId = id,
                uid = uid,
                createdAt = baseTime + idx
            )
        }
        val current = loadCurrentList(uid)
        val preserved = current.filterNot { existing ->
            existing.itemId in finalized.map { it.itemId } ||
                (!replaceSourceTripId.isNullOrBlank() && existing.sourceTripId == replaceSourceTripId)
        }
        val updated = (preserved + finalized).sortedByDescending { it.createdAt }
        persistCartList(uid, updated, addedOrUpdated = finalized)
        finalized
    }

    suspend fun removeCartItem(uid: String, itemId: String): Result<Unit> = runCatching {
        if (uid.isBlank() || itemId.isBlank()) return@runCatching
        val current = loadCurrentList(uid)
        val updated = current.filterNot { it.itemId == itemId }
        persistCartList(uid, updated, deletedIds = listOf(itemId))
    }

    suspend fun removeCartItems(uid: String, itemIds: Set<String>): Result<Unit> = runCatching {
        if (uid.isBlank() || itemIds.isEmpty()) return@runCatching
        val current = loadCurrentList(uid)
        val updated = current.filterNot { it.itemId in itemIds }
        persistCartList(uid, updated, deletedIds = itemIds.toList())
    }

    suspend fun clearCart(uid: String): Result<Unit> = runCatching {
        if (uid.isBlank()) return@runCatching
        val current = loadCurrentList(uid)
        persistCartList(uid, emptyList(), deletedIds = current.map { it.itemId })
    }

    private suspend fun loadCurrentList(uid: String): List<BookingCartItem> {
        localCartByUid.value[uid]?.let { return it }
        val cachedJson = runCatching { preferencesManager.cartCacheJson(uid).first() }.getOrNull().orEmpty()
        return parseCartJson(cachedJson)
    }

    private suspend fun persistCartList(
        uid: String,
        items: List<BookingCartItem>,
        addedOrUpdated: List<BookingCartItem> = emptyList(),
        deletedIds: List<String> = emptyList()
    ) {
        localCartByUid.update { it + (uid to items) }
        val json = gson.toJson(items)
        preferencesManager.setCartCacheJson(uid, json)

        // 1. Mirror full cart list inside users/{uid} (always allowed in Firestore rules)
        val userSyncTask = db.collection("users").document(uid)
            .set(
                mapOf(
                    "cartItemsJson" to json,
                    "cartUpdatedAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            )
        withTimeoutOrNull(2_500L) { userSyncTask.await() }

        // 2. Sync individual cart_items/{itemId} docs in batch
        val batchTask = runCatching {
            val batch = db.batch()
            addedOrUpdated.forEach { item ->
                batch.set(
                    db.collection("cart_items").document(item.itemId),
                    mapOf(
                        "itemId" to item.itemId,
                        "uid" to item.uid,
                        "templeId" to item.templeId,
                        "serviceType" to item.serviceType,
                        "title" to item.title,
                        "subtitle" to item.subtitle,
                        "travelDate" to item.travelDate,
                        "slotTime" to item.slotTime,
                        "quantity" to item.quantity,
                        "hasSeniors" to item.hasSeniors,
                        "unitPriceInr" to item.unitPriceInr,
                        "totalPriceInr" to item.totalPriceInr,
                        "serviceDetailsJson" to gson.toJson(item.serviceDetails),
                        "sourceTripId" to item.sourceTripId,
                        "createdAt" to item.createdAt
                    ),
                    SetOptions.merge()
                )
            }
            deletedIds.forEach { id ->
                batch.delete(db.collection("cart_items").document(id))
            }
            withTimeoutOrNull(2_500L) { batch.commit().await() }
        }
        batchTask.getOrNull()
    }

    private fun parseCartJson(json: String): List<BookingCartItem> {
        if (json.isBlank()) return emptyList()
        return runCatching<List<BookingCartItem>> {
            gson.fromJson(json, cartListType) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    private fun DocumentSnapshot.toCartItem(): BookingCartItem? {
        val itemIdVal = getString("itemId") ?: id
        val titleVal = getString("title") ?: return null
        val detailsJson = getString("serviceDetailsJson").orEmpty()
        val detailsType = object : TypeToken<Map<String, String>>() {}.type
        val parsedDetails: Map<String, String> = if (detailsJson.isNotBlank()) {
            runCatching<Map<String, String>> { gson.fromJson(detailsJson, detailsType) }.getOrDefault(emptyMap())
        } else {
            emptyMap()
        }
        return BookingCartItem(
            itemId = itemIdVal,
            uid = getString("uid") ?: "",
            templeId = getString("templeId") ?: "",
            serviceType = getString("serviceType") ?: "DARSHAN",
            title = titleVal,
            subtitle = getString("subtitle") ?: "",
            travelDate = getString("travelDate") ?: "",
            slotTime = getString("slotTime") ?: "",
            quantity = (getLong("quantity") ?: 1L).toInt(),
            hasSeniors = getBoolean("hasSeniors") ?: false,
            unitPriceInr = (getLong("unitPriceInr") ?: 0L).toInt(),
            totalPriceInr = (getLong("totalPriceInr") ?: 0L).toInt(),
            serviceDetails = parsedDetails,
            sourceTripId = getString("sourceTripId") ?: "",
            createdAt = getLong("createdAt") ?: 0L
        )
    }
}
