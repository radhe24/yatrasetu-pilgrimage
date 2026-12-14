package com.yatrasetu.app.ui.trips

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.components.DeterministicQrMatrix
import com.yatrasetu.app.ui.components.UpiRedirectSection
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.WarmLimestone
import com.yatrasetu.app.ui.theme.WarmSlate

@Composable
fun DigitalPassDialog(
    booking: BookingRecord,
    onDismiss: () -> Unit,
    onCancelBooking: ((String) -> Unit)? = null
) {
    val isCancelled = booking.status.equals("CANCELLED", ignoreCase = true)
    val service = ServiceType.fromCode(booking.serviceType)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = PureAlabaster,
            border = BorderStroke(1.dp, HairlineWarmStone),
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isCancelled) CrimsonTint else JadeTint
                ) {
                    Text(
                        text = "${service.label.uppercase()} · ${booking.status}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCancelled) VermilionCrimson else SacredForestJade,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = booking.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = CharcoalInk,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = booking.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmSlate,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = WarmLimestone,
                    border = BorderStroke(1.dp, HairlineWarmStone),
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    DeterministicQrMatrix(
                        payload = booking.qrPayload,
                        modifier = Modifier
                            .padding(14.dp)
                            .size(156.dp)
                    )
                }

                Text(
                    text = "Pass ID: ${booking.bookingId}",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepTempleTerracotta
                )

                HorizontalDivider(color = HairlineWarmStone)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PassDetailLine("Pilgrim", booking.userName)
                    PassDetailLine("Date & Slot", "${booking.travelDate} · ${booking.slotTime}")
                    PassDetailLine(
                        "Group",
                        "${booking.devoteeCount} pilgrim(s)" +
                            if (booking.hasSeniors) " (Senior Fast-Track)" else ""
                    )
                    PassDetailLine(
                        "Amount",
                        if (booking.amountInr == 0) "Free" else "₹${booking.amountInr}"
                    )
                }

                // Direct UPI app redirects (PhonePe, GPay, Paytm, BHIM, All UPI Apps - no VPA)
                if (!isCancelled && booking.amountInr > 0) {
                    UpiRedirectSection(amountInr = booking.amountInr)
                }

                Text(
                    text = "Available offline via Firestore persistent cache for gate verification.",
                    style = MaterialTheme.typography.labelMedium,
                    color = SacredForestJade,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isCancelled && onCancelBooking != null) {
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
                            Text("Cancel Pass")
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta),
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
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = WarmSlate)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = CharcoalInk,
            fontWeight = FontWeight.SemiBold
        )
    }
}
