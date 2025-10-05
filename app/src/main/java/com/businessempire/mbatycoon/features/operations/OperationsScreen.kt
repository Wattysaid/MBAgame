package com.businessempire.mbatycoon.features.operations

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
import androidx.navigation.NavHostController
import com.businessempire.mbatycoon.ui.components.GameTopBar
import com.businessempire.mbatycoon.ui.components.GameBottomNavigation
import com.businessempire.mbatycoon.ui.navigation.Screen
import com.businessempire.mbatycoon.game.engine.Season
import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.businessempire.mbatycoon.features.operations.OperationType
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperationsScreen(
    navController: NavHostController,
    viewModel: OperationsViewModel = hiltViewModel()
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
                        text = { Text("Production") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Supply Chain") }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Quality") }
        )
    }
}

@Composable
fun QualityMetricItem(label: String, value: String, trend: Double) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (trend >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (trend >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            )
            Text(
                text = "${if (trend >= 0) "+" else ""}${String.format("%.1f", trend)}%",
                style = MaterialTheme.typography.labelSmall,
                color = if (trend >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            )
        }
    }
}

@Composable
fun InspectionCard(inspection: QualityInspection) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Inspection ${inspection.id}",
                    style = MaterialTheme.typography.headlineSmall
                )
                val resultColor = when (inspection.results.result) {
                    InspectionResult.ACCEPT -> Color(0xFF4CAF50)
                    InspectionResult.REJECT -> Color(0xFFF44336)
                    InspectionResult.CONTINUE_INSPECTION -> Color(0xFFFF9800)
                }
                Chip(
                    text = inspection.results.result.name,
                    colors = ChipDefaults.chipColors(
                        containerColor = resultColor.copy(alpha = 0.1f),
                        labelColor = resultColor
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Inspection details
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Type", style = MaterialTheme.typography.labelMedium)
                    Text(
                        inspection.type.name,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sample Size", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${inspection.sampleSize}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Defects", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${inspection.results.defectsFound}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (inspection.results.defectsFound > 0) Color(0xFFF44336) else Color(0xFF4CAF50)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Inspector", style = MaterialTheme.typography.labelMedium)
                    Text(
                        inspection.performedBy,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Acceptance criteria
            Text(
                "AQL: ${inspection.acceptanceCriteria.acceptableQualityLevel * 100}% | " +
                "Lot Size: ${inspection.acceptanceCriteria.lotSize}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "Performed: ${inspection.timestamp}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
}

@Composable
fun SupplyChainMetricItem(label: String, value: String, trend: Double) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (trend >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (trend >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            )
            Text(
                text = "${if (trend >= 0) "+" else ""}${String.format("%.1f", trend)}%",
                style = MaterialTheme.typography.labelSmall,
                color = if (trend >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            )
        }
    }
}

@Composable
fun InventoryItemCard(item: InventoryItem, viewModel: OperationsViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.name, style = MaterialTheme.typography.headlineSmall)
                val stockStatus = when {
                    item.currentStock <= item.minimumStock -> "LOW STOCK"
                    item.currentStock >= item.maximumStock -> "OVERSTOCK"
                    else -> "NORMAL"
                }
                val statusColor = when (stockStatus) {
                    "LOW STOCK" -> MaterialTheme.colorScheme.error
                    "OVERSTOCK" -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.primary
                }
                Chip(
                    text = stockStatus,
                    colors = ChipDefaults.chipColors(
                        containerColor = statusColor.copy(alpha = 0.1f),
                        labelColor = statusColor
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Stock levels
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Current", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${item.currentStock}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reorder", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${item.reorderPoint}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Max", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${item.maximumStock}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Turnover", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${String.format("%.1f", item.demandRate * 365 / item.currentStock)}x",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar for stock level
            val stockPercentage = (item.currentStock.toFloat() / item.maximumStock.toFloat()).coerceIn(0f, 1f)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Stock Level", style = MaterialTheme.typography.bodyMedium)
                    Text("${String.format("%.1f", stockPercentage * 100)}%", style = MaterialTheme.typography.bodyMedium)
                }
                LinearProgressIndicator(
                    progress = stockPercentage,
                    modifier = Modifier.fillMaxWidth(),
                    color = when {
                        stockPercentage < 0.2f -> MaterialTheme.colorScheme.error
                        stockPercentage > 0.8f -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { viewModel.calculateEOQ(item.id) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("EOQ")
                }
                OutlinedButton(
                    onClick = { viewModel.implementJIT(item.id) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("JIT")
                }
            }
        }
    }
}

@Composable
fun SupplierCard(supplier: Supplier, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(supplier.name, style = MaterialTheme.typography.headlineSmall)
                val reliabilityColor = when {
                    supplier.reliability >= 0.95 -> Color(0xFF4CAF50)
                    supplier.reliability >= 0.85 -> Color(0xFFFF9800)
                    else -> Color(0xFFF44336)
                }
                Chip(
                    text = "${String.format("%.1f", supplier.reliability * 100)}%",
                    colors = ChipDefaults.chipColors(
                        containerColor = reliabilityColor.copy(alpha = 0.1f),
                        labelColor = reliabilityColor
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Key metrics
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Lead Time", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${supplier.leadTime} days",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Quality", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${String.format("%.1f", supplier.qualityRating * 100)}%",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Price Comp.", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${String.format("%.1f", supplier.priceCompetitiveness * 100)}%",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Contract", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${supplier.contractValue}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Certifications
            if (supplier.certifications.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Certifications",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        supplier.certifications.joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun EnhancedErrorDialog(
    error: String,
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Operation Failed", style = MaterialTheme.typography.headlineSmall)
            }
        },
        text = {
            Column {
                Text(
                    error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "What would you like to do?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onRetry) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Retry",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Retry")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Dismiss")
            }
        }
    )
}

@Composable
fun SuccessSnackbar(
    message: String,
    onDismiss: () -> Unit
) {
    Snackbar(
        modifier = Modifier.padding(16.dp),
        action = {
            TextButton(onClick = onDismiss) {
                Text("OK", color = MaterialTheme.colorScheme.primary)
            }
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Success",
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun LoadingOverlay(
    isLoading: Boolean,
    loadingMessage: String
) {
    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.padding(32.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        loadingMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun OperationLoadingIndicators(uiState: OperationsUiState) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Schedule creation loading
        if (uiState.isCreatingSchedule) {
            OperationLoadingCard("Creating Production Schedule", "Optimizing capacity and minimizing bottlenecks...")
        }

        // Capacity optimization loading
        if (uiState.isOptimizingCapacity) {
            OperationLoadingCard("Optimizing Capacity", "Analyzing demand forecasts and production constraints...")
        }

        // OEE calculation loading
        if (uiState.isCalculatingOEE) {
            OperationLoadingCard("Calculating OEE", "Analyzing equipment effectiveness metrics...")
        }

        // Inventory optimization loading
        if (uiState.isOptimizingInventory) {
            OperationLoadingCard("Optimizing Inventory", "Calculating EOQ and safety stock levels...")
        }

        // Supply chain optimization loading
        if (uiState.isOptimizingSupplyChain) {
            OperationLoadingCard("Optimizing Supply Chain", "Analyzing network efficiency and transportation routes...")
        }

        // Quality inspection loading
        if (uiState.isPerformingInspection) {
            OperationLoadingCard("Performing Inspection", "Conducting quality control checks...")
        }
    }
}

@Composable
fun OperationLoadingCard(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}
    }
}
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> ProductionTab(viewModel, uiState)
                1 -> SupplyChainTab(viewModel, uiState)
                2 -> QualityTab(viewModel, uiState)
            }

            // Enhanced Error Handling
            uiState.error?.let { error ->
                EnhancedErrorDialog(
                    error = error,
                    onDismiss = { viewModel.clearError() },
                    onRetry = { viewModel.retryLastOperation() }
                )
            }

            // Success Message
            uiState.successMessage?.let { message ->
                SuccessSnackbar(
                    message = message,
                    onDismiss = { viewModel.clearSuccessMessage() }
                )
            }

            // Loading States
            LoadingOverlay(
                isLoading = uiState.isLoading,
                loadingMessage = uiState.loadingMessage
            )

            // Operation-specific loading indicators
            OperationLoadingIndicators(uiState)
        }
    }
}

