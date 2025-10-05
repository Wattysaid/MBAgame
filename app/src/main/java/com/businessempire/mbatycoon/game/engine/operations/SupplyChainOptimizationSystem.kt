package com.businessempire.mbatycoon.game.engine.operations

import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow
import kotlin.random.Random

@Singleton
class SupplyChainOptimizationSystem @Inject constructor() {

    fun optimizeSupplierSelection(
        requirements: SupplierRequirements,
        availableSuppliers: List<Supplier>
    ): SupplierSelectionResult {
        val scoredSuppliers = availableSuppliers.map { supplier ->
            val score = calculateSupplierScore(supplier, requirements)
            ScoredSupplier(supplier, score)
        }.sortedByDescending { it.score }

        val selectedSupplier = scoredSuppliers.firstOrNull()?.supplier
        val alternativeSuppliers = scoredSuppliers.drop(1).take(2).map { it.supplier }

        return SupplierSelectionResult(
            selectedSupplier = selectedSupplier,
            alternativeSuppliers = alternativeSuppliers,
            selectionCriteria = requirements.criteria,
            totalSuppliersEvaluated = availableSuppliers.size,
            selectionScore = scoredSuppliers.firstOrNull()?.score ?: 0.0,
            recommendations = generateSupplierRecommendations(scoredSuppliers)
        )
    }

    fun optimizeSupplyChainNetwork(
        facilities: List<Facility>,
        suppliers: List<Supplier>,
        demandPoints: List<DemandPoint>
    ): SupplyChainNetworkOptimization {
        // Simplified network optimization
        val optimalRoutes = calculateOptimalRoutes(facilities, suppliers, demandPoints)
        val inventoryPlacement = optimizeInventoryPlacement(facilities, demandPoints)
        val transportationOptimization = optimizeTransportation(optimalRoutes)

        val totalCost = calculateTotalSupplyChainCost(optimalRoutes, inventoryPlacement, transportationOptimization)
        val serviceLevel = calculateServiceLevel(optimalRoutes, demandPoints)
        val resilienceScore = calculateResilienceScore(facilities, suppliers)

        return SupplyChainNetworkOptimization(
            optimalRoutes = optimalRoutes,
            inventoryPlacement = inventoryPlacement,
            transportationPlan = transportationOptimization,
            totalCost = totalCost,
            serviceLevel = serviceLevel,
            resilienceScore = resilienceScore,
            recommendations = generateNetworkRecommendations(facilities, suppliers, demandPoints)
        )
    }

    fun calculateLeadTimeOptimization(
        currentLeadTime: Int,
        supplierReliability: Double,
        transportationTime: Int,
        processingTime: Int
    ): LeadTimeOptimizationResult {
        // Identify lead time components
        val components = mapOf(
            "Supplier Processing" to processingTime,
            "Transportation" to transportationTime,
            "Customs & Documentation" to 2,
            "Quality Inspection" to 1,
            "Receiving & Putaway" to 1
        )

        val totalLeadTime = components.values.sum()
        val criticalPath = components.maxByOrNull { it.value }?.key ?: "Unknown"

        // Optimization opportunities
        val opportunities = mutableListOf<LeadTimeOpportunity>()

        if (supplierReliability < 0.95) {
            opportunities.add(LeadTimeOpportunity(
                component = "Supplier Reliability",
                currentTime = processingTime,
                potentialReduction = (processingTime * (1 - supplierReliability)).toInt(),
                cost = BigDecimal(10000),
                feasibility = supplierReliability + 0.1
            ))
        }

        if (transportationTime > 5) {
            opportunities.add(LeadTimeOpportunity(
                component = "Transportation",
                currentTime = transportationTime,
                potentialReduction = 2,
                cost = BigDecimal(5000),
                feasibility = 0.8
            ))
        }

        opportunities.add(LeadTimeOpportunity(
            component = "Process Automation",
            currentTime = 2,
            potentialReduction = 1,
            cost = BigDecimal(15000),
            feasibility = 0.9
        ))

        val optimizedLeadTime = totalLeadTime - opportunities.sumOf { it.potentialReduction }
        val improvement = (totalLeadTime - optimizedLeadTime).toDouble() / totalLeadTime

        return LeadTimeOptimizationResult(
            currentLeadTime = totalLeadTime,
            optimizedLeadTime = optimizedLeadTime,
            improvement = improvement,
            criticalPath = criticalPath,
            components = components,
            opportunities = opportunities,
            implementationCost = opportunities.sumOf { it.cost },
            paybackPeriod = 8 // months
        )
    }

