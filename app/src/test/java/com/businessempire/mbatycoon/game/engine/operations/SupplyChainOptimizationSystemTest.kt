package com.businessempire.mbatycoon.game.engine.operations

import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.google.common.truth.Truth.assertThat
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import org.junit.Before
import org.junit.Test

class SupplyChainOptimizationSystemTest {

    private lateinit var system: SupplyChainOptimizationSystem

    @Before
    fun setup() {
        system = SupplyChainOptimizationSystem()
    }

    @Test
    fun `optimize supplier selection with requirements returns optimal supplier`() {
        // Given
        val requirements = SupplierRequirements(
            requiredCapacity = 1000,
            qualityLevel = 0.95,
            maxLeadTime = 10,
            maxCost = BigDecimal(100),
            reliabilityRequirement = 0.9,
            certifications = listOf("ISO 9001")
        )

        val suppliers = listOf(
            Supplier(
                id = "sup_1",
                name = "Reliable Supplier",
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
                contactInfo = SupplierContact("John Doe", "john@supplier.com", "+1-555-0101", "123 Supply St")
            ),
            Supplier(
                id = "sup_2",
                name = "Cheap Supplier",
                type = SupplierType.RAW_MATERIALS,
                reliability = 0.8,
                leadTime = 14,
                leadTimeVariability = 0.2,
                qualityRating = 0.85,
                priceCompetitiveness = 0.95,
                paymentTerms = PaymentTerms(45, 0.01, 15),
                contractValue = BigDecimal(300000),
                contractEndDate = LocalDateTime(2025, 6, 30, 23, 59),
                performanceHistory = listOf(
                    SupplierPerformance(
                        period = com.businessempire.mbatycoon.core.domain.models.financial.Period(
                            com.businessempire.mbatycoon.core.domain.models.financial.PeriodType.MONTHLY,
                            2024, 9
                        ),
                        onTimeDelivery = 0.85,
                        qualityScore = 0.85,
                        responsiveness = 0.75,
                        costVariance = 0.05,
                        overallScore = 0.85
                    )
                ),
                certifications = listOf("ISO 9001"),
                contactInfo = SupplierContact("Jane Smith", "jane@supplier.com", "+1-555-0202", "456 Supply Ave")
            )
        )

        // When
        val result = system.optimizeSupplierSelection(requirements, suppliers)

        // Then
        assertThat(result).isNotNull()
        assertThat(result.selectedSupplier).isNotNull()
        assertThat(result.totalScore).isGreaterThan(0.0)
        assertThat(result.recommendations).isNotEmpty()
        assertThat(result.riskAssessment).isNotNull()
    }

    @Test
    fun `optimize supply chain network with facilities and suppliers returns optimized network`() {
        // Given
        val facilities = listOf(
            Facility(
                id = "fac_1",
                name = "Main Warehouse",
                type = FacilityType.WAREHOUSE,
                location = "Industrial Park",
                size = 50000.0,
                capacity = 5000,
                equipment = emptyList(),
                zones = listOf(
                    FacilityZone("zone_1", "Storage Zone", ZoneType.STORAGE, 30000.0, 3000, emptyList(), 20.0, 50.0, 0.95)
                ),
                utilities = FacilityUtilities(
                    electricity = UtilityConsumption(50000.0, BigDecimal(0.12), 0.85, 0.7),
                    water = UtilityConsumption(2000.0, BigDecimal(0.05), 0.9, 0.8),
                    gas = UtilityConsumption(10000.0, BigDecimal(0.08), 0.88, 0.6),
                    compressedAir = UtilityConsumption(5000.0, BigDecimal(0.15), 0.92, 0.9),
                    hvac = UtilityConsumption(15000.0, BigDecimal(0.10), 0.85, 0.75)
                ),
                maintenanceSchedule = MaintenanceSchedule(90, 8, BigDecimal(2000), MaintenanceType.PREVENTIVE),
                operatingCost = BigDecimal(50000),
                lastInspection = LocalDateTime(2024, 8, 15, 9, 0),
                complianceStatus = ComplianceStatus.COMPLIANT
            )
        )

        val suppliers = listOf(
            Supplier(
                id = "sup_1",
                name = "Local Supplier",
                type = SupplierType.RAW_MATERIALS,
                reliability = 0.95,
                leadTime = 3,
                leadTimeVariability = 0.05,
                qualityRating = 0.92,
                priceCompetitiveness = 0.9,
                paymentTerms = PaymentTerms(30, 0.02, 10),
                contractValue = BigDecimal(200000),
                contractEndDate = LocalDateTime(2025, 12, 31, 23, 59),
                performanceHistory = emptyList(),
                certifications = listOf("ISO 9001"),
                contactInfo = SupplierContact("Local Contact", "local@supplier.com", "+1-555-0101", "Local Address")
            )
        )

        val demandPoints = listOf(
            DemandPoint("New York", 1000, "daily"),
            DemandPoint("Los Angeles", 800, "daily"),
            DemandPoint("Chicago", 600, "daily")
        )

        // When
        val optimization = system.optimizeSupplyChainNetwork(facilities, suppliers, demandPoints)

        // Then
        assertThat(optimization).isNotNull()
        assertThat(optimization.totalCost).isGreaterThan(BigDecimal.ZERO)
        assertThat(optimization.averageLeadTime).isGreaterThan(0.0)
        assertThat(optimization.networkReliability).isGreaterThan(0.0)
        assertThat(optimization.optimizedRoutes).isNotEmpty()
    }

