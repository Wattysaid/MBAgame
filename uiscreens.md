# UI Implementation - Business Empire: MBA Tycoon

## Navigation Setup

### Step 1: Navigation Graph
```kotlin
// ui/navigation/NavigationGraph.kt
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
import com.businessempire.mbatycoon.features.economics.EconomicsScreen@Composable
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

sealed class Screen(val route: String, val title: String) {
object Overview : Screen("overview", "Overview")
object Finance : Screen("finance", "Finance")
object Marketing : Screen("marketing", "Marketing")
object Strategy : Screen("strategy", "Strategy")
object Operations : Screen("operations", "Operations")
object Economics : Screen("economics", "Economics")
}

### Step 2: Theme Configuration
```kotlin
// ui/theme/Theme.kt
package com.businessempire.mbatycoon.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
primary = Color(0xFF4CAF50),
secondary = Color(0xFF2196F3),
tertiary = Color(0xFFFF9800),
error = Color(0xFFF44336),
background = Color(0xFF121212),
surface = Color(0xFF1E1E1E),
onPrimary = Color.White,
onSecondary = Color.White,
onBackground = Color(0xFFE0E0E0),
onSurface = Color(0xFFE0E0E0)
)private val LightColorScheme = lightColorScheme(
primary = Color(0xFF4CAF50),
secondary = Color(0xFF2196F3),
tertiary = Color(0xFFFF9800),
error = Color(0xFFF44336),
background = Color(0xFFFAFAFA),
surface = Color.White,
onPrimary = Color.White,
onSecondary = Color.White,
onBackground = Color(0xFF212121),
onSurface = Color(0xFF212121)
)@Composable
fun MBATycoonTheme(
darkTheme: Boolean = isSystemInDarkTheme(),
content: @Composable () -> Unit
) {
val colorScheme = when {
darkTheme -> DarkColorScheme
else -> LightColorScheme
}
val view = LocalView.current
if (!view.isInEditMode) {
SideEffect {
val window = (view.context as Activity).window
window.statusBarColor = colorScheme.primary.toArgb()
WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
}
}    MaterialTheme(
        colorScheme = colorScheme,
    typography = Typography,
    content = content
)
}

### Step 3: Main Layout Components
```kotlin
// ui/components/GameTopBar.kt
package com.businessempire.mbatycoon.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime@Composable
fun GameTopBar(
    gameDate: LocalDateTime,
    companyName: String,
    cashBalance: BigDecimal,
    season: Season
) {
Surface(
modifier = Modifier.fillMaxWidth(),
color = MaterialTheme.colorScheme.primary,
shadowElevation = 4.dp
) {
Column(
modifier = Modifier
.fillMaxWidth()
.padding(horizontal = 16.dp, vertical = 8.dp)
) {
Row(
modifier = Modifier.fillMaxWidth(),
horizontalArrangement = Arrangement.SpaceBetween,
verticalAlignment = Alignment.CenterVertically
) {
// Date and Season
Row(
verticalAlignment = Alignment.CenterVertically,
horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
Icon(
imageVector = getSeasonIcon(season),
contentDescription = season.name,
tint = MaterialTheme.colorScheme.onPrimary
)
Text(
text = formatGameDate(gameDate),
color = MaterialTheme.colorScheme.onPrimary,
style = MaterialTheme.typography.bodyLarge
)
}            // Cash Balance
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AttachMoney,
                    contentDescription = "Cash",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = formatCurrency(cashBalance),
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }        Text(
            text = companyName,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
}

```

```kotlin
// ui/components/GameBottomNavigation.kt
package com.businessempire.mbatycoon.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController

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
)    items.forEach { item ->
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

### Step 4: Overview Screen Implementation
```kotlin
// features/overview/OverviewScreen.kt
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
import androidx.navigation.NavHostController@Composable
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
        MetricsSection(metrics = uiState.keyMetrics)        Divider(modifier = Modifier.padding(vertical = 8.dp))        // Time Controls
        TimeControlSection(
            isPaused = uiState.isPaused,
            gameSpeed = uiState.gameSpeed,
            onPauseToggle = { viewModel.togglePause() },
            onSpeedChange = { viewModel.setGameSpeed(it) }
        )        Divider(modifier = Modifier.padding(vertical = 8.dp))        // Notifications
        NotificationsSection(
            notifications = uiState.notifications,
            onNotificationClick = { viewModel.handleNotification(it) }
        )        Divider(modifier = Modifier.padding(vertical = 8.dp))        // Quick Actions
        QuickActionsSection(
            actions = uiState.quickActions,
            onActionClick = { viewModel.performAction(it) }
        )
    }
}
}

