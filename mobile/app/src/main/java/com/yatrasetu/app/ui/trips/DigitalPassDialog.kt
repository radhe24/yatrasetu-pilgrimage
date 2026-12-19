package com.yatrasetu.app.ui.trips

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.domain.model.TravelerInfo
import com.yatrasetu.app.ui.components.DeterministicQrMatrix
import com.yatrasetu.app.ui.i18n.tr
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.VermilionCrimson

@Composable
fun DigitalPassDialog(
    booking: BookingRecord,
    onDismiss: () -> Unit,
    onAdvanceStage: ((BookingRecord) -> Unit)? = null,
    onCancelBooking: ((String) -> Unit)? = null,
    onPayPending: ((BookingRecord) -> Unit)? = null
) {
    val context = LocalContext.current
    val isCancelled = booking.isCanceled
    val isCompleted = booking.isCompleted
    val isPendingPay = booking.isPaymentPending
    val service = ServiceType.fromCode(booking.serviceType)
    val gson = remember { Gson() }

    val travelers = remember(booking.travelersJson) {
        if (booking.travelersJson.isBlank()) emptyList()
        else runCatching<List<TravelerInfo>> {
            val type = object : TypeToken<List<TravelerInfo>>() {}.type
            gson.fromJson(booking.travelersJson, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    val serviceMeta = remember(booking.serviceMetadataJson) {
        if (booking.serviceMetadataJson.isBlank()) emptyMap()
        else runCatching<Map<String, String>> {
            val type = object : TypeToken<Map<String, String>>() {}.type
            gson.fromJson(booking.serviceMetadataJson, type) ?: emptyMap()
        }.getOrDefault(emptyMap())
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = when {
                            isCancelled -> CrimsonTint
                            isPendingPay -> AmberTint
                            else -> JadeTint
                        }
                    ) {
                        Text(
                            text = "${service.label.uppercase()} · ${booking.stageDisplayLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isCancelled -> VermilionCrimson
                                isPendingPay -> MarigoldAmber
                                else -> SacredForestJade
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (isPendingPay) "PENDING" else booking.effectiveOtpCode,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (!isCancelled) {
                    LinearProgressIndicator(
                        progress = { booking.stageProgress },
                        color = when {
                            isPendingPay -> MarigoldAmber
                            isCompleted -> SacredForestJade
                            else -> MaterialTheme.colorScheme.primary
                        },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                Text(
                    text = booking.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = booking.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Strictly gate QR rendering behind confirmed payment / free pass!
                if (booking.isQrUnlocked) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        DeterministicQrMatrix(
                            payload = booking.qrPayload,
                            modifier = Modifier
                                .padding(14.dp)
                                .size(152.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = AmberTint,
                        border = BorderStroke(1.dp, MarigoldAmber.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.SacredLock,
                                contentDescription = "QR Locked",
                                tint = MarigoldAmber,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = "QR Boarding Pass Locked",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Complete ₹${booking.amountInr} payment via UPI (+91 9381254685) in checkout to verify this booking and unlock your scannable QR.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (onPayPending != null) {
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onPayPending(booking)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = PureWhite
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Pay ₹${booking.amountInr} Now (5:00 Timer)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Booking ID: ${booking.bookingId}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PassDetailLine("Primary Traveler", booking.userName)
                    PassDetailLine("Date & Slot", "${booking.travelDate} · ${booking.slotTime}")
                    if (booking.assignedPartner.isNotBlank()) {
                        PassDetailLine("Assigned", booking.assignedPartner)
                    }
                    if (booking.etaLabel.isNotBlank()) {
                        PassDetailLine("Live Status", booking.etaLabel)
                    }
                    PassDetailLine(
                        "Group",
                        "${booking.devoteeCount} traveler(s)" +
                            if (booking.hasSeniors) " (Senior Priority)" else ""
                    )
                    PassDetailLine(
                        "Payment",
                        when {
                            isPendingPay -> "Pending · ₹${booking.amountInr}"
                            booking.amountInr == 0 -> "Free Entry"
                            booking.paidToNumber.isNotBlank() ->
                                "PAID ₹${booking.amountInr} · ${booking.upiAppUsed} → ${booking.paidToNumber}"
                            else -> "PAID · ₹${booking.amountInr}"
                        }
                    )
                    if (booking.paymentId.isNotBlank()) {
                        PassDetailLine("Payment Ref", booking.paymentId)
                    }
                    if (isCancelled) {
                        PassDetailLine(
                            "Refund Status",
                            if (booking.refundAmountInr > 0) {
                                "₹${booking.refundAmountInr} (${booking.refundPercent}%) · ${booking.refundStatus}"
                            } else {
                                "₹0 · ${booking.refundStatus.ifBlank { "CANCELLED" }}"
                            }
                        )
                        if (booking.cancellationFeeInr > 0) {
                            PassDetailLine("Cancellation Fee", "₹${booking.cancellationFeeInr}")
                        }
                        if (booking.cancellationPolicyTier.isNotBlank()) {
                            PassDetailLine("Policy Applied", booking.cancellationPolicyTier)
                        }
                    }
                }

                // Service-Specific Preference Metadata (Quota, Berth, Baggage, Meal, Room)
                if (serviceMeta.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = tr("Service Details"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        serviceMeta.forEach { (k, v) ->
                            if (v.isNotBlank()) PassDetailLine(k, v)
                        }
                    }
                }

                // Traveler Manifest
                if (travelers.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${tr("Passenger / Guest Manifest")} (${travelers.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        travelers.forEachIndexed { idx, t ->
                            val idNote = if (t.idNumber.isNotBlank()) " · ${t.idType} ${t.idNumber}" else ""
                            PassDetailLine(
                                "${idx + 1}. ${t.fullName} (${t.age}, ${t.gender.first()})",
                                "${t.seatOrBerthPref}$idNote"
                            )
                        }
                    }
                }

                if (!isCancelled && !isPendingPay) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val nextLabel = booking.nextStageActionLabel
                        if (!isCompleted && nextLabel != null && onAdvanceStage != null) {
                            Button(
                                onClick = { onAdvanceStage(booking) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SacredForestJade,
                                    contentColor = PureWhite
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                            ) {
                                Text(tr(nextLabel), fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val text = buildString {
                                    appendLine("Pilgrim Verified Ticket (${service.label})")
                                    appendLine("Title: ${booking.title}")
                                    appendLine("ID: ${booking.bookingId} · ${booking.effectiveOtpCode}")
                                    appendLine("Status: ${booking.stageDisplayLabel}")
                                    appendLine("When: ${booking.travelDate} · ${booking.slotTime}")
                                    if (booking.assignedPartner.isNotBlank()) {
                                        appendLine("Assigned: ${booking.assignedPartner}")
                                    }
                                    appendLine("Amount: ${if (booking.amountInr == 0) "Free" else "₹${booking.amountInr} PAID"}")
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(intent, "Share Ticket").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                        ) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.SharePath,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Ticket")
                        }
                    }
                }

                Text(
                    text = "Synced live with Cloud Firestore & cached offline for verification.",
                    style = MaterialTheme.typography.labelMedium,
                    color = SacredForestJade,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isCancelled && !isCompleted && onCancelBooking != null) {
                        OutlinedButton(
                            onClick = {
                                onCancelBooking(booking.bookingId)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = VermilionCrimson),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Cancel Ticket")
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
private fun PassDetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
