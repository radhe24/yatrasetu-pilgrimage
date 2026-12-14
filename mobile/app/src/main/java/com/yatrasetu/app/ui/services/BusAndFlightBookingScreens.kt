package com.yatrasetu.app.ui.services

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.trips.DigitalPassDialog
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.WarmSlate

@Composable
fun BusBookingScreen(
    uiState: ServicesUiState,
    onBack: () -> Unit,
    onSubmitBooking: (
        templeId: String,
        serviceType: ServiceType,
        title: String,
        subtitle: String,
        travelDate: String,
        slotTime: String,
        devoteeCount: Int,
        hasSeniors: Boolean,
        amountInr: Int
    ) -> Unit,
    onDismissConfirmation: () -> Unit,
    onGoToTrips: () -> Unit
) {
    val dates = remember { ServicesViewModel.upcomingDates(7) }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var seats by remember { mutableIntStateOf(2) }

    uiState.confirmedBooking?.let { booking ->
        DigitalPassDialog(
            booking = booking,
            onDismiss = {
                onDismissConfirmation()
                onGoToTrips()
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmSandstoneIvory)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BookingHeader(
                title = "Pilgrim Bus Coaches",
                subtitle = "APSRTC, TSRTC, UPSRTC & AC Volvo departures",
                onBack = onBack
            )
        }

        item {
            DateAndCountCard(
                dates = dates,
                selectedDate = selectedDate,
                onSelectDate = { selectedDate = it },
                countLabel = "Seats",
                count = seats,
                onDecrement = { if (seats > 1) seats-- },
                onIncrement = { if (seats < 6) seats++ }
            )
        }

        items(uiState.buses, key = { it.id }) { bus ->
            val total = bus.fare * seats
            val templeId = uiState.temples.firstOrNull {
                it.city.equals(bus.toCity, ignoreCase = true)
            }?.id.orEmpty()

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(bus.operator, style = MaterialTheme.typography.titleMedium, color = CharcoalInk)
                        Surface(shape = RoundedCornerShape(50), color = JadeTint) {
                            Text(
                                text = "${bus.seatsLeft} seats left",
                                style = MaterialTheme.typography.labelMedium,
                                color = SacredForestJade,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = "${bus.busType} · ${bus.fromCity} → ${bus.toCity}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${bus.depTime} – ${bus.arrTime} (${bus.durationHrs}h)",
                            style = MaterialTheme.typography.labelLarge,
                            color = CharcoalInk
                        )
                        Button(
                            onClick = {
                                onSubmitBooking(
                                    templeId,
                                    ServiceType.BUS,
                                    "${bus.operator} · ${bus.fromCity} → ${bus.toCity}",
                                    "${bus.busType} · $seats seat(s)",
                                    selectedDate,
                                    "${bus.depTime} – ${bus.arrTime}",
                                    seats,
                                    false,
                                    total
                                )
                            },
                            enabled = !uiState.isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Book · ₹$total")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FlightBookingScreen(
    uiState: ServicesUiState,
    onBack: () -> Unit,
    onSubmitBooking: (
        templeId: String,
        serviceType: ServiceType,
        title: String,
        subtitle: String,
        travelDate: String,
        slotTime: String,
        devoteeCount: Int,
        hasSeniors: Boolean,
        amountInr: Int
    ) -> Unit,
    onDismissConfirmation: () -> Unit,
    onGoToTrips: () -> Unit
) {
    val dates = remember { ServicesViewModel.upcomingDates(7) }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var flyers by remember { mutableIntStateOf(1) }

    uiState.confirmedBooking?.let { booking ->
        DigitalPassDialog(
            booking = booking,
            onDismiss = {
                onDismissConfirmation()
                onGoToTrips()
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmSandstoneIvory)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BookingHeader(
                title = "Pilgrim Flights",
                subtitle = "Direct flights to Tirupati (TIR), Varanasi (VNS) & Ayodhya (AYJ)",
                onBack = onBack
            )
        }

        item {
            DateAndCountCard(
                dates = dates,
                selectedDate = selectedDate,
                onSelectDate = { selectedDate = it },
                countLabel = "Travelers",
                count = flyers,
                onDecrement = { if (flyers > 1) flyers-- },
                onIncrement = { if (flyers < 6) flyers++ }
            )
        }

        items(uiState.flights, key = { it.id }) { flight ->
            val total = flight.fare * flyers
            val templeId = uiState.temples.firstOrNull {
                it.city.equals(flight.toCity, ignoreCase = true)
            }?.id.orEmpty()

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${flight.airline} · ${flight.flightNo}",
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalInk
                        )
                        Surface(shape = RoundedCornerShape(50), color = BrassTint) {
                            Text(
                                text = if (flight.stops == 0) "Non-stop · ${flight.durationMins}m" else "${flight.stops} stop",
                                style = MaterialTheme.typography.labelMedium,
                                color = CharcoalInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "${flight.fromCity} (${flight.fromIata}) → ${flight.toCity} (${flight.toIata})",
                        style = MaterialTheme.typography.bodyLarge,
                        color = CharcoalInk,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${flight.depTime} – ${flight.arrTime}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmSlate
                        )
                        Button(
                            onClick = {
                                onSubmitBooking(
                                    templeId,
                                    ServiceType.FLIGHT,
                                    "${flight.airline} ${flight.flightNo}",
                                    "${flight.fromIata} → ${flight.toIata} · $flyers traveler(s)",
                                    selectedDate,
                                    "${flight.depTime} – ${flight.arrTime}",
                                    flyers,
                                    false,
                                    total
                                )
                            },
                            enabled = !uiState.isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Book · ₹$total")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onBack,
            shape = RoundedCornerShape(14.dp),
            color = PureAlabaster,
            border = BorderStroke(1.dp, HairlineWarmStone),
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = CharcoalInk,
                modifier = Modifier.padding(12.dp)
            )
        }
        Column {
            Text(text = title, style = MaterialTheme.typography.headlineLarge, color = CharcoalInk)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = WarmSlate)
        }
    }
}

@Composable
private fun DateAndCountCard(
    dates: List<String>,
    selectedDate: String,
    onSelectDate: (String) -> Unit,
    countLabel: String,
    count: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = PureAlabaster,
        border = BorderStroke(1.dp, HairlineWarmStone),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(dates) { date ->
                    val selected = date == selectedDate
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectDate(date) },
                        label = { Text(date) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TerracottaTint,
                            selectedLabelColor = DeepTempleTerracotta
                        ),
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(countLabel, style = MaterialTheme.typography.titleMedium, color = CharcoalInk)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrement, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                    }
                    Text(count.toString(), style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onIncrement, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase")
                    }
                }
            }
        }
    }
}
