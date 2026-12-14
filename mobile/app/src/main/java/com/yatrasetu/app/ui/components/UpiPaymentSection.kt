package com.yatrasetu.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.ui.theme.AmberTint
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

data class UpiAppOption(
    val id: String,
    val displayName: String,
    val shortBadge: String,
    val subtitle: String,
    val packageName: String,
    val fallbackScheme: String,
    val accentColor: Color,
    val badgeBg: Color
)

private val FeaturedUpiApps = listOf(
    UpiAppOption(
        id = "phonepe",
        displayName = "PhonePe",
        shortBadge = "Pe",
        subtitle = "Open PhonePe",
        packageName = "com.phonepe.app",
        fallbackScheme = "phonepe://",
        accentColor = Color(0xFF5F259F),
        badgeBg = Color(0xFFF3E8FF)
    ),
    UpiAppOption(
        id = "gpay",
        displayName = "Google Pay",
        shortBadge = "GPay",
        subtitle = "Open GPay",
        packageName = "com.google.android.apps.nbu.paisa.user",
        fallbackScheme = "tez://upi/",
        accentColor = Color(0xFF1A73E8),
        badgeBg = Color(0xFFE8F0FE)
    ),
    UpiAppOption(
        id = "paytm",
        displayName = "Paytm",
        shortBadge = "Py",
        subtitle = "Open Paytm",
        packageName = "net.one97.paytm",
        fallbackScheme = "paytmmp://",
        accentColor = Color(0xFF0077B6),
        badgeBg = Color(0xFFE0F4FF)
    ),
    UpiAppOption(
        id = "bhim",
        displayName = "BHIM UPI",
        shortBadge = "BH",
        subtitle = "Open BHIM",
        packageName = "in.org.npci.upiapp",
        fallbackScheme = "upi://",
        accentColor = Color(0xFFE65100),
        badgeBg = Color(0xFFFFF3E0)
    )
)

data class DiscoveredUpiApp(
    val label: String,
    val packageName: String
)

private sealed interface UpiRedirectStatus {
    data class Redirected(val message: String) : UpiRedirectStatus
    data class NotInstalled(val appName: String, val packageName: String) : UpiRedirectStatus
    data class NoAppsAvailable(val message: String) : UpiRedirectStatus
}

