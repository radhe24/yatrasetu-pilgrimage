package com.yatrasetu.app.ui.services

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.SacredForestJade
import kotlin.math.roundToInt

private enum class RideVehicle(
    val label: String,
    val seats: Int,
    val subtitle: String,
    val fixedPerKm: Int?,
    val baseFare: Int,
    val icon: ImageVector
) {
    MOTO("Bike Moto", 1, "Fastest solo ride · Beats traffic", 7, 20, PilgrimIcons.MotoBike),
    AUTO("Auto", 3, "Everyday quick point-to-point", 10, 30, PilgrimIcons.YatraRathTaxi),
    HATCHBACK("Mini AC", 4, "WagonR / Swift · Ideal for 2–3", null, 50, PilgrimIcons.YatraRathTaxi),
    SEDAN("Prime Sedan", 4, "Dzire / Etios · Extra luggage", null, 70, PilgrimIcons.YatraRathTaxi),
    INNOVA("Innova SUV", 6, "Senior-friendly captain seats", null, 120, PilgrimIcons.YatraRathTaxi)
}

private val QuickHubPresets = listOf(
    "Current Location",
    "Railway Station",
    "Airport Terminal",
    "Bus Stand",
    "Tirupati",
    "Hyderabad",
    "Bengaluru",
    "New Delhi",
    "Mumbai",
    "Varanasi"
)

private val PickupSlots = listOf(
    "Now (4 min ETA)",
    "In 30 mins",
    "07:00 AM",
    "10:00 AM",
    "06:00 PM"
)

