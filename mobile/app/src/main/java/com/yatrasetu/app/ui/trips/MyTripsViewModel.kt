package com.yatrasetu.app.ui.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.CancellationRefundQuote
import com.yatrasetu.app.domain.model.TripRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BookingCategoryTab(val label: String) {
    ALL("All"),
    DARSHAN("Darshan"),
    ACCOMMODATION("Stays"),
    TRANSPORT("Transport")
}

enum class BookingStatusFilter(val label: String) {
    UPCOMING("Active"),
    PAST("Past"),
    CANCELED("Canceled")
}

data class MyTripsUiState(
    val bookings: List<BookingRecord> = emptyList(),
    val activeTicketsCount: Int = 0,
    val filteredBookings: List<BookingRecord> = emptyList(),
    val trips: List<TripRecord> = emptyList(),
    val templeImageById: Map<String, String> = emptyMap(),
    val selectedCategory: BookingCategoryTab = BookingCategoryTab.ALL,
    val selectedStatusFilter: BookingStatusFilter = BookingStatusFilter.UPCOMING,
    val selectedBookingForDialog: BookingRecord? = null
)

class MyTripsViewModel(
    private val uid: String,
    private val bookingRepository: BookingRepository,
    catalogRepository: CatalogRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow(BookingCategoryTab.ALL)
    private val selectedStatusFilter = MutableStateFlow(BookingStatusFilter.UPCOMING)
    private val selectedBookingIdForDialog = MutableStateFlow<String?>(null)

    val uiState: StateFlow<MyTripsUiState> = combine(
        bookingRepository.observeUserBookings(uid),
        bookingRepository.observeUserTrips(uid),
        catalogRepository.observeTemples(),
        combine(selectedCategory, selectedStatusFilter) { c, s -> c to s },
        selectedBookingIdForDialog
    ) { bookings, trips, temples, (category, statusFilter), dialogId ->
        val imageMap = temples.associate { it.id to it.imageUrl }

        val byCategory = bookings.filter { record ->
            when (category) {
                BookingCategoryTab.ALL -> true
                BookingCategoryTab.DARSHAN -> record.serviceType == "DARSHAN"
                BookingCategoryTab.ACCOMMODATION -> record.serviceType == "STAY"
                BookingCategoryTab.TRANSPORT -> record.serviceType in setOf("TRAIN", "BUS", "FLIGHT", "CAB")
            }
        }

        val byStatus = byCategory.filter { record ->
            when (statusFilter) {
                BookingStatusFilter.UPCOMING -> record.isLiveActive
                BookingStatusFilter.PAST -> record.isCompleted
                BookingStatusFilter.CANCELED -> record.isCanceled
            }
        }

        val activeDialog = dialogId?.let { id -> bookings.firstOrNull { it.bookingId == id } }

        MyTripsUiState(
            bookings = bookings,
            activeTicketsCount = bookings.count { it.isLiveActive },
            filteredBookings = byStatus,
            trips = trips,
            templeImageById = imageMap,
            selectedCategory = category,
            selectedStatusFilter = statusFilter,
            selectedBookingForDialog = activeDialog
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyTripsUiState())

    fun selectCategory(category: BookingCategoryTab) {
        selectedCategory.value = category
    }

    fun selectStatusFilter(filter: BookingStatusFilter) {
        selectedStatusFilter.value = filter
    }

    fun openPassDialog(booking: BookingRecord) {
        selectedBookingIdForDialog.value = booking.bookingId
    }

    fun dismissPassDialog() {
        selectedBookingIdForDialog.value = null
    }

    fun advanceBookingStage(booking: BookingRecord) {
        viewModelScope.launch {
            bookingRepository.advanceBookingStage(booking)
        }
    }

    suspend fun confirmCancelWithRefund(
        booking: BookingRecord,
        quote: CancellationRefundQuote,
        reason: String
    ): Result<BookingRecord> =
        bookingRepository.cancelBookingWithRefund(booking.bookingId, quote, reason)

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            bookingRepository.cancelBooking(bookingId)
        }
    }

    class Factory(
        private val uid: String,
        private val bookingRepository: BookingRepository,
        private val catalogRepository: CatalogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MyTripsViewModel(uid, bookingRepository, catalogRepository) as T
        }
    }
}
