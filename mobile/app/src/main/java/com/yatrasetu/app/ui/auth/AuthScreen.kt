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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.BurnishedBrassGold
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.WarmLimestone
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.WarmSlate

private val HomeStationPresets = listOf(
    "Visakhapatnam (VSKP)",
    "Hyderabad (HYB)",
    "New Delhi (NDLS)",
    "Chennai (MAS)",
    "Bengaluru (BLR)"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onToggleMode: (Boolean) -> Unit,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onHomeStationChange: (String) -> Unit,
    onSubmitCredentials: () -> Unit,
    onInstantDemoSignIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmSandstoneIvory)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(50),
                color = BrassTint,
                border = BorderStroke(1.dp, BurnishedBrassGold.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "PILGRIM ACCOUNT",
                    style = MaterialTheme.typography.labelMedium,
                    color = CharcoalInk,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Text(
                text = if (uiState.isSignUpMode) "Create Pilgrim Profile" else "Welcome back to YatraSetu",
                style = MaterialTheme.typography.displayMedium,
                color = CharcoalInk
            )
            Text(
                text = "Sign in to sync your darshan passes, co-travelers, and AI circuits across devices.",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmSlate
            )
        }

        // Instant Demo Sign-In Card for quick testing / senior ease
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = PureAlabaster,
            border = BorderStroke(1.dp, BurnishedBrassGold.copy(alpha = 0.6f)),
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = DeepTempleTerracotta,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Instant Demo Pilgrim Access",
                        style = MaterialTheme.typography.titleMedium,
                        color = CharcoalInk
                    )
                }
                Text(
                    text = "Explore live crowd telemetry, standalone bookings, and the AWS AI Yatra Planner immediately with a pre-configured profile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmSlate
                )
                OutlinedButton(
                    onClick = onInstantDemoSignIn,
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SacredForestJade),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SacredForestJade),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                ) {
                    Text(
                        text = "Continue with Instant Demo Sign-In",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Mode Switcher
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = WarmLimestone,
            border = BorderStroke(1.dp, HairlineWarmStone),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(false to "Sign In", true to "Create Account").forEach { (isSignUp, label) ->
                    val selected = uiState.isSignUpMode == isSignUp
                    Surface(
                        onClick = { onToggleMode(isSignUp) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) PureAlabaster else WarmLimestone,
                        border = if (selected) BorderStroke(1.dp, HairlineWarmStone) else null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) DeepTempleTerracotta else WarmSlate,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Credentials Form
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = PureAlabaster,
            border = BorderStroke(1.dp, HairlineWarmStone),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepTempleTerracotta,
                    unfocusedBorderColor = HairlineWarmStone,
                    focusedLabelColor = DeepTempleTerracotta,
                    cursorColor = DeepTempleTerracotta
                )

                if (uiState.isSignUpMode) {
                    OutlinedTextField(
                        value = uiState.fullName,
                        onValueChange = onFullNameChange,
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    label = { Text("Password (6+ chars)") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Train,
                            contentDescription = null,
                            tint = WarmSlate,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Home Railway / Departure Hub",
                            style = MaterialTheme.typography.labelLarge,
                            color = CharcoalInk
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeStationPresets.forEach { station ->
                            val selected = uiState.homeStation == station
                            FilterChip(
                                selected = selected,
                                onClick = { onHomeStationChange(station) },
                                label = {
                                    Text(
                                        text = station,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = WarmSandstoneIvory,
                                    selectedContainerColor = TerracottaTint,
                                    selectedLabelColor = DeepTempleTerracotta
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = HairlineWarmStone,
                                    selectedBorderColor = DeepTempleTerracotta
                                ),
                                modifier = Modifier.heightIn(min = 40.dp)
                            )
                        }
                    }
                }

                if (uiState.errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CrimsonTint,
                        border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = VermilionCrimson,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = onSubmitCredentials,
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepTempleTerracotta,
                        contentColor = PureAlabaster
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = PureAlabaster,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = if (uiState.isSignUpMode) "Create Account & Enter" else "Sign In with Email",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                HorizontalDivider(color = HairlineWarmStone)

                TextButton(
                    onClick = { onToggleMode(!uiState.isSignUpMode) },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (uiState.isSignUpMode) {
                            "Already have an account? Sign In"
                        } else {
                            "New pilgrim? Create an Account"
                        },
                        color = DeepTempleTerracotta,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
