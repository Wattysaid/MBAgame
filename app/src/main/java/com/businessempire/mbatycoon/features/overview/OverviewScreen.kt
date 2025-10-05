package com.businessempire.mbatycoon.features.overview

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.businessempire.mbatycoon.ui.components.GameTopBar
import com.businessempire.mbatycoon.ui.components.GameBottomNavigation
import com.businessempire.mbatycoon.ui.navigation.Screen

@Composable
fun OverviewScreen(
    navController: NavHostController,
    viewModel: OverviewViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            GameTopBar(
                gameDate = uiState.currentDate,
                companyName = uiState.companyName,
                cashBalance = uiState.cashBalance,
                season = uiState.season
            )
        },
        bottomBar = {
            GameBottomNavigation(
                navController = navController,
                currentRoute = Screen.Overview.route
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Key Metrics Section
            MetricsSection(metrics = uiState.keyMetrics)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            // Time Controls
            TimeControlSection(
                isPaused = uiState.isPaused,
                gameSpeed = uiState.gameSpeed,
                onPauseToggle = { viewModel.togglePause() },
                onSpeedChange = { viewModel.setGameSpeed(it) }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            // Notifications
            NotificationsSection(
                notifications = uiState.notifications,
                onNotificationClick = { viewModel.handleNotification(it) }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            // Quick Actions
            QuickActionsSection(
                actions = uiState.quickActions,
                onActionClick = { viewModel.performAction(it) }
            )
        }
    }
}

@Composable
fun NotificationsSection(
    notifications: List<com.businessempire.mbatycoon.features.overview.Notification>,
    onNotificationClick: (com.businessempire.mbatycoon.features.overview.Notification) -> Unit
) {
    // TODO: Implement notifications section
    Text("Notifications")
}

@Composable
fun QuickActionsSection(
    actions: List<com.businessempire.mbatycoon.features.overview.QuickAction>,
    onActionClick: (com.businessempire.mbatycoon.features.overview.QuickAction) -> Unit
) {
    // TODO: Implement quick actions section
    Text("Quick Actions")
}