package com.businessempire.mbatycoon.game.engine.operations

import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

@Singleton
class ProductionPlanningSystem @Inject constructor() {

    fun createProductionSchedule(
        orders: List<ProductionOrder>,
        productionLines: List<ProductionLine>,
        timeHorizon: Int = 30 // days
    ): ProductionSchedule {
        val scheduledOrders = mutableListOf<ScheduledOrder>()
        val lineSchedules = mutableMapOf<String, MutableList<ScheduledOrder>>()

        // Initialize line schedules
        productionLines.forEach { line ->
            lineSchedules[line.id] = mutableListOf()
        }

        // Sort orders by priority and due date
        val prioritizedOrders = orders.sortedWith(compareBy<ProductionOrder> {
            when (it.priority) {
                OrderPriority.CRITICAL -> 1
                OrderPriority.HIGH -> 2
                OrderPriority.MEDIUM -> 3
                OrderPriority.LOW -> 4
            }
        }.thenBy { it.dueDate })

        // Schedule orders using forward scheduling
        val currentTime = LocalDateTime.now()
        var currentSlot = currentTime

        for (order in prioritizedOrders) {
            val bestLine = findBestProductionLine(order, productionLines, currentSlot)
            if (bestLine != null) {
                val scheduledOrder = scheduleOrderOnLine(order, bestLine, currentSlot)
                scheduledOrders.add(scheduledOrder)
                lineSchedules[bestLine.id]?.add(scheduledOrder)

                // Update current slot based on completion time
                currentSlot = max(currentSlot, scheduledOrder.endTime)
            }
        }

        return ProductionSchedule(
            id = "schedule_${System.currentTimeMillis()}",
            period = com.businessempire.mbatycoon.core.domain.models.financial.Period(
                com.businessempire.mbatycoon.core.domain.models.financial.PeriodType.DAILY,
                currentTime.year, currentTime.monthNumber, currentTime.dayOfMonth
            ),
            scheduledOrders = scheduledOrders,
            lineSchedules = lineSchedules,
            utilizationRates = calculateUtilizationRates(lineSchedules, productionLines, timeHorizon),
            bottlenecks = identifyBottlenecks(lineSchedules, productionLines),
            createdAt = LocalDateTime.now()
        )
    }

    fun optimizeProductionCapacity(
        currentCapacity: Int,
        demandForecast: List<DemandForecast>,
        constraints: CapacityConstraints
    ): CapacityOptimizationResult {
        val totalDemand = demandForecast.sumOf { it.quantity }
        val averageDemand = totalDemand.toDouble() / demandForecast.size

        // Calculate required capacity with safety margin
        val requiredCapacity = (averageDemand * (1 + constraints.safetyMargin)).toInt()
        val capacityGap = requiredCapacity - currentCapacity

        val recommendations = mutableListOf<CapacityRecommendation>()

        if (capacityGap > 0) {
            // Need to increase capacity
            val expansionCost = calculateCapacityExpansionCost(capacityGap, constraints)
            val expansionTime = calculateCapacityExpansionTime(capacityGap)

            recommendations.add(CapacityRecommendation(
                type = CapacityChangeType.EXPAND,
                description = "Expand production capacity by $capacityGap units",
                cost = expansionCost,
                timeToImplement = expansionTime,
                expectedBenefit = BigDecimal(capacityGap * constraints.profitPerUnit * 365),
                priority = if (capacityGap > currentCapacity * 0.5) Priority.CRITICAL else Priority.HIGH
            ))
        } else if (capacityGap < -currentCapacity * 0.2) {
            // Overcapacity - consider reduction
            val reductionAmount = min(-capacityGap, currentCapacity * 0.3).toInt()
            recommendations.add(CapacityRecommendation(
                type = CapacityChangeType.REDUCE,
                description = "Reduce production capacity by $reductionAmount units",
                cost = BigDecimal(reductionAmount * 5000), // Cost savings
                timeToImplement = 90, // days
                expectedBenefit = BigDecimal(reductionAmount * 10000), // Annual savings
                priority = Priority.MEDIUM
            ))
        }

        // Check for bottleneck optimization
        val bottleneckOptimizations = optimizeBottlenecks(demandForecast, constraints)
        recommendations.addAll(bottleneckOptimizations)

        return CapacityOptimizationResult(
            currentCapacity = currentCapacity,
            requiredCapacity = requiredCapacity,
            capacityGap = capacityGap,
            utilizationRate = min(currentCapacity.toDouble() / requiredCapacity, 1.0),
            recommendations = recommendations,
            timeHorizon = demandForecast.size
        )
    }

