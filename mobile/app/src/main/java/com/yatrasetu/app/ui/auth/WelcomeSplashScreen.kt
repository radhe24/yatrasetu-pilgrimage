package com.yatrasetu.app.ui.auth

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yatrasetu.app.domain.model.AppLanguage
import com.yatrasetu.app.ui.components.TemplePhotoBanner
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.WarmSlate

private const val SPLASH_HERO_TIRUPATI =
    "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d9/Tirumala_Venkateswara_temple_entrance_09062015.JPG/960px-Tirumala_Venkateswara_temple_entrance_09062015.JPG"
private const val SPLASH_MINI_KASHI =
    "https://upload.wikimedia.org/wikipedia/commons/thumb/f/ff/Shri_Kashi_Vishwanath_Temple.jpg/960px-Shri_Kashi_Vishwanath_Temple.jpg"
private const val SPLASH_MINI_AYODHYA =
    "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c4/Shri_Ram_Janambhoomi_Mandir%2C_Ayodhya.jpg/960px-Shri_Ram_Janambhoomi_Mandir%2C_Ayodhya.jpg"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeSplashScreen(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onContinue: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        WarmSandstoneIvory,
                        TerracottaTint.copy(alpha = 0.65f),
                        WarmSandstoneIvory
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Sleek Elevated Photographic Temple Showcase Card
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = PureAlabaster,
                    border = BorderStroke(1.dp, HairlineWarmStone),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        TemplePhotoBanner(
                            imageUrl = SPLASH_HERO_TIRUPATI,
                            contentDescription = "Sacred Temples of India",
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.12f),
                                            Color.Transparent,
                                            CharcoalInk.copy(alpha = 0.82f)
                                        )
                                    )
                                )
                        )

                        // Floating Mini Shrine Thumbnails Top-Right
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, PureAlabaster),
                                shadowElevation = 3.dp,
                                modifier = Modifier.size(42.dp)
                            ) {
                                TemplePhotoBanner(
                                    imageUrl = SPLASH_MINI_KASHI,
                                    contentDescription = "Kashi Vishwanath",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, PureAlabaster),
                                shadowElevation = 3.dp,
                                modifier = Modifier.size(42.dp)
                            ) {
                                TemplePhotoBanner(
                                    imageUrl = SPLASH_MINI_AYODHYA,
                                    contentDescription = "Ayodhya Mandir",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }

                        // Bottom Scrim Caption
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "10+ SACRED DESTINATIONS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BurnishedBrassGold,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = "Tirupati · Kashi · Ayodhya · Madurai",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureAlabaster
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = BrassTint,
                    border = BorderStroke(1.dp, BurnishedBrassGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = DeepTempleTerracotta,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${selectedLanguage.greeting} · SACRED PILGRIMAGE COMPANION",
                            style = MaterialTheme.typography.labelMedium,
                            color = CharcoalInk,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "YatraSetu",
                    style = MaterialTheme.typography.displayLarge,
                    color = CharcoalInk,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Calm, budget-smart pilgrimage planning with live temple crowd intelligence and offline darshan passes.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = WarmSlate,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CHOOSE PREFERRED LANGUAGE",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmSlate,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AppLanguage.entries.forEach { language ->
                        val isSelected = language == selectedLanguage
                        FilterChip(
                            selected = isSelected,
                            onClick = { onLanguageSelected(language) },
                            label = {
                                Text(
                                    text = language.nativeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = PureAlabaster,
                                labelColor = CharcoalInk,
                                selectedContainerColor = TerracottaTint,
                                selectedLabelColor = DeepTempleTerracotta
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = HairlineWarmStone,
                                selectedBorderColor = DeepTempleTerracotta
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepTempleTerracotta,
                        contentColor = PureAlabaster
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Begin Your Yatra",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureAlabaster
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
