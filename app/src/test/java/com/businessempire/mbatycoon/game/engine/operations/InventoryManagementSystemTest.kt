package com.businessempire.mbatycoon.game.engine.operations

import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.google.common.truth.Truth.assertThat
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import org.junit.Before
import org.junit.Test

class InventoryManagementSystemTest {

    private lateinit var system: InventoryManagementSystem

    @Before
    fun setup() {
        system = InventoryManagementSystem()
    }

    @Test
    fun `calculate EOQ with valid item returns correct economic order quantity`() {
        // Given
        val item = InventoryItem(
            id = "inv_1",
            name = "Steel Rods",
            type = InventoryType.RAW_MATERIAL,
            category = "Metals",
            unitCost = BigDecimal(50),
            unitPrice = BigDecimal(75),
            currentStock = 500,
            minimumStock = 100,
            maximumStock = 1000,
            reorderPoint = 200,
            leadTime = 7,
            demandRate = 50.0,
            demandVariability = 0.2,
            supplierReliability = 0.95,
            carryingCost = BigDecimal(2),
            orderingCost = BigDecimal(100),
            stockoutCost = BigDecimal(200),
            lastRestock = LocalDateTime(2024, 9, 20, 8, 0),
            location = WarehouseLocation("wh_1", "A", "01", "001", WarehouseZone.STORAGE)
        )

        // When
        val eoq = system.calculateEOQ(item)

        // Then
        assertThat(eoq).isNotNull()
        assertThat(eoq.economicOrderQuantity).isGreaterThan(0)
        assertThat(eoq.totalAnnualCost).isGreaterThan(BigDecimal.ZERO)
        assertThat(eoq.orderFrequency).isGreaterThan(0.0)
        assertThat(eoq.safetyStock).isGreaterThanOrEqualTo(0)
    }

    @Test
    fun `implement JIT with compatible item returns JIT implementation details`() {
        // Given
        val item = InventoryItem(
            id = "inv_1",
            name = "Steel Rods",
            type = InventoryType.RAW_MATERIAL,
            category = "Metals",
            unitCost = BigDecimal(50),
            unitPrice = BigDecimal(75),
            currentStock = 500,
            minimumStock = 100,
            maximumStock = 1000,
            reorderPoint = 200,
            leadTime = 7,
            demandRate = 50.0,
            demandVariability = 0.2,
            supplierReliability = 0.95,
            carryingCost = BigDecimal(2),
            orderingCost = BigDecimal(100),
            stockoutCost = BigDecimal(200),
            lastRestock = LocalDateTime(2024, 9, 20, 8, 0),
            location = WarehouseLocation("wh_1", "A", "01", "001", WarehouseZone.STORAGE)
        )

        // When
        val jit = system.implementJIT(item)

        // Then
        assertThat(jit).isNotNull()
        assertThat(jit.isFeasible).isTrue()
        assertThat(jit.recommendedKanbanSize).isGreaterThan(0)
        assertThat(jit.expectedSavings).isGreaterThan(BigDecimal.ZERO)
        assertThat(jit.implementationCost).isGreaterThan(BigDecimal.ZERO)
    }

