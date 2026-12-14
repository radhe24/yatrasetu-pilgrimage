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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.yatrasetu.app.ui.components.LiveCrowdPulseBadge
import com.yatrasetu.app.ui.components.TemplePhotoBanner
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
import kotlin.math.roundToInt

private val OriginCities = listOf(
    "Visakhapatnam",
    "Hyderabad",
    "New Delhi",
    "Chennai",
    "Bengaluru",
    "Mumbai"
)

private val PreferredModes = listOf("Smart Mix", "Train First", "Flight + Cab", "Bus")
private val TravelPaces = listOf("Relaxed", "Balanced", "Express")
private val BudgetPresets = listOf(6000, 10000, 15000, 22000)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiYatraWizardScreen(
    uiState: AiPlannerUiState,
    onOriginCitySelected: (String) -> Unit,
    onToggleTemple: (String) -> Unit,
    onMoveSelectedTemple: (Int, Int) -> Unit,
    onPreferredModeChange: (String) -> Unit,
    onTravelPaceChange: (String) -> Unit,
    onAdultsChange: (Int) -> Unit,
    onHasSeniorsChange: (Boolean) -> Unit,
    onBudgetChange: (Int) -> Unit,
    onGeneratePlan: () -> Unit,
    onBuildManualPlan: () -> Unit
) {
    val input = uiState.input
    val templeMap = remember(uiState.temples) { uiState.temples.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VioletTint,
                    border = BorderStroke(1.dp, RoyalViolet.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = RoyalViolet,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "INTERACTIVE DRAGGABLE YATRA STUDIO",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = RoyalViolet
                        )
                    }
                }
                Text(
                    text = "Yatra Studio",
                    style = MaterialTheme.typography.displayMedium,
                    color = CharcoalInk
                )
                Text(
                    text = "Set your stop order by dragging temples, optimize on AWS Cloud, or jump straight into the draggable itinerary board.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmSlate
                )
            }
        }

        // 1. Starting City (Chips + Custom Input)
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineWarmStone),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("1. Starting City", style = MaterialTheme.typography.titleMedium, color = CharcoalInk)
                    OutlinedTextField(
                        value = input.originCity,
                        onValueChange = onOriginCitySelected,
                        label = { Text("Departure City (or pick below)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.LocationCity,
                                contentDescription = null,
                                tint = DeepTempleTerracotta
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = WarmLimestone.copy(alpha = 0.5f),
                            focusedBorderColor = DeepTempleTerracotta,
                            unfocusedBorderColor = HairlineWarmStone
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OriginCities.forEach { city ->
                            val selected = city.equals(input.originCity.trim(), ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { onOriginCitySelected(city) },
                                label = { Text(city) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = WarmLimestone,
                                    selectedContainerColor = TerracottaTint,
                                    selectedLabelColor = DeepTempleTerracotta
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.Transparent,
                                    selectedBorderColor = DeepTempleTerracotta
                                ),
                                modifier = Modifier.heightIn(min = 42.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Draggable Route Order Queue Widget (when temples selected)
        if (input.selectedTempleIds.isNotEmpty()) {
            item {
                DraggableTempleQueueCard(
                    originCity = input.originCity.ifBlank { "Origin" },
                    selectedIds = input.selectedTempleIds,
                    templeMap = templeMap,
                    onMove = onMoveSelectedTemple,
                    onRemove = onToggleTemple
                )
            }
        }

        // 3. Temple Picker (Up to 4)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "2. Pick 2–4 Sacred Temples (${input.selectedTempleIds.size}/4)",
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalInk
                )
                Text(
                    text = "Tap to add/remove temples, then drag them in the route card above.",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSlate
                )
            }
        }

        if (uiState.temples.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = WarmLimestone,
                    border = BorderStroke(1.dp, HairlineWarmStone),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Temples not loaded yet—tap 'Initialize YatraSetu Firestore Catalog' on Explore first.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CharcoalInk,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(uiState.temples, key = { it.id }) { temple ->
                val selectedIndex = input.selectedTempleIds.indexOf(temple.id)
                val selected = selectedIndex >= 0
                val crowd = uiState.liveCrowdMap[temple.id]
                Surface(
                    onClick = { onToggleTemple(temple.id) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) TerracottaTint.copy(alpha = 0.55f) else PureWhite,
                    border = BorderStroke(
                        1.dp,
                        if (selected) DeepTempleTerracotta else HairlineWarmStone
                    ),
                    shadowElevation = if (selected) 4.dp else 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TemplePhotoBanner(
                            imageUrl = temple.imageUrl,
                            contentDescription = temple.name,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = temple.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${temple.city}, ${temple.state} · Hub ${temple.hubStation}",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmSlate
                            )
                            LiveCrowdPulseBadge(liveCrowd = crowd)
                        }
                        if (selected) {
                            Surface(
                                shape = CircleShape,
                                color = DeepTempleTerracotta,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${selectedIndex + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = PureWhite
                                    )
                                }
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Select",
                                tint = WarmSlate,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Mode, Pace, Group & Budget
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineWarmStone),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("3. Preferences & Budget", style = MaterialTheme.typography.titleMedium, color = CharcoalInk)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Preferred Transport", style = MaterialTheme.typography.labelLarge, color = WarmSlate)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PreferredModes.forEach { mode ->
                                val selected = input.preferredMode == mode
                                FilterChip(
                                    selected = selected,
                                    onClick = { onPreferredModeChange(mode) },
                                    label = { Text(mode) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = WarmLimestone,
                                        selectedContainerColor = JadeTint,
                                        selectedLabelColor = SacredForestJade
                                    ),
                                    modifier = Modifier.heightIn(min = 40.dp)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Journey Pace", style = MaterialTheme.typography.labelLarge, color = WarmSlate)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TravelPaces.forEach { pace ->
                                val selected = input.travelPace == pace
                                FilterChip(
                                    selected = selected,
                                    onClick = { onTravelPaceChange(pace) },
                                    label = { Text(pace) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = WarmLimestone,
                                        selectedContainerColor = CoralTint,
                                        selectedLabelColor = CoralSaffron
                                    ),
                                    modifier = Modifier.heightIn(min = 40.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Adult Pilgrims", style = MaterialTheme.typography.bodyLarge, color = CharcoalInk)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onAdultsChange(input.adults - 1) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                            }
                            Text(
                                text = input.adults.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                color = CharcoalInk
                            )
                            IconButton(
                                onClick = { onAdultsChange(input.adults + 1) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Senior Citizen Priority", style = MaterialTheme.typography.bodyLarge, color = CharcoalInk)
                            Text(
                                text = "Prefers gentler transfers, lower berths & ground-floor stays",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmSlate
                            )
                        }
                        Switch(
                            checked = input.hasSeniors,
                            onCheckedChange = onHasSeniorsChange,
                            colors = SwitchDefaults.colors(checkedTrackColor = SacredForestJade)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Max Total Budget", style = MaterialTheme.typography.bodyLarge, color = CharcoalInk)
                            Text(
                                text = "₹${input.maxBudgetInr}",
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepTempleTerracotta,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = input.maxBudgetInr.toFloat(),
                            onValueChange = { raw ->
                                val rounded = ((raw / 500f).roundToInt() * 500).coerceIn(3000, 40000)
                                onBudgetChange(rounded)
                            },
                            valueRange = 3000f..40000f,
                            colors = SliderDefaults.colors(
                                thumbColor = DeepTempleTerracotta,
                                activeTrackColor = DeepTempleTerracotta,
                                inactiveTrackColor = WarmLimestone
                            )
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BudgetPresets.forEach { preset ->
                                val selected = input.maxBudgetInr == preset
                                FilterChip(
                                    selected = selected,
                                    onClick = { onBudgetChange(preset) },
                                    label = { Text("₹$preset") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = WarmLimestone,
                                        selectedContainerColor = TerracottaTint,
                                        selectedLabelColor = DeepTempleTerracotta
                                    ),
                                    modifier = Modifier.heightIn(min = 40.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.errorMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CrimsonTint,
                    border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = VermilionCrimson,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // CTAs: AI Optimize + Manual Editable Board
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onGeneratePlan,
                    enabled = !uiState.isGenerating,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepTempleTerracotta,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    if (uiState.isGenerating) {
                        CircularProgressIndicator(
                            color = PureWhite,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Consulting AWS Yatra Optimizer...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Optimize Yatra on AWS Cloud",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                OutlinedButton(
                    onClick = onBuildManualPlan,
                    enabled = !uiState.isGenerating && input.selectedTempleIds.isNotEmpty(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, RoyalViolet.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhite,
                        contentColor = RoyalViolet
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Build & Drag Custom Plan Manually",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DraggableTempleQueueCard(
    originCity: String,
    selectedIds: List<String>,
    templeMap: Map<String, com.yatrasetu.app.domain.model.Temple>,
    onMove: (Int, Int) -> Unit,
    onRemove: (String) -> Unit
) {
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val rowHeightPx = with(LocalDensity.current) { 64.dp.toPx() }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, DeepTempleTerracotta.copy(alpha = 0.25f)),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(TerracottaTint.copy(alpha = 0.55f), PureWhite)
                    )
                )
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Route,
                            contentDescription = null,
                            tint = DeepTempleTerracotta,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Drag to Reorder Stop Sequence",
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalInk
                        )
                    }
                    Surface(shape = RoundedCornerShape(50), color = PureWhite) {
                        Text(
                            text = "${selectedIds.size} stops",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepTempleTerracotta,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = "$originCity → " + selectedIds.joinToString(" → ") { templeMap[it]?.city ?: it },
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSlate,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedIds.forEachIndexed { index, templeId ->
                        val temple = templeMap[templeId]
                        val isDragging = draggingIndex == index
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite,
                            border = BorderStroke(
                                1.dp,
                                if (isDragging) DeepTempleTerracotta else HairlineWarmStone
                            ),
                            shadowElevation = if (isDragging) 10.dp else 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .zIndex(if (isDragging) 1f else 0f)
                                .graphicsLayer {
                                    translationY = if (isDragging) dragOffsetY else 0f
                                    scaleX = if (isDragging) 1.02f else 1f
                                    scaleY = if (isDragging) 1.02f else 1f
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DragIndicator,
                                    contentDescription = "Drag to reorder",
                                    tint = if (isDragging) DeepTempleTerracotta else WarmSlate,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .pointerInput(selectedIds.size, index) {
                                            detectVerticalDragGestures(
                                                onDragStart = {
                                                    draggingIndex = index
                                                    dragOffsetY = 0f
                                                },
                                                onDragEnd = {
                                                    draggingIndex = null
                                                    dragOffsetY = 0f
                                                },
                                                onDragCancel = {
                                                    draggingIndex = null
                                                    dragOffsetY = 0f
                                                },
                                                onVerticalDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragOffsetY += dragAmount
                                                    val activeIdx = draggingIndex ?: return@detectVerticalDragGestures
                                                    if (dragOffsetY > rowHeightPx * 0.65f && activeIdx < selectedIds.lastIndex) {
                                                        onMove(activeIdx, activeIdx + 1)
                                                        draggingIndex = activeIdx + 1
                                                        dragOffsetY -= rowHeightPx
                                                    } else if (dragOffsetY < -rowHeightPx * 0.65f && activeIdx > 0) {
                                                        onMove(activeIdx, activeIdx - 1)
                                                        draggingIndex = activeIdx - 1
                                                        dragOffsetY += rowHeightPx
                                                    }
                                                }
                                            )
                                        }
                                )

                                Surface(
                                    shape = CircleShape,
                                    color = TerracottaTint,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepTempleTerracotta
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = temple?.city ?: templeId,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CharcoalInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = temple?.name ?: "Sacred Shrine",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(
                                    onClick = { if (index > 0) onMove(index, index - 1) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowUpward,
                                        contentDescription = "Move up",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { if (index < selectedIds.lastIndex) onMove(index, index + 1) },
                                    enabled = index < selectedIds.lastIndex,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDownward,
                                        contentDescription = "Move down",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onRemove(templeId) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove stop",
                                        tint = WarmSlate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
