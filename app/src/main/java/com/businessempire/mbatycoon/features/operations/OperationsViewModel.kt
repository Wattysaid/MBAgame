package com.businessempire.mbatycoon.features.operations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.businessempire.mbatycoon.game.engine.operations.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class OperationsViewModel @Inject constructor(
    private val productionPlanningSystem: ProductionPlanningSystem,
    private val inventoryManagementSystem: InventoryManagementSystem,
    private val supplyChainOptimizationSystem: SupplyChainOptimizationSystem,
    private val qualityControlSystem: QualityControlSystem
) : ViewModel() {

    private val _uiState = MutableStateFlow(OperationsUiState())
    val uiState: StateFlow<OperationsUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                // Load sample data - in real app, this would come from repository
                val sampleProductionLines = generateSampleProductionLines()
                val sampleInventory = generateSampleInventory()
                val sampleSuppliers = generateSampleSuppliers()
                val sampleQualityData = generateSampleQualityData()

                // Calculate initial metrics
                val productionMetrics = calculateProductionMetrics(sampleProductionLines)
                val inventoryMetrics = inventoryManagementSystem.calculateInventoryMetrics(sampleInventory)
                val qualityMetrics = qualityControlSystem.calculateQualityMetrics(
                    sampleQualityData.inspections,
                    sampleQualityData.productionOrders,
                    com.businessempire.mbatycoon.core.domain.models.financial.Period(
                        com.businessempire.mbatycoon.core.domain.models.financial.PeriodType.MONTHLY,
                        2024, 10
                    )
                )

                _uiState.value = _uiState.value.copy(
                    productionLines = sampleProductionLines,
                    inventoryItems = sampleInventory,
                    suppliers = sampleSuppliers,
                    qualityData = sampleQualityData,
                    productionMetrics = productionMetrics,
                    inventoryMetrics = inventoryMetrics,
                    qualityMetrics = qualityMetrics,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to load operations data: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    fun createProductionSchedule(durationDays: Int = 30) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isCreatingSchedule = true,
                lastOperation = OperationType.CREATE_SCHEDULE
            )

            try {
                val orders = generateSampleProductionOrders()
                val schedule = productionPlanningSystem.createProductionSchedule(
                    orders, _uiState.value.productionLines, durationDays
                )

                _uiState.value = _uiState.value.copy(
                    productionSchedule = schedule,
                    productionOrders = orders,
                    isCreatingSchedule = false,
                    successMessage = "Production schedule created successfully for $durationDays days"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to create production schedule: ${e.message}",
                    isCreatingSchedule = false
                )
            }
        }
    }

    fun optimizeCapacity(demandForecast: List<DemandForecast>) {
        viewModelScope.launch {
            try {
                val currentCapacity = _uiState.value.productionLines.sumOf { it.capacity }
                val constraints = CapacityConstraints(
                    maxCapacity = currentCapacity * 2,
                    safetyMargin = 0.2,
                    profitPerUnit = 50,
                    laborCostPerUnit = BigDecimal(10),
                    equipmentCostPerUnit = BigDecimal(100)
                )

                val optimization = productionPlanningSystem.optimizeProductionCapacity(
                    currentCapacity, demandForecast, constraints
                )

                _uiState.value = _uiState.value.copy(capacityOptimization = optimization)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to optimize capacity: ${e.message}")
            }
        }
    }

    fun calculateEOQ(itemId: String) {
        viewModelScope.launch {
            try {
                val item = _uiState.value.inventoryItems.find { it.id == itemId }
                if (item != null) {
                    val eoq = inventoryManagementSystem.calculateEOQ(item)
                    _uiState.value = _uiState.value.copy(eoqCalculation = eoq)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to calculate EOQ: ${e.message}")
            }
        }
    }

    fun optimizeInventory() {
        viewModelScope.launch {
            try {
                val optimization = inventoryManagementSystem.optimizeInventoryLevels(
                    _uiState.value.inventoryItems
                )
                _uiState.value = _uiState.value.copy(inventoryOptimization = optimization)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to optimize inventory: ${e.message}")
            }
        }
    }

    fun implementJIT(itemId: String) {
        viewModelScope.launch {
            try {
                val item = _uiState.value.inventoryItems.find { it.id == itemId }
                if (item != null) {
                    val jit = inventoryManagementSystem.implementJIT(item)
                    _uiState.value = _uiState.value.copy(jitImplementation = jit)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to implement JIT: ${e.message}")
            }
        }
    }

    fun selectSupplier(requirements: SupplierRequirements) {
        viewModelScope.launch {
            try {
                val result = supplyChainOptimizationSystem.optimizeSupplierSelection(
                    requirements, _uiState.value.suppliers
                )
                _uiState.value = _uiState.value.copy(supplierSelection = result)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to select supplier: ${e.message}")
            }
        }
    }

    fun optimizeSupplyChain() {
        viewModelScope.launch {
            try {
                val facilities = generateSampleFacilities()
                val suppliers = _uiState.value.suppliers
                val demandPoints = generateSampleDemandPoints()

                val optimization = supplyChainOptimizationSystem.optimizeSupplyChainNetwork(
                    facilities, suppliers, demandPoints
                )

                _uiState.value = _uiState.value.copy(
                    supplyChainOptimization = optimization,
                    facilities = facilities
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to optimize supply chain: ${e.message}")
            }
        }
    }

    fun performQualityInspection(
        itemId: String,
        batchId: String,
        sampleSize: Int,
        inspector: String
    ) {
        viewModelScope.launch {
            try {
                val criteria = AcceptanceCriteria(0.025, 1000, 80, 5, 10) // AQL 2.5%
                val inspection = qualityControlSystem.performQualityInspection(
                    itemId, batchId, InspectionType.VARIABLE, sampleSize, criteria, inspector
                )

                val updatedInspections = _uiState.value.qualityData.inspections + inspection
                val updatedQualityData = _uiState.value.qualityData.copy(inspections = updatedInspections)

                _uiState.value = _uiState.value.copy(
                    qualityData = updatedQualityData,
                    lastInspection = inspection
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to perform quality inspection: ${e.message}")
            }
        }
    }

    fun implementSixSigmaProject(
        processName: String,
        currentDefectRate: Double,
        targetDefectRate: Double,
        projectLeader: String,
        budget: BigDecimal
    ) {
        viewModelScope.launch {
            try {
                val project = qualityControlSystem.implementSixSigmaProject(
                    processName, currentDefectRate, targetDefectRate, projectLeader, budget
                )
                _uiState.value = _uiState.value.copy(sixSigmaProject = project)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to implement Six Sigma project: ${e.message}")
            }
        }
    }

    fun performRootCauseAnalysis(defectType: DefectType, defectData: List<DefectData>) {
        viewModelScope.launch {
            try {
                val analysis = qualityControlSystem.performRootCauseAnalysis(defectType, defectData)
                _uiState.value = _uiState.value.copy(rootCauseAnalysis = analysis)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to perform root cause analysis: ${e.message}")
            }
        }
    }

    fun calculateOEE(productionLineId: String, periodDays: Int = 30) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isCalculatingOEE = true,
                lastOperation = OperationType.CALCULATE_OEE
            )

            try {
                val line = _uiState.value.productionLines.find { it.id == productionLineId }
                if (line != null) {
                    val oee = productionPlanningSystem.calculateOverallEquipmentEffectiveness(line, periodDays)
                    _uiState.value = _uiState.value.copy(
                        oeeCalculation = oee,
                        isCalculatingOEE = false,
                        successMessage = "OEE calculated successfully for ${line.name}"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = "Production line not found",
                        isCalculatingOEE = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to calculate OEE: ${e.message}",
                    isCalculatingOEE = false
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }

    fun retryLastOperation() {
        _uiState.value.lastOperation?.let { operation ->
            when (operation) {
                OperationType.CREATE_SCHEDULE -> createProductionSchedule(30)
                OperationType.OPTIMIZE_CAPACITY -> {
                    val demandForecast = listOf(
                        DemandForecast(LocalDateTime(2024, 11, 1, 0, 0), 1200.0, 0.1),
                        DemandForecast(LocalDateTime(2024, 12, 1, 0, 0), 1350.0, 0.12),
                        DemandForecast(LocalDateTime(2025, 1, 1, 0, 0), 1100.0, 0.08)
                    )
                    optimizeCapacity(demandForecast)
                }
                OperationType.CALCULATE_OEE -> {
                    val lineId = _uiState.value.productionLines.firstOrNull()?.id ?: ""
                    calculateOEE(lineId, 30)
                }
                OperationType.OPTIMIZE_INVENTORY -> optimizeInventory()
                OperationType.OPTIMIZE_SUPPLY_CHAIN -> optimizeSupplyChain()
                OperationType.QUALITY_INSPECTION -> {
                    // Retry with last inspection data
                    _uiState.value.lastInspection?.let { inspection ->
                        performQualityInspection(
                            inspection.id,
                            inspection.id,
                            inspection.sampleSize,
                            inspection.performedBy
                        )
                    }
                }
                OperationType.SIX_SIGMA_PROJECT -> {
                    _uiState.value.sixSigmaProject?.let { project ->
                        implementSixSigmaProject(
                            project.processName,
                            project.currentDefectRate,
                            project.targetDefectRate,
                            project.projectLeader,
                            project.budget
                        )
                    }
                }
                OperationType.ROOT_CAUSE_ANALYSIS -> {
                    _uiState.value.rootCauseAnalysis?.let { analysis ->
                        val defectData = listOf(
                            DefectData(LocalDateTime(2024, 9, 1, 0, 0), 15),
                            DefectData(LocalDateTime(2024, 9, 15, 0, 0), 12),
                            DefectData(LocalDateTime(2024, 10, 1, 0, 0), 18)
                        )
                        performRootCauseAnalysis(analysis.defectType, defectData)
                    }
                }
            }
        }
    }

    private fun calculateProductionMetrics(lines: List<ProductionLine>): ProductionMetrics {
        val totalUnits = lines.sumOf { (it.capacity * 30 * 0.8).toInt() } // 30 days at 80% utilization
        val capacityUtilization = lines.map { it.currentUtilization }.average()
        val efficiency = lines.map { it.efficiency }.average()
        val defectRate = lines.map { it.defectRate }.average()
        val onTimeDelivery = 0.94 // Placeholder

        return ProductionMetrics(
            totalUnitsProduced = totalUnits,
            capacityUtilization = capacityUtilization,
            overallEquipmentEffectiveness = 0.75, // Placeholder
            productionEfficiency = efficiency,
            defectRate = defectRate,
            onTimeDelivery = onTimeDelivery,
            cycleTime = 45.0, // minutes
            throughput = lines.sumOf { it.capacity }.toDouble(),
            changeoverTime = 25.0 // minutes
        )
    }

    private fun generateSampleProductionLines(): List<ProductionLine> {
        return listOf(
            ProductionLine(
                id = "line_1",
                name = "Assembly Line A",
                type = ProductionLineType.ASSEMBLY,
                capacity = 100,
                currentUtilization = 0.85,
                efficiency = 0.92,
                status = ProductionStatus.OPERATIONAL,
                equipment = generateSampleEquipment(),
                workforce = generateSampleWorkforce(),
                lastMaintenance = LocalDateTime(2024, 9, 15, 8, 0),
                nextMaintenance = LocalDateTime(2024, 12, 15, 8, 0),
                defectRate = 0.025,
                costPerUnit = BigDecimal(15),
                setupTime = 30,
                changeoverTime = 20
            ),
            ProductionLine(
                id = "line_2",
                name = "Machining Line B",
                type = ProductionLineType.MACHINING,
                capacity = 75,
                currentUtilization = 0.78,
                efficiency = 0.88,
                status = ProductionStatus.OPERATIONAL,
                equipment = generateSampleEquipment(),
                workforce = generateSampleWorkforce(),
                lastMaintenance = LocalDateTime(2024, 9, 10, 8, 0),
                nextMaintenance = LocalDateTime(2024, 12, 10, 8, 0),
                defectRate = 0.035,
                costPerUnit = BigDecimal(22),
                setupTime = 45,
                changeoverTime = 35
            )
        )
    }

    private fun generateSampleEquipment(): List<Equipment> {
        return listOf(
            Equipment(
                id = "equip_1",
                name = "CNC Machine",
                type = EquipmentType.CNC_MACHINE,
                purchaseDate = LocalDateTime(2020, 1, 1, 0, 0),
                purchaseCost = BigDecimal(150000),
                usefulLife = 10,
                maintenanceSchedule = MaintenanceSchedule(30, 4, BigDecimal(500), MaintenanceType.PREVENTIVE),
                currentCondition = 0.85,
                reliability = 0.92,
                efficiency = 0.88,
                lastMaintenance = LocalDateTime(2024, 9, 1, 8, 0),
                nextMaintenance = LocalDateTime(2024, 10, 1, 8, 0),
                failureHistory = emptyList()
            )
        )
    }

    private fun generateSampleWorkforce(): List<Workforce> {
        return listOf(
            Workforce(
                id = "worker_1",
                name = "John Smith",
                role = ProductionRole.OPERATOR,
                skillLevel = 0.85,
                experience = 5,
                hourlyRate = BigDecimal(25),
                productivity = 0.9,
                attendanceRate = 0.95,
                trainingLevel = 0.8,
                certifications = listOf("Safety Training", "Quality Control")
            )
        )
    }

    private fun generateSampleInventory(): List<InventoryItem> {
        return listOf(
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
    }

    private fun generateSampleSuppliers(): List<Supplier> {
        return listOf(
            Supplier(
                id = "sup_1",
                name = "SteelCorp Inc.",
                type = SupplierType.RAW_MATERIALS,
                reliability = 0.95,
                leadTime = 7,
                leadTimeVariability = 0.1,
                qualityRating = 0.92,
                priceCompetitiveness = 0.88,
                paymentTerms = PaymentTerms(30, 0.02, 10),
                contractValue = BigDecimal(500000),
                contractEndDate = LocalDateTime(2025, 12, 31, 23, 59),
                performanceHistory = generateSamplePerformanceHistory(),
                certifications = listOf("ISO 9001", "ISO 14001"),
                contactInfo = SupplierContact("John Doe", "john@steelcorp.com", "+1-555-0101", "123 Steel St, Metal City")
            ),
            Supplier(
                id = "sup_2",
                name = "FastShip Logistics",
                type = SupplierType.LOGISTICS,
                reliability = 0.98,
                leadTime = 2,
                leadTimeVariability = 0.05,
                qualityRating = 0.96,
                priceCompetitiveness = 0.85,
                paymentTerms = PaymentTerms(15, 0.015, 5),
                contractValue = BigDecimal(200000),
                contractEndDate = LocalDateTime(2025, 6, 30, 23, 59),
                performanceHistory = generateSamplePerformanceHistory(),
                certifications = listOf("ISO 9001"),
                contactInfo = SupplierContact("Jane Smith", "jane@fastship.com", "+1-555-0202", "456 Logistics Ave, Transport City")
            )
        )
    }

    private fun generateSamplePerformanceHistory(): List<SupplierPerformance> {
        return listOf(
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
        )
    }

    private fun generateSampleQualityData(): QualityData {
        return QualityData(
            inspections = listOf(
                QualityInspection(
                    id = "qi_1",
                    type = InspectionType.FINAL,
                    scope = InspectionScope.NORMAL,
                    sampleSize = 50,
                    acceptanceCriteria = AcceptanceCriteria(0.025, 1000, 50, 5, 10),
                    results = InspectionResults(2, 2, 5, 10, InspectionResult.ACCEPT),
                    performedBy = "Inspector A",
                    timestamp = LocalDateTime(2024, 10, 1, 14, 0)
                )
            ),
            productionOrders = generateSampleProductionOrders()
        )
    }

    private fun generateSampleProductionOrders(): List<ProductionOrder> {
        return listOf(
            ProductionOrder(
                id = "po_1",
                productId = "prod_1",
                quantity = 1000,
                priority = OrderPriority.HIGH,
                dueDate = LocalDateTime(2024, 10, 15, 17, 0),
                status = OrderStatus.COMPLETED,
                actualQuantity = 980,
                defectQuantity = 20,
                laborHours = 120.0,
                materialCost = BigDecimal(15000),
                overheadCost = BigDecimal(3000),
                qualityChecks = listOf()
            )
        )
    }

    private fun generateSampleFacilities(): List<Facility> {
        return listOf(
            Facility(
                id = "fac_1",
                name = "Main Production Facility",
                type = FacilityType.PRODUCTION_FACILITY,
                location = "Industrial Park, Manufacturing City",
                size = 50000.0,
                capacity = 5000,
                equipment = generateSampleEquipment(),
                zones = listOf(
                    FacilityZone("zone_1", "Production Zone A", ZoneType.PRODUCTION, 20000.0, 2000, listOf("equip_1"), 22.0, 45.0, 0.95),
                    FacilityZone("zone_2", "Warehouse Zone", ZoneType.STORAGE, 15000.0, 3000, emptyList(), 18.0, 50.0, 0.98)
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
    }

    private fun generateSampleDemandPoints(): List<DemandPoint> {
        return listOf(
            DemandPoint("New York", 1000, "daily"),
            DemandPoint("Los Angeles", 800, "daily"),
            DemandPoint("Chicago", 600, "daily"),
            DemandPoint("Houston", 500, "daily")
        )
    }
}

data class OperationsUiState(
    val productionLines: List<ProductionLine> = emptyList(),
    val productionOrders: List<ProductionOrder> = emptyList(),
    val productionSchedule: ProductionSchedule? = null,
    val capacityOptimization: CapacityOptimizationResult? = null,
    val oeeCalculation: OEECalculation? = null,
    val inventoryItems: List<InventoryItem> = emptyList(),
    val inventoryOptimization: InventoryOptimizationResult? = null,
    val eoqCalculation: EOQCalculation? = null,
    val jitImplementation: JITImplementation? = null,
    val suppliers: List<Supplier> = emptyList(),
    val supplierSelection: SupplierSelectionResult? = null,
    val facilities: List<Facility> = emptyList(),
    val supplyChainOptimization: SupplyChainNetworkOptimization? = null,
    val qualityData: QualityData = QualityData(emptyList(), emptyList()),
    val lastInspection: QualityInspection? = null,
    val sixSigmaProject: SixSigmaProject? = null,
    val rootCauseAnalysis: RootCauseAnalysis? = null,
    val productionMetrics: ProductionMetrics? = null,
    val inventoryMetrics: InventoryMetrics? = null,
    val qualityMetrics: QualityMetrics? = null,
    val isLoading: Boolean = false,
    val loadingMessage: String = "Loading operations data...",
    val error: String? = null,
    val successMessage: String? = null,
    val isCreatingSchedule: Boolean = false,
    val isOptimizingCapacity: Boolean = false,
    val isCalculatingOEE: Boolean = false,
    val isOptimizingInventory: Boolean = false,
    val isOptimizingSupplyChain: Boolean = false,
    val isPerformingInspection: Boolean = false,
    val lastOperation: OperationType? = null
)

enum class OperationType {
    CREATE_SCHEDULE, OPTIMIZE_CAPACITY, CALCULATE_OEE, OPTIMIZE_INVENTORY,
    OPTIMIZE_SUPPLY_CHAIN, QUALITY_INSPECTION, SIX_SIGMA_PROJECT, ROOT_CAUSE_ANALYSIS
}

data class QualityData(
    val inspections: List<QualityInspection>,
    val productionOrders: List<ProductionOrder>
)