package com.businessempire.mbatycoon.game.engine.operations

import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.google.common.truth.Truth.assertThat
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import org.junit.Before
import org.junit.Test

class QualityControlSystemTest {

    private lateinit var system: QualityControlSystem

    @Before
    fun setup() {
        system = QualityControlSystem()
    }

    @Test
    fun `perform quality inspection with valid parameters returns inspection result`() {
        // Given
        val itemId = "item_1"
        val batchId = "batch_001"
        val sampleSize = 50
        val inspector = "Quality Inspector A"

        val criteria = AcceptanceCriteria(0.025, 1000, 80, 5, 10) // AQL 2.5%

        // When
        val inspection = system.performQualityInspection(
            itemId, batchId, InspectionType.VARIABLE, sampleSize, criteria, inspector
        )

        // Then
        assertThat(inspection).isNotNull()
        assertThat(inspection.id).isNotEmpty()
        assertThat(inspection.type).isEqualTo(InspectionType.VARIABLE)
        assertThat(inspection.sampleSize).isEqualTo(sampleSize)
        assertThat(inspection.performedBy).isEqualTo(inspector)
        assertThat(inspection.results.result).isAnyOf(InspectionResult.ACCEPT, InspectionResult.REJECT, InspectionResult.CONTINUE_INSPECTION)
    }

    @Test
    fun `implement Six Sigma project with valid parameters returns project details`() {
        // Given
        val processName = "Assembly Process"
        val currentDefectRate = 0.05 // 5%
        val targetDefectRate = 0.0001 // 0.01%
        val projectLeader = "Quality Manager"
        val budget = BigDecimal(50000)

        // When
        val project = system.implementSixSigmaProject(
            processName, currentDefectRate, targetDefectRate, projectLeader, budget
        )

        // Then
        assertThat(project).isNotNull()
        assertThat(project.processName).isEqualTo(processName)
        assertThat(project.currentDefectRate).isEqualTo(currentDefectRate)
        assertThat(project.targetDefectRate).isEqualTo(targetDefectRate)
        assertThat(project.projectLeader).isEqualTo(projectLeader)
        assertThat(project.budget).isEqualTo(budget)
        assertThat(project.expectedSavings).isGreaterThan(BigDecimal.ZERO)
        assertThat(project.timeline).isGreaterThan(0)
    }

    @Test
    fun `perform root cause analysis with defect data returns analysis results`() {
        // Given
        val defectType = DefectType.DIMENSIONAL
        val defectData = listOf(
            DefectData(LocalDateTime(2024, 9, 1, 0, 0), 15),
            DefectData(LocalDateTime(2024, 9, 15, 0, 0), 12),
            DefectData(LocalDateTime(2024, 10, 1, 0, 0), 18),
            DefectData(LocalDateTime(2024, 10, 15, 0, 0), 8)
        )

        // When
        val analysis = system.performRootCauseAnalysis(defectType, defectData)

        // Then
        assertThat(analysis).isNotNull()
        assertThat(analysis.defectType).isEqualTo(defectType)
        assertThat(analysis.primaryCause).isNotEmpty()
        assertThat(analysis.contributingFactors).isNotEmpty()
        assertThat(analysis.correctiveActions).isNotEmpty()
        assertThat(analysis.preventiveActions).isNotEmpty()
    }