    fun calculateOverallEquipmentEffectiveness(
        productionLine: ProductionLine,
        timePeriod: Int = 30 // days
    ): OEECalculation {
        // OEE = Availability × Performance × Quality

        // Availability = Operating Time / Planned Production Time
        val plannedTime = timePeriod * 24 * 60 // minutes
        val downtime = calculateTotalDowntime(productionLine, timePeriod)
        val operatingTime = plannedTime - downtime
        val availability = operatingTime.toDouble() / plannedTime

        // Performance = (Total Units Produced × Ideal Cycle Time) / Operating Time
        val idealCycleTime = 60.0 / productionLine.capacity // minutes per unit
        val totalUnits = calculateTotalUnitsProduced(productionLine, timePeriod)
        val performance = if (operatingTime > 0) {
            (totalUnits * idealCycleTime) / operatingTime
        } else 0.0

        // Quality = Good Units / Total Units Produced
        val goodUnits = totalUnits * (1 - productionLine.defectRate)
        val quality = if (totalUnits > 0) goodUnits / totalUnits else 0.0

        val oee = availability * performance * quality

        return OEECalculation(
            availability = availability,
            performance = performance,
            quality = quality,
            oee = oee,
            lostTime = downtime,
            totalUnits = totalUnits,
            goodUnits = goodUnits.toInt(),
            periodDays = timePeriod
        )
    }

    fun identifyBottlenecks(
        lineSchedules: Map<String, List<ScheduledOrder>>,
        productionLines: List<ProductionLine>
    ): List<BottleneckAnalysis> {
        val bottlenecks = mutableListOf<BottleneckAnalysis>()

        productionLines.forEach { line ->
            val schedule = lineSchedules[line.id] ?: emptyList()
            val totalScheduledTime = schedule.sumOf { it.durationMinutes }
            val availableTime = 30 * 24 * 60 // 30 days in minutes
            val utilization = totalScheduledTime.toDouble() / availableTime

            if (utilization > 0.9) {
                bottlenecks.add(BottleneckAnalysis(
                    lineId = line.id,
                    lineName = line.name,
                    utilizationRate = utilization,
                    severity = BottleneckSeverity.CRITICAL,
                    recommendations = listOf(
                        "Add parallel production line",
                        "Increase maintenance frequency",
                        "Implement overtime shifts",
                        "Outsource overflow production"
                    )
                ))
            } else if (utilization > 0.8) {
                bottlenecks.add(BottleneckAnalysis(
                    lineId = line.id,
                    lineName = line.name,
                    utilizationRate = utilization,
                    severity = BottleneckSeverity.HIGH,
                    recommendations = listOf(
                        "Optimize production schedule",
                        "Reduce setup times",
                        "Cross-train operators"
                    )
                ))
            }
        }

        return bottlenecks.sortedByDescending { it.utilizationRate }
    }

    private fun findBestProductionLine(
        order: ProductionOrder,
        lines: List<ProductionLine>,
        currentTime: LocalDateTime
    ): ProductionLine? {
        return lines.filter { line ->
            line.status == ProductionStatus.OPERATIONAL &&
            canHandleOrder(line, order)
        }.minByOrNull { line ->
            // Score based on utilization, setup time, and due date
            val utilizationScore = line.currentUtilization
            val setupScore = calculateSetupTime(line, order).toDouble() / 60 // hours
            val dueDateScore = calculateDueDateUrgency(order, currentTime)

            utilizationScore * 0.5 + setupScore * 0.3 + dueDateScore * 0.2
        }
    }

    private fun canHandleOrder(line: ProductionLine, order: ProductionOrder): Boolean {
        // Check if line can produce this product type
        return when (line.type) {
            ProductionLineType.ASSEMBLY -> true // Can handle most products
            ProductionLineType.MACHINING -> order.productId.startsWith("MACHINED_")
            ProductionLineType.PACKAGING -> order.productId.startsWith("PACKAGED_")
            ProductionLineType.QUALITY_CONTROL -> false // QC lines don't produce
            ProductionLineType.AUTOMATED -> true // Automated can handle most
        }
    }

    private fun calculateSetupTime(line: ProductionLine, order: ProductionOrder): Int {
        // Simplified setup time calculation
        return when (line.type) {
            ProductionLineType.ASSEMBLY -> 30
            ProductionLineType.MACHINING -> 60
            ProductionLineType.PACKAGING -> 15
            ProductionLineType.QUALITY_CONTROL -> 0
            ProductionLineType.AUTOMATED -> 10
        }
    }

    private fun calculateDueDateUrgency(order: ProductionOrder, currentTime: LocalDateTime): Double {
        val daysUntilDue = java.time.Duration.between(
            java.time.Instant.now(),
            java.time.Instant.ofEpochMilli(order.dueDate.toInstant(java.time.ZoneOffset.UTC).toEpochMilli())
        ).toDays()

        return when {
            daysUntilDue < 1 -> 1.0 // Overdue
            daysUntilDue < 3 -> 0.8 // Critical
            daysUntilDue < 7 -> 0.6 // High
            daysUntilDue < 14 -> 0.4 // Medium
            else -> 0.2 // Low
        }
    }

