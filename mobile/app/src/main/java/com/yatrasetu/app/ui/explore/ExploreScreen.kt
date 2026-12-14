package com.yatrasetu.app.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TempleHindu
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yatrasetu.app.domain.model.AppLanguage
import com.yatrasetu.app.domain.model.CircuitPreset
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.ui.components.BentoServiceTile
import com.yatrasetu.app.ui.components.LiveCrowdPulseBadge
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.theme.AzureTeal
import com.yatrasetu.app.ui.theme.AzureTint
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.CoralSaffron
import com.yatrasetu.app.ui.theme.CoralTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.DeepTerracottaDark
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.RoyalViolet
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.VioletTint
import com.yatrasetu.app.ui.theme.WarmLimestone
import com.yatrasetu.app.ui.theme.WarmSlate

@Composable
fun ExploreScreen(
    uiState: ExploreUiState,
    userName: String,
    language: AppLanguage,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (ExploreFilter) -> Unit,
    onInitializeCatalog: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAiPlanner: (List<String>) -> Unit,
    onOpenService: (ServiceType) -> Unit,
    onOpenTempleDetail: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 14.dp,
            bottom = 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Editorial Pure-White Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = TerracottaTint,
                        border = BorderStroke(1.dp, DeepTempleTerracotta.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = "YATRASETU · SMART PILGRIMAGE",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepTempleTerracotta,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "${language.greeting}, ${userName.substringBefore(" ").ifBlank { "Pilgrim" }}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CharcoalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Plan custom routes, watch live crowd flow & book passes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate
                    )
                }

                Surface(
                    onClick = onOpenProfile,
                    shape = RoundedCornerShape(50),
                    color = PureWhite,
                    border = BorderStroke(1.dp, DeepTempleTerracotta.copy(alpha = 0.22f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(DeepTempleTerracotta, RoyalViolet)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Profile",
                                tint = PureWhite,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = "Profile",
                            style = MaterialTheme.typography.labelLarge,
                            color = CharcoalInk
                        )
                    }
                }
            }
        }

        // 2. Search Bar + Practical Quick-Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PureWhite,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = "Search temple, city, or station code (TPTY, BSB)...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = DeepTempleTerracotta
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = WarmSlate
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = PureWhite,
                            focusedBorderColor = DeepTempleTerracotta,
                            unfocusedBorderColor = HairlineWarmStone
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = WarmSlate,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    items(ExploreFilter.entries) { filter ->
                        val selected = filter == uiState.selectedFilter
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFilter(filter) },
                            label = {
                                Text(
                                    text = filter.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = WarmLimestone,
                                labelColor = CharcoalInk,
                                selectedContainerColor = TerracottaTint,
                                selectedLabelColor = DeepTempleTerracotta
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = Color.Transparent,
                                selectedBorderColor = DeepTempleTerracotta.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.heightIn(min = 40.dp)
                        )
                    }
                }
            }
        }

        // 3. Empty Firestore 1-Tap Initialization Banner
        if (uiState.temples.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = BrassTint,
                    border = BorderStroke(1.dp, BurnishedBrassGold),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudUpload,
                                contentDescription = null,
                                tint = CoralSaffron
                            )
                            Text(
                                text = "Firestore Catalog Not Seeded Yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalInk
                            )
                        }
                        Text(
                            text = "Load all 10 temples, trains, buses, flights, dharamshalas, cab rates, and live crowd telemetry into Cloud Firestore in one tap.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalInk.copy(alpha = 0.85f)
                        )
                        Button(
                            onClick = onInitializeCatalog,
                            enabled = !uiState.isSeeding,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepTempleTerracotta,
                                contentColor = PureWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                        ) {
                            if (uiState.isSeeding) {
                                CircularProgressIndicator(
                                    color = PureWhite,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Initializing Catalog...")
                            } else {
                                Text("Initialize YatraSetu Firestore Catalog (1 Tap)")
                            }
                        }
                    }
                }
            }
        }

        if (uiState.seedMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = JadeTint,
                    border = BorderStroke(1.dp, SacredForestJade.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.seedMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SacredForestJade,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // 4. Interactive Draggable Yatra Studio Hero Card
        item {
            val heroPhoto = uiState.temples.firstOrNull { it.id == "tirupati" }?.imageUrl
                ?: "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d9/Tirumala_Venkateswara_temple_entrance_09062015.JPG/960px-Tirumala_Venkateswara_temple_entrance_09062015.JPG"
            Surface(
                onClick = { onOpenAiPlanner(emptyList()) },
                shape = RoundedCornerShape(28.dp),
                color = DeepTerracottaDark,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    TemplePhotoBanner(
                        imageUrl = heroPhoto,
                        contentDescription = "Interactive Yatra Studio",
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        DeepTerracottaDark.copy(alpha = 0.94f),
                                        DeepTempleTerracotta.copy(alpha = 0.88f),
                                        RoyalViolet.copy(alpha = 0.82f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BurnishedBrassGold.copy(alpha = 0.24f),
                                border = BorderStroke(1.dp, BurnishedBrassGold.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = BurnishedBrassGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "DRAGGABLE YATRA STUDIO",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BurnishedBrassGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Craft & Customize Your 2–3 Temple Yatra",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "Drag stops to reorder, overwrite trains/stays/costs live, and optimize dates with AWS Cloud.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.88f)
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PureWhite,
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Open Yatra Studio",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepTempleTerracotta
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = DeepTempleTerracotta,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Signature Asymmetric Bento Services Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quick Bookings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CharcoalInk
                    )
                    Text(
                        text = "Instant QR + UPI",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepTempleTerracotta,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Featured 2-column row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoServiceTile(
                        title = "Darshan",
                        subtitle = "Priority & Free QR",
                        icon = Icons.Rounded.TempleHindu,
                        tint = DeepTempleTerracotta,
                        tintBg = TerracottaTint,
                        featured = true,
                        onClick = { onOpenService(ServiceType.DARSHAN) },
                        modifier = Modifier.weight(1f)
                    )
                    BentoServiceTile(
                        title = "Stays",
                        subtitle = "Trust Dharamshalas",
                        icon = Icons.Rounded.Bed,
                        tint = SacredForestJade,
                        tintBg = JadeTint,
                        featured = true,
                        onClick = { onOpenService(ServiceType.STAY) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Compact 4-item transit grid (2x2)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoServiceTile(
                        title = "Trains",
                        subtitle = "SL · 3A · 2A",
                        icon = Icons.Rounded.Train,
                        tint = AzureTeal,
                        tintBg = AzureTint,
                        onClick = { onOpenService(ServiceType.TRAIN) },
                        modifier = Modifier.weight(1f)
                    )
                    BentoServiceTile(
                        title = "Cabs",
                        subtitle = "Inter-Temple",
                        icon = Icons.Rounded.LocalTaxi,
                        tint = CoralSaffron,
                        tintBg = CoralTint,
                        onClick = { onOpenService(ServiceType.CAB) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoServiceTile(
                        title = "Buses",
                        subtitle = "RTC & Volvo",
                        icon = Icons.Rounded.DirectionsBus,
                        tint = RoyalViolet,
                        tintBg = VioletTint,
                        onClick = { onOpenService(ServiceType.BUS) },
                        modifier = Modifier.weight(1f)
                    )
                    BentoServiceTile(
                        title = "Flights",
                        subtitle = "Direct Air",
                        icon = Icons.Rounded.Flight,
                        tint = BurnishedBrassGold,
                        tintBg = BrassTint,
                        onClick = { onOpenService(ServiceType.FLIGHT) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 6. Live Temple Crowd Pulse Strip
        if (uiState.temples.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Live Temple Crowd Pulse",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CharcoalInk
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = JadeTint
                        ) {
                            Text(
                                text = "LIVE CAMERA AI",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SacredForestJade,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.temples, key = { it.id }) { temple ->
                            LivePulseTempleCard(
                                temple = temple,
                                crowd = uiState.liveCrowdMap[temple.id],
                                onClick = { onOpenTempleDetail(temple.id) }
                            )
                        }
                    }
                }
            }
        }

        // 7. Curated Sacred Circuits
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Curated Sacred Circuits",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CharcoalInk
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.circuits, key = { it.id }) { circuit ->
                        CircuitPresetCard(
                            circuit = circuit,
                            onClick = { onOpenAiPlanner(circuit.templeIds) }
                        )
                    }
                }
            }
        }

        // 8. Sacred Destinations Directory
        if (uiState.filteredTemples.isNotEmpty()) {
            item {
                Text(
                    text = if (uiState.searchQuery.isBlank() && uiState.selectedFilter == ExploreFilter.ALL) {
                        "Sacred Destinations"
                    } else {
                        "Matching Shrines (${uiState.filteredTemples.size})"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = CharcoalInk
                )
            }
            items(uiState.filteredTemples, key = { "dir_${it.id}" }) { temple ->
                TempleDirectoryCard(
                    temple = temple,
                    crowd = uiState.liveCrowdMap[temple.id],
                    onClick = { onOpenTempleDetail(temple.id) }
                )
            }
        } else if (uiState.temples.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = WarmLimestone,
                    border = BorderStroke(1.dp, HairlineWarmStone),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No temples match the current filter/search. Tap 'All Shrines' to view all destinations.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LivePulseTempleCard(
    temple: Temple,
    crowd: LiveCrowd?,
    onClick: () -> Unit
) {
    val progress = crowd?.occupancyFraction ?: 0.2f
    val statusColor = when ((crowd?.status ?: "LOW").uppercase()) {
        "HEAVY" -> VermilionCrimson
        "MODERATE" -> MarigoldAmber
        else -> SacredForestJade
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineWarmStone),
        shadowElevation = 4.dp,
        modifier = Modifier.width(260.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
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
                                    Color.Black.copy(alpha = 0.14f),
                                    Color.Transparent,
                                    CharcoalInk.copy(alpha = 0.80f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    LiveCrowdPulseBadge(liveCrowd = crowd)
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${temple.city} · Hub ${temple.hubStation}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = temple.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LinearProgressIndicator(
                    progress = { progress },
                    color = statusColor,
                    trackColor = WarmLimestone,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
                val occupancy = crowd?.let { "${it.netInside}/${it.capacity} inside (${it.occupancyPercent}%)" }
                    ?: "Capacity ${temple.capacity}"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = occupancy,
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepTempleTerracotta,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = crowd?.let { "~${it.waitMins}m wait" } ?: "Live",
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CircuitPresetCard(
    circuit: CircuitPreset,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineWarmStone),
        shadowElevation = 4.dp,
        modifier = Modifier.width(280.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                TemplePhotoBanner(
                    imageUrl = circuit.imageUrl,
                    contentDescription = circuit.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.14f),
                                    CharcoalInk.copy(alpha = 0.70f)
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PureWhite.copy(alpha = 0.94f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${circuit.badge} · ${circuit.durationDays}D",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepTempleTerracotta,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = circuit.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                )
            }
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = circuit.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = CharcoalInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "From ₹${circuit.startingInr}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredForestJade,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = TerracottaTint
                    ) {
                        Text(
                            text = "Customize →",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepTempleTerracotta,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TempleDirectoryCard(
    temple: Temple,
    crowd: LiveCrowd?,
    onClick: () -> Unit
) {
    val progress = crowd?.occupancyFraction ?: 0.25f
    val statusColor = when ((crowd?.status ?: "LOW").uppercase()) {
        "HEAVY" -> VermilionCrimson
        "MODERATE" -> MarigoldAmber
        else -> SacredForestJade
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineWarmStone),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TemplePhotoBanner(
                imageUrl = temple.imageUrl,
                contentDescription = temple.name,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                LiveCrowdPulseBadge(liveCrowd = crowd)
                Text(
                    text = temple.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${temple.city}, ${temple.state} · ${temple.darshanTimings}",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LinearProgressIndicator(
                    progress = { progress },
                    color = statusColor,
                    trackColor = WarmLimestone,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                )
                Text(
                    text = if (temple.specialDarshanInr == 0) {
                        "Free Sugam Darshan · Hub ${temple.hubStation}"
                    } else {
                        "Special Darshan ₹${temple.specialDarshanInr} · Hub ${temple.hubStation}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = DeepTempleTerracotta,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
