package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppScreen
import com.example.ui.PostalViewModel
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: PostalViewModel = viewModel()
                PostalMainLayout(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostalMainLayout(viewModel: PostalViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val notificationCount by viewModel.notifications.collectAsState()

    // Screen configuration for tablet detection
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    val backClickAction: (() -> Unit)? = if (currentScreen != AppScreen.HOME) {
        { viewModel.setScreen(AppScreen.HOME) }
    } else {
        null
    }

    Scaffold(
        topBar = {
            RoyalMailHeader(
                title = "POSTAL UK",
                notificationCount = notificationCount.size,
                onNotificationClick = { viewModel.setScreen(AppScreen.ACCOUNT) },
                onBackClick = backClickAction
            )
        },
        bottomBar = {
            // Only show bottom bar on phone/compact screens, and only for main navigation
            if (!isTablet) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.HOME,
                        onClick = { viewModel.setScreen(AppScreen.HOME) },
                        icon = { Icon(Icons.Default.Home, "Home") },
                        label = { Text("Home", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RoyalMailRed,
                            selectedTextColor = RoyalMailRed,
                            indicatorColor = RoyalMailRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.TRACKING,
                        onClick = { viewModel.setScreen(AppScreen.TRACKING) },
                        icon = { Icon(Icons.Default.Search, "Track") },
                        label = { Text("Track", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RoyalMailRed,
                            selectedTextColor = RoyalMailRed,
                            indicatorColor = RoyalMailRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.DELIVERIES,
                        onClick = { viewModel.setScreen(AppScreen.DELIVERIES) },
                        icon = { Icon(Icons.Default.List, "Deliveries") },
                        label = { Text("Deliveries", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RoyalMailRed,
                            selectedTextColor = RoyalMailRed,
                            indicatorColor = RoyalMailRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.LOCATIONS,
                        onClick = { viewModel.setScreen(AppScreen.LOCATIONS) },
                        icon = { Icon(Icons.Default.Place, "Locator") },
                        label = { Text("Locator", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RoyalMailRed,
                            selectedTextColor = RoyalMailRed,
                            indicatorColor = RoyalMailRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == AppScreen.BUSINESS,
                        onClick = { viewModel.setScreen(AppScreen.BUSINESS) },
                        icon = { Icon(Icons.Default.Star, "Business") },
                        label = { Text("Business", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RoyalMailRed,
                            selectedTextColor = RoyalMailRed,
                            indicatorColor = RoyalMailRed.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tablet Left-Side Navigation Rail
            if (isTablet) {
                NavigationRail(
                    containerColor = Color.White,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    NavigationRailItem(
                        selected = currentScreen == AppScreen.HOME,
                        onClick = { viewModel.setScreen(AppScreen.HOME) },
                        icon = { Icon(Icons.Default.Home, "Home") },
                        label = { Text("Home") },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = RoyalMailRed,
                            indicatorColor = RoyalMailRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationRailItem(
                        selected = currentScreen == AppScreen.TRACKING,
                        onClick = { viewModel.setScreen(AppScreen.TRACKING) },
                        icon = { Icon(Icons.Default.Search, "Track") },
                        label = { Text("Track") },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = RoyalMailRed,
                            indicatorColor = RoyalMailRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationRailItem(
                        selected = currentScreen == AppScreen.DELIVERIES,
                        onClick = { viewModel.setScreen(AppScreen.DELIVERIES) },
                        icon = { Icon(Icons.Default.List, "Deliveries") },
                        label = { Text("Deliveries") },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = RoyalMailRed,
                            indicatorColor = RoyalMailRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationRailItem(
                        selected = currentScreen == AppScreen.LOCATIONS,
                        onClick = { viewModel.setScreen(AppScreen.LOCATIONS) },
                        icon = { Icon(Icons.Default.Place, "Locator") },
                        label = { Text("Locator") },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = RoyalMailRed,
                            indicatorColor = RoyalMailRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationRailItem(
                        selected = currentScreen == AppScreen.BUSINESS,
                        onClick = { viewModel.setScreen(AppScreen.BUSINESS) },
                        icon = { Icon(Icons.Default.Star, "Business") },
                        label = { Text("Business") },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = RoyalMailRed,
                            indicatorColor = RoyalMailRed.copy(alpha = 0.1f)
                        )
                    )
                }
            }

            // Main Active Screen Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(viewModel)
                        AppScreen.TRACKING -> TrackingScreen(viewModel)
                        AppScreen.SENDING -> SendingScreen(viewModel)
                        AppScreen.DELIVERIES -> DeliveriesScreen(viewModel)
                        AppScreen.COLLECTIONS -> CollectionScreen(viewModel)
                        AppScreen.RETURNS -> ReturnsScreen(viewModel)
                        AppScreen.LOCATIONS -> LocatorScreen(viewModel)
                        AppScreen.ACCOUNT -> AccountScreen(viewModel)
                        AppScreen.BUSINESS -> BusinessScreen(viewModel)
                        AppScreen.SCANNING -> ScanningScreen(viewModel)
                    }
                }
            }
        }
    }
}
