package com.yatrasetu.app.ui.trips

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.TripRecord
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.i18n.LocalAppStrings
import com.yatrasetu.app.ui.i18n.tr
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.LocalIsDarkTheme
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.VermilionCrimson

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyTripsScreen(
    uiState: MyTripsUiState,
    cartCount: Int = 0,
    onSelectCategory: (BookingCategoryTab) -> Unit,
    onSelectStatusFilter: (BookingStatusFilter) -> Unit,
    onOpenPassDialog: (BookingRecord) -> Unit,
    onDismissPassDialog: () -> Unit,
    onAdvanceBookingStage: (BookingRecord) -> Unit,
    onCancelBooking: (String) -> Unit,
    onPayPendingBooking: (BookingRecord) -> Unit = {},
    onOpenCart: () -> Unit = {},
    onOpenService: (ServiceType) -> Unit,
    onOpenAllServices: () -> Unit,
    onOpenTripPlanner: () -> Unit
) {
    val s = LocalAppStrings.current
    uiState.selectedBookingForDialog?.let { activeBooking ->
        DigitalPassDialog(
            booking = activeBooking,
            onDismiss = onDismissPassDialog,
            onAdvanceStage = onAdvanceBookingStage,
            onCancelBooking = onCancelBooking,
            onPayPending = onPayPendingBooking
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // 1. Top Header with Live Active Ticket Count + Cart + Quick Book CTA
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = s.myBookingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (uiState.activeTicketsCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = JadeTint
                    ) {
                        Text(
                            text = "${uiState.activeTicketsCount} ${s.filterActive}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SacredForestJade,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Surface(
                    onClick = onOpenAllServices,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "+ Book",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 2. Underlined 4-Category Tab Row (All | Darshan | Stays | Transport)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BookingCategoryTab.entries.forEach { tab ->
                val selected = tab == uiState.selectedCategory
                val tabLabel = when (tab) {
                    BookingCategoryTab.ALL -> s.catAll
                    BookingCategoryTab.DARSHAN -> s.catDarshan
                    BookingCategoryTab.ACCOMMODATION -> s.catStays
                    BookingCategoryTab.TRANSPORT -> s.catTransport
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectCategory(tab) }
                        .padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tabLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 13.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.background
                            )
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 3. Status Filter Pills (Active | Past | Canceled)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BookingStatusFilter.entries.forEach { filter ->
                        val selected = filter == uiState.selectedStatusFilter
                        val filterLabel = when (filter) {
                            BookingStatusFilter.UPCOMING -> s.filterActive
                            BookingStatusFilter.PAST -> s.filterPast
                            BookingStatusFilter.CANCELED -> s.filterCanceled
                        }
                        Surface(
                            onClick = { onSelectStatusFilter(filter) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (selected) {
                                    PilgrimIcon(
                                        imageVector = PilgrimIcons.CheckMark,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = filterLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // 4. Booking Cards or Multi-Service Empty Prompt
            if (uiState.filteredBookings.isEmpty()) {
                item {
                    EmptyBookingCard(
                        category = uiState.selectedCategory,
                        filter = uiState.selectedStatusFilter,
                        onOpenService = onOpenService
                    )
                }
            } else {
                items(uiState.filteredBookings, key = { it.bookingId }) { booking ->
                    val fallbackUrl = uiState.templeImageById[booking.templeId]
                        ?: uiState.templeImageById.values.firstOrNull()
                        ?: "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d9/Tirumala_Venkateswara_temple_entrance_09062015.JPG/960px-Tirumala_Venkateswara_temple_entrance_09062015.JPG"

                    ReplicatedBookingCard(
                        booking = booking,
                        imageUrl = fallbackUrl,
                        onAdvanceStage = { onAdvanceBookingStage(booking) },
                        onCancel = { onCancelBooking(booking.bookingId) },
                        onPayNow = { onPayPendingBooking(booking) },
                        onViewTicket = { onOpenPassDialog(booking) }
                    )
                }
            }

            // 5. Saved Trip Planner Itineraries (live synced from trips collection)
            if (uiState.trips.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${tr("Saved Yatra Plans")} (${uiState.trips.size})",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        uiState.trips.forEach { trip ->
                            SavedTripSummaryCard(
                                trip = trip,
                                onOpenPlanner = onOpenTripPlanner
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReplicatedBookingCard(
    booking: BookingRecord,
    imageUrl: String,
    onAdvanceStage: () -> Unit,
    onCancel: () -> Unit,
    onPayNow: () -> Unit,
    onViewTicket: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val isCanceled = booking.isCanceled
    val isPast = booking.isCompleted
    val isPendingPay = booking.isPaymentPending
    val service = ServiceType.fromCode(booking.serviceType)

    val (badgeLabel, badgeFg, badgeBg) = when {
        isCanceled -> Triple(
            "CANCELED",
            VermilionCrimson,
            if (isDark) CrimsonTint.copy(alpha = 0.16f) else CrimsonTint
        )
        isPendingPay -> Triple(
            "PAYMENT PENDING",
            MarigoldAmber,
            if (isDark) AmberTint.copy(alpha = 0.16f) else AmberTint
        )
        isPast -> Triple(
            "COMPLETED",
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.surfaceVariant
        )
        else -> Triple(
            booking.stageDisplayLabel,
            SacredForestJade,
            if (isDark) JadeTint.copy(alpha = 0.16f) else JadeTint
        )
    }

    Surface(
        onClick = onViewTicket,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (booking.templeId.isNotBlank()) {
                    TemplePhotoBanner(
                        imageUrl = imageUrl,
                        contentDescription = booking.title,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    val icon = when (service) {
                        ServiceType.CAB -> PilgrimIcons.YatraRathTaxi
                        ServiceType.TRAIN -> PilgrimIcons.PilgrimTrain
                        ServiceType.BUS -> PilgrimIcons.PilgrimBus
                        ServiceType.FLIGHT -> PilgrimIcons.GarudaFlight
                        ServiceType.STAY -> PilgrimIcons.DharamshalaStay
                        ServiceType.DARSHAN -> PilgrimIcons.MandirGopuram
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PilgrimIcon(
                                imageVector = icon,
                                contentDescription = service.label,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = booking.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = booking.effectiveOtpCode,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "${booking.travelDate}, ${booking.slotTime}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val extra = if (isCanceled && booking.refundAmountInr > 0) {
                        "Refund ₹${booking.refundAmountInr} (${booking.refundPercent}%) · ${booking.refundStatus.ifBlank { "REFUND_INITIATED" }}"
                    } else if (isCanceled && booking.amountInr > 0) {
                        "Canceled · No Refund (${booking.cancellationPolicyTier.ifBlank { "<4h rule" }})"
                    } else {
                        booking.assignedPartner.ifBlank { booking.subtitle }
                    }
                    if (extra.isNotBlank()) {
                        Text(
                            text = extra,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isCanceled && booking.refundAmountInr > 0) SacredForestJade else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (!isCanceled) {
                LinearProgressIndicator(
                    progress = { booking.stageProgress },
                    color = if (isPast) MaterialTheme.colorScheme.onSurfaceVariant else SacredForestJade,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeBg,
                        border = BorderStroke(1.dp, badgeFg.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    if (!isCanceled && !isPast) {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 34.dp)
                        ) {
                            Text(
                                text = tr("Cancel Ticket"),
                                style = MaterialTheme.typography.labelMedium,
                                color = VermilionCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (isCanceled && booking.refundAmountInr > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = JadeTint
                        ) {
                            Text(
                                text = "Refund ₹${booking.refundAmountInr}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SacredForestJade,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isCanceled && !isPast && !isPendingPay) {
                        val nextLabel = booking.nextStageActionLabel
                        if (nextLabel != null) {
                            OutlinedButton(
                                onClick = onAdvanceStage,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.heightIn(min = 40.dp)
                            ) {
                                Text(
                                    text = nextLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Button(
                        onClick = if (isPendingPay) onPayNow else onViewTicket,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                    ) {
                        Text(
                            text = if (isPendingPay) "${tr("Pay Now")} ₹${booking.amountInr}" else tr("View Ticket"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyBookingCard(
    category: BookingCategoryTab,
    filter: BookingStatusFilter,
    onOpenService: (ServiceType) -> Unit
) {
    val quickOptions = when (category) {
        BookingCategoryTab.DARSHAN -> listOf("Book Darshan" to ServiceType.DARSHAN)
        BookingCategoryTab.ACCOMMODATION -> listOf("Book Hotel / Stay" to ServiceType.STAY)
        BookingCategoryTab.TRANSPORT -> listOf(
            "Book Cab" to ServiceType.CAB,
            "Book Train" to ServiceType.TRAIN,
            "Book Bus" to ServiceType.BUS,
            "Book Flight" to ServiceType.FLIGHT
        )
        BookingCategoryTab.ALL -> listOf(
            "Book Cab" to ServiceType.CAB,
            "Book Hotel" to ServiceType.STAY,
            "Book Train" to ServiceType.TRAIN,
            "Book Bus" to ServiceType.BUS,
            "Book Flight" to ServiceType.FLIGHT,
            "Book Darshan" to ServiceType.DARSHAN
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PilgrimIcon(
                        imageVector = PilgrimIcons.DarshanPassTicket,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Text(
                text = "No ${filter.label} ${category.label} Tickets",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Book any Cab, Hotel, Train, Bus, Flight, or Darshan pass — live tickets appear here instantly.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickOptions.forEach { (label, serviceType) ->
                    Button(
                        onClick = { onOpenService(serviceType) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        Text(label, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedTripSummaryCard(
    trip: TripRecord,
    onOpenPlanner: () -> Unit
) {
    Surface(
        onClick = onOpenPlanner,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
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
                    text = "${trip.originCity} → ${trip.optimizedRouteOrder.joinToString(" → ").ifBlank { trip.templeIds.joinToString(" → ") }}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${trip.recommendedDates} · Est. ₹${trip.totalEstimatedInr}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SacredForestJade,
                    fontWeight = FontWeight.SemiBold
                )
            }
            PilgrimIcon(
                imageVector = PilgrimIcons.ChevronRight,
                contentDescription = "Open Trip Planner",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