@Composable
fun UpiRedirectSection(
    amountInr: Int,
    modifier: Modifier = Modifier
) {
    if (amountInr <= 0) return

    val context = LocalContext.current
    var status by remember { mutableStateOf<UpiRedirectStatus?>(null) }

    val installedPackages = remember(context) {
        discoverInstalledUpiApps(context).map { it.packageName }.toSet()
    }
    val extraInstalledApps = remember(context) {
        val featuredPkgs = FeaturedUpiApps.map { it.packageName }.toSet()
        discoverInstalledUpiApps(context).filterNot { it.packageName in featuredPkgs }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = WarmSandstoneIvory,
        border = BorderStroke(1.dp, HairlineWarmStone),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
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
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = TerracottaTint,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = DeepTempleTerracotta,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Pay via UPI App",
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalInk
                        )
                        Text(
                            text = "Direct redirect · No VPA required",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmSlate
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = TerracottaTint,
                    border = BorderStroke(1.dp, DeepTempleTerracotta.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "₹$amountInr",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = DeepTempleTerracotta,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // 2x2 Grid: PhonePe, Google Pay, Paytm, BHIM
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FeaturedUpiApps.chunked(2).forEach { rowApps ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowApps.forEach { app ->
                            val isInstalled = app.packageName in installedPackages ||
                                isPackageLaunchable(context, app.packageName)
                            UpiAppTile(
                                app = app,
                                isInstalled = isInstalled,
                                onClick = {
                                    status = redirectToSpecificUpiApp(context, app)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Any additional UPI apps detected on the device
            if (extraInstalledApps.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Other Installed UPI Apps",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmSlate
                    )
                    extraInstalledApps.chunked(2).forEach { rowExtras ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowExtras.forEach { extra ->
                                Surface(
                                    onClick = {
                                        status = redirectToPackage(context, extra.packageName, extra.label)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = PureAlabaster,
                                    border = BorderStroke(1.dp, HairlineWarmStone),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = extra.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CharcoalInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "Open ${extra.label}",
                                            tint = DeepTempleTerracotta,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            if (rowExtras.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // All UPI Apps Chooser CTA
            OutlinedButton(
                onClick = {
                    status = openAllUpiAppsChooser(context)
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DeepTempleTerracotta),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureAlabaster,
                    contentColor = DeepTempleTerracotta
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "All UPI Apps",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Feedback Banner
            when (val currentStatus = status) {
                is UpiRedirectStatus.Redirected -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = JadeTint,
                        border = BorderStroke(1.dp, SacredForestJade.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SacredForestJade,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = currentStatus.message,
                                style = MaterialTheme.typography.labelMedium,
                                color = SacredForestJade
                            )
                        }
                    }
                }

                is UpiRedirectStatus.NotInstalled -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberTint,
                        border = BorderStroke(1.dp, MarigoldAmber.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MarigoldAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${currentStatus.appName} is not installed on this device.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CharcoalInk
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { openPlayStoreForPackage(context, currentStatus.packageName) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                ) {
                                    Text("Play Store", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { status = openAllUpiAppsChooser(context) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                ) {
                                    Text("Other UPI Apps", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                is UpiRedirectStatus.NoAppsAvailable -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberTint,
                        border = BorderStroke(1.dp, MarigoldAmber.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MarigoldAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = currentStatus.message,
                                style = MaterialTheme.typography.labelMedium,
                                color = CharcoalInk
                            )
                        }
                    }
                }

                null -> Unit
            }
        }
    }
}

@Composable
private fun UpiAppTile(
    app: UpiAppOption,
    isInstalled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = PureAlabaster,
        border = BorderStroke(1.dp, HairlineWarmStone),
        shadowElevation = 1.dp,
        modifier = modifier.heightIn(min = 58.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(app.badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.shortBadge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = app.accentColor
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = CharcoalInk,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isInstalled) "Installed · Tap" else app.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isInstalled) SacredForestJade else WarmSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun isPackageLaunchable(context: Context, packageName: String): Boolean {
    return try {
        context.packageManager.getLaunchIntentForPackage(packageName) != null
    } catch (_: Exception) {
        false
    }
}

private fun discoverInstalledUpiApps(context: Context): List<DiscoveredUpiApp> {
    val pm = context.packageManager
    val upiQueryIntent = Intent(Intent.ACTION_VIEW, Uri.parse("upi://pay"))
    val resolved = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                upiQueryIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(upiQueryIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
    } catch (_: Exception) {
        emptyList()
    }

    return resolved.mapNotNull { info ->
        val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
        val label = info.loadLabel(pm).toString().takeIf { it.isNotBlank() } ?: pkg
        DiscoveredUpiApp(label = label, packageName = pkg)
    }.distinctBy { it.packageName }
}

private fun redirectToSpecificUpiApp(context: Context, app: UpiAppOption): UpiRedirectStatus {
    return redirectToPackage(
        context = context,
        packageName = app.packageName,
        appName = app.displayName,
        fallbackScheme = app.fallbackScheme
    )
}

private fun redirectToPackage(
    context: Context,
    packageName: String,
    appName: String,
    fallbackScheme: String? = null
): UpiRedirectStatus {
    val pm = context.packageManager
    val launchIntent = pm.getLaunchIntentForPackage(packageName)
    if (launchIntent != null) {
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(launchIntent)
            UpiRedirectStatus.Redirected("Redirecting to $appName...")
        } catch (_: ActivityNotFoundException) {
            UpiRedirectStatus.NotInstalled(appName, packageName)
        }
    }

    if (!fallbackScheme.isNullOrBlank()) {
        val schemeIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackScheme)).apply {
            setPackage(packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (schemeIntent.resolveActivity(pm) != null) {
            return try {
                context.startActivity(schemeIntent)
                UpiRedirectStatus.Redirected("Redirecting to $appName...")
            } catch (_: ActivityNotFoundException) {
                UpiRedirectStatus.NotInstalled(appName, packageName)
            }
        }
    }

    return UpiRedirectStatus.NotInstalled(appName, packageName)
}

private fun openAllUpiAppsChooser(context: Context): UpiRedirectStatus {
    val pm = context.packageManager
    // Pure upi://pay redirect without any VPA (no pa= parameter)
    val upiIntent = Intent(Intent.ACTION_VIEW, Uri.parse("upi://pay")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    val handlers = discoverInstalledUpiApps(context)
    if (handlers.isEmpty() && upiIntent.resolveActivity(pm) == null) {
        return UpiRedirectStatus.NoAppsAvailable(
            "No UPI app is installed on this device. Install PhonePe, Google Pay, Paytm, or BHIM to continue."
        )
    }

    return try {
        val chooser = Intent.createChooser(upiIntent, "Choose UPI App").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        UpiRedirectStatus.Redirected("Opened UPI app selector.")
    } catch (_: ActivityNotFoundException) {
        UpiRedirectStatus.NoAppsAvailable(
            "No UPI app is installed on this device."
        )
    }
}

private fun openPlayStoreForPackage(context: Context, packageName: String) {
    val marketIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://details?id=$packageName")
    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

    val webIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

    try {
        context.startActivity(marketIntent)
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(webIntent)
        } catch (_: ActivityNotFoundException) {
            // No browser or Play Store available
        }
    }
}