    fun simulateSupplierDisruption(
        supplier: Supplier,
        disruptionType: DisruptionType,
        duration: Int // days
    ): DisruptionSimulationResult {
        val baselinePerformance = supplier.performanceHistory.lastOrNull() ?: SupplierPerformance(
            period = com.businessempire.mbatycoon.core.domain.models.financial.Period(
                com.businessempire.mbatycoon.core.domain.models.financial.PeriodType.MONTHLY,
                2024, 1
            ),
            onTimeDelivery = supplier.reliability,
            qualityScore = supplier.qualityRating,
            responsiveness = 0.8,
            costVariance = 0.05,
            overallScore = 0.85
        )

        // Calculate disruption impact
        val impact = when (disruptionType) {
            DisruptionType.NATURAL_DISASTER -> DisruptionImpact(
                deliveryDelay = duration * 2,
                qualityDegradation = 0.1,
                costIncrease = 0.15,
                recoveryTime = duration + 30
            )
            DisruptionType.LABOR_STRIKE -> DisruptionImpact(
                deliveryDelay = duration,
                qualityDegradation = 0.05,
                costIncrease = 0.1,
                recoveryTime = duration + 14
            )
            DisruptionType.FINANCIAL_DISTRESS -> DisruptionImpact(
                deliveryDelay = duration / 2,
                qualityDegradation = 0.15,
                costIncrease = 0.25,
                recoveryTime = duration + 60
            )
            DisruptionType.LOGISTICS_BREAKDOWN -> DisruptionImpact(
                deliveryDelay = duration * 3,
                qualityDegradation = 0.02,
                costIncrease = 0.08,
                recoveryTime = duration + 7
            )
        }

        // Calculate financial impact
        val monthlySpend = supplier.contractValue / BigDecimal(12)
        val disruptionCost = monthlySpend * BigDecimal(impact.costIncrease) * BigDecimal(duration / 30.0)

        // Mitigation strategies
        val mitigationStrategies = generateMitigationStrategies(disruptionType, supplier)

        return DisruptionSimulationResult(
            supplierId = supplier.id,
            disruptionType = disruptionType,
            duration = duration,
            impact = impact,
            financialImpact = disruptionCost,
            mitigationStrategies = mitigationStrategies,
            riskLevel = calculateRiskLevel(supplier, disruptionType),
            recommendedActions = generateRecommendedActions(impact, supplier)
        )
    }

