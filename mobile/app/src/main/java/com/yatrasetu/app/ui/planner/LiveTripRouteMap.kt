package com.yatrasetu.app.ui.planner

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.view.MotionEvent
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import androidx.core.net.toUri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.gson.JsonParser
import com.yatrasetu.app.domain.model.LambdaPlanResponse
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.SacredSaffron
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class RouteWaypoint(
    val id: String,
    val label: String,
    val subtitle: String,
    val lat: Double,
    val lng: Double,
    val isOrigin: Boolean = false,
    val orderNumber: Int = 0,
    val legMode: String = ""
)

data class RoutePathSummary(
    val waypoints: List<RouteWaypoint>,
    val polylineCoords: List<Pair<Double, Double>>,
    val totalDistanceKm: Double,
    val estimatedTravelMins: Int,
    val usesLiveRoadRouting: Boolean
)

object CityGeoCatalog {
    // (lat, lng) coordinates for major Indian pilgrimage origins & hubs
    private val cityLatLng = mapOf(
        "visakhapatnam" to (17.6868 to 83.2185),
        "vizag" to (17.6868 to 83.2185),
        "hyderabad" to (17.3850 to 78.4867),
        "new delhi" to (28.6139 to 77.2090),
        "delhi" to (28.6139 to 77.2090),
        "chennai" to (13.0827 to 80.2707),
        "bengaluru" to (12.9716 to 77.5946),
        "bangalore" to (12.9716 to 77.5946),
        "mumbai" to (19.0760 to 72.8777),
        "vijayawada" to (16.5062 to 80.6480),
        "tirupati" to (13.6288 to 79.4192),
        "kolkata" to (22.5726 to 88.3639),
        "pune" to (18.5204 to 73.8567),
        "ahmedabad" to (23.0225 to 72.5714),
        "jaipur" to (26.9124 to 75.7873),
        "varanasi" to (25.3176 to 82.9739),
        "ayodhya" to (26.7922 to 82.1998),
        "amritsar" to (31.6340 to 74.8723),
        "katra" to (32.9915 to 74.9318),
        "madurai" to (9.9252 to 78.1198),
        "rameswaram" to (9.2876 to 79.3129),
        "srikalahasti" to (13.7527 to 79.7037),
        "kanipakam" to (13.2797 to 79.0439),
        "annavaram" to (17.2817 to 82.4044),
        "bhadrachalam" to (17.6688 to 80.8936),
        "puri" to (19.8135 to 85.8312),
        "dwarka" to (22.2442 to 68.9685),
        "ujjain" to (23.1765 to 75.7885),
        "haridwar" to (29.9457 to 78.1642),
        "rishikesh" to (30.0869 to 78.2676),
        "shirdi" to (19.7645 to 74.4762)
    )

    fun resolveOriginLatLng(originCity: String): Pair<Double, Double>? {
        val key = originCity.trim().lowercase()
        return cityLatLng[key] ?: cityLatLng.entries.firstOrNull { key.contains(it.key) }?.value
    }

    fun resolveOriginLngLat(originCity: String): List<Double>? {
        val pair = resolveOriginLatLng(originCity) ?: return null
        return listOf(pair.second, pair.first) // [lng, lat] for AWS Lambda contract
    }
}

fun buildSelectionRouteWaypoints(
    originCity: String,
    selectedTempleIds: List<String>,
    temples: List<Temple>,
    customPlaces: List<String> = emptyList()
): List<RouteWaypoint> {
    val result = mutableListOf<RouteWaypoint>()
    val cleanOrigin = originCity.trim().ifBlank { "Visakhapatnam" }
    val originCoords = CityGeoCatalog.resolveOriginLatLng(cleanOrigin)
    if (originCoords != null) {
        result += RouteWaypoint(
            id = "origin_$cleanOrigin",
            label = cleanOrigin,
            subtitle = "Starting Point",
            lat = originCoords.first,
            lng = originCoords.second,
            isOrigin = true,
            orderNumber = 0
        )
    }

    val templeMap = temples.associateBy { it.id }
    selectedTempleIds.forEachIndexed { idx, tid ->
        val temple = templeMap[tid]
        if (temple != null && (temple.lat != 0.0 || temple.lng != 0.0)) {
            result += RouteWaypoint(
                id = temple.id,
                label = temple.name,
                subtitle = "${temple.city}, ${temple.state}",
                lat = temple.lat,
                lng = temple.lng,
                isOrigin = false,
                orderNumber = idx + 1
            )
        }
    }

    customPlaces.forEachIndexed { cIdx, place ->
        val coords = CityGeoCatalog.resolveOriginLatLng(place)
        if (coords != null) {
            result += RouteWaypoint(
                id = "custom_$cIdx",
                label = place,
                subtitle = "Custom Pilgrimage Stop",
                lat = coords.first,
                lng = coords.second,
                isOrigin = false,
                orderNumber = result.count { !it.isOrigin } + 1
            )
        }
    }
    return result
}