    @Test
    fun `calculate transportation costs with routes returns cost analysis`() {
        // Given
        val routes = listOf(
            TransportationRoute(
                id = "route_1",
                origin = "Supplier A",
                destination = "Warehouse 1",
                distance = 500.0,
                mode = TransportationMode.TRUCK,
                cost = BigDecimal(1500),
                time = 8.0,
                reliability = 0.95,
                environmentalImpact = 0.7
            ),
            TransportationRoute(
                id = "route_2",
                origin = "Warehouse 1",
                destination = "Customer NYC",
                distance = 200.0,
                mode = TransportationMode.TRUCK,
                cost = BigDecimal(800),
                time = 4.0,
                reliability = 0.98,
                environmentalImpact = 0.6
            )
        )

        // When
        val costAnalysis = system.calculateTransportationCosts(routes)

        // Then
        assertThat(costAnalysis).isNotNull()
        assertThat(costAnalysis.totalCost).isGreaterThan(BigDecimal.ZERO)
        assertThat(costAnalysis.averageCostPerKm).isGreaterThan(BigDecimal.ZERO)
        assertThat(costAnalysis.costEfficiency).isGreaterThan(0.0)
        assertThat(costAnalysis.modeBreakdown).isNotEmpty()
    }

    @Test
    fun `assess supply chain risk with disruptions returns risk assessment`() {
        // Given
        val disruptions = listOf(
            SupplyDisruption(
                id = "dis_1",
                type = DisruptionType.NATURAL_DISASTER,
                location = "Pacific Region",
                severity = DisruptionSeverity.HIGH,
                duration = 14,
                impact = 0.8,
                probability = 0.1,
                description = "Earthquake in supplier region"
            ),
            SupplyDisruption(
                id = "dis_2",
                type = DisruptionType.LABOR_STRIKE,
                location = "Port Facility",
                severity = DisruptionSeverity.MEDIUM,
                duration = 7,
                impact = 0.6,
                probability = 0.15,
                description = "Labor strike at main port"
            )
        )

        // When
        val riskAssessment = system.assessSupplyChainRisk(disruptions)

        // Then
        assertThat(riskAssessment).isNotNull()
        assertThat(riskAssessment.overallRiskScore).isGreaterThan(0.0)
        assertThat(riskAssessment.riskByType).isNotEmpty()
        assertThat(riskAssessment.mitigationStrategies).isNotEmpty()
        assertThat(riskAssessment.contingencyPlans).isNotEmpty()
    }

