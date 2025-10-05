package com.businessempire.mbatycoon.features.economics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
fun EconomicsScreen(
    navController: NavHostController,
    viewModel: EconomicsViewModel = hiltViewModel()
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
                        text = { Text("Indicators") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Forecast") }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Impact") }
                    )
                }
            }
        },
        bottomBar = {
            GameBottomNavigation(
                navController = navController,
                currentRoute = Screen.Economics.route
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> EconomicIndicatorsTab()
                1 -> EconomicForecastTab()
                2 -> EconomicImpactTab()
            }
        }
    }
}

@Composable
fun EconomicIndicatorsTab() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Economic Indicators",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("GDP Growth", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = "Increasing",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(20.dp)
                            )
                            Text("+2.3%", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    Text("Current: 2.3% | Previous: 1.8%", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Inflation Rate", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingDown,
                                contentDescription = "Decreasing",
                                tint = Color(0xFFF44336),
                                modifier = Modifier.size(20.dp)
                            )
                            Text("2.1%", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    Text("Current: 2.1% | Target: 2.0%", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Unemployment Rate", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = "Increasing",
                                tint = Color(0xFFF44336),
                                modifier = Modifier.size(20.dp)
                            )
                            Text("4.2%", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    Text("Current: 4.2% | Previous: 3.9%", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Interest Rates", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingFlat,
                                contentDescription = "Stable",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text("3.25%", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    Text("Federal Funds Rate: 3.25%", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Currency Strength", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CurrencyIndicator("USD", 92.3, Color(0xFF4CAF50))
                        CurrencyIndicator("EUR", 87.1, Color(0xFFFF9800))
                        CurrencyIndicator("GBP", 83.4, Color(0xFFF44336))
                        CurrencyIndicator("JPY", 76.8, Color(0xFFF44336))
                    }
                }
            }
        }
    }
}

@Composable
fun CurrencyIndicator(currency: String, strength: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(currency, style = MaterialTheme.typography.labelLarge)
        Text(
            "${strength.format(1)}",
            style = MaterialTheme.typography.bodyLarge,
            color = color
        )
    }
}

@Composable
fun EconomicForecastTab() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Economic Forecast",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Next Quarter Outlook", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("GDP Growth: +2.1% (Stable)")
                    Text("Inflation: 2.3% (Slight increase)")
                    Text("Unemployment: 4.1% (Gradual decline)")
                    Text("Interest Rates: Hold steady")
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("6-Month Forecast", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Expected economic slowdown in Q2")
                    Text("Potential rate cuts if inflation cools")
                    Text("Manufacturing sector showing strength")
                    Text("Consumer spending remains robust")
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Risk Factors", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Geopolitical tensions")
                    Text("• Supply chain disruptions")
                    Text("• Housing market volatility")
                    Text("• Corporate debt levels")
                }
            }
        }

        item {
            Button(
                onClick = { /* TODO: Implement forecast analysis */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Run Detailed Analysis")
            }
        }
    }
}

@Composable
fun EconomicImpactTab() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Economic Impact Analysis",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Business Impact", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Revenue Impact: +5.2% from GDP growth")
                    Text("Cost Impact: +2.1% from inflation")
                    Text("Demand Impact: +3.8% from consumer spending")
                    Text("Net Impact: +4.1% on profitability")
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Industry-Specific Effects", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    IndustryImpact("Technology", "+8.2%", Color(0xFF4CAF50))
                    IndustryImpact("Manufacturing", "+4.1%", Color(0xFF4CAF50))
                    IndustryImpact("Retail", "+2.9%", Color(0xFFFF9800))
                    IndustryImpact("Energy", "-1.2%", Color(0xFFF44336))
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Strategic Recommendations", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Increase investment in growing sectors")
                    Text("• Hedge against inflation with pricing adjustments")
                    Text("• Monitor interest rate environment for financing")
                    Text("• Diversify revenue streams for economic resilience")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { /* TODO: Implement scenario planning */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Scenario Planning")
                }
                Button(
                    onClick = { /* TODO: Implement risk assessment */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Risk Assessment")
                }
            }
        }
    }
}

@Composable
fun IndustryImpact(industry: String, impact: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(industry, style = MaterialTheme.typography.bodyMedium)
        Text(
            impact,
            style = MaterialTheme.typography.bodyMedium,
            color = color
        )
    }
}

private fun Double.format(decimals: Int): String = "%.${decimals}f".format(this)