package com.yatrasetu.app.ui.services

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.components.LiveCrowdPulseBadge
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.trips.DigitalPassDialog
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.WarmLimestone
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.WarmSlate

private val DarshanSlots = listOf(
    "06:00 AM Suprabhatam",
    "09:30 AM Morning",
    "04:00 PM Evening",
    "07:30 PM Sandhya"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DarshanBookingScreen(
    uiState: ServicesUiState,
    initialTempleId: String,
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
    var selectedTempleId by remember { mutableStateOf(initialTempleId) }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var selectedSlot by remember { mutableStateOf(DarshanSlots[1]) }
    var devoteeCount by remember { mutableIntStateOf(2) }
    var hasSeniors by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.temples, initialTempleId) {
        if (selectedTempleId.isBlank() && uiState.temples.isNotEmpty()) {
            selectedTempleId = uiState.temples.first().id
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

    val selectedTemple = uiState.temples.firstOrNull { it.id == selectedTempleId } ?: uiState.temples.firstOrNull()
    val liveCrowd = selectedTemple?.let { uiState.liveCrowdMap[it.id] }
    val perDevoteeFee = selectedTemple?.specialDarshanInr ?: 300
    val totalAmount = perDevoteeFee * devoteeCount

    Scaffold(
        containerColor = WarmSandstoneIvory,
        bottomBar = {
            if (selectedTemple != null) {
                Surface(
                    color = PureAlabaster,
                    border = BorderStroke(1.dp, HairlineWarmStone),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (totalAmount == 0) "Free Pass" else "₹$totalAmount",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CharcoalInk,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$devoteeCount devotee(s) · $selectedDate",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmSlate
                            )
                        }

                        Button(
                            onClick = {
                                onSubmitBooking(
                                    selectedTemple.id,
                                    ServiceType.DARSHAN,
                                    selectedTemple.name,
                                    "Special Entry Darshan · ${selectedTemple.city}",
                                    selectedDate,
                                    selectedSlot,
                                    devoteeCount,
                                    hasSeniors,
                                    totalAmount
                                )
                            },
                            enabled = !uiState.isSubmitting,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta),
                            modifier = Modifier.heightIn(min = 52.dp)
                        ) {
                            if (uiState.isSubmitting) {
                                CircularProgressIndicator(
                                    color = PureAlabaster,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text("Confirm Darshan Pass")
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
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
                            text = "Book Temple Darshan",
                            style = MaterialTheme.typography.headlineLarge,
                            color = CharcoalInk
                        )
                        Text(
                            text = "Official e-Pass with live crowd check",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSlate
                        )
                    }
                }
            }

            if (uiState.temples.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = WarmLimestone,
                        border = BorderStroke(1.dp, HairlineWarmStone),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No temples loaded yet. Please tap 'Initialize YatraSetu Firestore Catalog' on the Explore screen first.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalInk,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                // Temple selector
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "1. Select Sacred Shrine",
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalInk
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(uiState.temples, key = { it.id }) { temple ->
                                val selected = temple.id == selectedTemple?.id
                                Surface(
                                    onClick = { selectedTempleId = temple.id },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) TerracottaTint else PureAlabaster,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) DeepTempleTerracotta else HairlineWarmStone
                                    ),
                                    shadowElevation = if (selected) 2.dp else 1.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        TemplePhotoBanner(
                                            imageUrl = temple.imageUrl,
                                            contentDescription = temple.name,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = temple.city,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) DeepTempleTerracotta else CharcoalInk,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (temple.specialDarshanInr == 0) "Free" else "₹${temple.specialDarshanInr}/person",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = WarmSlate
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        selectedTemple?.let { temple ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = PureAlabaster,
                                border = BorderStroke(1.dp, HairlineWarmStone),
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TemplePhotoBanner(
                                        imageUrl = temple.imageUrl,
                                        contentDescription = temple.name,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        LiveCrowdPulseBadge(liveCrowd = liveCrowd)
                                        Text(
                                            text = temple.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CharcoalInk
                                        )
                                        Text(
                                            text = temple.dressCode,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = WarmSlate
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Heavy Crowd Warning
                if (liveCrowd?.status.equals("HEAVY", ignoreCase = true)) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CrimsonTint,
                            border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = VermilionCrimson
                                )
                                Text(
                                    text = "Heavy crowd surge right now (~${liveCrowd?.waitMins}m wait). Consider early Suprabhatam 06:00 AM slot or next weekday.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VermilionCrimson
                                )
                            }
                        }
                    }
                }

                // Date chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "2. Choose Date",
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalInk
                        )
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
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = HairlineWarmStone,
                                        selectedBorderColor = DeepTempleTerracotta
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }

                // Time slots
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "3. Choose Darshan Slot",
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalInk
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DarshanSlots.forEach { slot ->
                                val selected = slot == selectedSlot
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedSlot = slot },
                                    label = { Text(slot) },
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
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }

                // Devotee stepper & senior fast-track
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureAlabaster,
                        border = BorderStroke(1.dp, HairlineWarmStone),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Devotees",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CharcoalInk
                                    )
                                    Text(
                                        text = "Up to 6 pilgrims per QR pass",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmSlate
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (devoteeCount > 1) devoteeCount-- },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                                    }
                                    Text(
                                        text = devoteeCount.toString(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CharcoalInk,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { if (devoteeCount < 6) devoteeCount++ },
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Senior Citizen Priority Queue",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CharcoalInk
                                    )
                                    Text(
                                        text = "Enables wheelchair & ramp gate access (Age 60+)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmSlate
                                    )
                                }
                                Switch(
                                    checked = hasSeniors,
                                    onCheckedChange = { hasSeniors = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureAlabaster,
                                        checkedTrackColor = SacredForestJade
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
