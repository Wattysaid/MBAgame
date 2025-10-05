package com.businessempire.mbatycoon.game.engine.operations

import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.google.common.truth.Truth.assertThat
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import org.junit.Before
import org.junit.Test

class ProductionPlanningSystemTest {

    private lateinit var system: ProductionPlanningSystem

    @Before
    fun setup() {
        system = ProductionPlanningSystem()
    }

    @Test
    fun `create production schedule with valid orders returns schedule with optimized assignments`() {
        // Given
        val orders = listOf(
            ProductionOrder(
                id = "order_1",
                productId = "prod_1",
                quantity = 1000,
                priority = OrderPriority.HIGH,
                dueDate = LocalDateTime(2024, 10, 15, 17, 0),
                status = OrderStatus.PENDING,
                actualQuantity = 0,
                defectQuantity = 0,
                laborHours = 0.0,
                materialCost = BigDecimal(15000),
                overheadCost = BigDecimal(3000),
                qualityChecks = emptyList()
            )
        )

        val productionLines = listOf(
            ProductionLine(
                id = "line_1",
                name = "Assembly Line A",
                type = ProductionLineType.ASSEMBLY,
                capacity = 100,
                currentUtilization = 0.8,
                efficiency = 0.9,
                status = ProductionStatus.OPERATIONAL,
                equipment = emptyList(),
                workforce = emptyList(),
                lastMaintenance = LocalDateTime(2024, 9, 15, 8, 0),
                nextMaintenance = LocalDateTime(2024, 12, 15, 8, 0),
                defectRate = 0.02,
                costPerUnit = BigDecimal(15),
                setupTime = 30,
                changeoverTime = 20
            )
        )

        // When
        val schedule = system.createProductionSchedule(orders, productionLines, 30)

        // Then
        assertThat(schedule).isNotNull()
        assertThat(schedule.scheduledOrders).isNotEmpty()
        assertThat(schedule.scheduledOrders.first().lineId).isEqualTo("line_1")
        assertThat(schedule.overallEfficiency).isGreaterThan(0.0)
        assertThat(schedule.bottlenecks).isEmpty() // Should have no bottlenecks with this load
    }

    @Test
    fun `optimize production capacity with demand forecast returns valid optimization result`() {
        // Given
        val currentCapacity = 1000
        val demandForecast = listOf(
            DemandForecast(
                date = LocalDateTime(2024, 11, 1, 0, 0),
                quantity = 1200.0,
                variability = 0.1
            ),
            DemandForecast(
                date = LocalDateTime(2024, 12, 1, 0, 0),
                quantity = 1350.0,
                variability = 0.12
            )
        )

        val constraints = CapacityConstraints(
            maxCapacity = 2000,
            safetyMargin = 0.2,
            profitPerUnit = BigDecimal(50),
            laborCostPerUnit = BigDecimal(10),
            equipmentCostPerUnit = BigDecimal(100)
        )

        // When
        val result = system.optimizeProductionCapacity(currentCapacity, demandForecast, constraints)

        // Then
        assertThat(result).isNotNull()
        assertThat(result.requiredCapacity).isGreaterThan(currentCapacity)
        assertThat(result.capacityGap).isGreaterThan(0)
        assertThat(result.recommendations).isNotEmpty()
        assertThat(result.utilizationRate).isGreaterThan(0.0)
    }

    @Test
    fun `calculate OEE with operational line returns valid calculation`() {
        // Given
        val line = ProductionLine(
            id = "line_1",
            name = "Test Line",
            type = ProductionLineType.ASSEMBLY,
            capacity = 100,
            currentUtilization = 0.85,
            efficiency = 0.92,
            status = ProductionStatus.OPERATIONAL,
            equipment = listOf(
                Equipment(
                    id = "equip_1",
                    name = "Test Equipment",
                    type = EquipmentType.CNC_MACHINE,
                    purchaseDate = LocalDateTime(2020, 1, 1, 0, 0),
                    purchaseCost = BigDecimal(150000),
                    usefulLife = 10,
                    maintenanceSchedule = MaintenanceSchedule(30, 4, BigDecimal(500), MaintenanceType.PREVENTIVE),
                    currentCondition = 0.9,
                    reliability = 0.95,
                    efficiency = 0.88,
                    lastMaintenance = LocalDateTime(2024, 9, 1, 8, 0),
                    nextMaintenance = LocalDateTime(2024, 10, 1, 8, 0),
                    failureHistory = emptyList()
                )
            ),
            workforce = emptyList(),
            lastMaintenance = LocalDateTime(2024, 9, 15, 8, 0),
            nextMaintenance = LocalDateTime(2024, 12, 15, 8, 0),
            defectRate = 0.025,
            costPerUnit = BigDecimal(15),
            setupTime = 30,
            changeoverTime = 20
        )

        // When
        val oee = system.calculateOverallEquipmentEffectiveness(line, 30)

        // Then
        assertThat(oee).isNotNull()
        assertThat(oee.oee).isGreaterThan(0.0)
        assertThat(oee.oee).isLessThanOrEqualTo(1.0)
        assertThat(oee.availability).isGreaterThan(0.0)
        assertThat(oee.performance).isGreaterThan(0.0)
        assertThat(oee.quality).isGreaterThan(0.0)
        assertThat(oee.lostTime).isGreaterThanOrEqualTo(0)
    }

