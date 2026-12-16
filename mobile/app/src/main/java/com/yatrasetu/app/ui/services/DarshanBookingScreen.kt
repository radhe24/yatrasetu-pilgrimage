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
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.TempleTimeSlot
import com.yatrasetu.app.ui.components.LiveCrowdPulseBadge
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.VermilionCrimson

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DarshanBookingScreen(
    uiState: ServicesUiState,
    initialTempleId: String,
    cartCount: Int = 0,
    onOpenCart: () -> Unit = {},
    onTempleSelected: (String) -> Unit = {},
    onSeedStarterSlotsIfEmpty: (String, Int) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    onSubmitDarshanWithSlot: (
        templeId: String,
        title: String,
        subtitle: String,
        travelDate: String,
        slotId: String,
        slotLabel: String,
        slotTiming: String,
        devoteeCount: Int,
        hasSeniors: Boolean,
        amountInr: Int
    ) -> Unit,
    onAddDarshanToCartWithSlot: (
        templeId: String,
        title: String,
        subtitle: String,
        travelDate: String,
        slotId: String,
        slotLabel: String,
        slotTiming: String,
        devoteeCount: Int,
        hasSeniors: Boolean,
        amountInr: Int
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> }
) {
    val dates = remember { ServicesViewModel.upcomingDates(7) }
    var selectedTempleId by remember { mutableStateOf(initialTempleId) }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var selectedSlotId by remember { mutableStateOf("") }
    var devoteeCount by remember { mutableIntStateOf(2) }
    var hasSeniors by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.temples, initialTempleId) {
        val resolved = if (selectedTempleId.isNotBlank()) {
            selectedTempleId
        } else {
            uiState.temples.firstOrNull()?.id.orEmpty()
        }
        if (resolved.isNotBlank()) {
            selectedTempleId = resolved
            onTempleSelected(resolved)
        }
    }

    LaunchedEffect(selectedTempleId) {
        if (selectedTempleId.isNotBlank()) {
            onTempleSelected(selectedTempleId)
        }
    }

    val liveSlots = uiState.darshanTimeSlots
    LaunchedEffect(liveSlots, selectedTempleId) {
        val currentValid = liveSlots.firstOrNull { it.id == selectedSlotId && !it.isClosedOrFull }
        if (currentValid == null) {
            selectedSlotId = liveSlots.firstOrNull { !it.isClosedOrFull }?.id
                ?: liveSlots.firstOrNull()?.id.orEmpty()
        }
    }

    val selectedTemple = uiState.temples.firstOrNull { it.id == selectedTempleId } ?: uiState.temples.firstOrNull()
    val selectedSlotObj: TempleTimeSlot? = liveSlots.firstOrNull { it.id == selectedSlotId }
    val slotBookable = selectedSlotObj != null && !selectedSlotObj.isClosedOrFull &&
        devoteeCount <= selectedSlotObj.remainingSeats
    val liveCrowd = selectedTemple?.let { uiState.liveCrowdMap[it.id] }
    val isTodaySelected = selectedDate == dates.first()
    val selectedDayKey = selectedDate.substringBefore(",").trim()
    val effectiveDateCrowd: LiveCrowd? = if (isTodaySelected) {
        liveCrowd
    } else {
        val forecastStatus = selectedTemple?.crowdForecast?.get(selectedDayKey) ?: "LOW"
        val wait = when (forecastStatus.uppercase()) {
            "HEAVY" -> 95
            "MODERATE" -> 42
            else -> 15
        }
        LiveCrowd(
            templeId = selectedTemple?.id.orEmpty(),
            status = forecastStatus,
            waitMins = wait
        )
    }
    val perDevoteeFee = selectedTemple?.specialDarshanInr ?: 300
    val totalAmount = perDevoteeFee * devoteeCount

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (selectedTemple != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (totalAmount == 0) "Free Pass" else "₹$totalAmount",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = if (selectedSlotObj == null) {
                                    "Select a live DB slot above"
                                } else if (!slotBookable) {
                                    "Slot closed / full (${selectedSlotObj.remainingSeats} left)"
                                } else {
                                    "$devoteeCount pax · $selectedDate · ${selectedSlotObj.label}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = if (slotBookable || selectedSlotObj == null) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    VermilionCrimson
                                }
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = {
                                    val slot = selectedSlotObj ?: return@OutlinedButton
                                    onAddDarshanToCartWithSlot(
                                        selectedTemple.id,
                                        selectedTemple.name,
                                        "Special Entry Darshan · ${selectedTemple.city}",
                                        selectedDate,
                                        slot.id,
                                        slot.label,
                                        slot.timeRangeLabel,
                                        devoteeCount,
                                        hasSeniors,
                                        totalAmount
                                    )
                                },
                                enabled = slotBookable,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("+ Cart", maxLines = 1, softWrap = false)
                            }

                            Button(
                                onClick = {
                                    val slot = selectedSlotObj ?: return@Button
                                    onSubmitDarshanWithSlot(
                                        selectedTemple.id,
                                        selectedTemple.name,
                                        "Special Entry Darshan · ${selectedTemple.city}",
                                        selectedDate,
                                        slot.id,
                                        slot.label,
                                        slot.timeRangeLabel,
                                        devoteeCount,
                                        hasSeniors,
                                        totalAmount
                                    )
                                },
                                enabled = !uiState.isSubmitting && slotBookable,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Book Now", maxLines = 1, softWrap = false)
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
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(18.dp),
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
                            text = "Book Temple Darshan",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Official e-Pass · Checkout & 5:00 UPI verification",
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

            if (uiState.temples.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Temples are syncing from Firestore...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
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
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(uiState.temples, key = { it.id }) { temple ->
                                val selected = temple.id == selectedTemple?.id
                                Surface(
                                    onClick = { selectedTempleId = temple.id },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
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
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (temple.specialDarshanInr == 0) "Free" else "₹${temple.specialDarshanInr}/person",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        selectedTemple?.let { temple ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                        LiveCrowdPulseBadge(liveCrowd = effectiveDateCrowd)
                                        Text(
                                            text = temple.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$selectedDate · ${temple.dressCode}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected-Date Crowd Advisory (updates dynamically when date changes)
                val dateCrowdStatus = effectiveDateCrowd?.status?.uppercase() ?: "LOW"
                if (dateCrowdStatus == "HEAVY" || dateCrowdStatus == "MODERATE") {
                    item {
                        val isHeavy = dateCrowdStatus == "HEAVY"
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isHeavy) CrimsonTint else AmberTint,
                            border = BorderStroke(
                                1.dp,
                                (if (isHeavy) VermilionCrimson else MarigoldAmber).copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PilgrimIcon(
                                    imageVector = PilgrimIcons.SafetyAdvisory,
                                    contentDescription = null,
                                    tint = if (isHeavy) VermilionCrimson else MarigoldAmber,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (isHeavy) {
                                        "Heavy crowd expected on $selectedDate (~${effectiveDateCrowd?.waitMins ?: 95}m wait). Early morning slot recommended."
                                    } else {
                                        "Moderate crowd flow expected on $selectedDate (~${effectiveDateCrowd?.waitMins ?: 42}m wait). Book in advance."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isHeavy) VermilionCrimson else MarigoldAmber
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
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(dates) { date ->
                                val selected = date == selectedDate
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedDate = date },
                                    label = { Text(date) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                                        selectedBorderColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }

                // Live DB Time Slots (synced directly from temples/{templeId}/time_slots)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "3. Choose Live Darshan Slot",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Live DB Sync",
                                style = MaterialTheme.typography.labelSmall,
                                color = SacredForestJade,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (liveSlots.isEmpty()) {
                            LaunchedEffect(selectedTemple?.id) {
                                selectedTemple?.let {
                                    onSeedStarterSlotsIfEmpty(it.id, it.capacity)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Syncing live darshan slots for $selectedDate...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                liveSlots.forEach { slot ->
                                    val selected = slot.id == selectedSlotId
                                    val closedOrFull = slot.isClosedOrFull
                                    val statusColor = when {
                                        closedOrFull -> VermilionCrimson
                                        slot.status.equals("Filling Fast", ignoreCase = true) -> MarigoldAmber
                                        else -> SacredForestJade
                                    }
                                    val statusBg = when {
                                        closedOrFull -> CrimsonTint
                                        slot.status.equals("Filling Fast", ignoreCase = true) -> AmberTint
                                        else -> JadeTint
                                    }

                                    Surface(
                                        onClick = {
                                            if (!closedOrFull) {
                                                selectedSlotId = slot.id
                                            }
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = when {
                                            closedOrFull -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                            selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = when {
                                                closedOrFull -> MaterialTheme.colorScheme.outlineVariant
                                                selected -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.outlineVariant
                                            }
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = slot.label,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (closedOrFull) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "$selectedDate · ${slot.startTime} – ${slot.endTime} · Booked: ${slot.bookedCount}/${slot.capacity}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Surface(shape = RoundedCornerShape(50), color = statusBg) {
                                                Text(
                                                    text = if (closedOrFull) slot.status.uppercase() else "${slot.status} · ${slot.remainingSeats} left",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = statusColor,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Devotee stepper & senior fast-track
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Up to 6 pilgrims per QR pass",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (devoteeCount > 1) devoteeCount-- },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        PilgrimIcon(
                                            PilgrimIcons.MinusLine,
                                            contentDescription = "Decrease",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = devoteeCount.toString(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { if (devoteeCount < 6) devoteeCount++ },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        PilgrimIcon(
                                            PilgrimIcons.AddPlus,
                                            contentDescription = "Increase",
                                            modifier = Modifier.size(20.dp)
                                        )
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
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Enables wheelchair & ramp gate access (Age 60+)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
