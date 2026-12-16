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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.Train
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.SacredForestJade

private val TrainRouteFilters = listOf("All", "Tirupati", "Varanasi", "Ayodhya", "Annavaram", "Bhadrachalam")
private val CustomTrainClasses = listOf(
    "SL" to 480,
    "3A" to 1240,
    "2A" to 1820,
    "CC" to 1390
)

@Composable
fun TrainBookingScreen(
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
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var passengers by remember { mutableIntStateOf(2) }
    var seniorLowerBerth by remember { mutableStateOf(true) }
    var selectedCoachByTrain by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var customCoachIdx by remember { mutableIntStateOf(1) }

    val filteredTrains = remember(uiState.trains, selectedFilter, fromQuery, toQuery) {
        val fq = fromQuery.trim()
        val tq = toQuery.trim()
        uiState.trains.filter { train ->
            val matchPreset = selectedFilter == "All" ||
                train.toCity.contains(selectedFilter, ignoreCase = true) ||
                train.fromCity.contains(selectedFilter, ignoreCase = true)
            val matchFrom = fq.isEmpty() ||
                train.fromCity.contains(fq, ignoreCase = true) ||
                train.fromCode.contains(fq, ignoreCase = true)
            val matchTo = tq.isEmpty() ||
                train.toCity.contains(tq, ignoreCase = true) ||
                train.toCode.contains(tq, ignoreCase = true)
            matchPreset && matchFrom && matchTo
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
                        text = "Train Ticket Booking",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Coach, Quota & Traveller Checkout · Live PNR",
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

        // From / To Route Search
        item {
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
                            value = fromQuery,
                            onValueChange = { fromQuery = it },
                            label = { Text("From City / Station") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = toQuery,
                            onValueChange = { toQuery = it },
                            label = { Text("To City / Station") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Surface(
                        onClick = {
                            val tmp = fromQuery
                            fromQuery = toQuery
                            toQuery = tmp
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.SwapArrows,
                                contentDescription = "Swap stations",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Date + Passenger + Lower berth card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                        Text("Passengers", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (passengers > 1) passengers-- },
                                modifier = Modifier.size(48.dp)
                            ) {
                                PilgrimIcon(PilgrimIcons.MinusLine, contentDescription = "Decrease", modifier = Modifier.size(20.dp))
                            }
                            Text(passengers.toString(), style = MaterialTheme.typography.titleMedium)
                            IconButton(
                                onClick = { if (passengers < 6) passengers++ },
                                modifier = Modifier.size(48.dp)
                            ) {
                                PilgrimIcon(PilgrimIcons.AddPlus, contentDescription = "Increase", modifier = Modifier.size(20.dp))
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
                            color = MaterialTheme.colorScheme.onSurface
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

        // Custom Any-Route Train Card
        if (fromQuery.isNotBlank() || toQuery.isNotBlank() || filteredTrains.isEmpty()) {
            item {
                val origin = fromQuery.trim().ifBlank { "Home Station" }
                val dest = toQuery.trim().ifBlank { selectedFilter.takeIf { it != "All" } ?: "Destination" }
                val (cls, unitFare) = CustomTrainClasses[customCoachIdx]
                val totalCustom = unitFare * passengers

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
                            text = "Book Express Train · $origin → $dest",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CustomTrainClasses.indices.toList()) { idx ->
                                val item = CustomTrainClasses[idx]
                                FilterChip(
                                    selected = customCoachIdx == idx,
                                    onClick = { customCoachIdx = idx },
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
                                        ServiceType.TRAIN,
                                        "22415 Superfast Express",
                                        "$origin → $dest · Class $cls" +
                                            if (seniorLowerBerth) " · Lower Berth Pref" else "",
                                        selectedDate,
                                        "06:15 AM – 01:40 PM",
                                        passengers,
                                        seniorLowerBerth,
                                        totalCustom
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("+ Add Cart")
                            }
                            Button(
                                onClick = {
                                    onSubmitBooking(
                                        "",
                                        ServiceType.TRAIN,
                                        "22415 Superfast Express",
                                        "$origin → $dest · Class $cls" +
                                            if (seniorLowerBerth) " · Lower Berth Pref" else "",
                                        selectedDate,
                                        "06:15 AM – 01:40 PM",
                                        passengers,
                                        seniorLowerBerth,
                                        totalCustom
                                    )
                                },
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Book $passengers × $cls · ₹$totalCustom")
                            }
                        }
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
                onAddCart = {
                    val unitFare = train.fares[selectedCoach] ?: 450
                    val total = unitFare * passengers
                    val templeMatch = uiState.temples.firstOrNull {
                        it.hubStation.equals(train.toCode, ignoreCase = true)
                    }?.id.orEmpty()

                    onAddToCart(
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
    onAddCart: () -> Unit,
    onBook: () -> Unit
) {
    val unitFare = train.fares[selectedCoach] ?: 450
    val totalFare = unitFare * passengers

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${train.fromCity} (${train.fromCode}) → ${train.toCity} (${train.toCode})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Dep ${train.depTime}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = train.runDays.joinToString(", "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
                Text(
                    text = "Arr ${train.arrTime}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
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
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else JadeTint.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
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
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.material3.OutlinedButton(
                    onClick = onAddCart,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("+ Cart")
                }
                Button(
                    onClick = onBook,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Proceed · ₹$totalFare")
                }
            }
        }
    }
}