```

```kotlin
// features/overview/components/MetricsSection.kt
package com.businessempire.mbatycoon.features.overview.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
@Composable
fun MetricsSection(metrics: List<Metric>) {
Column(
modifier = Modifier
.fillMaxWidth()
.padding(16.dp)
) {
Text(
text = "Key Metrics",
style = MaterialTheme.typography.headlineSmall,
modifier = Modifier.padding(bottom = 8.dp)
)    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(metrics) { metric ->
            MetricCard(metric)
        }
    }
}
}@Composable
fun MetricCard(metric: Metric) {
Card(
modifier = Modifier
.width(120.dp)
.height(100.dp),
colors = CardDefaults.cardColors(
containerColor = MaterialTheme.colorScheme.surface
)
) {
Column(
modifier = Modifier
.fillMaxSize()
.padding(12.dp),
verticalArrangement = Arrangement.SpaceBetween
) {
Text(
text = metric.label,
style = MaterialTheme.typography.labelMedium,
color = MaterialTheme.colorScheme.onSurfaceVariant
)        Text(
            text = metric.value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (metric.trend > 0) 
                    Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (metric.trend > 0) 
                    Color.Green else Color.Red
            )
            Text(
                text = "${if (metric.trend > 0) "+" else ""}${metric.trend}%",
                style = MaterialTheme.typography.labelSmall,
                color = if (metric.trend > 0) 
                    Color.Green else Color.Red
            )
        }
    }
}
}// features/overview/components/TimeControlSection.kt
@Composable
fun TimeControlSection(
isPaused: Boolean,
gameSpeed: GameSpeed,
onPauseToggle: () -> Unit,
onSpeedChange: (GameSpeed) -> Unit
) {
Row(
modifier = Modifier
.fillMaxWidth()
.padding(16.dp),
horizontalArrangement = Arrangement.SpaceEvenly
) {
IconButton(onClick = onPauseToggle) {
Icon(
imageVector = if (isPaused)
Icons.Default.PlayArrow else Icons.Default.Pause,
contentDescription = if (isPaused) "Play" else "Pause"
)
}    GameSpeed.values().filter { it != GameSpeed.PAUSED }.forEach { speed ->
        FilledTonalButton(
            onClick = { onSpeedChange(speed) },
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = if (gameSpeed == speed)
                    MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = when (speed) {
                    GameSpeed.NORMAL -> "1x"
                    GameSpeed.FAST -> "5x"
                    GameSpeed.VERY_FAST -> "10x"
                    else -> ""
                }
            )
        }
    }
}
}

