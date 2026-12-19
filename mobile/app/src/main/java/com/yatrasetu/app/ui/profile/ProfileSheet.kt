package com.yatrasetu.app.ui.profile

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.yatrasetu.app.data.repository.UserSession
import com.yatrasetu.app.domain.model.AppLanguage
import com.yatrasetu.app.domain.model.RolePermissions
import com.yatrasetu.app.domain.model.Temple
import com.yatrasetu.app.domain.model.TripRecord
import com.yatrasetu.app.ui.components.LiveCrowdPulseBadge
import com.yatrasetu.app.ui.components.UpiRedirectSection
import com.yatrasetu.app.ui.components.YatraImageLoader
import com.yatrasetu.app.ui.i18n.LocalAppStrings
import com.yatrasetu.app.ui.i18n.tr
import com.yatrasetu.app.ui.icons.PilgrimIcon
import com.yatrasetu.app.ui.icons.PilgrimIcons
import com.yatrasetu.app.ui.theme.AmberTint
import com.yatrasetu.app.ui.theme.CrimsonTint
import com.yatrasetu.app.ui.theme.JadeTint
import com.yatrasetu.app.ui.theme.MarigoldAmber
import com.yatrasetu.app.ui.theme.PureWhite
import com.yatrasetu.app.ui.theme.SacredForestJade
import com.yatrasetu.app.ui.theme.VermilionCrimson