    @Test
    fun `calculate quality metrics with inspection data returns valid metrics`() {
        // Given
        val inspections = listOf(
            QualityInspection(
                id = "qi_1",
                type = InspectionType.FINAL,
                scope = InspectionScope.NORMAL,
                sampleSize = 50,
                acceptanceCriteria = AcceptanceCriteria(0.025, 1000, 50, 5, 10),
                results = InspectionResults(2, 2, 5, 10, InspectionResult.ACCEPT),
                performedBy = "Inspector A",
                timestamp = LocalDateTime(2024, 10, 1, 14, 0)
            ),
            QualityInspection(
                id = "qi_2",
                type = InspectionType.IN_PROCESS,
                scope = InspectionScope.NORMAL,
                sampleSize = 30,
                acceptanceCriteria = AcceptanceCriteria(0.025, 1000, 30, 3, 6),
                results = InspectionResults(1, 1, 3, 6, InspectionResult.ACCEPT),
                performedBy = "Inspector B",
                timestamp = LocalDateTime(2024, 10, 2, 10, 0)
            )
        )

        val productionOrders = listOf(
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

        val period = com.businessempire.mbatycoon.core.domain.models.financial.Period(
            com.businessempire.mbatycoon.core.domain.models.financial.PeriodType.MONTHLY,
            2024, 10
        )

        // When
        val metrics = system.calculateQualityMetrics(inspections, productionOrders, period)

        // Then
        assertThat(metrics).isNotNull()
        assertThat(metrics.overallQualityScore).isGreaterThanOrEqualTo(0.0)
        assertThat(metrics.defectRate).isGreaterThanOrEqualTo(0.0)
        assertThat(metrics.returnRate).isGreaterThanOrEqualTo(0.0)
        assertThat(metrics.firstPassYield).isGreaterThanOrEqualTo(0.0)
        assertThat(metrics.costOfQuality).isGreaterThanOrEqualTo(BigDecimal.ZERO)
    }

    @Test
    fun `create control chart with measurement data returns control chart`() {
        // Given
        val measurements = listOf(
            QualityMeasurement(
                parameter = "Diameter",
                value = 10.0,
                unit = "mm",
                specification = Specification(9.5, 10.5, 10.0, 0.1),
                result = MeasurementResult.WITHIN_SPEC
            ),
            QualityMeasurement(
                parameter = "Diameter",
                value = 10.2,
                unit = "mm",
                specification = Specification(9.5, 10.5, 10.0, 0.1),
                result = MeasurementResult.WITHIN_SPEC
            ),
            QualityMeasurement(
                parameter = "Diameter",
                value = 9.8,
                unit = "mm",
                specification = Specification(9.5, 10.5, 10.0, 0.1),
                result = MeasurementResult.WITHIN_SPEC
            ),
            QualityMeasurement(
                parameter = "Diameter",
                value = 10.1,
                unit = "mm",
                specification = Specification(9.5, 10.5, 10.0, 0.1),
                result = MeasurementResult.WITHIN_SPEC
            ),
            QualityMeasurement(
                parameter = "Diameter",
                value = 9.9,
                unit = "mm",
                specification = Specification(9.5, 10.5, 10.0, 0.1),
                result = MeasurementResult.WITHIN_SPEC
            )
        )

        // When
        val controlChart = system.createControlChart("Diameter Control", measurements)

        // Then
        assertThat(controlChart).isNotNull()
        assertThat(controlChart.parameter).isEqualTo("Diameter Control")
        assertThat(controlChart.mean).isGreaterThan(0.0)
        assertThat(controlChart.upperControlLimit).isGreaterThan(controlChart.mean)
        assertThat(controlChart.lowerControlLimit).isLessThan(controlChart.mean)
        assertThat(controlChart.measurements).hasSize(5)
    }

    @Test
    fun `perform failure mode analysis with process steps returns FMEA results`() {
        // Given
        val processSteps = listOf(
            ProcessStep(
                id = "step_1",
                name = "Material Preparation",
                type = StepType.VALUE_ADDING,
                processingTime = 30.0,
                waitTime = 10.0,
                valueAddTime = 25.0,
                cost = BigDecimal(50),
                defects = 2
            ),
            ProcessStep(
                id = "step_2",
                name = "Assembly",
                type = StepType.VALUE_ADDING,
                processingTime = 45.0,
                waitTime = 5.0,
                valueAddTime = 40.0,
                cost = BigDecimal(75),
                defects = 3
            ),
            ProcessStep(
                id = "step_3",
                name = "Quality Check",
                type = StepType.NON_VALUE_ADDING,
                processingTime = 15.0,
                waitTime = 2.0,
                valueAddTime = 0.0,
                cost = BigDecimal(25),
                defects = 1
            )
        )

        // When
        val fmea = system.performFailureModeAnalysis("Assembly Process", processSteps)

        // Then
        assertThat(fmea).isNotNull()
        assertThat(fmea.processName).isEqualTo("Assembly Process")
        assertThat(fmea.failureModes).isNotEmpty()
        assertThat(fmea.riskPriorityNumbers).isNotEmpty()
        assertThat(fmea.recommendedActions).isNotEmpty()
    }

    @Test
    fun `calculate process capability with measurements returns capability indices`() {
        // Given
        val measurements = listOf(
            9.8, 10.0, 10.2, 9.9, 10.1, 9.7, 10.3, 10.0, 9.8, 10.2,
            10.1, 9.9, 10.0, 10.2, 9.8, 10.1, 9.9, 10.0, 10.2, 9.8
        )

        val specification = Specification(9.5, 10.5, 10.0, 0.1)

        // When
        val capability = system.calculateProcessCapability("Diameter", measurements, specification)

        // Then
        assertThat(capability).isNotNull()
        assertThat(capability.parameter).isEqualTo("Diameter")
        assertThat(capability.cp).isGreaterThan(0.0)
        assertThat(capability.cpk).isGreaterThan(0.0)
        assertThat(capability.processMean).isGreaterThan(0.0)
        assertThat(capability.processSigma).isGreaterThan(0.0)
        assertThat(capability.withinSpecPercent).isGreaterThan(0.0)
    }

    @Test
    fun `implement quality improvement initiative returns initiative details`() {
        // Given
        val initiativeType = QualityInitiativeType.ISO_9001_CERTIFICATION
        val budget = BigDecimal(12000)
        val timeline = 6 // months
        val responsiblePerson = "Quality Manager"

        // When
        val initiative = system.implementQualityImprovementInitiative(
            initiativeType, budget, timeline, responsiblePerson
        )

        // Then
        assertThat(initiative).isNotNull()
        assertThat(initiative.type).isEqualTo(initiativeType)
        assertThat(initiative.budget).isEqualTo(budget)
        assertThat(initiative.timeline).isEqualTo(timeline)
        assertThat(initiative.responsiblePerson).isEqualTo(responsiblePerson)
        assertThat(initiative.expectedBenefits).isNotEmpty()
        assertThat(initiative.successMetrics).isNotEmpty()
    }

    @Test
    fun `analyze quality costs with cost data returns cost breakdown`() {
        // Given
        val qualityCosts = QualityCosts(
            preventionCosts = BigDecimal(15000),
            appraisalCosts = BigDecimal(10000),
            internalFailureCosts = BigDecimal(25000),
            externalFailureCosts = BigDecimal(35000)
        )

        // When
        val analysis = system.analyzeQualityCosts(qualityCosts)

        // Then
        assertThat(analysis).isNotNull()
        assertThat(analysis.totalQualityCost).isEqualTo(BigDecimal(85000))
        assertThat(analysis.costBreakdown).hasSize(4)
        assertThat(analysis.costOfPoorQuality).isEqualTo(BigDecimal(60000))
        assertThat(analysis.costEfficiencyRatio).isGreaterThan(0.0)
        assertThat(analysis.recommendations).isNotEmpty()
    }
}