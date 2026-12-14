package com.yatrasetu.app.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yatrasetu.app.data.repository.UserSession
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.ui.components.LiveCrowdPulseBadge
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.BrassTint
import com.yatrasetu.app.ui.theme.CharcoalInk
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.DeepTempleTerracotta
import com.yatrasetu.app.ui.theme.HairlineWarmStone
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureAlabaster
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.TerracottaTint
import com.yatrasetu.app.ui.theme.VermilionCrimson
import com.yatrasetu.app.ui.theme.WarmSandstoneIvory
import com.yatrasetu.app.ui.theme.WarmSlate

@Composable
fun ProfileSheet(
    userSession: UserSession,
    uiState: ProfileUiState,
    onBack: () -> Unit,
    onAddCoTraveler: (String, Int) -> Unit,
    onRemoveCoTraveler: (Int) -> Unit,
    onSaveLambdaUrl: (String) -> Unit,
    onResetLambdaUrl: () -> Unit,
    onSeedFirestore: () -> Unit,
    onSimulateCrowd: (Temple, String) -> Unit,
    onSignOut: () -> Unit
) {
    var travelerName by remember { mutableStateOf("") }
    var travelerAge by remember { mutableStateOf("") }
    var endpointDraft by remember { mutableStateOf(uiState.lambdaEndpointUrl) }
    var simTempleId by remember { mutableStateOf("tirupati") }

    LaunchedEffect(uiState.lambdaEndpointUrl) {
        endpointDraft = uiState.lambdaEndpointUrl
    }

    LaunchedEffect(uiState.temples) {
        if (uiState.temples.isNotEmpty() && uiState.temples.none { it.id == simTempleId }) {
            simTempleId = uiState.temples.first().id
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmSandstoneIvory)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    color = PureAlabaster,
                    border = BorderStroke(1.dp, HairlineWarmStone),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = CharcoalInk,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Column {
                    Text(
                        text = userSession.name.ifBlank { "Pilgrim Profile" },
                        style = MaterialTheme.typography.headlineLarge,
                        color = CharcoalInk
                    )
                    Text(
                        text = "${userSession.email} · ${userSession.homeStation}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmSlate
                    )
                }
            }
        }

        if (uiState.feedbackMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = JadeTint,
                    border = BorderStroke(1.dp, SacredForestJade.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.feedbackMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SacredForestJade,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // Co-Travelers CRUD (Firestore users/{uid})
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Co-Travelers & Senior Companions", style = MaterialTheme.typography.titleMedium)

                    uiState.userProfile.coTravelers.forEachIndexed { idx, ct ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = WarmSandstoneIvory,
                            border = BorderStroke(1.dp, HairlineWarmStone),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${ct.name} (${ct.age} yrs)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CharcoalInk
                                    )
                                    Text(
                                        text = if (ct.isSenior) "Senior Priority Eligible" else "Adult Pilgrim",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (ct.isSenior) SacredForestJade else WarmSlate
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveCoTraveler(idx) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = VermilionCrimson)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = travelerName,
                            onValueChange = { travelerName = it },
                            label = { Text("Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1.6f)
                        )
                        OutlinedTextField(
                            value = travelerAge,
                            onValueChange = { travelerAge = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val ageInt = travelerAge.toIntOrNull() ?: 35
                            if (travelerName.isNotBlank()) {
                                onAddCoTraveler(travelerName, ageInt)
                                travelerName = ""
                                travelerAge = ""
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Co-Traveler")
                    }
                }
            }
        }

        // Firestore Catalog Seeder
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Firestore Catalog & Demo Controls", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = onSeedFirestore,
                        enabled = !uiState.isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepTempleTerracotta),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                    ) {
                        if (uiState.isBusy) {
                            CircularProgressIndicator(
                                color = PureAlabaster,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Seeding Firestore...")
                        } else {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Seed / Reset Firestore Catalog & Crowd Data")
                        }
                    }

                    // Live Edge-AI Crowd Simulator
                    if (uiState.temples.isNotEmpty()) {
                        val selectedTemple = uiState.temples.firstOrNull { it.id == simTempleId } ?: uiState.temples.first()
                        val liveCrowd = uiState.liveCrowdMap[selectedTemple.id]

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Sensors, contentDescription = null, tint = SacredForestJade)
                            Text(
                                text = "Live Crowd Camera Simulator",
                                style = MaterialTheme.typography.titleMedium,
                                color = CharcoalInk
                            )
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.temples, key = { "sim_${it.id}" }) { t ->
                                val selected = t.id == selectedTemple.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { simTempleId = t.id },
                                    label = { Text(t.city) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TerracottaTint,
                                        selectedLabelColor = DeepTempleTerracotta
                                    ),
                                    modifier = Modifier.heightIn(min = 42.dp)
                                )
                            }
                        }

                        LiveCrowdPulseBadge(liveCrowd = liveCrowd)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { onSimulateCrowd(selectedTemple, "LOW") },
                                shape = RoundedCornerShape(12.dp),
                                color = JadeTint,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("LOW", color = SacredForestJade, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                onClick = { onSimulateCrowd(selectedTemple, "MODERATE") },
                                shape = RoundedCornerShape(12.dp),
                                color = AmberTint,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("MODERATE", color = MarigoldAmber, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                onClick = { onSimulateCrowd(selectedTemple, "HEAVY") },
                                shape = RoundedCornerShape(12.dp),
                                color = CrimsonTint,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("HEAVY", color = VermilionCrimson, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // AWS Lambda Endpoint URL Override
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureAlabaster,
                border = BorderStroke(1.dp, HairlineWarmStone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(shape = RoundedCornerShape(50), color = BrassTint) {
                        Text(
                            text = "AWS LAMBDA OPTIMIZER ENDPOINT",
                            style = MaterialTheme.typography.labelMedium,
                            color = CharcoalInk,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    OutlinedTextField(
                        value = endpointDraft,
                        onValueChange = { endpointDraft = it },
                        label = { Text("Endpoint URL") },
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = onResetLambdaUrl,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Reset Default", color = WarmSlate)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Button(
                            onClick = { onSaveLambdaUrl(endpointDraft) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CharcoalInk),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Save URL")
                        }
                    }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VermilionCrimson),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Text("Sign Out")
            }
        }
    }
}