@Composable
fun CabBookingScreen(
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
    var pickupText by remember { mutableStateOf("Current Location") }
    var dropText by remember { mutableStateOf("Railway Station") }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var selectedPickupTime by remember { mutableStateOf(PickupSlots.first()) }
    var selectedVehicle by remember { mutableStateOf(RideVehicle.AUTO) }
    var customDistanceKm by remember { mutableIntStateOf(12) }

    val pickupTemple = uiState.temples.firstOrNull {
        it.city.equals(pickupText.trim(), ignoreCase = true) ||
            it.name.equals(pickupText.trim(), ignoreCase = true)
    }
    val dropTemple = uiState.temples.firstOrNull {
        it.city.equals(dropText.trim(), ignoreCase = true) ||
            it.name.equals(dropText.trim(), ignoreCase = true)
    }

    val effectiveDistanceKm = remember(pickupTemple, dropTemple, customDistanceKm) {
        if (pickupTemple != null && dropTemple != null && pickupTemple.id != dropTemple.id) {
            ServicesViewModel.haversineKm(
                pickupTemple.lat,
                pickupTemple.lng,
                dropTemple.lat,
                dropTemple.lng
            )
        } else {
            customDistanceKm
        }
    }

    val pricing = uiState.cabPricing
    val perKmRate = when (selectedVehicle) {
        RideVehicle.MOTO -> 7
        RideVehicle.AUTO -> 10
        RideVehicle.HATCHBACK -> pricing.hatchbackPerKm
        RideVehicle.SEDAN -> pricing.sedanPerKm
        RideVehicle.INNOVA -> pricing.innovaPerKm
    }
    val allowance = when {
        effectiveDistanceKm <= 35 -> selectedVehicle.baseFare
        effectiveDistanceKm > 150 -> pricing.longDriverAllowance
        else -> pricing.shortDriverAllowance
    }
    val distanceFare = effectiveDistanceKm * perKmRate
    val totalFare = distanceFare + allowance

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
                    Text(
                        text = "Rides, Auto & Cabs",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Instant ride checkout · Verified 5:00 UPI payment",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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

        // Custom Pickup & Drop Card with Swap + Quick Hub Chips
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = pickupText,
                                onValueChange = { pickupText = it },
                                label = { Text("Pickup Location") },
                                leadingIcon = {
                                    PilgrimIcon(
                                        imageVector = PilgrimIcons.MapPin,
                                        contentDescription = null,
                                        tint = SacredForestJade,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = dropText,
                                onValueChange = { dropText = it },
                                label = { Text("Drop Destination") },
                                leadingIcon = {
                                    PilgrimIcon(
                                        imageVector = PilgrimIcons.MapPin,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Surface(
                            onClick = {
                                val prev = pickupText
                                pickupText = dropText
                                dropText = prev
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                PilgrimIcon(
                                    imageVector = PilgrimIcons.SwapArrows,
                                    contentDescription = "Swap pickup and drop",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Quick Drop Presets",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(QuickHubPresets) { preset ->
                            FilterChip(
                                selected = dropText.equals(preset, ignoreCase = true),
                                onClick = { dropText = preset },
                                label = { Text(preset) }
                            )
                        }
                        items(uiState.temples, key = { "hub_${it.id}" }) { t ->
                            FilterChip(
                                selected = dropText.equals(t.city, ignoreCase = true),
                                onClick = { dropText = t.city },
                                label = { Text(t.city) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Estimated Distance", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "$effectiveDistanceKm km",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (pickupTemple == null || dropTemple == null || pickupTemple.id == dropTemple.id) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(5, 12, 25, 60, 120)) { km ->
                                FilterChip(
                                    selected = customDistanceKm == km,
                                    onClick = { customDistanceKm = km },
                                    label = { Text("$km km") }
                                )
                            }
                        }
                        Slider(
                            value = customDistanceKm.toFloat(),
                            onValueChange = { customDistanceKm = it.roundToInt().coerceIn(2, 300) },
                            valueRange = 2f..300f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }

        // Date & Pickup Time Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dates) { date ->
                        FilterChip(
                            selected = date == selectedDate,
                            onClick = { selectedDate = date },
                            label = { Text(date) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PickupSlots) { slot ->
                        FilterChip(
                            selected = slot == selectedPickupTime,
                            onClick = { selectedPickupTime = slot },
                            label = { Text(slot) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = JadeTint,
                                selectedLabelColor = SacredForestJade
                            )
                        )
                    }
                }
            }
        }

        // Ride Tiers (Bike, Auto, Mini, Sedan, SUV)
        items(RideVehicle.entries) { vehicle ->
            val selected = vehicle == selectedVehicle
            val rate = vehicle.fixedPerKm ?: when (vehicle) {
                RideVehicle.HATCHBACK -> pricing.hatchbackPerKm
                RideVehicle.SEDAN -> pricing.sedanPerKm
                RideVehicle.INNOVA -> pricing.innovaPerKm
                else -> 10
            }
            val tierAllowance = when {
                effectiveDistanceKm <= 35 -> vehicle.baseFare
                effectiveDistanceKm > 150 -> pricing.longDriverAllowance
                else -> pricing.shortDriverAllowance
            }
            val est = effectiveDistanceKm * rate + tierAllowance

            Surface(
                onClick = { selectedVehicle = vehicle },
                shape = RoundedCornerShape(18.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.2.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                PilgrimIcon(
                                    imageVector = vehicle.icon,
                                    contentDescription = vehicle.label,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "${vehicle.label} (${vehicle.seats} seat)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${vehicle.subtitle} · ₹$rate/km",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "₹$est",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Fare Breakdown & Instant Book Button
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Fare Summary ($effectiveDistanceKm km)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$effectiveDistanceKm km × ₹$perKmRate/km", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$distanceFare", fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Base / Driver Allowance", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$allowance", fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Ride Fare", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "₹$totalFare",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = {
                                val fromName = pickupText.trim().ifBlank { "Current Location" }
                                val toName = dropText.trim().ifBlank { "Destination" }
                                onAddToCart(
                                    dropTemple?.id.orEmpty(),
                                    ServiceType.CAB,
                                    "${selectedVehicle.label} · $fromName → $toName",
                                    "$effectiveDistanceKm km · Live OTP Ride",
                                    selectedDate,
                                    selectedPickupTime,
                                    selectedVehicle.seats,
                                    selectedVehicle == RideVehicle.INNOVA,
                                    totalFare
                                )
                            },
                            enabled = pickupText.isNotBlank() && dropText.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 52.dp)
                        ) {
                            Text("+ Cart")
                        }
                        Button(
                            onClick = {
                                val fromName = pickupText.trim().ifBlank { "Current Location" }
                                val toName = dropText.trim().ifBlank { "Destination" }
                                onSubmitBooking(
                                    dropTemple?.id.orEmpty(),
                                    ServiceType.CAB,
                                    "${selectedVehicle.label} · $fromName → $toName",
                                    "$effectiveDistanceKm km · Live OTP Ride · Captain assigned",
                                    selectedDate,
                                    selectedPickupTime,
                                    selectedVehicle.seats,
                                    selectedVehicle == RideVehicle.INNOVA,
                                    totalFare
                                )
                            },
                            enabled = !uiState.isSubmitting && pickupText.isNotBlank() && dropText.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                        ) {
                            Text(
                                text = "Book ${selectedVehicle.label} · ₹$totalFare",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
