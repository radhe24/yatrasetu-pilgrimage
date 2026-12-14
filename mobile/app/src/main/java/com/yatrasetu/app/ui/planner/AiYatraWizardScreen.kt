package com.yatrasetu.app.ui.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.ui.components.LiveCrowdPulseBadge
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.WarmLimestone
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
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

private val BudgetPresets = listOf(6000, 10000, 15000, 22000)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiYatraWizardScreen(
    uiState: AiPlannerUiState,
    onOriginCitySelected: (String) -> Unit,
    onToggleTemple: (String) -> Unit,
    onAdultsChange: (Int) -> Unit,
    onHasSeniorsChange: (Boolean) -> Unit,
    onBudgetChange: (Int) -> Unit,
    onGeneratePlan: () -> Unit
) {
    val input = uiState.input

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmSandstoneIvory)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BrassTint,
                    border = BorderStroke(1.dp, BurnishedBrassGold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = DeepTempleTerracotta,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "AWS LAMBDA ROUTE & BUDGET OPTIMIZER",
                            style = MaterialTheme.typography.labelMedium,
                            color = CharcoalInk
                        )
                    }
                }
                Text(
                    text = "AI Yatra Studio",
                    style = MaterialTheme.typography.displayMedium,
                    color = CharcoalInk
                )
                Text(
                    text = "Pick 2–3 temples and your budget cap. Our cloud engine plans the lowest-crowd dates, best trains/cabs, and nearest dharamshalas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmSlate
                )
            }
        }

        // 1. Origin City
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("1. Starting City", style = MaterialTheme.typography.titleMedium, color = CharcoalInk)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OriginCities.forEach { city ->
                            val selected = city.equals(input.originCity, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { onOriginCitySelected(city) },
                                label = { Text(city) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = WarmSandstoneIvory,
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
            }
        }

        // 2. Temple selection (2-3)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "2. Select 2–3 Sacred Temples (${input.selectedTempleIds.size}/3)",
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalInk
                )
                Text(
                    text = "Live crowd badges help you balance busy shrines with peaceful ones.",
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
                        text = "Temples not loaded yet—tap 'Initialize YatraSetu Firestore Catalog' on Explore or pick IDs from the catalog.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CharcoalInk,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(uiState.temples, key = { it.id }) { temple ->
                val selected = temple.id in input.selectedTempleIds
                val crowd = uiState.liveCrowdMap[temple.id]
                Surface(
                    onClick = { onToggleTemple(temple.id) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) TerracottaTint else PureAlabaster,
                    border = BorderStroke(
                        1.dp,
                        if (selected) DeepTempleTerracotta else HairlineWarmStone
                    ),
                    shadowElevation = if (selected) 3.dp else 2.dp,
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
                                color = CharcoalInk
                            )
                            Text(
                                text = "${temple.city}, ${temple.state} · Hub ${temple.hubStation}",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmSlate
                            )
                            LiveCrowdPulseBadge(liveCrowd = crowd)
                        }
                        Icon(
                            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) DeepTempleTerracotta else WarmSlate,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // 3. Group & Budget
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("3. Pilgrims & Budget Cap", style = MaterialTheme.typography.titleMedium, color = CharcoalInk)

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

        // Generate CTA
        item {
            Button(
                onClick = onGeneratePlan,
                enabled = !uiState.isGenerating,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepTempleTerracotta,
                    contentColor = PureAlabaster
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                if (uiState.isGenerating) {
                    CircularProgressIndicator(
                        color = PureAlabaster,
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
        }
    }
}
