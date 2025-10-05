package com.businessempire.mbatycoon.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.businessempire.mbatycoon.features.overview.OverviewScreen
import com.businessempire.mbatycoon.features.finance.FinanceScreen
import com.businessempire.mbatycoon.features.marketing.MarketingScreen
import com.businessempire.mbatycoon.features.strategy.StrategyScreen
import com.businessempire.mbatycoon.features.operations.OperationsScreen
import com.businessempire.mbatycoon.features.economics.EconomicsScreen

@Composable
fun MBATycoonNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Overview.route
    ) {
        composable(Screen.Overview.route) {
            OverviewScreen(navController)
        }
        composable(Screen.Finance.route) {
            FinanceScreen(navController)
        }
        composable(Screen.Marketing.route) {
            MarketingScreen(navController)
        }
        composable(Screen.Strategy.route) {
            StrategyScreen(navController)
        }
        composable(Screen.Operations.route) {
            OperationsScreen(navController)
        }
        composable(Screen.Economics.route) {
            EconomicsScreen(navController)
        }
    }
}

sealed class Screen(val route: String, val title: String) {
    object Overview : Screen("overview", "Overview")
    object Finance : Screen("finance", "Finance")
    object Marketing : Screen("marketing", "Marketing")
    object Strategy : Screen("strategy", "Strategy")
    object Operations : Screen("operations", "Operations")
    object Economics : Screen("economics", "Economics")
}