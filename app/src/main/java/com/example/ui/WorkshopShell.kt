package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Upgrade
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.performSignOut
import com.example.data.UiState
import com.example.data.UserWorkshop
import com.example.data.WorkshopRepository
import com.example.game.WorkshopTab
import com.example.game.WorkshopViewModel
import com.example.ui.theme.BenchCanvas
import com.example.ui.theme.BenchOutline
import com.example.ui.theme.BenchSurface
import com.example.ui.theme.BenchSurfaceElevated
import com.example.ui.theme.InkOnAccent
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PcbEmerald
import com.example.ui.theme.ScopeCyan
import com.example.ui.theme.SolderAmber
import com.google.firebase.firestore.FirebaseFirestore

private data class NavDestination(
    val tab: WorkshopTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val navDestinations = listOf(
    NavDestination(WorkshopTab.BENCH, "Bench", Icons.Filled.Build, Icons.Outlined.Build, "nav_bench"),
    NavDestination(WorkshopTab.SCENARIOS, "Scenarios", Icons.Filled.Speed, Icons.Outlined.Speed, "nav_scenarios"),
    NavDestination(WorkshopTab.UPGRADES, "Upgrades", Icons.Filled.Upgrade, Icons.Outlined.Upgrade, "nav_upgrades"),
    NavDestination(WorkshopTab.LOG, "Shop Log", Icons.Filled.History, Icons.Outlined.History, "nav_log")
)

@Composable
fun WorkshopShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: WorkshopViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                WorkshopViewModel(WorkshopRepository(db), currentUserId)
            }
        }
    )

    val workshopState by vm.workshopState.collectAsStateWithLifecycle()
    val historyState by vm.repairHistoryState.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val session by vm.session.collectAsStateWithLifecycle()
    val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    when (val ws = workshopState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BenchCanvas),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = SolderAmber)
                    Text("Powering up your workshop...", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                }
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BenchCanvas)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = BenchSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Workshop sync error", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                        Text(ws.message, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                    }
                }
            }
        }
        is UiState.Success -> {
            val workshop = ws.data
            val activeTicket = session.activeTicket

            if (activeTicket != null) {
                // Full-screen immersive repair workbench
                WorkbenchScreen(
                    ticket = activeTicket,
                    workshop = workshop,
                    feedbackBanner = session.feedbackBanner,
                    feedbackPositive = session.feedbackPositive,
                    lastPayout = session.lastPayout,
                    viewModel = vm
                )
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize().background(BenchCanvas)) {
                    val useRail = maxWidth >= 600.dp

                    if (useRail) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            NavigationRail(
                                containerColor = BenchSurface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                navDestinations.forEach { dest ->
                                    val selected = dest.tab == selectedTab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = InkOnAccent,
                                            selectedTextColor = SolderAmber,
                                            indicatorColor = SolderAmber,
                                            unselectedIconColor = InkSecondary,
                                            unselectedTextColor = InkSecondary
                                        ),
                                        modifier = Modifier.testTag(dest.tag)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                WorkshopHudHeader(workshop = workshop)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                                        TabBody(selectedTab, workshop, session, historyState, vm) {
                                            performSignOut(credentialManager, scope)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Scaffold(
                            containerColor = BenchCanvas,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(BenchSurface)
                                        .windowInsetsPadding(WindowInsets(top = 0.dp))
                                ) {
                                    WorkshopHudHeader(
                                        workshop = workshop,
                                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                                    )
                                }
                            },
                            bottomBar = {
                                NavigationBar(
                                    containerColor = BenchSurface,
                                    tonalElevation = 0.dp
                                ) {
                                    navDestinations.forEach { dest ->
                                        val selected = dest.tab == selectedTab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { vm.selectTab(dest.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = dest.label
                                                )
                                            },
                                            label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = InkOnAccent,
                                                selectedTextColor = SolderAmber,
                                                indicatorColor = SolderAmber,
                                                unselectedIconColor = InkSecondary,
                                                unselectedTextColor = InkSecondary
                                            ),
                                            modifier = Modifier.testTag(dest.tag)
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                TabBody(selectedTab, workshop, session, historyState, vm) {
                                    performSignOut(credentialManager, scope)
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
private fun TabBody(
    selectedTab: WorkshopTab,
    workshop: UserWorkshop,
    session: com.example.game.ActiveSessionState,
    historyState: UiState<List<com.example.data.RepairRecord>>,
    vm: WorkshopViewModel,
    onSignOut: () -> Unit
) {
    when (selectedTab) {
        WorkshopTab.BENCH -> BenchScreen(
            workshop = workshop,
            session = session,
            onStartShift = { vm.startCareerShift() },
            onOpenTicket = { vm.openTicket(it) },
            onOpenScenarios = { vm.selectTab(WorkshopTab.SCENARIOS) },
            onOpenUpgrades = { vm.selectTab(WorkshopTab.UPGRADES) },
            onDismissSummary = { vm.dismissShiftSummary() }
        )
        WorkshopTab.SCENARIOS -> ScenariosScreen(
            workshop = workshop,
            onStartScenario = { vm.startScenario(it) }
        )
        WorkshopTab.UPGRADES -> UpgradesScreen(
            workshop = workshop,
            onBuyUpgrade = { vm.buyUpgrade(it) }
        )
        WorkshopTab.LOG -> ShopLogScreen(
            workshop = workshop,
            historyState = historyState,
            onRenameShop = { vm.renameShop(it) },
            onToggleHaptics = { vm.toggleHaptics(it) },
            onDeleteEntry = { vm.deleteRepairEntry(it) },
            onSignOut = onSignOut
        )
    }
}

@Composable
private fun WorkshopHudHeader(
    workshop: UserWorkshop,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BenchSurface,
        border = BorderStroke(0.dp, BenchOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = workshop.shopName,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "DAY ${workshop.day}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ScopeCyan
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = SolderAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "%.1f".format(workshop.reputation),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }
            }

            Surface(
                color = BenchSurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, PcbEmerald.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "$${workshop.cash}",
                    style = MaterialTheme.typography.titleMedium,
                    color = PcbEmerald,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
