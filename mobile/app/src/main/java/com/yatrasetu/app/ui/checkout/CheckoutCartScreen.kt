package com.yatrasetu.app.ui.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.domain.model.BookingCartItem
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.TravelerInfo
import com.yatrasetu.app.ui.components.FeaturedUpiApps
import com.yatrasetu.app.ui.components.UpiParsedResult
import com.yatrasetu.app.ui.components.UpiRedirectStatus
import com.yatrasetu.app.ui.components.UpiStatusBanner
import com.yatrasetu.app.ui.components.buildDirectUpiPaymentActivityIntent
import com.yatrasetu.app.ui.components.copyNumberToClipboard
import com.yatrasetu.app.ui.components.discoverInstalledUpiApps
import com.yatrasetu.app.ui.components.isPackageLaunchable
import com.yatrasetu.app.ui.components.parseUpiActivityResult
import com.yatrasetu.app.ui.i18n.tr
import com.yatrasetu.app.ui.icons.PilgrimAssetImage
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.AzureTeal
import com.yatrasetu.app.ui.theme.AzureTint
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CoralSaffron
import com.yatrasetu.app.ui.theme.CoralTint
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.RoyalViolet
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.VioletTint
import com.yatrasetu.app.ui.trips.DigitalPassDialog

@Composable
fun CheckoutCartScreen(
    uiState: CheckoutUiState,
    onBack: () -> Unit,
    onNavigateStep: (CheckoutStep) -> Unit,
    onRemoveCartItem: (String) -> Unit,
    onEditCartItem: (BookingCartItem) -> Unit = {},
    onClearCart: () -> Unit,
    onProceedToDetails: () -> Unit,
    onUpdatePhone: (String) -> Unit,
    onUpdateEmail: (String) -> Unit,
    onUpdateTraveler: (Int, TravelerInfo) -> Unit,
    onAddTraveler: () -> Unit,
    onRemoveTraveler: (Int) -> Unit,
    onUpdateServiceMeta: (String, String, String) -> Unit,
    onSelectUpiApp: (String, String) -> Unit,
    onUpdateVpaSuffix: (String) -> Unit,
    onStartPaymentTimer: () -> Unit,
    onUpiAppRedirected: (String) -> Unit,
    onUpiResultReceived: (String, UpiParsedResult) -> Unit,
    onPaymentLaunchBlocked: (String) -> Unit,
    onRestartExpiredTimer: () -> Unit,
    onOpenPassDialog: (BookingRecord) -> Unit,
    onGoToBookings: () -> Unit,
    onBrowseServices: () -> Unit
) {
    var selectedPassForDialog by remember { mutableStateOf<BookingRecord?>(null) }

    selectedPassForDialog?.let { booking ->
        DigitalPassDialog(
            booking = booking,
            onDismiss = { selectedPassForDialog = null }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (uiState.activeCheckoutItems.isNotEmpty() &&
                (uiState.step == CheckoutStep.CART_REVIEW || uiState.step == CheckoutStep.DETAILS)
            ) {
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Total Payable",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (uiState.grandTotalInr <= 0) "Free Pass" else "₹${uiState.grandTotalInr}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                        Button(
                            onClick = if (uiState.step == CheckoutStep.CART_REVIEW) {
                                onProceedToDetails
                            } else {
                                onStartPaymentTimer
                            },
                            enabled = !uiState.isProcessing,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = PureWhite
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            if (uiState.isProcessing) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(
                                    text = when {
                                        uiState.step == CheckoutStep.CART_REVIEW -> "${tr("Next: Travellers")} →"
                                        uiState.grandTotalInr <= 0 -> tr("Confirm Free Pass")
                                        else -> "${tr("Pay")} ₹${uiState.grandTotalInr} →"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = {
                                when (uiState.step) {
                                    CheckoutStep.DETAILS -> {
                                        if (uiState.usingCartMode) onNavigateStep(CheckoutStep.CART_REVIEW) else onBack()
                                    }
                                    CheckoutStep.PAYMENT_TIMER -> onNavigateStep(CheckoutStep.DETAILS)
                                    else -> onBack()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                PilgrimIcon(
                                    imageVector = PilgrimIcons.BackArrow,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (uiState.step) {
                                    CheckoutStep.CART_REVIEW -> "${tr("Your Basket")} (${uiState.activeCheckoutItems.size})"
                                    CheckoutStep.DETAILS -> tr("Travellers & Contact")
                                    CheckoutStep.PAYMENT_TIMER -> tr("UPI Checkout")
                                    CheckoutStep.CONFIRMATION -> tr("Booking Confirmed")
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when (uiState.step) {
                                    CheckoutStep.CART_REVIEW -> tr("Review your bookings, edit details, or continue")
                                    CheckoutStep.DETAILS -> tr("Enter names for e-tickets & boarding passes")
                                    CheckoutStep.PAYMENT_TIMER -> "${tr("Pay securely to")} +91 9381254685"
                                    CheckoutStep.CONFIRMATION -> tr("All tickets unlocked and synced")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (uiState.step == CheckoutStep.PAYMENT_TIMER) {
                        val isUrgent = uiState.remainingSeconds <= 60
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isUrgent) CrimsonTint else JadeTint,
                            border = BorderStroke(
                                1.dp,
                                if (isUrgent) VermilionCrimson.copy(alpha = 0.45f) else SacredForestJade.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                PilgrimIcon(
                                    imageVector = PilgrimIcons.ClockSandglass,
                                    contentDescription = null,
                                    tint = if (isUrgent) VermilionCrimson else SacredForestJade,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = uiState.formattedTimer,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isUrgent) VermilionCrimson else SacredForestJade
                                )
                            }
                        }
                    }
                }

                // 4-Step Progress Breadcrumb
                StepIndicatorBar(currentStep = uiState.step)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            when (uiState.step) {
                CheckoutStep.CART_REVIEW -> CartReviewBody(
                    uiState = uiState,
                    onRemoveItem = onRemoveCartItem,
                    onEditItem = onEditCartItem,
                    onClearCart = onClearCart,
                    onBrowseServices = onBrowseServices
                )

                CheckoutStep.DETAILS -> DetailsStepBody(
                    uiState = uiState,
                    onUpdatePhone = onUpdatePhone,
                    onUpdateEmail = onUpdateEmail,
                    onUpdateTraveler = onUpdateTraveler,
                    onAddTraveler = onAddTraveler,
                    onRemoveTraveler = onRemoveTraveler,
                    onUpdateServiceMeta = onUpdateServiceMeta
                )

                CheckoutStep.PAYMENT_TIMER -> PaymentTimerStepBody(
                    uiState = uiState,
                    onSelectUpiApp = onSelectUpiApp,
                    onUpdateVpaSuffix = onUpdateVpaSuffix,
                    onUpiAppRedirected = onUpiAppRedirected,
                    onUpiResultReceived = onUpiResultReceived,
                    onPaymentLaunchBlocked = onPaymentLaunchBlocked,
                    onRestartExpired = onRestartExpiredTimer
                )

                CheckoutStep.CONFIRMATION -> ConfirmationStepBody(
                    uiState = uiState,
                    onOpenPass = { booking ->
                        selectedPassForDialog = booking
                        onOpenPassDialog(booking)
                    },
                    onGoToBookings = onGoToBookings
                )
            }
        }
    }
}

@Composable
private fun StepIndicatorBar(currentStep: CheckoutStep) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CheckoutStep.entries.forEachIndexed { idx, step ->
            val reached = currentStep.stepNumber >= step.stepNumber
            val active = currentStep == step
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        active -> MaterialTheme.colorScheme.primary
                        reached -> SacredForestJade
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (reached && !active) "✓" else "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (reached) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = step.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CartReviewBody(
    uiState: CheckoutUiState,
    onRemoveItem: (String) -> Unit,
    onEditItem: (BookingCartItem) -> Unit,
    onClearCart: () -> Unit,
    onBrowseServices: () -> Unit
) {
    val items = uiState.activeCheckoutItems
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (items.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.DarshanPassTicket,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(46.dp)
                        )
                        Text(
                            text = "Your Basket is Empty",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Add any temple darshan, hotel, train, flight, cab, or full itinerary here to pay together in one quick checkout.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onBrowseServices,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Explore Services & Temples", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${items.size} item(s) ready in basket",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Tap Edit on any booking to change dates, slots, or preferences.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onClearCart) {
                            Text("Clear", color = VermilionCrimson, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            items(items, key = { it.itemId }) { item ->
                CartServiceCard(
                    item = item,
                    canEdit = uiState.usingCartMode,
                    onEdit = { onEditItem(item) },
                    onRemove = { onRemoveItem(item.itemId) }
                )
            }

            item {
                FareBreakdownCard(
                    baseFare = uiState.baseFareInr,
                    taxesAndFees = uiState.taxesAndFeesInr,
                    total = uiState.grandTotalInr
                )
            }
        }
    }
}

@Composable
private fun CartServiceCard(
    item: BookingCartItem,
    canEdit: Boolean,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    val svc = ServiceType.fromCode(item.serviceType)
    val (icon, tint, bg) = serviceStyle(svc)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bg,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PilgrimIcon(
                            imageVector = icon,
                            contentDescription = svc.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = svc.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = tint
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onRemove) {
                    PilgrimIcon(
                        imageVector = PilgrimIcons.RemoveCircle,
                        contentDescription = "Remove from cart",
                        tint = VermilionCrimson,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.travelDate} · ${item.slotTime} · ${item.quantity} pax",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (canEdit) {
                        OutlinedButton(
                            onClick = onEdit,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier.heightIn(min = 34.dp)
                        ) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.EditQuill,
                                contentDescription = "Edit booking",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Text(
                        text = if (item.totalPriceInr <= 0) "Free" else "₹${item.totalPriceInr}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsStepBody(
    uiState: CheckoutUiState,
    onUpdatePhone: (String) -> Unit,
    onUpdateEmail: (String) -> Unit,
    onUpdateTraveler: (Int, TravelerInfo) -> Unit,
    onAddTraveler: () -> Unit,
    onRemoveTraveler: (Int) -> Unit,
    onUpdateServiceMeta: (String, String, String) -> Unit
) {
    var showOptionalPrefs by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        uiState.errorMessage?.let { err ->
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CrimsonTint,
                    border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VermilionCrimson,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // 1. Contact Info for PNR / E-Ticket SMS & Email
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
                        text = "Contact & E-Ticket Delivery",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "PNR, boarding gate, driver OTP & QR pass will unlock after payment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = uiState.contactPhone,
                        onValueChange = onUpdatePhone,
                        label = { Text("Mobile Number (10 digits) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.contactEmail,
                        onValueChange = onUpdateEmail,
                        label = { Text("Email for E-Ticket PDF") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 2. Traveler Passenger Manifest
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Passenger / Guest Details (${uiState.travelers.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onAddTraveler) {
                    Text("+ Add Traveller", fontWeight = FontWeight.Bold)
                }
            }
        }

        itemsIndexed(uiState.travelers) { index, traveler ->
            TravelerEditorCard(
                index = index,
                traveler = traveler,
                canRemove = uiState.travelers.size > 1,
                onUpdate = { onUpdateTraveler(index, it) },
                onRemove = { onRemoveTraveler(index) }
            )
        }

        // 3. Optional Service-Specific Preferences (collapsible so Step 2 feels simple and fast)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Optional Seat / Room Requests",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { showOptionalPrefs = !showOptionalPrefs }) {
                    Text(if (showOptionalPrefs) "Hide" else "Customize")
                }
            }
        }

        if (showOptionalPrefs) {
            items(uiState.activeCheckoutItems, key = { "meta_${it.itemId}" }) { item ->
                val meta = uiState.serviceMetadataByItemId[item.itemId] ?: item.serviceDetails
                ServiceSpecificEditorCard(
                    item = item,
                    metadata = meta,
                    onUpdateMeta = { key, value -> onUpdateServiceMeta(item.itemId, key, value) }
                )
            }
        }

        // 4. Clean Fare Breakdown
        item {
            FareBreakdownCard(
                baseFare = uiState.baseFareInr,
                taxesAndFees = uiState.taxesAndFeesInr,
                total = uiState.grandTotalInr
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TravelerEditorCard(
    index: Int,
    traveler: TravelerInfo,
    canRemove: Boolean,
    onUpdate: (TravelerInfo) -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Traveller ${index + 1}" + if (index == 0) " (Primary)" else "",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (canRemove) {
                    TextButton(onClick = onRemove) {
                        Text("Remove", color = VermilionCrimson)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = traveler.fullName,
                    onValueChange = { onUpdate(traveler.copy(fullName = it)) },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.weight(2f)
                )
                OutlinedTextField(
                    value = if (traveler.age == 0) "" else traveler.age.toString(),
                    onValueChange = { raw ->
                        val parsed = raw.filter { it.isDigit() }.take(3).toIntOrNull() ?: 0
                        onUpdate(traveler.copy(age = parsed))
                    },
                    label = { Text("Age") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Male", "Female", "Other").forEach { g ->
                    FilterChip(
                        selected = traveler.gender == g,
                        onClick = { onUpdate(traveler.copy(gender = g)) },
                        label = { Text(g) }
                    )
                }
                listOf("Lower Berth", "Window", "Aisle", "Any").forEach { pref ->
                    FilterChip(
                        selected = traveler.seatOrBerthPref == pref,
                        onClick = { onUpdate(traveler.copy(seatOrBerthPref = pref)) },
                        label = { Text(pref) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = traveler.idType,
                    onValueChange = { onUpdate(traveler.copy(idType = it)) },
                    label = { Text("ID Proof (Aadhaar/PAN)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = traveler.idNumber,
                    onValueChange = { onUpdate(traveler.copy(idNumber = it)) },
                    label = { Text("Last 4 / ID No.") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceSpecificEditorCard(
    item: BookingCartItem,
    metadata: Map<String, String>,
    onUpdateMeta: (String, String) -> Unit
) {
    val svc = ServiceType.fromCode(item.serviceType)
    val (_, tint, bg) = serviceStyle(svc)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = bg) {
                    Text(
                        text = svc.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = tint,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            when (svc) {
                ServiceType.TRAIN -> {
                    Text("Quota & Berth Preference", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("General", "Senior Citizen", "Tatkal", "Ladies").forEach { q ->
                            FilterChip(
                                selected = metadata["Quota"] == q,
                                onClick = { onUpdateMeta("Quota", q) },
                                label = { Text(q) }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Lower Berth", "Side Lower", "Middle", "Upper").forEach { b ->
                            FilterChip(
                                selected = metadata["Berth Preference"] == b,
                                onClick = { onUpdateMeta("Berth Preference", b) },
                                label = { Text(b) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = metadata["Boarding Station"].orEmpty(),
                        onValueChange = { onUpdateMeta("Boarding Station", it) },
                        label = { Text("Boarding Station") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                ServiceType.FLIGHT -> {
                    Text("In-Flight Meal & Seat Preference", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Veg / Satvik Meal", "Jain Meal", "No Meal").forEach { meal ->
                            FilterChip(
                                selected = metadata["Meal"] == meal,
                                onClick = { onUpdateMeta("Meal", meal) },
                                label = { Text(meal) }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Window", "Aisle", "Front Row").forEach { seat ->
                            FilterChip(
                                selected = metadata["Seat"] == seat,
                                onClick = { onUpdateMeta("Seat", seat) },
                                label = { Text(seat) }
                            )
                        }
                    }
                }
                ServiceType.BUS -> {
                    OutlinedTextField(
                        value = metadata["Boarding Point"].orEmpty(),
                        onValueChange = { onUpdateMeta("Boarding Point", it) },
                        label = { Text("Boarding Point") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Lower Sleeper", "Upper Sleeper", "AC Seater Window").forEach { d ->
                            FilterChip(
                                selected = metadata["Deck"] == d,
                                onClick = { onUpdateMeta("Deck", d) },
                                label = { Text(d) }
                            )
                        }
                    }
                }
                ServiceType.STAY -> {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("12:00 PM Standard", "Early 08:00 AM", "Evening 06:00 PM").forEach { ci ->
                            FilterChip(
                                selected = metadata["Check-in"] == ci,
                                onClick = { onUpdateMeta("Check-in", ci) },
                                label = { Text(ci) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = metadata["Special Request"].orEmpty(),
                        onValueChange = { onUpdateMeta("Special Request", it) },
                        label = { Text("Room / Accessibility Request (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                ServiceType.CAB -> {
                    OutlinedTextField(
                        value = metadata["Pickup Landmark"].orEmpty(),
                        onValueChange = { onUpdateMeta("Pickup Landmark", it) },
                        label = { Text("Exact Pickup Landmark / Gate") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                ServiceType.DARSHAN -> {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Special Entry", "Senior Priority Queue").forEach { q ->
                            FilterChip(
                                selected = metadata["Queue"] == q,
                                onClick = { onUpdateMeta("Queue", q) },
                                label = { Text(q) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = metadata["Gotra / Sankalp Note"].orEmpty(),
                        onValueChange = { onUpdateMeta("Gotra / Sankalp Note", it) },
                        label = { Text("Devotee Gotra / Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaymentTimerStepBody(
    uiState: CheckoutUiState,
    onSelectUpiApp: (String, String) -> Unit,
    onUpdateVpaSuffix: (String) -> Unit,
    onUpiAppRedirected: (String) -> Unit,
    onUpiResultReceived: (String, UpiParsedResult) -> Unit,
    onPaymentLaunchBlocked: (String) -> Unit,
    onRestartExpired: () -> Unit
) {
    val context = LocalContext.current
    var redirectStatus by remember { mutableStateOf<UpiRedirectStatus?>(null) }
    var lastLaunchedAppName by remember { mutableStateOf("PhonePe") }

    val payment = uiState.activePayment
    val payId = payment?.paymentId ?: "PAY-PENDING"
    val totalAmount = payment?.totalAmountInr ?: uiState.grandTotalInr
    val payeeNum = BookingRepository.MERCHANT_UPI_NUMBER
    val activeVpa = "$payeeNum${uiState.customVpaSuffix}"

    val installedPackages = remember(context) {
        discoverInstalledUpiApps(context).map { it.packageName }.toSet()
    }
    val selectedUpiApp = FeaturedUpiApps.firstOrNull { it.id == uiState.selectedUpiAppId }
        ?: FeaturedUpiApps.first()

    val upiActivityLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val parsed = parseUpiActivityResult(result.resultCode, result.data)
        onUpiResultReceived(lastLaunchedAppName, parsed)
    }

    val launchRealUpiApp: (com.yatrasetu.app.ui.components.UpiAppOption?) -> Unit = { appOrNull ->
        val targetLabel = appOrNull?.displayName ?: "UPI App"
        val (intent, status) = buildDirectUpiPaymentActivityIntent(
            context = context,
            app = appOrNull,
            amountInr = totalAmount,
            paymentId = payId,
            payeeNumber = payeeNum,
            customUpiId = activeVpa
        )
        redirectStatus = status
        if (intent != null) {
            lastLaunchedAppName = targetLabel
            onUpiAppRedirected(targetLabel)
            runCatching {
                upiActivityLauncher.launch(intent)
            }.onFailure {
                onPaymentLaunchBlocked("Could not open $targetLabel for UPI payment.")
            }
        } else {
            val blockMsg = when (status) {
                is UpiRedirectStatus.NotInstalled ->
                    "${status.appName} is not installed on this device. Install it or choose another UPI app to complete payment."
                is UpiRedirectStatus.NoAppsAvailable -> status.message
                else -> "Unable to open UPI payment app."
            }
            onPaymentLaunchBlocked(blockMsg)
        }
    }

    val isUrgent = uiState.remainingSeconds <= 60
    val timerFraction = (uiState.remainingSeconds / 300f).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        uiState.errorMessage?.let { err ->
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CrimsonTint,
                    border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VermilionCrimson,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // 1. Live 5-Minute Checkout Session Timer Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (uiState.isTimerExpired) CrimsonTint else if (isUrgent) AmberTint else JadeTint,
                border = BorderStroke(
                    1.dp,
                    when {
                        uiState.isTimerExpired -> VermilionCrimson.copy(alpha = 0.45f)
                        isUrgent -> MarigoldAmber.copy(alpha = 0.45f)
                        else -> SacredForestJade.copy(alpha = 0.35f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.isTimerExpired) {
                                    "Session Timed Out"
                                } else {
                                    "Seats & Inventory Locked"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.isTimerExpired) VermilionCrimson else SacredForestJade
                            )
                            Text(
                                text = if (uiState.isTimerExpired) {
                                    "The 5-minute payment window ended. Restart to hold seats again."
                                } else {
                                    "Complete payment within ${uiState.formattedTimer} · Order $payId"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PureWhite
                        ) {
                            Text(
                                text = uiState.formattedTimer,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (uiState.isTimerExpired || isUrgent) VermilionCrimson else SacredForestJade,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { timerFraction },
                        color = if (isUrgent || uiState.isTimerExpired) VermilionCrimson else SacredForestJade,
                        trackColor = PureWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
        }

        // 2. Merchant / Receiver Mobile UPI Card (Linked to 9381254685)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Paying to Verified UPI Mobile",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "+91 $payeeNum",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "UPI Handle: $activeVpa",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                copyNumberToClipboard(context, payeeNum)
                                redirectStatus = UpiRedirectStatus.Redirected(
                                    message = "Copied $payeeNum to clipboard.",
                                    appName = "Clipboard"
                                )
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Copy No.", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("@ybl", "@okaxis", "@paytm", "@upi").forEach { suffix ->
                            FilterChip(
                                selected = uiState.customVpaSuffix == suffix,
                                onClick = { onUpdateVpaSuffix(suffix) },
                                label = { Text("$payeeNum$suffix", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Total Payable (${uiState.pendingBookings.size.coerceAtLeast(1)} item)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "₹$totalAmount",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // 3. Select UPI App Radio List (PhonePe, Google Pay, Paytm, BHIM + Any UPI)
        item {
            Text(
                text = "Select UPI App",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(FeaturedUpiApps, key = { it.id }) { app ->
            val selected = uiState.selectedUpiAppId == app.id
            val isInstalled = app.packageName in installedPackages ||
                isPackageLaunchable(context, app.packageName)
            Surface(
                onClick = { onSelectUpiApp(app.id, app.suggestedVpaSuffix) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { onSelectUpiApp(app.id, app.suggestedVpaSuffix) }
                    )
                    Surface(
                        shape = CircleShape,
                        color = PureWhite,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PilgrimAssetImage(
                                fileName = app.assetFileName,
                                contentDescription = app.displayName,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(app.badgeBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = app.shortBadge,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = app.accentColor
                                    )
                                }
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isInstalled) "Installed · Redirects to $payeeNum" else "Direct UPI · $payeeNum",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isInstalled) SacredForestJade else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selected) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "Selected",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Primary UPI Redirect Action + Verification Completion
        if (uiState.isTimerExpired) {
            item {
                Button(
                    onClick = onRestartExpired,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text("Restart 5:00 Payment Timer", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { launchRealUpiApp(selectedUpiApp) },
                        enabled = !uiState.isProcessing,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                    ) {
                        if (uiState.isProcessing) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.UpiWallet,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pay ₹$totalAmount via ${selectedUpiApp.displayName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { launchRealUpiApp(null) },
                        enabled = !uiState.isProcessing,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "Choose Another Installed UPI App",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    UpiStatusBanner(
                        context = context,
                        status = redirectStatus,
                        onOpenChooser = { launchRealUpiApp(null) }
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Redirecting directly to ${selectedUpiApp.displayName} for ₹$totalAmount to +91 $payeeNum. Tickets confirm automatically ONLY once the UPI app returns payment SUCCESS.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmationStepBody(
    uiState: CheckoutUiState,
    onOpenPass: (BookingRecord) -> Unit,
    onGoToBookings: () -> Unit
) {
    val payment = uiState.activePayment
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = JadeTint,
                border = BorderStroke(1.dp, SacredForestJade.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SacredForestJade,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                PilgrimIcon(
                                    imageVector = PilgrimIcons.CheckMark,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Payment Verified & Synced!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = SacredForestJade
                            )
                            Text(
                                text = "Tickets & QR Boarding Passes are now unlocked",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    if (payment != null) {
                        HorizontalDivider(color = SacredForestJade.copy(alpha = 0.25f))
                        Text(
                            text = "Paid ₹${payment.totalAmountInr} · ${payment.upiAppSelected} → +91 ${payment.payeeNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Order ID: ${payment.paymentId} · Txn Ref: ${payment.txnRef}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Confirmed Tickets (${uiState.confirmedBookings.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(uiState.confirmedBookings, key = { it.bookingId }) { booking ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = booking.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${booking.travelDate} · ${booking.assignedPartner}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = booking.effectiveOtpCode,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { onOpenPass(booking) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                    ) {
                        Text("View Unlocked QR Pass & Boarding Card", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onGoToBookings,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
            ) {
                Text("Go to My Bookings Vault", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FareBreakdownCard(
    baseFare: Int,
    taxesAndFees: Int,
    total: Int
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Fare Summary",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FareLine("Base Fare (All Services)", "₹$baseFare")
            FareLine("Gateway & Convenience Fee", "₹$taxesAndFees")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total Payable",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "₹$total",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun FareLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun serviceStyle(serviceType: ServiceType) = when (serviceType) {
    ServiceType.CAB -> Triple(PilgrimIcons.YatraRathTaxi, CoralSaffron, CoralTint)
    ServiceType.TRAIN -> Triple(PilgrimIcons.PilgrimTrain, AzureTeal, AzureTint)
    ServiceType.BUS -> Triple(PilgrimIcons.PilgrimBus, RoyalViolet, VioletTint)
    ServiceType.FLIGHT -> Triple(PilgrimIcons.GarudaFlight, BurnishedBrassGold, BrassTint)
    ServiceType.STAY -> Triple(PilgrimIcons.DharamshalaStay, SacredForestJade, JadeTint)
    ServiceType.DARSHAN -> Triple(PilgrimIcons.MandirGopuram, DeepTempleTerracotta, TerracottaTint)
}