@Composable
fun ProductionTab(viewModel: OperationsViewModel, uiState: OperationsUiState) {
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showOEEDialog by remember { mutableStateOf(false) }
    var showCapacityDialog by remember { mutableStateOf(false) }
    var selectedLineForOEE by remember { mutableStateOf<String?>(null) }

    // Real-time updates simulation
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000) // Update every 5 seconds
            // In a real app, this would poll for updates or use WebSocket
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Production Management",
                style = MaterialTheme.typography.headlineMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showCapacityDialog = true }) {
                    Text("Optimize")
                }
                Button(onClick = { showScheduleDialog = true }) {
                    Text("Schedule")
                }
                Button(onClick = { showOEEDialog = true }) {
                    Text("OEE")
                }
            }
        }

        // Real-time Production Overview
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Production Overview", style = MaterialTheme.typography.headlineSmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Circle,
                            contentDescription = "Live",
                            tint = Color.Green,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Live", style = MaterialTheme.typography.labelSmall, color = Color.Green)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                uiState.productionMetrics?.let { metrics ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ProductionMetricItem(
                            label = "Capacity",
                            value = "${String.format("%.1f", metrics.capacityUtilization * 100)}%",
                            trend = 2.5
                        )
                        ProductionMetricItem(
                            label = "OEE",
                            value = "${String.format("%.1f", metrics.overallEquipmentEffectiveness * 100)}%",
                            trend = 1.2
                        )
                        ProductionMetricItem(
                            label = "Efficiency",
                            value = "${String.format("%.1f", metrics.productionEfficiency * 100)}%",
                            trend = -0.8
                        )
                        ProductionMetricItem(
                            label = "Quality",
                            value = "${String.format("%.2f", (1 - metrics.defectRate) * 100)}%",
                            trend = 3.1
                        )
                    }
                }
            }
        }

        // Production Lines with Real-time Monitoring
        Text("Production Lines", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(uiState.productionLines) { line ->
                EnhancedProductionLineCard(line, viewModel) { selectedLine ->
                    selectedLineForOEE = selectedLine
                    showOEEDialog = true
                }
            }
        }

        // Alerts and Notifications
        if (uiState.productionSchedule?.bottlenecks?.isNotEmpty() == true) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Production Bottlenecks Detected",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    uiState.productionSchedule.bottlenecks.take(2).forEach { bottleneck ->
                        Text(
                            "• ${bottleneck.lineName}: ${String.format("%.1f", bottleneck.utilizationRate * 100)}% utilization",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // Capacity Optimization Results
        uiState.capacityOptimization?.let { optimization ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Capacity Analysis", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Current: ${optimization.currentCapacity} units/day")
                            Text("Required: ${optimization.requiredCapacity} units/day")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gap: ${optimization.capacityGap} units")
                            Text("Utilization: ${String.format("%.1f", optimization.utilizationRate * 100)}%")
                        }
                    }

                    if (optimization.recommendations.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Recommendations:", style = MaterialTheme.typography.bodyMedium)
                        optimization.recommendations.take(2).forEach { rec ->
                            Row(verticalAlignment = Alignment.Top) {
                                Text("• ", style = MaterialTheme.typography.bodyMedium)
                                Text(rec.description, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // Production Schedule Summary
        uiState.productionSchedule?.let { schedule ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Schedule Status", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Orders: ${schedule.scheduledOrders.size}")
                            Text("Lines: ${uiState.productionLines.size}")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bottlenecks: ${schedule.bottlenecks.size}")
                            Text("Efficiency: ${String.format("%.1f", schedule.overallEfficiency * 100)}%")
                        }
                    }
                }
            }
        }
    }

    // Enhanced Schedule Dialog
    if (showScheduleDialog) {
        var scheduleDuration by remember { mutableStateOf(30) }
        var optimizeFor by remember { mutableStateOf("capacity") }

        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            title = { Text("Production Scheduling") },
            text = {
                Column {
                    Text("Create an optimized production schedule")
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = scheduleDuration.toString(),
                        onValueChange = { scheduleDuration = it.toIntOrNull() ?: 30 },
                        label = { Text("Duration (days)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Optimize for:", style = MaterialTheme.typography.bodyMedium)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        RadioButton(
                            selected = optimizeFor == "capacity",
                            onClick = { optimizeFor = "capacity" }
                        )
                        Text("Capacity Utilization", modifier = Modifier.padding(start = 8.dp))

                        Spacer(modifier = Modifier.width(16.dp))

                        RadioButton(
                            selected = optimizeFor == "efficiency",
                            onClick = { optimizeFor = "efficiency" }
                        )
                        Text("Production Efficiency", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.createProductionSchedule(scheduleDuration)
                    showScheduleDialog = false
                }) {
                    Text("Create Schedule")
                }
            },
            dismissButton = {
                TextButton(onClick = { showScheduleDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Enhanced OEE Dialog
    if (showOEEDialog) {
        val lineOptions = uiState.productionLines.map { it.id to it.name }
        var selectedLine by remember { mutableStateOf(selectedLineForOEE ?: lineOptions.firstOrNull()?.first ?: "") }
        var periodDays by remember { mutableStateOf(30) }

        AlertDialog(
            onDismissRequest = { showOEEDialog = false },
            title = { Text("OEE Analysis") },
            text = {
                Column {
                    Text("Calculate Overall Equipment Effectiveness")
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Select production line:")
                    Spacer(modifier = Modifier.height(8.dp))
                    lineOptions.forEach { (id, name) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            RadioButton(
                                selected = selectedLine == id,
                                onClick = { selectedLine = id }
                            )
                            Text(name, modifier = Modifier.padding(start = 8.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = periodDays.toString(),
                        onValueChange = { periodDays = it.toIntOrNull() ?: 30 },
                        label = { Text("Analysis Period (days)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.calculateOEE(selectedLine, periodDays)
                    showOEEDialog = false
                    selectedLineForOEE = null
                }) {
                    Text("Calculate OEE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOEEDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Capacity Optimization Dialog
    if (showCapacityDialog) {
        AlertDialog(
            onDismissRequest = { showCapacityDialog = false },
            title = { Text("Capacity Optimization") },
            text = {
                Text("Run capacity analysis to identify bottlenecks and optimization opportunities?")
            },
            confirmButton = {
                Button(onClick = {
                    // Generate sample demand forecast
                    val demandForecast = listOf(
                        DemandForecast(LocalDateTime(2024, 11, 1, 0, 0), 1200.0, 0.1),
                        DemandForecast(LocalDateTime(2024, 12, 1, 0, 0), 1350.0, 0.12),
                        DemandForecast(LocalDateTime(2025, 1, 1, 0, 0), 1100.0, 0.08)
                    )
                    viewModel.optimizeCapacity(demandForecast)
                    showCapacityDialog = false
                }) {
                    Text("Run Analysis")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCapacityDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProductionLineCard(line: ProductionLine, viewModel: OperationsViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(line.name, style = MaterialTheme.typography.headlineSmall)
                Chip(text = line.status.name)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Type: ${line.type.name}")
            Text("Capacity: ${line.capacity} units/hour")
            Text("Utilization: ${String.format("%.1f", line.currentUtilization * 100)}%")
            Text("Efficiency: ${String.format("%.1f", line.efficiency * 100)}%")
            Text("Defect Rate: ${String.format("%.2f", line.defectRate * 100)}%")

            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = line.currentUtilization.toFloat(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { viewModel.calculateOEE(line.id, 30) }) {
                    Text("OEE")
                }
                OutlinedButton(onClick = { /* Maintenance */ }) {
                    Text("Maintain")
                }
            }
        }
    }
}

@Composable
fun ProductionMetricItem(label: String, value: String, trend: Double) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (trend >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (trend >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            )
            Text(
                text = "${if (trend >= 0) "+" else ""}${String.format("%.1f", trend)}%",
                style = MaterialTheme.typography.labelSmall,
                color = if (trend >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            )
        }
    }
}

@Composable
fun EnhancedProductionLineCard(
    line: ProductionLine,
    viewModel: OperationsViewModel,
    onOEEClick: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header with status indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Status indicator
                    val statusColor = when (line.status) {
                        ProductionStatus.OPERATIONAL -> Color(0xFF4CAF50)
                        ProductionStatus.IDLE -> Color(0xFFFF9800)
                        ProductionStatus.DOWN -> Color(0xFFF44336)
                        ProductionStatus.MAINTENANCE -> Color(0xFF2196F3)
                    }
                    Icon(
                        imageVector = Icons.Default.Circle,
                        contentDescription = "Status",
                        tint = statusColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(line.name, style = MaterialTheme.typography.headlineSmall)
                }
                Chip(
                    text = line.status.name,
                    colors = ChipDefaults.chipColors(
                        containerColor = when (line.status) {
                            ProductionStatus.OPERATIONAL -> MaterialTheme.colorScheme.primaryContainer
                            ProductionStatus.IDLE -> MaterialTheme.colorScheme.secondaryContainer
                            ProductionStatus.DOWN -> MaterialTheme.colorScheme.errorContainer
                            ProductionStatus.MAINTENANCE -> MaterialTheme.colorScheme.tertiaryContainer
                        }
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Key metrics in a grid
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Capacity", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${line.capacity}/hour",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Utilization", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${String.format("%.1f", line.currentUtilization * 100)}%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (line.currentUtilization > 0.9) Color(0xFFF44336)
                               else if (line.currentUtilization > 0.7) Color(0xFFFF9800)
                               else Color(0xFF4CAF50)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Efficiency", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${String.format("%.1f", line.efficiency * 100)}%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (line.efficiency > 0.85) Color(0xFF4CAF50)
                               else if (line.efficiency > 0.7) Color(0xFFFF9800)
                               else Color(0xFFF44336)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Quality", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${String.format("%.2f", (1 - line.defectRate) * 100)}%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (line.defectRate < 0.02) Color(0xFF4CAF50)
                               else if (line.defectRate < 0.05) Color(0xFFFF9800)
                               else Color(0xFFF44336)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar with utilization
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Current Load",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "${String.format("%.1f", line.currentUtilization * 100)}%",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                LinearProgressIndicator(
                    progress = line.currentUtilization.toFloat(),
                    modifier = Modifier.fillMaxWidth(),
                    color = when {
                        line.currentUtilization > 0.9 -> MaterialTheme.colorScheme.error
                        line.currentUtilization > 0.7 -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onOEEClick(line.id) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "OEE",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("OEE")
                }

                OutlinedButton(
                    onClick = { /* Start/Stop production */ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (line.status == ProductionStatus.OPERATIONAL)
                            MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (line.status == ProductionStatus.OPERATIONAL)
                            Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (line.status == ProductionStatus.OPERATIONAL) "Stop" else "Start",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (line.status == ProductionStatus.OPERATIONAL) "Stop" else "Start")
                }

                OutlinedButton(
                    onClick = { /* Schedule maintenance */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = "Maintain",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Maintain")
                }
            }

            // Maintenance info if applicable
            if (line.status == ProductionStatus.MAINTENANCE) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Next maintenance",
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Next maintenance: ${line.nextMaintenance}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SupplyChainTab(viewModel: OperationsViewModel, uiState: OperationsUiState) {
    var showSupplierDialog by remember { mutableStateOf(false) }
    var showInventoryDialog by remember { mutableStateOf(false) }
    var showOptimizationDialog by remember { mutableStateOf(false) }
    var selectedSupplier by remember { mutableStateOf<Supplier?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Supply Chain Management",
                style = MaterialTheme.typography.headlineMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showOptimizationDialog = true }) {
                    Text("Optimize")
                }
                Button(onClick = { showInventoryDialog = true }) {
                    Text("Inventory")
                }
                Button(onClick = { showSupplierDialog = true }) {
                    Text("Suppliers")
                }
            }
        }

        // Supply Chain Overview
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Supply Chain Overview", style = MaterialTheme.typography.headlineSmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = "Supply Chain",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                uiState.supplyChainMetrics?.let { metrics ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        SupplyChainMetricItem(
                            label = "Reliability",
                            value = "${String.format("%.1f", metrics.supplierReliability * 100)}%",
                            trend = 1.2
                        )
                        SupplyChainMetricItem(
                            label = "Lead Time",
                            value = "${String.format("%.1f", metrics.leadTime)} days",
                            trend = -0.5
                        )
                        SupplyChainMetricItem(
                            label = "On-time",
                            value = "${String.format("%.1f", metrics.onTimeDelivery * 100)}%",
                            trend = 2.1
                        )
                        SupplyChainMetricItem(
                            label = "Fulfillment",
                            value = "${String.format("%.1f", metrics.orderFulfillmentRate * 100)}%",
                            trend = 0.8
                        )
                    }
                } ?: Text("Metrics not calculated")
            }
        }

        // Inventory Status
        Text("Inventory Management", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(uiState.inventoryItems.take(3)) { item ->
                InventoryItemCard(item, viewModel)
            }

            item {
                OutlinedButton(
                    onClick = { showInventoryDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View All Inventory (${uiState.inventoryItems.size} items)")
                }
            }
        }

        // Supplier Performance
        Text("Supplier Performance", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(uiState.suppliers.take(2)) { supplier ->
                SupplierCard(supplier) { selectedSupplier = supplier }
            }

            item {
                OutlinedButton(
                    onClick = { showSupplierDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View All Suppliers (${uiState.suppliers.size} suppliers)")
                }
            }
        }

        // Supply Chain Optimization Results
        uiState.supplyChainOptimization?.let { optimization ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Network Optimization", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Total Cost: ${optimization.totalCost}")
                    Text("Lead Time: ${String.format("%.1f", optimization.averageLeadTime)} days")
                    Text("Reliability: ${String.format("%.1f", optimization.networkReliability * 100)}%")

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Key Routes:", style = MaterialTheme.typography.bodyMedium)
                    optimization.optimizedRoutes.take(2).forEach { route ->
                        Text("• ${route.origin} → ${route.destination} (${route.mode})")
                    }
                }
            }
        }

        // Inventory Optimization Results
        uiState.inventoryOptimization?.let { optimization ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Inventory Optimization", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Total Investment: ${optimization.totalInventoryValue}")
                    Text("Turnover Ratio: ${String.format("%.1f", optimization.inventoryTurnoverRatio)}x")
                    Text("Safety Stock: ${optimization.totalSafetyStock} units")

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Recommendations:", style = MaterialTheme.typography.bodyMedium)
                    optimization.recommendations.take(2).forEach { rec ->
                        Text("• ${rec.itemName}: ${rec.action}")
                    }
                }
            }
        }
    }

    // Supplier Selection Dialog
    if (showSupplierDialog) {
        AlertDialog(
            onDismissRequest = { showSupplierDialog = false },
            title = { Text("Supplier Management") },
            text = {
                Column {
                    Text("Select a supplier to evaluate or manage")
                    Spacer(modifier = Modifier.height(16.dp))

                    uiState.suppliers.forEach { supplier ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            onClick = {
                                selectedSupplier = supplier
                                showSupplierDialog = false
                            }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(supplier.name, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Reliability: ${String.format("%.1f", supplier.reliability * 100)}% | Lead Time: ${supplier.leadTime} days",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSupplierDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Inventory Management Dialog
    if (showInventoryDialog) {
        AlertDialog(
            onDismissRequest = { showInventoryDialog = false },
            title = { Text("Inventory Management") },
            text = {
                Column {
                    Text("Select an inventory item to optimize")
                    Spacer(modifier = Modifier.height(16.dp))

                    uiState.inventoryItems.forEach { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            onClick = {
                                viewModel.calculateEOQ(item.id)
                                showInventoryDialog = false
                            }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(item.name, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Stock: ${item.currentStock} | Reorder: ${item.reorderPoint}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.optimizeInventory()
                    showInventoryDialog = false
                }) {
                    Text("Optimize All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInventoryDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Supply Chain Optimization Dialog
    if (showOptimizationDialog) {
        AlertDialog(
            onDismissRequest = { showOptimizationDialog = false },
            title = { Text("Supply Chain Optimization") },
            text = {
                Text("Run comprehensive supply chain network optimization analysis?")
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.optimizeSupplyChain()
                    showOptimizationDialog = false
                }) {
                    Text("Run Optimization")
                }
            },
            dismissButton = {
                TextButton(onClick = { showOptimizationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun QualityTab(viewModel: OperationsViewModel, uiState: OperationsUiState) {
    var showInspectionDialog by remember { mutableStateOf(false) }
    var showSixSigmaDialog by remember { mutableStateOf(false) }
    var showRootCauseDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quality Management",
                style = MaterialTheme.typography.headlineMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showRootCauseDialog = true }) {
                    Text("Root Cause")
                }
                Button(onClick = { showSixSigmaDialog = true }) {
                    Text("Six Sigma")
                }
                Button(onClick = { showInspectionDialog = true }) {
                    Text("Inspect")
                }
            }
        }

        // Quality Overview
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Quality Overview", style = MaterialTheme.typography.headlineSmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.QualityHigh,
                            contentDescription = "Quality",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                uiState.qualityMetrics?.let { metrics ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        QualityMetricItem(
                            label = "Quality Score",
                            value = "${String.format("%.1f", metrics.overallQualityScore)}/10",
                            trend = 0.3
                        )
                        QualityMetricItem(
                            label = "Defect Rate",
                            value = "${String.format("%.2f", metrics.defectRate * 100)}%",
                            trend = -1.2
                        )
                        QualityMetricItem(
                            label = "First Pass",
                            value = "${String.format("%.1f", metrics.firstPassYield * 100)}%",
                            trend = 2.1
                        )
                        QualityMetricItem(
                            label = "Satisfaction",
                            value = "${String.format("%.1f", metrics.customerSatisfaction)}/5",
                            trend = 0.8
                        )
                    }
                } ?: Text("Metrics not calculated")
            }
        }

        // Recent Inspections
        Text("Recent Inspections", style = MaterialTheme.typography.headlineSmall)
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(uiState.qualityData.inspections.take(3)) { inspection ->
                InspectionCard(inspection)
            }

            item {
                OutlinedButton(
                    onClick = { showInspectionDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View All Inspections (${uiState.qualityData.inspections.size} inspections)")
                }
            }
        }

        // Six Sigma Projects
        uiState.sixSigmaProject?.let { project ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Active Six Sigma Project", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(project.processName, style = MaterialTheme.typography.titleMedium)
                    Text("Target: ${String.format("%.4f", project.targetDefectRate * 100)}% defects")
                    Text("Current: ${String.format("%.4f", project.currentDefectRate * 100)}% defects")
                    Text("Progress: ${String.format("%.1f", project.progress * 100)}%")

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = project.progress.toFloat(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Expected Savings: ${project.expectedSavings}")
                    Text("Budget: ${project.budget}")
                }
            }
        }

        // Root Cause Analysis Results
        uiState.rootCauseAnalysis?.let { analysis ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Root Cause Analysis", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Defect Type: ${analysis.defectType}", style = MaterialTheme.typography.titleMedium)
                    Text("Primary Cause: ${analysis.primaryCause}")
                    Text("Contributing Factors: ${analysis.contributingFactors.size}")

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Recommended Actions:", style = MaterialTheme.typography.bodyMedium)
                    analysis.correctiveActions.take(2).forEach { action ->
                        Text("• ${action.description} (${action.priority})")
                    }
                }
            }
        }

        // Quality Improvement Initiatives
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Quality Initiatives", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { /* ISO Certification */ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ISO 9001", style = MaterialTheme.typography.labelMedium)
                            Text("$12,000", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { /* Training */ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Training", style = MaterialTheme.typography.labelMedium)
                            Text("$4,000", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { /* Equipment */ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Equipment", style = MaterialTheme.typography.labelMedium)
                            Text("$18,000", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    // Quality Inspection Dialog
    if (showInspectionDialog) {
        var selectedItem by remember { mutableStateOf("") }
        var sampleSize by remember { mutableStateOf(50) }
        var inspector by remember { mutableStateOf("Quality Inspector A") }

        AlertDialog(
            onDismissRequest = { showInspectionDialog = false },
            title = { Text("Quality Inspection") },
            text = {
                Column {
                    Text("Perform quality inspection on selected item")
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = selectedItem,
                        onValueChange = { selectedItem = it },
                        label = { Text("Item/Batch ID") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = sampleSize.toString(),
                        onValueChange = { sampleSize = it.toIntOrNull() ?: 50 },
                        label = { Text("Sample Size") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = inspector,
                        onValueChange = { inspector = it },
                        label = { Text("Inspector") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (selectedItem.isNotEmpty()) {
                        viewModel.performQualityInspection(selectedItem, selectedItem, sampleSize, inspector)
                        showInspectionDialog = false
                    }
                }) {
                    Text("Perform Inspection")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInspectionDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Six Sigma Project Dialog
    if (showSixSigmaDialog) {
        var processName by remember { mutableStateOf("") }
        var currentDefectRate by remember { mutableStateOf(0.05) }
        var targetDefectRate by remember { mutableStateOf(0.0001) }
        var projectLeader by remember { mutableStateOf("Quality Manager") }
        var budget by remember { mutableStateOf(BigDecimal(50000)) }

        AlertDialog(
            onDismissRequest = { showSixSigmaDialog = false },
            title = { Text("Six Sigma Project") },
            text = {
                Column {
                    Text("Start a Six Sigma quality improvement project")
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = processName,
                        onValueChange = { processName = it },
                        label = { Text("Process Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = String.format("%.4f", currentDefectRate),
                        onValueChange = { currentDefectRate = it.toDoubleOrNull() ?: 0.05 },
                        label = { Text("Current Defect Rate") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = String.format("%.4f", targetDefectRate),
                        onValueChange = { targetDefectRate = it.toDoubleOrNull() ?: 0.0001 },
                        label = { Text("Target Defect Rate") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = projectLeader,
                        onValueChange = { projectLeader = it },
                        label = { Text("Project Leader") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = budget.toString(),
                        onValueChange = { budget = BigDecimal(it.toDoubleOrNull() ?: 50000.0) },
                        label = { Text("Budget") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (processName.isNotEmpty()) {
                        viewModel.implementSixSigmaProject(
                            processName, currentDefectRate, targetDefectRate, projectLeader, budget
                        )
                        showSixSigmaDialog = false
                    }
                }) {
                    Text("Start Project")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSixSigmaDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Root Cause Analysis Dialog
    if (showRootCauseDialog) {
        var selectedDefectType by remember { mutableStateOf(DefectType.DIMENSIONAL) }

        AlertDialog(
            onDismissRequest = { showRootCauseDialog = false },
            title = { Text("Root Cause Analysis") },
            text = {
                Column {
                    Text("Select defect type for root cause analysis")
                    Spacer(modifier = Modifier.height(16.dp))

                    DefectType.values().forEach { defectType ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            RadioButton(
                                selected = selectedDefectType == defectType,
                                onClick = { selectedDefectType = defectType }
                            )
                            Text(defectType.name, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    // Generate sample defect data
                    val defectData = listOf(
                        DefectData(LocalDateTime(2024, 9, 1, 0, 0), 15),
                        DefectData(LocalDateTime(2024, 9, 15, 0, 0), 12),
                        DefectData(LocalDateTime(2024, 10, 1, 0, 0), 18)
                    )
                    viewModel.performRootCauseAnalysis(selectedDefectType, defectData)
                    showRootCauseDialog = false
                }) {
                    Text("Analyze")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRootCauseDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}