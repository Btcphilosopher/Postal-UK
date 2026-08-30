package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.*
import com.example.ui.*
import com.example.ui.components.*
import kotlinx.coroutines.launch

// --- 1. HOME SCREEN ---
@Composable
fun HomeScreen(
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val currentQuery by viewModel.trackingSearchQuery.collectAsState()

    LaunchedEffect(currentQuery) {
        if (currentQuery.isNotEmpty()) {
            searchQuery = currentQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalMailWarmBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Bento Track a Parcel Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tracking_card"),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BentoBorder),
                colors = CardDefaults.cardColors(containerColor = BentoGray),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "TRACK A PARCEL",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = RoyalMailRed,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tracking_input"),
                            placeholder = { Text("RM 1029 3847 1UK", color = RoyalMailCharcoal.copy(alpha = 0.3f), fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = RoyalMailRed,
                                unfocusedBorderColor = Color.Transparent,
                                cursorColor = RoyalMailRed
                            )
                        )
                        
                        Button(
                            onClick = {
                                viewModel.searchParcel(searchQuery)
                                viewModel.setScreen(AppScreen.TRACKING)
                            },
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("track_parcel_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                "Track",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 2. Bento Grid Section Title
        item {
            Text(
                text = "Services & Actions",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = RoyalMailCharcoal,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }

        // 3. Bento Grid - Row 1 (Send a Parcel [Light Red, Rounded 3XL] & combo of Post Office + Returns)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Send a parcel (Left double-size card)
                Card(
                    modifier = Modifier
                        .weight(1.2f)
                        .height(134.dp)
                        .clickable {
                            viewModel.resetSendingWizard()
                            viewModel.setScreen(AppScreen.SENDING)
                        },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BentoLightRedBorder),
                    colors = CardDefaults.cardColors(containerColor = BentoLightRed)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Emoji Container
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color.White, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📦", fontSize = 18.sp)
                        }
                        
                        Column {
                            Text(
                                text = "Send a Parcel",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = RoyalMailCharcoal
                            )
                            Text(
                                text = "From £2.85",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RoyalMailRed
                            )
                        }
                    }
                }

                // Vertical sub-combo (Right column)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Post Office Finder
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .clickable {
                                viewModel.setScreen(AppScreen.LOCATIONS)
                            },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, BentoBorder),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("📍", fontSize = 18.sp)
                            Text(
                                text = "Post Office",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = RoyalMailCharcoal
                            )
                        }
                    }

                    // Returns Portal
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .clickable {
                                viewModel.setScreen(AppScreen.RETURNS)
                            },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, BentoBorder),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("🔄", fontSize = 18.sp)
                            Text(
                                text = "Returns",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = RoyalMailCharcoal
                            )
                        }
                    }
                }
            }
        }

        // 4. Bento Grid - Row 2 (Prominent Charcoal Active Delivery Banner)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.setScreen(AppScreen.DELIVERIES)
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalMailCharcoal),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Pulsing / Bright Green Status Light
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(Color(0xFF00FF00), CircleShape)
                            )
                            Text(
                                text = "ARRIVING TODAY",
                                color = Color.LightGray.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                        
                        Text(
                            text = "Parcel #RM10293",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        
                        Text(
                            text = "Estimated: 11:45 — 13:45",
                            color = Color.LightGray.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }

                    // 🚚 Delivery Box
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFF2C2D31), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🚚", fontSize = 20.sp)
                    }
                }
            }
        }

        // 5. Bento Grid - Row 3 (Label Generation & Book Collection Cards)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Label Generation
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(108.dp)
                        .clickable {
                            viewModel.resetSendingWizard()
                            viewModel.setScreen(AppScreen.SENDING)
                        },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("🏷️", fontSize = 18.sp)
                        Text(
                            text = "Label Generation",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = RoyalMailCharcoal,
                            lineHeight = 16.sp
                        )
                    }
                }

                // Book Collection
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(108.dp)
                        .clickable {
                            viewModel.setScreen(AppScreen.COLLECTIONS)
                        },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("📅", fontSize = 18.sp)
                        Text(
                            text = "Book Collection",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = RoyalMailCharcoal,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // 6. Bento Grid - Row 4 (Business Center & My Account)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Business Center
                Card(
                    modifier = Modifier
                        .weight(1.1f)
                        .height(64.dp)
                        .clickable {
                            viewModel.setScreen(AppScreen.BUSINESS)
                        },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("📮", fontSize = 18.sp)
                        Text(
                            text = "Business Center",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = RoyalMailCharcoal
                        )
                    }
                }

                // My Account
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clickable {
                            viewModel.setScreen(AppScreen.ACCOUNT)
                        },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BentoBorder),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("👤", fontSize = 18.sp)
                        Text(
                            text = "My Account",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = RoyalMailCharcoal
                        )
                    }
                }
            }
        }

        // 7. Interactive Help banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BentoBorder),
                colors = CardDefaults.cardColors(containerColor = BentoGray)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Help Info",
                        tint = RoyalMailRed,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Need Postal Assistance?",
                            color = RoyalMailCharcoal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = "Get instant advice on package sizes, customs requirements, and delivery guidelines.",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}

