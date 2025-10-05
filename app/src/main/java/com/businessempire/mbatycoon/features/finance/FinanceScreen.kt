package com.businessempire.mbatycoon.features.finance

import androidx.compose.foundation.layout.*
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
import com.businessempire.mbatycoon.game.engine.Season
import com.businessempire.mbatycoon.core.domain.models.GameSpeed
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    navController: NavHostController,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(0) }

    // Temporary data for demonstration - will be replaced with real data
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
                        text = { Text("Statements") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Cash Flow") }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Investments") }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text("Banking") }
                    )
                }
            }
        },
        bottomBar = {
            GameBottomNavigation(
                navController = navController,
                currentRoute = Screen.Finance.route
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> FinancialStatementsTab()
                1 -> CashFlowTab()
                2 -> InvestmentsTab()
                3 -> BankingTab()
            }
        }
    }
}

@Composable
fun FinancialStatementsTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Financial Statements",
            style = MaterialTheme.typography.headlineMedium
        )

        // Placeholder for financial statements
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Income Statement",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Revenue: $125,000")
                Text("COGS: $75,000")
                Text("Gross Profit: $50,000")
                Text("Operating Expenses: $30,000")
                Text("Net Income: $20,000")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Balance Sheet",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Assets: $200,000")
                Text("Liabilities: $80,000")
                Text("Equity: $120,000")
            }
        }
    }
}

@Composable
fun CashFlowTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Cash Flow Analysis",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Operating Cash Flow",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Net Income: $20,000")
                Text("Depreciation: $5,000")
                Text("Working Capital Changes: -$2,000")
                Text("Net Operating Cash Flow: $23,000")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Investing Cash Flow",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Capital Expenditures: -$15,000")
                Text("Asset Sales: $3,000")
                Text("Net Investing Cash Flow: -$12,000")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Financing Cash Flow",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Debt Issuance: $10,000")
                Text("Dividends: -$5,000")
                Text("Net Financing Cash Flow: $5,000")
            }
        }
    }
}

@Composable
fun InvestmentsTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Investment Opportunities",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "New Equipment Purchase",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Initial Investment: $50,000")
                Text("Expected NPV: $15,000")
                Text("IRR: 18%")
                Text("Payback Period: 3.2 years")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { /* Analyze */ }) {
                        Text("Analyze")
                    }
                    OutlinedButton(onClick = { /* Invest */ }) {
                        Text("Invest")
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Market Expansion",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Initial Investment: $100,000")
                Text("Expected NPV: $35,000")
                Text("IRR: 22%")
                Text("Payback Period: 4.1 years")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { /* Analyze */ }) {
                        Text("Analyze")
                    }
                    OutlinedButton(onClick = { /* Invest */ }) {
                        Text("Invest")
                    }
                }
            }
        }
    }
}

@Composable
fun BankingTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Banking & Financing",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Current Credit Facilities",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Business Loan: $50,000 outstanding")
                Text("Interest Rate: 7.5%")
                Text("Monthly Payment: $1,250")
                Text("Remaining Term: 36 months")
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Apply for New Loan",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = "",
                    onValueChange = { /* Update amount */ },
                    label = { Text("Loan Amount") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { /* Apply for loan */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Apply for Loan")
                }
            }
        }
    }
}