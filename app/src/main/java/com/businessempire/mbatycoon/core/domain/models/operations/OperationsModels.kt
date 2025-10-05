package com.businessempire.mbatycoon.core.domain.models.operations

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

// Production Models
data class DemandForecast(
    val date: LocalDateTime,
    val quantity: Double,
    val variability: Double // coefficient of variation
)

data class ProductionLine(
    val id: String,
    val name: String,
    val type: ProductionLineType,
    val capacity: Int, // units per hour
    val currentUtilization: Double,
    val efficiency: Double,
    val status: ProductionStatus,
    val equipment: List<Equipment>,
    val workforce: List<Workforce>,
    val lastMaintenance: LocalDateTime,
    val nextMaintenance: LocalDateTime,
    val defectRate: Double,
    val costPerUnit: BigDecimal,
    val setupTime: Int, // minutes
    val changeoverTime: Int // minutes
)

enum class ProductionLineType {
    ASSEMBLY, MACHINING, PACKAGING, QUALITY_CONTROL, AUTOMATED
}

enum class ProductionStatus {
    OPERATIONAL, MAINTENANCE, BREAKDOWN, IDLE, SETUP
}

data class Equipment(
    val id: String,
    val name: String,
    val type: EquipmentType,
    val purchaseDate: LocalDateTime,
    val purchaseCost: BigDecimal,
    val usefulLife: Int, // years
    val maintenanceSchedule: MaintenanceSchedule,
    val currentCondition: Double, // 0.0 to 1.0
    val reliability: Double,
    val efficiency: Double,
    val lastMaintenance: LocalDateTime,
    val nextMaintenance: LocalDateTime,
    val failureHistory: List<EquipmentFailure>
)

enum class EquipmentType {
    CNC_MACHINE, ROBOTIC_ARM, CONVEYOR, PACKAGING_MACHINE, QUALITY_SCANNER,
    FORKLIFT, WAREHOUSE_CRANE, ASSEMBLY_STATION, TESTING_EQUIPMENT
}

data class MaintenanceSchedule(
    val frequency: Int, // days between maintenance
    val duration: Int, // hours per maintenance
    val cost: BigDecimal,
    val type: MaintenanceType
)

enum class MaintenanceType {
    PREVENTIVE, PREDICTIVE, CORRECTIVE, CONDITION_BASED
}

data class EquipmentFailure(
    val timestamp: LocalDateTime,
    val type: FailureType,
    val severity: FailureSeverity,
    val downtime: Int, // minutes
    val repairCost: BigDecimal,
    val description: String
)

enum class FailureType {
    MECHANICAL, ELECTRICAL, SOFTWARE, OPERATOR_ERROR, MATERIAL_QUALITY, WEAR_AND_TEAR
}

enum class FailureSeverity {
    MINOR, MODERATE, MAJOR, CRITICAL
}

data class Workforce(
    val id: String,
    val name: String,
    val role: ProductionRole,
    val skillLevel: Double, // 0.0 to 1.0
    val experience: Int, // years
    val hourlyRate: BigDecimal,
    val productivity: Double,
    val attendanceRate: Double,
    val trainingLevel: Double,
    val certifications: List<String>
)

enum class ProductionRole {
    OPERATOR, TECHNICIAN, SUPERVISOR, QUALITY_INSPECTOR, MAINTENANCE_TECHNICIAN,
    LOGISTICS_COORDINATOR, PRODUCTION_MANAGER
}

data class ProductionOrder(
    val id: String,
    val productId: String,
    val quantity: Int,
    val priority: OrderPriority,
    val dueDate: LocalDateTime,
    val status: OrderStatus,
    val assignedLine: String?,
    val startTime: LocalDateTime?,
    val completionTime: LocalDateTime?,
    val actualQuantity: Int,
    val defectQuantity: Int,
    val laborHours: Double,
    val materialCost: BigDecimal,
    val overheadCost: BigDecimal,
    val qualityChecks: List<QualityCheck>
)

enum class OrderPriority {
    LOW, MEDIUM, HIGH, CRITICAL
}

enum class OrderStatus {
    PLANNED, SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED, ON_HOLD
}

