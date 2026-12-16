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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.SacredForestJade

private val CustomHotelTiers = listOf(
    Triple("Standard Room AC", 1499, "Clean AC Room · Free Wi-Fi"),
    Triple("Deluxe Hotel Room", 2499, "Breakfast Included · Late Check-out"),
    Triple("Family Suite", 3899, "2 Queen Beds · Senior & Kids Friendly")
)

@Composable
fun StayBookingScreen(
    uiState: ServicesUiState,
    initialTempleId: String,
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
    var searchQuery by remember { mutableStateOf("") }
    var selectedTempleFilter by remember { mutableStateOf(initialTempleId.ifBlank { "ALL" }) }
    var selectedCategory by remember { mutableStateOf("ALL") } // ALL | DHARAMSHALA | BUDGET_HOTEL
    var checkInDate by remember { mutableStateOf(dates.first()) }
    var nights by remember { mutableIntStateOf(1) }
    var rooms by remember { mutableIntStateOf(1) }
    var customTierIdx by remember { mutableIntStateOf(1) }

    val templeImageMap = remember(uiState.temples) {
        uiState.temples.associate { it.id to it.imageUrl }
    }

    val filteredStays = remember(uiState.stays, selectedTempleFilter, selectedCategory, searchQuery) {
        val q = searchQuery.trim()
        uiState.stays.filter { stay ->
            val matchTemple = selectedTempleFilter == "ALL" || stay.templeId == selectedTempleFilter
            val matchCategory = selectedCategory == "ALL" || stay.category == selectedCategory
            val matchSearch = q.isEmpty() ||
                stay.name.contains(q, ignoreCase = true) ||
                stay.city.contains(q, ignoreCase = true)
            matchTemple && matchCategory && matchSearch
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
                        text = "Hotels, Rooms & Stays",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Reserve with guest details & 5:00 UPI checkout",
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

        // Search City / Hotel Box
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search any city or hotel (e.g. Jaipur, Goa, Tirupati)...") },
                leadingIcon = {
                    PilgrimIcon(
                        imageVector = PilgrimIcons.SearchLens,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            PilgrimIcon(PilgrimIcons.CloseCross, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Check-in, Nights, Rooms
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
                            val selected = date == checkInDate
                            FilterChip(
                                selected = selected,
                                onClick = { checkInDate = date },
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
                        Text("Nights", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (nights > 1) nights-- }, modifier = Modifier.size(48.dp)) {
                                PilgrimIcon(PilgrimIcons.MinusLine, contentDescription = "Less nights", modifier = Modifier.size(20.dp))
                            }
                            Text("$nights", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { if (nights < 10) nights++ }, modifier = Modifier.size(48.dp)) {
                                PilgrimIcon(PilgrimIcons.AddPlus, contentDescription = "More nights", modifier = Modifier.size(20.dp))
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
                                PilgrimIcon(PilgrimIcons.MinusLine, contentDescription = "Less rooms", modifier = Modifier.size(20.dp))
                            }
                            Text("$rooms", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { if (rooms < 6) rooms++ }, modifier = Modifier.size(48.dp)) {
                                PilgrimIcon(PilgrimIcons.AddPlus, contentDescription = "More rooms", modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Quick Book Any-City Hotel Card (always accessible or tailored to searchQuery)
        item {
            val cityOrHotel = searchQuery.trim().ifBlank { "Any City Center" }
            val tier = CustomHotelTiers[customTierIdx]
            val customTotal = tier.second * nights * rooms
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
                        text = if (searchQuery.isBlank()) "Quick Book Any-City Hotel" else "Instant Hotel Booking · $cityOrHotel",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CustomHotelTiers.indices.toList()) { idx ->
                            val item = CustomHotelTiers[idx]
                            FilterChip(
                                selected = customTierIdx == idx,
                                onClick = { customTierIdx = idx },
                                label = { Text("${item.first} · ₹${item.second}/nt") }
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column {
                            Text(
                                text = "₹$customTotal total",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${tier.third} · $nights nt × $rooms rm",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = {
                                    onAddToCart(
                                        "",
                                        ServiceType.STAY,
                                        "Hotel Stay · $cityOrHotel (${tier.first})",
                                        "${tier.third} · $nights night(s), $rooms room(s)",
                                        checkInDate,
                                        "Check-in 12:00 PM",
                                        rooms * 2,
                                        customTierIdx == 2,
                                        customTotal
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
                                        "",
                                        ServiceType.STAY,
                                        "Hotel Stay · $cityOrHotel (${tier.first})",
                                        "${tier.third} · $nights night(s), $rooms room(s)",
                                        checkInDate,
                                        "Check-in 12:00 PM",
                                        rooms * 2,
                                        customTierIdx == 2,
                                        customTotal
                                    )
                                },
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Book Now", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        // Temple/City filter chips + category chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedTempleFilter == "ALL",
                            onClick = { selectedTempleFilter = "ALL" },
                            label = { Text("All Hubs") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    items(uiState.temples, key = { it.id }) { temple ->
                        FilterChip(
                            selected = selectedTempleFilter == temple.id,
                            onClick = { selectedTempleFilter = temple.id },
                            label = { Text(temple.city) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "ALL" to "All Types",
                        "DHARAMSHALA" to "Trust Dharamshala",
                        "BUDGET_HOTEL" to "Hotels"
                    ).forEach { pair ->
                        item {
                            FilterChip(
                                selected = selectedCategory == pair.first,
                                onClick = { selectedCategory = pair.first },
                                label = { Text(pair.second) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    selectedContainerColor = JadeTint,
                                    selectedLabelColor = SacredForestJade
                                )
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
                onAddCart = {
                    val total = stay.pricePerNight * nights * rooms
                    onAddToCart(
                        stay.templeId,
                        ServiceType.STAY,
                        stay.name,
                        "${stay.city} · $nights night(s), $rooms room(s) · ${stay.distanceToTempleM}m to hub",
                        checkInDate,
                        "Check-in 12:00 PM",
                        rooms * 2,
                        stay.seniorFriendly,
                        total
                    )
                },
                onBook = {
                    val total = stay.pricePerNight * nights * rooms
                    onSubmitBooking(
                        stay.templeId,
                        ServiceType.STAY,
                        stay.name,
                        "${stay.city} · $nights night(s), $rooms room(s) · ${stay.distanceToTempleM}m to hub",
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
    onAddCart: () -> Unit,
    onBook: () -> Unit
) {
    val total = stay.pricePerNight * nights * rooms
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                text = if (stay.category == "DHARAMSHALA") "TRUST DHARAMSHALA" else "HOTEL",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (stay.category == "DHARAMSHALA") SacredForestJade else CharcoalInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (stay.pureVeg) {
                            Text("Pure Veg", style = MaterialTheme.typography.labelMedium, color = SacredForestJade)
                        }
                    }

                    Text(text = stay.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = "${stay.city} · ★ ${stay.rating} · ${stay.roomsAvailable} rooms left",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column {
                    Text(
                        text = "₹$total total",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "₹${stay.pricePerNight}/night × $nights night(s) × $rooms room(s)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
                        Text("+ Cart", maxLines = 1, softWrap = false)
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
                        Text("Reserve", maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