    @Test
    fun `optimize inventory levels with multiple items returns optimization results`() {
        // Given
        val items = listOf(
            InventoryItem(
                id = "inv_1",
                name = "Steel Rods",
                type = InventoryType.RAW_MATERIAL,
                category = "Metals",
                unitCost = BigDecimal(50),
                unitPrice = BigDecimal(75),
                currentStock = 500,
                minimumStock = 100,
                maximumStock = 1000,
                reorderPoint = 200,
                leadTime = 7,
                demandRate = 50.0,
                demandVariability = 0.2,
                supplierReliability = 0.95,
                carryingCost = BigDecimal(2),
                orderingCost = BigDecimal(100),
                stockoutCost = BigDecimal(200),
                lastRestock = LocalDateTime(2024, 9, 20, 8, 0),
                location = WarehouseLocation("wh_1", "A", "01", "001", WarehouseZone.STORAGE)
            ),
            InventoryItem(
                id = "inv_2",
                name = "Finished Widget",
                type = InventoryType.FINISHED_GOOD,
                category = "Products",
                unitCost = BigDecimal(30),
                unitPrice = BigDecimal(80),
                currentStock = 200,
                minimumStock = 50,
                maximumStock = 500,
                reorderPoint = 100,
                leadTime = 1,
                demandRate = 25.0,
                demandVariability = 0.15,
                supplierReliability = 1.0,
                carryingCost = BigDecimal(3),
                orderingCost = BigDecimal(50),
                stockoutCost = BigDecimal(150),
                lastRestock = LocalDateTime(2024, 9, 25, 8, 0),
                location = WarehouseLocation("wh_1", "B", "02", "002", WarehouseZone.PICKING)
            )
        )

        // When
        val optimization = system.optimizeInventoryLevels(items)

        // Then
        assertThat(optimization).isNotNull()
        assertThat(optimization.totalInventoryValue).isGreaterThan(BigDecimal.ZERO)
        assertThat(optimization.inventoryTurnoverRatio).isGreaterThan(0.0)
        assertThat(optimization.totalSafetyStock).isGreaterThanOrEqualTo(0)
        assertThat(optimization.recommendations).isNotEmpty()
    }

    @Test
    fun `calculate safety stock with demand variability returns appropriate safety stock`() {
        // Given
        val item = InventoryItem(
            id = "inv_1",
            name = "Steel Rods",
            type = InventoryType.RAW_MATERIAL,
            category = "Metals",
            unitCost = BigDecimal(50),
            unitPrice = BigDecimal(75),
            currentStock = 500,
            minimumStock = 100,
            maximumStock = 1000,
            reorderPoint = 200,
            leadTime = 7,
            demandRate = 50.0,
            demandVariability = 0.3, // High variability
            supplierReliability = 0.9,
            carryingCost = BigDecimal(2),
            orderingCost = BigDecimal(100),
            stockoutCost = BigDecimal(200),
            lastRestock = LocalDateTime(2024, 9, 20, 8, 0),
            location = WarehouseLocation("wh_1", "A", "01", "001", WarehouseZone.STORAGE)
        )

        val serviceLevel = 0.95

        // When
        val safetyStock = system.calculateSafetyStock(item, serviceLevel)

        // Then
        assertThat(safetyStock).isNotNull()
        assertThat(safetyStock.safetyStockLevel).isGreaterThan(0)
        assertThat(safetyStock.serviceLevel).isEqualTo(serviceLevel)
        assertThat(safetyStock.expectedStockouts).isGreaterThanOrEqualTo(0.0)
    }

    @Test
    fun `calculate inventory metrics with sample data returns valid metrics`() {
        // Given
        val items = listOf(
            InventoryItem(
                id = "inv_1",
                name = "Steel Rods",
                type = InventoryType.RAW_MATERIAL,
                category = "Metals",
                unitCost = BigDecimal(50),
                unitPrice = BigDecimal(75),
                currentStock = 500,
                minimumStock = 100,
                maximumStock = 1000,
                reorderPoint = 200,
                leadTime = 7,
                demandRate = 50.0,
                demandVariability = 0.2,
                supplierReliability = 0.95,
                carryingCost = BigDecimal(2),
                orderingCost = BigDecimal(100),
                stockoutCost = BigDecimal(200),
                lastRestock = LocalDateTime(2024, 9, 20, 8, 0),
                location = WarehouseLocation("wh_1", "A", "01", "001", WarehouseZone.STORAGE)
            )
        )

        // When
        val metrics = system.calculateInventoryMetrics(items)

        // Then
        assertThat(metrics).isNotNull()
        assertThat(metrics.inventoryTurnoverRatio).isGreaterThan(0.0)
        assertThat(metrics.daysOfInventory).isGreaterThan(0.0)
        assertThat(metrics.carryingCost).isGreaterThanOrEqualTo(BigDecimal.ZERO)
        assertThat(metrics.orderingCost).isGreaterThanOrEqualTo(BigDecimal.ZERO)
    }

