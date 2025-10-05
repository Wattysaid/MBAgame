package com.businessempire.mbatycoon.game.engine.operations

import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt
import kotlin.random.Random

@Singleton
class QualityControlSystem @Inject constructor() {

    fun performQualityInspection(
        itemId: String,
        batchId: String,
        inspectionType: InspectionType,
        sampleSize: Int,
        acceptanceCriteria: AcceptanceCriteria,
        inspector: String
    ): QualityInspection {
        // Generate inspection results
        val results = performSamplingInspection(sampleSize, acceptanceCriteria)

        return QualityInspection(
            id = "qi_${System.currentTimeMillis()}",
            type = inspectionType,
            scope = determineInspectionScope(results, acceptanceCriteria),
            sampleSize = sampleSize,
            acceptanceCriteria = acceptanceCriteria,
            results = results,
            performedBy = inspector,
            timestamp = LocalDateTime.now()
        )
    }

    fun calculateQualityMetrics(
        inspections: List<QualityInspection>,
        productionData: List<ProductionOrder>,
        timePeriod: com.businessempire.mbatycoon.core.domain.models.financial.Period
    ): QualityMetrics {
        val periodInspections = filterInspectionsByPeriod(inspections, timePeriod)
        val periodProduction = filterProductionByPeriod(productionData, timePeriod)

        // Overall quality score (weighted average of various metrics)
        val defectRate = calculateDefectRate(periodProduction)
        val inspectionPassRate = calculateInspectionPassRate(periodInspections)
        val customerReturnRate = 0.015 // Placeholder - would come from customer data
        val warrantyClaimRate = 0.005 // Placeholder

        val overallQualityScore = (
            (1 - defectRate) * 0.4 +
            inspectionPassRate * 0.3 +
            (1 - customerReturnRate) * 0.2 +
            (1 - warrantyClaimRate) * 0.1
        )

        // Cost of quality
        val preventionCost = BigDecimal(50000) // Training, planning, etc.
        val appraisalCost = BigDecimal(30000) // Inspection, testing
        val internalFailureCost = BigDecimal(20000) // Scrap, rework
        val externalFailureCost = BigDecimal(15000) // Returns, warranty

        val costOfQuality = preventionCost + appraisalCost + internalFailureCost + externalFailureCost

        // Advanced metrics
        val firstPassYield = calculateFirstPassYield(periodProduction)
        val rolledThroughputYield = calculateRolledThroughputYield(periodProduction)
        val processCapabilityIndex = calculateProcessCapability(periodInspections)

        return QualityMetrics(
            overallQualityScore = overallQualityScore,
            defectRate = defectRate,
            returnRate = customerReturnRate,
            warrantyClaims = warrantyClaimRate,
            customerSatisfaction = 0.85, // Placeholder
            firstPassYield = firstPassYield,
            rolledThroughputYield = rolledThroughputYield,
            costOfQuality = costOfQuality
        )
    }

    fun implementSixSigmaProject(
        processName: String,
        currentDefectRate: Double,
        targetDefectRate: Double,
        projectLeader: String,
        budget: BigDecimal
    ): SixSigmaProject {
        val dmaicPhases = listOf(
            DMAICPhase("Define", "Define problem and goals", 0.1, LocalDateTime.now()),
            DMAICPhase("Measure", "Measure current performance", 0.2, LocalDateTime.now().plus(30 * 24 * 60 * 60 * 1000L)),
            DMAICPhase("Analyze", "Analyze root causes", 0.3, LocalDateTime.now().plus(60 * 24 * 60 * 60 * 1000L)),
            DMAICPhase("Improve", "Implement improvements", 0.3, LocalDateTime.now().plus(90 * 24 * 60 * 60 * 1000L)),
            DMAICPhase("Control", "Control the process", 0.1, LocalDateTime.now().plus(120 * 24 * 60 * 60 * 1000L))
        )

        val expectedImprovement = calculateExpectedImprovement(currentDefectRate, targetDefectRate)
        val estimatedSavings = BigDecimal(100000) * BigDecimal(expectedImprovement) // Simplified

        return SixSigmaProject(
            id = "6s_${System.currentTimeMillis()}",
            processName = processName,
            currentSigmaLevel = calculateSigmaLevel(currentDefectRate),
            targetSigmaLevel = calculateSigmaLevel(targetDefectRate),
            dmaicPhases = dmaicPhases,
            currentPhase = "Define",
            projectLeader = projectLeader,
            budget = budget,
            spent = BigDecimal.ZERO,
            expectedSavings = estimatedSavings,
            actualSavings = BigDecimal.ZERO,
            startDate = LocalDateTime.now(),
            targetCompletionDate = LocalDateTime.now().plus(120 * 24 * 60 * 60 * 1000L),
            status = ProjectStatus.PLANNING
        )
    }

