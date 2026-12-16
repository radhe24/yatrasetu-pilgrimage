package com.yatrasetu.app.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.data.repository.CartRepository
import com.yatrasetu.app.data.repository.UserSession
import com.yatrasetu.app.domain.model.BookingCartItem
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.PaymentTransaction
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.TravelerInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import java.util.Locale

enum class CheckoutStep(val stepNumber: Int, val label: String) {
    CART_REVIEW(1, "Cart"),
    DETAILS(2, "Details"),
    PAYMENT_TIMER(3, "Pay"),
    CONFIRMATION(4, "Done")
}

data class CheckoutUiState(
    val cartItems: List<BookingCartItem> = emptyList(),
    val activeCheckoutItems: List<BookingCartItem> = emptyList(),
    val usingCartMode: Boolean = true,
    val step: CheckoutStep = CheckoutStep.CART_REVIEW,
    val travelers: List<TravelerInfo> = listOf(TravelerInfo(fullName = "Pilgrim Traveler", age = 30)),
    val contactPhone: String = "",
    val contactEmail: String = "",
    val serviceMetadataByItemId: Map<String, Map<String, String>> = emptyMap(),
    val selectedUpiAppId: String = "phonepe",
    val customVpaSuffix: String = "@ybl",
    val activePayment: PaymentTransaction? = null,
    val pendingBookings: List<BookingRecord> = emptyList(),
    val confirmedBookings: List<BookingRecord> = emptyList(),
    val userPayments: List<PaymentTransaction> = emptyList(),
    val remainingSeconds: Int = 300,
    val hasRedirectedToUpi: Boolean = false,
    val utrReferenceInput: String = "",
    val isProcessing: Boolean = false,
    val errorMessage: String? = null
) {
    val cartCount: Int get() = cartItems.size

    val baseFareInr: Int
        get() = activeCheckoutItems.sumOf { it.totalPriceInr.coerceAtLeast(0) }

    val taxesAndFeesInr: Int
        get() = if (baseFareInr > 0) ((baseFareInr * 0.03).toInt()).coerceIn(18, 240) else 0

    val grandTotalInr: Int
        get() = baseFareInr + taxesAndFeesInr

    val formattedTimer: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return String.format(Locale.US, "%02d:%02d", mins, secs)
        }

    val isTimerExpired: Boolean
        get() = activePayment?.status == "EXPIRED" || remainingSeconds <= 0
}

