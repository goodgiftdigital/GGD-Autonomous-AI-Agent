package com.goodgiftdigital.agent.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.ui.graphics.vector.ImageVector

object NavRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_SETUP = "setup"
    const val ROUTE_ASSISTANT = "assistant"
    const val ROUTE_ACTIVITY = "activity"
    const val ROUTE_PRIVACY = "privacy"
    const val ROUTE_SETTINGS = "settings"
}

data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val PrimaryNavDestinations = listOf(
    NavDestination(
        route = NavRoutes.ROUTE_HOME,
        label = "Home",
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    ),
    NavDestination(
        route = NavRoutes.ROUTE_SETUP,
        label = "Setup",
        selectedIcon = Icons.Rounded.Checklist,
        unselectedIcon = Icons.Outlined.Checklist
    ),
    NavDestination(
        route = NavRoutes.ROUTE_ASSISTANT,
        label = "Agent",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    NavDestination(
        route = NavRoutes.ROUTE_ACTIVITY,
        label = "Logs",
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History
    ),
    NavDestination(
        route = NavRoutes.ROUTE_PRIVACY,
        label = "Privacy",
        selectedIcon = Icons.Rounded.Shield,
        unselectedIcon = Icons.Outlined.Shield
    ),
    NavDestination(
        route = NavRoutes.ROUTE_SETTINGS,
        label = "Settings",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)