    fun performRootCauseAnalysis(
        defectType: DefectType,
        defectData: List<DefectData>,
        analysisMethod: RootCauseMethod = RootCauseMethod.FISHBONE
    ): RootCauseAnalysis {
        val causes = when (analysisMethod) {
            RootCauseMethod.FISHBONE -> performFishboneAnalysis(defectType, defectData)
            RootCauseMethod.FIVE_WHY -> performFiveWhyAnalysis(defectData)
            RootCauseMethod.FMEA -> performFMEAAnalysis(defectData)
        }

        val mostLikelyCause = causes.maxByOrNull { it.probability }
        val recommendedActions = generateCorrectiveActions(mostLikelyCause, defectType)

        return RootCauseAnalysis(
            defectType = defectType,
            method = analysisMethod,
            potentialCauses = causes,
            mostLikelyCause = mostLikelyCause,
            recommendedActions = recommendedActions,
            confidence = calculateAnalysisConfidence(causes),
            performedAt = LocalDateTime.now()
        )
    }

    fun implementStatisticalProcessControl(
        processName: String,
        measurements: List<ProcessMeasurement>,
        controlLimits: ControlLimits? = null
    ): SPCResult {
        val values = measurements.map { it.value }
        val mean = values.average()
        val stdDev = calculateStandardDeviation(values, mean)

        val calculatedLimits = controlLimits ?: ControlLimits(
            upperControlLimit = mean + 3 * stdDev,
            lowerControlLimit = mean - 3 * stdDev,
            upperWarningLimit = mean + 2 * stdDev,
            lowerWarningLimit = mean - 2 * stdDev,
            centerLine = mean
        )

        // Check for out-of-control points
        val outOfControlPoints = measurements.filter { measurement ->
            measurement.value > calculatedLimits.upperControlLimit ||
            measurement.value < calculatedLimits.lowerControlLimit
        }

        val controlStatus = if (outOfControlPoints.isEmpty()) {
            ControlStatus.IN_CONTROL
        } else if (outOfControlPoints.size > measurements.size * 0.1) {
            ControlStatus.OUT_OF_CONTROL
        } else {
            ControlStatus.WARNING
        }

        val capabilityIndices = calculateCapabilityIndices(values, calculatedLimits)

        return SPCResult(
            processName = processName,
            measurements = measurements,
            controlLimits = calculatedLimits,
            controlStatus = controlStatus,
            outOfControlPoints = outOfControlPoints.size,
            capabilityIndices = capabilityIndices,
            recommendations = generateSPCRecommendations(controlStatus, capabilityIndices),
            analyzedAt = LocalDateTime.now()
        )
    }

    fun optimizeQualityControlPlan(
        currentPlan: QualityControlPlan,
        defectHistory: List<DefectData>,
        costConstraints: BigDecimal
    ): QualityOptimizationResult {
        // Analyze defect patterns
        val defectPatterns = analyzeDefectPatterns(defectHistory)

        // Optimize sampling plans
        val optimizedSampling = optimizeSamplingPlans(currentPlan, defectPatterns)

        // Optimize inspection frequency
        val optimizedFrequency = optimizeInspectionFrequency(currentPlan, defectPatterns)

        // Calculate cost-benefit
        val currentCost = calculateQualityCost(currentPlan)
        val optimizedCost = calculateQualityCost(optimizedSampling)
        val costSavings = currentCost - optimizedCost

        // Calculate risk reduction
        val riskReduction = calculateRiskReduction(currentPlan, optimizedSampling, defectHistory)

        return QualityOptimizationResult(
            currentPlan = currentPlan,
            optimizedPlan = optimizedSampling,
            costSavings = costSavings,
            riskReduction = riskReduction,
            defectReduction = calculateDefectReduction(defectPatterns, optimizedFrequency),
            recommendations = generateQualityOptimizationRecommendations(
                optimizedSampling, optimizedFrequency, costSavings
            ),
            implementationCost = BigDecimal(15000),
            paybackPeriod = 6 // months
        )
    }

