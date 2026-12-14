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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.yatrasetu.app.domain.model.Train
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

private val TrainRouteFilters = listOf("All", "Tirupati", "Varanasi", "Ayodhya", "Annavaram", "Bhadrachalam")

@Composable
fun TrainBookingScreen(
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
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var passengers by remember { mutableIntStateOf(2) }
    var seniorLowerBerth by remember { mutableStateOf(true) }
    var selectedCoachByTrain by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    uiState.confirmedBooking?.let { booking ->
        DigitalPassDialog(
            booking = booking,
            onDismiss = {
                onDismissConfirmation()
                onGoToTrips()
            }
        )
    }

    val filteredTrains = remember(uiState.trains, selectedFilter) {
        if (selectedFilter == "All") uiState.trains
        else uiState.trains.filter {
            it.toCity.contains(selectedFilter, ignoreCase = true) ||
                it.fromCity.contains(selectedFilter, ignoreCase = true)
        }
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
                        text = "Pilgrim Train Booking",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CharcoalInk
                    )
                    Text(
                        text = "IRCTC-aligned express & Vande Bharat schedules",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate
                    )
                }
            }
        }

        // Date + Passenger + Lower berth card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dates) { date ->
                            val selected = date == selectedDate
                            FilterChip(
                                selected = selected,
                                onClick = { selectedDate = date },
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
                        Text("Passengers", style = MaterialTheme.typography.titleMedium, color = CharcoalInk)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (passengers > 1) passengers-- },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                            }
                            Text(passengers.toString(), style = MaterialTheme.typography.titleMedium)
                            IconButton(
                                onClick = { if (passengers < 6) passengers++ },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Prefer Lower Berth (Senior Citizens)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalInk
                        )
                        Switch(
                            checked = seniorLowerBerth,
                            onCheckedChange = { seniorLowerBerth = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = SacredForestJade)
                        )
                    }
                }
            }
        }

        // Destination filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TrainRouteFilters) { filter ->
                    val selected = filter == selectedFilter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = PureAlabaster,
                            selectedContainerColor = TerracottaTint,
                            selectedLabelColor = DeepTempleTerracotta
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HairlineWarmStone,
                            selectedBorderColor = DeepTempleTerracotta
                        ),
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                }
            }
        }

        items(filteredTrains, key = { it.id }) { train ->
            val selectedCoach = selectedCoachByTrain[train.id]
                ?: if (train.fares.containsKey("3A")) "3A" else train.fares.keys.firstOrNull() ?: "SL"

            TrainOptionCard(
                train = train,
                selectedCoach = selectedCoach,
                passengers = passengers,
                isSubmitting = uiState.isSubmitting,
                onSelectCoach = { coach ->
                    selectedCoachByTrain = selectedCoachByTrain + (train.id to coach)
                },
                onBook = {
                    val unitFare = train.fares[selectedCoach] ?: 450
                    val total = unitFare * passengers
                    val templeMatch = uiState.temples.firstOrNull {
                        it.hubStation.equals(train.toCode, ignoreCase = true)
                    }?.id.orEmpty()

                    onSubmitBooking(
                        templeMatch,
                        ServiceType.TRAIN,
                        "${train.trainNo} ${train.name}",
                        "${train.fromCode} → ${train.toCode} · Class $selectedCoach" +
                            if (seniorLowerBerth) " · Lower Berth Pref" else "",
                        selectedDate,
                        "${train.depTime} – ${train.arrTime}",
                        passengers,
                        seniorLowerBerth,
                        total
                    )
                }
            )
        }
    }
}

@Composable
private fun TrainOptionCard(
    train: Train,
    selectedCoach: String,
    passengers: Int,
    isSubmitting: Boolean,
    onSelectCoach: (String) -> Unit,
    onBook: () -> Unit
) {
    val unitFare = train.fares[selectedCoach] ?: 450
    val totalFare = unitFare * passengers

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureAlabaster,
        border = BorderStroke(1.dp, HairlineWarmStone),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${train.trainNo} · ${train.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = CharcoalInk
                    )
                    Text(
                        text = "${train.fromCity} (${train.fromCode}) → ${train.toCity} (${train.toCode})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = BrassTint) {
                    Text(
                        text = train.duration,
                        style = MaterialTheme.typography.labelMedium,
                        color = CharcoalInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Dep ${train.depTime}",
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalInk
                )
                Text(
                    text = train.runDays.joinToString(", "),
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSlate
                )
                Text(
                    text = "Arr ${train.arrTime}",
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalInk
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("SL", "3A", "2A").forEach { coach ->
                    val fare = train.fares[coach] ?: return@forEach
                    val seats = train.seatsLeft[coach] ?: 12
                    val selected = coach == selectedCoach
                    Surface(
                        onClick = { onSelectCoach(coach) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) TerracottaTint else JadeTint.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) DeepTempleTerracotta else HairlineWarmStone
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$coach · ₹$fare",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) DeepTempleTerracotta else CharcoalInk,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$seats avl",
                                style = MaterialTheme.typography.labelMedium,
                                color = SacredForestJade
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onBook,
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("Book $passengers × $selectedCoach · ₹$totalFare")
            }
        }
    }
}
