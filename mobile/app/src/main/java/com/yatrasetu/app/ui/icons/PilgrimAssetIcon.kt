package com.yatrasetu.app.ui.icons

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory cache + mapping from [PilgrimIcons] vectors to user-supplied full-color
 * icon assets in `assets/icons/`. Falls back cleanly to the vector graphic for utility
 * primitives (`+`, `-`, checkmark, drag grip, QR matrix, etc.) or during Compose Preview.
 */
object PilgrimAssetIcons {
    private val bitmapCache = ConcurrentHashMap<String, ImageBitmap>()
    private val missingAssets = ConcurrentHashMap.newKeySet<String>()

    private val vectorNameToAssetFile: Map<String, String> = mapOf(
        "SacredLotusLogo" to "app_logo.png",
        "MandirGopuram" to "home.png",
        "DarshanPassTicket" to "bookings.png",
        "DharmaCompass" to "planner.png",
        "CommunitySangha" to "community.png",
        "PilgrimProfile" to "user.png",
        "TempleBell" to "bell.png",
        "DharamshalaStay" to "hotel.png",
        "YatraScrollMap" to "trip_map.png",
        "YatraRathTaxi" to "cab.png",
        "MotoBike" to "bike.png",
        "PilgrimTrain" to "train.png",
        "PilgrimBus" to "bus.png",
        "GarudaFlight" to "airplane.png",
        "ShrineGuide" to "tour-guide.png",
        "TransportSpark" to "sparkling.png",
        "CrowdDevotees" to "people.png",
        "SosBeacon" to "sos.png",
        "SafetyAdvisory" to "warninig.png",
        "HealthLotus" to "health_aid.png",
        "SaveBookmark" to "bookmark.png",
        "MapPin" to "location_pin.png",
        "EditQuill" to "edit.png",
        "RemoveCircle" to "trash.png",
        "DiyaMoonDarkMode" to "dark-mode.png",
        "SeniorAccessibility" to "accessability.png",
        "VerifiedSeal" to "verified_badge.png",
        "GlobeLanguage" to "language_globe.png",
        "UpiWallet" to "upi_wallet.png",
        "CloudDataExport" to "cloud-export.png",
        "FaqHelp" to "faq.png",
        "FeedbackScroll" to "feedback.png",
        "LogoutDoor" to "logout.png",
        "BackArrow" to "back.png",
        "CloseCross" to "close.png",
        "SearchLens" to "search.png",
        "InfoChakra" to "info.png",
        "ArrowForward" to "foward-arrow.png",
        "BookingCart" to "cart.png",
        "AllServicesHub" to "services.png",
        "MailScroll" to "gmail.png",
        "SacredLock" to "lock.png",
        "ClockSandglass" to "clock.png",
        "VastraAttire" to "apparel.png",
        "CityMandapam" to "skyline.png",
        "SwapArrows" to "swap.png"
    )

    fun assetFileNameFor(imageVector: ImageVector): String? =
        vectorNameToAssetFile[imageVector.name]

    fun loadBitmap(context: Context, fileName: String, maxSizePx: Int = 192): ImageBitmap? {
        bitmapCache[fileName]?.let { return it }
        if (fileName in missingAssets) return null

        val assetPath = "icons/$fileName"
        val decoded = runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            val largestSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            while (largestSide > 0 && (largestSide / sampleSize) > maxSizePx * 2) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }?.asImageBitmap()
        }.getOrNull()

        if (decoded != null) {
            bitmapCache.putIfAbsent(fileName, decoded)
            return decoded
        } else {
            missingAssets.add(fileName)
            return null
        }
    }
}

@Composable
fun PilgrimIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    alpha: Float = 1f,
    contentScale: ContentScale = ContentScale.Fit
) {
    val context = LocalContext.current
    val assetFile = PilgrimAssetIcons.assetFileNameFor(imageVector)
    val bitmap = remember(assetFile, context) {
        assetFile?.let { PilgrimAssetIcons.loadBitmap(context, it) }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            alpha = alpha,
            modifier = modifier
        )
    } else {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = if (alpha < 1f && tint != Color.Unspecified) tint.copy(alpha = tint.alpha * alpha) else tint,
            modifier = modifier
        )
    }
}

@Composable
fun PilgrimAssetImage(
    fileName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = 1f,
    fallback: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    val bitmap = remember(fileName, context) {
        PilgrimAssetIcons.loadBitmap(context, fileName)
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            alpha = alpha,
            modifier = modifier
        )
    } else {
        fallback()
    }
}
