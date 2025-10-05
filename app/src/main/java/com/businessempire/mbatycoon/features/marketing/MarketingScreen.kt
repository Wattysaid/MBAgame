package com.businessempire.mbatycoon.features.marketing

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.businessempire.mbatycoon.ui.components.GameTopBar
import com.businessempire.mbatycoon.ui.components.GameBottomNavigation
import com.businessempire.mbatycoon.ui.navigation.Screen
import com.businessempire.mbatycoon.game.engine.Season
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketingScreen(
    navController: NavHostController,
    viewModel: MarketingViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf(0) }
    val uiState by viewModel.uiState.collectAsState()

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
                        text = { Text("Campaigns") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Brand") }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Analytics") }
                    )
                }
            }
        },
        bottomBar = {
            GameBottomNavigation(
                navController = navController,
                currentRoute = Screen.Marketing.route
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> MarketingCampaignsTab(viewModel, uiState)
                1 -> BrandManagementTab(viewModel, uiState)
                2 -> MarketingAnalyticsTab(uiState)
            }

            // Error dialog
            uiState.error?.let { error ->
                AlertDialog(
                    onDismissRequest = { viewModel.clearError() },
                    title = { Text("Error") },
                    text = { Text(error) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.clearError() }) {
                            Text("OK")
                        }
                    }
                )
            }

            // Loading indicator
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun MarketingCampaignsTab(viewModel: MarketingViewModel, uiState: MarketingUiState) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var campaignName by remember { mutableStateOf("") }
    var campaignBudget by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(CampaignType.ACQUISITION) }
    var selectedChannels by remember { mutableStateOf(setOf(MarketingChannel.EMAIL)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Marketing Campaigns",
                style = MaterialTheme.typography.headlineMedium
            )
            Button(onClick = { showCreateDialog = true }) {
                Text("Create Campaign")
            }
        }

        // Active Campaigns
        Text("Active Campaigns", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(uiState.campaigns.filter { it.status == CampaignStatus.ACTIVE }) { campaign ->
                CampaignCard(campaign, viewModel)
            }
        }

        // Campaign Performance Summary
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Performance Summary", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))

                uiState.analytics?.campaignMetrics?.let { metrics ->
                    Text("Total Campaigns: ${metrics.totalCampaigns}")
                    Text("Active Campaigns: ${metrics.activeCampaigns}")
                    Text("Average ROI: ${String.format("%.2f", metrics.averageROI)}x")
                    Text("Total Budget: $${metrics.totalBudget}")
                    Text("Total Spent: $${metrics.totalSpent}")
                }
            }
        }
    }

    // Create Campaign Dialog
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create New Campaign") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = campaignName,
                        onValueChange = { campaignName = it },
                        label = { Text("Campaign Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = campaignBudget,
                        onValueChange = { campaignBudget = it },
                        label = { Text("Budget ($)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Campaign type selector would go here
                    Text("Channels: ${selectedChannels.joinToString { it.name }}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        campaignBudget.toBigDecimalOrNull()?.let { budget ->
                            viewModel.createCampaign(
                                name = campaignName,
                                type = selectedType,
                                channels = selectedChannels.toList(),
                                budget = budget,
                                durationDays = 30
                            )
                            showCreateDialog = false
                            campaignName = ""
                            campaignBudget = ""
                        }
                    },
                    enabled = campaignName.isNotBlank() && campaignBudget.isNotBlank()
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun CampaignCard(campaign: MarketingCampaign, viewModel: MarketingViewModel) {
    var showABTestDialog by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(campaign.name, style = MaterialTheme.typography.headlineSmall)
                Chip(text = campaign.status.name)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Budget: $${campaign.budget} | Spent: $${campaign.spent}")
            Text("Channels: ${campaign.channels.joinToString { it.name }}")
            Text("ROI: ${String.format("%.2f", viewModel.getCampaignROI(campaign.id))}x")

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (campaign.status == CampaignStatus.DRAFT) {
                    Button(onClick = { viewModel.launchCampaign(campaign.id) }) {
                        Text("Launch")
                    }
                }

                Button(onClick = { showABTestDialog = true }) {
                    Text("A/B Test")
                }
            }

            // A/B Test Dialog
            if (showABTestDialog) {
                val suggestions = viewModel.getABTestSuggestions(campaign.id)
                if (suggestions.isNotEmpty()) {
                    AlertDialog(
                        onDismissRequest = { showABTestDialog = false },
                        title = { Text("A/B Test Suggestions") },
                        text = {
                            Column {
                                suggestions.forEach { suggestion ->
                                    Text("• ${suggestion.variable.name}: ${suggestion.description}")
                                    Text("  Expected Impact: ${String.format("%.1f", suggestion.expectedImpact * 100)}%")
                                }
                            }
                        },
                        confirmButton = {
                            Button(onClick = {
                                suggestions.firstOrNull()?.let { suggestion ->
                                    viewModel.runABTest(campaign.id, suggestion.variable)
                                }
                                showABTestDialog = false
                            }) {
                                Text("Run Test")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showABTestDialog = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BrandManagementTab(viewModel: MarketingViewModel, uiState: MarketingUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Brand Management",
            style = MaterialTheme.typography.headlineMedium
        )

        // Brand Metrics
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Brand Metrics", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))

                uiState.brandMetrics?.let { metrics ->
                    Text("Brand Value: $${metrics.brandValue}")
                    Text("Brand Awareness: ${String.format("%.1f", metrics.brandAwareness * 100)}%")
                    Text("Brand Loyalty: ${String.format("%.2f", metrics.brandLoyalty)}/5")
                    Text("Market Share: ${String.format("%.1f", metrics.marketShare * 100)}%")
                    Text("Brand Equity: $${metrics.brandEquity}")
                    Text("Competitive Position: ${metrics.competitivePosition.name}")
                } ?: run {
                    Text("Brand metrics not calculated yet")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.calculateBrandValue() }) {
                        Text("Calculate Brand Value")
                    }
                }
            }
        }

        // Customer Segments
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Customer Segments", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))

                uiState.segments.forEach { segment ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(segment.name)
                        Text("${segment.size} customers")
                    }
                    LinearProgressIndicator(
                        progress = (segment.averageLifetimeValue.toDouble() / 3000.0).toFloat().coerceIn(0f, 1f),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Avg CLV: $${segment.averageLifetimeValue}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Brand Actions
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Brand Improvement Actions", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { /* TODO: Implement brand campaign */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Launch Brand Campaign ($2,000)")
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { /* TODO: Implement customer research */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Customer Research ($1,500)")
                }
            }
        }
    }
}

