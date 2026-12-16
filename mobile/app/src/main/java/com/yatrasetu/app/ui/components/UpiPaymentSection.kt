package com.yatrasetu.app.ui.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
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
import androidx.compose.material3.ButtonDefaults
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
import com.yatrasetu.app.data.repository.BookingRepository
import com.yatrasetu.app.ui.icons.PilgrimAssetImage
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.SacredForestJade

data class UpiAppOption(
    val id: String,
    val displayName: String,
    val shortBadge: String,
    val assetFileName: String,
    val subtitle: String,
    val packageName: String,
    val fallbackScheme: String,
    val suggestedVpaSuffix: String,
    val accentColor: Color,
    val badgeBg: Color
)

val FeaturedUpiApps: List<UpiAppOption> = listOf(
    UpiAppOption(
        id = "phonepe",
        displayName = "PhonePe",
        shortBadge = "Pe",
        assetFileName = "phonepay.webp",
        subtitle = "Instant UPI · @ybl",
        packageName = "com.phonepe.app",
        fallbackScheme = "phonepe://",
        suggestedVpaSuffix = "@ybl",
        accentColor = Color(0xFF5F259F),
        badgeBg = Color(0xFFF3E8FF)
    ),
    UpiAppOption(
        id = "gpay",
        displayName = "Google Pay",
        shortBadge = "GPay",
        assetFileName = "gpay.webp",
        subtitle = "UPI Intent · GPay",
        packageName = "com.google.android.apps.nbu.paisa.user",
        fallbackScheme = "tez://upi/",
        suggestedVpaSuffix = "@okaxis",
        accentColor = Color(0xFF1A73E8),
        badgeBg = Color(0xFFE8F0FE)
    ),
    UpiAppOption(
        id = "paytm",
        displayName = "Paytm",
        shortBadge = "Py",
        assetFileName = "paytm.webp",
        subtitle = "Paytm UPI · @ptsbi",
        packageName = "net.one97.paytm",
        fallbackScheme = "paytmmp://",
        suggestedVpaSuffix = "@paytm",
        accentColor = Color(0xFF0077B6),
        badgeBg = Color(0xFFE0F4FF)
    ),
    UpiAppOption(
        id = "bhim",
        displayName = "BHIM UPI",
        shortBadge = "BH",
        assetFileName = "bhim.webp",
        subtitle = "NPCI BHIM · @upi",
        packageName = "in.org.npci.upiapp",
        fallbackScheme = "upi://",
        suggestedVpaSuffix = "@upi",
        accentColor = Color(0xFFE65100),
        badgeBg = Color(0xFFFFF3E0)
    )
)

data class DiscoveredUpiApp(
    val label: String,
    val packageName: String
)

sealed interface UpiRedirectStatus {
    data class Redirected(val message: String, val appName: String) : UpiRedirectStatus
    data class NotInstalled(val appName: String, val packageName: String) : UpiRedirectStatus
    data class NoAppsAvailable(val message: String) : UpiRedirectStatus
}