    fun optimizePurchaseOrders(
        demandForecast: List<DemandForecast>,
        suppliers: List<Supplier>,
        currentInventory: Map<String, Int>
    ): PurchaseOrderOptimization {
        val optimizedOrders = mutableListOf<OptimizedPurchaseOrder>()
        val totalCost = mutableMapOf<String, BigDecimal>()
        val serviceLevel = mutableMapOf<String, Double>()

        demandForecast.groupBy { it.period }.forEach { (period, demands) ->
            demands.forEach { demand ->
                val itemId = demand.itemId
                val currentStock = currentInventory[itemId] ?: 0
                val requiredQuantity = demand.quantity

                if (currentStock < requiredQuantity) {
                    val shortage = requiredQuantity - currentStock
                    val bestSupplier = findBestSupplierForItem(itemId, suppliers)

                    if (bestSupplier != null) {
                        val orderQuantity = calculateOptimalOrderQuantity(shortage, bestSupplier)
                        val cost = BigDecimal(orderQuantity) * BigDecimal(100) // Simplified unit cost

                        optimizedOrders.add(OptimizedPurchaseOrder(
                            itemId = itemId,
                            supplierId = bestSupplier.id,
                            quantity = orderQuantity,
                            estimatedCost = cost,
                            deliveryDate = period,
                            priority = if (shortage > currentStock) Priority.CRITICAL else Priority.HIGH
                        ))

                        totalCost[itemId] = (totalCost[itemId] ?: BigDecimal.ZERO) + cost
                        serviceLevel[itemId] = bestSupplier.reliability
                    }
                }
            }
        }

        val averageServiceLevel = serviceLevel.values.average()
        val totalOptimizationCost = totalCost.values.sum()

        return PurchaseOrderOptimization(
            optimizedOrders = optimizedOrders,
            totalCost = totalOptimizationCost,
            averageServiceLevel = averageServiceLevel,
            costSavings = calculateCostSavings(optimizedOrders),
            recommendations = generatePurchaseRecommendations(optimizedOrders, suppliers)
        )
    }

    private fun calculateSupplierScore(supplier: Supplier, requirements: SupplierRequirements): Double {
        var score = 0.0
        val weights = requirements.criteria

        // Quality score (25% weight)
        score += supplier.qualityRating * (weights["quality"] ?: 0.25)

        // Reliability score (25% weight)
        score += supplier.reliability * (weights["reliability"] ?: 0.25)

        // Cost competitiveness (20% weight)
        score += supplier.priceCompetitiveness * (weights["cost"] ?: 0.20)

        // Lead time (15% weight)
        val leadTimeScore = if (supplier.leadTime <= requirements.maxLeadTime) 1.0 else 0.5
        score += leadTimeScore * (weights["leadTime"] ?: 0.15)

        // Certifications and compliance (10% weight)
        val certificationScore = supplier.certifications.size.toDouble() / 5.0 // Max 5 certifications
        score += certificationScore * (weights["certifications"] ?: 0.10)

        // Location proximity (5% weight)
        score += 0.8 * (weights["location"] ?: 0.05) // Simplified

        return score
    }

    private fun generateSupplierRecommendations(scoredSuppliers: List<ScoredSupplier>): List<String> {
        val recommendations = mutableListOf<String>()

        if (scoredSuppliers.size > 1) {
            val scoreDiff = scoredSuppliers[0].score - scoredSuppliers[1].score
            if (scoreDiff < 0.1) {
                recommendations.add("Consider dual sourcing to reduce risk")
            }
        }

        val lowScoringSuppliers = scoredSuppliers.filter { it.score < 0.6 }
        if (lowScoringSuppliers.isNotEmpty()) {
            recommendations.add("Develop improvement plans for ${lowScoringSuppliers.size} underperforming suppliers")
        }

        recommendations.add("Negotiate long-term contracts with top performers")
        recommendations.add("Implement supplier performance scorecards")

        return recommendations
    }

    private fun calculateOptimalRoutes(
        facilities: List<Facility>,
        suppliers: List<Supplier>,
        demandPoints: List<DemandPoint>
    ): List<SupplyChainRoute> {
        // Simplified route optimization
        return demandPoints.map { demand ->
            val nearestFacility = facilities.minByOrNull { facility ->
                calculateDistance(facility.location, demand.location)
            }

            val bestSupplier = suppliers.minByOrNull { supplier ->
                calculateDistance(supplier.contactInfo.address, demand.location)
            }

            SupplyChainRoute(
                fromLocation = bestSupplier?.contactInfo?.address ?: "Unknown",
                toLocation = demand.location,
                viaFacility = nearestFacility?.location,
                distance = calculateDistance(bestSupplier?.contactInfo?.address ?: "Unknown", demand.location),
                cost = BigDecimal(100), // Simplified
                time = 3, // days
                mode = ShippingMethod.GROUND
            )
        }
    }

