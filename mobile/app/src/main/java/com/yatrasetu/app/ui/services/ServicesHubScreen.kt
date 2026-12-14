package com.yatrasetu.app.ui.services

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.TempleHindu
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.WarmSlate

private data class ServiceHubItem(
    val type: ServiceType,
    val subtitle: String,
    val availability: String,
    val icon: ImageVector,
    val tint: Color,
    val tintBg: Color
)

@Composable
fun ServicesHubScreen(
    uiState: ServicesUiState,
    onSelectService: (ServiceType) -> Unit
) {
    val items = listOf(
        ServiceHubItem(
            type = ServiceType.DARSHAN,
            subtitle = "Special Entry & Senior Priority QR Passes",
            availability = "${uiState.temples.size} shrines live",
            icon = Icons.Rounded.TempleHindu,
            tint = DeepTempleTerracotta,
            tintBg = TerracottaTint
        ),
        ServiceHubItem(
            type = ServiceType.TRAIN,
            subtitle = "Express & Vande Bharat · SL, 3A & 2A",
            availability = "${uiState.trains.size} routes",
            icon = Icons.Rounded.Train,
            tint = SacredForestJade,
            tintBg = JadeTint
        ),
        ServiceHubItem(
            type = ServiceType.STAY,
            subtitle = "Trust Dharamshalas & Quiet Pilgrim Hotels",
            availability = "${uiState.stays.size} verified stays",
            icon = Icons.Rounded.Bed,
            tint = BurnishedBrassGold,
            tintBg = BrassTint
        ),
        ServiceHubItem(
            type = ServiceType.CAB,
            subtitle = "Inter-Temple Hatchback, Sedan & Innova",
            availability = "From ₹${uiState.cabPricing.hatchbackPerKm}/km",
            icon = Icons.Rounded.LocalTaxi,
            tint = MarigoldAmber,
            tintBg = AmberTint
        ),
        ServiceHubItem(
            type = ServiceType.BUS,
            subtitle = "APSRTC Garuda, TSRTC & UPSRTC Coaches",
            availability = "${uiState.buses.size} departures",
            icon = Icons.Rounded.DirectionsBus,
            tint = DeepTempleTerracotta,
            tintBg = TerracottaTint
        ),
        ServiceHubItem(
            type = ServiceType.FLIGHT,
            subtitle = "Direct Pilgrim Air Connectors (TIR, VNS, AYJ)",
            availability = "${uiState.flights.size} flights",
            icon = Icons.Rounded.Flight,
            tint = SacredForestJade,
            tintBg = JadeTint
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmSandstoneIvory)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Pilgrimage Services",
                    style = MaterialTheme.typography.displayMedium,
                    color = CharcoalInk
                )
                Text(
                    text = "Book any individual pass or travel leg directly, with instant Firestore QR confirmation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmSlate
                )
            }
        }

        items(items, key = { it.type.code }) { item ->
            Surface(
                onClick = { onSelectService(item.type) },
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = item.tintBg,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.type.label,
                            tint = item.tint,
                            modifier = Modifier.padding(13.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = item.type.label,
                            style = MaterialTheme.typography.titleLarge,
                            color = CharcoalInk
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmSlate
                        )
                        Text(
                            text = item.availability,
                            style = MaterialTheme.typography.labelMedium,
                            color = item.tint,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = WarmSlate,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
