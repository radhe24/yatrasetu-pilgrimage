package com.yatrasetu.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom pilgrimage-concept vector icon pack built exclusively with Compose vector paths.
 * Designed around sacred motifs (Padma Lotus, Mandir Gopuram, Ghanta Bell, Darshan Seal,
 * Yatra Scroll, Rath Cab, Garuda Flight, Dharma Chakra, Sangha Lamps, Tilak Profile).
 */
object PilgrimIcons {

    private fun icon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    // 1. Padma Lotus Flame Emblem (Top-left brand logo)
    val SacredLotusLogo: ImageVector by lazy {
        icon("SacredLotusLogo") {
            // Center sacred petal / flame
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3.5f)
                curveTo(14.5f, 7f, 15.4f, 10.5f, 12f, 15.2f)
                curveTo(8.6f, 10.5f, 9.5f, 7f, 12f, 3.5f)
                close()
            }
            // Left lotus petal
            path(fill = SolidColor(Color.Black)) {
                moveTo(5.2f, 8.2f)
                curveTo(8.8f, 9f, 10.7f, 12f, 11.4f, 15.6f)
                curveTo(7.4f, 15.2f, 5.2f, 12.2f, 5.2f, 8.2f)
                close()
            }
            // Right lotus petal
            path(fill = SolidColor(Color.Black)) {
                moveTo(18.8f, 8.2f)
                curveTo(18.8f, 12.2f, 16.6f, 15.2f, 12.6f, 15.6f)
                curveTo(13.3f, 12f, 15.2f, 9f, 18.8f, 8.2f)
                close()
            }
            // Lotus base pedestal arc
            path(fill = SolidColor(Color.Black)) {
                moveTo(6.5f, 17.4f)
                curveTo(9f, 19.6f, 15f, 19.6f, 17.5f, 17.4f)
                curveTo(15.2f, 18.1f, 8.8f, 18.1f, 6.5f, 17.4f)
                close()
            }
        }
    }

    // 2. Brass Temple Ghanta Bell (Notifications)
    val TempleBell: ImageVector by lazy {
        icon("TempleBell") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Hanging ring
                moveTo(12f, 2.5f)
                lineTo(12f, 4.5f)
                // Bell dome & flared rim
                moveTo(6.8f, 10.8f)
                curveTo(6.8f, 7.2f, 9f, 4.8f, 12f, 4.8f)
                curveTo(15f, 4.8f, 17.2f, 7.2f, 17.2f, 10.8f)
                lineTo(18.2f, 15.4f)
                lineTo(19.6f, 17.4f)
                lineTo(4.4f, 17.4f)
                lineTo(5.8f, 15.4f)
                close()
                // Clapper
                moveTo(10.2f, 19.2f)
                curveTo(10.6f, 20.5f, 13.4f, 20.5f, 13.8f, 19.2f)
            }
        }
    }

    // 3. Sacred Magnifier Lens (Search)
    val SearchLens: ImageVector by lazy {
        icon("SearchLens") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(10.8f, 4.2f)
                curveTo(14.5f, 4.2f, 17.4f, 7.1f, 17.4f, 10.8f)
                curveTo(17.4f, 14.5f, 14.5f, 17.4f, 10.8f, 17.4f)
                curveTo(7.1f, 17.4f, 4.2f, 14.5f, 4.2f, 10.8f)
                curveTo(4.2f, 7.1f, 7.1f, 4.2f, 10.8f, 4.2f)
                close()
                moveTo(15.6f, 15.6f)
                lineTo(20f, 20f)
            }
        }
    }

    // 4. Mandir Gopuram / Sanctum (Home Tab & Temple Emblem)
    val MandirGopuram: ImageVector by lazy {
        icon("MandirGopuram") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                // Kalash spire
                moveTo(12f, 2.2f)
                lineTo(13.1f, 4.4f)
                lineTo(10.9f, 4.4f)
                close()
                // Stepped temple shikhara + sanctum
                moveTo(9f, 5.4f)
                lineTo(15f, 5.4f)
                lineTo(16.6f, 8.8f)
                lineTo(18.6f, 11.4f)
                lineTo(18.6f, 19.8f)
                lineTo(20.6f, 19.8f)
                lineTo(20.6f, 21.4f)
                lineTo(3.4f, 21.4f)
                lineTo(3.4f, 19.8f)
                lineTo(5.4f, 19.8f)
                lineTo(5.4f, 11.4f)
                lineTo(7.4f, 8.8f)
                close()
                // Sanctum doorway cutout
                moveTo(9.8f, 19.8f)
                lineTo(9.8f, 14.5f)
                curveTo(9.8f, 12.9f, 14.2f, 12.9f, 14.2f, 14.5f)
                lineTo(14.2f, 19.8f)
                close()
            }
        }
    }

    // 5. Darshan Ticket Seal (Book Darshan & My Bookings Tab)
    val DarshanPassTicket: ImageVector by lazy {
        icon("DarshanPassTicket") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(4f, 6f)
                lineTo(20f, 6f)
                curveTo(21.1f, 6f, 22f, 6.9f, 22f, 8f)
                lineTo(22f, 10.2f)
                curveTo(20.6f, 10.5f, 20.6f, 13.5f, 22f, 13.8f)
                lineTo(22f, 16f)
                curveTo(22f, 17.1f, 21.1f, 18f, 20f, 18f)
                lineTo(4f, 18f)
                curveTo(2.9f, 18f, 2f, 17.1f, 2f, 16f)
                lineTo(2f, 13.8f)
                curveTo(3.4f, 13.5f, 3.4f, 10.5f, 2f, 10.2f)
                lineTo(2f, 8f)
                curveTo(2f, 6.9f, 2.9f, 6f, 4f, 6f)
                close()
                // Sacred diamond seal cutout in center
                moveTo(12f, 8.6f)
                lineTo(14.6f, 12f)
                lineTo(12f, 15.4f)
                lineTo(9.4f, 12f)
                close()
            }
        }
    }

    // 6. Dharamshala Kutir / Rest Pavilion (Find Rooms)
    val DharamshalaStay: ImageVector by lazy {
        icon("DharamshalaStay") {
            path(fill = SolidColor(Color.Black)) {
                // Left pillar
                moveTo(3f, 7f)
                lineTo(5f, 7f)
                lineTo(5f, 18.5f)
                lineTo(3f, 18.5f)
                close()
                // Bed base
                moveTo(3f, 14f)
                lineTo(21f, 14f)
                lineTo(21f, 18.5f)
                lineTo(19f, 18.5f)
                lineTo(19f, 16.2f)
                lineTo(5f, 16.2f)
                lineTo(5f, 18.5f)
                lineTo(3f, 18.5f)
                close()
                // Pillow
                moveTo(6.2f, 10.8f)
                curveTo(6.2f, 9.5f, 9.6f, 9.5f, 9.6f, 10.8f)
                lineTo(9.6f, 13.2f)
                lineTo(6.2f, 13.2f)
                close()
                // Canopy / mattress arch
                moveTo(10.6f, 10f)
                lineTo(18.5f, 10f)
                curveTo(20.2f, 10f, 21f, 11.2f, 21f, 13.2f)
                lineTo(10.6f, 13.2f)
                close()
            }
        }
    }

    // 7. Folded Yatra Scroll Map (Plan My Trip)
    val YatraScrollMap: ImageVector by lazy {
        icon("YatraScrollMap") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(3.5f, 5.8f)
                lineTo(9f, 4f)
                lineTo(15f, 6.2f)
                lineTo(20.5f, 4.4f)
                lineTo(20.5f, 18.2f)
                lineTo(15f, 20f)
                lineTo(9f, 17.8f)
                lineTo(3.5f, 19.6f)
                close()
                // Fold seam cutouts
                moveTo(8.3f, 6.2f)
                lineTo(9.7f, 6.2f)
                lineTo(9.7f, 16.2f)
                lineTo(8.3f, 16.2f)
                close()
                moveTo(14.3f, 7.8f)
                lineTo(15.7f, 7.8f)
                lineTo(15.7f, 17.8f)
                lineTo(14.3f, 17.8f)
                close()
            }
        }
    }

    // 8. Yatra Rath / Pilgrim Cab (Book a Taxi)
    val YatraRathTaxi: ImageVector by lazy {
        icon("YatraRathTaxi") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                // Roof carrier crown
                moveTo(9.5f, 3.6f)
                lineTo(14.5f, 3.6f)
                lineTo(15.2f, 5.2f)
                lineTo(8.8f, 5.2f)
                close()
                // Cab body
                moveTo(6.8f, 5.8f)
                lineTo(17.2f, 5.8f)
                lineTo(19.4f, 11.4f)
                lineTo(20f, 11.4f)
                lineTo(20f, 17.6f)
                lineTo(18f, 17.6f)
                lineTo(18f, 19.6f)
                lineTo(15.5f, 19.6f)
                lineTo(15.5f, 17.6f)
                lineTo(8.5f, 17.6f)
                lineTo(8.5f, 19.6f)
                lineTo(6f, 19.6f)
                lineTo(6f, 17.6f)
                lineTo(4f, 17.6f)
                lineTo(4f, 11.4f)
                lineTo(4.6f, 11.4f)
                close()
                // Windshield cutout
                moveTo(7.8f, 7.5f)
                lineTo(16.2f, 7.5f)
                lineTo(17.5f, 11f)
                lineTo(6.5f, 11f)
                close()
                // Left headlight cutout
                moveTo(6.5f, 13.3f)
                lineTo(8.7f, 13.3f)
                lineTo(8.7f, 15.1f)
                lineTo(6.5f, 15.1f)
                close()
                // Right headlight cutout
                moveTo(15.3f, 13.3f)
                lineTo(17.5f, 13.3f)
                lineTo(17.5f, 15.1f)
                lineTo(15.3f, 15.1f)
                close()
            }
        }
    }

    // 9. Pilgrimage Express Rail (Book Trains)
    val PilgrimTrain: ImageVector by lazy {
        icon("PilgrimTrain") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(7f, 3.5f)
                lineTo(17f, 3.5f)
                curveTo(18.6f, 3.5f, 19.5f, 4.6f, 19.5f, 6.2f)
                lineTo(19.5f, 15.5f)
                curveTo(19.5f, 16.9f, 18.4f, 18f, 17f, 18f)
                lineTo(18.5f, 20.5f)
                lineTo(16.2f, 20.5f)
                lineTo(14.8f, 18.2f)
                lineTo(9.2f, 18.2f)
                lineTo(7.8f, 20.5f)
                lineTo(5.5f, 20.5f)
                lineTo(7f, 18f)
                curveTo(5.6f, 18f, 4.5f, 16.9f, 4.5f, 15.5f)
                lineTo(4.5f, 6.2f)
                curveTo(4.5f, 4.6f, 5.4f, 3.5f, 7f, 3.5f)
                close()
                // Windshield cutout
                moveTo(6.8f, 6.4f)
                lineTo(17.2f, 6.4f)
                lineTo(17.2f, 11.4f)
                lineTo(6.8f, 11.4f)
                close()
                // Left lamp
                moveTo(7.2f, 13.6f)
                lineTo(9.4f, 13.6f)
                lineTo(9.4f, 15.6f)
                lineTo(7.2f, 15.6f)
                close()
                // Right lamp
                moveTo(14.6f, 13.6f)
                lineTo(16.8f, 13.6f)
                lineTo(16.8f, 15.6f)
                lineTo(14.6f, 15.6f)
                close()
            }
        }
    }

    // 10. Garuda Shrine Flight (Book Flights)
    val GarudaFlight: ImageVector by lazy {
        icon("GarudaFlight") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2.4f)
                curveTo(12.9f, 2.4f, 13.5f, 3.1f, 13.5f, 4.2f)
                lineTo(13.5f, 9f)
                lineTo(21f, 13.4f)
                lineTo(21f, 15.6f)
                lineTo(13.5f, 13.3f)
                lineTo(13.5f, 18.2f)
                lineTo(16.4f, 20.1f)
                lineTo(16.4f, 21.6f)
                lineTo(12f, 20.4f)
                lineTo(7.6f, 21.6f)
                lineTo(7.6f, 20.1f)
                lineTo(10.5f, 18.2f)
                lineTo(10.5f, 13.3f)
                lineTo(3f, 15.6f)
                lineTo(3f, 13.4f)
                lineTo(10.5f, 9f)
                lineTo(10.5f, 4.2f)
                curveTo(10.5f, 3.1f, 11.1f, 2.4f, 12f, 2.4f)
                close()
            }
        }
    }

    // 11. Shrine Pandit / Pilgrimage Guide (Find a Guide)
    val ShrineGuide: ImageVector by lazy {
        icon("ShrineGuide") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Headset arc / halo
                moveTo(5f, 13f)
                curveTo(5f, 7.8f, 8f, 4.5f, 12f, 4.5f)
                curveTo(16f, 4.5f, 19f, 7.8f, 19f, 13f)
                // Ear cups
                moveTo(4.5f, 11.5f)
                lineTo(6.5f, 11.5f)
                lineTo(6.5f, 15.8f)
                lineTo(4.5f, 15.8f)
                close()
                moveTo(17.5f, 11.5f)
                lineTo(19.5f, 11.5f)
                lineTo(19.5f, 15.8f)
                lineTo(17.5f, 15.8f)
                close()
                // Guide face + sacred tilak + mic curve
                moveTo(9f, 11f)
                curveTo(9f, 8.6f, 15f, 8.6f, 15f, 11f)
                curveTo(15f, 14f, 13.8f, 15.6f, 12f, 15.6f)
                curveTo(10.2f, 15.6f, 9f, 14f, 9f, 11f)
                close()
                // Mic arm
                moveTo(18.5f, 15.8f)
                curveTo(18.5f, 18.6f, 15.8f, 19.6f, 12.6f, 19.6f)
            }
            // Forehead tilak mark
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.4f, 9.6f)
                lineTo(12.6f, 9.6f)
                lineTo(12.6f, 12.1f)
                lineTo(11.4f, 12.1f)
                close()
            }
        }
    }

    // 12. Transport Spark / Dharma Star (Transport Planner)
    val TransportSpark: ImageVector by lazy {
        icon("TransportSpark") {
            path(fill = SolidColor(Color.Black)) {
                // Main 4-point sacred star
                moveTo(11.2f, 3f)
                lineTo(13.2f, 9.8f)
                lineTo(20f, 11.8f)
                lineTo(13.2f, 13.8f)
                lineTo(11.2f, 20.6f)
                lineTo(9.2f, 13.8f)
                lineTo(2.4f, 11.8f)
                lineTo(9.2f, 9.8f)
                close()
                // Secondary upper-right spark
                moveTo(18.2f, 3.2f)
                lineTo(19f, 5.4f)
                lineTo(21.2f, 6.2f)
                lineTo(19f, 7f)
                lineTo(18.2f, 9.2f)
                lineTo(17.4f, 7f)
                lineTo(15.2f, 6.2f)
                lineTo(17.4f, 5.4f)
                close()
            }
        }
    }

    // 13. Dharma Compass (Trip Planner Tab)
    val DharmaCompass: ImageVector by lazy {
        icon("DharmaCompass") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(12f, 2.5f)
                curveTo(17.2f, 2.5f, 21.5f, 6.8f, 21.5f, 12f)
                curveTo(21.5f, 17.2f, 17.2f, 21.5f, 12f, 21.5f)
                curveTo(6.8f, 21.5f, 2.5f, 17.2f, 2.5f, 12f)
                curveTo(2.5f, 6.8f, 6.8f, 2.5f, 12f, 2.5f)
                close()
                // Compass diamond needle cutout
                moveTo(15.8f, 8.2f)
                lineTo(13.4f, 13.4f)
                lineTo(8.2f, 15.8f)
                lineTo(10.6f, 10.6f)
                close()
            }
        }
    }

    // 14. Crowd Devotees (High / Medium / Low Crowd Pills)
    val CrowdDevotees: ImageVector by lazy {
        icon("CrowdDevotees") {
            path(fill = SolidColor(Color.Black)) {
                // Primary devotee head
                moveTo(9.2f, 6.2f)
                curveTo(10.8f, 6.2f, 12f, 7.4f, 12f, 9f)
                curveTo(12f, 10.6f, 10.8f, 11.8f, 9.2f, 11.8f)
                curveTo(7.6f, 11.8f, 6.4f, 10.6f, 6.4f, 9f)
                curveTo(6.4f, 7.4f, 7.6f, 6.2f, 9.2f, 6.2f)
                close()
                // Primary shoulders
                moveTo(3.8f, 18.2f)
                curveTo(3.8f, 14.8f, 6.4f, 13.4f, 9.2f, 13.4f)
                curveTo(12f, 13.4f, 14.6f, 14.8f, 14.6f, 18.2f)
                close()
                // Companion head
                moveTo(15.6f, 7.2f)
                curveTo(16.9f, 7.2f, 17.9f, 8.2f, 17.9f, 9.5f)
                curveTo(17.9f, 10.8f, 16.9f, 11.8f, 15.6f, 11.8f)
                curveTo(14.3f, 11.8f, 13.3f, 10.8f, 13.3f, 9.5f)
                curveTo(13.3f, 8.2f, 14.3f, 7.2f, 15.6f, 7.2f)
                close()
                // Companion shoulders
                moveTo(14.2f, 13.8f)
                curveTo(17.2f, 13.6f, 20.2f, 14.9f, 20.2f, 18.2f)
                lineTo(15.8f, 18.2f)
                curveTo(15.8f, 16.1f, 15.1f, 14.7f, 14.2f, 13.8f)
                close()
            }
        }
    }

    // 15. Sangha Community Dialogue (Community Tab)
    val CommunitySangha: ImageVector by lazy {
        icon("CommunitySangha") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(4f, 4.5f)
                lineTo(20f, 4.5f)
                curveTo(21.1f, 4.5f, 22f, 5.4f, 22f, 6.5f)
                lineTo(22f, 15.8f)
                curveTo(22f, 16.9f, 21.1f, 17.8f, 20f, 17.8f)
                lineTo(8.5f, 17.8f)
                lineTo(4f, 21.2f)
                lineTo(4f, 17.8f)
                curveTo(2.9f, 17.8f, 2f, 16.9f, 2f, 15.8f)
                lineTo(2f, 6.5f)
                curveTo(2f, 5.4f, 2.9f, 4.5f, 4f, 4.5f)
                close()
                // Sacred flame dot cutouts
                moveTo(7.8f, 10.2f)
                lineTo(9.4f, 10.2f)
                lineTo(9.4f, 12f)
                lineTo(7.8f, 12f)
                close()
                moveTo(11.2f, 10.2f)
                lineTo(12.8f, 10.2f)
                lineTo(12.8f, 12f)
                lineTo(11.2f, 12f)
                close()
                moveTo(14.6f, 10.2f)
                lineTo(16.2f, 10.2f)
                lineTo(16.2f, 12f)
                lineTo(14.6f, 12f)
                close()
            }
        }
    }

    // 16. Pilgrim Profile with Forehead Tilak (Profile Tab & Avatar)
    val PilgrimProfile: ImageVector by lazy {
        icon("PilgrimProfile") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                // Head
                moveTo(12f, 4f)
                curveTo(14.4f, 4f, 16.2f, 5.8f, 16.2f, 8.2f)
                curveTo(16.2f, 10.6f, 14.4f, 12.4f, 12f, 12.4f)
                curveTo(9.6f, 12.4f, 7.8f, 10.6f, 7.8f, 8.2f)
                curveTo(7.8f, 5.8f, 9.6f, 4f, 12f, 4f)
                close()
                // Tilak mark cutout
                moveTo(11.5f, 5.5f)
                lineTo(12.5f, 5.5f)
                lineTo(12.5f, 8.2f)
                lineTo(11.5f, 8.2f)
                close()
                // Shoulders
                moveTo(4.2f, 20f)
                curveTo(4.2f, 15.6f, 7.6f, 14f, 12f, 14f)
                curveTo(16.4f, 14f, 19.8f, 15.6f, 19.8f, 20f)
                close()
            }
        }
    }

    // 17. SOS Beacon / Emergency Siren
    val SosBeacon: ImageVector by lazy {
        icon("SosBeacon") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Siren dome
                moveTo(7f, 17f)
                lineTo(7f, 12.5f)
                curveTo(7f, 9.4f, 9.2f, 7.5f, 12f, 7.5f)
                curveTo(14.8f, 7.5f, 17f, 9.4f, 17f, 12.5f)
                lineTo(17f, 17f)
                // Base bar
                moveTo(5f, 17.5f)
                lineTo(19f, 17.5f)
                // Pulse rays
                moveTo(12f, 3f)
                lineTo(12f, 5f)
                moveTo(5.6f, 5.4f)
                lineTo(7.1f, 6.9f)
                moveTo(18.4f, 5.4f)
                lineTo(16.9f, 6.9f)
                moveTo(3f, 11.5f)
                lineTo(4.8f, 11.5f)
                moveTo(19.2f, 11.5f)
                lineTo(21f, 11.5f)
            }
        }
    }

    // 18. Travel Advisory Shield
    val SafetyAdvisory: ImageVector by lazy {
        icon("SafetyAdvisory") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.2f)
                lineTo(19f, 6.2f)
                lineTo(19f, 11.8f)
                curveTo(19f, 16.2f, 15.8f, 19.4f, 12f, 20.8f)
                curveTo(8.2f, 19.4f, 5f, 16.2f, 5f, 11.8f)
                lineTo(5f, 6.2f)
                close()
                moveTo(12f, 8.5f)
                lineTo(12f, 13f)
                moveTo(12f, 15.7f)
                lineTo(12f, 16.1f)
            }
        }
    }

    // 19. Health & Wellness Lotus Cross
    val HealthLotus: ImageVector by lazy {
        icon("HealthLotus") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 20f)
                curveTo(12f, 20f, 4.5f, 14.8f, 4.5f, 9.6f)
                curveTo(4.5f, 6.6f, 7f, 4.5f, 9.5f, 4.5f)
                curveTo(11f, 4.5f, 11.7f, 5.4f, 12f, 6.4f)
                curveTo(12.3f, 5.4f, 13f, 4.5f, 14.5f, 4.5f)
                curveTo(17f, 4.5f, 19.5f, 6.6f, 19.5f, 9.6f)
                curveTo(19.5f, 14.8f, 12f, 20f, 12f, 20f)
                close()
                moveTo(12f, 9.2f)
                lineTo(12f, 14.2f)
                moveTo(9.5f, 11.7f)
                lineTo(14.5f, 11.7f)
            }
        }
    }

    // 20. Save Scroll Bookmark
    val SaveBookmark: ImageVector by lazy {
        icon("SaveBookmark") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 4f)
                lineTo(16.5f, 4f)
                lineTo(19.5f, 7f)
                lineTo(19.5f, 19f)
                curveTo(19.5f, 19.6f, 19f, 20f, 18.4f, 20f)
                lineTo(5.6f, 20f)
                curveTo(5f, 20f, 4.5f, 19.6f, 4.5f, 19f)
                lineTo(4.5f, 4.6f)
                close()
                moveTo(8f, 4f)
                lineTo(8f, 9.2f)
                lineTo(15f, 9.2f)
                lineTo(15f, 4f)
                moveTo(8f, 20f)
                lineTo(8f, 13.5f)
                lineTo(16f, 13.5f)
                lineTo(16f, 20f)
            }
        }
    }

    // 21. Share Nodes
    val SharePath: ImageVector by lazy {
        icon("SharePath") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.5f, 6.5f)
                lineTo(8.5f, 11.2f)
                moveTo(8.5f, 12.8f)
                lineTo(17.5f, 17.5f)
            }
            path(fill = SolidColor(Color.Black)) {
                // Top right dot
                moveTo(18f, 3.2f)
                curveTo(19.5f, 3.2f, 20.7f, 4.4f, 20.7f, 5.9f)
                curveTo(20.7f, 7.4f, 19.5f, 8.6f, 18f, 8.6f)
                curveTo(16.5f, 8.6f, 15.3f, 7.4f, 15.3f, 5.9f)
                curveTo(15.3f, 4.4f, 16.5f, 3.2f, 18f, 3.2f)
                close()
                // Left dot
                moveTo(6f, 9.3f)
                curveTo(7.5f, 9.3f, 8.7f, 10.5f, 8.7f, 12f)
                curveTo(8.7f, 13.5f, 7.5f, 14.7f, 6f, 14.7f)
                curveTo(4.5f, 14.7f, 3.3f, 13.5f, 3.3f, 12f)
                curveTo(3.3f, 10.5f, 4.5f, 9.3f, 6f, 9.3f)
                close()
                // Bottom right dot
                moveTo(18f, 15.4f)
                curveTo(19.5f, 15.4f, 20.7f, 16.6f, 20.7f, 18.1f)
                curveTo(20.7f, 19.6f, 19.5f, 20.8f, 18f, 20.8f)
                curveTo(16.5f, 20.8f, 15.3f, 19.6f, 15.3f, 18.1f)
                curveTo(15.3f, 16.6f, 16.5f, 15.4f, 18f, 15.4f)
                close()
            }
        }
    }

    // 22. Yatra Map Pin
    val MapPin: ImageVector by lazy {
        icon("MapPin") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 21f)
                curveTo(12f, 21f, 18f, 14.8f, 18f, 10f)
                curveTo(18f, 6.7f, 15.3f, 4f, 12f, 4f)
                curveTo(8.7f, 4f, 6f, 6.7f, 6f, 10f)
                curveTo(6f, 14.8f, 12f, 21f, 12f, 21f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 8.2f)
                curveTo(13f, 8.2f, 13.8f, 9f, 13.8f, 10f)
                curveTo(13.8f, 11f, 13f, 11.8f, 12f, 11.8f)
                curveTo(11f, 11.8f, 10.2f, 11f, 10.2f, 10f)
                curveTo(10.2f, 9f, 11f, 8.2f, 12f, 8.2f)
                close()
            }
        }
    }

    // 23. Edit Quill / Pencil
    val EditQuill: ImageVector by lazy {
        icon("EditQuill") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 16.8f)
                lineTo(15.8f, 5f)
                lineTo(19f, 8.2f)
                lineTo(7.2f, 20f)
                lineTo(3.5f, 20.5f)
                close()
                moveTo(13.6f, 7.2f)
                lineTo(16.8f, 10.4f)
            }
        }
    }

    // 24. Remove Circle Minus
    val RemoveCircle: ImageVector by lazy {
        icon("RemoveCircle") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.5f)
                curveTo(16.7f, 3.5f, 20.5f, 7.3f, 20.5f, 12f)
                curveTo(20.5f, 16.7f, 16.7f, 20.5f, 12f, 20.5f)
                curveTo(7.3f, 20.5f, 3.5f, 16.7f, 3.5f, 12f)
                curveTo(3.5f, 7.3f, 7.3f, 3.5f, 12f, 3.5f)
                close()
                moveTo(8f, 12f)
                lineTo(16f, 12f)
            }
        }
    }

    // 25. Add Plus
    val AddPlus: ImageVector by lazy {
        icon("AddPlus") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 5f)
                lineTo(12f, 19f)
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
        }
    }

    // 26. Tactile 6-Dot Drag Grip
    val DragGrip: ImageVector by lazy {
        icon("DragGrip") {
            path(fill = SolidColor(Color.Black)) {
                val xs = listOf(9f, 15f)
                val ys = listOf(6f, 12f, 18f)
                for (x in xs) {
                    for (y in ys) {
                        moveTo(x, y - 1.5f)
                        curveTo(x + 0.85f, y - 1.5f, x + 1.5f, y - 0.85f, x + 1.5f, y)
                        curveTo(x + 1.5f, y + 0.85f, x + 0.85f, y + 1.5f, x, y + 1.5f)
                        curveTo(x - 0.85f, y + 1.5f, x - 1.5f, y + 0.85f, x - 1.5f, y)
                        curveTo(x - 1.5f, y - 0.85f, x - 0.85f, y - 1.5f, x, y - 1.5f)
                        close()
                    }
                }
            }
        }
    }

    // 27. Heart Diya (Like)
    val HeartDiya: ImageVector by lazy {
        icon("HeartDiya") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 19.6f)
                curveTo(12f, 19.6f, 4f, 14.5f, 4f, 9.3f)
                curveTo(4f, 6.4f, 6.3f, 4.4f, 8.8f, 4.4f)
                curveTo(10.4f, 4.4f, 11.4f, 5.4f, 12f, 6.6f)
                curveTo(12.6f, 5.4f, 13.6f, 4.4f, 15.2f, 4.4f)
                curveTo(17.7f, 4.4f, 20f, 6.4f, 20f, 9.3f)
                curveTo(20f, 14.5f, 12f, 19.6f, 12f, 19.6f)
                close()
            }
        }
    }

    val HeartDiyaFilled: ImageVector by lazy {
        icon("HeartDiyaFilled") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 19.6f)
                curveTo(12f, 19.6f, 4f, 14.5f, 4f, 9.3f)
                curveTo(4f, 6.4f, 6.3f, 4.4f, 8.8f, 4.4f)
                curveTo(10.4f, 4.4f, 11.4f, 5.4f, 12f, 6.6f)
                curveTo(12.6f, 5.4f, 13.6f, 4.4f, 15.2f, 4.4f)
                curveTo(17.7f, 4.4f, 20f, 6.4f, 20f, 9.3f)
                curveTo(20f, 14.5f, 12f, 19.6f, 12f, 19.6f)
                close()
            }
        }
    }

    // 28. Comment Bubble
    val CommentBubble: ImageVector by lazy {
        icon("CommentBubble") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.2f, 5f)
                lineTo(18.8f, 5f)
                curveTo(19.8f, 5f, 20.5f, 5.7f, 20.5f, 6.7f)
                lineTo(20.5f, 15f)
                curveTo(20.5f, 16f, 19.8f, 16.7f, 18.8f, 16.7f)
                lineTo(9.2f, 16.7f)
                lineTo(5f, 19.8f)
                lineTo(5f, 16.7f)
                curveTo(4.1f, 16.7f, 3.5f, 16f, 3.5f, 15f)
                lineTo(3.5f, 6.7f)
                curveTo(3.5f, 5.7f, 4.2f, 5f, 5.2f, 5f)
                close()
            }
        }
    }

    // 29. Crescent Diya / Dark Mode Moon
    val DiyaMoonDarkMode: ImageVector by lazy {
        icon("DiyaMoonDarkMode") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.8f, 14.6f)
                curveTo(12.2f, 14.6f, 9.4f, 11.8f, 9.4f, 8.2f)
                curveTo(9.4f, 6.5f, 10f, 5f, 11.1f, 3.9f)
                curveTo(7.1f, 4.4f, 4f, 7.8f, 4f, 12f)
                curveTo(4f, 16.5f, 7.6f, 20f, 12f, 20f)
                curveTo(15.9f, 20f, 19.2f, 17.2f, 19.9f, 13.5f)
                curveTo(18.7f, 14.2f, 17.3f, 14.6f, 15.8f, 14.6f)
                close()
            }
        }
    }

    // 30. Senior Accessibility Icon
    val SeniorAccessibility: ImageVector by lazy {
        icon("SeniorAccessibility") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3.4f)
                curveTo(13.1f, 3.4f, 14f, 4.3f, 14f, 5.4f)
                curveTo(14f, 6.5f, 13.1f, 7.4f, 12f, 7.4f)
                curveTo(10.9f, 7.4f, 10f, 6.5f, 10f, 5.4f)
                curveTo(10f, 4.3f, 10.9f, 3.4f, 12f, 3.4f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 9.5f)
                lineTo(19f, 9.5f)
                moveTo(12f, 9.5f)
                lineTo(12f, 15f)
                lineTo(8.5f, 20.5f)
                moveTo(12f, 15f)
                lineTo(15.5f, 20.5f)
            }
        }
    }

    // 31. Verified Seal Badge
    val VerifiedSeal: ImageVector by lazy {
        icon("VerifiedSeal") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.2f)
                lineTo(19f, 6f)
                lineTo(19f, 11.6f)
                curveTo(19f, 16f, 15.8f, 19.3f, 12f, 20.8f)
                curveTo(8.2f, 19.3f, 5f, 16f, 5f, 11.6f)
                lineTo(5f, 6f)
                close()
                moveTo(8.8f, 12f)
                lineTo(11f, 14.2f)
                lineTo(15.4f, 9.8f)
            }
        }
    }

    // 32. Language Globe
    val GlobeLanguage: ImageVector by lazy {
        icon("GlobeLanguage") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.5f)
                curveTo(16.7f, 3.5f, 20.5f, 7.3f, 20.5f, 12f)
                curveTo(20.5f, 16.7f, 16.7f, 20.5f, 12f, 20.5f)
                curveTo(7.3f, 20.5f, 3.5f, 16.7f, 3.5f, 12f)
                curveTo(3.5f, 7.3f, 7.3f, 3.5f, 12f, 3.5f)
                close()
                moveTo(3.8f, 12f)
                lineTo(20.2f, 12f)
                moveTo(12f, 3.5f)
                curveTo(14.8f, 6.8f, 14.8f, 17.2f, 12f, 20.5f)
                moveTo(12f, 3.5f)
                curveTo(9.2f, 6.8f, 9.2f, 17.2f, 12f, 20.5f)
            }
        }
    }

    // 33. UPI Wallet / Payment Card
    val UpiWallet: ImageVector by lazy {
        icon("UpiWallet") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 6.5f)
                lineTo(20.5f, 6.5f)
                lineTo(20.5f, 17.5f)
                lineTo(3.5f, 17.5f)
                close()
                moveTo(3.5f, 10.2f)
                lineTo(20.5f, 10.2f)
                moveTo(7f, 14.2f)
                lineTo(11.5f, 14.2f)
            }
        }
    }

    // 34. Cloud / Data Export Sync
    val CloudDataExport: ImageVector by lazy {
        icon("CloudDataExport") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.2f, 17.5f)
                lineTo(17f, 17.5f)
                curveTo(19.2f, 17.5f, 20.8f, 15.9f, 20.8f, 13.8f)
                curveTo(20.8f, 11.9f, 19.4f, 10.4f, 17.5f, 10.2f)
                curveTo(16.9f, 7.2f, 14.3f, 5.2f, 11.4f, 5.5f)
                curveTo(8.8f, 5.8f, 6.8f, 7.8f, 6.4f, 10.4f)
                curveTo(4.5f, 10.7f, 3.2f, 12.2f, 3.2f, 14.1f)
                curveTo(3.2f, 16f, 4.9f, 17.5f, 7.2f, 17.5f)
                close()
                moveTo(12f, 10.5f)
                lineTo(12f, 15.5f)
                moveTo(9.8f, 13.2f)
                lineTo(12f, 15.5f)
                lineTo(14.2f, 13.2f)
            }
        }
    }

    // 35. Help / FAQ Circle
    val FaqHelp: ImageVector by lazy {
        icon("FaqHelp") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3.5f)
                curveTo(16.7f, 3.5f, 20.5f, 7.3f, 20.5f, 12f)
                curveTo(20.5f, 16.7f, 16.7f, 20.5f, 12f, 20.5f)
                curveTo(7.3f, 20.5f, 3.5f, 16.7f, 3.5f, 12f)
                curveTo(3.5f, 7.3f, 7.3f, 3.5f, 12f, 3.5f)
                close()
                moveTo(9.7f, 9.4f)
                curveTo(9.9f, 7.9f, 11.4f, 7.2f, 12.7f, 7.5f)
                curveTo(14.1f, 7.8f, 14.8f, 9.2f, 14.1f, 10.4f)
                curveTo(13.6f, 11.2f, 12f, 11.8f, 12f, 13.2f)
                moveTo(12f, 16.2f)
                lineTo(12f, 16.6f)
            }
        }
    }

    // 36. Feedback Scroll
    val FeedbackScroll: ImageVector by lazy {
        icon("FeedbackScroll") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 4.5f)
                lineTo(19f, 4.5f)
                lineTo(19f, 16f)
                lineTo(9.5f, 16f)
                lineTo(5f, 19.5f)
                close()
                moveTo(12f, 8.2f)
                lineTo(12f, 11.2f)
                moveTo(12f, 13.5f)
                lineTo(12f, 13.8f)
            }
        }
    }

    // 37. Logout Door
    val LogoutDoor: ImageVector by lazy {
        icon("LogoutDoor") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14f, 4.5f)
                lineTo(5.5f, 4.5f)
                lineTo(5.5f, 19.5f)
                lineTo(14f, 19.5f)
                moveTo(10f, 12f)
                lineTo(20f, 12f)
                moveTo(16.8f, 8.6f)
                lineTo(20.2f, 12f)
                lineTo(16.8f, 15.4f)
            }
        }
    }

    // 38. Directional Chevrons, Check & Close (Zero stock icons)
    val ChevronRight: ImageVector by lazy {
        icon("ChevronRight") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.5f, 6f)
                lineTo(15.5f, 12f)
                lineTo(9.5f, 18f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        icon("ChevronDown") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 9.5f)
                lineTo(12f, 15.5f)
                lineTo(18f, 9.5f)
            }
        }
    }

    val BackArrow: ImageVector by lazy {
        icon("BackArrow") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 12f)
                lineTo(5f, 12f)
                moveTo(11f, 6f)
                lineTo(5f, 12f)
                lineTo(11f, 18f)
            }
        }
    }

    val CheckMark: ImageVector by lazy {
        icon("CheckMark") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f)
                lineTo(9.8f, 17f)
                lineTo(19f, 7.5f)
            }
        }
    }

    val CloseCross: ImageVector by lazy {
        icon("CloseCross") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    // 39. Pilgrimage Coach Bus
    val PilgrimBus: ImageVector by lazy {
        icon("PilgrimBus") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 5.5f)
                curveTo(5f, 3.8f, 6.8f, 3f, 12f, 3f)
                curveTo(17.2f, 3f, 19f, 3.8f, 19f, 5.5f)
                lineTo(19f, 16.5f)
                curveTo(19f, 17.6f, 18.1f, 18.5f, 17f, 18.5f)
                lineTo(7f, 18.5f)
                curveTo(5.9f, 18.5f, 5f, 17.6f, 5f, 16.5f)
                close()
                moveTo(5f, 12.2f)
                lineTo(19f, 12.2f)
                moveTo(7.5f, 18.5f)
                lineTo(7.5f, 20.5f)
                moveTo(16.5f, 18.5f)
                lineTo(16.5f, 20.5f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(8f, 15.4f)
                curveTo(8.6f, 15.4f, 9f, 15.8f, 9f, 16.4f)
                curveTo(9f, 17f, 8.6f, 17.4f, 8f, 17.4f)
                curveTo(7.4f, 17.4f, 7f, 17f, 7f, 16.4f)
                curveTo(7f, 15.8f, 7.4f, 15.4f, 8f, 15.4f)
                close()
                moveTo(16f, 15.4f)
                curveTo(16.6f, 15.4f, 17f, 15.8f, 17f, 16.4f)
                curveTo(17f, 17f, 16.6f, 17.4f, 16f, 17.4f)
                curveTo(15.4f, 17.4f, 15f, 17f, 15f, 16.4f)
                curveTo(15f, 15.8f, 15.4f, 15.4f, 16f, 15.4f)
                close()
            }
        }
    }

    // 40. Sacred QR Pass Matrix
    val QrMatrix: ImageVector by lazy {
        icon("QrMatrix") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 3.5f); lineTo(9.5f, 3.5f); lineTo(9.5f, 9.5f); lineTo(3.5f, 9.5f); close()
                moveTo(14.5f, 3.5f); lineTo(20.5f, 3.5f); lineTo(20.5f, 9.5f); lineTo(14.5f, 9.5f); close()
                moveTo(3.5f, 14.5f); lineTo(9.5f, 14.5f); lineTo(9.5f, 20.5f); lineTo(3.5f, 20.5f); close()
                moveTo(14.5f, 14.5f); lineTo(17.5f, 14.5f)
                moveTo(14.5f, 20.5f); lineTo(20.5f, 20.5f); lineTo(20.5f, 14.5f)
                moveTo(17.5f, 17.5f); lineTo(17.5f, 17.6f)
            }
        }
    }

    // 41. External Redirect Arrow
    val OpenExternal: ImageVector by lazy {
        icon("OpenExternal") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14f, 4f)
                lineTo(20f, 4f)
                lineTo(20f, 10f)
                moveTo(20f, 4f)
                lineTo(10.5f, 13.5f)
                moveTo(18f, 14f)
                lineTo(18f, 19f)
                curveTo(18f, 19.8f, 17.3f, 20.5f, 16.5f, 20.5f)
                lineTo(5f, 20.5f)
                curveTo(4.2f, 20.5f, 3.5f, 19.8f, 3.5f, 19f)
                lineTo(3.5f, 7.5f)
                curveTo(3.5f, 6.7f, 4.2f, 6f, 5f, 6f)
                lineTo(10f, 6f)
            }
        }
    }

    // 42. Four-Tile UPI App Grid
    val AppsGrid: ImageVector by lazy {
        icon("AppsGrid") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 4f); lineTo(10f, 4f); lineTo(10f, 10f); lineTo(4f, 10f); close()
                moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f); lineTo(14f, 10f); close()
                moveTo(4f, 14f); lineTo(10f, 14f); lineTo(10f, 20f); lineTo(4f, 20f); close()
                moveTo(14f, 14f); lineTo(20f, 14f); lineTo(20f, 20f); lineTo(14f, 20f); close()
            }
        }
    }

    // 43. Info Chakra
    val InfoChakra: ImageVector by lazy {
        icon("InfoChakra") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 2.5f)
                curveTo(17.2f, 2.5f, 21.5f, 6.8f, 21.5f, 12f)
                curveTo(21.5f, 17.2f, 17.2f, 21.5f, 12f, 21.5f)
                curveTo(6.8f, 21.5f, 2.5f, 17.2f, 2.5f, 12f)
                curveTo(2.5f, 6.8f, 6.8f, 2.5f, 12f, 2.5f)
                close()
                moveTo(12f, 10.8f)
                lineTo(12f, 16.5f)
                moveTo(12f, 7.6f)
                lineTo(12f, 7.8f)
            }
        }
    }

    // 44. Minus / Decrement
    val MinusLine: ImageVector by lazy {
        icon("MinusLine") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
        }
    }

    // 45. Forward / Up / Down Arrows
    val ArrowForward: ImageVector by lazy {
        icon("ArrowForward") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
                moveTo(13f, 6f)
                lineTo(19f, 12f)
                lineTo(13f, 18f)
            }
        }
    }

    // 46. Booking Cart (assets/icons/cart.png)
    val BookingCart: ImageVector by lazy {
        icon("BookingCart") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 4.5f)
                lineTo(5.6f, 4.5f)
                lineTo(8.2f, 15.2f)
                lineTo(18.6f, 15.2f)
                lineTo(20.6f, 7.6f)
                lineTo(6.6f, 7.6f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(9.4f, 18f)
                curveTo(10.2f, 18f, 10.8f, 18.6f, 10.8f, 19.4f)
                curveTo(10.8f, 20.2f, 10.2f, 20.8f, 9.4f, 20.8f)
                curveTo(8.6f, 20.8f, 8f, 20.2f, 8f, 19.4f)
                curveTo(8f, 18.6f, 8.6f, 18f, 9.4f, 18f)
                close()
                moveTo(17.4f, 18f)
                curveTo(18.2f, 18f, 18.8f, 18.6f, 18.8f, 19.4f)
                curveTo(18.8f, 20.2f, 18.2f, 20.8f, 17.4f, 20.8f)
                curveTo(16.6f, 20.8f, 16f, 20.2f, 16f, 19.4f)
                curveTo(16f, 18.6f, 16.6f, 18f, 17.4f, 18f)
                close()
            }
        }
    }

    // 47. All Services Hub (assets/icons/services.png)
    val AllServicesHub: ImageVector by lazy {
        icon("AllServicesHub") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 4f); lineTo(10.2f, 4f); lineTo(10.2f, 10.2f); lineTo(4f, 10.2f); close()
                moveTo(13.8f, 4f); lineTo(20f, 4f); lineTo(20f, 10.2f); lineTo(13.8f, 10.2f); close()
                moveTo(4f, 13.8f); lineTo(10.2f, 13.8f); lineTo(10.2f, 20f); lineTo(4f, 20f); close()
                moveTo(13.8f, 13.8f); lineTo(20f, 13.8f); lineTo(20f, 20f); lineTo(13.8f, 20f); close()
            }
        }
    }

    val ArrowUp: ImageVector by lazy {
        icon("ArrowUp") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 19f)
                lineTo(12f, 5f)
                moveTo(6f, 11f)
                lineTo(12f, 5f)
                lineTo(18f, 11f)
            }
        }
    }

    val ArrowDown: ImageVector by lazy {
        icon("ArrowDown") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5f)
                lineTo(12f, 19f)
                moveTo(6f, 13f)
                lineTo(12f, 19f)
                lineTo(18f, 13f)
            }
        }
    }

    // 46. Mail Scroll & Sacred Lock (Auth)
    val MailScroll: ImageVector by lazy {
        icon("MailScroll") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 6f)
                lineTo(20.5f, 6f)
                lineTo(20.5f, 18f)
                lineTo(3.5f, 18f)
                close()
                moveTo(3.5f, 6.5f)
                lineTo(12f, 13f)
                lineTo(20.5f, 6.5f)
            }
        }
    }

    val SacredLock: ImageVector by lazy {
        icon("SacredLock") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 10.5f)
                lineTo(19f, 10.5f)
                lineTo(19f, 20f)
                lineTo(5f, 20f)
                close()
                moveTo(8f, 10.5f)
                lineTo(8f, 7.5f)
                curveTo(8f, 4.8f, 9.8f, 3.2f, 12f, 3.2f)
                curveTo(14.2f, 3.2f, 16f, 4.8f, 16f, 7.5f)
                lineTo(16f, 10.5f)
                moveTo(12f, 14.5f)
                lineTo(12f, 16.5f)
            }
        }
    }

    // 47. Darshan Timings Clock & Vastra Attire
    val ClockSandglass: ImageVector by lazy {
        icon("ClockSandglass") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.5f)
                curveTo(17.2f, 2.5f, 21.5f, 6.8f, 21.5f, 12f)
                curveTo(21.5f, 17.2f, 17.2f, 21.5f, 12f, 21.5f)
                curveTo(6.8f, 21.5f, 2.5f, 17.2f, 2.5f, 12f)
                curveTo(2.5f, 6.8f, 6.8f, 2.5f, 12f, 2.5f)
                close()
                moveTo(12f, 7f)
                lineTo(12f, 12.2f)
                lineTo(15.6f, 14.5f)
            }
        }
    }

    val VastraAttire: ImageVector by lazy {
        icon("VastraAttire") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.5f, 4f)
                curveTo(9.5f, 5.8f, 14.5f, 5.8f, 15.5f, 4f)
                lineTo(20f, 6.5f)
                lineTo(18.5f, 11f)
                lineTo(16.5f, 10.2f)
                lineTo(16.5f, 20f)
                lineTo(7.5f, 20f)
                lineTo(7.5f, 10.2f)
                lineTo(5.5f, 11f)
                lineTo(4f, 6.5f)
                close()
            }
        }
    }

    // 48. Origin City Gateway & Radio Circle
    val CityMandapam: ImageVector by lazy {
        icon("CityMandapam") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 20.5f)
                lineTo(20.5f, 20.5f)
                moveTo(5f, 20.5f)
                lineTo(5f, 9f)
                lineTo(11f, 6f)
                lineTo(11f, 20.5f)
                moveTo(13f, 20.5f)
                lineTo(13f, 4f)
                lineTo(19f, 4f)
                lineTo(19f, 20.5f)
                moveTo(16f, 8f)
                lineTo(16f, 8.2f)
                moveTo(16f, 12f)
                lineTo(16f, 12.2f)
            }
        }
    }

    val RadioUnselected: ImageVector by lazy {
        icon("RadioUnselected") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f
            ) {
                moveTo(12f, 3f)
                curveTo(17f, 3f, 21f, 7f, 21f, 12f)
                curveTo(21f, 17f, 17f, 21f, 12f, 21f)
                curveTo(7f, 21f, 3f, 17f, 3f, 12f)
                curveTo(3f, 7f, 7f, 3f, 12f, 3f)
                close()
            }
        }
    }

    // 49. Swap Route Arrows (Pickup <-> Drop / From <-> To)
    val SwapArrows: ImageVector by lazy {
        icon("SwapArrows") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 4f)
                lineTo(7f, 16f)
                moveTo(4f, 7f)
                lineTo(7f, 4f)
                lineTo(10f, 7f)
                moveTo(17f, 20f)
                lineTo(17f, 8f)
                moveTo(14f, 17f)
                lineTo(17f, 20f)
                lineTo(20f, 17f)
            }
        }
    }

    // 50. Rapido-style Moto Bike & Auto Rickshaw
    val MotoBike: ImageVector by lazy {
        icon("MotoBike") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Rear & front wheels
                moveTo(6f, 14f)
                curveTo(7.9f, 14f, 9.5f, 15.6f, 9.5f, 17.5f)
                curveTo(9.5f, 19.4f, 7.9f, 21f, 6f, 21f)
                curveTo(4.1f, 21f, 2.5f, 19.4f, 2.5f, 17.5f)
                curveTo(2.5f, 15.6f, 4.1f, 14f, 6f, 14f)
                close()
                moveTo(18f, 14f)
                curveTo(19.9f, 14f, 21.5f, 15.6f, 21.5f, 17.5f)
                curveTo(21.5f, 19.4f, 19.9f, 21f, 18f, 21f)
                curveTo(16.1f, 21f, 14.5f, 19.4f, 14.5f, 17.5f)
                curveTo(14.5f, 15.6f, 16.1f, 14f, 18f, 14f)
                close()
                // Bike frame & handlebar
                moveTo(6f, 17.5f)
                lineTo(10.5f, 12f)
                lineTo(15f, 12f)
                lineTo(18f, 17.5f)
                moveTo(13.5f, 8f)
                lineTo(16.5f, 8f)
                lineTo(15f, 12f)
                moveTo(6.5f, 10.5f)
                lineTo(11f, 10.5f)
            }
        }
    }
}
