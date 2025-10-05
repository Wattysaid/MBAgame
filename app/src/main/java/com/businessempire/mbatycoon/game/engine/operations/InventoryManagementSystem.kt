package com.businessempire.mbatycoon.game.engine.operations

import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

@Singleton
class InventoryManagementSystem @Inject constructor() {

    fun calculateEOQ(item: InventoryItem): EOQCalculation {
        val annualDemand = item.demandRate * 365
        val orderingCost = item.orderingCost
        val carryingCost = item.carryingCost

        // EOQ = sqrt(2DS/H)
        // Where D = annual demand, S = ordering cost, H = carrying cost per unit
        val eoq = sqrt((2 * annualDemand * orderingCost.toDouble()) / carryingCost.toDouble()).toInt()

        // Total annual cost = (D/Q)S + (Q/2)H
        val orderingCostAnnual = (annualDemand / eoq) * orderingCost.toDouble()
        val carryingCostAnnual = (eoq / 2.0) * carryingCost.toDouble()
        val totalAnnualCost = BigDecimal(orderingCostAnnual + carryingCostAnnual)

        // Order frequency = D/Q
        val orderFrequency = annualDemand / eoq

        // Safety stock and reorder point
        val safetyStock = calculateSafetyStock(item)
        val reorderPoint = safetyStock + (item.demandRate * item.leadTime)

        return EOQCalculation(
            itemId = item.id,
            annualDemand = annualDemand,
            orderingCost = orderingCost,
            carryingCost = carryingCost,
            unitCost = item.unitCost,
            eoq = eoq,
            totalAnnualCost = totalAnnualCost,
            orderFrequency = orderFrequency,
            safetyStock = safetyStock,
            reorderPoint = reorderPoint.toInt()
        )
    }

    fun calculateSafetyStock(item: InventoryItem): Int {
        // Safety Stock = Z × σ_d × √L
        // Where Z = service level factor, σ_d = demand std dev, L = lead time

        val serviceLevel = 0.95 // 95% service level
        val zScore = 1.645 // Z-score for 95% confidence

        // Estimate standard deviation from variability
        val demandStdDev = item.demandRate * item.demandVariability
        val leadTimeStdDev = item.leadTime * 0.2 // Assume 20% lead time variability

        // Safety stock for demand uncertainty
        val demandSafetyStock = zScore * demandStdDev * sqrt(item.leadTime.toDouble())

        // Safety stock for lead time uncertainty
        val leadTimeSafetyStock = zScore * item.demandRate * leadTimeStdDev

        // Total safety stock
        return (demandSafetyStock + leadTimeSafetyStock).toInt()
    }

    fun optimizeInventoryLevels(items: List<InventoryItem>): InventoryOptimizationResult {
        val recommendations = mutableListOf<InventoryRecommendation>()
        var totalCarryingCost = BigDecimal.ZERO
        var totalOrderingCost = BigDecimal.ZERO
        var totalStockoutCost = BigDecimal.ZERO

        items.forEach { item ->
            val eoq = calculateEOQ(item)
            totalCarryingCost += eoq.totalAnnualCost

            // Check current stock levels
            if (item.currentStock < item.reorderPoint) {
                recommendations.add(InventoryRecommendation(
                    itemId = item.id,
                    itemName = item.name,
                    type = RecommendationType.REORDER,
                    description = "Reorder ${eoq.eoq} units (EOQ: ${eoq.eoq})",
                    quantity = eoq.eoq,
                    estimatedCost = BigDecimal(eoq.eoq) * item.unitCost,
                    priority = Priority.HIGH
                ))
            }

            // Check for overstock
            if (item.currentStock > item.maximumStock) {
                val excess = item.currentStock - item.maximumStock
                recommendations.add(InventoryRecommendation(
                    itemId = item.id,
                    itemName = item.name,
                    type = RecommendationType.REDUCE_STOCK,
                    description = "Reduce stock by $excess units (over maximum)",
                    quantity = -excess,
                    estimatedCost = BigDecimal.ZERO,
                    priority = Priority.MEDIUM
                ))
            }

            // Check for obsolete inventory
            if (item.expiryDate != null &&
                item.expiryDate < LocalDateTime.now().plus(30 * 24 * 60 * 60 * 1000L)) {
                recommendations.add(InventoryRecommendation(
                    itemId = item.id,
                    itemName = item.name,
                    type = RecommendationType.DISPOSE,
                    description = "Dispose of expiring inventory",
                    quantity = item.currentStock,
                    estimatedCost = BigDecimal(item.currentStock) * item.unitCost * BigDecimal(0.5), // 50% loss
                    priority = Priority.HIGH
                ))
            }
        }

        // Calculate inventory turnover ratio
        val totalInventoryValue = items.sumOf { BigDecimal(it.currentStock) * it.unitCost }
        val costOfGoodsSold = items.sumOf { item ->
            BigDecimal(item.demandRate * 365) * item.unitCost
        }
        val inventoryTurnover = if (totalInventoryValue > BigDecimal.ZERO) {
            costOfGoodsSold / totalInventoryValue
        } else BigDecimal.ZERO

        return InventoryOptimizationResult(
            totalItems = items.size,
            totalInventoryValue = totalInventoryValue,
            inventoryTurnoverRatio = inventoryTurnover.toDouble(),
            totalCarryingCost = totalCarryingCost,
            totalOrderingCost = totalOrderingCost,
            totalStockoutCost = totalStockoutCost,
            recommendations = recommendations.sortedByDescending { it.priority.ordinal },
            optimizationScore = calculateOptimizationScore(items),
            generatedAt = LocalDateTime.now()
        )
    }