fun buildPlannedItineraryWaypoints(
    originCity: String,
    plan: LambdaPlanResponse,
    temples: List<Temple>,
    fallbackTempleIds: List<String> = emptyList()
): List<RouteWaypoint> {
    val result = mutableListOf<RouteWaypoint>()
    val cleanOrigin = originCity.trim().ifBlank { "Visakhapatnam" }
    val originCoords = CityGeoCatalog.resolveOriginLatLng(cleanOrigin)
    if (originCoords != null) {
        result += RouteWaypoint(
            id = "origin_$cleanOrigin",
            label = cleanOrigin,
            subtitle = "Trip Origin",
            lat = originCoords.first,
            lng = originCoords.second,
            isOrigin = true,
            orderNumber = 0
        )
    }

    val templeById = temples.associateBy { it.id.lowercase() }
    val seenStopIds = mutableSetOf<String>()
    var orderCounter = 1

    plan.days.forEach { day ->
        day.legs.forEach { leg ->
            val docId = leg.inventoryDocId?.trim()?.lowercase().orEmpty()
            val isTransitLeg = leg.legType.equals("TRAIN", ignoreCase = true) ||
                leg.legType.equals("BUS", ignoreCase = true) ||
                leg.legType.equals("FLIGHT", ignoreCase = true) ||
                leg.legType.equals("CAB", ignoreCase = true)
            val matchedTemple = templeById[docId]
                ?: if (!isTransitLeg) {
                    temples.firstOrNull { t ->
                        leg.title.contains(t.name, ignoreCase = true) ||
                            leg.title.contains(t.city, ignoreCase = true)
                    }
                } else {
                    null
                }

            if (matchedTemple != null && (matchedTemple.lat != 0.0 || matchedTemple.lng != 0.0)) {
                val uniqueKey = matchedTemple.id.lowercase()
                if (uniqueKey !in seenStopIds) {
                    seenStopIds += uniqueKey
                    result += RouteWaypoint(
                        id = matchedTemple.id,
                        label = matchedTemple.name,
                        subtitle = "Day ${day.dayNumber} · ${matchedTemple.city}",
                        lat = matchedTemple.lat,
                        lng = matchedTemple.lng,
                        isOrigin = false,
                        orderNumber = orderCounter++,
                        legMode = leg.legType
                    )
                }
            }
        }
    }

    // Fallback to optimizedRouteOrder or selected IDs if AWS legs omitted inventoryDocId
    if (result.count { !it.isOrigin } == 0) {
        val ids = plan.optimizedRouteOrder.ifEmpty { fallbackTempleIds }
        ids.forEach { id ->
            val temple = templeById[id.lowercase()]
                ?: temples.firstOrNull { it.name.equals(id, ignoreCase = true) || it.city.equals(id, ignoreCase = true) }
            if (temple != null && (temple.lat != 0.0 || temple.lng != 0.0) && temple.id.lowercase() !in seenStopIds) {
                seenStopIds += temple.id.lowercase()
                result += RouteWaypoint(
                    id = temple.id,
                    label = temple.name,
                    subtitle = "${temple.city}, ${temple.state}",
                    lat = temple.lat,
                    lng = temple.lng,
                    isOrigin = false,
                    orderNumber = orderCounter++
                )
            }
        }
    }

    return result
}