    private fun optimizeInventoryPlacement(
        facilities: List<Facility>,
        demandPoints: List<DemandPoint>
    ): List<InventoryPlacement> {
        return facilities.map { facility ->
            val servedDemand = demandPoints.filter { demand ->
                calculateDistance(facility.location, demand.location) < 500 // Within 500km
            }.sumOf { it.quantity }

            InventoryPlacement(
                facilityId = facility.id,
                location = facility.location,
                optimalInventory = servedDemand / 30, // 30 days coverage
                safetyStock = (servedDemand / 30) * 0.2, // 20% safety stock
                turnoverTarget = 12.0
            )
        }
    }

    private fun optimizeTransportation(routes: List<SupplyChainRoute>): TransportationPlan {
        val totalDistance = routes.sumOf { it.distance }
        val totalCost = routes.sumOf { it.cost }
        val averageTime = routes.map { it.time }.average()

        return TransportationPlan(
            totalRoutes = routes.size,
            totalDistance = totalDistance,
            totalCost = totalCost,
            averageTransitTime = averageTime,
            consolidationOpportunities = routes.size / 3, // Simplified
            modeOptimization = mapOf(
                ShippingMethod.GROUND to routes.count { it.mode == ShippingMethod.GROUND },
                ShippingMethod.AIR to routes.count { it.mode == ShippingMethod.AIR }
            )
        )
    }

    private fun calculateTotalSupplyChainCost(
        routes: List<SupplyChainRoute>,
        inventory: List<InventoryPlacement>,
        transportation: TransportationPlan
    ): BigDecimal {
        val transportationCost = transportation.totalCost
        val inventoryCost = inventory.sumOf { placement ->
            BigDecimal(placement.optimalInventory) * BigDecimal(10) // Simplified carrying cost
        }

        return transportationCost + inventoryCost
    }

    private fun calculateServiceLevel(
        routes: List<SupplyChainRoute>,
        demandPoints: List<DemandPoint>
    ): Double {
        // Simplified service level calculation
        val onTimeRoutes = routes.count { it.time <= 5 } // 5 days or less
        return onTimeRoutes.toDouble() / routes.size
    }

    private fun calculateResilienceScore(facilities: List<Facility>, suppliers: List<Supplier>): Double {
        val facilityDiversity = minOf(facilities.size / 3.0, 1.0) // Max score with 3+ facilities
        val supplierDiversity = minOf(suppliers.size / 5.0, 1.0) // Max score with 5+ suppliers
        val averageReliability = suppliers.map { it.reliability }.average()

        return (facilityDiversity + supplierDiversity + averageReliability) / 3.0
    }

    private fun generateNetworkRecommendations(
        facilities: List<Facility>,
        suppliers: List<Supplier>,
        demandPoints: List<DemandPoint>
    ): List<String> {
        val recommendations = mutableListOf<String>()

        if (facilities.size < 3) {
            recommendations.add("Consider adding regional distribution centers")
        }

        if (suppliers.size < 5) {
            recommendations.add("Diversify supplier base to reduce risk")
        }

        val averageDistance = demandPoints.map { demand ->
            facilities.minOf { facility -> calculateDistance(facility.location, demand.location) }
        }.average()

        if (averageDistance > 300) {
            recommendations.add("Optimize facility locations to reduce transportation costs")
        }

        return recommendations
    }