    private fun performSamplingInspection(
        sampleSize: Int,
        criteria: AcceptanceCriteria
    ): InspectionResults {
        // Simulate inspection results
        val defectiveUnits = (0..sampleSize).random()
        val defectsFound = defectiveUnits + (0..2).random() // Some additional minor defects

        val result = when {
            defectsFound <= criteria.acceptanceNumber -> InspectionResult.ACCEPT
            defectsFound >= criteria.rejectionNumber -> InspectionResult.REJECT
            else -> InspectionResult.CONTINUE_INSPECTION
        }

        return InspectionResults(
            defectsFound = defectsFound,
            defectiveUnits = defectiveUnits,
            acceptanceNumber = criteria.acceptanceNumber,
            rejectionNumber = criteria.rejectionNumber,
            result = result
        )
    }

    private fun determineInspectionScope(
        results: InspectionResults,
        criteria: AcceptanceCriteria
    ): InspectionScope {
        // Simplified scope determination
        return when (results.result) {
            InspectionResult.ACCEPT -> InspectionScope.REDUCED
            InspectionResult.REJECT -> InspectionScope.TIGHTENED
            InspectionResult.CONTINUE_INSPECTION -> InspectionScope.NORMAL
        }
    }

    private fun calculateDefectRate(productionData: List<ProductionOrder>): Double {
        if (productionData.isEmpty()) return 0.0

        val totalProduced = productionData.sumOf { it.actualQuantity }
        val totalDefects = productionData.sumOf { it.defectQuantity }

        return if (totalProduced > 0) totalDefects.toDouble() / totalProduced else 0.0
    }

    private fun calculateInspectionPassRate(inspections: List<QualityInspection>): Double {
        if (inspections.isEmpty()) return 0.0

        val passedInspections = inspections.count { it.results.result == InspectionResult.ACCEPT }
        return passedInspections.toDouble() / inspections.size
    }

    private fun calculateFirstPassYield(productionData: List<ProductionOrder>): Double {
        if (productionData.isEmpty()) return 0.0

        val totalOrders = productionData.size
        val firstPassOrders = productionData.count { it.defectQuantity == 0 }

        return firstPassOrders.toDouble() / totalOrders
    }

    private fun calculateRolledThroughputYield(productionData: List<ProductionOrder>): Double {
        if (productionData.isEmpty()) return 0.0

        // Simplified RTY calculation
        val yields = productionData.map { order ->
            if (order.actualQuantity > 0) {
                (order.actualQuantity - order.defectQuantity).toDouble() / order.actualQuantity
            } else 0.0
        }

        return yields.fold(1.0) { acc, yield -> acc * yield }
    }

    private fun calculateProcessCapability(inspections: List<QualityInspection>): Double {
        // Simplified Cp calculation
        if (inspections.isEmpty()) return 0.0

        val measurements = inspections.flatMap { it.results.defectsFound.toDouble() }
        if (measurements.size < 2) return 0.0

        val mean = measurements.average()
        val stdDev = calculateStandardDeviation(measurements, mean)

        // Assume spec limits of ±3 sigma from mean for demonstration
        val usl = mean + 3 * stdDev
        val lsl = mean - 3 * stdDev

        return if (stdDev > 0) (usl - lsl) / (6 * stdDev) else 0.0
    }

    private fun calculateSigmaLevel(defectRate: Double): Double {
        if (defectRate <= 0) return 6.0 // Maximum sigma level

        // Convert defect rate to sigma level using normal distribution
        val dpmo = defectRate * 1000000 // Defects per million opportunities
        return when {
            dpmo >= 308537 -> 1.0
            dpmo >= 66807 -> 2.0
            dpmo >= 6210 -> 3.0
            dpmo >= 233 -> 4.0
            dpmo >= 3.4 -> 5.0
            else -> 6.0
        }
    }

