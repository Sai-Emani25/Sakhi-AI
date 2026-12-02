package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.SakhiStaticContent
import com.example.ui.viewmodel.SakhiViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscreetServicesScreen(
    viewModel: SakhiViewModel,
    initialTab: Int,
    onQuickExit: () -> Unit
) {
    val checkups by viewModel.checkupRequests.collectAsStateWithLifecycle()
    val orders by viewModel.resourceOrders.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.voiceHelper.isSpeaking.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(initialTab) }

    LaunchedEffect(initialTab) {
        selectedTab = initialTab
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SakhiTopHeader(
            title = "Discreet Care",
            subtitle = "Private ASHA bridge & SHG plain-box delivery",
            onQuickExit = onQuickExit
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
            ) {
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("ASHA Check-up") },
                        icon = { Icon(Icons.Rounded.MedicalServices, contentDescription = null) },
                        modifier = Modifier.testTag("care_tab_asha")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Plain-Box Kits") },
                        icon = { Icon(Icons.Rounded.Inventory2, contentDescription = null) },
                        modifier = Modifier.testTag("care_tab_plain_box")
                    )
                }

                if (selectedTab == 0) {
                    AshaBookingTab(
                        viewModel = viewModel,
                        checkups = checkups,
                        isSpeaking = isSpeaking
                    )
                } else {
                    PlainBoxDeliveryTab(
                        viewModel = viewModel,
                        orders = orders,
                        isSpeaking = isSpeaking
                    )
                }
            }
        }
    }
}

@Composable
private fun AshaBookingTab(
    viewModel: SakhiViewModel,
    checkups: List<com.example.data.local.CheckupRequestEntity>,
    isSpeaking: Boolean
) {
    var selectedSlot by remember { mutableStateOf("Morning (10 AM - 12 PM)") }
    var villageOrArea by remember { mutableStateOf("") }
    var concernText by remember { mutableStateOf("") }

    val slots = listOf(
        "Morning (10 AM - 12 PM)",
        "Afternoon (2 PM - 4 PM)",
        "Evening (4 PM - 6 PM)"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Disguised as Routine Check-up",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Your visit is framed as a free \"Community Health / Vaccine Check-up\" so family members never question why ASHA Didi visits.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    SpeakAloudButton(
                        isSpeaking = isSpeaking,
                        onSpeak = {
                            viewModel.speakText(
                                "Your ASHA worker visit is scheduled discreetly as a Free Community Health or Vaccine Check-up so your privacy stays completely protected."
                            )
                        },
                        onStop = viewModel::stopSpeaking
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Request Private ASHA Visit",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Preferred Time Slot",
                        style = MaterialTheme.typography.labelLarge
                    )
                    slots.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot) }
                        )
                    }

                    OutlinedTextField(
                        value = villageOrArea,
                        onValueChange = { villageOrArea = it },
                        label = { Text("Village / Ward / Anganwadi Centre") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = concernText,
                        onValueChange = { concernText = it },
                        label = { Text("Private note for ASHA Didi (optional)") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            viewModel.bookAshaCheckup(selectedSlot, villageOrArea, concernText)
                            villageOrArea = ""
                            concernText = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("book_asha_button")
                    ) {
                        Text("Request Discreet Visit")
                    }
                }
            }
        }

        item {
            Text(
                text = "Scheduled Discreet Visits (${checkups.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(checkups, key = { it.id }) { req ->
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
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = req.disguisedLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${req.preferredSlot} • ${req.areaOrVillage}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${req.status} • Note: ${req.concernSummary}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { viewModel.cancelCheckupRequest(req.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Cancel visit"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlainBoxDeliveryTab(
    viewModel: SakhiViewModel,
    orders: List<com.example.data.local.ResourceOrderEntity>,
    isSpeaking: Boolean
) {
    var deliveryPoint by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_plain_box_1796189033795),
                        contentDescription = stringResource(R.string.cd_plain_box_illustration),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "100% Unbranded Plain-Box Delivery",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Supplied by local Women's Self-Help Groups (SHGs) in plain boxes labeled as Household & Stationery Goods.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SpeakAloudButton(
                            isSpeaking = isSpeaking,
                            onSpeak = {
                                viewModel.speakText(
                                    "All pads, reusable cloth kits, heat packs, and iron nutrition packs come from local Women's Self-Help Groups in unbranded plain boxes labeled as household or stationery goods."
                                )
                            },
                            onStop = viewModel::stopSpeaking
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = deliveryPoint,
                onValueChange = { deliveryPoint = it },
                label = { Text("Pickup / Drop Point (e.g. Didi SHG Centre or Home)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(SakhiStaticContent.shgCatalog, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = item.disguisedLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        SpeakAloudButton(
                            isSpeaking = isSpeaking,
                            onSpeak = { viewModel.speakText("${item.name}. ${item.description}. Delivered as ${item.disguisedLabel}.") },
                            onStop = viewModel::stopSpeaking
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${item.shgSource} • ${item.subsidyNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.placePlainBoxOrder(item, deliveryPoint) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalShipping,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Request Plain-Box Delivery")
                    }
                }
            }
        }

        if (orders.isNotEmpty()) {
            item {
                Text(
                    text = "Active Plain-Box Orders (${orders.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(orders, key = { it.id }) { order ->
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
                                text = order.itemName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${order.disguisedPackageLabel} • ${order.deliveryPoint}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${order.shgCenter} • ${order.status}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { viewModel.cancelResourceOrder(order.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Cancel order"
                            )
                        }
                    }
                }
            }
        }
    }
}
