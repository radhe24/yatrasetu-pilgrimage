package com.yatrasetu.app.ui.services

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.SacredForestJade

private val CustomBusCoaches = listOf(
    "AC Seater" to 650,
    "AC Sleeper" to 1150,
    "Volvo Multi-Axle" to 1450
)

private val FlightCabins = listOf(
    "Economy" to 4299,
    "Flex Plus" to 5699,
    "Business" to 11900
)

@Composable
fun BusBookingScreen(
    uiState: ServicesUiState,
    cartCount: Int = 0,
    onOpenCart: () -> Unit = {},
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
    onAddToCart: (
        templeId: String,
        serviceType: ServiceType,
        title: String,
        subtitle: String,
        travelDate: String,
        slotTime: String,
        devoteeCount: Int,
        hasSeniors: Boolean,
        amountInr: Int
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> }
) {
    val dates = remember { ServicesViewModel.upcomingDates(7) }
    var fromQuery by remember { mutableStateOf("") }
    var toQuery by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var seats by remember { mutableIntStateOf(2) }
    var customBusIdx by remember { mutableIntStateOf(1) }

    val filteredBuses = remember(uiState.buses, fromQuery, toQuery) {
        val fq = fromQuery.trim()
        val tq = toQuery.trim()
        uiState.buses.filter { bus ->
            (fq.isEmpty() || bus.fromCity.contains(fq, ignoreCase = true)) &&
                (tq.isEmpty() || bus.toCity.contains(tq, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BookingHeader(
                title = "Intercity Bus Coaches",
                subtitle = "Volvo AC, Sleeper & RTC buses · Cart & UPI Checkout",
                cartCount = cartCount,
                onOpenCart = onOpenCart,
                onBack = onBack
            )
        }

        item {
            RouteFilterCard(
                fromValue = fromQuery,
                toValue = toQuery,
                fromLabel = "From City",
                toLabel = "To City",
                onFromChange = { fromQuery = it },
                onToChange = { toQuery = it },
                onSwap = {
                    val tmp = fromQuery
                    fromQuery = toQuery
                    toQuery = tmp
                }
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

        if (fromQuery.isNotBlank() || toQuery.isNotBlank() || filteredBuses.isEmpty()) {
            item {
                val origin = fromQuery.trim().ifBlank { "Departure City" }
                val dest = toQuery.trim().ifBlank { "Destination City" }
                val (coachType, unitFare) = CustomBusCoaches[customBusIdx]
                val totalCustom = unitFare * seats
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Book Intercity Bus · $origin → $dest",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CustomBusCoaches.indices.toList()) { idx ->
                                val item = CustomBusCoaches[idx]
                                FilterChip(
                                    selected = customBusIdx == idx,
                                    onClick = { customBusIdx = idx },
                                    label = { Text("${item.first} · ₹${item.second}") }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = {
                                    onAddToCart(
                                        "",
                                        ServiceType.BUS,
                                        "Express Coach · $origin → $dest",
                                        "$coachType · $seats seat(s) · Live GPS",
                                        selectedDate,
                                        "09:30 PM – 05:45 AM",
                                        seats,
                                        false,
                                        totalCustom
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("+ Cart")
                            }
                            Button(
                                onClick = {
                                    onSubmitBooking(
                                        "",
                                        ServiceType.BUS,
                                        "Express Coach · $origin → $dest",
                                        "$coachType · $seats seat(s) · Live GPS",
                                        selectedDate,
                                        "09:30 PM – 05:45 AM",
                                        seats,
                                        false,
                                        totalCustom
                                    )
                                },
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Book $seats Seat(s) · ₹$totalCustom")
                            }
                        }
                    }
                }
            }
        }

        items(filteredBuses, key = { it.id }) { bus ->
            val total = bus.fare * seats
            val templeId = uiState.temples.firstOrNull {
                it.city.equals(bus.toCity, ignoreCase = true)
            }?.id.orEmpty()

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                        Text(bus.operator, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${bus.depTime} – ${bus.arrTime} (${bus.durationHrs}h)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = {
                                    onAddToCart(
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
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("+ Cart", maxLines = 1, softWrap = false)
                            }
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
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Book · ₹$total", maxLines = 1, softWrap = false)
                            }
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
    cartCount: Int = 0,
    onOpenCart: () -> Unit = {},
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
    onAddToCart: (
        templeId: String,
        serviceType: ServiceType,
        title: String,
        subtitle: String,
        travelDate: String,
        slotTime: String,
        devoteeCount: Int,
        hasSeniors: Boolean,
        amountInr: Int
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> }
) {
    val dates = remember { ServicesViewModel.upcomingDates(7) }
    var fromQuery by remember { mutableStateOf("") }
    var toQuery by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var flyers by remember { mutableIntStateOf(1) }
    var cabinIdx by remember { mutableIntStateOf(0) }

    val filteredFlights = remember(uiState.flights, fromQuery, toQuery) {
        val fq = fromQuery.trim()
        val tq = toQuery.trim()
        uiState.flights.filter { flt ->
            (fq.isEmpty() || flt.fromCity.contains(fq, ignoreCase = true) || flt.fromIata.contains(fq, ignoreCase = true)) &&
                (tq.isEmpty() || flt.toCity.contains(tq, ignoreCase = true) || flt.toIata.contains(tq, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BookingHeader(
                title = "Airplane & Flight Booking",
                subtitle = "Cabin, baggage & traveller details · 5:00 UPI checkout",
                cartCount = cartCount,
                onOpenCart = onOpenCart,
                onBack = onBack
            )
        }

        item {
            RouteFilterCard(
                fromValue = fromQuery,
                toValue = toQuery,
                fromLabel = "From City / Airport (e.g. DEL, HYD)",
                toLabel = "To City / Airport (e.g. BLR, TIR, BOM)",
                onFromChange = { fromQuery = it },
                onToChange = { toQuery = it },
                onSwap = {
                    val tmp = fromQuery
                    fromQuery = toQuery
                    toQuery = tmp
                }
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

        if (fromQuery.isNotBlank() || toQuery.isNotBlank() || filteredFlights.isEmpty()) {
            item {
                val origin = fromQuery.trim().ifBlank { "Origin Airport" }
                val dest = toQuery.trim().ifBlank { "Destination Airport" }
                val (cabin, unitFare) = FlightCabins[cabinIdx]
                val totalCustom = unitFare * flyers
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Book Direct Flight · $origin → $dest",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(FlightCabins.indices.toList()) { idx ->
                                val item = FlightCabins[idx]
                                FilterChip(
                                    selected = cabinIdx == idx,
                                    onClick = { cabinIdx = idx },
                                    label = { Text("${item.first} · ₹${item.second}") }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = {
                                    onAddToCart(
                                        "",
                                        ServiceType.FLIGHT,
                                        "IndiGo 6E-418 · $origin → $dest",
                                        "$cabin Cabin · $flyers traveler(s) · Web Check-in Ready",
                                        selectedDate,
                                        "08:20 AM – 10:15 AM",
                                        flyers,
                                        false,
                                        totalCustom
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("+ Cart")
                            }
                            Button(
                                onClick = {
                                    onSubmitBooking(
                                        "",
                                        ServiceType.FLIGHT,
                                        "IndiGo 6E-418 · $origin → $dest",
                                        "$cabin Cabin · $flyers traveler(s) · Web Check-in Ready",
                                        selectedDate,
                                        "08:20 AM – 10:15 AM",
                                        flyers,
                                        false,
                                        totalCustom
                                    )
                                },
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Book Flight ($cabin) · ₹$totalCustom")
                            }
                        }
                    }
                }
            }
        }

        items(filteredFlights, key = { it.id }) { flight ->
            val cabinMultiplier = when (cabinIdx) {
                1 -> 1.25
                2 -> 2.3
                else -> 1.0
            }
            val total = (flight.fare * cabinMultiplier * flyers).toInt()
            val templeId = uiState.temples.firstOrNull {
                it.city.equals(flight.toCity, ignoreCase = true)
            }?.id.orEmpty()

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                            color = MaterialTheme.colorScheme.onSurface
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
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${flight.depTime} – ${flight.arrTime}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = {
                                    onAddToCart(
                                        templeId,
                                        ServiceType.FLIGHT,
                                        "${flight.airline} ${flight.flightNo}",
                                        "${flight.fromIata} → ${flight.toIata} · $flyers traveler(s) · ${FlightCabins[cabinIdx].first}",
                                        selectedDate,
                                        "${flight.depTime} – ${flight.arrTime}",
                                        flyers,
                                        false,
                                        total
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("+ Cart", maxLines = 1, softWrap = false)
                            }
                            Button(
                                onClick = {
                                    onSubmitBooking(
                                        templeId,
                                        ServiceType.FLIGHT,
                                        "${flight.airline} ${flight.flightNo}",
                                        "${flight.fromIata} → ${flight.toIata} · $flyers traveler(s) · ${FlightCabins[cabinIdx].first}",
                                        selectedDate,
                                        "${flight.depTime} – ${flight.arrTime}",
                                        flyers,
                                        false,
                                        total
                                    )
                                },
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Book · ₹$total", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteFilterCard(
    fromValue: String,
    toValue: String,
    fromLabel: String,
    toLabel: String,
    onFromChange: (String) -> Unit,
    onToChange: (String) -> Unit,
    onSwap: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = fromValue,
                    onValueChange = onFromChange,
                    label = { Text(fromLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = toValue,
                    onValueChange = onToChange,
                    label = { Text(toLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Surface(
                onClick = onSwap,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PilgrimIcon(
                        imageVector = PilgrimIcons.SwapArrows,
                        contentDescription = "Swap cities",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingHeader(
    title: String,
    subtitle: String,
    cartCount: Int = 0,
    onOpenCart: () -> Unit = {},
    onBack: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onBack,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(48.dp)
        ) {
            PilgrimIcon(
                imageVector = PilgrimIcons.BackArrow,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(12.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (cartCount > 0) {
            Surface(
                onClick = onOpenCart,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "Cart ($cartCount)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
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
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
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
                Text(countLabel, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrement, modifier = Modifier.size(48.dp)) {
                        PilgrimIcon(PilgrimIcons.MinusLine, contentDescription = "Decrease", modifier = Modifier.size(20.dp))
                    }
                    Text(count.toString(), style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onIncrement, modifier = Modifier.size(48.dp)) {
                        PilgrimIcon(PilgrimIcons.AddPlus, contentDescription = "Increase", modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
