package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.*
import com.example.ui.*
import com.example.ui.components.*

@Composable
fun BusinessScreen(
    viewModel: PostalViewModel,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.businessStats.collectAsState()
    val bulkState by viewModel.bulkState.collectAsState()
    val bulkRows by viewModel.bulkShipments.collectAsState()
    val logs by viewModel.bulkValidationResults.collectAsState()
    val bulkPriceTotal by viewModel.bulkPostageTotal.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalMailWarmBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Business Profile Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Enterprise Shipping Center",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = RoyalMailCharcoal
                    )
                    Text("Jenkins E-Commerce Ltd • Account #RMS-772914", fontSize = 12.sp, color = Color.Gray)
                }
                Card(colors = CardDefaults.cardColors(containerColor = RoyalMailGold.copy(alpha = 0.15f))) {
                    Text(
                        "Enterprise Tier",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = RoyalMailCharcoal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Metrics Dashboard Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard("SHIPMENTS TODAY", stats.shipmentsToday.toString(), Icons.Default.Send, Modifier.weight(1f))
                MetricCard("IN TRANSIT", stats.inTransit.toString(), Icons.Default.PlayArrow, Modifier.weight(1f))
                MetricCard("DELIVERED", stats.delivered.toString(), Icons.Default.Check, Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricCard("RETURNS", stats.returns.toString(), Icons.Default.Refresh, Modifier.weight(1f))
                MetricCard("COLLECTIONS", stats.collections.toString(), Icons.Default.DateRange, Modifier.weight(1f))
            }
        }

        // Bulk CSV Shipping Module
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Bulk Shipping & CSV Dispatch Workflow",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = RoyalMailCharcoal
                    )
                    Text(
                        "Upload bulk manifests, validate, calculate postage, and batch generate labels in seconds.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    when (bulkState) {
                        "IDLE" -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(RoyalMailWarmBackground, RoundedCornerShape(8.dp))
                                    .border(BorderStroke(1.dp, Color.LightGray), RoundedCornerShape(8.dp))
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Add, "CSV Upload", tint = Color.Gray, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("No Manifest Uploaded", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Upload your recipient database CSV to begin.", fontSize = 11.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { viewModel.importCSVData() },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed)
                                ) {
                                    Text("Simulate CSV Import")
                                }
                            }
                        }
                        "UPLOADED" -> {
                            Column {
                                Text("CSV IMPORT SUCCESSFUL", color = Color(0xFF107C3B), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("${bulkRows.size} rows successfully uploaded from file 'manifest_dispatches.csv'.", fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(12.dp))

                                // Draw table preview of first 3 rows
                                TableRowPreviewHeader()
                                bulkRows.take(3).forEach { row -> TableRowPreview(row) }
                                if (bulkRows.size > 3) {
                                    Text("... and ${bulkRows.size - 3} more records", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.validateBulkAddresses() },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Validate Addresses")
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.clearBulkImport() },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray),
                                        border = BorderStroke(1.dp, Color.Gray),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Clear")
                                    }
                                }
                            }
                        }
                        "VALIDATED" -> {
                            Column {
                                Text("VALIDATION RESULTS LOGS", color = RoyalMailGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(6.dp))

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = RoyalMailCharcoal),
                                    modifier = Modifier.fillMaxWidth().height(100.dp)
                                ) {
                                    LazyColumn(modifier = Modifier.padding(10.dp)) {
                                        items(logs) { log ->
                                            Text(log, color = Color.LightGray, fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Postage Cost (Batch)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(String.format("£%.2f", bulkPriceTotal), fontSize = 18.sp, fontWeight = FontWeight.Black, color = RoyalMailRed)
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.purchaseBulkPostage() },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalMailRed),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Purchase Bulk")
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.clearBulkImport() },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray),
                                        border = BorderStroke(1.dp, Color.Gray),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Clear")
                                    }
                                }
                            }
                        }
                        "PAID" -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.CheckCircle, "Dispatched", tint = Color(0xFF107C3B), modifier = Modifier.size(44.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Bulk Shipping Dispatched", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Labels and manifests registered on local sorting grids.", fontSize = 11.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(12.dp))

                                // Display bulk printing manifest receipts
                                Button(
                                    onClick = { viewModel.clearBulkImport() },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalMailCharcoal),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Discharge Batch & Create New Manifest")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Icon(imageVector = icon, contentDescription = label, tint = RoyalMailRed, modifier = Modifier.size(16.dp))
            }
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Black, color = RoyalMailCharcoal)
        }
    }
}

@Composable
fun TableRowPreviewHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RoyalMailCharcoal)
            .padding(8.dp)
    ) {
        Text("Recipient", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
        Text("City", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text("Postcode", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text("Weight", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.8f))
    }
}

@Composable
fun TableRowPreview(row: BulkImportRow) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(BorderStroke(0.5.dp, Color.LightGray))
            .padding(8.dp)
    ) {
        Text(row.recipient, fontSize = 11.sp, modifier = Modifier.weight(1.2f), maxLines = 1)
        Text(row.city, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1)
        Text(row.postcode, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1)
        Text("${row.weightKg}kg", fontSize = 11.sp, modifier = Modifier.weight(0.8f))
    }
}
