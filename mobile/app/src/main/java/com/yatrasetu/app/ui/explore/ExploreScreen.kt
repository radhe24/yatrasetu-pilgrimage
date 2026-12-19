package com.yatrasetu.app.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yatrasetu.app.domain.model.AppLanguage
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.CrowdAlertItem
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.PilgrimGuide
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.ui.components.LiveCrowdPulseBadge
import com.yatrasetu.app.ui.components.RapidoActiveTicketCard
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.i18n.LocalAppStrings
import com.yatrasetu.app.ui.i18n.tr
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.SacredSaffron
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.trips.DigitalPassDialog

@Composable
fun ExploreScreen(
    uiState: ExploreUiState,
    userName: String,
    language: AppLanguage,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (ExploreFilter) -> Unit,
    onInitializeCatalog: () -> Unit,
    onOpenAiPlanner: (List<String>) -> Unit,
    onOpenService: (ServiceType) -> Unit,
    onOpenServiceWithTemple: (ServiceType, String) -> Unit = { svc, _ -> onOpenService(svc) },
    onOpenAllServicesHub: () -> Unit,
    onOpenMyBookings: () -> Unit,
    onOpenTempleDetail: (String) -> Unit,
    onBookGuide: (PilgrimGuide, String) -> Unit,
    onAdvanceTicketStage: (BookingRecord) -> Unit,
    onCancelTicket: (String) -> Unit,
    onOpenTicketDialog: (BookingRecord) -> Unit,
    onDismissTicketDialog: () -> Unit,
    cartCount: Int = 0,
    onOpenCart: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    var showAlertsDialog by remember { mutableStateOf(false) }
    var showAllTemplesDialog by remember { mutableStateOf(false) }
    var showGuidesDialog by remember { mutableStateOf(false) }

    uiState.activeTicketForDialog?.let { activeTicket ->
        DigitalPassDialog(
            booking = activeTicket,
            onDismiss = onDismissTicketDialog,
            onAdvanceStage = onAdvanceTicketStage,
            onCancelBooking = onCancelTicket
        )
    }

    if (showAlertsDialog) {
        LiveAlertsDialog(
            alerts = uiState.liveAlerts,
            temples = uiState.temples,
            liveCrowdMap = uiState.liveCrowdMap,
            seedMessage = uiState.seedMessage,
            onSyncCatalog = onInitializeCatalog,
            onOpenTemple = { tid ->
                showAlertsDialog = false
                onOpenTempleDetail(tid)
            },
            onDismiss = { showAlertsDialog = false }
        )
    }

    if (showAllTemplesDialog) {
        AllTemplesDialog(
            temples = uiState.filteredTemples,
            liveCrowdMap = uiState.liveCrowdMap,
            selectedFilter = uiState.selectedFilter,
            onSelectFilter = onSelectFilter,
            onOpenTemple = { tid ->
                showAllTemplesDialog = false
                onOpenTempleDetail(tid)
            },
            onDismiss = { showAllTemplesDialog = false }
        )
    }

    if (showGuidesDialog) {
        FindGuideDialog(
            guides = uiState.guides,
            temples = uiState.temples,
            onBookGuide = { guide, date ->
                showGuidesDialog = false
                onBookGuide(guide, date)
            },
            onDismiss = { showGuidesDialog = false }
        )
    }

    val featuredTemple = uiState.temples.firstOrNull { it.id == "rameswaram" }
        ?: uiState.temples.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 12.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Clean Header: Lotus Emblem + Title + All Services + Notification Bell
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = onOpenAllServicesHub,
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFAF6ED),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.SacredLotusLogo,
                                contentDescription = "Pilgrim Services",
                                tint = MaterialTheme.colorScheme.primary,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(2.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.appName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val firstName = userName.substringBefore(" ").ifBlank { "Traveler" }
                        Text(
                            text = "${language.greeting}, $firstName",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box {
                        IconButton(
                            onClick = onOpenCart,
                            modifier = Modifier.size(40.dp)
                        ) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.BookingCart,
                                contentDescription = "Booking Cart",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        if (cartCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp, end = 4.dp)
                            ) {
                                Text(
                                    text = cartCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Box {
                        IconButton(
                            onClick = { showAlertsDialog = true },
                            modifier = Modifier.size(40.dp)
                        ) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.TempleBell,
                                contentDescription = "Live alerts",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        if (uiState.liveAlerts.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 8.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(VermilionCrimson)
                            )
                        }
                    }
                }
            }
        }

        // 2. Pill Search Bar
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = s.searchPlaceholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    PilgrimIcon(
                        imageVector = PilgrimIcons.SearchLens,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.CloseCross,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 2b. Instant Visual Search Dropdown across ALL services (Temples, Hotels, Trains, Flights, Buses, Guides, Cabs)
        if (uiState.searchQuery.isNotBlank()) {
            item {
                val query = uiState.searchQuery.trim()
                val results = uiState.searchResults
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Results for \"$query\" (${results.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onSearchQueryChange("") }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        if (results.isEmpty()) {
                            Text(
                                text = "No exact catalog match. Tap a quick category below to book for \"$query\".",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        } else {
                            results.forEachIndexed { idx, res ->
                                if (idx > 0) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                }
                                SearchDropdownRow(
                                    result = res,
                                    onClick = {
                                        onSearchQueryChange("")
                                        when (res.kind) {
                                            SearchResultKind.TEMPLE -> onOpenTempleDetail(res.templeId)
                                            SearchResultKind.GUIDE -> showGuidesDialog = true
                                            else -> {
                                                val svc = res.serviceType ?: ServiceType.DARSHAN
                                                onOpenServiceWithTemple(svc, res.templeId)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val quickTravel = listOf(
                                "Temples" to ServiceType.DARSHAN,
                                "Hotels" to ServiceType.STAY,
                                "Cabs" to ServiceType.CAB,
                                "Trains" to ServiceType.TRAIN,
                                "Buses" to ServiceType.BUS,
                                "Flights" to ServiceType.FLIGHT
                            )
                            items(quickTravel) { (label, svc) ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        onSearchQueryChange("")
                                        onOpenService(svc)
                                    },
                                    label = { Text(label, maxLines = 1, softWrap = false) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Rapido-Style Live Active Tickets Dock (appears whenever user has active rides/tickets)
        if (uiState.activeTickets.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Active Live Tickets",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = JadeTint
                            ) {
                                Text(
                                    text = "${uiState.activeTickets.size} Live",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SacredForestJade,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = "All Tickets →",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenMyBookings)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }

                    if (uiState.activeTickets.size == 1) {
                        RapidoActiveTicketCard(
                            booking = uiState.activeTickets.first(),
                            onAdvanceStage = onAdvanceTicketStage,
                            onOpenPass = onOpenTicketDialog,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(uiState.activeTickets, key = { "live_${it.bookingId}" }) { ticket ->
                                RapidoActiveTicketCard(
                                    booking = ticket,
                                    onAdvanceStage = onAdvanceTicketStage,
                                    onOpenPass = onOpenTicketDialog,
                                    modifier = Modifier.width(316.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Editorial Sacred Discovery Spotlight Card
        item {
            val heroUrl = featuredTemple?.imageUrl
                ?: "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9f/Ramanathaswamy_Temple_01.jpg/960px-Ramanathaswamy_Temple_01.jpg"
            Surface(
                onClick = {
                    if (featuredTemple != null) onOpenTempleDetail(featuredTemple.id)
                },
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(192.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    TemplePhotoBanner(
                        imageUrl = heroUrl,
                        contentDescription = "Featured Temple",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Black.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = s.featuredTemple,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (featuredTemple != null) {
                                Text(
                                    text = featuredTemple.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = featuredTemple.city,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "${tr("Explore Shrine")} →",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Simple & Inviting 2x2 Journey Pillars (Curated Discovery instead of crowded grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = tr("Explore Your Journey"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    JourneyPillarCard(
                        title = tr("Darshan Passes"),
                        subtitle = tr("Live slots & QR"),
                        icon = PilgrimIcons.DarshanPassTicket,
                        accentColor = Color(0xFFD95D39),
                        tintBg = Color(0xFFFFF4EE),
                        onClick = { onOpenService(ServiceType.DARSHAN) },
                        modifier = Modifier.weight(1f)
                    )
                    JourneyPillarCard(
                        title = s.actTripPlan,
                        subtitle = tr("Smart route & map"),
                        icon = PilgrimIcons.YatraScrollMap,
                        accentColor = SacredSaffron,
                        tintBg = Color(0xFFFFF8E8),
                        onClick = { onOpenAiPlanner(emptyList()) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    JourneyPillarCard(
                        title = tr("Travel & Stays"),
                        subtitle = tr("Trains, cabs, hotels & buses"),
                        icon = PilgrimIcons.AllServicesHub,
                        accentColor = Color(0xFF0077B6),
                        tintBg = Color(0xFFEEF7FF),
                        onClick = onOpenAllServicesHub,
                        modifier = Modifier.weight(1f)
                    )
                    JourneyPillarCard(
                        title = tr("Local Guides"),
                        subtitle = tr("Sacred temple stories"),
                        icon = PilgrimIcons.ShrineGuide,
                        accentColor = SacredForestJade,
                        tintBg = Color(0xFFECFDF5),
                        onClick = { showGuidesDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 6. Popular Temples Header + See All + Horizontal Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.searchQuery.isBlank()) {
                            s.popularTemples
                        } else {
                            "${tr("Popular Temples")} (${uiState.popularTemples.size})"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = s.seeAll,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showAllTemplesDialog = true }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                if (uiState.popularTemples.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No temples matched \"${uiState.searchQuery}\". Use Quick Book above for any city or tap See All.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.popularTemples, key = { it.id }) { temple ->
                            PopularTempleCard(
                                temple = temple,
                                onClick = { onOpenTempleDetail(temple.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchDropdownRow(
    result: SearchDropdownResult,
    onClick: () -> Unit
) {
    val (fallbackIcon, badgeColor) = when (result.kind) {
        SearchResultKind.TEMPLE -> PilgrimIcons.MandirGopuram to SacredSaffron
        SearchResultKind.STAY -> PilgrimIcons.DharamshalaStay to SacredForestJade
        SearchResultKind.DARSHAN -> PilgrimIcons.DarshanPassTicket to SacredSaffron
        SearchResultKind.TRAIN -> PilgrimIcons.PilgrimTrain to Color(0xFF0077B6)
        SearchResultKind.FLIGHT -> PilgrimIcons.GarudaFlight to Color(0xFFB45309)
        SearchResultKind.BUS -> PilgrimIcons.PilgrimBus to Color(0xFF6D28D9)
        SearchResultKind.CAB -> PilgrimIcons.YatraRathTaxi to Color(0xFFEA580C)
        SearchResultKind.GUIDE -> PilgrimIcons.ShrineGuide to SacredForestJade
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!result.imageUrl.isNullOrBlank()) {
            TemplePhotoBanner(
                imageUrl = result.imageUrl,
                contentDescription = result.title,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.25f)),
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PilgrimIcon(
                        imageVector = fallbackIcon,
                        contentDescription = result.kind.label,
                        tint = badgeColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = result.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = result.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeColor.copy(alpha = 0.12f)
            ) {
                Text(
                    text = result.kind.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            if (result.priceOrBadge.isNotBlank()) {
                Text(
                    text = result.priceOrBadge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun JourneyPillarCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    tintBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = tintBg,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PilgrimIcon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PopularTempleCard(
    temple: Temple,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier.width(164.dp)
    ) {
        Column {
            TemplePhotoBanner(
                imageUrl = temple.imageUrl,
                contentDescription = temple.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            )
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = temple.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${temple.city}, ${temple.state}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LiveAlertsDialog(
    alerts: List<CrowdAlertItem>,
    temples: List<Temple>,
    liveCrowdMap: Map<String, LiveCrowd>,
    seedMessage: String?,
    onSyncCatalog: () -> Unit,
    onOpenTemple: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val quietTemples = temples.filter { liveCrowdMap[it.id]?.status.equals("LOW", ignoreCase = true) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.TempleBell,
                            contentDescription = null,
                            tint = SacredSaffron,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Live Temple Alerts",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.CloseCross,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (seedMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = JadeTint,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = seedMessage,
                            style = MaterialTheme.typography.labelLarge,
                            color = SacredForestJade,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (alerts.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = JadeTint.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "All monitored temples currently have calm crowd flow.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SacredForestJade,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    alerts.forEach { alert ->
                        val isCrit = alert.severity == "Critical"
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = (if (isCrit) CrimsonTint else Color(0xFFFEF3C7)).copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                (if (isCrit) VermilionCrimson else MarigoldAmber).copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${alert.templeName} · ${alert.severity.uppercase()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCrit) VermilionCrimson else MarigoldAmber
                                )
                                Text(
                                    text = alert.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (quietTemples.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Calm Shrines Right Now",
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredForestJade
                    )
                    quietTemples.take(3).forEach { temple ->
                        Surface(
                            onClick = { onOpenTemple(temple.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = temple.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${temple.city} · ~${liveCrowdMap[temple.id]?.waitMins ?: 15}m wait",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SacredForestJade
                                    )
                                }
                                PilgrimIcon(
                                    imageVector = PilgrimIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onSyncCatalog) {
                        Text("Refresh Cloud Sync")
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun AllTemplesDialog(
    temples: List<Temple>,
    liveCrowdMap: Map<String, LiveCrowd>,
    selectedFilter: ExploreFilter,
    onSelectFilter: (ExploreFilter) -> Unit,
    onOpenTemple: (String) -> Unit,
    onDismiss: () -> Unit
) {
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
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "All Temples (${temples.size})",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.CloseCross,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExploreFilter.entries) { filter ->
                        val selected = filter == selectedFilter
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFilter(filter) },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.secondary
                            )
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(temples, key = { "all_${it.id}" }) { temple ->
                        Surface(
                            onClick = { onOpenTemple(temple.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TemplePhotoBanner(
                                    imageUrl = temple.imageUrl,
                                    contentDescription = temple.name,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = temple.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${temple.city}, ${temple.state}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LiveCrowdPulseBadge(
                                        liveCrowd = liveCrowdMap[temple.id],
                                        compactLabel = false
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

@Composable
private fun FindGuideDialog(
    guides: List<PilgrimGuide>,
    temples: List<Temple>,
    onBookGuide: (PilgrimGuide, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCity by remember { mutableStateOf("All") }
    var selectedDate by remember { mutableStateOf("Tomorrow") }
    val cities = remember(guides) {
        listOf("All") + guides.map { it.city }.distinct()
    }
    val filtered = remember(guides, selectedCity) {
        guides.filter { selectedCity == "All" || it.city == selectedCity }
    }
    val templeNames = remember(temples) { temples.associate { it.id to it.name } }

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
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .padding(18.dp),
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
                        PilgrimIcon(
                            imageVector = PilgrimIcons.ShrineGuide,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Verified Local Guides",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.CloseCross,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Today", "Tomorrow", "This Weekend")) { d ->
                        FilterChip(
                            selected = selectedDate == d,
                            onClick = { selectedDate = d },
                            label = { Text(d) }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cities) { city ->
                        FilterChip(
                            selected = selectedCity == city,
                            onClick = { selectedCity = city },
                            label = { Text(city) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { guide ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                            text = guide.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${templeNames[guide.templeId] ?: guide.city} · ${guide.experienceYrs} yrs exp · ★ ${guide.rating}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "₹${guide.feeInr}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${guide.specialty} · Languages: ${guide.languages.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { onBookGuide(guide, selectedDate) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
                                ) {
                                    Text("Book Guide & Generate QR Pass")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
