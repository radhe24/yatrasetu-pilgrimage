package com.yatrasetu.app.ui.planner

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.yatrasetu.app.domain.model.LambdaPlanResponse
import com.yatrasetu.app.domain.model.LambdaTripDay
import com.yatrasetu.app.domain.model.LambdaTripLeg
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.i18n.tr
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.VermilionCrimson

private data class LegEditTarget(
    val dayIndex: Int,
    val legIndex: Int?,
    val initialLeg: LambdaTripLeg
)

private data class DayMetaEditTarget(
    val dayIndex: Int?,
    val title: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartItineraryScreen(
    plan: LambdaPlanResponse,
    uiState: AiPlannerUiState,
    cartCount: Int = 0,
    onOpenCart: () -> Unit = {},
    onEditInputs: () -> Unit,
    onResetToOriginal: () -> Unit,
    onOptimizeWithAi: () -> Unit,
    onRerouteWithAws: () -> Unit = {},
    onMoveLegWithinDay: (dayIndex: Int, fromIndex: Int, toIndex: Int) -> Unit,
    onMoveLegToDay: (fromDayIndex: Int, legIndex: Int, toDayIndex: Int) -> Unit,
    onUpdateLeg: (dayIndex: Int, legIndex: Int, updatedLeg: LambdaTripLeg) -> Unit,
    onAddLegToDay: (dayIndex: Int, newLeg: LambdaTripLeg) -> Unit,
    onRemoveLeg: (dayIndex: Int, legIndex: Int) -> Unit,
    onAddDay: () -> Unit,
    onUpdateTripDates: (String) -> Unit,
    onUpdateDayTitle: (dayIndex: Int, newTitle: String) -> Unit,
    onBookSingleLeg: (legKey: String, travelDate: String, leg: LambdaTripLeg) -> Unit,
    onAddTripToCartAndCheckout: () -> Unit,
    onSaveCompleteYatra: () -> Unit,
    onViewMyTrips: () -> Unit
) {
    val context = LocalContext.current
    var activeLegEdit by remember { mutableStateOf<LegEditTarget?>(null) }
    var activeMetaEdit by remember { mutableStateOf<DayMetaEditTarget?>(null) }
    var moveLegTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var showReroutePayload by remember { mutableStateOf(false) }
    var showCalendarDialog by remember { mutableStateOf(false) }

    if (showCalendarDialog) {
        val todayStartUtc = remember {
            val cal = Calendar.getInstance()
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = todayStartUtc,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= todayStartUtc
            }
        )
        DatePickerDialog(
            onDismissRequest = { showCalendarDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { startMillis ->
                            val utcFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            val startStr = utcFmt.format(Date(startMillis))
                            val dayCount = plan.days.size.coerceAtLeast(1)
                            val label = if (dayCount > 1) {
                                val endMillis = startMillis + ((dayCount - 1) * 86_400_000L)
                                "$startStr - ${utcFmt.format(Date(endMillis))}"
                            } else {
                                startStr
                            }
                            onUpdateTripDates(label)
                        }
                        showCalendarDialog = false
                    }
                ) {
                    Text("Update Dates", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCalendarDialog = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    activeLegEdit?.let { target ->
        EditOrAddLegDialog(
            target = target,
            uiState = uiState,
            onDismiss = { activeLegEdit = null },
            onSave = { updated ->
                if (target.legIndex == null) {
                    onAddLegToDay(target.dayIndex, updated)
                } else {
                    onUpdateLeg(target.dayIndex, target.legIndex, updated)
                }
                activeLegEdit = null
            }
        )
    }

    activeMetaEdit?.let { meta ->
        EditTextFieldDialog(
            header = if (meta.dayIndex == null) "Edit Travel Dates" else "Edit Day ${meta.dayIndex + 1} Title",
            label = if (meta.dayIndex == null) "Travel Dates" else "Day Title",
            initialValue = meta.title,
            onDismiss = { activeMetaEdit = null },
            onConfirm = { newValue ->
                if (meta.dayIndex == null) {
                    onUpdateTripDates(newValue)
                } else {
                    onUpdateDayTitle(meta.dayIndex, newValue)
                }
                activeMetaEdit = null
            }
        )
    }

    moveLegTarget?.let { (fromDayIdx, legIdx) ->
        MoveLegToDayDialog(
            days = plan.days,
            currentDayIndex = fromDayIdx,
            onDismiss = { moveLegTarget = null },
            onSelectDay = { toDayIdx ->
                onMoveLegToDay(fromDayIdx, legIdx, toDayIdx)
                moveLegTarget = null
            }
        )
    }

    val totalTravelMins = remember(plan) {
        val explicit = plan.days.sumOf { d -> d.legs.sumOf { it.durationMins ?: 0 } }
        if (explicit > 0) explicit else (plan.days.size * 165)
    }
    val estHrsText = "${totalTravelMins / 60}h ${totalTravelMins % 60}m"

    val shareItinerary: () -> Unit = {
        val body = buildString {
            appendLine("Pilgrim Trip Plan (${uiState.input.originCity})")
            appendLine("Dates: ${plan.recommendedDates} · Est. ₹${plan.totalEstimatedInr}")
            appendLine()
            plan.days.forEach { day ->
                appendLine("Day ${day.dayNumber}: ${day.title}")
                day.legs.forEach { leg ->
                    appendLine("  • ${leg.title} (${if (leg.costInr == 0) "Free" else "₹${leg.costInr}"})")
                }
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(intent, "Share Yatra Plan")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(chooser) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header: My Trip Planner + Save & Share icons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("Trip Planner"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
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
                    IconButton(
                        onClick = onSaveCompleteYatra,
                        enabled = !uiState.isSavingTrip
                    ) {
                        if (uiState.isSavingTrip) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.SaveBookmark,
                                contentDescription = "Save itinerary",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    IconButton(onClick = shareItinerary) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.SharePath,
                            contentDescription = "Share itinerary",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }

        if (uiState.savedTripMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = JadeTint.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SacredForestJade.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.savedTripMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SacredForestJade,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onViewMyTrips) {
                            Text("View Passes", color = SacredForestJade, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. Route Overview Card with Visual Map Canvas + Travel Time + AI Setup
        item {
            Surface(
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("Route Overview"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = onEditInputs,
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = tr("Configure"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                onClick = {
                                    if (uiState.isPlanCustomized) onRerouteWithAws() else onOptimizeWithAi()
                                },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (uiState.isGenerating || uiState.isRerouting) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    } else {
                                        PilgrimIcon(
                                            imageVector = PilgrimIcons.TransportSpark,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = when {
                                            uiState.isRerouting -> "Rerouting..."
                                            uiState.isGenerating -> "Optimizing"
                                            uiState.isPlanCustomized -> tr("Recalculate AWS")
                                            else -> tr("AI Optimize")
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    val plannedWaypoints = remember(
                        uiState.input.originCity,
                        plan,
                        uiState.temples,
                        uiState.input.selectedTempleIds
                    ) {
                        buildPlannedItineraryWaypoints(
                            originCity = uiState.input.originCity,
                            plan = plan,
                            temples = uiState.temples,
                            fallbackTempleIds = uiState.input.selectedTempleIds
                        )
                    }

                    LiveTripRouteMapCard(
                        title = "Complete Live Trip Route",
                        waypoints = plannedWaypoints,
                        mapHeight = 250.dp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showCalendarDialog = true }
                        ) {
                            Text(
                                text = "Estimated travel time · $estHrsText",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${plan.recommendedDates} · Pick on Calendar",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Est. ₹${plan.totalEstimatedInr}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (plan.dateReason.isNotBlank()) {
                        Text(
                            text = plan.dateReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (uiState.isRerouting || uiState.rerouteStatusMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (uiState.isRerouting) {
                                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                                }
                                Text(
                                    text = if (uiState.isRerouting) {
                                        "Sending reordered route to AWS Lambda to recalculate cabs & fares..."
                                    } else {
                                        uiState.rerouteStatusMessage.orEmpty()
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (uiState.lastRerouteRequestJson.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AWS Reroute Payload",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(
                                        ClipData.newPlainText("AWS Reroute JSON", uiState.lastRerouteRequestJson)
                                    )
                                    Toast.makeText(context, "Copied Reroute JSON", Toast.LENGTH_SHORT).show()
                                }) {
                                    Text("Copy JSON", style = MaterialTheme.typography.labelMedium)
                                }
                                TextButton(onClick = { showReroutePayload = !showReroutePayload }) {
                                    Text(
                                        if (showReroutePayload) "Hide" else "View",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                        if (showReroutePayload) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiState.lastRerouteRequestJson,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Your Itinerary Header + Add Day / Reset
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("Your Itinerary"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (uiState.isPlanCustomized && uiState.hasOriginalAiPlan) {
                        Text(
                            text = "Reset AI",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onResetToOriginal)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "+ Add Day",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onAddDay)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // 4. Day Cards (Day 1, Day 2, Day 3...) with Draggable & Overwritable Stops
        itemsIndexed(plan.days, key = { idx, d -> "day_${d.dayNumber}_$idx" }) { dayIdx, day ->
            DayItineraryCard(
                day = day,
                dayIndex = dayIdx,
                totalDays = plan.days.size,
                bookedLegKeys = uiState.bookedLegKeys,
                onEditDayTitle = { activeMetaEdit = DayMetaEditTarget(dayIdx, day.title) },
                onMoveLegWithinDay = { fromIdx, toIdx -> onMoveLegWithinDay(dayIdx, fromIdx, toIdx) },
                onEditLeg = { legIdx, leg -> activeLegEdit = LegEditTarget(dayIdx, legIdx, leg) },
                onRemoveLeg = { legIdx -> onRemoveLeg(dayIdx, legIdx) },
                onMoveLegToOtherDay = { legIdx -> moveLegTarget = dayIdx to legIdx },
                onBookLeg = { legIdx, leg ->
                    onBookSingleLeg("d${day.dayNumber}_$legIdx", plan.recommendedDates, leg)
                },
                onAddStop = {
                    activeLegEdit = LegEditTarget(
                        dayIndex = dayIdx,
                        legIndex = null,
                        initialLeg = LambdaTripLeg(legType = "DARSHAN")
                    )
                }
            )
        }

        // 5. Add Entire Planned Trip (Trains, Buses, Flights, Hotels, Cabs, Darshan) to Booking Cart & Checkout
        val totalLegsCount = plan.days.sumOf { it.legs.size }
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ready to Book All $totalLegsCount Planned Services?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Adds all trains, flights, buses, hotels & darshan into your Cart, then collects traveller & service preferences before 5:00 UPI payment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onAddTripToCartAndCheckout,
                        enabled = totalLegsCount > 0,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                    ) {
                        Text(
                            text = "Add Trip to Cart & Checkout (₹${plan.totalEstimatedInr})",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onSaveCompleteYatra,
                        enabled = !uiState.isSavingTrip,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                    ) {
                        Text(
                            text = if (uiState.isSavingTrip) "Saving Plan..." else "Save Itinerary Draft Only",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayItineraryCard(
    day: LambdaTripDay,
    dayIndex: Int,
    totalDays: Int,
    bookedLegKeys: Set<String>,
    onEditDayTitle: () -> Unit,
    onMoveLegWithinDay: (Int, Int) -> Unit,
    onEditLeg: (Int, LambdaTripLeg) -> Unit,
    onRemoveLeg: (Int) -> Unit,
    onMoveLegToOtherDay: (Int) -> Unit,
    onBookLeg: (Int, LambdaTripLeg) -> Unit,
    onAddStop: () -> Unit
) {
    var draggingLegIdx by remember(day.dayNumber, day.legs.size) { mutableStateOf<Int?>(null) }
    var dragAccumulatedY by remember(day.dayNumber, day.legs.size) { mutableFloatStateOf(0f) }
    val swapThresholdPx = with(LocalDensity.current) { 58.dp.toPx() }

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onEditDayTitle)
                ) {
                    Text(
                        text = "Day ${day.dayNumber}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (day.title.isNotBlank()) {
                        Text(
                            text = day.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = "+ Add Stop",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onAddStop)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            if (day.legs.isEmpty()) {
                Surface(
                    onClick = onAddStop,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tap + Add Stop to add a temple, train, stay, or cab.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                day.legs.forEachIndexed { legIdx, leg ->
                    val isDragging = draggingLegIdx == legIdx
                    val legKey = "d${day.dayNumber}_$legIdx"
                    val isBooked = legKey in bookedLegKeys

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isDragging) 1.5.dp else 1.dp,
                            color = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        shadowElevation = if (isDragging) 8.dp else 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isDragging) 2f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) dragAccumulatedY else 0f
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onBookLeg(legIdx, leg) }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.DragGrip,
                                contentDescription = "Drag to reorder",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .size(20.dp)
                                    .pointerInput(day.legs.size, legIdx) {
                                        detectVerticalDragGestures(
                                            onDragStart = {
                                                draggingLegIdx = legIdx
                                                dragAccumulatedY = 0f
                                            },
                                            onDragEnd = {
                                                draggingLegIdx = null
                                                dragAccumulatedY = 0f
                                            },
                                            onDragCancel = {
                                                draggingLegIdx = null
                                                dragAccumulatedY = 0f
                                            },
                                            onVerticalDrag = { change, dragAmount ->
                                                change.consume()
                                                dragAccumulatedY += dragAmount
                                                val curr = draggingLegIdx ?: return@detectVerticalDragGestures
                                                if (dragAccumulatedY > swapThresholdPx && curr < day.legs.lastIndex) {
                                                    onMoveLegWithinDay(curr, curr + 1)
                                                    draggingLegIdx = curr + 1
                                                    dragAccumulatedY = 0f
                                                } else if (dragAccumulatedY < -swapThresholdPx && curr > 0) {
                                                    onMoveLegWithinDay(curr, curr - 1)
                                                    draggingLegIdx = curr - 1
                                                    dragAccumulatedY = 0f
                                                }
                                            }
                                        )
                                    }
                            )

                            PilgrimIcon(
                                imageVector = PilgrimIcons.MapPin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = leg.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (leg.costInr == 0) "Free" else "₹${leg.costInr}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isBooked) SacredForestJade else MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (leg.subtitle.isNotBlank()) {
                                        Text(
                                            text = "· ${leg.subtitle}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            if (totalDays > 1) {
                                Surface(
                                    onClick = { onMoveLegToOtherDay(legIdx) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = "Move D${dayIndex + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onEditLeg(legIdx, leg) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                PilgrimIcon(
                                    imageVector = PilgrimIcons.EditQuill,
                                    contentDescription = "Edit stop",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = { onRemoveLeg(legIdx) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                PilgrimIcon(
                                    imageVector = PilgrimIcons.RemoveCircle,
                                    contentDescription = "Remove stop",
                                    tint = VermilionCrimson,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditOrAddLegDialog(
    target: LegEditTarget,
    uiState: AiPlannerUiState,
    onDismiss: () -> Unit,
    onSave: (LambdaTripLeg) -> Unit
) {
    var legType by remember { mutableStateOf(target.initialLeg.legType.ifBlank { "DARSHAN" }) }
    var title by remember { mutableStateOf(target.initialLeg.title) }
    var subtitle by remember { mutableStateOf(target.initialLeg.subtitle) }
    var costText by remember { mutableStateOf(target.initialLeg.costInr.toString()) }
    var durationText by remember { mutableStateOf(target.initialLeg.durationMins?.toString().orEmpty()) }
    var tip by remember { mutableStateOf(target.initialLeg.pilgrimTip) }
    var inventoryId by remember { mutableStateOf(target.initialLeg.inventoryDocId) }

    val adults = uiState.input.adults

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (target.legIndex == null) "Add Stop to Itinerary" else "Edit / Overwrite Stop",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ServiceType.entries.forEach { st ->
                        val selected = legType.equals(st.code, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { legType = st.code },
                            label = { Text(st.code) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Text(
                    text = "Quick Pick from Live Firestore Catalog",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (ServiceType.fromCode(legType)) {
                        ServiceType.DARSHAN -> items(uiState.temples, key = { it.id }) { temple ->
                            QuickCatalogChip(
                                title = temple.name,
                                sub = if (temple.specialDarshanInr == 0) "Free" else "₹${temple.specialDarshanInr * adults}",
                                onClick = {
                                    inventoryId = temple.id
                                    title = temple.name
                                    subtitle = "Darshan Pass · ${temple.city}"
                                    costText = (temple.specialDarshanInr * adults).toString()
                                    tip = temple.dressCode
                                }
                            )
                        }
                        ServiceType.TRAIN -> items(uiState.trains, key = { it.id }) { train ->
                            val fare = (train.fares["3A"] ?: train.fares.values.firstOrNull() ?: 500) * adults
                            QuickCatalogChip(
                                title = "${train.trainNo} ${train.fromCode}→${train.toCode}",
                                sub = "₹$fare (3A)",
                                onClick = {
                                    inventoryId = train.id
                                    title = "${train.trainNo} ${train.name}"
                                    subtitle = "${train.fromCode} → ${train.toCode} · ${train.depTime}"
                                    costText = fare.toString()
                                    tip = "Express rail (${train.duration})"
                                }
                            )
                        }
                        ServiceType.STAY -> items(uiState.stays, key = { it.id }) { stay ->
                            QuickCatalogChip(
                                title = stay.name,
                                sub = "${stay.city} · ₹${stay.pricePerNight}",
                                onClick = {
                                    inventoryId = stay.id
                                    title = stay.name
                                    subtitle = "${stay.city} · ${stay.distanceToTempleM}m to shrine"
                                    costText = stay.pricePerNight.toString()
                                }
                            )
                        }
                        ServiceType.BUS -> items(uiState.buses, key = { it.id }) { bus ->
                            QuickCatalogChip(
                                title = "${bus.fromCity}→${bus.toCity}",
                                sub = "${bus.operator} · ₹${bus.fare * adults}",
                                onClick = {
                                    inventoryId = bus.id
                                    title = "${bus.operator} (${bus.fromCity}→${bus.toCity})"
                                    subtitle = "${bus.busType} · ${bus.depTime}"
                                    costText = (bus.fare * adults).toString()
                                    durationText = (bus.durationHrs * 60).toInt().toString()
                                }
                            )
                        }
                        ServiceType.FLIGHT -> items(uiState.flights, key = { it.id }) { flt ->
                            QuickCatalogChip(
                                title = "${flt.fromIata}→${flt.toIata} ${flt.airline}",
                                sub = "₹${flt.fare * adults}",
                                onClick = {
                                    inventoryId = flt.id
                                    title = "${flt.airline} ${flt.flightNo}"
                                    subtitle = "${flt.fromIata} → ${flt.toIata} · ${flt.depTime}"
                                    costText = (flt.fare * adults).toString()
                                    durationText = flt.durationMins.toString()
                                }
                            )
                        }
                        ServiceType.CAB -> item {
                            QuickCatalogChip(
                                title = "Sedan AC Transfer",
                                sub = "₹1,200 est.",
                                onClick = {
                                    title = "Inter-Temple Sedan AC Cab"
                                    subtitle = "Door-to-door AC transfer"
                                    costText = "1200"
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Stop / Temple / Service Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Details / Timings") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Cost (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Mins") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val finalTitle = title.trim().ifBlank { "$legType Stop" }
                            onSave(
                                target.initialLeg.copy(
                                    legType = legType,
                                    inventoryDocId = inventoryId,
                                    title = finalTitle,
                                    subtitle = subtitle.trim(),
                                    costInr = costText.toIntOrNull() ?: 0,
                                    durationMins = durationText.toIntOrNull(),
                                    pilgrimTip = tip.trim()
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCatalogChip(
    title: String,
    sub: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun EditTextFieldDialog(
    header: String,
    label: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialValue) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(header, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(label) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(text) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Update")
                    }
                }
            }
        }
    }
}

@Composable
private fun MoveLegToDayDialog(
    days: List<LambdaTripDay>,
    currentDayIndex: Int,
    onDismiss: () -> Unit,
    onSelectDay: (Int) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Move Stop to Day", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                days.forEachIndexed { idx, day ->
                    val isCurrent = idx == currentDayIndex
                    Surface(
                        onClick = { if (!isCurrent) onSelectDay(idx) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCurrent) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Day ${day.dayNumber}: ${day.title}" + if (isCurrent) " (Current)" else "",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCurrent) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Close")
                }
            }
        }
    }
}
