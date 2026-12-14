package com.yatrasetu.app.ui.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.data.repository.CatalogRepository
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.Bus
import com.yatrasetu.app.domain.model.CabPricingConfig
import com.yatrasetu.app.domain.model.Flight
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.domain.model.Train
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class ServicesUiState(
    val temples: List<Temple> = emptyList(),
    val liveCrowdMap: Map<String, LiveCrowd> = emptyMap(),
    val trains: List<Train> = emptyList(),
    val buses: List<Bus> = emptyList(),
    val flights: List<Flight> = emptyList(),
    val stays: List<Stay> = emptyList(),
    val cabPricing: CabPricingConfig = CabPricingConfig(),
    val isSubmitting: Boolean = false,
    val confirmedBooking: BookingRecord? = null,
    val errorMessage: String? = null
)

class ServicesViewModel(
    private val uid: String,
    private val userName: String,
    catalogRepository: CatalogRepository,
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val isSubmitting = MutableStateFlow(false)
    private val confirmedBooking = MutableStateFlow<BookingRecord?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val catalogBundle = combine(
        catalogRepository.observeTemples(),
        catalogRepository.observeLiveCrowdMap(),
        catalogRepository.observeTrains(),
        catalogRepository.observeBuses(),
        catalogRepository.observeFlights()
    ) { temples, crowdMap, trains, buses, flights ->
        CatalogBundle(temples, crowdMap, trains, buses, flights)
    }

    val uiState: StateFlow<ServicesUiState> = combine(
        catalogBundle,
        catalogRepository.observeStays(),
        catalogRepository.observeCabPricing(),
        combine(isSubmitting, confirmedBooking, errorMessage) { sub, conf, err ->
            Triple(sub, conf, err)
        }
    ) { bundle, stays, cabConfig, status ->
        ServicesUiState(
            temples = bundle.temples,
            liveCrowdMap = bundle.crowdMap,
            trains = bundle.trains,
            buses = bundle.buses,
            flights = bundle.flights,
            stays = stays,
            cabPricing = cabConfig,
            isSubmitting = status.first,
            confirmedBooking = status.second,
            errorMessage = status.third
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ServicesUiState())

    fun submitBooking(
        templeId: String,
        serviceType: ServiceType,
        title: String,
        subtitle: String,
        travelDate: String,
        slotTime: String,
        devoteeCount: Int,
        hasSeniors: Boolean,
        amountInr: Int
    ) {
        if (isSubmitting.value) return
        viewModelScope.launch {
            isSubmitting.value = true
            errorMessage.value = null
            bookingRepository.createBooking(
                uid = uid,
                userName = userName,
                templeId = templeId,
                serviceType = serviceType,
                title = title,
                subtitle = subtitle,
                travelDate = travelDate,
                slotTime = slotTime,
                devoteeCount = devoteeCount,
                hasSeniors = hasSeniors,
                amountInr = amountInr
            ).fold(
                onSuccess = { record ->
                    confirmedBooking.value = record
                },
                onFailure = { err ->
                    errorMessage.value = err.localizedMessage ?: "Booking failed. Please try again."
                }
            )
            isSubmitting.value = false
        }
    }

    fun clearConfirmedBooking() {
        confirmedBooking.value = null
    }

    fun clearError() {
        errorMessage.value = null
    }

    private data class CatalogBundle(
        val temples: List<Temple>,
        val crowdMap: Map<String, LiveCrowd>,
        val trains: List<Train>,
        val buses: List<Bus>,
        val flights: List<Flight>
    )

    companion object {
        fun upcomingDates(days: Int = 7): List<String> {
            val fmt = SimpleDateFormat("EEE, dd MMM", Locale.ENGLISH)
            val cal = Calendar.getInstance()
            return List(days) { idx ->
                if (idx > 0) cal.add(Calendar.DAY_OF_MONTH, 1)
                fmt.format(cal.time)
            }
        }

        fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Int {
            val r = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLng = Math.toRadians(lng2 - lng1)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLng / 2) * sin(dLng / 2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            // Multiply straight-line distance by ~1.22 road factor
            return (r * c * 1.22).roundToInt().coerceAtLeast(18)
        }
    }

    class Factory(
        private val uid: String,
        private val userName: String,
        private val catalogRepository: CatalogRepository,
        private val bookingRepository: BookingRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ServicesViewModel(uid, userName, catalogRepository, bookingRepository) as T
        }
    }
}