class CheckoutViewModel(
    private val uid: String,
    private val userSession: UserSession,
    private val cartRepository: CartRepository,
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val directItems = MutableStateFlow<List<BookingCartItem>>(emptyList())
    private val usingCartMode = MutableStateFlow(true)
    private val currentStep = MutableStateFlow(CheckoutStep.CART_REVIEW)
    private val travelers = MutableStateFlow(
        listOf(
            TravelerInfo(
                fullName = userSession.name.ifBlank { "Traveler" },
                age = 32,
                gender = "Male",
                idType = "Aadhaar",
                idNumber = "",
                seatOrBerthPref = "Lower Berth"
            )
        )
    )
    private val contactPhone = MutableStateFlow(userSession.phoneNumber)
    private val contactEmail = MutableStateFlow(userSession.email)
    private val serviceMetadataByItemId = MutableStateFlow<Map<String, Map<String, String>>>(emptyMap())
    private val selectedUpiAppId = MutableStateFlow("phonepe")
    private val customVpaSuffix = MutableStateFlow("@ybl")
    private val activePayment = MutableStateFlow<PaymentTransaction?>(null)
    private val pendingBookings = MutableStateFlow<List<BookingRecord>>(emptyList())
    private val confirmedBookings = MutableStateFlow<List<BookingRecord>>(emptyList())
    private val remainingSeconds = MutableStateFlow(300)
    private val hasRedirectedToUpi = MutableStateFlow(false)
    private val utrReferenceInput = MutableStateFlow("")
    private val isProcessing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val pendingEditCartItemId = MutableStateFlow<String?>(null)

    private var timerJob: Job? = null

    private val coreFlow = combine(
        cartRepository.observeCart(uid),
        directItems,
        usingCartMode,
        currentStep,
        bookingRepository.observeUserPayments(uid)
    ) { cart, direct, useCart, step, payments ->
        CoreBundle(cart, direct, useCart, step, payments)
    }

    private val formFlow = combine(
        travelers,
        contactPhone,
        contactEmail,
        serviceMetadataByItemId,
        selectedUpiAppId
    ) { trav, phone, email, meta, upi ->
        FormBundle(trav, phone, email, meta, upi)
    }

    private val paymentFlow = combine(
        activePayment,
        pendingBookings,
        confirmedBookings,
        remainingSeconds,
        combine(hasRedirectedToUpi, utrReferenceInput, isProcessing, errorMessage) { r, utr, proc, err ->
            StatusFlags(r, utr, proc, err)
        }
    ) { pay, pend, conf, secs, flags ->
        PaymentBundle(pay, pend, conf, secs, flags)
    }

    val uiState: StateFlow<CheckoutUiState> = combine(
        coreFlow,
        formFlow,
        paymentFlow,
        customVpaSuffix
    ) { core, form, pay, vpaSuffix ->
        val activeItems = if (core.useCart) core.cart else core.direct
        CheckoutUiState(
            cartItems = core.cart,
            activeCheckoutItems = activeItems,
            usingCartMode = core.useCart,
            step = core.step,
            travelers = form.travelers,
            contactPhone = form.phone,
            contactEmail = form.email,
            serviceMetadataByItemId = form.meta,
            selectedUpiAppId = form.upiId,
            customVpaSuffix = vpaSuffix,
            activePayment = pay.payment,
            pendingBookings = pay.pending,
            confirmedBookings = pay.confirmed,
            userPayments = core.payments,
            remainingSeconds = pay.remainingSecs,
            hasRedirectedToUpi = pay.flags.redirected,
            utrReferenceInput = pay.flags.utr,
            isProcessing = pay.flags.isProcessing,
            errorMessage = pay.flags.errorMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CheckoutUiState())

    fun beginEditCartItem(itemId: String) {
        pendingEditCartItemId.value = itemId.takeIf { it.isNotBlank() }
    }

    fun clearPendingEditCartItem() {
        pendingEditCartItemId.value = null
    }

    fun hasPendingEditCartItem(): Boolean = !pendingEditCartItemId.value.isNullOrBlank()

    fun addItemToCart(item: BookingCartItem, onAdded: (() -> Unit)? = null) {
        val editTargetId = pendingEditCartItemId.value?.takeIf { it.isNotBlank() }
        val targetItem = if (editTargetId != null) {
            item.copy(itemId = editTargetId, uid = uid)
        } else {
            item.copy(uid = uid)
        }
        viewModelScope.launch {
            cartRepository.addCartItem(targetItem).onSuccess {
                if (editTargetId != null) {
                    pendingEditCartItemId.value = null
                }
                onAdded?.invoke()
            }.onFailure { err ->
                errorMessage.value = err.localizedMessage ?: "Failed to add item to cart."
            }
        }
    }

    fun addTripItemsToCartAndOpen(items: List<BookingCartItem>, sourceTripId: String, onOpen: () -> Unit) {
        viewModelScope.launch {
            cartRepository.addAllCartItems(
                uid = uid,
                items = items,
                replaceSourceTripId = sourceTripId
            ).onSuccess { added ->
                openCartCheckout(added)
                onOpen()
            }.onFailure { err ->
                errorMessage.value = err.localizedMessage ?: "Failed to add trip bookings to cart."
            }
        }
    }

    fun openCartCheckout(overrideItems: List<BookingCartItem>? = null) {
        val items = overrideItems ?: uiState.value.cartItems
        pendingEditCartItemId.value = null
        usingCartMode.value = true
        directItems.value = emptyList()
        prepareDefaultsForItems(items)
        currentStep.value = CheckoutStep.CART_REVIEW
        activePayment.value = null
        pendingBookings.value = emptyList()
        confirmedBookings.value = emptyList()
        errorMessage.value = null
    }

    fun startDirectBookingFlow(item: BookingCartItem, onOpen: () -> Unit) {
        val finalized = item.copy(
            itemId = item.itemId.ifBlank { "DIR-${System.currentTimeMillis()}" },
            uid = uid
        )
        pendingEditCartItemId.value = null
        usingCartMode.value = false
        directItems.value = listOf(finalized)
        prepareDefaultsForItems(listOf(finalized))
        currentStep.value = CheckoutStep.DETAILS
        activePayment.value = null
        pendingBookings.value = emptyList()
        confirmedBookings.value = emptyList()
        errorMessage.value = null
        onOpen()
    }

    fun resumePendingPayment(booking: BookingRecord, onOpen: () -> Unit) {
        val existingPayment = uiState.value.userPayments.firstOrNull { it.paymentId == booking.paymentId }
        val baseItem = BookingCartItem(
            itemId = booking.bookingId,
            uid = uid,
            templeId = booking.templeId,
            serviceType = booking.serviceType,
            title = booking.title,
            subtitle = booking.subtitle,
            travelDate = booking.travelDate,
            slotTime = booking.slotTime,
            quantity = booking.devoteeCount,
            hasSeniors = booking.hasSeniors,
            unitPriceInr = (booking.baseFareInr.takeIf { it > 0 } ?: booking.amountInr) / booking.devoteeCount.coerceAtLeast(1),
            totalPriceInr = booking.baseFareInr.takeIf { it > 0 } ?: booking.amountInr
        )
        usingCartMode.value = false
        directItems.value = listOf(baseItem)
        errorMessage.value = null
        hasRedirectedToUpi.value = false

        val now = System.currentTimeMillis()
        if (existingPayment != null && existingPayment.expiresAtEpoch > now && existingPayment.status != "EXPIRED") {
            activePayment.value = existingPayment
            pendingBookings.value = listOf(booking)
            currentStep.value = CheckoutStep.PAYMENT_TIMER
            startCountdown(existingPayment.expiresAtEpoch)
            onOpen()
        } else {
            // Re-open Details/Payment with fresh 5-min session linked to 9381254685
            prepareDefaultsForItems(listOf(baseItem))
            currentStep.value = CheckoutStep.DETAILS
            onOpen()
        }
    }

    fun removeCartItem(itemId: String) {
        viewModelScope.launch {
            cartRepository.removeCartItem(uid, itemId)
        }
    }

    fun clearCart() {
        pendingEditCartItemId.value = null
        viewModelScope.launch {
            cartRepository.clearCart(uid)
        }
    }

    fun proceedToDetailsStep() {
        val items = uiState.value.activeCheckoutItems
        if (items.isEmpty()) {
            errorMessage.value = "Add at least one booking to continue."
            return
        }
        prepareDefaultsForItems(items)
        errorMessage.value = null
        currentStep.value = CheckoutStep.DETAILS
    }

    fun backToStep(step: CheckoutStep) {
        if (step == CheckoutStep.CART_REVIEW && !usingCartMode.value) {
            return
        }
        if (currentStep.value == CheckoutStep.PAYMENT_TIMER && step != CheckoutStep.PAYMENT_TIMER) {
            timerJob?.cancel()
        }
        errorMessage.value = null
        currentStep.value = step
    }

    fun updateContactPhone(phone: String) {
        contactPhone.value = phone.filter { it.isDigit() || it == '+' || it == ' ' }.take(15)
    }

    fun updateContactEmail(email: String) {
        contactEmail.value = email
    }

    fun updateTraveler(index: Int, updated: TravelerInfo) {
        val list = travelers.value.toMutableList()
        if (index in list.indices) {
            list[index] = updated
            travelers.value = list
        }
    }

    fun addTraveler() {
        if (travelers.value.size >= 8) return
        travelers.value = travelers.value + TravelerInfo(
            fullName = "",
            age = 28,
            gender = "Female",
            idType = "Aadhaar",
            seatOrBerthPref = "Any"
        )
    }

    fun removeTraveler(index: Int) {
        if (travelers.value.size <= 1) return
        val list = travelers.value.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            travelers.value = list
        }
    }

    fun updateServiceMetadata(itemId: String, key: String, value: String) {
        val currentMap = serviceMetadataByItemId.value.toMutableMap()
        val itemMap = (currentMap[itemId] ?: emptyMap()).toMutableMap()
        itemMap[key] = value
        currentMap[itemId] = itemMap
        serviceMetadataByItemId.value = currentMap
    }

    fun selectUpiApp(appId: String, suggestedSuffix: String) {
        selectedUpiAppId.value = appId
        customVpaSuffix.value = suggestedSuffix
    }

    fun updateVpaSuffix(suffix: String) {
        customVpaSuffix.value = suffix
    }

    fun updateUtrReference(utr: String) {
        utrReferenceInput.value = utr.take(24)
    }

    fun createCheckoutSessionAndStartTimer() {
        val state = uiState.value
        val items = state.activeCheckoutItems
        if (items.isEmpty()) {
            errorMessage.value = "Nothing to pay for. Cart is empty."
            return
        }
        val cleanTravelers = state.travelers.mapIndexed { idx, t ->
            if (t.fullName.isBlank()) {
                t.copy(fullName = "Traveler ${idx + 1}")
            } else {
                t
            }
        }
        if (state.contactPhone.filter { it.isDigit() }.length < 10) {
            errorMessage.value = "Please enter a valid 10-digit mobile number for ticket & PNR SMS alerts."
            return
        }

        if (isProcessing.value) return
        viewModelScope.launch {
            isProcessing.value = true
            errorMessage.value = null
            hasRedirectedToUpi.value = false
            utrReferenceInput.value = ""

            val appName = when (state.selectedUpiAppId) {
                "phonepe" -> "PhonePe"
                "gpay" -> "Google Pay"
                "paytm" -> "Paytm"
                "bhim" -> "BHIM UPI"
                else -> "UPI"
            }

            bookingRepository.createCheckoutSession(
                uid = uid,
                fallbackUserName = userSession.name,
                items = items,
                travelers = cleanTravelers,
                serviceMetadataByItemId = state.serviceMetadataByItemId,
                contactPhone = state.contactPhone.trim(),
                contactEmail = state.contactEmail.trim(),
                selectedUpiApp = appName
            ).fold(
                onSuccess = { session ->
                    activePayment.value = session.payment
                    pendingBookings.value = session.bookings
                    if (session.payment.status == "PAID") {
                        // Free pass (₹0) — immediately unlock!
                        confirmedBookings.value = session.bookings
                        if (usingCartMode.value) {
                            cartRepository.removeCartItems(uid, items.map { it.itemId }.toSet())
                        }
                        currentStep.value = CheckoutStep.CONFIRMATION
                    } else {
                        currentStep.value = CheckoutStep.PAYMENT_TIMER
                        startCountdown(session.payment.expiresAtEpoch)
                    }
                },
                onFailure = { err ->
                    errorMessage.value = err.localizedMessage ?: "Failed to initialize payment session."
                }
            )
            isProcessing.value = false
        }
    }

    fun onUpiAppRedirected(appDisplayName: String) {
        val currentPayment = activePayment.value ?: return
        hasRedirectedToUpi.value = true
        errorMessage.value = null
        viewModelScope.launch {
            val updated = bookingRepository.markPaymentRedirected(currentPayment, appDisplayName)
            activePayment.value = updated
        }
    }

    fun handleUpiPaymentResult(
        appDisplayName: String,
        parsed: com.yatrasetu.app.ui.components.UpiParsedResult
    ) {
        val payment = activePayment.value ?: return
        if (uiState.value.isTimerExpired) {
            errorMessage.value = "Payment timer expired (05:00). Restart session before paying."
            return
        }

        if (!parsed.isSuccess) {
            viewModelScope.launch {
                val updated = bookingRepository.markPaymentFailed(
                    payment = payment,
                    upiAppName = appDisplayName,
                    statusLabel = parsed.status
                )
                activePayment.value = updated
                errorMessage.value = parsed.message
            }
            return
        }

        // Strict SUCCESS verified from UPI app return intent
        utrReferenceInput.value = parsed.txnRef
        confirmAndCompletePayment(appDisplayName)
    }

    fun reportPaymentLaunchBlocked(reason: String) {
        errorMessage.value = reason
    }

    fun confirmAndCompletePayment(upiAppName: String) {
        val payment = activePayment.value ?: return
        val bookings = pendingBookings.value
        if (isProcessing.value) return
        if (uiState.value.isTimerExpired) {
            errorMessage.value = "Payment window expired. Please restart the 5-minute checkout timer."
            return
        }

        viewModelScope.launch {
            isProcessing.value = true
            errorMessage.value = null
            bookingRepository.completePaymentTransaction(
                payment = payment,
                bookings = bookings,
                upiAppName = upiAppName,
                utrOrRef = utrReferenceInput.value
            ).fold(
                onSuccess = { completed ->
                    timerJob?.cancel()
                    activePayment.value = completed.payment
                    pendingBookings.value = emptyList()
                    confirmedBookings.value = completed.bookings
                    if (usingCartMode.value) {
                        val ids = uiState.value.activeCheckoutItems.map { it.itemId }.toSet()
                        cartRepository.removeCartItems(uid, ids)
                    }
                    currentStep.value = CheckoutStep.CONFIRMATION
                },
                onFailure = { err ->
                    errorMessage.value = err.localizedMessage ?: "Payment verification failed. Retry."
                }
            )
            isProcessing.value = false
        }
    }

    fun restartExpiredSession() {
        timerJob?.cancel()
        createCheckoutSessionAndStartTimer()
    }

    fun clearError() {
        errorMessage.value = null
    }

    private fun startCountdown(expiresAtEpoch: Long) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val rem = ((expiresAtEpoch - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
                remainingSeconds.value = rem
                if (rem <= 0) {
                    val payment = activePayment.value
                    val bookings = pendingBookings.value
                    if (payment != null && payment.status != "PAID") {
                        bookingRepository.markPaymentExpired(payment, bookings)
                        activePayment.value = payment.copy(status = "EXPIRED")
                    }
                    break
                }
                delay(1_000L)
            }
        }
    }

    private fun prepareDefaultsForItems(items: List<BookingCartItem>) {
        val maxQty = items.maxOfOrNull { it.quantity }?.coerceIn(1, 6) ?: 1
        val existingList = travelers.value
        if (existingList.size < maxQty) {
            val built = existingList.toMutableList()
            for (i in existingList.size until maxQty) {
                built += TravelerInfo(
                    fullName = "",
                    age = if (items.any { it.hasSeniors } && i == maxQty - 1) 64 else 30,
                    gender = if (i % 2 == 0) "Male" else "Female",
                    idType = "Aadhaar",
                    seatOrBerthPref = if (items.any { it.hasSeniors }) "Lower Berth" else "Any"
                )
            }
            travelers.value = built
        }

        val nextMeta = serviceMetadataByItemId.value.toMutableMap()
        items.forEach { item ->
            val current = (nextMeta[item.itemId] ?: emptyMap()).toMutableMap()
            item.serviceDetails.forEach { (k, v) ->
                current.putIfAbsent(k, v)
            }
            when (ServiceType.fromCode(item.serviceType)) {
                ServiceType.TRAIN -> {
                    current.putIfAbsent("Quota", if (item.hasSeniors) "Senior Citizen" else "General")
                    current.putIfAbsent("Berth Preference", if (item.hasSeniors) "Lower Berth" else "Side Lower")
                    current.putIfAbsent("Boarding Station", "Origin Junction")
                }
                ServiceType.FLIGHT -> {
                    current.putIfAbsent("Cabin", "Economy")
                    current.putIfAbsent("Baggage", "15 kg Check-in + 7 kg Cabin")
                    current.putIfAbsent("Meal", "Veg / Satvik Meal")
                    current.putIfAbsent("Seat", "Window")
                }
                ServiceType.BUS -> {
                    current.putIfAbsent("Boarding Point", "Central Bus Stand")
                    current.putIfAbsent("Deck", "Lower Sleeper")
                }
                ServiceType.STAY -> {
                    current.putIfAbsent("Room Type", "Deluxe AC Room")
                    current.putIfAbsent("Check-in", "12:00 PM Standard")
                }
                ServiceType.CAB -> {
                    current.putIfAbsent("Pickup Landmark", "Main Gate / Station")
                    current.putIfAbsent("Drop Landmark", "Destination")
                }
                ServiceType.DARSHAN -> {
                    current.putIfAbsent("Queue", if (item.hasSeniors) "Senior Priority Gate" else "Special Entry")
                    current.putIfAbsent("Prasadam", "Included")
                }
            }
            nextMeta[item.itemId] = current
        }
        serviceMetadataByItemId.value = nextMeta
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private data class CoreBundle(
        val cart: List<BookingCartItem>,
        val direct: List<BookingCartItem>,
        val useCart: Boolean,
        val step: CheckoutStep,
        val payments: List<PaymentTransaction>
    )

    private data class FormBundle(
        val travelers: List<TravelerInfo>,
        val phone: String,
        val email: String,
        val meta: Map<String, Map<String, String>>,
        val upiId: String
    )

    private data class StatusFlags(
        val redirected: Boolean,
        val utr: String,
        val isProcessing: Boolean,
        val errorMessage: String?
    )

    private data class PaymentBundle(
        val payment: PaymentTransaction?,
        val pending: List<BookingRecord>,
        val confirmed: List<BookingRecord>,
        val remainingSecs: Int,
        val flags: StatusFlags
    )

    class Factory(
        private val uid: String,
        private val userSession: UserSession,
        private val cartRepository: CartRepository,
        private val bookingRepository: BookingRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CheckoutViewModel(uid, userSession, cartRepository, bookingRepository) as T
        }
    }
}