    private fun generateMitigationStrategies(
        disruptionType: DisruptionType,
        supplier: Supplier
    ): List<MitigationStrategy> {
        return when (disruptionType) {
            DisruptionType.NATURAL_DISASTER -> listOf(
                MitigationStrategy("Geographic Diversification", "Source from multiple regions", 0.8),
                MitigationStrategy("Inventory Buffers", "Increase safety stock", 0.9),
                MitigationStrategy("Alternative Transportation", "Air freight backup", 0.7)
            )
            DisruptionType.LABOR_STRIKE -> listOf(
                MitigationStrategy("Relationship Building", "Strong supplier partnerships", 0.9),
                MitigationStrategy("Contract Clauses", "Force majeure protections", 0.8),
                MitigationStrategy("Local Sourcing", "Regional supplier backup", 0.6)
            )
            DisruptionType.FINANCIAL_DISTRESS -> listOf(
                MitigationStrategy("Credit Monitoring", "Regular financial checks", 0.9),
                MitigationStrategy("Payment Terms", "Shorter payment cycles", 0.8),
                MitigationStrategy("Supplier Development", "Help improve financial health", 0.7)
            )
            DisruptionType.LOGISTICS_BREAKDOWN -> listOf(
                MitigationStrategy("Multi-modal Transport", "Multiple shipping methods", 0.8),
                MitigationStrategy("Route Optimization", "GPS and route planning", 0.9),
                MitigationStrategy("Carrier Diversification", "Multiple logistics partners", 0.8)
            )
        }
    }

    private fun calculateRiskLevel(supplier: Supplier, disruptionType: DisruptionType): RiskLevel {
        val baseRisk = when (disruptionType) {
            DisruptionType.NATURAL_DISASTER -> 0.7
            DisruptionType.LABOR_STRIKE -> 0.6
            DisruptionType.FINANCIAL_DISTRESS -> 0.8
            DisruptionType.LOGISTICS_BREAKDOWN -> 0.5
        }

        val supplierRisk = (1 - supplier.reliability) + (1 - supplier.qualityRating)
        val totalRisk = (baseRisk + supplierRisk) / 2

        return when {
            totalRisk > 0.8 -> RiskLevel.CRITICAL
            totalRisk > 0.6 -> RiskLevel.HIGH
            totalRisk > 0.4 -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }
    }

    private fun generateRecommendedActions(
        impact: DisruptionImpact,
        supplier: Supplier
    ): List<String> {
        val actions = mutableListOf<String>()

        if (impact.deliveryDelay > 7) {
            actions.add("Activate backup suppliers immediately")
        }

        if (impact.costIncrease > 0.2) {
            actions.add("Negotiate emergency pricing with alternative suppliers")
        }

        if (supplier.reliability < 0.9) {
            actions.add("Implement supplier performance improvement program")
        }

        actions.add("Increase safety stock levels for critical items")
        actions.add("Communicate with customers about potential delays")

        return actions
    }

    private fun findBestSupplierForItem(itemId: String, suppliers: List<Supplier>): Supplier? {
        // Simplified - return supplier with best overall score
        return suppliers.maxByOrNull { supplier ->
            supplier.reliability * 0.4 + supplier.qualityRating * 0.3 + supplier.priceCompetitiveness * 0.3
        }
    }

    private fun calculateOptimalOrderQuantity(shortage: Int, supplier: Supplier): Int {
        // Simplified EOQ-style calculation
        val annualDemand = shortage * 12 // Assume monthly shortage
        val orderingCost = BigDecimal(100) // Fixed ordering cost
        val carryingCost = BigDecimal(2) // Carrying cost per unit

        val eoq = kotlin.math.sqrt((2 * annualDemand * orderingCost.toDouble()) / carryingCost.toDouble())
        return maxOf(shortage, eoq.toInt())
    }

    private fun calculateCostSavings(orders: List<OptimizedPurchaseOrder>): BigDecimal {
        // Simplified savings calculation
        return orders.sumOf { it.estimatedCost } * BigDecimal(0.05) // 5% savings
    }

    private fun generatePurchaseRecommendations(
        orders: List<OptimizedPurchaseOrder>,
        suppliers: List<Supplier>
    ): List<String> {
        val recommendations = mutableListOf<String>()

        val supplierUsage = orders.groupBy { it.supplierId }.mapValues { it.value.size }
        if (supplierUsage.size < 3) {
            recommendations.add("Diversify supplier base to reduce risk")
        }

        val highPriorityOrders = orders.count { it.priority == Priority.CRITICAL }
        if (highPriorityOrders > orders.size * 0.3) {
            recommendations.add("Review inventory management policies")
        }

        recommendations.add("Implement automated reorder system")
        recommendations.add("Negotiate volume discounts with key suppliers")

        return recommendations
    }

