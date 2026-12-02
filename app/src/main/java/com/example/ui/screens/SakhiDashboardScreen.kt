package com.example.ui.screens

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.FirstPeriodCard
import com.example.data.model.SakhiStaticContent
import com.example.data.model.TrafficLightZone
import com.example.ui.theme.LocalAppExtendedColors
import com.example.ui.viewmodel.SakhiViewModel

@Composable
fun SakhiDashboardScreen(
    viewModel: SakhiViewModel,
    userDisplayName: String? = null,
    userEmail: String? = null,
    isGuestMode: Boolean = false,
    onSignOut: (() -> Unit)? = null,
    onNavigateToCycle: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToAsha: () -> Unit,
    onNavigateToPlainBox: () -> Unit,
    onQuickExit: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val assessment by viewModel.trafficLightAssessment.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.voiceHelper.isSpeaking.collectAsStateWithLifecycle()
    val activeSpeakingKey by viewModel.voiceHelper.activeSpeakingKey.collectAsStateWithLifecycle()
    val ext = LocalAppExtendedColors.current

    var showSettingsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isGuestMode) {
        if (!isGuestMode) {
            viewModel.refreshLanguageFromPreferences()
        }
    }

    val selectedLanguage = settings.selectedLanguage
    val personalizedGreeting = remember(selectedLanguage.code, userDisplayName) {
        selectedLanguage.personalizedGreeting(userDisplayName)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakhiTopHeader(
            title = "Sakhi",
            subtitle = if (isGuestMode) {
                "Guest Mode • Nothing saved under Google"
            } else {
                "Locked & Offline • Shake or tap Exit anytime"
            },
            onQuickExit = onQuickExit,
            onOpenSettings = { showSettingsDialog = true }
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.img_sakhi_sister_1796189034626),
                                contentDescription = stringResource(R.string.cd_sakhi_illustration),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "${selectedLanguage.nativeName} • Didi Space",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = personalizedGreeting,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("dashboard_personalized_greeting")
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                SpeakAloudButton(
                                    isSpeaking = isSpeaking && activeSpeakingKey == "dashboard_welcome",
                                    onSpeak = { viewModel.speakText(personalizedGreeting, "dashboard_welcome") },
                                    onStop = viewModel::stopSpeaking,
                                    modifier = Modifier.testTag("speak_welcome_button")
                                )
                            }
                        }
                    }
                }

                item {
                    val (bgColor, accentColor, statusIcon) = when (assessment.zone) {
                        TrafficLightZone.GREEN -> Triple(ext.trafficGreenBg, ext.trafficGreen, Icons.Rounded.CheckCircle)
                        TrafficLightZone.YELLOW -> Triple(ext.trafficYellowBg, ext.trafficYellow, Icons.Rounded.WarningAmber)
                        TrafficLightZone.RED -> Triple(ext.trafficRedBg, ext.trafficRed, Icons.Rounded.MedicalServices)
                    }

                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = bgColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onNavigateToCycle)
                            .testTag("dashboard_traffic_light_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = assessment.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = assessment.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            SpeakAloudButton(
                                isSpeaking = isSpeaking && activeSpeakingKey == "dashboard_traffic_light",
                                onSpeak = {
                                    viewModel.speakText(
                                        "${assessment.title}. ${assessment.summary}",
                                        "dashboard_traffic_light"
                                    )
                                },
                                onStop = viewModel::stopSpeaking,
                                containerColor = Color.White,
                                contentColor = accentColor
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "What would you like to do?",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardActionTile(
                            title = "Cycle & PCOS",
                            subtitle = "Icon log & tips",
                            icon = Icons.Rounded.CalendarMonth,
                            containerColor = ext.sakhiTealSoft,
                            iconColor = MaterialTheme.colorScheme.primary,
                            onClick = onNavigateToCycle,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_cycle")
                        )
                        DashboardActionTile(
                            title = "Talk to Didi",
                            subtitle = "22 languages",
                            icon = Icons.Rounded.Forum,
                            containerColor = ext.sakhiCoralSoft,
                            iconColor = MaterialTheme.colorScheme.secondary,
                            onClick = onNavigateToChat,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_chat")
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardActionTile(
                            title = "ASHA Visit",
                            subtitle = "Discreet check-up",
                            icon = Icons.Rounded.MedicalServices,
                            containerColor = ext.sakhiCoralSoft,
                            iconColor = MaterialTheme.colorScheme.secondary,
                            onClick = onNavigateToAsha,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_asha")
                        )
                        DashboardActionTile(
                            title = "Plain-Box Kits",
                            subtitle = "Pads & heat pack",
                            icon = Icons.Rounded.Inventory2,
                            containerColor = ext.sakhiTealSoft,
                            iconColor = MaterialTheme.colorScheme.primary,
                            onClick = onNavigateToPlainBox,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_plain_box")
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedLanguage.olderSisterOnboardingTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.testTag("older_sister_onboarding_title")
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = selectedLanguage.olderSisterOnboardingNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SpeakAloudButton(
                                isSpeaking = isSpeaking && activeSpeakingKey == "dashboard_onboarding_intro",
                                onSpeak = {
                                    viewModel.speakText(
                                        selectedLanguage.olderSisterOnboardingNote,
                                        "dashboard_onboarding_intro"
                                    )
                                },
                                onStop = viewModel::stopSpeaking
                            )
                            if (!settings.firstPeriodGuideDone) {
                                TextButton(onClick = viewModel::markFirstPeriodGuideCompleted) {
                                    Text("Got it")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(SakhiStaticContent.firstPeriodCards, key = { it.id }) { card ->
                            val cardKey = "first_period_${card.id}"
                            FirstPeriodStoryCard(
                                card = card,
                                isSpeaking = isSpeaking && activeSpeakingKey == cardKey,
                                onSpeak = { viewModel.speakText(card.audioScript, cardKey) },
                                onStop = viewModel::stopSpeaking
                            )
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showSettingsDialog = true }
                            .testTag("open_pin_settings_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Pin,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Privacy & Unlock PIN Settings",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Change your calculator numbers PIN & alert settings",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Open Settings",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showSettingsDialog) {
        SakhiPrivacySettingsDialog(
            userDisplayName = userDisplayName,
            userEmail = userEmail,
            isGuestMode = isGuestMode,
            studyReminderEnabled = settings.studyReminderEnabled,
            pinChangeFeedback = settings.pinChangeFeedback,
            onToggleStudyReminder = viewModel::setStudyReminderEnabled,
            onChangePin = viewModel::updateSecretPin,
            onSignOut = if (onSignOut != null) {
                {
                    showSettingsDialog = false
                    onSignOut()
                }
            } else {
                null
            },
            onDismiss = {
                viewModel.clearPinFeedback()
                showSettingsDialog = false
            }
        )
    }
}

@Composable
private fun DashboardActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Surface(
                color = containerColor,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FirstPeriodStoryCard(
    card: FirstPeriodCard,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onStop: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.width(270.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = card.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                SpeakAloudButton(
                    isSpeaking = isSpeaking,
                    onSpeak = onSpeak,
                    onStop = onStop
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = card.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = card.storyText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SakhiPrivacySettingsDialog(
    userDisplayName: String?,
    userEmail: String?,
    isGuestMode: Boolean,
    studyReminderEnabled: Boolean,
    pinChangeFeedback: String?,
    onToggleStudyReminder: (Boolean) -> Unit,
    onChangePin: (String, String, String) -> Boolean,
    onSignOut: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleStudyReminder(true)
            postDisguisedStudyNotification(context)
        } else {
            onToggleStudyReminder(false)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Vault Privacy & PIN")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Screenshots and Recent Apps previews are blocked here. Shake the phone twice or tap Quick Exit to return to MathBuddy.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsNone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Disguised Study Alert",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Text(
                                text = "Appears only as: \"Time for your daily math practice!\"",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = studyReminderEnabled,
                            onCheckedChange = { enable ->
                                if (!enable) {
                                    onToggleStudyReminder(false)
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleStudyReminder(true)
                                    postDisguisedStudyNotification(context)
                                }
                            }
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Pin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Change Calculator Numbers PIN",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Text(
                            text = "Set a 4–8 digit numeric PIN used with '=' on the calculator.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = currentPin,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) currentPin = it },
                            label = { Text("Current PIN (default: 2015)") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("current_pin_input")
                        )
                        OutlinedTextField(
                            value = newPin,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) newPin = it },
                            label = { Text("New PIN (4–8 digits)") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("new_pin_input")
                        )
                        OutlinedTextField(
                            value = confirmPin,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) confirmPin = it },
                            label = { Text("Confirm New PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_pin_input")
                        )
                        if (pinChangeFeedback != null) {
                            Text(
                                text = pinChangeFeedback,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (pinChangeFeedback.startsWith("PIN updated")) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                },
                                modifier = Modifier.testTag("pin_change_feedback")
                            )
                        }
                        Button(
                            onClick = {
                                val updated = onChangePin(currentPin, newPin, confirmPin)
                                if (updated) {
                                    currentPin = ""
                                    newPin = ""
                                    confirmPin = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_pin_button")
                        ) {
                            Text("Save New Numbers PIN")
                        }
                    }
                }

                if (onSignOut != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isGuestMode) "Guest Mode" else "Google Account",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = if (isGuestMode) {
                                    "Nothing is saved under a Google login or stored after you exit."
                                } else {
                                    listOfNotNull(userDisplayName, userEmail)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • ")
                                        .ifBlank { "Signed in" }
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sign_out_button")
                            ) {
                                Text(if (isGuestMode) "Exit Guest & Sign in with Google" else "Sign Out / Switch Account")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

private fun postDisguisedStudyNotification(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channelId = "mathbuddy_study_reminders"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            context.getString(R.string.study_reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        manager.createNotificationChannel(channel)
    }
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(context.getString(R.string.study_reminder_title))
        .setContentText(context.getString(R.string.study_reminder_body))
        .setAutoCancel(true)
        .build()
    manager.notify(1042, notification)
}
