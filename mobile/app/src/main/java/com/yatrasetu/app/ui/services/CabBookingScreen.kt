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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.trips.DigitalPassDialog
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.WarmSlate

private enum class CabVehicle(val label: String, val seats: Int, val subtitle: String) {
    HATCHBACK("Hatchback AC", 4, "WagonR / Swift · Ideal for 2–3 pilgrims"),
    SEDAN("Sedan AC", 4, "Dzire / Etios · Extra boot space"),
    INNOVA("Innova Crysta AC", 6, "Senior-friendly captain seats")
}

@Composable
fun CabBookingScreen(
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
    var pickupId by remember { mutableStateOf("tirupati") }
    var dropId by remember { mutableStateOf("srikalahasti") }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var selectedVehicle by remember { mutableStateOf(CabVehicle.SEDAN) }

    LaunchedEffect(uiState.temples) {
        if (uiState.temples.size >= 2) {
            if (uiState.temples.none { it.id == pickupId }) pickupId = uiState.temples[0].id
            if (uiState.temples.none { it.id == dropId }) dropId = uiState.temples[1].id
        }
    }

    uiState.confirmedBooking?.let { booking ->
        DigitalPassDialog(
            booking = booking,
            onDismiss = {
                onDismissConfirmation()
                onGoToTrips()
            }
        )
    }

    val pickupTemple = uiState.temples.firstOrNull { it.id == pickupId }
    val dropTemple = uiState.temples.firstOrNull { it.id == dropId }

    val distanceKm = remember(pickupTemple, dropTemple) {
        if (pickupTemple == null || dropTemple == null || pickupTemple.id == dropTemple.id) {
            38
        } else {
            ServicesViewModel.haversineKm(
                pickupTemple.lat,
                pickupTemple.lng,
                dropTemple.lat,
                dropTemple.lng
            )
        }
    }

    val pricing = uiState.cabPricing
    val perKmRate = when (selectedVehicle) {
        CabVehicle.HATCHBACK -> pricing.hatchbackPerKm
        CabVehicle.SEDAN -> pricing.sedanPerKm
        CabVehicle.INNOVA -> pricing.innovaPerKm
    }
    val driverAllowance = if (distanceKm > 150) pricing.longDriverAllowance else pricing.shortDriverAllowance
    val distanceFare = distanceKm * perKmRate
    val totalFare = distanceFare + driverAllowance

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmSandstoneIvory)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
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
                    Text(
                        text = "Inter-Temple Cab",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CharcoalInk
                    )
                    Text(
                        text = "Transparent Firestore per-km pricing",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate
                    )
                }
            }
        }

        if (uiState.temples.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pickup Shrine / Hub", style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.temples, key = { "p_${it.id}" }) { t ->
                            val selected = t.id == pickupId
                            FilterChip(
                                selected = selected,
                                onClick = { pickupId = t.id },
                                label = { Text(t.city) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = PureAlabaster,
                                    selectedContainerColor = TerracottaTint,
                                    selectedLabelColor = DeepTempleTerracotta
                                ),
                                modifier = Modifier.heightIn(min = 44.dp)
                            )
                        }
                    }

                    Text("Drop Shrine / Hub", style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.temples, key = { "d_${it.id}" }) { t ->
                            val selected = t.id == dropId
                            FilterChip(
                                selected = selected,
                                onClick = { dropId = t.id },
                                label = { Text(t.city) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = PureAlabaster,
                                    selectedContainerColor = JadeTint,
                                    selectedLabelColor = SacredForestJade
                                ),
                                modifier = Modifier.heightIn(min = 44.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(dates) { date ->
                    val selected = date == selectedDate
                    FilterChip(
                        selected = selected,
                        onClick = { selectedDate = date },
                        label = { Text(date) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = PureAlabaster,
                            selectedContainerColor = TerracottaTint,
                            selectedLabelColor = DeepTempleTerracotta
                        ),
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                }
            }
        }

        items(CabVehicle.entries) { vehicle ->
            val selected = vehicle == selectedVehicle
            val rate = when (vehicle) {
                CabVehicle.HATCHBACK -> pricing.hatchbackPerKm
                CabVehicle.SEDAN -> pricing.sedanPerKm
                CabVehicle.INNOVA -> pricing.innovaPerKm
            }
            val est = distanceKm * rate + driverAllowance

            Surface(
                onClick = { selectedVehicle = vehicle },
                shape = RoundedCornerShape(20.dp),
                color = if (selected) TerracottaTint else PureAlabaster,
                border = BorderStroke(1.dp, if (selected) DeepTempleTerracotta else HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vehicle.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalInk
                        )
                        Text(
                            text = "${vehicle.subtitle} · ₹$rate/km",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSlate
                        )
                    }
                    Text(
                        text = "₹$est",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepTempleTerracotta,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Fare Breakdown ($distanceKm km)",
                        style = MaterialTheme.typography.titleMedium,
                        color = CharcoalInk
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$distanceKm km × ₹$perKmRate/km", color = WarmSlate)
                        Text("₹$distanceFare", fontWeight = FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Driver & Toll Allowance", color = WarmSlate)
                        Text("₹$driverAllowance", fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(color = HairlineWarmStone)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Cab Fare", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "₹$totalFare",
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepTempleTerracotta,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            val fromName = pickupTemple?.city ?: "Tirupati"
                            val toName = dropTemple?.city ?: "Srikalahasti"
                            onSubmitBooking(
                                dropTemple?.id.orEmpty(),
                                ServiceType.CAB,
                                "${selectedVehicle.label} · $fromName → $toName",
                                "$distanceKm km · Includes ₹$driverAllowance driver allowance",
                                selectedDate,
                                "07:00 AM Pickup",
                                selectedVehicle.seats,
                                selectedVehicle == CabVehicle.INNOVA,
                                totalFare
                            )
                        },
                        enabled = !uiState.isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                    ) {
                        Text("Confirm Cab · ₹$totalFare")
                    }
                }
            }
        }
    }
}