    @Test
    fun `forecast demand with historical data returns demand forecast`() {
        // Given
        val historicalDemand = listOf(
            DemandData(LocalDateTime(2024, 8, 1, 0, 0), 100.0),
            DemandData(LocalDateTime(2024, 8, 15, 0, 0), 120.0),
            DemandData(LocalDateTime(2024, 9, 1, 0, 0), 110.0),
            DemandData(LocalDateTime(2024, 9, 15, 0, 0), 130.0)
        )

        val item = InventoryItem(
            id = "inv_1",
            name = "Steel Rods",
            type = InventoryType.RAW_MATERIAL,
            category = "Metals",
            unitCost = BigDecimal(50),
            unitPrice = BigDecimal(75),
            currentStock = 500,
            minimumStock = 100,
            maximumStock = 1000,
            reorderPoint = 200,
            leadTime = 7,
            demandRate = 50.0,
            demandVariability = 0.2,
            supplierReliability = 0.95,
            carryingCost = BigDecimal(2),
            orderingCost = BigDecimal(100),
            stockoutCost = BigDecimal(200),
            lastRestock = LocalDateTime(2024, 9, 20, 8, 0),
            location = WarehouseLocation("wh_1", "A", "01", "001", WarehouseZone.STORAGE)
        )

        // When
        val forecast = system.forecastDemand(historicalDemand, item, 3)

        // Then
        assertThat(forecast).isNotNull()
        assertThat(forecast.forecasts).hasSize(3)
        assertThat(forecast.accuracy).isGreaterThan(0.0)
        assertThat(forecast.confidenceInterval).isGreaterThan(0.0)
    }

    @Test
    fun `calculate ABC analysis with items returns proper classification`() {
        // Given
        val items = listOf(
            InventoryItem(
                id = "inv_1",
                name = "High Value Item",
                type = InventoryType.RAW_MATERIAL,
                category = "Metals",
                unitCost = BigDecimal(100),
                unitPrice = BigDecimal(150),
                currentStock = 100,
                minimumStock = 20,
                maximumStock = 200,
                reorderPoint = 40,
                leadTime = 7,
                demandRate = 20.0, // Low demand
                demandVariability = 0.2,
                supplierReliability = 0.95,
                carryingCost = BigDecimal(5),
                orderingCost = BigDecimal(200),
                stockoutCost = BigDecimal(400),
                lastRestock = LocalDateTime(2024, 9, 20, 8, 0),
                location = WarehouseLocation("wh_1", "A", "01", "001", WarehouseZone.STORAGE)
            ),
            InventoryItem(
                id = "inv_2",
                name = "Medium Value Item",
                type = InventoryType.RAW_MATERIAL,
                category = "Plastics",
                unitCost = BigDecimal(20),
                unitPrice = BigDecimal(30),
                currentStock = 500,
                minimumStock = 100,
                maximumStock = 1000,
                reorderPoint = 200,
                leadTime = 5,
                demandRate = 100.0, // High demand
                demandVariability = 0.15,
                supplierReliability = 0.98,
                carryingCost = BigDecimal(1),
                orderingCost = BigDecimal(50),
                stockoutCost = BigDecimal(100),
                lastRestock = LocalDateTime(2024, 9, 25, 8, 0),
                location = WarehouseLocation("wh_1", "B", "02", "002", WarehouseZone.STORAGE)
            )
        )

        // When
        val abcAnalysis = system.calculateABCAnalysis(items)

        // Then
        assertThat(abcAnalysis).isNotNull()
        assertThat(abcAnalysis.classifications).hasSize(2)
        assertThat(abcAnalysis.totalValue).isGreaterThan(BigDecimal.ZERO)

        // Check that classifications are assigned
        val classifications = abcAnalysis.classifications.values
        assertThat(classifications).contains(ABCClass.A)
        assertThat(classifications).contains(ABCClass.B)
    }
}