    fun implementJIT(item: InventoryItem): JITImplementation {
        // Just-in-Time implementation
        val currentInventory = item.currentStock
        val dailyDemand = item.demandRate
        val leadTime = item.leadTime

        // JIT target inventory = daily demand × lead time
        val jitTargetInventory = (dailyDemand * leadTime).toInt()

        // Reduction in inventory
        val inventoryReduction = currentInventory - jitTargetInventory

        // Cost savings from reduced carrying costs
        val annualSavings = BigDecimal(inventoryReduction) * item.carryingCost

        // Implementation requirements
        val requirements = listOf(
            "Supplier reliability > 95%",
            "Setup time reduction to < 10 minutes",
            "Quality control at source",
            "Pull system implementation",
            "Cross-training of employees"
        )

        return JITImplementation(
            itemId = item.id,
            currentInventory = currentInventory,
            jitTargetInventory = jitTargetInventory,
            inventoryReduction = inventoryReduction,
            annualSavings = annualSavings,
            implementationCost = BigDecimal(50000), // Setup costs
            requirements = requirements,
            feasibility = calculateJITFeasibility(item),
            paybackPeriod = 12 // months
        )
    }

    fun forecastDemand(
        item: InventoryItem,
        historicalData: List<DemandData>,
        forecastPeriod: Int = 30 // days
    ): DemandForecastResult {
        // Simple moving average forecast
        val recentDemand = historicalData.takeLast(30).map { it.quantity }
        val averageDemand = recentDemand.average()

        // Calculate trend
        val trend = if (recentDemand.size >= 2) {
            val recent = recentDemand.takeLast(10).average()
            val older = recentDemand.take(10).average()
            (recent - older) / older
        } else 0.0

        // Seasonal adjustment (simplified)
        val seasonalFactor = calculateSeasonalFactor(historicalData)

        // Forecast with trend and seasonality
        val forecast = mutableListOf<DemandForecastPoint>()
        for (i in 1..forecastPeriod) {
            val baseDemand = averageDemand * (1 + trend * (i / 30.0))
            val adjustedDemand = baseDemand * seasonalFactor
            val confidence = maxOf(0.5, 1.0 - (i / forecastPeriod.toDouble()) * 0.3) // Decreasing confidence

            forecast.add(DemandForecastPoint(
                date = LocalDateTime.now().plus(i * 24 * 60 * 60 * 1000L),
                quantity = adjustedDemand.toInt(),
                confidence = confidence
            ))
        }

        return DemandForecastResult(
            itemId = item.id,
            forecastPeriod = forecastPeriod,
            averageDemand = averageDemand,
            trend = trend,
            seasonalFactor = seasonalFactor,
            forecast = forecast,
            accuracy = calculateForecastAccuracy(historicalData),
            generatedAt = LocalDateTime.now()
        )
    }

    fun calculateInventoryMetrics(items: List<InventoryItem>): InventoryMetrics {
        val totalValue = items.sumOf { BigDecimal(it.currentStock) * it.unitCost }
        val totalCarryingCost = items.sumOf { BigDecimal(it.currentStock) * it.carryingCost / BigDecimal(365) }
        val totalOrderingCost = items.sumOf { item ->
            val eoq = calculateEOQ(item)
            BigDecimal(eoq.orderFrequency) * item.orderingCost
        }

        // Inventory turnover = COGS / Average Inventory
        val cogs = items.sumOf { BigDecimal(it.demandRate * 365) * it.unitCost }
        val avgInventory = totalValue / BigDecimal(2) // Simplified average
        val turnoverRatio = if (avgInventory > BigDecimal.ZERO) (cogs / avgInventory).toDouble() else 0.0

        // Days of inventory = 365 / turnover ratio
        val daysOfInventory = if (turnoverRatio > 0) 365.0 / turnoverRatio else 0.0

        // Stockout rate (simplified estimation)
        val stockoutRate = items.map { item ->
            val safetyStock = calculateSafetyStock(item)
            if (item.currentStock < safetyStock) 0.1 else 0.0 // Simplified
        }.average()

        // Obsolete inventory (items with low turnover)
        val obsoleteValue = items.filter { item ->
            val itemTurnover = if (BigDecimal(item.currentStock) * item.unitCost > BigDecimal.ZERO) {
                (BigDecimal(item.demandRate * 365) * item.unitCost) / (BigDecimal(item.currentStock) * item.unitCost)
            } else 0.0
            itemTurnover < 1.0 // Less than 1 turnover per year
        }.sumOf { BigDecimal(it.currentStock) * it.unitCost }

        return InventoryMetrics(
            inventoryTurnoverRatio = turnoverRatio,
            daysOfInventory = daysOfInventory,
            stockoutRate = stockoutRate,
            carryingCost = totalCarryingCost,
            orderingCost = totalOrderingCost,
            stockoutCost = BigDecimal(10000), // Placeholder
            inventoryAccuracy = 0.95, // Placeholder
            obsoleteInventory = obsoleteValue
        )
    }

