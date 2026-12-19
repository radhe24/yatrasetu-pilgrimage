package com.yatrasetu.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.ui.i18n.LocalAppStrings
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.LocalIsDarkTheme
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.VermilionCrimson

@Composable
fun LiveCrowdPulseBadge(
    liveCrowd: LiveCrowd?,
    modifier: Modifier = Modifier,
    compactLabel: Boolean = true
) {
    val isDark = LocalIsDarkTheme.current
    val s = LocalAppStrings.current
    val status = (liveCrowd?.status ?: "LOW").uppercase()
    val (bgColor, fgColor) = when (status) {
        "HEAVY" -> (if (isDark) CrimsonTint.copy(alpha = 0.18f) else CrimsonTint) to VermilionCrimson
        "MODERATE" -> (if (isDark) AmberTint.copy(alpha = 0.18f) else AmberTint) to MarigoldAmber
        else -> (if (isDark) JadeTint.copy(alpha = 0.18f) else JadeTint) to SacredForestJade
    }

    val statusText = when (status) {
        "HEAVY" -> s.crowdHigh
        "MODERATE" -> s.crowdMedium
        else -> s.crowdLow
    }
    val waitMins = liveCrowd?.waitMins ?: 15
    val text = if (compactLabel) {
        statusText
    } else {
        "$statusText · ${String.format(s.waitMinsFmt, waitMins)}"
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PilgrimIcon(
                imageVector = PilgrimIcons.CrowdDevotees,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = fgColor,
                maxLines = 1
            )
        }
    }
}
