package com.yatrasetu.app.ui.trips

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.CancellationRefundCalculator
import com.yatrasetu.app.domain.model.CancellationRefundQuote
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.i18n.LocalAppStrings
import com.yatrasetu.app.ui.i18n.tr
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.LocalIsDarkTheme
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.VermilionCrimson
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CancellationReasons = listOf(
    "Change of travel plan",
    "Found better slot / timing",
    "Senior / health reason",
    "Booked by mistake",
    "Transport / weather delay"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CancelBookingScreen(
    booking: BookingRecord?,
    templeImageUrl: String?,
    onBack: () -> Unit,
    onConfirmCancel: suspend (BookingRecord, CancellationRefundQuote, String) -> Result<BookingRecord>,
    onDoneAfterCancel: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val s = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var selectedReason by remember { mutableStateOf(CancellationReasons.first()) }
    var customReasonNote by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var confirmedCanceledBooking by remember { mutableStateOf<BookingRecord?>(null) }

    val quote = remember(booking?.bookingId, booking?.travelDate, booking?.slotTime, booking?.amountInr, booking?.createdAt) {
        booking?.let { CancellationRefundCalculator.computeQuote(it) }
    }

    val canceledReceipt = confirmedCanceledBooking ?: booking?.takeIf { it.isCanceled }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = onBack, enabled = !isSubmitting) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.BackArrow,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (canceledReceipt != null) s.cancellationConfirmedTitle else s.cancelBookingTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (booking != null) {
                                Text(
                                    text = "Booking ID: ${booking.bookingId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (booking != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = booking.effectiveOtpCode,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (canceledReceipt != null || booking == null) {
                        Button(
                            onClick = onDoneAfterCancel,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = PureWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                        ) {
                            Text(s.backToBookings, fontWeight = FontWeight.Bold)
                        }
                    } else if (quote != null) {
                        val finalReason = buildString {
                            append(selectedReason)
                            if (customReasonNote.isNotBlank()) {
                                append(" — ").append(customReasonNote.trim())
                            }
                        }
                        Button(
                            onClick = {
                                if (isSubmitting) return@Button
                                scope.launch {
                                    isSubmitting = true
                                    errorMessage = null
                                    onConfirmCancel(booking, quote, finalReason).fold(
                                        onSuccess = { updated ->
                                            confirmedCanceledBooking = updated
                                        },
                                        onFailure = { err ->
                                            errorMessage = err.localizedMessage
                                                ?: "Could not complete cancellation. Please retry."
                                        }
                                    )
                                    isSubmitting = false
                                }
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VermilionCrimson,
                                contentColor = PureWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = PureWhite,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Syncing Cancellation & Refund...", fontWeight = FontWeight.Bold)
                            } else {
                                val ctaLabel = if (quote.refundAmountInr > 0) {
                                    "${s.confirmCancelButton} (₹${quote.refundAmountInr})"
                                } else {
                                    s.confirmCancelButton
                                }
                                Text(ctaLabel, fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = onBack,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 46.dp)
                        ) {
                            Text(s.keepBookingButton, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (booking == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Booking details were not found. It may have already been removed.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Scaffold
        }

        if (canceledReceipt != null) {
            CancellationConfirmedBody(
                booking = canceledReceipt,
                isDark = isDark,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
            return@Scaffold
        }

        val activeQuote = quote ?: return@Scaffold
        val service = ServiceType.fromCode(booking.serviceType)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Booking Summary Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!templeImageUrl.isNullOrBlank() && booking.templeId.isNotBlank()) {
                            TemplePhotoBanner(
                                imageUrl = templeImageUrl,
                                contentDescription = booking.title,
                                modifier = Modifier
                                    .size(64.dp)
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
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(58.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    PilgrimIcon(
                                        imageVector = icon,
                                        contentDescription = service.label,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = service.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = booking.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${booking.travelDate} · ${booking.slotTime}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${booking.devoteeCount} traveler(s) · Paid ₹${activeQuote.paidAmountInr}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // 2. Live Time-Based Refund Breakdown Card
            item {
                val refundFg = if (activeQuote.refundAmountInr > 0) SacredForestJade else VermilionCrimson
                val refundBg = if (activeQuote.refundAmountInr > 0) {
                    if (isDark) JadeTint.copy(alpha = 0.16f) else JadeTint
                } else {
                    if (isDark) CrimsonTint.copy(alpha = 0.16f) else CrimsonTint
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, refundFg.copy(alpha = 0.35f)),
                    shadowElevation = 3.dp,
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
                            Text(
                                text = tr("Refund Calculation"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = activeQuote.timeRemainingLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = refundBg,
                            border = BorderStroke(1.dp, refundFg.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Refundable Amount (${activeQuote.refundPercent}%)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = refundFg,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = activeQuote.policyTierLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "₹${activeQuote.refundAmountInr}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = refundFg
                                )
                            }
                        }

                        RefundLine(tr("Amount Paid"), "₹${activeQuote.paidAmountInr}")
                        RefundLine(
                            label = tr("Cancellation Deduction"),
                            value = if (activeQuote.cancellationFeeInr > 0) "-₹${activeQuote.cancellationFeeInr}" else "₹0",
                            highlightNegative = activeQuote.cancellationFeeInr > 0
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        RefundLine(
                            label = "Total Refund to Original Source",
                            value = "₹${activeQuote.refundAmountInr}",
                            isBold = true
                        )

                        Text(
                            text = activeQuote.refundTimelineNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = SacredForestJade,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = activeQuote.serviceReleaseNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. Time-Based Policy Slabs (highlights the active slab)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr("Time-Based Cancellation Policy"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        activeQuote.slabBreakdown.forEach { slab ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (slab.isCurrentTier) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (slab.isCurrentTier) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            text = if (slab.isCurrentTier) "● ${slab.windowLabel}" else slab.windowLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (slab.isCurrentTier) FontWeight.Bold else FontWeight.Medium,
                                            color = if (slab.isCurrentTier) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = slab.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = slab.refundPercentLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (slab.isCurrentTier) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Reason Selection
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr("Reason for Cancellation"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CancellationReasons.forEach { reason ->
                                val selected = selectedReason == reason
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedReason = reason },
                                    label = { Text(reason) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                        OutlinedTextField(
                            value = customReasonNote,
                            onValueChange = { customReasonNote = it },
                            label = { Text("Additional Note (Optional)") },
                            placeholder = { Text("Any note for your cancellation record") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (errorMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CrimsonTint,
                        border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = VermilionCrimson,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CancellationConfirmedBody(
    booking: BookingRecord,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val hasRefund = booking.refundAmountInr > 0
    val badgeBg = if (hasRefund) {
        if (isDark) JadeTint.copy(alpha = 0.16f) else JadeTint
    } else {
        if (isDark) CrimsonTint.copy(alpha = 0.16f) else CrimsonTint
    }
    val badgeFg = if (hasRefund) SacredForestJade else VermilionCrimson
    val canceledTime = remember(booking.canceledAt) {
        if (booking.canceledAt > 0L) {
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(booking.canceledAt))
        } else {
            "Just now"
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, badgeFg.copy(alpha = 0.35f)),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = badgeBg,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.CheckMark,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Text(
                        text = tr("Booking Canceled & Synced"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${booking.title} (${booking.bookingId}) has been canceled in Cloud Firestore.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = badgeBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = when {
                                    hasRefund -> "Refund Initiated: ₹${booking.refundAmountInr}"
                                    booking.amountInr > 0 -> "No Refund Applicable (< 4 hrs window)"
                                    else -> "Canceled Without Charge"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeFg
                            )
                            if (booking.refundStatus.isNotBlank()) {
                                Text(
                                    text = "Status: ${booking.refundStatus} · Synced to DB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeFg
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    RefundLine("Original Paid Amount", "₹${booking.amountInr}")
                    RefundLine(
                        "Cancellation Fee",
                        if (booking.cancellationFeeInr > 0) "-₹${booking.cancellationFeeInr}" else "₹0"
                    )
                    RefundLine(
                        "Refund Amount (${booking.refundPercent}%)",
                        "₹${booking.refundAmountInr}",
                        isBold = true
                    )
                    if (booking.cancellationPolicyTier.isNotBlank()) {
                        RefundLine("Applied Policy", booking.cancellationPolicyTier)
                    }
                    if (booking.cancellationReason.isNotBlank()) {
                        RefundLine("Reason", booking.cancellationReason)
                    }
                    RefundLine("Canceled At", canceledTime)
                }
            }
        }
    }
}

@Composable
private fun RefundLine(
    label: String,
    value: String,
    isBold: Boolean = false,
    highlightNegative: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isBold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        Text(
            text = value,
            style = if (isBold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold || highlightNegative) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = when {
                highlightNegative -> VermilionCrimson
                isBold -> SacredForestJade
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}