fun buildGoogleMapsMultiStopUri(waypoints: List<RouteWaypoint>): String? {
    if (waypoints.isEmpty()) return null
    if (waypoints.size == 1) {
        val p = waypoints.first()
        return "https://www.google.com/maps/search/?api=1&query=${p.lat},${p.lng}"
    }
    val origin = waypoints.first()
    val destination = waypoints.last()
    val middle = if (waypoints.size > 2) {
        waypoints.subList(1, waypoints.size - 1)
            .take(8) // Google Maps URL supports up to 9-10 waypoints cleanly on mobile
            .joinToString("|") { "${it.lat},${it.lng}" }
    } else {
        ""
    }
    val builder = Uri.parse("https://www.google.com/maps/dir/").buildUpon()
        .appendQueryParameter("api", "1")
        .appendQueryParameter("origin", "${origin.lat},${origin.lng}")
        .appendQueryParameter("destination", "${destination.lat},${destination.lng}")
        .appendQueryParameter("travelmode", "driving")
    if (middle.isNotBlank()) {
        builder.appendQueryParameter("waypoints", middle)
    }
    return builder.build().toString()
}

fun buildGoogleMapsUrlStringPure(waypoints: List<RouteWaypoint>): String? {
    if (waypoints.isEmpty()) return null
    if (waypoints.size == 1) {
        val p = waypoints.first()
        return "https://www.google.com/maps/search/?api=1&query=${p.lat},${p.lng}"
    }
    val origin = waypoints.first()
    val destination = waypoints.last()
    val middle = if (waypoints.size > 2) {
        waypoints.subList(1, waypoints.size - 1)
            .take(8)
            .joinToString("|") { "${it.lat},${it.lng}" }
    } else {
        ""
    }
    return buildString {
        append("https://www.google.com/maps/dir/?api=1")
        append("&origin=${origin.lat},${origin.lng}")
        append("&destination=${destination.lat},${destination.lng}")
        if (middle.isNotBlank()) {
            append("&waypoints=$middle")
        }
        append("&travelmode=driving")
    }
}

fun haversineDistanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLng / 2) * sin(dLng / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

fun computeDirectFallbackRoute(waypoints: List<RouteWaypoint>): RoutePathSummary {
    if (waypoints.isEmpty()) {
        return RoutePathSummary(emptyList(), emptyList(), 0.0, 0, false)
    }
    var totalKm = 0.0
    val coords = mutableListOf<Pair<Double, Double>>()
    for (i in 0 until waypoints.lastIndex) {
        val a = waypoints[i]
        val b = waypoints[i + 1]
        totalKm += haversineDistanceKm(a.lat, a.lng, b.lat, b.lng)
        // Add subtle midpoint arc points for visual clarity
        val steps = 8
        for (s in 0 until steps) {
            val t = s.toDouble() / steps
            coords += (a.lat + (b.lat - a.lat) * t) to (a.lng + (b.lng - a.lng) * t)
        }
    }
    coords += waypoints.last().lat to waypoints.last().lng
    // Factor 1.22 converts air distance to typical Indian highway/rail corridor distance
    val roadEstKm = (totalKm * 1.22)
    val estMins = ((roadEstKm / 55.0) * 60.0).roundToInt()
    return RoutePathSummary(
        waypoints = waypoints,
        polylineCoords = coords,
        totalDistanceKm = roadEstKm,
        estimatedTravelMins = estMins,
        usesLiveRoadRouting = false
    )
}

object LiveRoadRouter {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(7, TimeUnit.SECONDS)
        .build()

    suspend fun fetchRoute(waypoints: List<RouteWaypoint>): RoutePathSummary =
        withContext(Dispatchers.IO) {
            val fallback = computeDirectFallbackRoute(waypoints)
            if (waypoints.size < 2) return@withContext fallback

            runCatching {
                val coordString = waypoints.joinToString(";") { "${it.lng},${it.lat}" }
                val url =
                    "https://router.project-osrm.org/route/v1/driving/$coordString?overview=full&geometries=geojson"
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "PilgrimYatraApp/1.0")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@runCatching fallback
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@runCatching fallback
                    val root = JsonParser.parseString(body).asJsonObject
                    val routes = root.getAsJsonArray("routes")
                    if (routes == null || routes.size() == 0) return@runCatching fallback
                    val firstRoute = routes[0].asJsonObject
                    val distanceKm = firstRoute.get("distance")?.asDouble?.div(1000.0) ?: fallback.totalDistanceKm
                    val durationMins = firstRoute.get("duration")?.asDouble?.div(60.0)?.roundToInt()
                        ?: fallback.estimatedTravelMins
                    val rawCoords = firstRoute
                        .getAsJsonObject("geometry")
                        ?.getAsJsonArray("coordinates")
                        ?: return@runCatching fallback

                    val points = ArrayList<Pair<Double, Double>>(rawCoords.size())
                    for (el in rawCoords) {
                        val arr = el.asJsonArray
                        if (arr.size() >= 2) {
                            val lng = arr[0].asDouble
                            val lat = arr[1].asDouble
                            points += lat to lng
                        }
                    }
                    if (points.size < 2) return@runCatching fallback
                    RoutePathSummary(
                        waypoints = waypoints,
                        polylineCoords = points,
                        totalDistanceKm = distanceKm,
                        estimatedTravelMins = durationMins,
                        usesLiveRoadRouting = true
                    )
                }
            }.getOrDefault(fallback)
        }
}