### Step 5: Finance Screen Implementation
```kotlin
// features/finance/FinanceScreen.kt
package com.businessempire.mbatycoon.features.finance

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
navController: NavHostController,
viewModel: FinanceViewModel = hiltViewModel()
) {
val uiState by viewModel.uiState.collectAsStateWithLifecycle()
var selectedTab by remember { mutableStateOf(0) }

Scaffold(
    topBar = {
        Column {
            GameTopBar(
                gameDate = uiState.currentDate,
                companyName = uiState.companyName,
                cashBalance = uiState.cashBalance,
                season = uiState.season
            )            TabRow(selectedTabIndex = selectedTab) {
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
            0 -> FinancialStatementsTab(uiState.financialStatements)
            1 -> CashFlowTab(uiState.cashFlow)
            2 -> InvestmentsTab(
                projects = uiState.investmentProjects,
                onAnalyze = { viewModel.analyzeProject(it) }
            )
            3 -> BankingTab(
                creditFacilities = uiState.creditFacilities,
                onApplyLoan = { viewModel.applyForLoan(it) }
            )
        }
    }
}
}// features/finance/components/FinancialStatementsTab.kt
@Composable
fun FinancialStatementsTab(statements: FinancialStatements) {
LazyColumn(
modifier = Modifier.fillMaxSize(),
contentPadding = PaddingValues(16.dp),
verticalArrangement = Arrangement.spacedBy(16.dp)
) {
item {
IncomeStatementCard(statements.incomeStatement)
}    item {
        BalanceSheetCard(statements.balanceSheet)
    }    item {
        FinancialRatiosCard(statements.ratios)
    }
}
}@Composable
fun IncomeStatementCard(incomeStatement: IncomeStatement) {
Card(
modifier = Modifier.fillMaxWidth()
) {
Column(
modifier = Modifier.padding(16.dp)
) {
Text(
text = "Income Statement",
style = MaterialTheme.typography.headlineSmall,
modifier = Modifier.padding(bottom = 12.dp)
)        // Period selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FilterChip(
                selected = incomeStatement.period == Period.MONTH,
                onClick = { /* Change period */ },
                label = { Text("Month") }
            )
            FilterChip(
                selected = incomeStatement.period == Period.QUARTER,
                onClick = { /* Change period */ },
                label = { Text("Quarter") }
            )
            FilterChip(
                selected = incomeStatement.period == Period.YEAR,
                onClick = { /* Change period */ },
                label = { Text("Year") }
            )
        }        Spacer(modifier = Modifier.height(12.dp))        // Statement lines
        FinancialLineItem(
            label = "Revenue",
            current = incomeStatement.revenue,
            previous = incomeStatement.previousRevenue,
            isTotal = true
        )        FinancialLineItem(
            label = "  Sales",
            current = incomeStatement.salesRevenue,
            previous = incomeStatement.previousSalesRevenue
        )        FinancialLineItem(
            label = "  Services",
            current = incomeStatement.serviceRevenue,
            previous = incomeStatement.previousServiceRevenue
        )        Divider(modifier = Modifier.padding(vertical = 8.dp))        FinancialLineItem(
            label = "COGS",
            current = incomeStatement.cogs,
            previous = incomeStatement.previousCogs,
            isNegative = true
        )        FinancialLineItem(
            label = "Gross Profit",
            current = incomeStatement.grossProfit,
            previous = incomeStatement.previousGrossProfit,
            isTotal = true
        )        Text(
            text = "Margin: ${incomeStatement.grossMargin}%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )        Divider(modifier = Modifier.padding(vertical = 8.dp))        FinancialLineItem(
            label = "Operating Expenses",
            current = incomeStatement.operatingExpenses,
            previous = incomeStatement.previousOperatingExpenses,
            isNegative = true
        )        FinancialLineItem(
            label = "EBITDA",
            current = incomeStatement.ebitda,
            previous = incomeStatement.previousEbitda,
            isTotal = true
        )        // Learn button
        TextButton(
            onClick = { /* Show EBITDA explanation */ },
            modifier = Modifier.align(Alignment.End)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("What's EBITDA?")
        }
    }
}
}@Composable
fun FinancialLineItem(
label: String,
current: BigDecimal,
previous: BigDecimal?,
isTotal: Boolean = false,
isNegative: Boolean = false
) {
val change = previous?.let {
((current - it) / it * BigDecimal(100)).toFloat()
}Row(
    modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween
) {
    Text(
        text = label,
        style = if (isTotal) 
            MaterialTheme.typography.bodyLarge 
        else MaterialTheme.typography.bodyMedium,
        fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal
    )    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = formatCurrency(current),
            style = if (isTotal) 
                MaterialTheme.typography.bodyLarge 
            else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal,
            color = if (isNegative) Color.Red else Color.Unspecified
        )        change?.let {
            Text(
                text = "${if (it > 0) "+" else ""}${it.format(1)}%",
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    it > 0 && !isNegative -> Color.Green
                    it < 0 && !isNegative -> Color.Red
                    it > 0 && isNegative -> Color.Red
                    it < 0 && isNegative -> Color.Green
                    else -> Color.Gray
                }
            )
        }
    }
}
}

### Step 6: Reusable UI Components
```kotlin
// ui/components/Charts.kt
package com.businessempire.mbatycoon.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun LineChart(
data: List<Float>,
modifier: Modifier = Modifier,
lineColor: Color = MaterialTheme.colorScheme.primary
) {
Canvas(modifier = modifier) {
val width = size.width
val height = size.height
val maxValue = data.maxOrNull() ?: 1f
val minValue = data.minOrNull() ?: 0f
val range = maxValue - minValue    val path = Path()
    data.forEachIndexed { index, value ->
        val x = (index.toFloat() / (data.size - 1)) * width
        val y = height - ((value - minValue) / range) * height        if (index == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }    drawPath(
        path = path,
        color = lineColor,
        style = Stroke(width = 2.dp.toPx())
    )    // Draw points
    data.forEachIndexed { index, value ->
        val x = (index.toFloat() / (data.size - 1)) * width
        val y = height - ((value - minValue) / range) * height        drawCircle(
            color = lineColor,
            radius = 4.dp.toPx(),
            center = Offset(x, y)
        )
    }
}
}

```

```kotlin
// ui/components/Dialogs.kt
package com.businessempire.mbatycoon.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
@Composable
fun DecisionDialog(
    title: String,
    description: String,
    options: List<DecisionOption>,
    onDismiss: () -> Unit,
    onSelect: (DecisionOption) -> Unit
) {
AlertDialog(
onDismissRequest = onDismiss,
title = {
Text(text = title)
},
text = {
Column {
Text(
text = description,
modifier = Modifier.padding(bottom = 16.dp)
)            options.forEach { option ->
                Card(
                    onClick = { onSelect(option) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = option.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = option.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )                        // Show impacts
                        Row(
                            modifier = Modifier.padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            option.impacts.forEach { impact ->
                                AssistChip(
                                    onClick = { },
                                    label = {
                                        Text(
                                            text = impact.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = impact.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = impact.color
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    },
    confirmButton = {
        TextButton(onClick = onDismiss) {
            Text("Cancel")
        }
    }
)
}
```

### Next Steps:
1. Implement remaining screens (Marketing, Strategy, Operations, Economics)
2. Add chart libraries for data visualization
3. Create tutorial overlays
4. Implement notification system
5. Proceed to FINANCIAL_MODULE.md