    @Test
    fun `identify bottlenecks with overloaded lines returns bottleneck list`() {
        // Given
        val productionLines = listOf(
            ProductionLine(
                id = "line_1",
                name = "Overloaded Line",
                type = ProductionLineType.ASSEMBLY,
                capacity = 50,
                currentUtilization = 0.95, // Overloaded
                efficiency = 0.8,
                status = ProductionStatus.OPERATIONAL,
                equipment = emptyList(),
                workforce = emptyList(),
                lastMaintenance = LocalDateTime(2024, 9, 15, 8, 0),
                nextMaintenance = LocalDateTime(2024, 12, 15, 8, 0),
                defectRate = 0.03,
                costPerUnit = BigDecimal(15),
                setupTime = 30,
                changeoverTime = 20
            ),
            ProductionLine(
                id = "line_2",
                name = "Normal Line",
                type = ProductionLineType.MACHINING,
                capacity = 75,
                currentUtilization = 0.7, // Normal
                efficiency = 0.85,
                status = ProductionStatus.OPERATIONAL,
                equipment = emptyList(),
                workforce = emptyList(),
                lastMaintenance = LocalDateTime(2024, 9, 15, 8, 0),
                nextMaintenance = LocalDateTime(2024, 12, 15, 8, 0),
                defectRate = 0.02,
                costPerUnit = BigDecimal(20),
                setupTime = 45,
                changeoverTime = 30
            )
        )

        // When
        val bottlenecks = system.identifyBottlenecks(productionLines)

        // Then
        assertThat(bottlenecks).isNotEmpty()
        assertThat(bottlenecks.first().lineName).isEqualTo("Overloaded Line")
        assertThat(bottlenecks.first().utilizationRate).isEqualTo(0.95)
    }

    @Test
    fun `calculate production metrics with sample lines returns valid metrics`() {
        // Given
        val lines = listOf(
            ProductionLine(
                id = "line_1",
                name = "Line 1",
                type = ProductionLineType.ASSEMBLY,
                capacity = 100,
                currentUtilization = 0.8,
                efficiency = 0.9,
                status = ProductionStatus.OPERATIONAL,
                equipment = emptyList(),
                workforce = emptyList(),
                lastMaintenance = LocalDateTime(2024, 9, 15, 8, 0),
                nextMaintenance = LocalDateTime(2024, 12, 15, 8, 0),
                defectRate = 0.02,
                costPerUnit = BigDecimal(15),
                setupTime = 30,
                changeoverTime = 20
            ),
            ProductionLine(
                id = "line_2",
                name = "Line 2",
                type = ProductionLineType.MACHINING,
                capacity = 75,
                currentUtilization = 0.7,
                efficiency = 0.85,
                status = ProductionStatus.OPERATIONAL,
                equipment = emptyList(),
                workforce = emptyList(),
                lastMaintenance = LocalDateTime(2024, 9, 15, 8, 0),
                nextMaintenance = LocalDateTime(2024, 12, 15, 8, 0),
                defectRate = 0.03,
                costPerUnit = BigDecimal(20),
                setupTime = 45,
                changeoverTime = 30
            )
        )

        // When
        val metrics = system.calculateProductionMetrics(lines)

        // Then
        assertThat(metrics).isNotNull()
        assertThat(metrics.totalUnitsProduced).isGreaterThan(0)
        assertThat(metrics.capacityUtilization).isGreaterThan(0.0)
        assertThat(metrics.overallEquipmentEffectiveness).isGreaterThan(0.0)
        assertThat(metrics.productionEfficiency).isGreaterThan(0.0)
        assertThat(metrics.defectRate).isGreaterThan(0.0)
        assertThat(metrics.onTimeDelivery).isGreaterThan(0.0)
    }

    @Test
    fun `optimize resource allocation with constraints returns valid allocation`() {
        // Given
        val resources = listOf(
            Workforce(
                id = "worker_1",
                name = "John Doe",
                role = ProductionRole.OPERATOR,
                skillLevel = 0.85,
                experience = 5,
                hourlyRate = BigDecimal(25),
                productivity = 0.9,
                attendanceRate = 0.95,
                trainingLevel = 0.8,
                certifications = listOf("Safety Training")
            )
        )

        val tasks = listOf(
            ProductionOrder(
                id = "task_1",
                productId = "prod_1",
                quantity = 500,
                priority = OrderPriority.HIGH,
                dueDate = LocalDateTime(2024, 10, 10, 17, 0),
                status = OrderStatus.PENDING,
                actualQuantity = 0,
                defectQuantity = 0,
                laborHours = 40.0,
                materialCost = BigDecimal(7500),
                overheadCost = BigDecimal(1500),
                qualityChecks = emptyList()
            )
        )

        // When
        val allocation = system.optimizeResourceAllocation(resources, tasks)

        // Then
        assertThat(allocation).isNotNull()
        assertThat(allocation.allocations).isNotEmpty()
        assertThat(allocation.overallUtilization).isGreaterThan(0.0)
        assertThat(allocation.bottleneckResources).isEmpty() // Should have no bottlenecks with this allocation
    }
}