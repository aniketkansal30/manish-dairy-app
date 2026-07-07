package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.SyncStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    viewModel: MainViewModel,
    onNavigateToBranchSelection: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("Home") }
    val currentBranch by viewModel.currentBranch.collectAsState()
    val syncState by viewModel.syncState.collectAsState()

    // Listening to sync results
    LaunchedEffect(syncState) {
        when (syncState) {
            is SyncStatus.Success -> {
                Toast.makeText(context, (syncState as SyncStatus.Success).message, Toast.LENGTH_SHORT).show()
                viewModel.resetSyncState()
            }
            is SyncStatus.Error -> {
                Toast.makeText(context, "Sync Failed: ${(syncState as SyncStatus.Error).message}", Toast.LENGTH_LONG).show()
                viewModel.resetSyncState()
            }
            else -> {}
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_app_container")
            .background(MaterialTheme.colorScheme.background),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32))
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(
                            bottomStart = 32.dp,
                            bottomEnd = 32.dp
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (selectedTab == "Home") "Welcome back" else "Dairy Portal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.75f),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (selectedTab == "Home") "Manish Dairy" else selectedTab,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = (-0.5).sp
                        )
                    }

                    Row(
                        modifier = Modifier
                            .background(
                                color = Color.White.copy(alpha = 0.15f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.triggerSync() }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🐄", fontSize = 16.sp)
                        Column {
                            Text(
                                "BRANCH",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.7f),
                                lineHeight = 8.sp
                            )
                            Text(
                                currentBranch?.name ?: "Main",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                lineHeight = 11.sp
                            )
                        }
                        if (syncState is SyncStatus.Syncing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.5.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val tabs = listOf(
                    NavigationTab("Home", Icons.Default.Home, "Home Screen"),
                    NavigationTab("Customers", Icons.Default.People, "Suppliers Ledger"),
                    NavigationTab("Milk Collection", Icons.Default.WaterDrop, "Record Intake"),
                    NavigationTab("Billing", Icons.Default.ReceiptLong, "Invoicing"),
                    NavigationTab("Profile", Icons.Default.Person, "Portal Settings")
                )

                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab.name,
                        onClick = { selectedTab = tab.name },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.contentDescription) },
                        label = { Text(tab.name, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("nav_item_${tab.name.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }
    ) { innerPadding ->
        // Constrain content width to 600dp max on large foldable/tablet layouts for premium ergonomics
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 600.dp)
            ) {
                // Screen state switcher mapping
                when (selectedTab) {
                    "Home" -> DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToTab = { selectedTab = it }
                    )
                    "Customers" -> CustomerManagementScreen(viewModel = viewModel)
                    "Milk Collection" -> MilkCollectionScreen(viewModel = viewModel)
                    "Billing" -> BillingScreen(viewModel = viewModel)
                    "Profile" -> ProfileScreen(
                        viewModel = viewModel,
                        onNavigateToBranchSelection = onNavigateToBranchSelection,
                        onNavigateToLogin = onNavigateToLogin
                    )
                }
            }
        }
    }
}

data class NavigationTab(
    val name: String,
    val icon: ImageVector,
    val contentDescription: String
)