    @Test
    fun `optimize inventory positioning with network returns positioning strategy`() {
        // Given
        val network = SupplyChainNetwork(
            facilities = listOf(
                Facility(
                    id = "fac_1",
                    name = "Central Warehouse",
                    type = FacilityType.WAREHOUSE,
                    location = "Central Location",
                    size = 100000.0,
                    capacity = 10000,
                    equipment = emptyList(),
                    zones = emptyList(),
                    utilities = FacilityUtilities(
                        electricity = UtilityConsumption(100000.0, BigDecimal(0.12), 0.85, 0.7),
                        water = UtilityConsumption(4000.0, BigDecimal(0.05), 0.9, 0.8),
                        gas = UtilityConsumption(20000.0, BigDecimal(0.08), 0.88, 0.6),
                        compressedAir = UtilityConsumption(10000.0, BigDecimal(0.15), 0.92, 0.9),
                        hvac = UtilityConsumption(30000.0, BigDecimal(0.10), 0.85, 0.75)
                    ),
                    maintenanceSchedule = MaintenanceSchedule(90, 8, BigDecimal(4000), MaintenanceType.PREVENTIVE),
                    operatingCost = BigDecimal(100000),
                    lastInspection = LocalDateTime(2024, 8, 15, 9, 0),
                    complianceStatus = ComplianceStatus.COMPLIANT
                )
            ),
            suppliers = emptyList(),
            transportationRoutes = emptyList()
        )

        val demandPatterns = listOf(
            DemandPattern("region_1", 1000.0, 0.2, "seasonal"),
            DemandPattern("region_2", 800.0, 0.15, "steady"),
            DemandPattern("region_3", 600.0, 0.25, "volatile")
        )

        // When
        val positioning = system.optimizeInventoryPositioning(network, demandPatterns)

        // Then
        assertThat(positioning).isNotNull()
        assertThat(positioning.positioningStrategy).isNotEmpty()
        assertThat(positioning.totalInventoryCost).isGreaterThan(BigDecimal.ZERO)
        assertThat(positioning.serviceLevel).isGreaterThan(0.0)
        assertThat(positioning.recommendations).isNotEmpty()
    }

    @Test
    fun `calculate supply chain metrics with performance data returns valid metrics`() {
        // Given
        val suppliers = listOf(
            Supplier(
                id = "sup_1",
                name = "Supplier A",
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
                certifications = listOf("ISO 9001"),
                contactInfo = SupplierContact("Contact", "contact@supplier.com", "+1-555-0000", "Address")
            )
        )

        // When
        val metrics = system.calculateSupplyChainMetrics(suppliers)

        // Then
        assertThat(metrics).isNotNull()
        assertThat(metrics.supplierReliability).isGreaterThan(0.0)
        assertThat(metrics.leadTime).isGreaterThan(0.0)
        assertThat(metrics.onTimeDelivery).isGreaterThan(0.0)
        assertThat(metrics.orderFulfillmentRate).isGreaterThan(0.0)
    }

    @Test
    fun `simulate supply chain disruptions with scenarios returns simulation results`() {
        // Given
        val scenarios = listOf(
            DisruptionScenario(
                id = "scenario_1",
                type = DisruptionType.SUPPLIER_BANKRUPTCY,
                probability = 0.05,
                impact = DisruptionImpact(
                    cost = BigDecimal(50000),
                    duration = 30,
                    affectedOrders = 20
                ),
                description = "Key supplier bankruptcy"
            ),
            DisruptionScenario(
                id = "scenario_2",
                type = DisruptionType.TRANSPORTATION_DELAY,
                probability = 0.1,
                impact = DisruptionImpact(
                    cost = BigDecimal(15000),
                    duration = 7,
                    affectedOrders = 5
                ),
                description = "Major transportation delay"
            )
        )

        // When
        val simulation = system.simulateSupplyChainDisruptions(scenarios)

        // Then
        assertThat(simulation).isNotNull()
        assertThat(simulation.expectedLoss).isGreaterThanOrEqualTo(BigDecimal.ZERO)
        assertThat(simulation.riskExposure).isGreaterThan(0.0)
        assertThat(simulation.recommendations).isNotEmpty()
        assertThat(simulation.contingencyPlans).isNotEmpty()
    }
}