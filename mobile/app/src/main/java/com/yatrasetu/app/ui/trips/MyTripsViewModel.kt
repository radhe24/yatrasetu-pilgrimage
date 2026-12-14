package com.yatrasetu.app.ui.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.TripRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PassFilter(val label: String) {
    ALL("All"),
    DARSHAN("Darshan"),
    TRAVEL("Travel"),
    STAYS("Stays")
}

data class MyTripsUiState(
    val bookings: List<BookingRecord> = emptyList(),
    val filteredBookings: List<BookingRecord> = emptyList(),
    val trips: List<TripRecord> = emptyList(),
    val selectedFilter: PassFilter = PassFilter.ALL,
    val selectedBookingForDialog: BookingRecord? = null
)

class MyTripsViewModel(
    private val uid: String,
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(PassFilter.ALL)
    private val selectedBookingForDialog = MutableStateFlow<BookingRecord?>(null)

    val uiState: StateFlow<MyTripsUiState> = combine(
        bookingRepository.observeUserBookings(uid),
        bookingRepository.observeUserTrips(uid),
        selectedFilter,
        selectedBookingForDialog
    ) { bookings, trips, filter, activeDialog ->
        val filtered = when (filter) {
            PassFilter.ALL -> bookings
            PassFilter.DARSHAN -> bookings.filter { it.serviceType == "DARSHAN" }
            PassFilter.TRAVEL -> bookings.filter { it.serviceType in setOf("TRAIN", "BUS", "FLIGHT", "CAB") }
            PassFilter.STAYS -> bookings.filter { it.serviceType == "STAY" }
        }
        MyTripsUiState(
            bookings = bookings,
            filteredBookings = filtered,
            trips = trips,
            selectedFilter = filter,
            selectedBookingForDialog = activeDialog
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyTripsUiState())

    fun selectFilter(filter: PassFilter) {
        selectedFilter.value = filter
    }

    fun openPassDialog(booking: BookingRecord) {
        selectedBookingForDialog.value = booking
    }

    fun dismissPassDialog() {
        selectedBookingForDialog.value = null
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            bookingRepository.cancelBooking(bookingId)
        }
    }

    class Factory(
        private val uid: String,
        private val bookingRepository: BookingRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MyTripsViewModel(uid, bookingRepository) as T
        }
    }
}