    private fun scheduleOrderOnLine(
        order: ProductionOrder,
        line: ProductionLine,
        startTime: LocalDateTime
    ): ScheduledOrder {
        val setupTime = calculateSetupTime(line, order)
        val productionTime = ceil(order.quantity.toDouble() / line.capacity * 60).toInt() // minutes
        val totalTime = setupTime + productionTime

        return ScheduledOrder(
            orderId = order.id,
            lineId = line.id,
            startTime = startTime,
            endTime = startTime.plus(totalTime * 60 * 1000L), // milliseconds
            durationMinutes = totalTime,
            setupTimeMinutes = setupTime,
            productionTimeMinutes = productionTime,
            quantity = order.quantity,
            priority = order.priority
        )
    }

    private fun calculateUtilizationRates(
        lineSchedules: Map<String, List<ScheduledOrder>>,
        productionLines: List<ProductionLine>,
        timeHorizon: Int
    ): Map<String, Double> {
        val availableTime = timeHorizon * 24 * 60 // minutes

        return productionLines.associate { line ->
            val schedule = lineSchedules[line.id] ?: emptyList()
            val usedTime = schedule.sumOf { it.durationMinutes }
            val utilization = usedTime.toDouble() / availableTime
            line.id to min(utilization, 1.0)
        }
    }

    private fun calculateCapacityExpansionCost(capacityIncrease: Int, constraints: CapacityConstraints): BigDecimal {
        // Simplified cost calculation
        val equipmentCost = BigDecimal(capacityIncrease * 50000) // $50k per unit capacity
        val facilityCost = BigDecimal(capacityIncrease * 10000) // $10k facility expansion
        val laborCost = BigDecimal(capacityIncrease * 30000) // $30k annual labor

        return equipmentCost + facilityCost + laborCost
    }

    private fun calculateCapacityExpansionTime(capacityIncrease: Int): Int {
        // Time in days
        return max(capacityIncrease / 10 * 30, 90) // At least 90 days
    }

    private fun optimizeBottlenecks(
        demandForecast: List<DemandForecast>,
        constraints: CapacityConstraints
    ): List<CapacityRecommendation> {
        // Simplified bottleneck optimization
        return listOf(
            CapacityRecommendation(
                type = CapacityChangeType.OPTIMIZE,
                description = "Implement lean manufacturing practices to reduce bottlenecks",
                cost = BigDecimal(25000),
                timeToImplement = 60,
                expectedBenefit = BigDecimal(50000),
                priority = Priority.MEDIUM
            )
        )
    }

    private fun calculateTotalDowntime(line: ProductionLine, period: Int): Int {
        // Simplified downtime calculation based on equipment reliability
        val averageReliability = line.equipment.map { it.reliability }.average()
        val totalTime = period * 24 * 60 // minutes
        return ((1 - averageReliability) * totalTime).toInt()
    }

    private fun calculateTotalUnitsProduced(line: ProductionLine, period: Int): Int {
        val operatingTime = period * 24 // hours
        val effectiveCapacity = line.capacity * line.efficiency * line.currentUtilization
        return (operatingTime * effectiveCapacity).toInt()
    }
}

// Supporting data classes
data class ProductionSchedule(
    val id: String,
    val period: com.businessempire.mbatycoon.core.domain.models.financial.Period,
    val scheduledOrders: List<ScheduledOrder>,
    val lineSchedules: Map<String, List<ScheduledOrder>>,
    val utilizationRates: Map<String, Double>,
    val bottlenecks: List<BottleneckAnalysis>,
    val createdAt: LocalDateTime
)

data class ScheduledOrder(
    val orderId: String,
    val lineId: String,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val durationMinutes: Int,
    val setupTimeMinutes: Int,
    val productionTimeMinutes: Int,
    val quantity: Int,
    val priority: OrderPriority
)

data class CapacityOptimizationResult(
    val currentCapacity: Int,
    val requiredCapacity: Int,
    val capacityGap: Int,
    val utilizationRate: Double,
    val recommendations: List<CapacityRecommendation>,
    val timeHorizon: Int
)

data class CapacityRecommendation(
    val type: CapacityChangeType,
    val description: String,
    val cost: BigDecimal,
    val timeToImplement: Int, // days
    val expectedBenefit: BigDecimal,
    val priority: Priority
)

enum class CapacityChangeType {
    EXPAND, REDUCE, OPTIMIZE, AUTOMATE
}

enum class Priority {
    LOW, MEDIUM, HIGH, CRITICAL
}

data class DemandForecast(
    val period: LocalDateTime,
    val quantity: Int,
    val confidence: Double
)

data class CapacityConstraints(
    val maxCapacity: Int,
    val safetyMargin: Double,
    val profitPerUnit: Int,
    val laborCostPerUnit: BigDecimal,
    val equipmentCostPerUnit: BigDecimal
)

data class OEECalculation(
    val availability: Double,
    val performance: Double,
    val quality: Double,
    val oee: Double,
    val lostTime: Int, // minutes
    val totalUnits: Int,
    val goodUnits: Int,
    val periodDays: Int
)

data class BottleneckAnalysis(
    val lineId: String,
    val lineName: String,
    val utilizationRate: Double,
    val severity: BottleneckSeverity,
    val recommendations: List<String>
)

enum class BottleneckSeverity {
    LOW, MEDIUM, HIGH, CRITICAL
}