fun launchGoogleMapsRoute(context: Context, waypoints: List<RouteWaypoint>) {
    val url = buildGoogleMapsMultiStopUri(waypoints) ?: return
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    // Prefer native Google Maps app if installed
    val gmIntent = Intent(intent).setPackage("com.google.android.apps.maps")
    runCatching {
        context.startActivity(gmIntent)
    }.onFailure {
        runCatching { context.startActivity(intent) }
    }
}

private var osmdroidConfigured = false

private fun ensureOsmDroidConfigured(context: Context) {
    if (osmdroidConfigured) return
    val appCtx = context.applicationContext
    val cfg = Configuration.getInstance()
    cfg.load(appCtx, appCtx.getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE))
    cfg.userAgentValue = appCtx.packageName
    val basePath = File(appCtx.cacheDir, "osmdroid")
    basePath.mkdirs()
    cfg.osmdroidBasePath = basePath
    val tileCache = File(basePath, "tiles")
    tileCache.mkdirs()
    cfg.osmdroidTileCache = tileCache
    osmdroidConfigured = true
}

@Composable
fun LiveTripRouteMapCard(
    title: String,
    waypoints: List<RouteWaypoint>,
    modifier: Modifier = Modifier,
    mapHeight: Dp = 235.dp
) {
    val context = LocalContext.current
    var summary by remember(waypoints) {
        mutableStateOf(computeDirectFallbackRoute(waypoints))
    }
    var isLoadingRoute by remember { mutableStateOf(false) }
    var recenterTrigger by remember { mutableIntStateOf(0) }
    var focusedWaypoint by remember { mutableStateOf<RouteWaypoint?>(null) }
    var showFullscreenMap by remember { mutableStateOf(false) }

    LaunchedEffect(waypoints) {
        focusedWaypoint = null
        summary = computeDirectFallbackRoute(waypoints)
        if (waypoints.size >= 2) {
            isLoadingRoute = true
            summary = LiveRoadRouter.fetchRoute(waypoints)
            isLoadingRoute = false
        }
    }

    if (showFullscreenMap) {
        FullscreenRouteMapDialog(
            title = title,
            summary = summary,
            focusedWaypoint = focusedWaypoint,
            onSelectWaypoint = { focusedWaypoint = it },
            onDismiss = { showFullscreenMap = false },
            onOpenGoogleMaps = { launchGoogleMapsRoute(context, summary.waypoints) }
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp,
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val hrs = summary.estimatedTravelMins / 60
                    val mins = summary.estimatedTravelMins % 60
                    val meta = if (summary.waypoints.size >= 2) {
                        "${summary.waypoints.size} stops · ${summary.totalDistanceKm.roundToInt()} km · ~${hrs}h ${mins}m travel"
                    } else if (summary.waypoints.size == 1) {
                        "${summary.waypoints.first().label} · Pick at least 1 temple to draw path"
                    } else {
                        "Select starting city & temples to view live route"
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (summary.usesLiveRoadRouting) {
                        SacredForestJade.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (isLoadingRoute) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(10.dp),
                                color = SacredSaffron
                            )
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = if (summary.usesLiveRoadRouting) SacredForestJade else SacredSaffron,
                                modifier = Modifier.size(7.dp)
                            ) {}
                        }
                        Text(
                            text = if (isLoadingRoute) {
                                "Routing..."
                            } else if (summary.usesLiveRoadRouting) {
                                "Live Road Map"
                            } else {
                                "Direct Path"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (summary.usesLiveRoadRouting) SacredForestJade else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Embedded Interactive Live Map
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(mapHeight)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                OsmRouteMapView(
                    summary = summary,
                    focusedWaypoint = focusedWaypoint,
                    recenterTrigger = recenterTrigger,
                    modifier = Modifier.fillMaxSize()
                )

                // Top-right Fit & Expand Floating Controls
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = {
                            focusedWaypoint = null
                            recenterTrigger++
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = PureWhite.copy(alpha = 0.94f),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "Fit Route",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1C1E),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        onClick = { showFullscreenMap = true },
                        shape = RoundedCornerShape(10.dp),
                        color = PureWhite.copy(alpha = 0.94f),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "Fullscreen",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SacredSaffron,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Quick focus stop chips
            if (summary.waypoints.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    summary.waypoints.forEach { wp ->
                        val isFocused = focusedWaypoint?.id == wp.id
                        Surface(
                            onClick = { focusedWaypoint = wp },
                            shape = RoundedCornerShape(50),
                            color = if (isFocused) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Text(
                                text = if (wp.isOrigin) "Start: ${wp.label}" else "${wp.orderNumber}. ${wp.label}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isFocused) PureWhite else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Google Maps Full Trip Route Launcher
            if (summary.waypoints.size >= 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showFullscreenMap = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.YatraScrollMap,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Inspect Map", fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Button(
                        onClick = { launchGoogleMapsRoute(context, summary.waypoints) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SacredForestJade,
                            contentColor = PureWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1.25f)
                    ) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.OpenExternal,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Route in Google Maps", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun FullscreenRouteMapDialog(
    title: String,
    summary: RoutePathSummary,
    focusedWaypoint: RouteWaypoint?,
    onSelectWaypoint: (RouteWaypoint?) -> Unit,
    onDismiss: () -> Unit,
    onOpenGoogleMaps: () -> Unit
) {
    var recenterTrigger by remember { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val hrs = summary.estimatedTravelMins / 60
                        val mins = summary.estimatedTravelMins % 60
                        Text(
                            text = "${summary.waypoints.size} stops · ${summary.totalDistanceKm.roundToInt()} km · ~${hrs}h ${mins}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.RemoveCircle,
                            contentDescription = "Close map",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    OsmRouteMapView(
                        summary = summary,
                        focusedWaypoint = focusedWaypoint,
                        recenterTrigger = recenterTrigger,
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        onClick = {
                            onSelectWaypoint(null)
                            recenterTrigger++
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite.copy(alpha = 0.94f),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "Fit Whole Route",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1C1E),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        summary.waypoints.forEach { wp ->
                            val selected = focusedWaypoint?.id == wp.id
                            Surface(
                                onClick = { onSelectWaypoint(wp) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = if (wp.isOrigin) "Origin: ${wp.label}" else "${wp.orderNumber}. ${wp.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onOpenGoogleMaps,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SacredForestJade,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        PilgrimIcon(
                            imageVector = PilgrimIcons.OpenExternal,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Navigate Whole Trip in Google Maps", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun OsmRouteMapView(
    summary: RoutePathSummary,
    focusedWaypoint: RouteWaypoint?,
    recenterTrigger: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    ensureOsmDroidConfigured(context)

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            isTilesScaledToDpi = true
            minZoomLevel = 4.0
            maxZoomLevel = 18.0
            controller.setZoom(5.5)
            controller.setCenter(GeoPoint(17.5, 79.5))
            // Prevent outer LazyColumn from hijacking map pan/pinch gestures
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                    }
                    MotionEvent.ACTION_UP -> {
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                        v.performClick()
                    }
                    MotionEvent.ACTION_CANCEL -> {
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                    }
                }
                false
            }
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_DESTROY -> mapView.onDetach()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        update = { mv ->
            mv.overlays.clear()

            val geoPoints = summary.polylineCoords.map { (lat, lng) -> GeoPoint(lat, lng) }
            if (geoPoints.size >= 2) {
                val outerShadow = Polyline().apply {
                    setPoints(geoPoints)
                    outlinePaint.color = android.graphics.Color.argb(95, 160, 62, 8)
                    outlinePaint.strokeWidth = 14f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    outlinePaint.strokeJoin = Paint.Join.ROUND
                }
                val mainRoute = Polyline().apply {
                    setPoints(geoPoints)
                    outlinePaint.color = android.graphics.Color.rgb(232, 106, 23) // SacredSaffron
                    outlinePaint.strokeWidth = 8f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    outlinePaint.strokeJoin = Paint.Join.ROUND
                }
                mv.overlays.add(outerShadow)
                mv.overlays.add(mainRoute)
            }

            summary.waypoints.forEach { wp ->
                val marker = Marker(mv).apply {
                    position = GeoPoint(wp.lat, wp.lng)
                    title = if (wp.isOrigin) "Start: ${wp.label}" else "${wp.orderNumber}. ${wp.label}"
                    snippet = wp.subtitle
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = createBadgeMarkerDrawable(
                        context = context,
                        badgeText = if (wp.isOrigin) "S" else "${wp.orderNumber}",
                        isOrigin = wp.isOrigin
                    )
                }
                mv.overlays.add(marker)
            }

            mv.post {
                if (focusedWaypoint != null) {
                    mv.controller.animateTo(GeoPoint(focusedWaypoint.lat, focusedWaypoint.lng), 9.5, 450L)
                } else {
                    val allPts = (geoPoints + summary.waypoints.map { GeoPoint(it.lat, it.lng) })
                    when {
                        allPts.size >= 2 -> {
                            val box = BoundingBox.fromGeoPointsSafe(allPts)
                            mv.zoomToBoundingBox(box, true, 90)
                        }
                        allPts.size == 1 -> {
                            mv.controller.setZoom(9.0)
                            mv.controller.setCenter(allPts.first())
                        }
                    }
                }
                mv.invalidate()
            }
        },
        modifier = modifier
    )

    LaunchedEffect(recenterTrigger) {
        if (recenterTrigger > 0) {
            val allPts = (summary.polylineCoords.map { GeoPoint(it.first, it.second) } +
                summary.waypoints.map { GeoPoint(it.lat, it.lng) })
            if (allPts.size >= 2) {
                mapView.post {
                    mapView.zoomToBoundingBox(BoundingBox.fromGeoPointsSafe(allPts), true, 90)
                }
            }
        }
    }
}

private fun createBadgeMarkerDrawable(
    context: Context,
    badgeText: String,
    isOrigin: Boolean
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val sizePx = (36f * density).roundToInt()
    val bitmap = createBitmap(sizePx, sizePx)
    val canvas = Canvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f
    val radius = (sizePx / 2f) - (2f * density)

    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(65, 0, 0, 0)
    }
    canvas.drawCircle(cx, cy + (1.5f * density), radius, shadowPaint)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
    }
    canvas.drawCircle(cx, cy, radius, borderPaint)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isOrigin) {
            android.graphics.Color.rgb(22, 118, 86) // SacredForestJade for Origin
        } else {
            android.graphics.Color.rgb(232, 106, 23) // SacredSaffron for Temples
        }
    }
    canvas.drawCircle(cx, cy, radius - (2.5f * density), fillPaint)

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 13f * density
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    val textBounds = Rect()
    textPaint.getTextBounds(badgeText, 0, badgeText.length, textBounds)
    canvas.drawText(badgeText, cx, cy - textBounds.exactCenterY(), textPaint)

    return bitmap.toDrawable(context.resources)
}