@Composable
fun MarketingAnalyticsTab(uiState: MarketingUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Marketing Analytics",
            style = MaterialTheme.typography.headlineMedium
        )

        // Customer Metrics
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Customer Metrics", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))

                uiState.analytics?.customerMetrics?.let { metrics ->
                    Text("Total Customers: ${metrics.totalCustomers}")
                    Text("New Customers: ${metrics.newCustomers}")
                    Text("Churn Rate: ${String.format("%.1f", metrics.churnRate * 100)}%")
                    Text("Retention Rate: ${String.format("%.1f", metrics.retentionRate * 100)}%")
                    Text("Average CLV: $${metrics.averageLifetimeValue}")
                    Text("CAC: $${metrics.customerAcquisitionCost}")
                    Text("CLV/CAC Ratio: ${String.format("%.1f", metrics.clvToCacRatio)}")
                    Text("NPS Score: ${String.format("%.1f", metrics.npsScore)}")
                } ?: Text("Analytics data not available")
            }
        }

        // Channel Performance
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Channel Performance", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))

                uiState.analytics?.channelMetrics?.forEach { (channel, metrics) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(channel.name)
                        Text("ROI: ${String.format("%.2f", metrics.roi)}x")
                    }
                    Text("Cost: $${String.format("%.0f", metrics.cost)} | Revenue: $${metrics.revenue}",
                        style = MaterialTheme.typography.bodySmall)
                    LinearProgressIndicator(
                        progress = (metrics.roi / 5.0).toFloat().coerceIn(0f, 1f), // Max 5x ROI
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // ROI Analysis
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("ROI Analysis", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))

                uiState.analytics?.roiAnalysis?.let { roi ->
                    Text("Overall ROI: ${String.format("%.2f", roi.overallROI)}x")
                    Text("Payback Period: ${String.format("%.1f", roi.paybackPeriod)} months")

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Top Performing Channels:", style = MaterialTheme.typography.bodyMedium)
                    roi.channelROI.entries.sortedByDescending { it.value }.take(3).forEach { (channel, channelRoi) ->
                        Text("• ${channel.name}: ${String.format("%.2f", channelRoi)}x")
                    }
                }
            }
        }

        // Attribution Analysis
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Attribution Analysis", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))

                uiState.analytics?.attributionModels?.let { attribution ->
                    Text("Multi-Touch Attribution:", style = MaterialTheme.typography.bodyMedium)
                    attribution.multiTouch.entries.sortedByDescending { it.value }.forEach { (channel, weight) ->
                        Text("• ${channel.name}: ${String.format("%.1f", weight * 100)}%")
                    }
                }
            }
        }
    }
}