    private fun calculateExpectedImprovement(currentRate: Double, targetRate: Double): Double {
        return if (currentRate > 0) (currentRate - targetRate) / currentRate else 0.0
    }

    private fun performFishboneAnalysis(
        defectType: DefectType,
        defectData: List<DefectData>
    ): List<PotentialCause> {
        // Simplified fishbone analysis
        val causes = mutableListOf<PotentialCause>()

        // People causes
        causes.add(PotentialCause("Training", 0.3, "Insufficient operator training"))
        causes.add(PotentialCause("Fatigue", 0.2, "Worker fatigue from long shifts"))

        // Process causes
        causes.add(PotentialCause("Setup", 0.4, "Incorrect machine setup"))
        causes.add(PotentialCause("Parameters", 0.3, "Wrong process parameters"))

        // Materials causes
        causes.add(PotentialCause("Quality", 0.2, "Incoming material defects"))
        causes.add(PotentialCause("Storage", 0.1, "Improper material storage"))

        // Equipment causes
        causes.add(PotentialCause("Maintenance", 0.3, "Lack of preventive maintenance"))
        causes.add(PotentialCause("Calibration", 0.2, "Equipment not calibrated"))

        return causes.sortedByDescending { it.probability }
    }

    private fun performFiveWhyAnalysis(defectData: List<DefectData>): List<PotentialCause> {
        // Simplified 5-why analysis
        return listOf(
            PotentialCause("Root Cause 1", 0.6, "Primary root cause identified"),
            PotentialCause("Root Cause 2", 0.3, "Secondary contributing factor"),
            PotentialCause("Root Cause 3", 0.1, "Minor contributing factor")
        )
    }

    private fun performFMEAAnalysis(defectData: List<DefectData>): List<PotentialCause> {
        // Simplified FMEA
        return listOf(
            PotentialCause("High RPN Item", 0.5, "Failure mode with high Risk Priority Number"),
            PotentialCause("Medium RPN Item", 0.3, "Moderate risk failure mode"),
            PotentialCause("Low RPN Item", 0.2, "Low risk failure mode")
        )
    }

    private fun generateCorrectiveActions(
        cause: PotentialCause?,
        defectType: DefectType
    ): List<String> {
        if (cause == null) return emptyList()

        return when (cause.category) {
            "Training" -> listOf(
                "Implement comprehensive training program",
                "Cross-train operators on multiple processes",
                "Regular skill assessments"
            )
            "Setup" -> listOf(
                "Standardize setup procedures",
                "Implement setup checklists",
                "Train setup specialists"
            )
            "Maintenance" -> listOf(
                "Implement preventive maintenance schedule",
                "Train maintenance technicians",
                "Spare parts inventory management"
            )
            else -> listOf(
                "Investigate further",
                "Implement monitoring system",
                "Review process controls"
            )
        }
    }

    private fun calculateAnalysisConfidence(causes: List<PotentialCause>): Double {
        // Confidence based on number of causes and their probability distribution
        val topCauseProbability = causes.firstOrNull()?.probability ?: 0.0
        val causeSpread = causes.size.toDouble() / 10.0 // Normalized

        return minOf(0.95, topCauseProbability + causeSpread)
    }

    private fun calculateStandardDeviation(values: List<Double>, mean: Double): Double {
        val variance = values.map { (it - mean) * (it - mean) }.average()
        return sqrt(variance)
    }

    private fun calculateCapabilityIndices(
        values: List<Double>,
        limits: ControlLimits
    ): CapabilityIndices {
        val mean = values.average()
        val stdDev = calculateStandardDeviation(values, mean)

        // Assume specification limits are at control limits for demonstration
        val usl = limits.upperControlLimit
        val lsl = limits.lowerControlLimit

        val cp = if (stdDev > 0) (usl - lsl) / (6 * stdDev) else 0.0
        val cpk = if (stdDev > 0) {
            val cpu = (usl - mean) / (3 * stdDev)
            val cpl = (mean - lsl) / (3 * stdDev)
            minOf(cpu, cpl)
        } else 0.0

        return CapabilityIndices(cp = cp, cpk = cpk, cr = cp - cpk)
    }

