package com.yatrasetu.app.ui.explore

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.Stay
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.ui.components.LiveCrowdPulseBadge
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.WarmLimestone
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.WarmSlate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TempleDetailScreen(
    temple: Temple?,
    liveCrowd: LiveCrowd?,
    nearbyStays: List<Stay>,
    onBack: () -> Unit,
    onBookDarshan: (String) -> Unit,
    onAddToAiYatra: (String) -> Unit,
    onBookStay: (String) -> Unit
) {
    if (temple == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmSandstoneIvory),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Temple details loading...", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(onClick = onBack) { Text("Back to Explore") }
            }
        }
        return
    }

    Scaffold(
        containerColor = WarmSandstoneIvory,
        bottomBar = {
            Surface(
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAddToAiYatra(temple.id) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BurnishedBrassGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CharcoalInk),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = DeepTempleTerracotta,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Add to AI Yatra", maxLines = 1)
                    }

                    Button(
                        onClick = { onBookDarshan(temple.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepTempleTerracotta,
                            contentColor = PureAlabaster
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ConfirmationNumber,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Book Darshan", maxLines = 1)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Image Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(276.dp)
                ) {
                    TemplePhotoBanner(
                        imageUrl = temple.imageUrl,
                        contentDescription = temple.name,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Transparent,
                                        CharcoalInk.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = PureAlabaster.copy(alpha = 0.92f),
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(16.dp)
                            .size(48.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = CharcoalInk
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LiveCrowdPulseBadge(liveCrowd = liveCrowd)
                        Text(
                            text = temple.name,
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureAlabaster
                        )
                        Text(
                            text = "${temple.city}, ${temple.state}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureAlabaster.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Live Crowd Occupancy Meter Card
            item {
                val cap = liveCrowd?.capacity ?: temple.capacity
                val net = liveCrowd?.netInside ?: 0
                val progress = liveCrowd?.occupancyFraction ?: 0.2f
                val statusColor = when ((liveCrowd?.status ?: "LOW").uppercase()) {
                    "HEAVY" -> VermilionCrimson
                    "MODERATE" -> MarigoldAmber
                    else -> SacredForestJade
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureAlabaster,
                    border = BorderStroke(1.dp, HairlineWarmStone),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Live Sanctum Telemetry",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalInk
                            )
                            Text(
                                text = "${(progress * 100).toInt()}% Full",
                                style = MaterialTheme.typography.titleMedium,
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            color = statusColor,
                            trackColor = WarmLimestone,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MetricPill("Inside", "$net / $cap")
                            MetricPill("Entered", "${liveCrowd?.inCount ?: 0}")
                            MetricPill("Exited", "${liveCrowd?.outCount ?: 0}")
                            MetricPill("Est. Wait", "${liveCrowd?.waitMins ?: 15} min")
                        }
                    }
                }
            }

            // Description & Essential Pilgrim Guide
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureAlabaster,
                    border = BorderStroke(1.dp, HairlineWarmStone),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = temple.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = CharcoalInk
                        )

                        InfoDetailRow(
                            icon = Icons.Rounded.Schedule,
                            label = "Darshan Timings",
                            value = temple.darshanTimings
                        )
                        InfoDetailRow(
                            icon = Icons.Rounded.Checkroom,
                            label = "Dress Code & Etiquette",
                            value = temple.dressCode
                        )
                        InfoDetailRow(
                            icon = Icons.Rounded.Train,
                            label = "Nearest Rail Hub & Pass",
                            value = "${temple.hubStation} · Special Darshan ₹${temple.specialDarshanInr} (${temple.dailySlotsAvailable} daily slots)"
                        )
                    }
                }
            }

            // Weekly Crowd Forecast
            if (temple.crowdForecast.isNotEmpty()) {
                item {
                    val orderedDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = PureAlabaster,
                        border = BorderStroke(1.dp, HairlineWarmStone),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Weekly Crowd Rhythm",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalInk
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                orderedDays.forEach { day ->
                                    val level = temple.crowdForecast[day] ?: "LOW"
                                    val (bg, fg) = when (level.uppercase()) {
                                        "HEAVY" -> CrimsonTint to VermilionCrimson
                                        "MODERATE" -> AmberTint to MarigoldAmber
                                        else -> JadeTint to SacredForestJade
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = bg,
                                        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
                                    ) {
                                        Text(
                                            text = "$day: $level",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = fg,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Nearby Dharamshalas & Budget Stays
            if (nearbyStays.isNotEmpty()) {
                item {
                    Text(
                        text = "Nearby Dharamshalas & Stays",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CharcoalInk,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
                items(nearbyStays, key = { it.id }) { stay ->
                    Surface(
                        onClick = { onBookStay(temple.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = PureAlabaster,
                        border = BorderStroke(1.dp, HairlineWarmStone),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (stay.category == "DHARAMSHALA") JadeTint else BrassTint
                                    ) {
                                        Text(
                                            text = if (stay.category == "DHARAMSHALA") "TRUST DHARAMSHALA" else "PILGRIM HOTEL",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (stay.category == "DHARAMSHALA") SacredForestJade else CharcoalInk,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (stay.seniorFriendly) {
                                        Text(
                                            text = "Senior Friendly",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SacredForestJade
                                        )
                                    }
                                }
                                Text(
                                    text = stay.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CharcoalInk
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bed,
                                        contentDescription = null,
                                        tint = WarmSlate,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${stay.distanceToTempleM}m from shrine · ★ ${stay.rating}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmSlate
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹${stay.pricePerNight}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DeepTempleTerracotta,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "/ night",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmSlate
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = WarmSlate)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = CharcoalInk,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun InfoDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = WarmLimestone,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DeepTempleTerracotta,
                modifier = Modifier.padding(8.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelLarge, color = CharcoalInk)
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = WarmSlate)
        }
    }
}