data class ShortcutItem(
    val name: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val destination: AppScreen
)

@Composable
fun ShortcutCard(
    item: ShortcutItem,
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(90.dp)
            .clickable {
                if (item.destination == AppScreen.SENDING) {
                    viewModel.resetSendingWizard()
                }
                viewModel.setScreen(item.destination)
            },
        colors = CardDefaults.cardColors(containerColor = RoyalMailWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.name,
                tint = RoyalMailRed,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.name,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = RoyalMailCharcoal,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


// --- 2. TRACKING DETAIL SCREEN ---
@Composable
fun TrackingScreen(
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    val trackingState by viewModel.trackingState.collectAsState()
    var searchInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalMailWarmBackground)
    ) {
        // Search Header Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = RoyalMailWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Track / Search New Shipment",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = RoyalMailCharcoal
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchInput,
                        onValueChange = { searchInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        placeholder = { Text("Enter Tracking Code") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalMailRed,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.searchParcel(searchInput) },
                        modifier = Modifier.height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.clickable { viewModel.setScreen(AppScreen.SCANNING) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Scan", tint = RoyalMailRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Or scan barcode/QR code using device camera",
                        fontSize = 12.sp,
                        color = RoyalMailRed,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Search Result Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            when (val state = trackingState) {
                is TrackingState.Idle -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search Idle",
                            tint = Color.LightGray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Shipment Tracked",
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Search a reference above or select a delivery from your dashboard to view its live logistics timeline.",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is TrackingState.Loading -> {
                    Column {
                        ShimmerSkeletonItem()
                        ShimmerSkeletonItem()
                    }
                }
                is TrackingState.Success -> {
                    val parcel = state.parcel
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Summary Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = RoyalMailWhite),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "TRACKING NUMBER",
                                                fontSize = 10.sp,
                                                color = Color.Gray,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = parcel.trackingNumber,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = RoyalMailCharcoal
                                            )
                                        }
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (parcel.currentStatus == ParcelStatus.DELIVERED) Color(0xFFE2F3E7) else Color(0xFFFFF7E6)
                                            )
                                        ) {
                                            Text(
                                                text = parcel.currentStatus.name.replace("_", " "),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                color = if (parcel.currentStatus == ParcelStatus.DELIVERED) Color(0xFF107C3B) else Color(0xFFB25E00),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Divider()
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Key Attributes Grid
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            AttributeRow("Service", parcel.service.name)
                                            AttributeRow("Estimated Delivery", parcel.estimatedDelivery)
                                            AttributeRow("Size Category", parcel.sizeCategory)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            AttributeRow("Sender", parcel.sender.name)
                                            AttributeRow("Destination Region", parcel.recipient.city)
                                            AttributeRow("Weight", "${parcel.weightKg} kg")
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    AttributeRow("Latest Scan Point", parcel.latestScan)
                                }
                            }
                        }

                        // Detailed Timeline Timeline Stepper
                        item {
                            Text(
                                text = "LOGISTICS HISTORY & TIMELINE",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        item {
                            TrackingTimeline(
                                history = parcel.deliveryHistory,
                                currentStatus = parcel.currentStatus
                            )
                        }

                        item { Spacer(modifier = Modifier.height(24.dp)) }
                    }
                }
                is TrackingState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error",
                            tint = RoyalMailRed,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Error Occurred",
                            fontWeight = FontWeight.Bold,
                            color = RoyalMailCharcoal,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.message,
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AttributeRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label.uppercase(), fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(text = value, fontSize = 13.sp, color = RoyalMailCharcoal, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}


