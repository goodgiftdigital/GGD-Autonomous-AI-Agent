package com.goodgiftdigital.agent.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.goodgiftdigital.agent.app.AgentViewModel
import com.goodgiftdigital.agent.app.ui.ActivityScreen
import com.goodgiftdigital.agent.app.ui.AssistantScreen
import com.goodgiftdigital.agent.app.ui.HomeScreen
import com.goodgiftdigital.agent.app.ui.SetupScreen
import com.goodgiftdigital.agent.design.ActionConfirmationDialog
import com.goodgiftdigital.agent.design.EmergencyStopButton
import com.goodgiftdigital.agent.overlay.FloatingAssistantOverlay
import com.goodgiftdigital.agent.permissions.PermissionsScreen
import com.goodgiftdigital.agent.settings.SettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GgdAppScaffold(viewModel: AgentViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NavRoutes.ROUTE_HOME
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(navController) {
        viewModel.registerBackNavigator {
            navController.popBackStack()
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val density = LocalDensity.current
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    title = {
                        Text(
                            text = "GGD AI Agent",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        EmergencyStopButton(
                            isStopped = uiState.isEmergencyStopped,
                            onClick = viewModel::toggleEmergencyStop,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        PrimaryNavDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        PrimaryNavDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                ),
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = NavRoutes.ROUTE_HOME,
                        modifier = Modifier.widthIn(max = 760.dp)
                    ) {
                        composable(NavRoutes.ROUTE_HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onStartAssistant = viewModel::startAssistant,
                                onStopAssistant = viewModel::stopAssistant,
                                onInspectScreen = { viewModel.inspectScreen() },
                                onOpenAssistant = { navigateTo(NavRoutes.ROUTE_ASSISTANT) },
                                onOpenSetup = { navigateTo(NavRoutes.ROUTE_SETUP) },
                                onOpenLogs = { navigateTo(NavRoutes.ROUTE_ACTIVITY) },
                                onLaunchTarget = viewModel::launchTargetApp,
                                onResetEmergencyStop = viewModel::toggleEmergencyStop
                            )
                        }
                        composable(NavRoutes.ROUTE_SETUP) {
                            SetupScreen(
                                uiState = uiState,
                                onRefreshDiagnostics = viewModel::refreshDiagnostics,
                                onOpenAccessibilitySettings = { viewModel.openSystemSetting("accessibility") },
                                onCaptureLiveViewTree = viewModel::captureLiveActivityDecorView
                            )
                        }
                        composable(NavRoutes.ROUTE_ASSISTANT) {
                            AssistantScreen(
                                uiState = uiState,
                                onCommandInputChange = viewModel::updateCommandInput,
                                onRunCommand = viewModel::runCommandInput,
                                onQuickCommand = viewModel::runQuickCommand,
                                onInspectScreen = { viewModel.inspectScreen() },
                                onScrollDirection = viewModel::scrollSandbox,
                                onSandboxNoteChange = viewModel::onSandboxNoteChanged,
                                onSandboxSearchChange = viewModel::onSandboxSearchChanged,
                                onSandboxCounterClick = viewModel::onSandboxCounterClicked,
                                onSandboxBeaconToggle = viewModel::onSandboxBeaconToggled,
                                onSandboxSubmitClick = viewModel::onSandboxSubmitClicked,
                                onSandboxResetClick = viewModel::onSandboxResetClicked
                            )
                        }
                        composable(NavRoutes.ROUTE_ACTIVITY) {
                            ActivityScreen(
                                uiState = uiState,
                                onFilterChange = viewModel::setActivityFilter,
                                onSearchChange = viewModel::setActivitySearch,
                                onClearHistory = viewModel::clearHistory
                            )
                        }
                        composable(NavRoutes.ROUTE_PRIVACY) {
                            PermissionsScreen(
                                permissions = uiState.permissions,
                                onOpenSystemSetting = viewModel::openSystemSetting,
                                onRefresh = viewModel::refreshDiagnostics
                            )
                        }
                        composable(NavRoutes.ROUTE_SETTINGS) {
                            SettingsScreen(
                                settings = uiState.settings,
                                onConfirmSensitiveChange = viewModel::setConfirmSensitiveActions,
                                onFloatingVisibleChange = viewModel::setFloatingVisible,
                                onRedactSensitiveChange = viewModel::setRedactSensitiveFields,
                                onAutoInspectChange = viewModel::setAutoInspectOnStart,
                                onDeviceProfileChange = viewModel::setDeviceProfile,
                                onOpenAppDetails = { viewModel.openSystemSetting("app_info") }
                            )
                        }
                    }
                }
            }
        }

        // Movable in-app floating assistant overlay
        if (uiState.settings.floatingAssistantVisible) {
            FloatingAssistantOverlay(
                status = uiState.engineStatus,
                isEmergencyStopped = uiState.isEmergencyStopped,
                inAppEngineReady = uiState.health.inAppEngineReady,
                maxWidthPx = maxWidthPx,
                maxHeightPx = maxHeightPx,
                onStartAssistant = viewModel::startAssistant,
                onStopAssistant = viewModel::stopAssistant,
                onInspect = { viewModel.inspectScreen() },
                onEmergencyStop = viewModel::toggleEmergencyStop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Explicit confirmation dialog for sensitive actions
        val pending = uiState.pendingConfirmation
        if (pending != null) {
            ActionConfirmationDialog(
                confirmation = pending,
                onApprove = viewModel::approveConfirmation,
                onCancel = viewModel::cancelConfirmation
            )
        }
    }
}
