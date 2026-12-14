package com.yatrasetu.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.WarmLimestone
import com.yatrasetu.app.ui.theme.WarmSlate

@Composable
fun BudgetBar(
    estimatedInr: Int,
    maxBudgetInr: Int,
    savingsInr: Int,
    modifier: Modifier = Modifier,
    isCustomized: Boolean = false
) {
    val safeMax = maxBudgetInr.coerceAtLeast(1)
    val ratio = (estimatedInr.toFloat() / safeMax.toFloat()).coerceIn(0f, 1.2f)
    val isUnderBudget = estimatedInr <= maxBudgetInr

    val (barColor, badgeBg, badgeFg, statusText) = when {
        ratio <= 0.85f -> Quad(SacredForestJade, JadeTint, SacredForestJade, "Saved ₹$savingsInr under budget")
        isUnderBudget -> Quad(MarigoldAmber, AmberTint, MarigoldAmber, "Within cap (₹$savingsInr left)")
        else -> Quad(VermilionCrimson, CrimsonTint, VermilionCrimson, "₹${estimatedInr - maxBudgetInr} above cap")
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, if (isCustomized) barColor.copy(alpha = 0.35f) else HairlineWarmStone),
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isCustomized) "CUSTOMIZED LIVE TOTAL" else "ESTIMATED TOTAL",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSlate
                    )
                    Text(
                        text = "₹$estimatedInr / ₹$maxBudgetInr",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CharcoalInk,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeFg,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { ratio.coerceIn(0f, 1f) },
                color = barColor,
                trackColor = WarmLimestone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
