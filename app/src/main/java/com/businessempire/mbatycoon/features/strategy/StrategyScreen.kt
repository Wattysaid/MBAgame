package com.businessempire.mbatycoon.features.strategy

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.businessempire.mbatycoon.ui.components.GameTopBar
import com.businessempire.mbatycoon.ui.components.GameBottomNavigation
import com.businessempire.mbatycoon.ui.navigation.Screen
import com.businessempire.mbatycoon.game.engine.Season
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategyScreen(
    navController: NavHostController,
    viewModel: StrategyViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf(0) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Temporary data for demonstration
    val currentDate = LocalDateTime(2024, 1, 1, 9, 0, 0)
    val companyName = "My Business Empire"
    val cashBalance = BigDecimal(50000)
    val season = Season.WINTER

    Scaffold(
        topBar = {
            Column {
                GameTopBar(
                    gameDate = currentDate,
                    companyName = companyName,
                    cashBalance = cashBalance,
                    season = season
                )
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Analysis") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Goals") }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Planning") }
                    )
                }
            }
        },
        bottomBar = {
            GameBottomNavigation(
                navController = navController,
                currentRoute = Screen.Strategy.route
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> StrategyAnalysisTab()
                1 -> StrategyGoalsTab()
                2 -> StrategyPlanningTab()
            }
        }
    }
}

@Composable
fun StrategyAnalysisTab() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Strategic Analysis",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Market Position",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Current market share: 2.1%")
                    Text("Competitive position: Emerging player")
                    Text("Growth potential: High")
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SWOT Analysis",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Strengths: Innovative products, strong R&D")
                    Text("Weaknesses: Limited market presence, high costs")
                    Text("Opportunities: Market expansion, partnerships")
                    Text("Threats: Competition, economic downturns")
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Financial Health",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Revenue growth: +15% YoY")
                    Text("Profit margin: 12.3%")
                    Text("Cash position: Strong")
                    Text("Debt ratio: 0.3")
                }
            }
        }
    }
}

@Composable
fun StrategyGoalsTab() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Strategic Goals",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Increase Market Share to 5%", style = MaterialTheme.typography.titleMedium)
                        Text("Current: 2.1% | Target: 5%", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(
                            progress = 0.42f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = "In Progress",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Achieve 20% Profit Margin", style = MaterialTheme.typography.titleMedium)
                        Text("Current: 12.3% | Target: 20%", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(
                            progress = 0.615f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = "On Track",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Expand to 3 New Markets", style = MaterialTheme.typography.titleMedium)
                        Text("Current: 0 | Target: 3", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(
                            progress = 0.0f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = "Not Started",
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@Composable
fun StrategyPlanningTab() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Strategic Planning",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Short-term Actions (0-6 months)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Optimize current operations for efficiency")
                    Text("• Launch targeted marketing campaigns")
                    Text("• Strengthen supplier relationships")
                    Text("• Invest in employee training")
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Medium-term Goals (6-18 months)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Expand product line")
                    Text("• Enter new market segments")
                    Text("• Build strategic partnerships")
                    Text("• Improve brand recognition")
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Long-term Vision (18+ months)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Become market leader in core segments")
                    Text("• International expansion")
                    Text("• Diversify revenue streams")
                    Text("• Sustainable business practices")
                }
            }
        }

        item {
            Button(
                onClick = { /* TODO: Implement strategic plan execution */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Execute Strategic Plan")
            }
        }
    }
}