// Inventory Models
data class InventoryItem(
    val id: String,
    val name: String,
    val type: InventoryType,
    val category: String,
    val unitCost: BigDecimal,
    val unitPrice: BigDecimal,
    val currentStock: Int,
    val minimumStock: Int,
    val maximumStock: Int,
    val reorderPoint: Int,
    val leadTime: Int, // days
    val demandRate: Double, // units per day
    val demandVariability: Double,
    val supplierReliability: Double,
    val carryingCost: BigDecimal, // per unit per year
    val orderingCost: BigDecimal, // per order
    val stockoutCost: BigDecimal, // per unit
    val lastRestock: LocalDateTime,
    val expiryDate: LocalDateTime?,
    val location: WarehouseLocation
)

enum class InventoryType {
    RAW_MATERIAL, WORK_IN_PROGRESS, FINISHED_GOOD, SPARE_PART, CONSUMABLE
}

data class WarehouseLocation(
    val warehouseId: String,
    val aisle: String,
    val shelf: String,
    val bin: String,
    val zone: WarehouseZone
)

enum class WarehouseZone {
    RECEIVING, STORAGE, PICKING, SHIPPING, QUARANTINE
}

data class InventoryTransaction(
    val id: String,
    val itemId: String,
    val type: TransactionType,
    val quantity: Int,
    val unitCost: BigDecimal,
    val totalValue: BigDecimal,
    val timestamp: LocalDateTime,
    val reference: String, // order number, etc.
    val location: WarehouseLocation,
    val performedBy: String
)

enum class TransactionType {
    RECEIPT, ISSUE, ADJUSTMENT, TRANSFER, SCRAP, RETURN
}

data class EOQCalculation(
    val itemId: String,
    val annualDemand: Double,
    val orderingCost: BigDecimal,
    val carryingCost: BigDecimal,
    val unitCost: BigDecimal,
    val eoq: Int,
    val totalAnnualCost: BigDecimal,
    val orderFrequency: Double,
    val safetyStock: Int,
    val reorderPoint: Int
)

data class SafetyStockCalculation(
    val itemId: String,
    val averageDemand: Double,
    val demandStdDev: Double,
    val leadTime: Int,
    val leadTimeStdDev: Double,
    val serviceLevel: Double, // 0.95 for 95% service level
    val safetyStock: Int,
    val reorderPoint: Int
)

// Supply Chain Models
data class Supplier(
    val id: String,
    val name: String,
    val type: SupplierType,
    val reliability: Double, // 0.0 to 1.0
    val leadTime: Int, // days
    val leadTimeVariability: Double,
    val qualityRating: Double,
    val priceCompetitiveness: Double,
    val paymentTerms: PaymentTerms,
    val contractValue: BigDecimal,
    val contractEndDate: LocalDateTime,
    val performanceHistory: List<SupplierPerformance>,
    val certifications: List<String>,
    val contactInfo: SupplierContact
)

enum class SupplierType {
    RAW_MATERIALS, COMPONENTS, PACKAGING, LOGISTICS, SERVICES
}

data class PaymentTerms(
    val netDays: Int,
    val discountPercent: Double,
    val discountDays: Int
)

data class SupplierPerformance(
    val period: com.businessempire.mbatycoon.core.domain.models.financial.Period,
    val onTimeDelivery: Double,
    val qualityScore: Double,
    val responsiveness: Double,
    val costVariance: Double,
    val overallScore: Double
)

data class SupplierContact(
    val primaryContact: String,
    val email: String,
    val phone: String,
    val address: String
)

data class PurchaseOrder(
    val id: String,
    val supplierId: String,
    val items: List<PurchaseOrderItem>,
    val orderDate: LocalDateTime,
    val requiredDate: LocalDateTime,
    val status: PurchaseOrderStatus,
    val totalValue: BigDecimal,
    val paymentTerms: PaymentTerms,
    val shippingTerms: ShippingTerms,
    val receivedDate: LocalDateTime?,
    val qualityInspection: QualityInspection?
)

data class PurchaseOrderItem(
    val itemId: String,
    val quantity: Int,
    val unitPrice: BigDecimal,
    val totalPrice: BigDecimal,
    val receivedQuantity: Int,
    val rejectedQuantity: Int,
    val qualityNotes: String?
)

enum class PurchaseOrderStatus {
    DRAFT, SUBMITTED, CONFIRMED, SHIPPED, RECEIVED, INSPECTED, CLOSED, CANCELLED
}

