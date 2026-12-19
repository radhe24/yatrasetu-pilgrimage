package com.yatrasetu.app.ui.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.domain.model.AppLanguage
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.i18n.LocalAppStrings
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.ApricotCircleTint
import com.yatrasetu.app.ui.theme.AzureTeal
import com.yatrasetu.app.ui.theme.AzureTint
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.RoyalViolet
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.SacredSaffron
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VioletTint
import kotlinx.coroutines.launch

private data class GuideSlide(
    val badge: String,
    val title: String,
    val description: String,
    val highlights: List<Pair<ImageVector, String>>,
    val accent: Color,
    val accentBg: Color,
    val imageUrl: String
)

private val OnboardingSlides = listOf(
    GuideSlide(
        badge = "LIVE TEMPLE TELEMETRY",
        title = "Real-Time Crowd & Darshan Slots",
        description = "Check live queue wait times powered by shrine CCTV & admin telemetry, and book verified entry slots in seconds.",
        highlights = listOf(
            PilgrimIcons.DarshanPassTicket to "Admin-synced darshan slots & live seat counts",
            PilgrimIcons.CrowdDevotees to "Low, Medium & High crowd alerts before you travel",
            PilgrimIcons.VerifiedSeal to "Scannable QR pass unlocked after checkout"
        ),
        accent = SacredSaffron,
        accentBg = ApricotCircleTint,
        imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d9/Tirumala_Venkateswara_temple_entrance_09062015.JPG/960px-Tirumala_Venkateswara_temple_entrance_09062015.JPG"
    ),
    GuideSlide(
        badge = "ALL-IN-ONE TRAVEL",
        title = "Trains, Flights, Hotels & Rides",
        description = "Book every part of your journey from one clean app — intercity rail, buses, flights, stays, and local rides.",
        highlights = listOf(
            PilgrimIcons.YatraRathTaxi to "Instant Bike Moto, Auto & Cab rides with live OTP",
            PilgrimIcons.PilgrimTrain to "Express Trains, Flights & Volvo Bus bookings",
            PilgrimIcons.DharamshalaStay to "Verified Trust Dharamshalas & city hotels"
        ),
        accent = AzureTeal,
        accentBg = AzureTint,
        imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/f/ff/Shri_Kashi_Vishwanath_Temple.jpg/960px-Shri_Kashi_Vishwanath_Temple.jpg"
    ),
    GuideSlide(
        badge = "TRIP PLANNER & CART",
        title = "Plan, Customize & Pay Together",
        description = "Build or optimize a multi-day itinerary, drag & reorder stops, add all bookings to your Cart, and check out with a 5-min UPI timer.",
        highlights = listOf(
            PilgrimIcons.DharmaCompass to "Drag-and-drop itinerary planner with live budget bar",
            PilgrimIcons.UpiWallet to "Combined Booking Cart & Traveller preference check",
            PilgrimIcons.CommunitySangha to "Live Pilgrim Community & 1-tap SOS support"
        ),
        accent = RoyalViolet,
        accentBg = VioletTint,
        imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c4/Shri_Ram_Janambhoomi_Mandir%2C_Ayodhya.jpg/960px-Shri_Ram_Janambhoomi_Mandir%2C_Ayodhya.jpg"
    ),
    GuideSlide(
        badge = "NAMASTE · READY TO BEGIN",
        title = "Choose Your Language & Sign In",
        description = "Personalize your Pilgrim experience in English, Telugu, Hindi, or Tamil, then sign in securely to sync trips across devices.",
        highlights = listOf(
            PilgrimIcons.GlobeLanguage to "Switch languages anytime inside your Profile",
            PilgrimIcons.SeniorAccessibility to "Senior Citizen Priority & Large Text support"
        ),
        accent = SacredForestJade,
        accentBg = JadeTint,
        imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/94/The_Golden_Temple_of_Amritsar_7.jpg/960px-The_Golden_Temple_of_Amritsar_7.jpg"
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeSplashScreen(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onContinue: () -> Unit
) {
    val s = LocalAppStrings.current
    val pagerState = rememberPagerState(pageCount = { OnboardingSlides.size })
    val scope = rememberCoroutineScope()
    val isLastSlide = pagerState.currentPage == OnboardingSlides.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Brand Row + Skip Action
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFAF6ED),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(40.dp)
                ) {
                    PilgrimIcon(
                        imageVector = PilgrimIcons.SacredLotusLogo,
                        contentDescription = "Pilgrim Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                    )
                }
                Column {
                    Text(
                        text = s.appName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${pagerState.currentPage + 1} / ${OnboardingSlides.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!isLastSlide) {
                TextButton(onClick = onContinue) {
                    Text(
                        text = s.skipLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Swipeable Slides Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            val slide = OnboardingSlides[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Shrine Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        TemplePhotoBanner(
                            imageUrl = slide.imageUrl,
                            contentDescription = slide.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            CharcoalInk.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = slide.accentBg,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = slide.badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = slide.accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = PureAlabaster,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        )
                    }
                }

                // Feature Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = slide.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        slide.highlights.forEach { (icon, text) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = slide.accentBg,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        PilgrimIcon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = slide.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Language Selection on Final Slide
                        if (page == OnboardingSlides.lastIndex) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = s.preferredLanguageLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppLanguage.entries.forEach { lang ->
                                    val selected = lang == selectedLanguage
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onLanguageSelected(lang) },
                                        label = {
                                            Text(
                                                text = lang.nativeLabel,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TerracottaTint,
                                            selectedLabelColor = MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Slide Indicator Dots + Navigation CTA
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OnboardingSlides.indices.forEach { idx ->
                    val active = pagerState.currentPage == idx
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 24.dp else 8.dp,
                        label = "dotWidth"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (active) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            Button(
                onClick = {
                    if (isLastSlide) {
                        onContinue()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
            ) {
                Text(
                    text = if (isLastSlide) "${s.getStarted} →" else "${s.nextLabel} →",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
