package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CycleLogEntity
import com.example.data.local.FlowLevel
import com.example.data.local.PainLevel
import com.example.data.model.TrafficLightZone
import com.example.ui.theme.LocalAppExtendedColors
import com.example.ui.viewmodel.AiInsightState
import com.example.ui.viewmodel.SakhiViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CycleAndPcosTrackerScreen(
    viewModel: SakhiViewModel,
    onNavigateToAsha: () -> Unit,
    onQuickExit: () -> Unit
) {
    val logs by viewModel.cycleLogs.collectAsStateWithLifecycle()
    val assessment by viewModel.trafficLightAssessment.collectAsStateWithLifecycle()
    val aiInsightState by viewModel.aiInsightState.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.voiceHelper.isSpeaking.collectAsStateWithLifecycle()
    val ext = LocalAppExtendedColors.current

    var daysAgoOffset by remember { mutableIntStateOf(0) }
    var selectedFlow by remember { mutableStateOf(FlowLevel.MEDIUM) }
    var selectedPain by remember { mutableStateOf(PainLevel.MILD) }
    var hasAcne by remember { mutableStateOf(false) }
    var hasFatigue by remember { mutableStateOf(false) }
    var hasExcessHair by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        SakhiTopHeader(
            title = "Cycle & PCOS Care",
            subtitle = "Traffic-light pattern guide • Encrypted locally",
            onQuickExit = onQuickExit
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
                    val (bgColor, accentColor, statusIcon, badgeLabel) = when (assessment.zone) {
                        TrafficLightZone.GREEN -> Quad(ext.trafficGreenBg, ext.trafficGreen, Icons.Rounded.CheckCircle, "GREEN • BALANCED")
                        TrafficLightZone.YELLOW -> Quad(ext.trafficYellowBg, ext.trafficYellow, Icons.Rounded.WarningAmber, "YELLOW • GENTLE CARE")
                        TrafficLightZone.RED -> Quad(ext.trafficRedBg, ext.trafficRed, Icons.Rounded.MedicalServices, "RED • CHECK-UP ADVISED")
                    }

                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = bgColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("traffic_light_result_card")
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = accentColor,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = statusIcon,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = badgeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                SpeakAloudButton(
                                    isSpeaking = isSpeaking,
                                    onSpeak = {
                                        val fullSpeech = buildString {
                                            append(assessment.title).append(". ")
                                            append(assessment.summary).append(" ")
                                            assessment.dietAndCareTips.forEach { append(it).append(" ") }
                                        }
                                        viewModel.speakText(fullSpeech)
                                    },
                                    onStop = viewModel::stopSpeaking,
                                    containerColor = Color.White,
                                    contentColor = accentColor
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = assessment.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = accentColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = assessment.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            assessment.dietAndCareTips.forEach { tip ->
                                Text(
                                    text = "• $tip",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }

                            if (assessment.shouldRecommendCheckup) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onNavigateToAsha,
                                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Book Discreet ASHA Check-up")
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = viewModel::requestAiPatternInsight,
                                enabled = aiInsightState !is AiInsightState.Loading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ask_ai_pattern_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Get Sakhi AI Gentle Insights")
                            }

                            when (val insightState = aiInsightState) {
                                AiInsightState.Idle -> Unit
                                AiInsightState.Loading -> {
                                    Row(
                                        modifier = Modifier.padding(top = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Didi is reading your pattern gently...", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                is AiInsightState.Error -> {
                                    Text(
                                        text = insightState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.trafficRed,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                                is AiInsightState.Success -> {
                                    Surface(
                                        color = Color.White,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 10.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Sakhi Didi Pattern Note",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                SpeakAloudButton(
                                                    isSpeaking = isSpeaking,
                                                    onSpeak = {
                                                        val ins = insightState.insight
                                                        viewModel.speakText("${ins.gentleSummary} ${ins.foodSuggestion} ${ins.nextStep}")
                                                    },
                                                    onStop = viewModel::stopSpeaking
                                                )
                                            }
                                            Text(
                                                text = insightState.insight.gentleSummary,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Food Tip: ${insightState.insight.foodSuggestion}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Next: ${insightState.insight.nextStep}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Log Period & How You Feel",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text(
                                text = "When did it start?",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(0 to "Today", 1 to "Yesterday", 3 to "3d ago", 7 to "7d ago").forEach { (offset, label) ->
                                    FilterChip(
                                        selected = daysAgoOffset == offset,
                                        onClick = { daysAgoOffset = offset },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            Text(
                                text = "Flow Level",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FlowLevel.entries.forEach { level ->
                                    IconChoiceChip(
                                        label = level.label,
                                        icon = Icons.Rounded.Opacity,
                                        selected = selectedFlow == level,
                                        onClick = { selectedFlow = level },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Text(
                                text = "Belly / Body Pain",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PainLevel.entries.forEach { level ->
                                    IconChoiceChip(
                                        label = level.label,
                                        icon = Icons.Rounded.Healing,
                                        selected = selectedPain == level,
                                        onClick = { selectedPain = level },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Text(
                                text = "Any PCOS / Anemia Signals?",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconChoiceChip(
                                    label = "Acne",
                                    icon = Icons.Rounded.FaceRetouchingNatural,
                                    selected = hasAcne,
                                    onClick = { hasAcne = !hasAcne },
                                    modifier = Modifier.weight(1f)
                                )
                                IconChoiceChip(
                                    label = "Tiredness",
                                    icon = Icons.Rounded.BatteryAlert,
                                    selected = hasFatigue,
                                    onClick = { hasFatigue = !hasFatigue },
                                    modifier = Modifier.weight(1f)
                                )
                                IconChoiceChip(
                                    label = "Extra Hair",
                                    icon = Icons.Rounded.Spa,
                                    selected = hasExcessHair,
                                    onClick = { hasExcessHair = !hasExcessHair },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                label = { Text("Short private note (optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    val startEpoch = LocalDate.now().minusDays(daysAgoOffset.toLong()).toEpochDay()
                                    viewModel.logCycleEntry(
                                        startDateEpochDay = startEpoch,
                                        endDateEpochDay = null,
                                        flowLevel = selectedFlow,
                                        painLevel = selectedPain,
                                        hasAcne = hasAcne,
                                        hasFatigue = hasFatigue,
                                        hasExcessHair = hasExcessHair,
                                        notes = noteText
                                    )
                                    noteText = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("save_cycle_log_button")
                            ) {
                                Text("Save Privately on Device")
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Saved Encrypted Logs (${logs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (logs.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "No entries yet. Tap the icons above to log your first day safely.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(logs, key = { it.id }) { entry ->
                        CycleHistoryCard(
                            entry = entry,
                            onDelete = { viewModel.deleteCycleLog(entry.id) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun IconChoiceChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(66.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CycleHistoryCard(
    entry: CycleLogEntity,
    onDelete: () -> Unit
) {
    val dateLabel = remember(entry.startDateEpochDay) {
        LocalDate.ofEpochDay(entry.startDateEpochDay)
            .format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
    }
    val flags = listOfNotNull(
        if (entry.hasAcne) "Acne" else null,
        if (entry.hasFatigue) "Tiredness" else null,
        if (entry.hasExcessHair) "Extra Hair" else null
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$dateLabel • ${entry.flowLevel.label} Flow",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = buildString {
                        append(entry.painLevel.label)
                        if (flags.isNotEmpty()) append(" • ${flags.joinToString(", ")}")
                        if (entry.notes.isNotBlank()) append(" • ${entry.notes}")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete log",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
