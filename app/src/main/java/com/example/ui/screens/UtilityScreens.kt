package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.*
import com.example.ui.*
import com.example.ui.components.*
import java.text.SimpleDateFormat
import java.util.*

// --- 1. POSTAL LOCATOR SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocatorScreen(
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    val selectedLoc by viewModel.selectedLocation.collectAsState()
    val activeTypeFilter by viewModel.locationFilterType.collectAsState()
    val activeServices by viewModel.locationFilterServices.collectAsState()

    val filteredLocations = viewModel.getFilteredLocations()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalMailWarmBackground)
    ) {
        // High-Fidelity GPS "Map" Canvas Illustration
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color(0xFFE5E9F0))
                .border(BorderStroke(1.dp, Color.LightGray))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                // Draw roads
                drawLine(Color.White, Offset(0f, height * 0.4f), Offset(width, height * 0.4f), strokeWidth = 35f)
                drawLine(Color.White, Offset(width * 0.3f, 0f), Offset(width * 0.3f, height), strokeWidth = 35f)
                drawLine(Color.White, Offset(width * 0.7f, 0f), Offset(width * 0.7f, height), strokeWidth = 25f)

                // Grid divisions
                drawCircle(
                    color = Color(0xFF81A1C1).copy(alpha = 0.3f),
                    radius = 80f,
                    center = Offset(width * 0.3f, height * 0.4f),
                    style = Stroke(2f)
                )

                // User Location Dot
                drawCircle(
                    color = Color(0xFF5E81AC),
                    radius = 12f,
                    center = Offset(width * 0.3f, height * 0.4f)
                )
                drawCircle(
                    color = Color(0xFF5E81AC).copy(alpha = 0.4f),
                    radius = 24f,
                    center = Offset(width * 0.3f, height * 0.4f),
                    style = Stroke(4f)
                )

                // Branch Locations Pin Markers
                filteredLocations.forEach { loc ->
                    val x = width * 0.5f + (loc.longitude * 40f).toFloat()
                    val y = height * 0.5f - (loc.latitude * 40f).toFloat()
                    
                    val isSelected = loc.id == selectedLoc?.id
                    
                    drawCircle(
                        color = if (isSelected) RoyalMailRed else Color(0xFFD08770),
                        radius = if (isSelected) 14f else 10f,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = if (isSelected) 6f else 4f,
                        center = Offset(x, y)
                    )
                }
            }

            Text(
                "GPS Service Map Preview",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .background(RoyalMailCharcoal.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                color = Color.White,
                fontSize = 10.sp
            )
        }

        // Horizontal filter scroll row
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalMailWhite)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text("FILTER SERVICE POINTS", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("All", "Post Office", "Parcel Shop", "Drop-off point", "Collection point", "Delivery Office").forEach { type ->
                    FilterChip(
                        selected = activeTypeFilter == type,
                        onClick = { viewModel.setLocationFilter(type) },
                        label = { Text(type, fontSize = 12.sp) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Label printing", "Returns", "Collections", "Accessibility").forEach { svc ->
                    val isChecked = activeServices.contains(svc)
                    FilterChip(
                        selected = isChecked,
                        onClick = { viewModel.toggleLocationServiceFilter(svc) },
                        label = { Text(svc, fontSize = 11.sp) },
                        leadingIcon = {
                            if (isChecked) Icon(Icons.Default.Check, "Checked", modifier = Modifier.size(12.dp))
                        }
                    )
                }
            }
        }

        Divider()

        // Selected detail overlay or listing
        Row(modifier = Modifier.weight(1f)) {
            // Adaptive split: List is shown, detail is shown below or side
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredLocations) { loc ->
                    val isSelected = loc.id == selectedLoc?.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectLocation(loc) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f)
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) RoyalMailRed else Color.LightGray.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(loc.name, fontWeight = FontWeight.Bold, color = RoyalMailCharcoal, fontSize = 14.sp)
                                Text(String.format("%.1f mi", loc.distanceMiles), fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            }
                            Text(loc.type, fontSize = 11.sp, color = RoyalMailRed, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(loc.address, fontSize = 12.sp, color = Color.DarkGray)
                            
                            if (loc.isOpenNow) {
                                Text("Open Now (until ${loc.openingHours.split("-").last().trim()})", fontSize = 11.sp, color = Color(0xFF107C3B), fontWeight = FontWeight.Bold)
                            } else {
                                Text("Closed", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Right Pane Detail if selected and screen is wide
            selectedLoc?.let { loc ->
                Card(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
                        .padding(start = 4.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(loc.type.uppercase(), color = RoyalMailRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(loc.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RoyalMailCharcoal)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(loc.address, fontSize = 13.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(12.dp))

                        Text("OPENING HOURS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text(loc.openingHours, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("AVAILABLE SERVICES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        loc.services.forEach { service ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, "Service Check", tint = Color(0xFF107C3B), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(service, fontSize = 12.sp, color = RoyalMailCharcoal)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { /* Simulated Map Directions */ },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalMailCharcoal)
                        ) {
                            Icon(Icons.Default.Place, "Directions")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Get GPS Directions", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}


// --- 2. CUSTOMER ACCOUNT & ADDRESS BOOK ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    val cust by viewModel.customer.collectAsState()
    val notificationLog by viewModel.notifications.collectAsState()
    val addresses = viewModel.getAddresses()

    var showAddAddressDialog by remember { mutableStateOf(false) }
    var newAddrName by remember { mutableStateOf("") }
    var newAddrLine1 by remember { mutableStateOf("") }
    var newAddrCity by remember { mutableStateOf("") }
    var newAddrPostcode by remember { mutableStateOf("") }
    var newAddrCategory by remember { mutableStateOf("Home") }
    var validationError by remember { mutableStateOf("") }

    if (showAddAddressDialog) {
        AlertDialog(
            onDismissRequest = { showAddAddressDialog = false },
            title = { Text("Add Saved Address") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (validationError.isNotEmpty()) {
                        Text(validationError, color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(value = newAddrName, onValueChange = { newAddrName = it }, label = { Text("Name / Reference") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newAddrLine1, onValueChange = { newAddrLine1 = it }, label = { Text("Address Line 1") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newAddrCity, onValueChange = { newAddrCity = it }, label = { Text("Town / City") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newAddrPostcode, onValueChange = { newAddrPostcode = it }, label = { Text("UK Postcode") }, modifier = Modifier.fillMaxWidth())
                    
                    Text("Category", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Home", "Work", "Family", "Business").forEach { cat ->
                            FilterChip(selected = newAddrCategory == cat, onClick = { newAddrCategory = cat }, label = { Text(cat) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val result = viewModel.saveNewAddress(newAddrName, newAddrLine1, newAddrCity, newAddrPostcode, newAddrCategory)
                        if (result.first) {
                            showAddAddressDialog = false
                            validationError = ""
                        } else {
                            validationError = result.second
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed)
                ) {
                    Text("Save Address")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAddressDialog = false }) { Text("Cancel") }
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
        // Customer profile header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalMailCharcoal)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(RoyalMailGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cust.name.split(" ").map { it.take(1) }.joinToString(""),
                            color = RoyalMailCharcoal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(cust.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(cust.email, color = Color.LightGray, fontSize = 12.sp)
                        Text("Account Type: ${cust.accountType}", color = RoyalMailGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Saved Addresses Address Book
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved Address Book", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RoyalMailCharcoal)
                TextButton(onClick = { showAddAddressDialog = true }) {
                    Icon(Icons.Default.Add, "Add")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Address", color = RoyalMailRed)
                }
            }
        }

        items(addresses) { addr ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when (addr.type) {
                            "Home" -> Icons.Default.Home
                            "Work" -> Icons.Default.Place
                            "Family" -> Icons.Default.AccountBox
                            else -> Icons.Default.Star
                        },
                        contentDescription = "Addr type",
                        tint = RoyalMailRed,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(addr.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${addr.line1}, ${addr.city}", fontSize = 12.sp, color = Color.DarkGray)
                        Text(addr.postcode, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Notification Log list
        item {
            Text("Notification Preferences & Log", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = RoyalMailCharcoal)
        }

        items(notificationLog) { notification ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(notification.text, fontSize = 12.sp, color = RoyalMailCharcoal)
                    Spacer(modifier = Modifier.height(4.dp))
                    val date = Date(notification.timestamp)
                    val format = SimpleDateFormat("dd MMM, HH:mm", Locale.UK)
                    Text(format.format(date), fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }
}


// --- 3. BARCODE & QR SCANNING SCREEN (SIMULATION) ---
@Composable
fun ScanningScreen(
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    var manualCodeInput by remember { mutableStateOf("") }
    
    // Laser scanning bar animation
    val infiniteTransition = rememberInfiniteTransition(label = "laser")
    val laserY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserY"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalMailCharcoal)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Simulated Barcode Scanner",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Aim target scanning lens at shipping barcodes or QR identifiers",
                color = Color.LightGray,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        // Live Simulated Viewfinder Frame with animated laser
        Box(
            modifier = Modifier
                .size(width = 280.dp, height = 240.dp)
                .border(BorderStroke(3.dp, RoyalMailGold), RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
        ) {
            // Viewfinder Grid Background
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 30f
                var x = 0f
                while (x < size.width) {
                    drawLine(Color.DarkGray.copy(alpha = 0.3f), Offset(x, 0f), Offset(x, size.height))
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(Color.DarkGray.copy(alpha = 0.3f), Offset(0f, y), Offset(size.width, y))
                    y += step
                }
            }

            // Green Scanning Laser line moving
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.TopCenter)
                    .offset(y = 240.dp * laserY)
                    .background(Color.Green)
            )

            Text(
                "CAMERA ACTIVE",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .background(Color.Red, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Sample codes for immediate scanning
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("TAP SAMPLE TO EMULATE SCAN", color = RoyalMailGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.scanMockCode("RM10293") },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed)
                ) {
                    Text("Scan RM10293")
                }
                Button(
                    onClick = { viewModel.scanMockCode("RM10942") },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed)
                ) {
                    Text("Scan RM10942")
                }
            }
        }

        // Manual Entry Fallback inputs
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("MANUAL ENTRY FALLBACK", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = manualCodeInput,
                        onValueChange = { manualCodeInput = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Enter reference manual code", color = Color.LightGray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalMailRed,
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            viewModel.scanMockCode(manualCodeInput)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed)
                    ) {
                        Text("Search")
                    }
                }
            }
        }
    }
}
