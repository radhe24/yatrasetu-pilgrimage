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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.ui.components.TemplePhotoBanner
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
fun StayBookingScreen(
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
    var selectedTempleFilter by remember { mutableStateOf(initialTempleId.ifBlank { "ALL" }) }
    var selectedCategory by remember { mutableStateOf("ALL") } // ALL | DHARAMSHALA | BUDGET_HOTEL
    var checkInDate by remember { mutableStateOf(dates.first()) }
    var nights by remember { mutableIntStateOf(1) }
    var rooms by remember { mutableIntStateOf(1) }

    uiState.confirmedBooking?.let { booking ->
        DigitalPassDialog(
            booking = booking,
            onDismiss = {
                onDismissConfirmation()
                onGoToTrips()
            }
        )
    }

    val templeImageMap = remember(uiState.temples) {
        uiState.temples.associate { it.id to it.imageUrl }
    }

    val filteredStays = remember(uiState.stays, selectedTempleFilter, selectedCategory) {
        uiState.stays.filter { stay ->
            val matchTemple = selectedTempleFilter == "ALL" || stay.templeId == selectedTempleFilter
            val matchCategory = selectedCategory == "ALL" || stay.category == selectedCategory
            matchTemple && matchCategory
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
                        text = "Stays & Trust Dharamshalas",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CharcoalInk
                    )
                    Text(
                        text = "Pure-veg, senior-friendly lodging near sanctums",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate
                    )
                }
            }
        }

        // Check-in, Nights, Rooms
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
                            val selected = date == checkInDate
                            FilterChip(
                                selected = selected,
                                onClick = { checkInDate = date },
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
                        Text("Nights", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (nights > 1) nights-- }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Less nights")
                            }
                            Text("$nights", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { if (nights < 5) nights++ }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.Add, contentDescription = "More nights")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Rooms", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (rooms > 1) rooms-- }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Less rooms")
                            }
                            Text("$rooms", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { if (rooms < 4) rooms++ }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Rounded.Add, contentDescription = "More rooms")
                            }
                        }
                    }
                }
            }
        }

        // Temple filter chips + category chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        val selected = selectedTempleFilter == "ALL"
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTempleFilter = "ALL" },
                            label = { Text("All Temples") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = PureAlabaster,
                                selectedContainerColor = TerracottaTint,
                                selectedLabelColor = DeepTempleTerracotta
                            ),
                            modifier = Modifier.heightIn(min = 44.dp)
                        )
                    }
                    items(uiState.temples, key = { it.id }) { temple ->
                        val selected = selectedTempleFilter == temple.id
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTempleFilter = temple.id },
                            label = { Text(temple.city) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = PureAlabaster,
                                selectedContainerColor = TerracottaTint,
                                selectedLabelColor = DeepTempleTerracotta
                            ),
                            modifier = Modifier.heightIn(min = 44.dp)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "ALL" to "All Types",
                        "DHARAMSHALA" to "Trust Dharamshala",
                        "BUDGET_HOTEL" to "Budget Hotel"
                    ).forEach { pair ->
                        val selected = selectedCategory == pair.first
                        item {
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = pair.first },
                                label = { Text(pair.second) },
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

        items(filteredStays, key = { it.id }) { stay ->
            StayOptionCard(
                stay = stay,
                templeImageUrl = templeImageMap[stay.templeId].orEmpty(),
                nights = nights,
                rooms = rooms,
                isSubmitting = uiState.isSubmitting,
                onBook = {
                    val total = stay.pricePerNight * nights * rooms
                    onSubmitBooking(
                        stay.templeId,
                        ServiceType.STAY,
                        stay.name,
                        "${stay.city} · $nights night(s), $rooms room(s) · ${stay.distanceToTempleM}m to shrine",
                        checkInDate,
                        "Check-in 12:00 PM",
                        rooms * 2,
                        stay.seniorFriendly,
                        total
                    )
                }
            )
        }
    }
}

@Composable
private fun StayOptionCard(
    stay: Stay,
    templeImageUrl: String,
    nights: Int,
    rooms: Int,
    isSubmitting: Boolean,
    onBook: () -> Unit
) {
    val total = stay.pricePerNight * nights * rooms
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureAlabaster,
        border = BorderStroke(1.dp, HairlineWarmStone),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TemplePhotoBanner(
                    imageUrl = templeImageUrl,
                    contentDescription = stay.name,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (stay.category == "DHARAMSHALA") JadeTint else BrassTint
                        ) {
                            Text(
                                text = if (stay.category == "DHARAMSHALA") "TRUST DHARAMSHALA" else "BUDGET HOTEL",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (stay.category == "DHARAMSHALA") SacredForestJade else CharcoalInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (stay.pureVeg) {
                            Text("Pure Veg", style = MaterialTheme.typography.labelMedium, color = SacredForestJade)
                        }
                    }

                    Text(text = stay.name, style = MaterialTheme.typography.titleMedium, color = CharcoalInk)
                    Text(
                        text = "${stay.city} · ${stay.distanceToTempleM}m from temple · ★ ${stay.rating} · ${stay.roomsAvailable} rooms left",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSlate
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "₹$total total",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepTempleTerracotta,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "₹${stay.pricePerNight}/night × $nights night(s) × $rooms room(s)",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSlate
                    )
                }

                Button(
                    onClick = onBook,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Reserve")
                }
            }
        }
    }
}