    private fun calculateDistance(location1: String, location2: String): Double {
        // Simplified distance calculation - in reality would use actual coordinates
        return if (location1 == location2) 0.0 else 100.0 + Random.nextDouble() * 400.0
    }
}

// Supporting data classes
data class SupplierRequirements(
    val criteria: Map<String, Double>,
    val maxLeadTime: Int,
    val qualityThreshold: Double,
    val budget: BigDecimal
)

data class ScoredSupplier(
    val supplier: Supplier,
    val score: Double
)

data class SupplierSelectionResult(
    val selectedSupplier: Supplier?,
    val alternativeSuppliers: List<Supplier>,
    val selectionCriteria: Map<String, Double>,
    val totalSuppliersEvaluated: Int,
    val selectionScore: Double,
    val recommendations: List<String>
)

data class SupplyChainRoute(
    val fromLocation: String,
    val toLocation: String,
    val viaFacility: String?,
    val distance: Double,
    val cost: BigDecimal,
    val time: Int, // days
    val mode: ShippingMethod
)

data class InventoryPlacement(
    val facilityId: String,
    val location: String,
    val optimalInventory: Int,
    val safetyStock: Double,
    val turnoverTarget: Double
)

data class TransportationPlan(
    val totalRoutes: Int,
    val totalDistance: Double,
    val totalCost: BigDecimal,
    val averageTransitTime: Double,
    val consolidationOpportunities: Int,
    val modeOptimization: Map<ShippingMethod, Int>
)

data class SupplyChainNetworkOptimization(
    val optimalRoutes: List<SupplyChainRoute>,
    val inventoryPlacement: List<InventoryPlacement>,
    val transportationPlan: TransportationPlan,
    val totalCost: BigDecimal,
    val serviceLevel: Double,
    val resilienceScore: Double,
    val recommendations: List<String>
)

data class LeadTimeOptimizationResult(
    val currentLeadTime: Int,
    val optimizedLeadTime: Int,
    val improvement: Double,
    val criticalPath: String,
    val components: Map<String, Int>,
    val opportunities: List<LeadTimeOpportunity>,
    val implementationCost: BigDecimal,
    val paybackPeriod: Int
)

data class LeadTimeOpportunity(
    val component: String,
    val currentTime: Int,
    val potentialReduction: Int,
    val cost: BigDecimal,
    val feasibility: Double
)

enum class DisruptionType {
    NATURAL_DISASTER, LABOR_STRIKE, FINANCIAL_DISTRESS, LOGISTICS_BREAKDOWN
}

data class DisruptionImpact(
    val deliveryDelay: Int, // days
    val qualityDegradation: Double,
    val costIncrease: Double,
    val recoveryTime: Int // days
)

data class DisruptionSimulationResult(
    val supplierId: String,
    val disruptionType: DisruptionType,
    val duration: Int,
    val impact: DisruptionImpact,
    val financialImpact: BigDecimal,
    val mitigationStrategies: List<MitigationStrategy>,
    val riskLevel: RiskLevel,
    val recommendedActions: List<String>
)

data class MitigationStrategy(
    val name: String,
    val description: String,
    val effectiveness: Double
)

enum class RiskLevel {
    LOW, MEDIUM, HIGH, CRITICAL
}

data class DemandPoint(
    val location: String,
    val quantity: Int,
    val frequency: String
)

data class OptimizedPurchaseOrder(
    val itemId: String,
    val supplierId: String,
    val quantity: Int,
    val estimatedCost: BigDecimal,
    val deliveryDate: LocalDateTime,
    val priority: Priority
)

data class PurchaseOrderOptimization(
    val optimizedOrders: List<OptimizedPurchaseOrder>,
    val totalCost: BigDecimal,
    val averageServiceLevel: Double,
    val costSavings: BigDecimal,
    val recommendations: List<String>
)