data class ShippingTerms(
    val method: ShippingMethod,
    val carrier: String,
    val cost: BigDecimal,
    val insurance: Boolean,
    val trackingNumber: String?
)

enum class ShippingMethod {
    GROUND, AIR, SEA, EXPRESS, LOCAL_PICKUP
}

// Quality Control Models
data class QualityCheck(
    val id: String,
    val type: QualityCheckType,
    val itemId: String,
    val batchId: String,
    val performedBy: String,
    val timestamp: LocalDateTime,
    val status: QualityStatus,
    val results: List<QualityMeasurement>,
    val defectsFound: List<Defect>,
    val notes: String
)

enum class QualityCheckType {
    INCOMING, IN_PROCESS, FINAL, AUDIT, CUSTOMER_RETURN
}

enum class QualityStatus {
    PASS, FAIL, PENDING, CONDitionally_ACCEPTED
}

data class QualityMeasurement(
    val parameter: String,
    val value: Double,
    val unit: String,
    val specification: Specification,
    val result: MeasurementResult
)

data class Specification(
    val lowerLimit: Double,
    val upperLimit: Double,
    val target: Double,
    val tolerance: Double
)

enum class MeasurementResult {
    WITHIN_SPEC, OUT_OF_SPEC_HIGH, OUT_OF_SPEC_LOW, MARGINAL
}

data class Defect(
    val type: DefectType,
    val severity: DefectSeverity,
    val quantity: Int,
    val description: String,
    val correctiveAction: String
)

enum class DefectType {
    DIMENSIONAL, FUNCTIONAL, COSMETIC, MATERIAL, PACKAGING, DOCUMENTATION
}

enum class DefectSeverity {
    CRITICAL, MAJOR, MINOR, COSMETIC
}

data class QualityInspection(
    val id: String,
    val type: InspectionType,
    val scope: InspectionScope,
    val sampleSize: Int,
    val acceptanceCriteria: AcceptanceCriteria,
    val results: InspectionResults,
    val performedBy: String,
    val timestamp: LocalDateTime
)

enum class InspectionType {
    ATTRIBUTE, VARIABLE, SKIP_LOT
}

enum class InspectionScope {
    NORMAL, REDUCED, TIGHTENED
}

data class AcceptanceCriteria(
    val acceptableQualityLevel: Double, // AQL
    val lotSize: Int,
    val sampleSize: Int
)

data class InspectionResults(
    val defectsFound: Int,
    val defectiveUnits: Int,
    val acceptanceNumber: Int,
    val rejectionNumber: Int,
    val result: InspectionResult
)

enum class InspectionResult {
    ACCEPT, REJECT, CONTINUE_INSPECTION
}

// Operations Analytics Models
data class OperationsMetrics(
    val period: com.businessempire.mbatycoon.core.domain.models.financial.Period,
    val productionMetrics: ProductionMetrics,
    val inventoryMetrics: InventoryMetrics,
    val supplyChainMetrics: SupplyChainMetrics,
    val qualityMetrics: QualityMetrics,
    val costMetrics: CostMetrics,
    val efficiencyMetrics: EfficiencyMetrics
)

data class ProductionMetrics(
    val totalUnitsProduced: Int,
    val capacityUtilization: Double,
    val overallEquipmentEffectiveness: Double,
    val productionEfficiency: Double,
    val defectRate: Double,
    val onTimeDelivery: Double,
    val cycleTime: Double, // minutes
    val throughput: Double, // units per hour
    val changeoverTime: Double // minutes
)

data class InventoryMetrics(
    val inventoryTurnoverRatio: Double,
    val daysOfInventory: Double,
    val stockoutRate: Double,
    val carryingCost: BigDecimal,
    val orderingCost: BigDecimal,
    val stockoutCost: BigDecimal,
    val inventoryAccuracy: Double,
    val obsoleteInventory: BigDecimal
)

data class SupplyChainMetrics(
    val supplierReliability: Double,
    val leadTime: Double,
    val onTimeDelivery: Double,
    val orderFulfillmentRate: Double,
    val supplyChainResilience: Double,
    val transportationCost: BigDecimal,
    val warehousingCost: BigDecimal,
    val totalSupplyChainCost: BigDecimal
)

data class QualityMetrics(
    val overallQualityScore: Double,
    val defectRate: Double,
    val returnRate: Double,
    val warrantyClaims: Double,
    val customerSatisfaction: Double,
    val firstPassYield: Double,
    val rolledThroughputYield: Double,
    val costOfQuality: BigDecimal
)