@Composable
fun UpiRedirectSection(
    amountInr: Int,
    paymentId: String = "PILGRIM",
    payeeNumber: String = BookingRepository.MERCHANT_UPI_NUMBER,
    onUpiLaunched: ((String) -> Unit)? = null,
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
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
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
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(34.dp)
                    ) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.UpiWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Pay via UPI App",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Linked UPI Mobile: +91 $payeeNumber",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "₹$amountInr",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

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
                                    val result = redirectToSpecificUpiApp(
                                        context = context,
                                        app = app,
                                        amountInr = amountInr,
                                        paymentId = paymentId,
                                        payeeNumber = payeeNumber
                                    )
                                    status = result
                                    if (result is UpiRedirectStatus.Redirected) {
                                        onUpiLaunched?.invoke(app.displayName)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (extraInstalledApps.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Other Installed UPI Apps",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    extraInstalledApps.chunked(2).forEach { rowExtras ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowExtras.forEach { extra ->
                                Surface(
                                    onClick = {
                                        val result = redirectToPackageWithUpi(
                                            context = context,
                                            packageName = extra.packageName,
                                            appName = extra.label,
                                            amountInr = amountInr,
                                            paymentId = paymentId,
                                            payeeNumber = payeeNumber,
                                            upiId = "$payeeNumber@ybl"
                                        )
                                        status = result
                                        if (result is UpiRedirectStatus.Redirected) {
                                            onUpiLaunched?.invoke(extra.label)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        PilgrimIcon(
                                            imageVector = PilgrimIcons.OpenExternal,
                                            contentDescription = "Open ${extra.label}",
                                            tint = MaterialTheme.colorScheme.primary,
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

            OutlinedButton(
                onClick = {
                    val result = openAllUpiAppsChooser(
                        context = context,
                        amountInr = amountInr,
                        paymentId = paymentId,
                        payeeNumber = payeeNumber
                    )
                    status = result
                    if (result is UpiRedirectStatus.Redirected) {
                        onUpiLaunched?.invoke("UPI App")
                    }
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                PilgrimIcon(
                    imageVector = PilgrimIcons.AppsGrid,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pay via Any UPI App ($payeeNumber)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            UpiStatusBanner(context = context, status = status, onOpenChooser = {
                status = openAllUpiAppsChooser(context, amountInr, paymentId, payeeNumber)
            })
        }
    }
}

@Composable
fun UpiStatusBanner(
    context: Context,
    status: UpiRedirectStatus?,
    onOpenChooser: () -> Unit
) {
    when (status) {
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
                    PilgrimIcon(
                        imageVector = PilgrimIcons.CheckMark,
                        contentDescription = null,
                        tint = SacredForestJade,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = status.message,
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
                        PilgrimIcon(
                            imageVector = PilgrimIcons.InfoChakra,
                            contentDescription = null,
                            tint = MarigoldAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${status.appName} is not installed. Number 9381254685 copied to clipboard.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { openPlayStoreForPackage(context, status.packageName) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 40.dp)
                        ) {
                            Text("Play Store", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onOpenChooser,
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
                    PilgrimIcon(
                        imageVector = PilgrimIcons.InfoChakra,
                        contentDescription = null,
                        tint = MarigoldAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = status.message,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        null -> Unit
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
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = modifier.heightIn(min = 58.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PilgrimAssetImage(
                        fileName = app.assetFileName,
                        contentDescription = app.displayName,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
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
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isInstalled) "Installed · Tap" else app.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isInstalled) SacredForestJade else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun buildUpiPaymentUri(
    amountInr: Int,
    paymentId: String,
    upiId: String = BookingRepository.MERCHANT_UPI_ID,
    payeeName: String = "Pilgrim Travel",
    note: String = "Pilgrim Booking $paymentId"
): Uri = Uri.Builder()
    .scheme("upi")
    .authority("pay")
    .appendQueryParameter("pa", upiId)
    .appendQueryParameter("pn", payeeName)
    .appendQueryParameter("tr", paymentId)
    .appendQueryParameter("tn", note)
    .appendQueryParameter("am", "$amountInr.00")
    .appendQueryParameter("cu", "INR")
    .build()

fun copyNumberToClipboard(context: Context, number: String = BookingRepository.MERCHANT_UPI_NUMBER) {
    runCatching {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Pilgrim UPI Number", number))
    }
}

fun isPackageLaunchable(context: Context, packageName: String): Boolean {
    return try {
        context.packageManager.getLaunchIntentForPackage(packageName) != null
    } catch (_: Exception) {
        false
    }
}

fun discoverInstalledUpiApps(context: Context): List<DiscoveredUpiApp> {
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

fun redirectToSpecificUpiApp(
    context: Context,
    app: UpiAppOption,
    amountInr: Int,
    paymentId: String,
    payeeNumber: String = BookingRepository.MERCHANT_UPI_NUMBER,
    customUpiId: String? = null
): UpiRedirectStatus {
    val resolvedUpiId = customUpiId?.takeIf { it.contains("@") }
        ?: "$payeeNumber${app.suggestedVpaSuffix}"
    return redirectToPackageWithUpi(
        context = context,
        packageName = app.packageName,
        appName = app.displayName,
        amountInr = amountInr,
        paymentId = paymentId,
        payeeNumber = payeeNumber,
        upiId = resolvedUpiId,
        fallbackScheme = app.fallbackScheme
    )
}

fun redirectToPackageWithUpi(
    context: Context,
    packageName: String,
    appName: String,
    amountInr: Int,
    paymentId: String,
    payeeNumber: String = BookingRepository.MERCHANT_UPI_NUMBER,
    upiId: String = BookingRepository.MERCHANT_UPI_ID,
    fallbackScheme: String? = null
): UpiRedirectStatus {
    copyNumberToClipboard(context, payeeNumber)
    val pm = context.packageManager
    val payUri = buildUpiPaymentUri(
        amountInr = amountInr,
        paymentId = paymentId,
        upiId = upiId
    )

    // 1. Prefer targeted UPI ACTION_VIEW intent pre-filled with ₹amount & 9381254685
    val upiIntent = Intent(Intent.ACTION_VIEW, payUri).apply {
        setPackage(packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (upiIntent.resolveActivity(pm) != null) {
        val launched = runCatching { context.startActivity(upiIntent) }
        if (launched.isSuccess) {
            return UpiRedirectStatus.Redirected(
                message = "Opened $appName to pay ₹$amountInr to $payeeNumber ($upiId).",
                appName = appName
            )
        }
    }

    // 2. Fallback to app-specific scheme
    if (!fallbackScheme.isNullOrBlank()) {
        val schemeIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackScheme)).apply {
            setPackage(packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (schemeIntent.resolveActivity(pm) != null) {
            val launched = runCatching { context.startActivity(schemeIntent) }
            if (launched.isSuccess) {
                return UpiRedirectStatus.Redirected(
                    message = "Opened $appName ($payeeNumber copied to clipboard).",
                    appName = appName
                )
            }
        }
    }

    // 3. Fallback to package launcher
    val launchIntent = pm.getLaunchIntentForPackage(packageName)
    if (launchIntent != null) {
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(launchIntent)
            UpiRedirectStatus.Redirected(
                message = "Opened $appName · Mobile $payeeNumber copied to clipboard.",
                appName = appName
            )
        } catch (_: ActivityNotFoundException) {
            UpiRedirectStatus.NotInstalled(appName, packageName)
        }
    }

    return UpiRedirectStatus.NotInstalled(appName, packageName)
}

data class UpiParsedResult(
    val isSuccess: Boolean,
    val status: String,
    val txnRef: String,
    val message: String
)

fun parseUpiActivityResult(resultCode: Int, data: Intent?): UpiParsedResult {
    val responseStr = data?.getStringExtra("response")
    val explicitStatus = data?.getStringExtra("Status") ?: data?.getStringExtra("status")
    val explicitTxnRef = data?.getStringExtra("ApprovalRefNo")
        ?: data?.getStringExtra("txnRef")
        ?: data?.getStringExtra("txnId")
    return parseUpiPaymentResponse(
        resultCode = resultCode,
        responseString = responseStr,
        explicitStatus = explicitStatus,
        explicitTxnRef = explicitTxnRef
    )
}

fun parseUpiPaymentResponse(
    resultCode: Int,
    responseString: String?,
    explicitStatus: String? = null,
    explicitTxnRef: String? = null
): UpiParsedResult {
    val params = buildMap<String, String> {
        if (!responseString.isNullOrBlank()) {
            responseString.split("&").forEach { pair ->
                val idx = pair.indexOf('=')
                if (idx > 0) {
                    val key = pair.substring(0, idx).trim().lowercase()
                    val value = pair.substring(idx + 1).trim()
                    val decoded = runCatching { java.net.URLDecoder.decode(value, "UTF-8") }
                        .getOrDefault(value)
                    put(key, decoded)
                }
            }
        }
    }

    val rawStatus = (params["status"] ?: explicitStatus ?: "").trim().uppercase()
    val respCode = (params["responsecode"] ?: "").trim()
    val txnRef = (
        params["approvalrefno"]
            ?: params["txnref"]
            ?: params["txnid"]
            ?: explicitTxnRef
            ?: ""
        ).trim()

    if (resultCode == Activity.RESULT_OK &&
        (rawStatus == "SUCCESS" || rawStatus == "COMPLETED" || respCode == "00")
    ) {
        return UpiParsedResult(
            isSuccess = true,
            status = "SUCCESS",
            txnRef = txnRef,
            message = "UPI payment verified ($rawStatus)."
        )
    }

    if (rawStatus == "SUBMITTED" || rawStatus == "PENDING") {
        return UpiParsedResult(
            isSuccess = false,
            status = "PENDING",
            txnRef = txnRef,
            message = "Payment is pending bank confirmation. Tickets are NOT confirmed yet."
        )
    }

    if (rawStatus == "FAILURE" || rawStatus == "FAILED" || rawStatus == "DECLINED" ||
        resultCode == Activity.RESULT_CANCELED
    ) {
        return UpiParsedResult(
            isSuccess = false,
            status = "FAILED",
            txnRef = txnRef,
            message = "Payment was cancelled or declined in the UPI app. Tickets were NOT confirmed."
        )
    }

    return UpiParsedResult(
        isSuccess = false,
        status = rawStatus.ifBlank { "UNVERIFIED" },
        txnRef = txnRef,
        message = "Payment status could not be verified (${rawStatus.ifBlank { "NO_RESPONSE" }}). Tickets were NOT confirmed."
    )
}

/**
 * Builds an activity-result-compatible Intent (WITHOUT FLAG_ACTIVITY_NEW_TASK) that opens the
 * chosen UPI app's payment screen pre-filled with ₹amountInr and payeeNumber / upiId.
 */
fun buildDirectUpiPaymentActivityIntent(
    context: Context,
    app: UpiAppOption?,
    amountInr: Int,
    paymentId: String,
    payeeNumber: String = BookingRepository.MERCHANT_UPI_NUMBER,
    customUpiId: String = BookingRepository.MERCHANT_UPI_ID
): Pair<Intent?, UpiRedirectStatus> {
    copyNumberToClipboard(context, payeeNumber)
    val pm = context.packageManager
    val resolvedUpiId = customUpiId.takeIf { it.contains("@") }
        ?: "$payeeNumber${app?.suggestedVpaSuffix ?: "@ybl"}"

    val payUri = buildUpiPaymentUri(
        amountInr = amountInr,
        paymentId = paymentId,
        upiId = resolvedUpiId
    )

    if (app != null) {
        // 1. Standard upi://pay with explicit app package
        val directUpiIntent = Intent(Intent.ACTION_VIEW, payUri).apply {
            setPackage(app.packageName)
        }
        if (directUpiIntent.resolveActivity(pm) != null) {
            return directUpiIntent to UpiRedirectStatus.Redirected(
                message = "Opening ${app.displayName} to verify ₹$amountInr payment to $payeeNumber...",
                appName = app.displayName
            )
        }

        // 2. App-native payment scheme (tez://upi/pay, phonepe://pay, paytmmp://pay) preserving query params
        val nativeScheme = when (app.id) {
            "gpay" -> "tez"
            "phonepe" -> "phonepe"
            "paytm" -> "paytmmp"
            else -> null
        }
        if (nativeScheme != null) {
            val schemeUri = payUri.buildUpon().scheme(nativeScheme).apply {
                if (nativeScheme == "tez") {
                    authority("upi").path("/pay")
                } else {
                    authority("pay")
                }
            }.build()
            val schemeIntent = Intent(Intent.ACTION_VIEW, schemeUri).apply {
                setPackage(app.packageName)
            }
            if (schemeIntent.resolveActivity(pm) != null) {
                return schemeIntent to UpiRedirectStatus.Redirected(
                    message = "Opening ${app.displayName} to verify ₹$amountInr payment to $payeeNumber...",
                    appName = app.displayName
                )
            }
        }

        // 3. Installed UPI app did not match package filter; only report NotInstalled if genuinely not installed
        if (!isPackageLaunchable(context, app.packageName)) {
            return null to UpiRedirectStatus.NotInstalled(app.displayName, app.packageName)
        }
    }

    val genericIntent = Intent(Intent.ACTION_VIEW, payUri)
    val installed = discoverInstalledUpiApps(context)
    if (installed.isEmpty()) {
        return null to UpiRedirectStatus.NoAppsAvailable(
            "No UPI payment app detected on this device. Payment cannot be verified."
        )
    }

    val chooser = Intent.createChooser(genericIntent, "Pay ₹$amountInr to $payeeNumber via UPI")
    return chooser to UpiRedirectStatus.Redirected(
        message = "Choose your UPI app to pay ₹$amountInr to $payeeNumber...",
        appName = app?.displayName ?: "UPI App"
    )
}

fun openAllUpiAppsChooser(
    context: Context,
    amountInr: Int,
    paymentId: String,
    payeeNumber: String = BookingRepository.MERCHANT_UPI_NUMBER,
    upiId: String = BookingRepository.MERCHANT_UPI_ID
): UpiRedirectStatus {
    copyNumberToClipboard(context, payeeNumber)
    val payUri = buildUpiPaymentUri(
        amountInr = amountInr,
        paymentId = paymentId,
        upiId = upiId
    )
    val upiIntent = Intent(Intent.ACTION_VIEW, payUri)
    val apps = discoverInstalledUpiApps(context)
    if (apps.isEmpty()) {
        return UpiRedirectStatus.NoAppsAvailable(
            "No UPI apps detected on this device. Number $payeeNumber copied."
        )
    }
    return try {
        val chooser = Intent.createChooser(upiIntent, "Pay ₹$amountInr to $payeeNumber").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        UpiRedirectStatus.Redirected(
            message = "Select UPI app to pay ₹$amountInr to $payeeNumber.",
            appName = "UPI App"
        )
    } catch (_: Exception) {
        UpiRedirectStatus.NoAppsAvailable("Could not open UPI chooser on this device.")
    }
}

private fun openPlayStoreForPackage(context: Context, packageName: String) {
    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(marketIntent)
    } catch (_: Exception) {
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(webIntent) }
    }
}
