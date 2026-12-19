package com.yatrasetu.app.ui.services

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.i18n.LocalAppStrings
import com.yatrasetu.app.ui.i18n.tr
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.AzureTeal
import com.yatrasetu.app.ui.theme.AzureTint
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CoralSaffron
import com.yatrasetu.app.ui.theme.CoralTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.RoyalViolet
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VioletTint

private data class ServiceHubItem(
    val type: ServiceType,
    val title: String,
    val subtitle: String,
    val availability: String,
    val icon: ImageVector,
    val tint: Color,
    val tintBg: Color
)

@Composable
fun ServicesHubScreen(
    uiState: ServicesUiState,
    cartCount: Int = 0,
    onBack: () -> Unit,
    onOpenCart: () -> Unit = {},
    onSelectService: (ServiceType) -> Unit,
    onOpenTripPlanner: () -> Unit
) {
    val s = LocalAppStrings.current
    val items = listOf(
        ServiceHubItem(
            type = ServiceType.CAB,
            title = tr("Inter-Temple Cabs"),
            subtitle = "Rapido-style instant pickup with live ride OTP & driver tracking",
            availability = "From ₹7/km",
            icon = PilgrimIcons.YatraRathTaxi,
            tint = CoralSaffron,
            tintBg = CoralTint
        ),
        ServiceHubItem(
            type = ServiceType.STAY,
            title = tr("Stays & Dharamshalas"),
            subtitle = "Book any-city hotel rooms or verified temple stays with PIN pass",
            availability = "${uiState.stays.size} catalog + custom",
            icon = PilgrimIcons.DharamshalaStay,
            tint = SacredForestJade,
            tintBg = JadeTint
        ),
        ServiceHubItem(
            type = ServiceType.TRAIN,
            title = tr("Trains"),
            subtitle = "Search any From → To corridor · SL, 3A, 2A & Vande Bharat PNR",
            availability = "${uiState.trains.size} routes + custom",
            icon = PilgrimIcons.PilgrimTrain,
            tint = AzureTeal,
            tintBg = AzureTint
        ),
        ServiceHubItem(
            type = ServiceType.BUS,
            title = tr("Buses"),
            subtitle = "AC Seater, Sleeper & Multi-Axle coaches for any city route",
            availability = "${uiState.buses.size} coaches + custom",
            icon = PilgrimIcons.PilgrimBus,
            tint = RoyalViolet,
            tintBg = VioletTint
        ),
        ServiceHubItem(
            type = ServiceType.FLIGHT,
            title = tr("Flights"),
            subtitle = "Instant boarding pass & gate QR for any origin to destination",
            availability = "${uiState.flights.size} flights + custom",
            icon = PilgrimIcons.GarudaFlight,
            tint = BurnishedBrassGold,
            tintBg = BrassTint
        ),
        ServiceHubItem(
            type = ServiceType.DARSHAN,
            title = tr("Temple Darshan"),
            subtitle = "Special Entry & Senior Priority QR Passes synced with crowd gates",
            availability = "${uiState.temples.size} shrines live",
            icon = PilgrimIcons.MandirGopuram,
            tint = DeepTempleTerracotta,
            tintBg = TerracottaTint
        )
    )

    val cardBg = MaterialTheme.colorScheme.surface
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(42.dp)
                        ) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.BackArrow,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Text(
                            text = "Services",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "Book rides, stays, trains, buses, flights, or darshan passes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(items, key = { it.type.code }) { item ->
            Surface(
                onClick = { onSelectService(item.type) },
                shape = RoundedCornerShape(22.dp),
                color = cardBg,
                border = BorderStroke(1.dp, item.tint.copy(alpha = 0.22f)),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(item.tintBg.copy(alpha = 0.45f), cardBg)
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = item.tintBg,
                            border = BorderStroke(1.dp, item.tint.copy(alpha = 0.2f)),
                            modifier = Modifier.size(52.dp)
                        ) {
                            PilgrimIcon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = item.tint,
                                modifier = Modifier.padding(9.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = item.tintBg
                            ) {
                                Text(
                                    text = item.availability,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = item.tint,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = item.tintBg,
                            modifier = Modifier.size(36.dp)
                        ) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.ArrowForward,
                                contentDescription = null,
                                tint = item.tint,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                onClick = onOpenTripPlanner,
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(48.dp)
                    ) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.YatraScrollMap,
                            contentDescription = "Trip Planner",
                            tint = Color.White,
                            modifier = Modifier.padding(7.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Multi-Stop Trip Planner",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Build, drag-reorder & customize your complete itinerary",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    PilgrimIcon(
                        imageVector = PilgrimIcons.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
