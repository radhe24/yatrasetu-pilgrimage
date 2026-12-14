package com.yatrasetu.app.ui.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.TempleHindu
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.yatrasetu.app.domain.model.LambdaPlanResponse
import com.yatrasetu.app.domain.model.LambdaTripLeg
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.components.BudgetBar
import com.yatrasetu.app.ui.components.UpiRedirectSection
import com.yatrasetu.app.ui.theme.AzureTeal
import com.yatrasetu.app.ui.theme.AzureTint
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.CoralSaffron
import com.yatrasetu.app.ui.theme.CoralTint
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.RoyalViolet
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.VioletTint
import com.yatrasetu.app.ui.theme.WarmLimestone
import com.yatrasetu.app.ui.theme.WarmSlate
import com.yatrasetu.app.ui.trips.DigitalPassDialog

private data class LegEditTarget(
    val dayIndex: Int,
    val legIndex: Int?, // null => adding a new leg
    val initialLeg: LambdaTripLeg
)

private data class DayMetaEditTarget(
    val dayIndex: Int?, // null => editing trip recommendedDates
    val title: String
)

@Composable
fun SmartItineraryScreen(
    plan: LambdaPlanResponse,
    uiState: AiPlannerUiState,
    onEditInputs: () -> Unit,
    onResetToOriginal: () -> Unit,
    onMoveLegWithinDay: (dayIndex: Int, fromIndex: Int, toIndex: Int) -> Unit,
    onMoveLegToDay: (fromDayIndex: Int, legIndex: Int, toDayIndex: Int) -> Unit,
    onMoveDay: (fromDayIndex: Int, toDayIndex: Int) -> Unit,
    onUpdateLeg: (dayIndex: Int, legIndex: Int, updatedLeg: LambdaTripLeg) -> Unit,
    onAddLegToDay: (dayIndex: Int, newLeg: LambdaTripLeg) -> Unit,
    onRemoveLeg: (dayIndex: Int, legIndex: Int) -> Unit,
    onAddDay: () -> Unit,
    onUpdateTripDates: (String) -> Unit,
    onUpdateDayTitle: (dayIndex: Int, newTitle: String) -> Unit,
    onBookSingleLeg: (legKey: String, travelDate: String, leg: LambdaTripLeg) -> Unit,
    onDismissBookedLegDialog: () -> Unit,
    onSaveCompleteYatra: () -> Unit,
    onViewMyTrips: () -> Unit
) {
    var activeLegEdit by remember { mutableStateOf<LegEditTarget?>(null) }
    var activeMetaEdit by remember { mutableStateOf<DayMetaEditTarget?>(null) }
    var moveLegTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) } // (dayIndex, legIndex)

    uiState.latestBookedLeg?.let { booked ->
        DigitalPassDialog(
            booking = booked,
            onDismiss = onDismissBookedLegDialog
        )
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
            },
            onDelete = target.legIndex?.let { idx ->
                {
                    onRemoveLeg(target.dayIndex, idx)
                    activeLegEdit = null
                }
            }
        )
    }

    activeMetaEdit?.let { meta ->
        EditTextFieldDialog(
            header = if (meta.dayIndex == null) "Overwrite Travel Dates" else "Overwrite Day ${meta.dayIndex + 1} Title",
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Edit/Reset Pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = onEditInputs,
                        shape = RoundedCornerShape(14.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, HairlineWarmStone),
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to wizard",
                            tint = CharcoalInk,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Draggable Yatra Board",
                            style = MaterialTheme.typography.headlineLarge,
                            color = CharcoalInk
                        )
                        Text(
                            text = "${uiState.input.originCity} · ${uiState.input.adults} pilgrim(s)" +
                                if (uiState.input.hasSeniors) " · Senior Priority" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSlate
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (uiState.isPlanCustomized) VioletTint else TerracottaTint
                    ) {
                        Text(
                            text = if (uiState.isPlanCustomized) "OVERWRITTEN BY YOU" else "AI OPTIMIZED PLAN",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.isPlanCustomized) RoyalViolet else DeepTempleTerracotta,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (uiState.isPlanCustomized && uiState.hasOriginalAiPlan) {
                        Surface(
                            onClick = onResetToOriginal,
                            shape = RoundedCornerShape(50),
                            color = WarmLimestone,
                            border = BorderStroke(1.dp, HairlineWarmStone)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = CharcoalInk,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Reset to AI",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CharcoalInk,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Budget Bar (recalculates live as user edits/drags)
        item {
            BudgetBar(
                estimatedInr = plan.totalEstimatedInr,
                maxBudgetInr = plan.maxBudgetInr.takeIf { it > 0 } ?: uiState.input.maxBudgetInr,
                savingsInr = plan.savingsInr,
                isCustomized = uiState.isPlanCustomized
            )
        }

        // Editable Dates & Route Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineWarmStone),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = TerracottaTint,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = DeepTempleTerracotta,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = plan.recommendedDates,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CharcoalInk
                                )
                                if (plan.dateReason.isNotBlank()) {
                                    Text(
                                        text = plan.dateReason,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WarmSlate
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = {
                                activeMetaEdit = DayMetaEditTarget(
                                    dayIndex = null,
                                    title = plan.recommendedDates
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Dates",
                                tint = DeepTempleTerracotta,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = JadeTint,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Route,
                                contentDescription = null,
                                tint = SacredForestJade,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Route: ${plan.optimizedRouteOrder.joinToString(" → ")}",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalInk
                            )
                            Text(
                                text = "Drag ≡ handles to reorder legs, or tap Edit to overwrite anything.",
                                style = MaterialTheme.typography.labelMedium,
                                color = SacredForestJade,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // AI Decisions Highlights
        if (plan.aiDecisions.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = BrassTint,
                    border = BorderStroke(1.dp, BurnishedBrassGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = CoralSaffron,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Planner Insights",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalInk
                            )
                        }
                        plan.aiDecisions.forEach { decision ->
                            Text(
                                text = "• $decision",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CharcoalInk
                            )
                        }
                    }
                }
            }
        }

        // Interactive Draggable Day Cards
        itemsIndexed(plan.days, key = { idx, d -> "day_${d.dayNumber}_$idx" }) { dayIndex, day ->
            val (dayAccent, dayTint) = dayColors(dayIndex)
            var draggingLegIndex by remember(day.legs.size) { mutableStateOf<Int?>(null) }
            var dragDeltaY by remember(day.legs.size) { mutableFloatStateOf(0f) }
            val legCardApproxPx = with(LocalDensity.current) { 142.dp.toPx() }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, dayAccent.copy(alpha = 0.25f)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Day Header with Edit Title & Day Reorder Arrows
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = dayTint
                            ) {
                                Text(
                                    text = "DAY ${day.dayNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = dayAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = day.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalInk,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            IconButton(
                                onClick = {
                                    activeMetaEdit = DayMetaEditTarget(
                                        dayIndex = dayIndex,
                                        title = day.title
                                    )
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit day title",
                                    tint = WarmSlate,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row {
                            IconButton(
                                onClick = { if (dayIndex > 0) onMoveDay(dayIndex, dayIndex - 1) },
                                enabled = dayIndex > 0,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = "Move Day Up",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { if (dayIndex < plan.days.lastIndex) onMoveDay(dayIndex, dayIndex + 1) },
                                enabled = dayIndex < plan.days.lastIndex,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = "Move Day Down",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (day.legs.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = WarmLimestone,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No legs in this day yet. Tap '+ Add Stop / Leg' below.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmSlate,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            day.legs.forEachIndexed { legIdx, leg ->
                                val legKey = "d${day.dayNumber}_$legIdx"
                                val isBooked = legKey in uiState.bookedLegKeys
                                val isDragging = draggingLegIndex == legIdx

                                DraggableItineraryLegCard(
                                    leg = leg,
                                    isBooked = isBooked,
                                    isDragging = isDragging,
                                    dragOffsetY = if (isDragging) dragDeltaY else 0f,
                                    canMoveUp = legIdx > 0,
                                    canMoveDown = legIdx < day.legs.lastIndex,
                                    canMoveToAnotherDay = plan.days.size > 1,
                                    onDragStart = {
                                        draggingLegIndex = legIdx
                                        dragDeltaY = 0f
                                    },
                                    onDragDelta = { delta ->
                                        dragDeltaY += delta
                                        val active = draggingLegIndex ?: return@DraggableItineraryLegCard
                                        if (dragDeltaY > legCardApproxPx * 0.6f && active < day.legs.lastIndex) {
                                            onMoveLegWithinDay(dayIndex, active, active + 1)
                                            draggingLegIndex = active + 1
                                            dragDeltaY -= legCardApproxPx
                                        } else if (dragDeltaY < -legCardApproxPx * 0.6f && active > 0) {
                                            onMoveLegWithinDay(dayIndex, active, active - 1)
                                            draggingLegIndex = active - 1
                                            dragDeltaY += legCardApproxPx
                                        }
                                    },
                                    onDragEnd = {
                                        draggingLegIndex = null
                                        dragDeltaY = 0f
                                    },
                                    onMoveUp = { onMoveLegWithinDay(dayIndex, legIdx, legIdx - 1) },
                                    onMoveDown = { onMoveLegWithinDay(dayIndex, legIdx, legIdx + 1) },
                                    onEditLeg = {
                                        activeLegEdit = LegEditTarget(
                                            dayIndex = dayIndex,
                                            legIndex = legIdx,
                                            initialLeg = leg
                                        )
                                    },
                                    onMoveDay = {
                                        moveLegTarget = dayIndex to legIdx
                                    },
                                    onBookLeg = {
                                        onBookSingleLeg(
                                            legKey,
                                            "${plan.recommendedDates} · Day ${day.dayNumber}",
                                            leg
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Add New Leg to this Day
                    OutlinedButton(
                        onClick = {
                            activeLegEdit = LegEditTarget(
                                dayIndex = dayIndex,
                                legIndex = null,
                                initialLeg = LambdaTripLeg(
                                    legType = "DARSHAN",
                                    title = "",
                                    subtitle = "",
                                    costInr = 0,
                                    pilgrimTip = ""
                                )
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, dayAccent.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = dayAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Stop / Transport / Stay to Day ${day.dayNumber}")
                    }
                }
            }
        }

        // Add Extra Day button
        item {
            OutlinedButton(
                onClick = onAddDay,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DeepTempleTerracotta.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = DeepTempleTerracotta
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Day ${plan.days.size + 1} to Itinerary")
            }
        }

        // Save Confirmation Banner + Direct UPI Redirects
        if (uiState.savedTripMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = JadeTint,
                    border = BorderStroke(1.dp, SacredForestJade.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.BookmarkAdded, contentDescription = null, tint = SacredForestJade)
                            Text(
                                text = uiState.savedTripMessage,
                                style = MaterialTheme.typography.titleMedium,
                                color = SacredForestJade
                            )
                        }
                        OutlinedButton(
                            onClick = onViewMyTrips,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SacredForestJade),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SacredForestJade),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Open My Trips & QR Passes")
                        }
                    }
                }
            }

            if (plan.totalEstimatedInr > 0) {
                item {
                    UpiRedirectSection(amountInr = plan.totalEstimatedInr)
                }
            }
        }

        // Save Complete Yatra Action
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onEditInputs,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                ) {
                    Text("Change Temples")
                }

                Button(
                    onClick = onSaveCompleteYatra,
                    enabled = !uiState.isSavingTrip,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SacredForestJade),
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 52.dp)
                ) {
                    if (uiState.isSavingTrip) {
                        CircularProgressIndicator(
                            color = PureWhite,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text("Save Complete Yatra")
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggableItineraryLegCard(
    leg: LambdaTripLeg,
    isBooked: Boolean,
    isDragging: Boolean,
    dragOffsetY: Float,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    canMoveToAnotherDay: Boolean,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEditLeg: () -> Unit,
    onMoveDay: () -> Unit,
    onBookLeg: () -> Unit
) {
    val service = ServiceType.fromCode(leg.legType)
    val (icon, accent, tintBg) = when (service) {
        ServiceType.DARSHAN -> Triple(Icons.Rounded.TempleHindu, DeepTempleTerracotta, TerracottaTint)
        ServiceType.TRAIN -> Triple(Icons.Rounded.Train, AzureTeal, AzureTint)
        ServiceType.STAY -> Triple(Icons.Rounded.Bed, SacredForestJade, JadeTint)
        ServiceType.CAB -> Triple(Icons.Rounded.LocalTaxi, CoralSaffron, CoralTint)
        ServiceType.BUS -> Triple(Icons.Rounded.DirectionsBus, RoyalViolet, VioletTint)
        ServiceType.FLIGHT -> Triple(Icons.Rounded.Flight, BurnishedBrassGold, BrassTint)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(
            width = if (isDragging) 1.5.dp else 1.dp,
            color = if (isDragging) DeepTempleTerracotta else HairlineWarmStone
        ),
        shadowElevation = if (isDragging) 10.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 2f else 0f)
            .graphicsLayer {
                translationY = dragOffsetY
                scaleX = if (isDragging) 1.02f else 1f
                scaleY = if (isDragging) 1.02f else 1f
            }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Drag Handle
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = "Drag to reorder",
                    tint = if (isDragging) DeepTempleTerracotta else WarmSlate,
                    modifier = Modifier
                        .size(28.dp)
                        .pointerInput(leg) {
                            detectVerticalDragGestures(
                                onDragStart = { onDragStart() },
                                onDragEnd = { onDragEnd() },
                                onDragCancel = { onDragEnd() },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragDelta(dragAmount)
                                }
                            )
                        }
                )

                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = tintBg,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = leg.legType,
                        tint = accent,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = leg.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CharcoalInk
                    )
                    if (leg.subtitle.isNotBlank()) {
                        Text(
                            text = leg.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSlate
                        )
                    }
                }

                Surface(shape = RoundedCornerShape(50), color = tintBg) {
                    Text(
                        text = if (leg.costInr == 0) "Free" else "₹${leg.costInr}",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (leg.distanceKm != null || leg.durationMins != null) {
                val meta = buildList {
                    leg.distanceKm?.let { add("${it.toInt()} km") }
                    leg.durationMins?.let { add("${it}m") }
                }.joinToString(" · ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSlate,
                    modifier = Modifier.padding(start = 36.dp)
                )
            }

            if (leg.pilgrimTip.isNotBlank()) {
                Row(
                    modifier = Modifier.padding(start = 36.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TipsAndUpdates,
                        contentDescription = null,
                        tint = BurnishedBrassGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = leg.pilgrimTip,
                        style = MaterialTheme.typography.labelMedium,
                        color = CharcoalInk
                    )
                }
            }

            // Practical Action Strip: Move ↑/↓, Move Day, Overwrite/Edit, Book
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = canMoveUp,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Move up",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = canMoveDown,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = "Move down",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (canMoveToAnotherDay) {
                        IconButton(
                            onClick = onMoveDay,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.DriveFileMove,
                                contentDescription = "Move to another day",
                                tint = RoyalViolet,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onEditLeg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HairlineWarmStone),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = CharcoalInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Overwrite",
                            style = MaterialTheme.typography.labelMedium,
                            color = CharcoalInk
                        )
                    }

                    if (isBooked) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = JadeTint,
                            modifier = Modifier.heightIn(min = 38.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SacredForestJade,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Pass Issued",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SacredForestJade,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onBookLeg,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 38.dp)
                        ) {
                            Text(
                                text = "Book",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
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
    onSave: (LambdaTripLeg) -> Unit,
    onDelete: (() -> Unit)?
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
            shape = RoundedCornerShape(26.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, HairlineWarmStone),
            shadowElevation = 10.dp,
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
                    text = if (target.legIndex == null) "Add New Stop / Leg" else "Overwrite Travel Leg",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CharcoalInk
                )

                Text("1. Service Type", style = MaterialTheme.typography.labelLarge, color = WarmSlate)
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
                                containerColor = WarmLimestone,
                                selectedContainerColor = TerracottaTint,
                                selectedLabelColor = DeepTempleTerracotta
                            )
                        )
                    }
                }

                // Quick-Pick from Live Firestore Catalog to overwrite effortlessly
                Text(
                    text = "Quick Pick from Live Catalog (Optional)",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepTempleTerracotta
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (ServiceType.fromCode(legType)) {
                        ServiceType.DARSHAN -> items(uiState.temples, key = { it.id }) { temple ->
                            QuickCatalogChip(
                                title = temple.city,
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
                                sub = "₹$fare (3A × $adults)",
                                onClick = {
                                    inventoryId = train.id
                                    title = "${train.trainNo} ${train.name}"
                                    subtitle = "${train.fromCode} → ${train.toCode} · ${train.depTime}–${train.arrTime} (3A)"
                                    costText = fare.toString()
                                    tip = "Express rail leg (${train.duration})."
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
                                    subtitle = "${stay.city} · ${stay.distanceToTempleM}m to shrine · 1 night"
                                    costText = stay.pricePerNight.toString()
                                    tip = if (stay.seniorFriendly) "Senior-friendly pure-veg stay." else "Verified pilgrim stay."
                                }
                            )
                        }
                        ServiceType.BUS -> items(uiState.buses, key = { it.id }) { bus ->
                            val fare = bus.fare * adults
                            QuickCatalogChip(
                                title = "${bus.fromCity}→${bus.toCity}",
                                sub = "${bus.operator} · ₹$fare",
                                onClick = {
                                    inventoryId = bus.id
                                    title = "${bus.operator} · ${bus.fromCity} → ${bus.toCity}"
                                    subtitle = "${bus.busType} · ${bus.depTime}–${bus.arrTime}"
                                    costText = fare.toString()
                                    durationText = (bus.durationHrs * 60).toInt().toString()
                                }
                            )
                        }
                        ServiceType.FLIGHT -> items(uiState.flights, key = { it.id }) { flt ->
                            val fare = flt.fare * adults
                            QuickCatalogChip(
                                title = "${flt.fromIata}→${flt.toIata} ${flt.airline}",
                                sub = "₹$fare (${flt.durationMins}m)",
                                onClick = {
                                    inventoryId = flt.id
                                    title = "${flt.airline} ${flt.flightNo}"
                                    subtitle = "${flt.fromIata} → ${flt.toIata} · ${flt.depTime}–${flt.arrTime}"
                                    costText = fare.toString()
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

                HorizontalDivider(color = HairlineWarmStone)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (Temple / Train / Stay / Cab)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Route / Timings / Notes") },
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
                        label = { Text("Duration (mins)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = tip,
                    onValueChange = { tip = it },
                    label = { Text("Pilgrim Tip / Custom Note") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onDelete != null) {
                        OutlinedButton(
                            onClick = onDelete,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = VermilionCrimson),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                        }
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            val finalTitle = title.trim().ifBlank { "$legType Custom Stop" }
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
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Save Overwrite")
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
        shape = RoundedCornerShape(14.dp),
        color = WarmLimestone,
        border = BorderStroke(1.dp, HairlineWarmStone)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = CharcoalInk)
            Text(text = sub, style = MaterialTheme.typography.labelMedium, color = DeepTempleTerracotta)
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
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, HairlineWarmStone),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(header, style = MaterialTheme.typography.titleLarge, color = CharcoalInk)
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
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta)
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
    days: List<com.yatrasetu.app.domain.model.LambdaTripDay>,
    currentDayIndex: Int,
    onDismiss: () -> Unit,
    onSelectDay: (Int) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, HairlineWarmStone),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Move Leg to Day", style = MaterialTheme.typography.titleLarge, color = CharcoalInk)
                days.forEachIndexed { idx, day ->
                    val isCurrent = idx == currentDayIndex
                    Surface(
                        onClick = { if (!isCurrent) onSelectDay(idx) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isCurrent) WarmLimestone else TerracottaTint.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, HairlineWarmStone),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Day ${day.dayNumber}: ${day.title}" + if (isCurrent) " (Current)" else "",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCurrent) WarmSlate else DeepTempleTerracotta,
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

private fun dayColors(dayIndex: Int): Pair<Color, Color> = when (dayIndex % 4) {
    0 -> DeepTempleTerracotta to TerracottaTint
    1 -> SacredForestJade to JadeTint
    2 -> CoralSaffron to CoralTint
    else -> RoyalViolet to VioletTint
}
