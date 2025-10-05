package com.businessempire.mbatycoon.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.businessempire.mbatycoon.ui.navigation.Screen

@Composable
fun GameBottomNavigation(
    navController: NavHostController,
    currentRoute: String
) {
    NavigationBar {
        val items = listOf(
            NavigationItem(Screen.Overview, Icons.Default.Dashboard),
            NavigationItem(Screen.Finance, Icons.Default.AccountBalance),
            NavigationItem(Screen.Marketing, Icons.Default.Campaign),
            NavigationItem(Screen.Strategy, Icons.Default.Analytics),
            NavigationItem(Screen.Operations, Icons.Default.Engineering),
            NavigationItem(Screen.Economics, Icons.Default.TrendingUp)
        )

        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.screen.title) },
                label = { Text(item.screen.title) },
                selected = currentRoute == item.screen.route,
                onClick = {
                    navController.navigate(item.screen.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

data class NavigationItem(
    val screen: Screen,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)