data class CostMetrics(
    val costPerUnit: BigDecimal,
    val laborCostPerUnit: BigDecimal,
    val materialCostPerUnit: BigDecimal,
    val overheadCostPerUnit: BigDecimal,
    val qualityCostPerUnit: BigDecimal,
    val totalOperatingCost: BigDecimal,
    val costVariance: Double
)

data class EfficiencyMetrics(
    val resourceUtilization: Double,
    val laborProductivity: Double,
    val equipmentUtilization: Double,
    val processEfficiency: Double,
    val wasteReduction: Double,
    val energyEfficiency: Double,
    val sustainabilityScore: Double
)

// Facility Management Models
data class Facility(
    val id: String,
    val name: String,
    val type: FacilityType,
    val location: String,
    val size: Double, // square meters
    val capacity: Int, // units
    val equipment: List<Equipment>,
    val zones: List<FacilityZone>,
    val utilities: FacilityUtilities,
    val maintenanceSchedule: MaintenanceSchedule,
    val operatingCost: BigDecimal,
    val lastInspection: LocalDateTime,
    val complianceStatus: ComplianceStatus
)

enum class FacilityType {
    PRODUCTION_FACILITY, WAREHOUSE, DISTRIBUTION_CENTER, R_AND_D_LAB, OFFICE
}

data class FacilityZone(
    val id: String,
    val name: String,
    val type: ZoneType,
    val size: Double,
    val capacity: Int,
    val equipment: List<String>, // equipment IDs
    val temperature: Double,
    val humidity: Double,
    val cleanliness: Double
)

enum class ZoneType {
    PRODUCTION, STORAGE, QUALITY_CONTROL, PACKAGING, SHIPPING, RECEIVING
}

data class FacilityUtilities(
    val electricity: UtilityConsumption,
    val water: UtilityConsumption,
    val gas: UtilityConsumption,
    val compressedAir: UtilityConsumption,
    val hvac: UtilityConsumption
)

data class UtilityConsumption(
    val monthlyUsage: Double,
    val costPerUnit: BigDecimal,
    val efficiency: Double,
    val sustainability: Double
)

enum class ComplianceStatus {
    COMPLIANT, MINOR_ISSUES, MAJOR_ISSUES, NON_COMPLIANT, UNDER_REVIEW
}

// Lean Operations Models
data class LeanInitiative(
    val id: String,
    val name: String,
    val type: LeanType,
    val status: InitiativeStatus,
    val startDate: LocalDateTime,
    val targetCompletion: LocalDateTime,
    val budget: BigDecimal,
    val expectedSavings: BigDecimal,
    val actualSavings: BigDecimal,
    val metrics: List<LeanMetric>,
    val responsiblePerson: String,
    val description: String
)

enum class LeanType {
    VALUE_STREAM_MAPPING, KANBAN, JUST_IN_TIME, KAIZEN, FIVE_S, SIX_SIGMA,
    TOTAL_PRODUCTIVE_MAINTENANCE, STANDARD_WORK, CONTINUOUS_IMPROVEMENT
}

enum class InitiativeStatus {
    PLANNED, IN_PROGRESS, COMPLETED, CANCELLED, ON_HOLD
}

data class LeanMetric(
    val name: String,
    val baseline: Double,
    val target: Double,
    val current: Double,
    val unit: String,
    val improvement: Double
)

data class ValueStreamMap(
    val id: String,
    val processName: String,
    val steps: List<ProcessStep>,
    val totalValueAddTime: Double,
    val totalLeadTime: Double,
    val efficiency: Double,
    val wasteIdentified: List<WasteType>,
    val improvementOpportunities: List<String>
)

data class ProcessStep(
    val id: String,
    val name: String,
    val type: StepType,
    val processingTime: Double,
    val waitTime: Double,
    val valueAddTime: Double,
    val cost: BigDecimal,
    val defects: Int
)

enum class StepType {
    VALUE_ADDING, NON_VALUE_ADDING, NECESSARY_NON_VALUE_ADDING
}

enum class WasteType {
    DEFECTS, OVERPRODUCTION, WAITING, TRANSPORTATION, INVENTORY, MOTION, OVER_PROCESSING
}