// --- 3. SEND A PARCEL SCREEN (GUIDED WORKFLOW) ---
@Composable
fun SendingScreen(
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    val step by viewModel.sendStep.collectAsState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalMailWarmBackground)
    ) {
        // Step progress header
        LinearProgressIndicator(
            progress = step / 10f,
            modifier = Modifier.fillMaxWidth(),
            color = RoyalMailRed,
            trackColor = Color.LightGray.copy(alpha = 0.3f)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalMailCharcoal)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Send Shipment (Step $step of 10)",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            val stepTitle = when (step) {
                1 -> "Sender Details"
                2 -> "Recipient Details"
                3 -> "Parcel Specifications"
                4 -> "Select Postage Class"
                5 -> "Delivery Options"
                6 -> "Price Calculation"
                7 -> "Secure Checkout"
                8 -> "Review & Payment"
                9 -> "Postage Label Generated"
                else -> "Shipment Confirmed"
            }
            Text(
                text = stepTitle,
                color = RoyalMailGold,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            when (step) {
                1 -> StepSenderDetails(viewModel)
                2 -> StepRecipientDetails(viewModel)
                3 -> StepParcelDimensions(viewModel)
                4 -> StepPostageServiceSelection(viewModel)
                5 -> StepDeliveryOptions(viewModel)
                6 -> StepPriceSummary(viewModel)
                7 -> StepPayment(viewModel)
                8 -> StepReviewPayment(viewModel)
                9 -> StepLabelPreview(viewModel)
                10 -> StepConfirmation(viewModel)
            }
        }

        // Navigation Footer
        if (step < 9) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalMailWhite)
                    .border(BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { viewModel.setSendStep(step - 1) },
                        modifier = Modifier.width(120.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalMailRed),
                        border = BorderStroke(1.dp, RoyalMailRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(120.dp))
                }

                Button(
                    onClick = {
                        if (step == 8) {
                            viewModel.submitPayment()
                        } else {
                            viewModel.setSendStep(step + 1)
                        }
                    },
                    modifier = Modifier.width(120.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (step == 8) "Pay Now" else "Next")
                }
            }
        } else if (step == 9) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalMailWhite)
                    .padding(16.dp)
            ) {
                Button(
                    onClick = { viewModel.setSendStep(10) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Print Labels & Complete", fontWeight = FontWeight.Bold)
                }
            }
        } else if (step == 10) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalMailWhite)
                    .padding(16.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.resetSendingWizard()
                        viewModel.setScreen(AppScreen.HOME)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Return Home")
                }
            }
        }
    }
}

