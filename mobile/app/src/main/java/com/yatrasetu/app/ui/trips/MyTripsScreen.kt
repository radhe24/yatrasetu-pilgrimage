package com.yatrasetu.app.ui.trips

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.TripRecord
import com.yatrasetu.app.ui.components.DigitalTicketPassCard
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.WarmLimestone
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.WarmSlate

@Composable
fun MyTripsScreen(
    uiState: MyTripsUiState,
    onSelectFilter: (PassFilter) -> Unit,
    onOpenPassDialog: (com.yatrasetu.app.domain.model.BookingRecord) -> Unit,
    onDismissPassDialog: () -> Unit,
    onCancelBooking: (String) -> Unit,
    onOpenServices: () -> Unit,
    onOpenAiPlanner: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Passes, 1 = Saved AI Yatras

    uiState.selectedBookingForDialog?.let { activeBooking ->
        DigitalPassDialog(
            booking = activeBooking,
            onDismiss = onDismissPassDialog,
            onCancelBooking = onCancelBooking
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmSandstoneIvory)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "My Trips & Pass Vault",
                    style = MaterialTheme.typography.displayMedium,
                    color = CharcoalInk
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = JadeTint,
                    border = BorderStroke(1.dp, SacredForestJade.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = SacredForestJade,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Offline QR Pass Cache Ready (Firestore)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SacredForestJade
                        )
                    }
                }
            }
        }

        // Top Segmented Switch
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WarmLimestone,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        0 to "Passes (${uiState.bookings.size})",
                        1 to "AI Yatras (${uiState.trips.size})"
                    ).forEach { pair ->
                        val selected = activeTab == pair.first
                        Surface(
                            onClick = { activeTab = pair.first },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) PureAlabaster else WarmLimestone,
                            border = if (selected) BorderStroke(1.dp, HairlineWarmStone) else null,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = pair.second,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) DeepTempleTerracotta else WarmSlate,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PassFilter.entries) { filter ->
                        val selected = filter == uiState.selectedFilter
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFilter(filter) },
                            label = { Text(filter.label) },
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

            if (uiState.filteredBookings.isEmpty()) {
                item {
                    EmptyVaultCard(
                        icon = Icons.Rounded.ConfirmationNumber,
                        title = "No Passes Yet",
                        subtitle = "Book a temple darshan slot, train, bus, stay, cab, or flight to unlock instant offline QR passes.",
                        ctaLabel = "Browse Services",
                        onClick = onOpenServices
                    )
                }
            } else {
                items(uiState.filteredBookings, key = { it.bookingId }) { booking ->
                    DigitalTicketPassCard(
                        booking = booking,
                        onClick = { onOpenPassDialog(booking) }
                    )
                }
            }
        } else {
            if (uiState.trips.isEmpty()) {
                item {
                    EmptyVaultCard(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "No Saved AI Yatras",
                        subtitle = "Let our AWS Lambda optimizer craft a multi-temple itinerary tailored to crowd levels and your budget.",
                        ctaLabel = "Open AI Yatra Wizard",
                        onClick = onOpenAiPlanner
                    )
                }
            } else {
                items(uiState.trips, key = { it.tripId }) { trip ->
                    SavedTripCard(trip = trip)
                }
            }
        }
    }
}

@Composable
private fun SavedTripCard(trip: TripRecord) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BrassTint,
                    border = BorderStroke(1.dp, BurnishedBrassGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = trip.recommendedDates.ifBlank { "AI OPTIMIZED" },
                        style = MaterialTheme.typography.labelMedium,
                        color = CharcoalInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Saved ₹${trip.savingsInr}",
                    style = MaterialTheme.typography.labelLarge,
                    color = SacredForestJade,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "${trip.originCity} → ${trip.optimizedRouteOrder.joinToString(" → ").ifBlank { trip.templeIds.joinToString(" → ") }}",
                style = MaterialTheme.typography.titleMedium,
                color = CharcoalInk
            )
            if (trip.dateReason.isNotBlank()) {
                Text(
                    text = trip.dateReason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmSlate
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Est. Total: ₹${trip.totalEstimatedInr}",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepTempleTerracotta,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Budget Cap: ₹${trip.maxBudgetInr}",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSlate
                )
            }
        }
    }
}

@Composable
private fun EmptyVaultCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureAlabaster,
        border = BorderStroke(1.dp, HairlineWarmStone),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WarmLimestone,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DeepTempleTerracotta,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Text(text = title, style = MaterialTheme.typography.headlineMedium, color = CharcoalInk)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = WarmSlate)
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
            ) {
                Text(ctaLabel)
            }
        }
    }
}