private enum class ProfileDialogType {
    PERSONAL_INFO,
    VERIFIED_DOCS,
    LANGUAGE,
    SAVED_TRIPS,
    PAYMENTS,
    CLOUD_DATA,
    FAQS,
    FEEDBACK
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSheet(
    userSession: UserSession,
    uiState: ProfileUiState,
    onSetDarkMode: (Boolean) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetAccessibility: (Boolean) -> Unit,
    onSetIncognitoMode: (Boolean) -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdatePersonalInfo: (
        name: String,
        email: String,
        phoneNumber: String,
        age: Int,
        emergencyContact: String,
        homeStation: String
    ) -> Unit,
    onUpdateVerifiedId: (String) -> Unit,
    onAddCoTraveler: (String, Int) -> Unit,
    onRemoveCoTraveler: (Int) -> Unit,
    onSaveLambdaUrl: (String) -> Unit,
    onResetLambdaUrl: () -> Unit,
    onSeedFirestore: () -> Unit,
    onSimulateCrowd: (Temple, String) -> Unit,
    onSendFeedback: (String) -> Unit,
    onClearFeedback: () -> Unit,
    onOpenTripPlanner: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    var activeDialog by remember { mutableStateOf<ProfileDialogType?>(null) }
    val isIncognito = uiState.uiSettings.incognitoModeEnabled
    val rawName = uiState.userProfile.name.takeIf { it.isNotBlank() && it != "Pilgrim" }
        ?: userSession.name.ifBlank { "Pilgrim Devotee" }
    val displayName = RolePermissions.anonymizeIdentity(userSession.uid, rawName, isIncognito)
    val rawEmail = uiState.userProfile.email.ifBlank { userSession.email.ifBlank { "pilgrim@yatrasetu.in" } }
    val displayEmail = RolePermissions.maskEmail(rawEmail, isIncognito)
    val displayPhoto = uiState.userProfile.photoUrl.ifBlank { userSession.photoUrl }
    val displayPhone = uiState.userProfile.phoneNumber.ifBlank { userSession.phoneNumber }
    val displayAge = uiState.userProfile.age
    val displayEmergency = uiState.userProfile.emergencyContact
    val displayStation = uiState.userProfile.homeStation.ifBlank { userSession.homeStation }

    when (activeDialog) {
        ProfileDialogType.PERSONAL_INFO -> PersonalInfoDialog(
            initialName = displayName,
            initialEmail = displayEmail,
            initialPhone = displayPhone,
            initialAge = if (displayAge > 0) displayAge.toString() else "",
            initialEmergency = displayEmergency,
            initialStation = displayStation,
            uiState = uiState,
            onSaveProfile = { n, e, ph, ag, em, st ->
                onUpdatePersonalInfo(n, e, ph, ag, em, st)
                activeDialog = null
            },
            onAddCoTraveler = onAddCoTraveler,
            onRemoveCoTraveler = onRemoveCoTraveler,
            onDismiss = { activeDialog = null }
        )
        ProfileDialogType.VERIFIED_DOCS -> VerifiedDocumentsDialog(
            initialLabel = uiState.uiSettings.verifiedIdLabel,
            coTravelersCount = uiState.userProfile.coTravelers.size,
            onSave = { label ->
                onUpdateVerifiedId(label)
                activeDialog = null
            },
            onDismiss = { activeDialog = null }
        )
        ProfileDialogType.LANGUAGE -> LanguagePickerDialog(
            currentLanguage = uiState.language,
            onSelect = { lang ->
                onSelectLanguage(lang)
                activeDialog = null
            },
            onDismiss = { activeDialog = null }
        )
        ProfileDialogType.SAVED_TRIPS -> SavedTripsDialog(
            savedTrips = uiState.savedTrips,
            onOpenPlanner = {
                activeDialog = null
                onOpenTripPlanner()
            },
            onDismiss = { activeDialog = null }
        )
        ProfileDialogType.PAYMENTS -> PaymentMethodsDialog(
            onDismiss = { activeDialog = null }
        )
        ProfileDialogType.CLOUD_DATA -> CloudControlsDialog(
            uiState = uiState,
            displayName = displayName,
            displayEmail = displayEmail,
            displayPhone = displayPhone,
            displayAge = displayAge,
            displayEmergency = displayEmergency,
            displayStation = displayStation,
            onSaveLambdaUrl = onSaveLambdaUrl,
            onResetLambdaUrl = onResetLambdaUrl,
            onSeedFirestore = onSeedFirestore,
            onSimulateCrowd = onSimulateCrowd,
            onDismiss = { activeDialog = null }
        )
        ProfileDialogType.FAQS -> FaqsDialog(onDismiss = { activeDialog = null })
        ProfileDialogType.FEEDBACK -> FeedbackDialog(
            onSubmit = { msg ->
                onSendFeedback(msg)
                activeDialog = null
            },
            onDismiss = { activeDialog = null }
        )
        null -> Unit
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Centered Avatar (Google photo if present), Name, Email & Quick Profile Pills
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { activeDialog = ProfileDialogType.PERSONAL_INFO },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(90.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (displayPhoto.isNotBlank()) {
                            SubcomposeAsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(displayPhoto)
                                    .crossfade(true)
                                    .build(),
                                imageLoader = YatraImageLoader.get(context),
                                contentDescription = "$displayName profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                loading = {
                                    PilgrimIcon(
                                        imageVector = PilgrimIcons.PilgrimProfile,
                                        contentDescription = "Profile avatar",
                                        tint = PureWhite,
                                        modifier = Modifier.size(64.dp)
                                    )
                                },
                                error = {
                                    PilgrimIcon(
                                        imageVector = PilgrimIcons.PilgrimProfile,
                                        contentDescription = "Profile avatar",
                                        tint = PureWhite,
                                        modifier = Modifier.size(64.dp)
                                    )
                                }
                            )
                        } else {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.PilgrimProfile,
                                contentDescription = "Profile avatar",
                                tint = PureWhite,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = displayEmail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    ProfileMetaPill(
                        text = if (displayPhone.isNotBlank()) displayPhone else "+ Add Phone",
                        highlighted = displayPhone.isNotBlank(),
                        onClick = { activeDialog = ProfileDialogType.PERSONAL_INFO }
                    )
                    ProfileMetaPill(
                        text = when {
                            displayAge >= 60 -> "Age $displayAge · Senior Priority"
                            displayAge > 0 -> "Age $displayAge yrs"
                            else -> "+ Add Age"
                        },
                        highlighted = displayAge > 0,
                        onClick = { activeDialog = ProfileDialogType.PERSONAL_INFO }
                    )
                    ProfileMetaPill(
                        text = displayStation.substringBefore(" ("),
                        highlighted = true,
                        onClick = { activeDialog = ProfileDialogType.PERSONAL_INFO }
                    )
                }
            }
        }

        if (uiState.feedbackMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = JadeTint.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SacredForestJade.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.feedbackMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SacredForestJade,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onClearFeedback,
                            modifier = Modifier.size(32.dp)
                        ) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.CloseCross,
                                contentDescription = "Dismiss",
                                tint = SacredForestJade,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. App Settings Card
        item {
            ProfileSectionCard(title = tr("App Settings")) {
                ProfileSwitchRow(
                    icon = PilgrimIcons.TempleBell,
                    label = s.notificationsTitle,
                    checked = uiState.uiSettings.notificationsEnabled,
                    onCheckedChange = onSetNotifications
                )
                ProfileDivider()
                ProfileSwitchRow(
                    icon = PilgrimIcons.DiyaMoonDarkMode,
                    label = s.darkModeTitle,
                    checked = uiState.uiSettings.darkModeEnabled,
                    onCheckedChange = onSetDarkMode
                )
                ProfileDivider()
                ProfileSwitchRow(
                    icon = PilgrimIcons.SeniorAccessibility,
                    label = s.elderlyModeTitle,
                    checked = uiState.uiSettings.accessibilityLargeText,
                    onCheckedChange = onSetAccessibility
                )
            }
        }

        // 3. Account Card
        item {
            ProfileSectionCard(title = tr("Account")) {
                ProfileNavRow(
                    icon = PilgrimIcons.PilgrimProfile,
                    label = tr("Manage Personal Info"),
                    onClick = { activeDialog = ProfileDialogType.PERSONAL_INFO }
                )
                ProfileDivider()
                ProfileNavRow(
                    icon = PilgrimIcons.VerifiedSeal,
                    label = tr("Verified Documents"),
                    onClick = { activeDialog = ProfileDialogType.VERIFIED_DOCS }
                )
                ProfileDivider()
                ProfileNavRow(
                    icon = PilgrimIcons.GlobeLanguage,
                    label = "${s.languageSettingTitle} (${uiState.language.nativeLabel})",
                    onClick = { activeDialog = ProfileDialogType.LANGUAGE }
                )
            }
        }

        // 4. Data & Payments Card
        item {
            ProfileSectionCard(title = tr("Data & Payments")) {
                ProfileNavRow(
                    icon = PilgrimIcons.HeartDiya,
                    label = tr("Saved Trips & Favorites"),
                    onClick = { activeDialog = ProfileDialogType.SAVED_TRIPS }
                )
                ProfileDivider()
                ProfileNavRow(
                    icon = PilgrimIcons.UpiWallet,
                    label = tr("Payment Methods"),
                    onClick = { activeDialog = ProfileDialogType.PAYMENTS }
                )
                ProfileDivider()
                ProfileNavRow(
                    icon = PilgrimIcons.CloudDataExport,
                    label = tr("Export or Delete Data"),
                    onClick = { activeDialog = ProfileDialogType.CLOUD_DATA }
                )
            }
        }

        // 5. Support & Role-Based Privacy Protection Card (R4)
        item {
            ProfileSectionCard(title = s.privacyNoticeTitle) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val currentRole = RolePermissions.normalizeRole(uiState.userProfile.role)
                    val canViewTelemetry = RolePermissions.canViewAdminTelemetry(currentRole)
                    val canExport = RolePermissions.canExportPresenceData(currentRole)

                    // Incognito Identity Shield Toggle (Protects Pilgrim Identity)
                    ProfileSwitchRow(
                        icon = PilgrimIcons.SafetyAdvisory,
                        label = tr("Incognito Identity Shield"),
                        checked = isIncognito,
                        onCheckedChange = onSetIncognitoMode
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isIncognito) JadeTint else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isIncognito) {
                                    "Incognito Active · Public & Presence Alias: $displayName"
                                } else {
                                    "Standard Identity · Showing: $displayName"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isIncognito) SacredForestJade else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isIncognito) {
                                    "Your real name, email, phone & photo are hidden from crowd telemetry, community posts, and help logs."
                                } else {
                                    "Enable Incognito Shield to browse, request help, and check crowd status anonymously."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (canViewTelemetry) AmberTint else JadeTint
                        ) {
                            Text(
                                text = when (currentRole) {
                                    "TEMPLE_ADMIN" -> s.roleAdminLabel
                                    "SECURITY_STAFF" -> "${tr("Role")}: SECURITY_STAFF"
                                    else -> s.rolePilgrimLabel
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (canViewTelemetry) MarigoldAmber else SacredForestJade,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = if (canViewTelemetry) tr("Admin Telemetry Unlocked") else tr("Standard Pilgrim View"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = s.privacyNoticeBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (canViewTelemetry) {
                                    "Aggregate Gate Telemetry (${uiState.temples.size} shrines · Zero PII)"
                                } else {
                                    "Admin Gate Telemetry & Alert Controls: Locked (Requires TEMPLE_ADMIN or SECURITY_STAFF)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (canViewTelemetry) SacredForestJade else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (canViewTelemetry) {
                                uiState.temples.take(3).forEach { temple ->
                                    val crowd = uiState.liveCrowdMap[temple.id]
                                    val status = crowd?.status ?: "LOW"
                                    val wait = crowd?.waitMins ?: 15
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = temple.name.substringBefore(" "),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "$status · ${wait}m wait (Anonymous)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = if (canExport) {
                                        "Export Permission: Aggregate counts only (PII fields stripped)"
                                    } else {
                                        "Export Permission: Disabled for SECURITY_STAFF"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Support Card
        item {
            ProfileSectionCard(title = tr("Support")) {
                ProfileNavRow(
                    icon = PilgrimIcons.FaqHelp,
                    label = tr("FAQs & Help Center"),
                    onClick = { activeDialog = ProfileDialogType.FAQS }
                )
                ProfileDivider()
                ProfileNavRow(
                    icon = PilgrimIcons.FeedbackScroll,
                    label = tr("Send Feedback"),
                    onClick = { activeDialog = ProfileDialogType.FEEDBACK }
                )
            }
        }

        // 6. Logout Outlined Button (Image 6)
        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VermilionCrimson.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VermilionCrimson),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
            ) {
                PilgrimIcon(
                    imageVector = PilgrimIcons.LogoutDoor,
                    contentDescription = null,
                    tint = VermilionCrimson,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = s.signOutLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ProfileSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
            content()
        }
    }
}

@Composable
private fun ProfileNavRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PilgrimIcon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(23.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        PilgrimIcon(
            imageVector = PilgrimIcons.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ProfileSwitchRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = if (icon == PilgrimIcons.DiyaMoonDarkMode) Color.White else Color.Transparent,
            modifier = Modifier.size(24.dp)
        ) {
            PilgrimIcon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(23.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun ProfileDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun ProfileMetaPill(
    text: String,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (highlighted) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(
            1.dp,
            if (highlighted) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (highlighted) FontWeight.Medium else FontWeight.Bold,
            color = if (highlighted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun PersonalInfoDialog(
    initialName: String,
    initialEmail: String,
    initialPhone: String,
    initialAge: String,
    initialEmergency: String,
    initialStation: String,
    uiState: ProfileUiState,
    onSaveProfile: (
        name: String,
        email: String,
        phoneNumber: String,
        age: Int,
        emergencyContact: String,
        homeStation: String
    ) -> Unit,
    onAddCoTraveler: (String, Int) -> Unit,
    onRemoveCoTraveler: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var phone by remember { mutableStateOf(initialPhone) }
    var ageText by remember { mutableStateOf(initialAge) }
    var emergency by remember { mutableStateOf(initialEmergency) }
    var station by remember { mutableStateOf(initialStation) }
    var travelerName by remember { mutableStateOf("") }
    var travelerAge by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Manage Personal Info", style = MaterialTheme.typography.headlineMedium)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.take(15) },
                        label = { Text("Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1.7f)
                    )
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }
                OutlinedTextField(
                    value = emergency,
                    onValueChange = { emergency = it },
                    label = { Text("Emergency Contact (Name / Phone)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = station,
                    onValueChange = { station = it },
                    label = { Text("Home Station Hub") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Co-Travelers & Seniors", style = MaterialTheme.typography.titleMedium)

                uiState.userProfile.coTravelers.forEachIndexed { idx, ct ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${ct.name} (${ct.age} yrs)", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = if (ct.isSenior) "Senior Priority Eligible" else "Adult Pilgrim",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (ct.isSenior) SacredForestJade else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onRemoveCoTraveler(idx) }) {
                            PilgrimIcon(
                                imageVector = PilgrimIcons.RemoveCircle,
                                contentDescription = "Remove",
                                tint = VermilionCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = travelerName,
                        onValueChange = { travelerName = it },
                        label = { Text("Co-traveler") },
                        singleLine = true,
                        modifier = Modifier.weight(1.5f)
                    )
                    OutlinedTextField(
                        value = travelerAge,
                        onValueChange = { travelerAge = it.filter(Char::isDigit).take(3) },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                OutlinedButton(
                    onClick = {
                        if (travelerName.isNotBlank()) {
                            onAddCoTraveler(travelerName, travelerAge.toIntOrNull() ?: 35)
                            travelerName = ""
                            travelerAge = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Co-Traveler")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSaveProfile(
                                name,
                                email,
                                phone,
                                ageText.toIntOrNull() ?: 0,
                                emergency,
                                station
                            )
                        }
                    ) {
                        Text("Save to Cloud")
                    }
                }
            }
        }
    }
}

@Composable
private fun VerifiedDocumentsDialog(
    initialLabel: String,
    coTravelersCount: Int,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var docLabel by remember { mutableStateOf(initialLabel) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Verified Documents", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Stored securely on device for temple darshan & senior queue verification ($coTravelersCount co-travelers linked).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = docLabel,
                    onValueChange = { docLabel = it },
                    label = { Text("Primary ID Reference") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Close") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { onSave(docLabel) }) { Text("Save ID") }
                }
            }
        }
    }
}

@Composable
private fun LanguagePickerDialog(
    currentLanguage: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(LocalAppStrings.current.chooseLanguageTitle, style = MaterialTheme.typography.headlineMedium)
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == currentLanguage
                    Surface(
                        onClick = { onSelect(lang) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${lang.nativeLabel} (${lang.greeting})",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (selected) {
                                PilgrimIcon(
                                    imageVector = PilgrimIcons.CheckMark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun SavedTripsDialog(
    savedTrips: List<TripRecord>,
    onOpenPlanner: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Saved Cloud Trips (${savedTrips.size})", style = MaterialTheme.typography.headlineMedium)
                if (savedTrips.isEmpty()) {
                    Text(
                        text = "No trips saved yet. Open Trip Planner and tap Save to sync your itinerary to Firestore.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    savedTrips.take(4).forEach { trip ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${trip.originCity} → ${trip.optimizedRouteOrder.joinToString(" → ").ifBlank { trip.templeIds.joinToString(" → ") }}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${trip.recommendedDates} · Est. ₹${trip.totalEstimatedInr}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SacredForestJade
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Close") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onOpenPlanner) { Text("Open Planner") }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodsDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Payment Methods (UPI Apps)", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Direct redirect to PhonePe, Google Pay, Paytm, BHIM, or any installed UPI app without entering VPA.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                UpiRedirectSection(amountInr = 0)
                Button(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Done")
                }
            }
        }
    }
}

@Composable
private fun CloudControlsDialog(
    uiState: ProfileUiState,
    displayName: String,
    displayEmail: String,
    displayPhone: String,
    displayAge: Int,
    displayEmergency: String,
    displayStation: String,
    onSaveLambdaUrl: (String) -> Unit,
    onResetLambdaUrl: () -> Unit,
    onSeedFirestore: () -> Unit,
    onSimulateCrowd: (Temple, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var endpointDraft by remember { mutableStateOf(uiState.lambdaEndpointUrl) }
    var simTempleId by remember { mutableStateOf("tirupati") }

    LaunchedEffect(uiState.lambdaEndpointUrl) {
        endpointDraft = uiState.lambdaEndpointUrl
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Cloud Sync & Data Controls", style = MaterialTheme.typography.headlineMedium)

                OutlinedButton(
                    onClick = {
                        val exportSummary = buildString {
                            appendLine("Pilgrim Export")
                            appendLine("Name: $displayName")
                            appendLine("Email: $displayEmail")
                            if (displayPhone.isNotBlank()) appendLine("Phone: $displayPhone")
                            if (displayAge > 0) appendLine("Age: $displayAge yrs")
                            if (displayEmergency.isNotBlank()) appendLine("Emergency: $displayEmergency")
                            appendLine("Home Hub: $displayStation")
                            appendLine("Saved Trips: ${uiState.savedTrips.size}")
                            append("Temples Synced: ${uiState.temples.size}")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, exportSummary)
                        }
                        runCatching {
                            context.startActivity(
                                Intent.createChooser(intent, "Export Pilgrim Data").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Export My Pilgrim Summary")
                }

                Button(
                    onClick = onSeedFirestore,
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isBusy) {
                        CircularProgressIndicator(
                            color = PureWhite,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Sync / Reset Firestore Catalog & Posts")
                }

                if (uiState.temples.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Live Crowd Camera Simulator", style = MaterialTheme.typography.titleMedium)
                    val selectedTemple = uiState.temples.firstOrNull { it.id == simTempleId } ?: uiState.temples.first()
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.temples.take(6), key = { "sim_${it.id}" }) { t ->
                            FilterChip(
                                selected = t.id == selectedTemple.id,
                                onClick = { simTempleId = t.id },
                                label = { Text(t.city) }
                            )
                        }
                    }
                    LiveCrowdPulseBadge(liveCrowd = uiState.liveCrowdMap[selectedTemple.id], compactLabel = false)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("LOW", SacredForestJade, JadeTint),
                            Triple("MODERATE", MarigoldAmber, AmberTint),
                            Triple("HEAVY", VermilionCrimson, CrimsonTint)
                        ).forEach { (status, fg, bg) ->
                            Surface(
                                onClick = { onSimulateCrowd(selectedTemple, status) },
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(status, color = fg, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                OutlinedTextField(
                    value = endpointDraft,
                    onValueChange = { endpointDraft = it },
                    label = { Text("AWS Lambda Planner Endpoint") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onResetLambdaUrl) { Text("Reset URL") }
                    Button(onClick = { onSaveLambdaUrl(endpointDraft) }) { Text("Save URL") }
                }

                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun FaqsDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("FAQs & Help Center", style = MaterialTheme.typography.headlineMedium)
                listOf(
                    "How do live crowd levels update?" to "Gate camera counters stream real-time occupancy to Cloud Firestore and update Home & Advisories automatically.",
                    "Do QR passes work offline?" to "Yes! All bookings are cached via Firestore offline persistence so gates scan smoothly with zero signal.",
                    "How does UPI payment work?" to "Tap any UPI app (PhonePe, GPay, Paytm, BHIM) to open it directly without VPA entry."
                ).forEach { (q, a) ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(q, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(a, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Button(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun FeedbackDialog(
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var message by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Send Feedback", style = MaterialTheme.typography.headlineMedium)
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Share suggestions or report an issue") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSubmit(message) },
                        enabled = message.isNotBlank()
                    ) {
                        Text("Submit")
                    }
                }
            }
        }
    }
}
