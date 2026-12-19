package com.yatrasetu.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.i18n.tr
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.i18n.tr
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.AzureTeal
import com.yatrasetu.app.ui.theme.AzureTint
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CoralSaffron
import com.yatrasetu.app.ui.theme.CoralTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.LocalIsDarkTheme
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.RoyalViolet
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VioletTint

/**
 * Rapido-style live active ticket & ride tracker card.
 * Displays live stage progression, OTP/PNR/PIN token, assigned driver/gate/partner,
 * and instant interactive actions to advance stage or open QR Pass + UPI.
 */
@Composable
fun RapidoActiveTicketCard(
    booking: BookingRecord,
    onAdvanceStage: (BookingRecord) -> Unit,
    onOpenPass: (BookingRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val service = ServiceType.fromCode(booking.serviceType)
    val (serviceIcon, accentColor, softTint) = when (service) {
        ServiceType.CAB -> Triple(PilgrimIcons.YatraRathTaxi, CoralSaffron, CoralTint)
        ServiceType.TRAIN -> Triple(PilgrimIcons.PilgrimTrain, AzureTeal, AzureTint)
        ServiceType.BUS -> Triple(PilgrimIcons.PilgrimBus, RoyalViolet, VioletTint)
        ServiceType.FLIGHT -> Triple(PilgrimIcons.GarudaFlight, BurnishedBrassGold, BrassTint)
        ServiceType.STAY -> Triple(PilgrimIcons.DharamshalaStay, SacredForestJade, JadeTint)
        ServiceType.DARSHAN -> Triple(PilgrimIcons.MandirGopuram, DeepTempleTerracotta, TerracottaTint)
    }

    val pulse = rememberInfiniteTransition(label = "live_ticket_pulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "dot_alpha"
    )

    val stageFg = if (booking.effectiveStage == "DRIVER_ARRIVED" || booking.effectiveStage == "BOARDING_OPEN") {
        SacredForestJade
    } else {
        accentColor
    }

    Surface(
        onClick = { onOpenPass(booking) },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.42f)),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            softTint.copy(alpha = if (isDark) 0.14f else 0.42f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top Row: Pulsing Live Status Badge + OTP/PNR Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = stageFg.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, stageFg.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .alpha(dotAlpha)
                                    .clip(CircleShape)
                                    .background(stageFg)
                            )
                            Text(
                                text = tr(booking.stageDisplayLabel),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = stageFg,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = booking.effectiveOtpCode,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Middle Row: Service Icon + Route/Title + Partner & ETA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = softTint,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PilgrimIcon(
                                imageVector = serviceIcon,
                                contentDescription = service.label,
                                tint = accentColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = booking.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val partnerOrSub = booking.assignedPartner.ifBlank { booking.subtitle }
                        if (partnerOrSub.isNotBlank()) {
                            Text(
                                text = partnerOrSub,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${booking.travelDate} · ${booking.etaLabel.ifBlank { booking.slotTime }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = stageFg,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Live Progress Bar
                LinearProgressIndicator(
                    progress = { booking.stageProgress },
                    color = stageFg,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )

                // Bottom Action Row: Next Live Step + QR Pass & Pay
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val nextLabel = booking.nextStageActionLabel
                    if (nextLabel != null) {
                        OutlinedButton(
                            onClick = { onAdvanceStage(booking) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, stageFg.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp)
                        ) {
                            Text(
                                text = tr(nextLabel),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = stageFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Button(
                        onClick = { onOpenPass(booking) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                    ) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.QrMatrix,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (booking.amountInr > 0) " ${tr("Pass")} · ₹${booking.amountInr}" else " ${tr("View Pass")}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
