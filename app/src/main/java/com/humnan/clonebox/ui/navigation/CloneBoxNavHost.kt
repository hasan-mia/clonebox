package com.humnan.clonebox.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.humnan.clonebox.ui.clones.ClonesScreen
import com.humnan.clonebox.ui.disclaimer.DisclaimerScreen
import com.humnan.clonebox.ui.home.HomeScreen
import com.humnan.clonebox.ui.settings.SettingsScreen

sealed class Route(val path: String, val label: String, val icon: ImageVector? = null) {
    data object Apps : Route("apps", "Apps", Icons.Default.Apps)
    data object Clones : Route("clones", "Clones", Icons.Default.Layers)
    data object Settings : Route("settings", "Settings", Icons.Default.Settings)
    data object Disclaimer : Route("disclaimer", "Disclaimer")
}

private val bottomTabs = listOf(Route.Apps, Route.Clones, Route.Settings)

@Composable
fun CloneBoxNavHost(
    disclaimerAccepted: Boolean,
    onAcceptDisclaimer: () -> Unit
) {
    if (!disclaimerAccepted) {
        DisclaimerScreen(onAccept = onAcceptDisclaimer)
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute != Route.Disclaimer.path) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.path,
                            onClick = {
                                navController.navigate(tab.path) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                tab.icon?.let { Icon(it, contentDescription = tab.label) }
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Apps.path,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Route.Apps.path) { HomeScreen() }
            composable(Route.Clones.path) { ClonesScreen() }
            composable(Route.Settings.path) {
                SettingsScreen(
                    onOpenDisclaimer = { navController.navigate(Route.Disclaimer.path) }
                )
            }
            composable(Route.Disclaimer.path) {
                DisclaimerScreen(onAccept = { navController.popBackStack() }, isReadOnlyReview = true)
            }
        }
    }
}
