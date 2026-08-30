package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ParcelStatus
import com.example.domain.TrackingEvent
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

// Brand Theme Colors
val RoyalMailRed = Color(0xFFD21F3C)
val RoyalMailCharcoal = Color(0xFF1A1C1E)
val RoyalMailWarmBackground = Color(0xFFFDFBFF)
val RoyalMailWhite = Color(0xFFFFFFFF)
val RoyalMailGold = Color(0xFFF5A623)

// Bento Grid Design Tokens
val BentoGray = Color(0xFFF4F3F7)
val BentoBorder = Color(0xFFE1E2EC)
val BentoLightRed = Color(0xFFFDE7E9)
val BentoLightRedBorder = Color(0xFFF8B4B9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoyalMailHeader(
    title: String,
    notificationCount: Int,
    onNotificationClick: () -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onBackClick == null) {
                    // Custom 'P' Brand Badge
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(RoyalMailRed, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "P",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }
                
                // Bold tracking-tight brand title
                Row {
                    Text(
                        text = "POSTAL",
                        color = RoyalMailCharcoal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "UK",
                        color = RoyalMailRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = (-0.5).sp
                    )
                }
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = RoyalMailCharcoal
                    )
                }
            }
        },
        actions = {
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .clickable { onNotificationClick() }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = RoyalMailCharcoal,
                    modifier = Modifier.size(26.dp)
                )
                if (notificationCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-4).dp)
                            .background(RoyalMailRed, CircleShape)
                            .size(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = notificationCount.toString(),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = RoyalMailWarmBackground
        )
    )
}

// Draw a highly realistic shipment barcode directly on screen
@Composable
fun BarcodeGenerator(
    data: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                val seed = data.hashCode()
                val random = java.util.Random(seed.toLong())
                val width = size.width
                val height = size.height
                
                var currentX = 10f
                val padding = 10f
                val drawableWidth = width - (padding * 2)
                
                while (currentX < drawableWidth) {
                    // Randomly decide thick or thin black lines
                    val isThick = random.nextBoolean()
                    val isGap = random.nextBoolean() && random.nextBoolean() // smaller chance of gaps
                    
                    val lineWidth = if (isThick) 12f else 4f
                    val gapWidth = if (isGap) 16f else 6f
                    
                    if (!isGap) {
                        drawLine(
                            color = Color.Black,
                            start = Offset(currentX, 0f),
                            end = Offset(currentX, height),
                            strokeWidth = lineWidth
                        )
                    }
                    currentX += lineWidth + gapWidth
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = data.uppercase(),
                fontSize = 14.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Draw a mock QR code for high-fidelity scanning and logistics labels
@Composable
fun QRCodeGenerator(
    data: String,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(90.dp)
            .background(Color.White)
            .border(1.dp, Color.LightGray)
            .padding(6.dp)
    ) {
        val size = size.width
        val seed = data.hashCode().toLong()
        val random = java.util.Random(seed)
        val cells = 15
        val cellSize = size / cells

        // Draw outer tracking boxes
        for (x in 0..14) {
            for (y in 0..14) {
                // Tracking corners
                val isCorner = (x < 4 && y < 4) || (x >= 11 && y < 4) || (x < 4 && y >= 11)
                val isCornerBorder = (x == 0 || x == 3 || y == 0 || y == 3) && (x < 4 && y < 4) ||
                                     (x == 11 || x == 14 || y == 0 || y == 3) && (x >= 11 && y < 4) ||
                                     (x == 0 || x == 3 || y == 11 || y == 14) && (x < 4 && y >= 11)
                val isCornerCenter = (x == 1.5.toInt() || x == 2) && (y == 1.5.toInt() || y == 2) && (x < 4 && y < 4) ||
                                     (x == 12 || x == 13) && (y == 1.5.toInt() || y == 2) && (x >= 11 && y < 4) ||
                                     (x == 1.5.toInt() || x == 2) && (y == 12 || y == 13) && (x < 4 && y >= 11)

                if (isCorner) {
                    if (isCornerBorder || isCornerCenter) {
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(x * cellSize, y * cellSize),
                            size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
                        )
                    }
                } else {
                    // Random cells
                    if (random.nextBoolean()) {
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(x * cellSize, y * cellSize),
                            size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
                        )
                    }
                }
            }
        }
    }
}

// Visual State Timeline Stepper for tracking history
@Composable
fun TrackingTimeline(
    history: List<TrackingEvent>,
    currentStatus: ParcelStatus
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        history.forEachIndexed { index, event ->
            val isCurrent = event.status == currentStatus
            val isCompleted = index < history.size - 1 || isCurrent

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Draw Timeline Node
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(36.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(
                                color = if (isCurrent) RoyalMailRed else if (isCompleted) Color.Gray else Color.LightGray,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted && !isCurrent) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Completed",
                                tint = Color.White,
                                modifier = Modifier.size(10.dp)
                            )
                        } else if (isCurrent) {
                            // Pulsing core
                            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                            val scale by infiniteTransition.animateFloat(
                                initialValue = 0.6f,
                                targetValue = 1.0f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1000, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "scale"
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(RoyalMailGold, CircleShape)
                            )
                        }
                    }

                    // Vertical line to next node
                    if (index < history.size - 1) {
                        Canvas(
                            modifier = Modifier
                                .height(50.dp)
                                .width(2.dp)
                        ) {
                            drawLine(
                                color = if (isCompleted) Color.Gray else Color.LightGray,
                                start = Offset(0f, 0f),
                                end = Offset(0f, size.height),
                                strokeWidth = 4f,
                                pathEffect = if (!isCompleted) PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Detail card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) RoyalMailWhite else RoyalMailWarmBackground
                    ),
                    elevation = if (isCurrent) CardDefaults.cardElevation(defaultElevation = 2.dp) else CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = if (isCurrent) BorderStroke(1.dp, RoyalMailRed.copy(alpha = 0.5f)) else null
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = event.status.name.replace("_", " "),
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isCurrent) RoyalMailRed else Color.DarkGray,
                                fontSize = 14.sp
                            )
                            val sdf = SimpleDateFormat("HH:mm", Locale.UK)
                            val dateStr = sdf.format(Date(event.timestamp))
                            Text(
                                text = dateStr,
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = event.description,
                            fontSize = 13.sp,
                            color = if (isCurrent) Color.Black else Color.DarkGray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = "Location",
                                tint = Color.Gray,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = event.locationName,
                                fontSize = 12.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

// Shimmer skeleton loader for database and tracking queries
@Composable
fun ShimmerSkeletonItem(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.LightGray.copy(alpha = alpha)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(18.dp)
                    .background(Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(14.dp)
                    .background(Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(14.dp)
                    .background(Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            )
        }
    }
}