    private fun generateSPCRecommendations(
        status: ControlStatus,
        capability: CapabilityIndices
    ): List<String> {
        val recommendations = mutableListOf<String>()

        when (status) {
            ControlStatus.OUT_OF_CONTROL -> {
                recommendations.add("Investigate special causes immediately")
                recommendations.add("Stop production until root cause is identified")
                recommendations.add("Review and update control procedures")
            }
            ControlStatus.WARNING -> {
                recommendations.add("Monitor process closely")
                recommendations.add("Investigate potential causes")
                recommendations.add("Consider process adjustments")
            }
            ControlStatus.IN_CONTROL -> {
                recommendations.add("Continue monitoring as scheduled")
                if (capability.cp < 1.33) {
                    recommendations.add("Consider process improvement to increase capability")
                }
            }
        }

        return recommendations
    }

    private fun analyzeDefectPatterns(defectData: List<DefectData>): DefectPatterns {
        // Simplified pattern analysis
        val defectTypes = defectData.groupBy { it.type }.mapValues { it.value.size }
        val mostCommonDefect = defectTypes.maxByOrNull { it.value }?.key ?: DefectType.DIMENSIONAL

        val temporalPatterns = defectData.groupBy { it.timestamp.dayOfMonth % 7 } // Weekly pattern
        val peakDay = temporalPatterns.maxByOrNull { it.value.size }?.key ?: 0

        return DefectPatterns(
            mostCommonDefect = mostCommonDefect,
            defectFrequency = defectTypes,
            temporalPatterns = temporalPatterns.mapValues { it.value.size },
            peakDefectDay = peakDay
        )
    }

    private fun optimizeSamplingPlans(
        currentPlan: QualityControlPlan,
        patterns: DefectPatterns
    ): QualityControlPlan {
        // Simplified optimization
        return currentPlan.copy(
            samplingFrequency = when {
                patterns.defectFrequency.values.average() > 10 -> SamplingFrequency.CONTINUOUS
                patterns.defectFrequency.values.average() > 5 -> SamplingFrequency.HOURLY
                else -> SamplingFrequency.DAILY
            }
        )
    }

    private fun optimizeInspectionFrequency(
        currentPlan: QualityControlPlan,
        patterns: DefectPatterns
    ): InspectionFrequency {
        return when {
            patterns.defectFrequency.values.average() > 15 -> InspectionFrequency.CONTINUOUS
            patterns.defectFrequency.values.average() > 8 -> InspectionFrequency.EVERY_LOT
            else -> InspectionFrequency.SAMPLE_BASED
        }
    }

    private fun calculateQualityCost(plan: QualityControlPlan): BigDecimal {
        // Simplified cost calculation
        return when (plan.samplingFrequency) {
            SamplingFrequency.CONTINUOUS -> BigDecimal(50000)
            SamplingFrequency.HOURLY -> BigDecimal(30000)
            SamplingFrequency.DAILY -> BigDecimal(15000)
            SamplingFrequency.WEEKLY -> BigDecimal(8000)
        }
    }

    private fun calculateRiskReduction(
        currentPlan: QualityControlPlan,
        optimizedPlan: QualityControlPlan,
        defectHistory: List<DefectData>
    ): Double {
        val currentCost = calculateQualityCost(currentPlan)
        val optimizedCost = calculateQualityCost(optimizedPlan)

        return if (currentCost > BigDecimal.ZERO) {
            (currentCost - optimizedCost).toDouble() / currentCost.toDouble()
        } else 0.0
    }

    private fun calculateDefectReduction(
        patterns: DefectPatterns,
        frequency: InspectionFrequency
    ): Double {
        // Simplified defect reduction calculation
        val baseReduction = when (frequency) {
            InspectionFrequency.CONTINUOUS -> 0.8
            InspectionFrequency.EVERY_LOT -> 0.6
            InspectionFrequency.SAMPLE_BASED -> 0.4
            InspectionFrequency.PERIODIC -> 0.2
        }

        return baseReduction * (patterns.defectFrequency.values.average() / 10.0)
    }

