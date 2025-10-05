package com.businessempire.mbatycoon.integration

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.businessempire.mbatycoon.game.engine.operations.*
import com.google.common.truth.Truth.assertThat
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class OperationsWorkflowTest {

    @Inject
    lateinit var productionPlanningSystem: ProductionPlanningSystem

    @Inject
    lateinit var inventoryManagementSystem: InventoryManagementSystem

    @Inject
    lateinit var supplyChainOptimizationSystem: SupplyChainOptimizationSystem

    @Inject
    lateinit var qualityControlSystem: QualityControlSystem

    @Test
    fun complete_production_workflow_from_order_to_delivery() = runTest {
        // Step 1: Create production orders
        val productionOrders = listOf(
            ProductionOrder(
                id = "po_integration_1",
                productId = "prod_widget_a",
                quantity = 1000,
                priority = OrderPriority.HIGH,
                dueDate = LocalDateTime(2024, 11, 15, 17, 0),
                status = OrderStatus.PENDING,
                actualQuantity = 0,
                defectQuantity = 0,
                laborHours = 0.0,
                materialCost = BigDecimal(15000),
                overheadCost = BigDecimal(3000),
                qualityChecks = emptyList()
            ),
            ProductionOrder(
                id = "po_integration_2",
                productId = "prod_widget_b",
                quantity = 800,
                priority = OrderPriority.MEDIUM,
                dueDate = LocalDateTime(2024, 11, 20, 17, 0),
                status = OrderStatus.PENDING,
                actualQuantity = 0,
                defectQuantity = 0,
                laborHours = 0.0,
                materialCost = BigDecimal(12000),
                overheadCost = BigDecimal(2400),
                qualityChecks = emptyList()
            )
        )

        // Step 2: Setup production lines
        val productionLines = listOf(
            ProductionLine(
                id = "line_integration_1",
                name = "Assembly Line Alpha",
                type = ProductionLineType.ASSEMBLY,
                capacity = 120,
                currentUtilization = 0.75,
                efficiency = 0.9,
                status = ProductionStatus.OPERATIONAL,
                equipment = listOf(
                    Equipment(
                        id = "equip_integration_1",
                        name = "CNC Assembly Station",
                        type = EquipmentType.CNC_MACHINE,
                        purchaseDate = LocalDateTime(2022, 1, 1, 0, 0),
                        purchaseCost = BigDecimal(200000),
                        usefulLife = 10,
                        maintenanceSchedule = MaintenanceSchedule(30, 4, BigDecimal(600), MaintenanceType.PREVENTIVE),
                        currentCondition = 0.9,
                        reliability = 0.95,
                        efficiency = 0.88,
                        lastMaintenance = LocalDateTime(2024, 9, 1, 8, 0),
                        nextMaintenance = LocalDateTime(2024, 10, 1, 8, 0),
                        failureHistory = emptyList()
                    )
                ),
                workforce = listOf(
                    Workforce(
                        id = "worker_integration_1",
                        name = "John Smith",
                        role = ProductionRole.OPERATOR,
                        skillLevel = 0.85,
                        experience = 5,
                        hourlyRate = BigDecimal(28),
                        productivity = 0.9,
                        attendanceRate = 0.95,
                        trainingLevel = 0.8,
                        certifications = listOf("Safety Training", "Quality Control")
                    )
                ),
                lastMaintenance = LocalDateTime(2024, 9, 15, 8, 0),
                nextMaintenance = LocalDateTime(2024, 12, 15, 8, 0),
                defectRate = 0.025,
                costPerUnit = BigDecimal(15),
                setupTime = 30,
                changeoverTime = 20
            ),
            ProductionLine(
                id = "line_integration_2",
                name = "Machining Line Beta",
                type = ProductionLineType.MACHINING,
                capacity = 80,
                currentUtilization = 0.65,
                efficiency = 0.85,
                status = ProductionStatus.OPERATIONAL,
                equipment = emptyList(),
                workforce = emptyList(),
                lastMaintenance = LocalDateTime(2024, 9, 10, 8, 0),
                nextMaintenance = LocalDateTime(2024, 12, 10, 8, 0),
                defectRate = 0.035,
                costPerUnit = BigDecimal(22),
                setupTime = 45,
                changeoverTime = 35
            )
        )

        // Step 3: Create production schedule
        val productionSchedule = productionPlanningSystem.createProductionSchedule(
            productionOrders, productionLines, 45
        )

        // Verify schedule was created
        assertThat(productionSchedule).isNotNull()
        assertThat(productionSchedule.scheduledOrders).isNotEmpty()
        assertThat(productionSchedule.overallEfficiency).isGreaterThan(0.0)

        // Step 4: Check inventory requirements
        val inventoryItems = listOf(
            InventoryItem(
                id = "inv_integration_1",
                name = "Steel Components",
                type = InventoryType.RAW_MATERIAL,
                category = "Metals",
                unitCost = BigDecimal(45),
                unitPrice = BigDecimal(70),
                currentStock = 800,
                minimumStock = 200,
                maximumStock = 1500,
                reorderPoint = 300,
                leadTime = 7,
                demandRate = 80.0,
                demandVariability = 0.15,
                supplierReliability = 0.95,
                carryingCost = BigDecimal(2),
                orderingCost = BigDecimal(150),
                stockoutCost = BigDecimal(300),
                lastRestock = LocalDateTime(2024, 9, 20, 8, 0),
                location = WarehouseLocation("wh_integration", "A", "01", "001", WarehouseZone.STORAGE)
            ),
            InventoryItem(
                id = "inv_integration_2",
                name = "Plastic Housings",
                type = InventoryType.RAW_MATERIAL,
                category = "Plastics",
                unitCost = BigDecimal(8),
                unitPrice = BigDecimal(12),
                currentStock = 1200,
                minimumStock = 300,
                maximumStock = 2000,
                reorderPoint = 400,
                leadTime = 5,
                demandRate = 120.0,
                demandVariability = 0.1,
                supplierReliability = 0.98,
                carryingCost = BigDecimal(0.8),
                orderingCost = BigDecimal(75),
                stockoutCost = BigDecimal(150),
                lastRestock = LocalDateTime(2024, 9, 25, 8, 0),
                location = WarehouseLocation("wh_integration", "B", "02", "002", WarehouseZone.STORAGE)
            )
        )

        // Step 5: Calculate EOQ for inventory items
        val eoqCalculations = inventoryItems.map { item ->
            inventoryManagementSystem.calculateEOQ(item)
        }

        // Verify EOQ calculations
        assertThat(eoqCalculations).hasSize(2)
        eoqCalculations.forEach { eoq ->
            assertThat(eoq.economicOrderQuantity).isGreaterThan(0)
            assertThat(eoq.totalAnnualCost).isGreaterThan(BigDecimal.ZERO)
        }

        // Step 6: Optimize inventory levels
        val inventoryOptimization = inventoryManagementSystem.optimizeInventoryLevels(inventoryItems)

        // Verify inventory optimization
        assertThat(inventoryOptimization).isNotNull()
        assertThat(inventoryOptimization.totalInventoryValue).isGreaterThan(BigDecimal.ZERO)
        assertThat(inventoryOptimization.recommendations).isNotEmpty()

        // Step 7: Setup suppliers
        val suppliers = listOf(
            Supplier(
                id = "sup_integration_1",
                name = "SteelCorp Ltd",
                type = SupplierType.RAW_MATERIALS,
                reliability = 0.95,
                leadTime = 7,
                leadTimeVariability = 0.1,
                qualityRating = 0.92,
                priceCompetitiveness = 0.88,
                paymentTerms = PaymentTerms(30, 0.02, 10),
                contractValue = BigDecimal(500000),
                contractEndDate = LocalDateTime(2025, 12, 31, 23, 59),
                performanceHistory = listOf(
                    SupplierPerformance(
                        period = com.businessempire.mbatycoon.core.domain.models.financial.Period(
                            com.businessempire.mbatycoon.core.domain.models.financial.PeriodType.MONTHLY,
                            2024, 9
                        ),
                        onTimeDelivery = 0.95,
                        qualityScore = 0.92,
                        responsiveness = 0.88,
                        costVariance = 0.03,
                        overallScore = 0.92
                    )
                ),
                certifications = listOf("ISO 9001", "ISO 14001"),
                contactInfo = SupplierContact("John Doe", "john@steelcorp.com", "+1-555-0101", "123 Steel St")
            )
        )

        // Step 8: Calculate supply chain metrics
        val supplyChainMetrics = supplyChainOptimizationSystem.calculateSupplyChainMetrics(suppliers)

        // Verify supply chain metrics
        assertThat(supplyChainMetrics).isNotNull()
        assertThat(supplyChainMetrics.supplierReliability).isGreaterThan(0.0)
        assertThat(supplyChainMetrics.leadTime).isGreaterThan(0.0)

        // Step 9: Perform quality inspections
        val qualityInspections = productionOrders.map { order ->
            qualityControlSystem.performQualityInspection(
                order.productId,
                "batch_${order.id}",
                InspectionType.FINAL,
                50,
                AcceptanceCriteria(0.025, order.quantity, 50, 5, 10),
                "Quality Inspector Integration"
            )
        }

        // Verify quality inspections
        assertThat(qualityInspections).hasSize(2)
        qualityInspections.forEach { inspection ->
            assertThat(inspection).isNotNull()
            assertThat(inspection.results.result).isAnyOf(
                InspectionResult.ACCEPT,
                InspectionResult.REJECT,
                InspectionResult.CONTINUE_INSPECTION
            )
        }

        // Step 10: Calculate final quality metrics
        val period = com.businessempire.mbatycoon.core.domain.models.financial.Period(
            com.businessempire.mbatycoon.core.domain.models.financial.PeriodType.MONTHLY,
            2024, 11
        )

        val qualityMetrics = qualityControlSystem.calculateQualityMetrics(
            qualityInspections, productionOrders, period
        )

        // Verify quality metrics
        assertThat(qualityMetrics).isNotNull()
        assertThat(qualityMetrics.overallQualityScore).isGreaterThanOrEqualTo(0.0)
        assertThat(qualityMetrics.defectRate).isGreaterThanOrEqualTo(0.0)

        // Step 11: Calculate final production metrics
        val finalProductionMetrics = productionPlanningSystem.calculateProductionMetrics(productionLines)

        // Verify final production metrics
        assertThat(finalProductionMetrics).isNotNull()
        assertThat(finalProductionMetrics.totalUnitsProduced).isGreaterThan(0)
        assertThat(finalProductionMetrics.capacityUtilization).isGreaterThan(0.0)

        // Integration verification: All systems worked together
        assertThat(productionSchedule.scheduledOrders).isNotEmpty()
        assertThat(inventoryOptimization.recommendations).isNotEmpty()
        assertThat(qualityInspections.all { it.results.result != InspectionResult.REJECT }).isTrue()
        assertThat(finalProductionMetrics.overallEquipmentEffectiveness).isGreaterThan(0.0)
    }

    @Test
    fun supply_chain_optimization_workflow() = runTest {
        // Step 1: Setup facilities
        val facilities = listOf(
            Facility(
                id = "fac_integration_1",
                name = "Main Distribution Center",
                type = FacilityType.WAREHOUSE,
                location = "Industrial Park, Central City",
                size = 75000.0,
                capacity = 7500,
                equipment = emptyList(),
                zones = listOf(
                    FacilityZone("zone_integration_1", "Receiving Zone", ZoneType.RECEIVING, 15000.0, 1500, emptyList(), 18.0, 55.0, 0.95),
                    FacilityZone("zone_integration_2", "Storage Zone", ZoneType.STORAGE, 40000.0, 4000, emptyList(), 20.0, 50.0, 0.98),
                    FacilityZone("zone_integration_3", "Shipping Zone", ZoneType.SHIPPING, 20000.0, 2000, emptyList(), 22.0, 45.0, 0.92)
                ),
                utilities = FacilityUtilities(
                    electricity = UtilityConsumption(75000.0, BigDecimal(0.12), 0.85, 0.7),
                    water = UtilityConsumption(3000.0, BigDecimal(0.05), 0.9, 0.8),
                    gas = UtilityConsumption(15000.0, BigDecimal(0.08), 0.88, 0.6),
                    compressedAir = UtilityConsumption(7500.0, BigDecimal(0.15), 0.92, 0.9),
                    hvac = UtilityConsumption(22500.0, BigDecimal(0.10), 0.85, 0.75)
                ),
                maintenanceSchedule = MaintenanceSchedule(90, 8, BigDecimal(3000), MaintenanceType.PREVENTIVE),
                operatingCost = BigDecimal(75000),
                lastInspection = LocalDateTime(2024, 8, 15, 9, 0),
                complianceStatus = ComplianceStatus.COMPLIANT
            )
        )

        // Step 2: Setup suppliers
        val suppliers = listOf(
            Supplier(
                id = "sup_integration_sc_1",
                name = "Global Logistics Inc",
                type = SupplierType.LOGISTICS,
                reliability = 0.96,
                leadTime = 2,
                leadTimeVariability = 0.05,
                qualityRating = 0.94,
                priceCompetitiveness = 0.87,
                paymentTerms = PaymentTerms(15, 0.015, 5),
                contractValue = BigDecimal(300000),
                contractEndDate = LocalDateTime(2025, 6, 30, 23, 59),
                performanceHistory = emptyList(),
                certifications = listOf("ISO 9001"),
                contactInfo = SupplierContact("Jane Logistics", "jane@globallogistics.com", "+1-555-0202", "456 Logistics Ave")
            ),
            Supplier(
                id = "sup_integration_sc_2",
                name = "FastShip Express",
                type = SupplierType.LOGISTICS,
                reliability = 0.98,
                leadTime = 1,
                leadTimeVariability = 0.03,
                qualityRating = 0.96,
                priceCompetitiveness = 0.82,
                paymentTerms = PaymentTerms(7, 0.01, 3),
                contractValue = BigDecimal(450000),
                contractEndDate = LocalDateTime(2025, 9, 30, 23, 59),
                performanceHistory = emptyList(),
                certifications = listOf("ISO 9001", "ISO 14001"),
                contactInfo = SupplierContact("Bob Express", "bob@fastship.com", "+1-555-0303", "789 Express Blvd")
            )
        )

        // Step 3: Setup demand points
        val demandPoints = listOf(
            DemandPoint("New York Metro", 1500, "daily"),
            DemandPoint("Los Angeles Basin", 1200, "daily"),
            DemandPoint("Chicago Region", 900, "daily"),
            DemandPoint("Houston Area", 800, "daily"),
            DemandPoint("Miami District", 600, "daily")
        )

        // Step 4: Optimize supply chain network
        val networkOptimization = supplyChainOptimizationSystem.optimizeSupplyChainNetwork(
            facilities, suppliers, demandPoints
        )

        // Verify network optimization
        assertThat(networkOptimization).isNotNull()
        assertThat(networkOptimization.totalCost).isGreaterThan(BigDecimal.ZERO)
        assertThat(networkOptimization.averageLeadTime).isGreaterThan(0.0)
        assertThat(networkOptimization.optimizedRoutes).isNotEmpty()

        // Step 5: Select optimal supplier for requirements
        val supplierRequirements = SupplierRequirements(
            requiredCapacity = 2000,
            qualityLevel = 0.95,
            maxLeadTime = 5,
            maxCost = BigDecimal(150),
            reliabilityRequirement = 0.9,
            certifications = listOf("ISO 9001")
        )

        val supplierSelection = supplyChainOptimizationSystem.optimizeSupplierSelection(
            supplierRequirements, suppliers
        )

        // Verify supplier selection
        assertThat(supplierSelection).isNotNull()
        assertThat(supplierSelection.selectedSupplier).isNotNull()
        assertThat(supplierSelection.totalScore).isGreaterThan(0.0)

        // Step 6: Calculate transportation costs
        val transportationRoutes = listOf(
            TransportationRoute(
                id = "route_integration_1",
                origin = "Distribution Center",
                destination = "New York Metro",
                distance = 250.0,
                mode = TransportationMode.TRUCK,
                cost = BigDecimal(1250),
                time = 6.0,
                reliability = 0.95,
                environmentalImpact = 0.7
            ),
            TransportationRoute(
                id = "route_integration_2",
                origin = "Distribution Center",
                destination = "Los Angeles Basin",
                distance = 2800.0,
                mode = TransportationMode.RAIL,
                cost = BigDecimal(3200),
                time = 48.0,
                reliability = 0.92,
                environmentalImpact = 0.4
            )
        )

        val transportationCosts = supplyChainOptimizationSystem.calculateTransportationCosts(transportationRoutes)

        // Verify transportation cost analysis
        assertThat(transportationCosts).isNotNull()
        assertThat(transportationCosts.totalCost).isGreaterThan(BigDecimal.ZERO)
        assertThat(transportationCosts.averageCostPerKm).isGreaterThan(BigDecimal.ZERO)

        // Integration verification: Complete supply chain optimization
        assertThat(networkOptimization.networkReliability).isGreaterThan(0.0)
        assertThat(supplierSelection.recommendations).isNotEmpty()
        assertThat(transportationCosts.costEfficiency).isGreaterThan(0.0)
    }
}