    private fun calculateOptimizationScore(items: List<InventoryItem>): Double {
        var score = 0.0
        val totalItems = items.size

        // Stockout prevention (30% weight)
        val stockoutScore = items.count { it.currentStock >= it.reorderPoint }.toDouble() / totalItems
        score += stockoutScore * 0.3

        // Carrying cost efficiency (30% weight)
        val carryingScore = items.map { item ->
            val optimalStock = calculateEOQ(item).eoq
            val currentDeviation = Math.abs(item.currentStock - optimalStock).toDouble() / optimalStock
            maxOf(0.0, 1.0 - currentDeviation)
        }.average()
        score += carryingScore * 0.3

        // Service level (25% weight)
        val serviceScore = items.map { item ->
            val safetyStock = calculateSafetyStock(item)
            if (item.currentStock >= safetyStock) 1.0 else 0.5
        }.average()
        score += serviceScore * 0.25

        // Inventory turnover (15% weight)
        val metrics = calculateInventoryMetrics(items)
        val turnoverScore = minOf(metrics.inventoryTurnoverRatio / 12.0, 1.0) // Target 12 turnovers/year
        score += turnoverScore * 0.15

        return score
    }

    private fun calculateJITFeasibility(item: InventoryItem): Double {
        var feasibility = 0.0

        // Supplier reliability (40% weight)
        feasibility += item.supplierReliability * 0.4

        // Demand stability (30% weight)
        feasibility += (1.0 - item.demandVariability) * 0.3

        // Lead time reliability (20% weight)
        val leadTimeReliability = if (item.leadTime < 7) 1.0 else if (item.leadTime < 14) 0.7 else 0.4
        feasibility += leadTimeReliability * 0.2

        // Setup time feasibility (10% weight)
        // Assuming current setup time - shorter is better for JIT
        feasibility += 0.1 // Placeholder

        return feasibility
    }

    private fun calculateSeasonalFactor(historicalData: List<DemandData>): Double {
        // Simplified seasonal calculation
        if (historicalData.size < 12) return 1.0

        val monthlyData = historicalData.takeLast(12).groupBy { it.date.monthNumber }
        val monthlyAverages = monthlyData.mapValues { (_, data) -> data.map { it.quantity }.average() }
        val overallAverage = monthlyAverages.values.average()

        // Current month factor
        val currentMonth = LocalDateTime.now().monthNumber
        return monthlyAverages[currentMonth]?.div(overallAverage) ?: 1.0
    }

    private fun calculateForecastAccuracy(historicalData: List<DemandData>): Double {
        if (historicalData.size < 10) return 0.0

        // Calculate MAPE (Mean Absolute Percentage Error)
        val errors = mutableListOf<Double>()
        for (i in 1 until historicalData.size) {
            val actual = historicalData[i].quantity.toDouble()
            val predicted = historicalData[i-1].quantity.toDouble() // Simple naive forecast
            if (actual > 0) {
                errors.add(Math.abs(actual - predicted) / actual)
            }
        }

        return 1.0 - (errors.average()) // Convert error to accuracy
    }
}

// Supporting data classes
data class InventoryOptimizationResult(
    val totalItems: Int,
    val totalInventoryValue: BigDecimal,
    val inventoryTurnoverRatio: Double,
    val totalCarryingCost: BigDecimal,
    val totalOrderingCost: BigDecimal,
    val totalStockoutCost: BigDecimal,
    val recommendations: List<InventoryRecommendation>,
    val optimizationScore: Double,
    val generatedAt: LocalDateTime
)

data class InventoryRecommendation(
    val itemId: String,
    val itemName: String,
    val type: RecommendationType,
    val description: String,
    val quantity: Int,
    val estimatedCost: BigDecimal,
    val priority: Priority
)

enum class RecommendationType {
    REORDER, REDUCE_STOCK, DISPOSE, TRANSFER, CONSOLIDATE
}

data class JITImplementation(
    val itemId: String,
    val currentInventory: Int,
    val jitTargetInventory: Int,
    val inventoryReduction: Int,
    val annualSavings: BigDecimal,
    val implementationCost: BigDecimal,
    val requirements: List<String>,
    val feasibility: Double,
    val paybackPeriod: Int // months
)

data class DemandData(
    val date: LocalDateTime,
    val quantity: Int
)

data class DemandForecastResult(
    val itemId: String,
    val forecastPeriod: Int,
    val averageDemand: Double,
    val trend: Double,
    val seasonalFactor: Double,
    val forecast: List<DemandForecastPoint>,
    val accuracy: Double,
    val generatedAt: LocalDateTime
)

data class DemandForecastPoint(
    val date: LocalDateTime,
    val quantity: Int,
    val confidence: Double
)