    private fun generateQualityOptimizationRecommendations(
        optimizedPlan: QualityControlPlan,
        frequency: InspectionFrequency,
        savings: BigDecimal
    ): List<String> {
        val recommendations = mutableListOf<String>()

        recommendations.add("Implement ${optimizedPlan.samplingFrequency} sampling")
        recommendations.add("Change inspection frequency to ${frequency}")
        recommendations.add("Expected annual savings: $${savings}")
        recommendations.add("Train inspectors on new procedures")
        recommendations.add("Monitor defect rates for first 3 months")

        return recommendations
    }

    private fun filterInspectionsByPeriod(
        inspections: List<QualityInspection>,
        period: com.businessempire.mbatycoon.core.domain.models.financial.Period
    ): List<QualityInspection> {
        // Simplified filtering
        return inspections
    }

    private fun filterProductionByPeriod(
        production: List<ProductionOrder>,
        period: com.businessempire.mbatycoon.core.domain.models.financial.Period
    ): List<ProductionOrder> {
        // Simplified filtering
        return production
    }
}

// Supporting data classes
data class DefectData(
    val type: DefectType,
    val severity: DefectSeverity,
    val timestamp: LocalDateTime,
    val quantity: Int,
    val description: String
)

data class PotentialCause(
    val category: String,
    val probability: Double,
    val description: String
)

enum class RootCauseMethod {
    FISHBONE, FIVE_WHY, FMEA
}

data class RootCauseAnalysis(
    val defectType: DefectType,
    val method: RootCauseMethod,
    val potentialCauses: List<PotentialCause>,
    val mostLikelyCause: PotentialCause?,
    val recommendedActions: List<String>,
    val confidence: Double,
    val performedAt: LocalDateTime
)

data class ProcessMeasurement(
    val value: Double,
    val timestamp: LocalDateTime,
    val operator: String
)

data class ControlLimits(
    val upperControlLimit: Double,
    val lowerControlLimit: Double,
    val upperWarningLimit: Double,
    val lowerWarningLimit: Double,
    val centerLine: Double
)

enum class ControlStatus {
    IN_CONTROL, WARNING, OUT_OF_CONTROL
}

data class CapabilityIndices(
    val cp: Double, // Process capability
    val cpk: Double, // Process capability index
    val cr: Double // Capability ratio
)

data class SPCResult(
    val processName: String,
    val measurements: List<ProcessMeasurement>,
    val controlLimits: ControlLimits,
    val controlStatus: ControlStatus,
    val outOfControlPoints: Int,
    val capabilityIndices: CapabilityIndices,
    val recommendations: List<String>,
    val analyzedAt: LocalDateTime
)

data class SixSigmaProject(
    val id: String,
    val processName: String,
    val currentSigmaLevel: Double,
    val targetSigmaLevel: Double,
    val dmaicPhases: List<DMAICPhase>,
    val currentPhase: String,
    val projectLeader: String,
    val budget: BigDecimal,
    val spent: BigDecimal,
    val expectedSavings: BigDecimal,
    val actualSavings: BigDecimal,
    val startDate: LocalDateTime,
    val targetCompletionDate: LocalDateTime,
    val status: ProjectStatus
)

data class DMAICPhase(
    val name: String,
    val description: String,
    val progress: Double,
    val completedAt: LocalDateTime?
)

enum class ProjectStatus {
    PLANNING, IN_PROGRESS, COMPLETED, CANCELLED, ON_HOLD
}

data class QualityControlPlan(
    val samplingFrequency: SamplingFrequency,
    val inspectionScope: InspectionScope,
    val acceptanceCriteria: AcceptanceCriteria
)

enum class SamplingFrequency {
    CONTINUOUS, HOURLY, DAILY, WEEKLY
}

enum class InspectionFrequency {
    CONTINUOUS, EVERY_LOT, SAMPLE_BASED, PERIODIC
}

data class DefectPatterns(
    val mostCommonDefect: DefectType,
    val defectFrequency: Map<DefectType, Int>,
    val temporalPatterns: Map<Int, Int>,
    val peakDefectDay: Int
)

data class QualityOptimizationResult(
    val currentPlan: QualityControlPlan,
    val optimizedPlan: QualityControlPlan,
    val costSavings: BigDecimal,
    val riskReduction: Double,
    val defectReduction: Double,
    val recommendations: List<String>,
    val implementationCost: BigDecimal,
    val paybackPeriod: Int
)