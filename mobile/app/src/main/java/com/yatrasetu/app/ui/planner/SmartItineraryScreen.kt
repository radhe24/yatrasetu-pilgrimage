package com.yatrasetu.app.ui.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.TempleHindu
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.LambdaPlanResponse
import com.yatrasetu.app.domain.model.LambdaTripLeg
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.components.BudgetBar
import com.yatrasetu.app.ui.components.UpiRedirectSection
import com.yatrasetu.app.ui.trips.DigitalPassDialog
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
fun SmartItineraryScreen(
    plan: LambdaPlanResponse,
    uiState: AiPlannerUiState,
    onEditInputs: () -> Unit,
    onBookSingleLeg: (legKey: String, travelDate: String, leg: LambdaTripLeg) -> Unit,
    onDismissBookedLegDialog: () -> Unit,
    onSaveCompleteYatra: () -> Unit,
    onViewMyTrips: () -> Unit
) {
    uiState.latestBookedLeg?.let { booked ->
        DigitalPassDialog(
            booking = booked,
            onDismiss = onDismissBookedLegDialog
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmSandstoneIvory)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onEditInputs,
                    shape = RoundedCornerShape(14.dp),
                    color = PureAlabaster,
                    border = BorderStroke(1.dp, HairlineWarmStone),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Edit inputs",
                        tint = CharcoalInk,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Your Optimized Yatra",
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
        }

        // Budget Bar
        item {
            BudgetBar(
                estimatedInr = plan.totalEstimatedInr,
                maxBudgetInr = plan.maxBudgetInr.takeIf { it > 0 } ?: uiState.input.maxBudgetInr,
                savingsInr = plan.savingsInr
            )
        }

        // Recommended Dates, Route Order & Distance Source
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = DeepTempleTerracotta)
                        Column {
                            Text(
                                text = "Best Window: ${plan.recommendedDates}",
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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Route, contentDescription = null, tint = SacredForestJade)
                        Column {
                            Text(
                                text = "Route: ${plan.optimizedRouteOrder.joinToString(" → ")}",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalInk
                            )
                            if (plan.distanceSource.isNotBlank()) {
                                Text(
                                    text = "Distance Matrix: ${plan.distanceSource}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmSlate
                                )
                            }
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = DeepTempleTerracotta,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Key Cloud Optimization Decisions",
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

        // Day-by-Day Timeline
        items(plan.days, key = { it.dayNumber }) { day ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = TerracottaTint
                        ) {
                            Text(
                                text = "DAY ${day.dayNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = DeepTempleTerracotta,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = day.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalInk
                        )
                    }

                    day.legs.forEachIndexed { idx, leg ->
                        val legKey = "d${day.dayNumber}_$idx"
                        val isBooked = legKey in uiState.bookedLegKeys
                        ItineraryLegCard(
                            leg = leg,
                            isBooked = isBooked,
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
        }

        // Save Confirmation Banner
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
                    Text("Edit Plan")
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
                            color = PureAlabaster,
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
private fun ItineraryLegCard(
    leg: LambdaTripLeg,
    isBooked: Boolean,
    onBookLeg: () -> Unit
) {
    val service = ServiceType.fromCode(leg.legType)
    val icon = when (service) {
        ServiceType.DARSHAN -> Icons.Rounded.TempleHindu
        ServiceType.TRAIN -> Icons.Rounded.Train
        ServiceType.STAY -> Icons.Rounded.Bed
        ServiceType.CAB -> Icons.Rounded.LocalTaxi
        ServiceType.BUS -> Icons.Rounded.DirectionsBus
        ServiceType.FLIGHT -> Icons.Rounded.Flight
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = WarmSandstoneIvory,
        border = BorderStroke(1.dp, HairlineWarmStone),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarmLimestone,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = leg.legType,
                        tint = DeepTempleTerracotta,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = leg.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CharcoalInk
                    )
                    Text(
                        text = leg.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate
                    )
                }
                Text(
                    text = if (leg.costInr == 0) "Free" else "₹${leg.costInr}",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepTempleTerracotta,
                    fontWeight = FontWeight.Bold
                )
            }

            if (leg.distanceKm != null || leg.durationMins != null) {
                val meta = buildList {
                    leg.distanceKm?.let { add("${it.toInt()} km") }
                    leg.durationMins?.let { add("${it}m") }
                }.joinToString(" · ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSlate
                )
            }

            if (leg.pilgrimTip.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TipsAndUpdates,
                        contentDescription = null,
                        tint = BurnishedBrassGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = leg.pilgrimTip,
                        style = MaterialTheme.typography.labelMedium,
                        color = CharcoalInk
                    )
                }
            }

            if (isBooked) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = JadeTint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SacredForestJade,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Pass Issued to My Trips",
                            style = MaterialTheme.typography.labelLarge,
                            color = SacredForestJade
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onBookLeg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DeepTempleTerracotta),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepTempleTerracotta),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                ) {
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Book This ${service.label} Leg")
                }
            }
        }
    }
}