@Composable
fun StepSenderDetails(viewModel: PostalViewModel) {
    val name by viewModel.senderName.collectAsState()
    val line1 by viewModel.senderLine1.collectAsState()
    val city by viewModel.senderCity.collectAsState()
    val postcode by viewModel.senderPostcode.collectAsState()
    val type by viewModel.senderType.collectAsState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Who is sending the parcel?", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalMailCharcoal)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = name, onValueChange = { viewModel.senderName.value = it },
            label = { Text("Sender Name") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = line1, onValueChange = { viewModel.senderLine1.value = it },
            label = { Text("Address Line 1") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = city, onValueChange = { viewModel.senderCity.value = it },
                label = { Text("Town / City") }, modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = postcode, onValueChange = { viewModel.senderPostcode.value = it },
                label = { Text("Postcode") }, modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        Text("Address Category", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
            listOf("Home", "Work", "Family", "Business").forEach { category ->
                FilterChip(
                    selected = type == category,
                    onClick = { viewModel.senderType.value = category },
                    label = { Text(category) }
                )
            }
        }
    }
}

@Composable
fun StepRecipientDetails(viewModel: PostalViewModel) {
    val name by viewModel.recipientName.collectAsState()
    val line1 by viewModel.recipientLine1.collectAsState()
    val city by viewModel.recipientCity.collectAsState()
    val postcode by viewModel.recipientPostcode.collectAsState()
    val type by viewModel.recipientType.collectAsState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Where should we deliver the parcel?", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalMailCharcoal)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = name, onValueChange = { viewModel.recipientName.value = it },
            label = { Text("Recipient Name") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = line1, onValueChange = { viewModel.recipientLine1.value = it },
            label = { Text("Delivery Address Line 1") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = city, onValueChange = { viewModel.recipientCity.value = it },
                label = { Text("Town / City") }, modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = postcode, onValueChange = { viewModel.recipientPostcode.value = it },
                label = { Text("Postcode") }, modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        Text("Address Category", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
            listOf("Home", "Work", "Family", "Business").forEach { category ->
                FilterChip(
                    selected = type == category,
                    onClick = { viewModel.recipientType.value = category },
                    label = { Text(category) }
                )
            }
        }
    }
}

@Composable
fun StepParcelDimensions(viewModel: PostalViewModel) {
    val weight by viewModel.parcelWeight.collectAsState()
    val length by viewModel.parcelLength.collectAsState()
    val width by viewModel.parcelWidth.collectAsState()
    val height by viewModel.parcelHeight.collectAsState()

    val wUnit by viewModel.unitWeight.collectAsState()
    val sUnit by viewModel.unitSize.collectAsState()

    val parsedWeight = weight.toDoubleOrNull() ?: 0.0
    val parsedLength = length.toDoubleOrNull() ?: 0.0
    val parsedWidth = width.toDoubleOrNull() ?: 0.0
    val parsedHeight = height.toDoubleOrNull() ?: 0.0

    // Calculations
    val volWeight = PostalEngine.calculateVolumetricWeight(parsedLength, parsedWidth, parsedHeight)
    val sizeCategory = PostalEngine.determineSizeCategory(parsedLength, parsedWidth, parsedHeight, parsedWeight)
    val validation = PostalEngine.validateParcel(parsedLength, parsedWidth, parsedHeight, parsedWeight)

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Provide Parcel Specifications", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalMailCharcoal)
        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = weight, onValueChange = { viewModel.parcelWeight.value = it },
                label = { Text("Parcel Weight") }, modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Row(modifier = Modifier.padding(top = 8.dp)) {
                FilterChip(selected = wUnit == "kg", onClick = { viewModel.unitWeight.value = "kg" }, label = { Text("kg") })
                Spacer(modifier = Modifier.width(4.dp))
                FilterChip(selected = wUnit == "g", onClick = { viewModel.unitWeight.value = "g" }, label = { Text("g") })
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = length, onValueChange = { viewModel.parcelLength.value = it },
                label = { Text("Length") }, modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = width, onValueChange = { viewModel.parcelWidth.value = it },
                label = { Text("Width") }, modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = height, onValueChange = { viewModel.parcelHeight.value = it },
                label = { Text("Height") }, modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Row(modifier = Modifier.padding(top = 8.dp)) {
                FilterChip(selected = sUnit == "cm", onClick = { viewModel.unitSize.value = "cm" }, label = { Text("cm") })
                Spacer(modifier = Modifier.width(4.dp))
                FilterChip(selected = sUnit == "mm", onClick = { viewModel.unitSize.value = "mm" }, label = { Text("mm") })
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RoyalMailCharcoal)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("AUTOMATIC ESTIMATES", color = RoyalMailGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(10.dp))
                
                ResponsiveResultRow("Actual Weight", "$weight $wUnit")
                ResponsiveResultRow("Volumetric Weight", String.format("%.2f kg", volWeight))
                ResponsiveResultRow("Sizing Category", sizeCategory)
                
                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = Color.DarkGray)
                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (validation.first) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = "Eligible",
                        tint = if (validation.first) Color.Green else Color.Red,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (validation.first) "✓ Eligible for postal service tiers" else "✗ Sizing Error: ${validation.second}",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ResponsiveResultRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.LightGray, fontSize = 13.sp)
        Text(text = value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun StepPostageServiceSelection(viewModel: PostalViewModel) {
    val pricingList by viewModel.calculatedPricing.collectAsState()
    val selectedOption by viewModel.selectedPriceResult.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Select Postage Service Tier", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalMailCharcoal)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Demonstration pricing data only, simulated for UK postal ecosystem.", fontSize = 11.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(pricingList) { option ->
                val isSelected = option.service.id == selectedOption?.service?.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectPriceOption(option) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) RoyalMailRed.copy(alpha = 0.08f) else Color.White
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) RoyalMailRed else Color.LightGray.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(option.service.name, fontWeight = FontWeight.Bold, color = RoyalMailCharcoal)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DateRange, "Delivery Speed", tint = Color.Gray, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(option.estimatedDelivery, fontSize = 12.sp, color = Color.DarkGray)
                            }
                            if (option.service.trackingAvailable) {
                                Text("✓ Tracking details included", fontSize = 11.sp, color = Color(0xFF107C3B), fontWeight = FontWeight.Medium)
                            }
                        }
                        Text(
                            text = String.format("£%.2f", option.calculatedPrice),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = RoyalMailRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepDeliveryOptions(viewModel: PostalViewModel) {
    val isIntl by viewModel.isInternational.collectAsState()
    val speed by viewModel.speedTier.collectAsState()
    val tracking by viewModel.requireTracking.collectAsState()
    val insurance by viewModel.requireInsurance.collectAsState()
    val signature by viewModel.requireSignature.collectAsState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Customise Shipment Delivery Options", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalMailCharcoal)
        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = isIntl, onCheckedChange = { viewModel.isInternational.value = it })
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text("International Destination", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Deliver outside of the United Kingdom", fontSize = 12.sp, color = Color.Gray)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        Text("Target Speed Tier", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
            listOf("Economy", "Standard", "Express").forEach { speedName ->
                FilterChip(
                    selected = speed == speedName,
                    onClick = { viewModel.speedTier.value = speedName },
                    label = { Text(speedName) }
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text("Additional Coverages & Addons", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            Switch(checked = tracking, onCheckedChange = { viewModel.requireTracking.value = it })
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Priority Tracking", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Text("Enable instant event notifications and text warnings", fontSize = 11.sp, color = Color.Gray)
            }
        }
        
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            Switch(checked = insurance, onCheckedChange = { viewModel.requireInsurance.value = it })
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Loss Protection Insurance (+£1.50)", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Text("Full package cover up to £1000", fontSize = 11.sp, color = Color.Gray)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            Switch(checked = signature, onCheckedChange = { viewModel.requireSignature.value = it })
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Handover Signature Required (+£1.50)", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Text("Requires physical handover signature upon arrival", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun StepPriceSummary(viewModel: PostalViewModel) {
    val selectedOption by viewModel.selectedPriceResult.collectAsState()
    val insurance by viewModel.requireInsurance.collectAsState()
    val signature by viewModel.requireSignature.collectAsState()
    val finalPrice by viewModel.calculatedPriceSum.collectAsState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Shipment Postage Summary", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalMailCharcoal)
        Spacer(modifier = Modifier.height(12.dp))

        if (selectedOption != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("COST BREAKDOWN", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))

                    ResponsivePriceRow("Base Rate (${selectedOption!!.service.name})", String.format("£%.2f", selectedOption!!.calculatedPrice))
                    if (insurance) {
                        ResponsivePriceRow("Loss Cover Protection (up to £1000)", "£1.50")
                    }
                    if (signature) {
                        ResponsivePriceRow("Recipient Signature Guarantee", "£1.50")
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TOTAL COST DUE", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RoyalMailCharcoal)
                        Text(
                            text = String.format("£%.2f", finalPrice),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = RoyalMailRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResponsivePriceRow(label: String, valStr: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.DarkGray, fontSize = 13.sp)
        Text(valStr, fontWeight = FontWeight.Medium, color = RoyalMailCharcoal, fontSize = 13.sp)
    }
}

@Composable
fun StepPayment(viewModel: PostalViewModel) {
    val method by viewModel.selectedPaymentMethod.collectAsState()
    val card by viewModel.paymentCardNumber.collectAsState()
    val expiry by viewModel.paymentExpiry.collectAsState()
    val cvv by viewModel.paymentCvv.collectAsState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Select Payment Method", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalMailCharcoal)
        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.selectedPaymentMethod.value = PaymentMethod.CARD }
                    .border(
                        BorderStroke(if (method == PaymentMethod.CARD) 2.dp else 1.dp, if (method == PaymentMethod.CARD) RoyalMailRed else Color.LightGray),
                        RoundedCornerShape(8.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Home, "Card", tint = if (method == PaymentMethod.CARD) RoyalMailRed else Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Credit/Debit", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.selectedPaymentMethod.value = PaymentMethod.DIGITAL_WALLET }
                    .border(
                        BorderStroke(if (method == PaymentMethod.DIGITAL_WALLET) 2.dp else 1.dp, if (method == PaymentMethod.DIGITAL_WALLET) RoyalMailRed else Color.LightGray),
                        RoundedCornerShape(8.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.MailOutline, "Wallet", tint = if (method == PaymentMethod.DIGITAL_WALLET) RoyalMailRed else Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Pay Wallet", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (method == PaymentMethod.CARD) {
            Text("Secure Checkout Inputs", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = card, onValueChange = { viewModel.paymentCardNumber.value = it },
                label = { Text("Card Number") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = expiry, onValueChange = { viewModel.paymentExpiry.value = it },
                    label = { Text("Expiry (MM/YY)") }, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cvv, onValueChange = { viewModel.paymentCvv.value = it },
                    label = { Text("CVV") }, modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.LightGray.copy(alpha = 0.2f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShoppingCart, "Wallet Info", tint = RoyalMailRed)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Pay instantly and securely using registered digital wallet profiles.", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun StepReviewPayment(viewModel: PostalViewModel) {
    val finalPrice by viewModel.calculatedPriceSum.collectAsState()
    val state by viewModel.paymentState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (state is PaymentState.Processing) {
            CircularProgressIndicator(color = RoyalMailRed)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Contacting safe gateway routing...", fontWeight = FontWeight.Bold, color = RoyalMailCharcoal)
        } else {
            Icon(Icons.Default.Lock, "Secure Checkout", tint = RoyalMailGold, modifier = Modifier.size(54.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Review and Authorise Charge", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = String.format("You are authorising a secure charge of £%.2f", finalPrice),
                color = Color.DarkGray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StepLabelPreview(viewModel: PostalViewModel) {
    val label by viewModel.generatedLabel.collectAsState()
    val selectedSize by viewModel.selectedLabelSize.collectAsState()

    val senderName by viewModel.senderName.collectAsState()
    val senderLine1 by viewModel.senderLine1.collectAsState()
    val senderCity by viewModel.senderCity.collectAsState()
    val senderPostcode by viewModel.senderPostcode.collectAsState()

    val recName by viewModel.recipientName.collectAsState()
    val recLine1 by viewModel.recipientLine1.collectAsState()
    val recCity by viewModel.recipientCity.collectAsState()
    val recPostcode by viewModel.recipientPostcode.collectAsState()

    val priceResult by viewModel.selectedPriceResult.collectAsState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Print Shipping Label", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RoyalMailCharcoal)
        Spacer(modifier = Modifier.height(8.dp))

        Text("Select Printing Format", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 4.dp)) {
            listOf(LabelSize.A4, LabelSize.A5, LabelSize.THERMAL, LabelSize.FOUR_BY_SIX).forEach { size ->
                FilterChip(
                    selected = selectedSize == size,
                    onClick = { viewModel.updateLabelSize(size) },
                    label = { Text(size.name) }
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (label != null) {
            // Label Layout Frame
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color.Black, RoundedCornerShape(8.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Logo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("POSTAL UK", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color.Black)
                        Text(priceResult?.service?.name?.uppercase() ?: "TRACKED", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color.White, modifier = Modifier.background(Color.Black).padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = Color.Black, modifier = Modifier.height(2.dp))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Sender address
                        Column(modifier = Modifier.weight(1f)) {
                            Text("FROM (SENDER)", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text(senderName, fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            Text(senderLine1, fontSize = 10.sp, color = Color.Black)
                            Text("$senderCity $senderPostcode", fontSize = 10.sp, color = Color.Black)
                        }

                        // Recipient address
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TO (RECIPIENT)", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text(recName, fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            Text(recLine1, fontSize = 10.sp, color = Color.Black)
                            Text("$recCity $recPostcode", fontSize = 10.sp, color = Color.Black)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QRCodeGenerator(label!!.qrCodeData)
                        Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                            Text("TRACKING NUMBER", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(label!!.trackingNumber, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Postage Date: ${label!!.dateString}", fontSize = 10.sp, color = Color.DarkGray)
                            Text("Postage Paid - Void after 7 days", fontSize = 9.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    BarcodeGenerator(label!!.trackingNumber)
                }
            }
        }
    }
}

@Composable
fun StepConfirmation(viewModel: PostalViewModel) {
    val label by viewModel.generatedLabel.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.CheckCircle, "Confirmed", tint = Color(0xFF107C3B), modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("Postage Purchase Confirmed", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RoyalMailCharcoal)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Your booking was successfully registered. Print your label and attach it firmly to your parcel. You can drop off the package at any local service center.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        if (label != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalMailCharcoal)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("GENERATE TRACKING NO.", color = RoyalMailGold, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(label!!.trackingNumber, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.searchParcel(label!!.trackingNumber)
                            viewModel.setScreen(AppScreen.TRACKING)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed)
                    ) {
                        Text("Track Shipment timeline")
                    }
                }
            }
        }
    }
}


// --- 4. MY DELIVERIES DASHBOARD ---
@Composable
fun DeliveriesScreen(
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    val parcelsList by viewModel.parcels.collectAsState()
    val scope = rememberCoroutineScope()

    var showPreferencesDialog by remember { mutableStateOf(false) }
    var activePreferenceTrackingNum by remember { mutableStateOf("") }

    // Pref states
    var safePlace by remember { mutableStateOf("") }
    var neighbourName by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var collectionPoint by remember { mutableStateOf("") }
    var redeliveryDate by remember { mutableStateOf("") }

    if (showPreferencesDialog) {
        AlertDialog(
            onDismissRequest = { showPreferencesDialog = false },
            title = { Text("Manage Delivery Preferences") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Set instructions for parcel #$activePreferenceTrackingNum", fontSize = 12.sp, color = Color.Gray)
                    OutlinedTextField(
                        value = safePlace, onValueChange = { safePlace = it },
                        label = { Text("Safe Place designation") }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = neighbourName, onValueChange = { neighbourName = it },
                        label = { Text("Preferred neighbour name") }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = instructions, onValueChange = { instructions = it },
                        label = { Text("Specific Courier Instructions") }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = collectionPoint, onValueChange = { collectionPoint = it },
                        label = { Text("Drop-off Collection Point (e.g. Broadway)") }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = redeliveryDate, onValueChange = { redeliveryDate = it },
                        label = { Text("Reschedule delivery date (Optional)") }, modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            viewModel.updateDeliveryPreferences(
                                activePreferenceTrackingNum,
                                safePlace, neighbourName, redeliveryDate, instructions, collectionPoint
                            )
                            showPreferencesDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed)
                ) {
                    Text("Save preferences")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPreferencesDialog = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalMailWarmBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "My Active Deliveries",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = RoyalMailCharcoal
            )
        }

        // Filter active vs historical
        val activeDeliveries = parcelsList.filter { it.currentStatus != ParcelStatus.DELIVERED && !it.isReturn }
        val recentDeliveries = parcelsList.filter { it.currentStatus == ParcelStatus.DELIVERED }

        item {
            Text("ARRIVING TODAY", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }

        if (activeDeliveries.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No active parcels on route today.", modifier = Modifier.padding(16.dp), color = Color.Gray)
                }
            }
        } else {
            items(activeDeliveries) { parcel ->
                DeliveryParcelCard(
                    parcel = parcel,
                    onManagePrefsClick = {
                        activePreferenceTrackingNum = parcel.trackingNumber
                        safePlace = parcel.safePlace
                        neighbourName = parcel.neighbourName
                        instructions = parcel.deliveryInstructions
                        collectionPoint = parcel.collectionPoint
                        redeliveryDate = parcel.redeliveryDate
                        showPreferencesDialog = true
                    },
                    onTrackClick = {
                        viewModel.searchParcel(parcel.trackingNumber)
                        viewModel.setScreen(AppScreen.TRACKING)
                    }
                )
            }
        }

        item {
            Text("RECENT HISTORY", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }

        if (recentDeliveries.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No recent completed deliveries in history.", modifier = Modifier.padding(16.dp), color = Color.Gray)
                }
            }
        } else {
            items(recentDeliveries) { parcel ->
                DeliveryParcelCard(
                    parcel = parcel,
                    onManagePrefsClick = null,
                    onTrackClick = {
                        viewModel.searchParcel(parcel.trackingNumber)
                        viewModel.setScreen(AppScreen.TRACKING)
                    }
                )
            }
        }
    }
}

@Composable
fun DeliveryParcelCard(
    parcel: Parcel,
    onManagePrefsClick: (() -> Unit)?,
    onTrackClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Parcel Reference", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text("#" + parcel.trackingNumber, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (parcel.currentStatus == ParcelStatus.DELIVERED) Color(0xFFE2F3E7) else Color(0xFFFFF7E6)
                    )
                ) {
                    Text(
                        text = parcel.currentStatus.name.replace("_", " "),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = if (parcel.currentStatus == ParcelStatus.DELIVERED) Color(0xFF107C3B) else Color(0xFFB25E00),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider()
            Spacer(modifier = Modifier.height(10.dp))

            AttributeRow("Service Tier", parcel.service.name)
            AttributeRow("Estimated Arrival", parcel.estimatedDelivery)

            // Preferences list if set
            if (parcel.safePlace.isNotEmpty() || parcel.neighbourName.isNotEmpty() || parcel.deliveryInstructions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = RoyalMailGold.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, RoyalMailGold.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("Active Delivery Preferences:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalMailCharcoal)
                        if (parcel.safePlace.isNotEmpty()) Text("• Safe Place: ${parcel.safePlace}", fontSize = 11.sp)
                        if (parcel.neighbourName.isNotEmpty()) Text("• Neighbour Name: ${parcel.neighbourName}", fontSize = 11.sp)
                        if (parcel.deliveryInstructions.isNotEmpty()) Text("• Instructions: ${parcel.deliveryInstructions}", fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onTrackClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Track timeline", fontSize = 12.sp)
                }

                if (onManagePrefsClick != null) {
                    OutlinedButton(
                        onClick = onManagePrefsClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalMailRed),
                        border = BorderStroke(1.dp, RoyalMailRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Manage options", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}


// --- 5. BOOK A COLLECTION SCREEN ---
@Composable
fun CollectionScreen(
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    val successState by viewModel.collectionSuccess.collectAsState()
    val success = successState
    val parcelCount by viewModel.collectionParcelCount.collectAsState()
    val collectionDate by viewModel.collectionDate.collectAsState()
    val timeWindow by viewModel.collectionTimeWindow.collectAsState()
    val addresses = viewModel.getAddresses()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalMailWarmBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Book Parcel Courier Collection",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = RoyalMailCharcoal
            )
        }

        if (success == null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("COLLECTION PARAMETERS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Select Collection Address", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        addresses.forEachIndexed { idx, address ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                RadioButton(
                                    selected = viewModel.collectionAddressIndex.value == idx,
                                    onClick = { viewModel.collectionAddressIndex.value = idx }
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    Text(address.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("${address.line1}, ${address.city} (${address.postcode})", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = parcelCount, onValueChange = { viewModel.collectionParcelCount.value = it },
                            label = { Text("Number of Parcels") }, modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Select Date Selection", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                            listOf("Today", "Tomorrow", "Next Business Day").forEach { date ->
                                FilterChip(
                                    selected = collectionDate == date,
                                    onClick = { viewModel.collectionDate.value = date },
                                    label = { Text(date) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Preferred Pickup Time Window", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 6.dp)) {
                            listOf("08:00–12:00", "12:00–16:00", "16:00–20:00").forEach { window ->
                                FilterChip(
                                    selected = timeWindow == window,
                                    onClick = { viewModel.collectionTimeWindow.value = window },
                                    label = { Text(window) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(12.dp))

                        val count = parcelCount.toIntOrNull() ?: 1
                        val calcCost = count * 0.50 + 1.50
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Service Charge", fontWeight = FontWeight.Bold)
                            Text(String.format("£%.2f", calcCost), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = RoyalMailRed)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.confirmBookCollection() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed)
                        ) {
                            Text("Book Collection", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Confirmation Screen
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.Green.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, "Booked", tint = Color(0xFF107C3B), modifier = Modifier.size(54.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Collection Booked Successfully", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Courier has been requested and booked on our local routing manifest.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(16.dp))

                        ResponsiveResultRow("Reference Number", success.reference)
                        ResponsiveResultRow("Date of Pickup", success.preferredDate)
                        ResponsiveResultRow("Pickup Time Window", success.timeWindow)
                        ResponsiveResultRow("Number of Parcels", success.parcelCount.toString())
                        ResponsiveResultRow("Total Charged", String.format("£%.2f", success.price))

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.resetCollectionForm() },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Book another collection")
                        }
                    }
                }
            }
        }
    }
}


// --- 6. RETURNS PORTAL SCREEN ---
@Composable
fun ReturnsScreen(
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    val successState by viewModel.returnSuccess.collectAsState()
    val orderNumber by viewModel.returnOrderNumber.collectAsState()
    val reason by viewModel.returnReason.collectAsState()
    val rMethod by viewModel.returnMethod.collectAsState()
    val selection by viewModel.returnParcelSelection.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalMailWarmBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "E-Commerce Returns Portal",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = RoyalMailCharcoal
            )
        }

        if (successState == null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("REQUEST AN ITEM RETURN", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = orderNumber, onValueChange = { viewModel.returnOrderNumber.value = it },
                            label = { Text("E-Commerce Order Number") }, modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("e.g. ORD-98412") }
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Select Parcel for Return", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        listOf("Seeded Order #RM10293", "Product Item from Apex Logistics", "Other Specific item").forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selection == item, onClick = { viewModel.returnParcelSelection.value = item })
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(item, fontSize = 13.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Reason for Return Request", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                            listOf("Damaged", "Incorrect item", "Size fit", "Other").forEach { r ->
                                FilterChip(
                                    selected = reason == r,
                                    onClick = { viewModel.returnReason.value = r },
                                    label = { Text(r) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Return Logistics Method", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                            listOf("Drop off at Post Office", "Courier Home Collection").forEach { method ->
                                FilterChip(
                                    selected = rMethod == method,
                                    onClick = { viewModel.returnMethod.value = method },
                                    label = { Text(method) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.confirmRequestReturn() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed)
                        ) {
                            Text("Generate Return Label", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Return label confirmation
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.Green.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, "Return Generated", tint = Color(0xFF107C3B), modifier = Modifier.size(54.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Return Authorised", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Your return reference RET-992147 was processed. Attach the label generated below and complete.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(16.dp))

                        ResponsiveResultRow("Return Reference", successState!!.reference)
                        ResponsiveResultRow("Logistics Return Code", successState!!.trackingNumber)
                        ResponsiveResultRow("Order Reference ID", successState!!.orderNumber)
                        ResponsiveResultRow("Return Method", successState!!.returnMethod)
                        ResponsiveResultRow("Reason Description", successState!!.reason)

                        Spacer(modifier = Modifier.height(16.dp))
                        BarcodeGenerator(successState!!.trackingNumber)

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.resetReturnsForm() },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Process another Return")
                        }
                    }
                }
            }
        }
    }
}
