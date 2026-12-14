package com.yatrasetu.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.TempleHindu
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.BookingRecord
import com.yatrasetu.app.domain.model.ServiceType
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.WarmSlate

@Composable
fun DigitalTicketPassCard(
    booking: BookingRecord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val service = ServiceType.fromCode(booking.serviceType)
    val icon = when (service) {
        ServiceType.DARSHAN -> Icons.Rounded.TempleHindu
        ServiceType.TRAIN -> Icons.Rounded.Train
        ServiceType.STAY -> Icons.Rounded.Bed
        ServiceType.CAB -> Icons.Rounded.LocalTaxi
        ServiceType.BUS -> Icons.Rounded.DirectionsBus
        ServiceType.FLIGHT -> Icons.Rounded.Flight
    }
    val isCancelled = booking.status.equals("CANCELLED", ignoreCase = true)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = PureAlabaster,
        border = BorderStroke(1.dp, HairlineWarmStone),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = TerracottaTint,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = service.label,
                        tint = DeepTempleTerracotta,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = service.label.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSlate
                    )
                    Text(
                        text = booking.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CharcoalInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = booking.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isCancelled) CrimsonTint else JadeTint
                ) {
                    Text(
                        text = booking.status,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCancelled) VermilionCrimson else SacredForestJade,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Perforation notch divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                    val cy = size.height / 2f
                    val notchRadius = 9.dp.toPx()

                    drawLine(
                        color = HairlineWarmStone,
                        start = Offset(notchRadius, cy),
                        end = Offset(size.width - notchRadius, cy),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )

                    drawCircle(
                        color = WarmSandstoneIvory,
                        radius = notchRadius,
                        center = Offset(0f, cy)
                    )
                    drawCircle(
                        color = WarmSandstoneIvory,
                        radius = notchRadius,
                        center = Offset(size.width, cy)
                    )
                }
            }

            // Bottom stub
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${booking.travelDate} · ${booking.slotTime}",
                        style = MaterialTheme.typography.labelLarge,
                        color = CharcoalInk
                    )
                    Text(
                        text = "Pass ${booking.bookingId} · ${booking.devoteeCount} pilgrim(s)" +
                            if (booking.hasSeniors) " · Senior Priority" else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSlate
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (booking.amountInr == 0) "FREE" else "₹${booking.amountInr}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepTempleTerracotta
                    )
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "View QR Pass",
                        tint = CharcoalInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DeterministicQrMatrix(
    payload: String,
    modifier: Modifier = Modifier,
    darkColor: Color = CharcoalInk,
    lightColor: Color = PureAlabaster
) {
    val matrix = remember(payload) { buildDeterministicQrMatrix(payload, size = 21) }

    Canvas(modifier = modifier) {
        drawRect(color = lightColor, size = size)
        val n = matrix.size
        val cellW = size.width / n
        val cellH = size.height / n

        for (r in 0 until n) {
            for (c in 0 until n) {
                if (matrix[r][c]) {
                    drawRect(
                        color = darkColor,
                        topLeft = Offset(c * cellW, r * cellH),
                        size = Size(cellW + 0.5f, cellH + 0.5f)
                    )
                }
            }
        }
    }
}

private fun buildDeterministicQrMatrix(payload: String, size: Int = 21): Array<BooleanArray> {
    val grid = Array(size) { BooleanArray(size) }

    fun drawFinder(top: Int, left: Int) {
        for (r in 0 until 7) {
            for (c in 0 until 7) {
                val border = r == 0 || r == 6 || c == 0 || c == 6
                val center = r in 2..4 && c in 2..4
                grid[top + r][left + c] = border || center
            }
        }
    }

    drawFinder(0, 0)
    drawFinder(0, size - 7)
    drawFinder(size - 7, 0)

    // Timing patterns
    for (i in 8 until size - 8) {
        val dark = i % 2 == 0
        grid[6][i] = dark
        grid[i][6] = dark
    }

    // Deterministic pseudo-random bit stream from payload characters
    var seed = 2166136261L
    for (ch in payload) {
        seed = (seed xor ch.code.toLong()) * 16777619L
    }

    for (r in 0 until size) {
        for (c in 0 until size) {
            val inTopLeft = r < 8 && c < 8
            val inTopRight = r < 8 && c >= size - 8
            val inBottomLeft = r >= size - 8 && c < 8
            val inTiming = r == 6 || c == 6
            if (!inTopLeft && !inTopRight && !inBottomLeft && !inTiming) {
                seed = seed * 6364136223846793005L + 1442695040888963407L
                grid[r][c] = ((seed ushr 32) and 1L) == 1L
            }
        }
    }
    return grid
}
