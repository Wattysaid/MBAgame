package com.businessempire.mbatycoon.game.engine

import com.businessempire.mbatycoon.core.domain.models.financial.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import com.ionspin.kotlin.bignum.decimal.RoundingMode
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow
import kotlin.random.Random

@Singleton
class InvestmentCalculator @Inject constructor(
    private val financialCalculator: FinancialCalculator
) {

    private val decimalMode = DecimalMode(
        decimalPrecision = 4,
        roundingMode = RoundingMode.ROUND_HALF_UP
    )

    fun analyzeInvestment(project: InvestmentProject): InvestmentAnalysis {
        val cashFlows = project.expectedCashFlows.map { it.amount }

        // Calculate NPV
        val npv = financialCalculator.calculateNPV(
            project.initialInvestment,
            cashFlows,
            project.requiredReturn
        )

        // Calculate IRR
        val irr = financialCalculator.calculateIRR(
            project.initialInvestment,
            cashFlows
        )

        // Calculate Payback Period
        val paybackPeriod = financialCalculator.calculatePaybackPeriod(
            project.initialInvestment,
            cashFlows
        )

        // Calculate Profitability Index
        val pvOfCashFlows = cashFlows.mapIndexed { index, cf ->
            cf.divide(
                BigDecimal.fromDouble((1 + project.requiredReturn).pow(index + 1)),
                decimalMode
            )
        }.reduceOrNull { acc, value -> acc + value } ?: BigDecimal.ZERO

        val profitabilityIndex = if (project.initialInvestment > BigDecimal.ZERO) {
            pvOfCashFlows.divide(project.initialInvestment, decimalMode).toDouble()
        } else 0.0

        // Calculate Modified IRR (MIRR)
        val modifiedIrr = calculateMIRR(
            project.initialInvestment,
            cashFlows,
            project.requiredReturn,
            project.requiredReturn // reinvestment rate
        )

        // Perform sensitivity analysis
        val sensitivityAnalysis = performSensitivityAnalysis(
            project.initialInvestment,
            project.expectedCashFlows,
            project.requiredReturn
        )

        // Generate recommendation
        val recommendation = generateRecommendation(
            npv, irr, paybackPeriod, profitabilityIndex,
            project.riskLevel, project.requiredReturn
        )

        return InvestmentAnalysis(
            project = project,
            npv = npv,
            irr = irr,
            paybackPeriod = paybackPeriod,
            profitabilityIndex = profitabilityIndex,
            modifiedIrr = modifiedIrr,
            sensitivityAnalysis = sensitivityAnalysis,
            recommendation = recommendation
        )
    }

    private fun calculateMIRR(
        initialInvestment: BigDecimal,
        cashFlows: List<BigDecimal>,
        financeRate: Double,
        reinvestmentRate: Double
    ): Double {
        val n = cashFlows.size

        // Calculate future value of positive cash flows
        val fvPositive = cashFlows.mapIndexed { index, cf ->
            if (cf > BigDecimal.ZERO) {
                cf.multiply(
                    BigDecimal.fromDouble((1 + reinvestmentRate).pow(n - index - 1))
                )
            } else {
                BigDecimal.ZERO
            }
        }.reduceOrNull { acc, value -> acc + value } ?: BigDecimal.ZERO

        // Calculate present value of negative cash flows
        val pvNegative = initialInvestment + cashFlows.mapIndexed { index, cf ->
            if (cf < BigDecimal.ZERO) {
                cf.divide(
                    BigDecimal.fromDouble((1 + financeRate).pow(index + 1)),
                    decimalMode
                )
            } else {
                BigDecimal.ZERO
            }
        }.reduceOrNull { acc, value -> acc + value } ?: BigDecimal.ZERO

        // MIRR = (FV of positive flows / PV of negative flows)^(1/n) - 1
        return if (pvNegative.abs() > BigDecimal.ZERO) {
            (fvPositive.divide(pvNegative.abs(), decimalMode).toDouble()
                .pow(1.0 / n) - 1) * 100
        } else 0.0
    }

    private fun performSensitivityAnalysis(
        initialInvestment: BigDecimal,
        cashFlows: List<CashFlow>,
        baseRate: Double
    ): SensitivityAnalysis {
        // Test NPV at various discount rates
        val rates = listOf(0.05, 0.08, 0.10, 0.12, 0.15, 0.20)
        val npvAtVariousRates = rates.associateWith { rate ->
            financialCalculator.calculateNPV(
                initialInvestment,
                cashFlows.map { it.amount },
                rate
            )
        }

        // Calculate worst and best case scenarios
        val worstCase = cashFlows.map {
            it.amount.multiply(BigDecimal("0.7")) // 30% reduction
        }
        val worstCaseNpv = financialCalculator.calculateNPV(
            initialInvestment, worstCase, baseRate
        )

        val bestCase = cashFlows.map {
            it.amount.multiply(BigDecimal("1.3")) // 30% increase
        }
        val bestCaseNpv = financialCalculator.calculateNPV(
            initialInvestment, bestCase, baseRate
        )

        // Expected value considering probabilities
        val expectedCashFlows = cashFlows.map {
            it.amount.multiply(BigDecimal.fromDouble(it.probability))
        }
        val expectedNpv = financialCalculator.calculateNPV(
            initialInvestment, expectedCashFlows, baseRate
        )

        // Risk-adjusted NPV (considering risk level)
        val riskAdjustment = when (Random.nextInt(1, 101)) { // Simulate risk
            in 1..20 -> 0.9  // Low risk
            in 21..60 -> 0.8 // Medium risk
            in 61..85 -> 0.7 // High risk
            else -> 0.6      // Very high risk
        }
        val riskAdjustedNpv = expectedNpv.multiply(BigDecimal.fromDouble(riskAdjustment))

        // Find break-even discount rate (where NPV = 0)
        val breakEvenRate = findBreakEvenRate(
            initialInvestment,
            cashFlows.map { it.amount }
        )

        return SensitivityAnalysis(
            npvAtVariousRates = npvAtVariousRates,
            breakEvenDiscountRate = breakEvenRate,
            worstCaseNpv = worstCaseNpv,
            bestCaseNpv = bestCaseNpv,
            expectedNpv = expectedNpv,
            riskAdjustedNpv = riskAdjustedNpv
        )
    }

    private fun findBreakEvenRate(
        initialInvestment: BigDecimal,
        cashFlows: List<BigDecimal>
    ): Double {
        // Simple binary search for break-even rate
        var low = 0.0
        var high = 1.0
        var mid = 0.5

        for (i in 0 until 50) { // Max 50 iterations
            val npv = financialCalculator.calculateNPV(initialInvestment, cashFlows, mid)
            if (npv > BigDecimal.ZERO) {
                low = mid
            } else {
                high = mid
            }
            mid = (low + high) / 2
        }

        return mid * 100 // Return as percentage
    }

    private fun generateRecommendation(
        npv: BigDecimal,
        irr: Double,
        paybackPeriod: Double,
        profitabilityIndex: Double,
        riskLevel: RiskLevel,
        requiredReturn: Double
    ): InvestmentRecommendation {
        val shouldInvest = npv > BigDecimal.ZERO &&
                           irr > requiredReturn * 100 &&
                           profitabilityIndex > 1.0

        val confidence = calculateConfidence(
            npv, irr, paybackPeriod, profitabilityIndex, riskLevel
        )

        val reasoning = buildReasoning(
            npv, irr, paybackPeriod, profitabilityIndex, requiredReturn
        )

        val risks = identifyRisks(riskLevel, irr, paybackPeriod)
        val alternatives = suggestAlternatives(npv, riskLevel)

        val keyMetrics = mapOf(
            "NPV" to formatCurrency(npv),
            "IRR" to "${irr.format(2)}%",
            "Payback Period" to "${paybackPeriod.format(1)} years",
            "Profitability Index" to profitabilityIndex.format(2),
            "Risk Level" to riskLevel.name
        )

        return InvestmentRecommendation(
            shouldInvest = shouldInvest,
            confidence = confidence,
            reasoning = reasoning,
            risks = risks,
            alternatives = alternatives,
            keyMetrics = keyMetrics
        )
    }

    private fun calculateConfidence(
        npv: BigDecimal,
        irr: Double,
        paybackPeriod: Double,
        profitabilityIndex: Double,
        riskLevel: RiskLevel
    ): Double {
        var confidence = 0.5 // Base confidence

        // NPV factor
        if (npv > BigDecimal(10000)) confidence += 0.2
        else if (npv > BigDecimal(1000)) confidence += 0.1
        else if (npv < BigDecimal.ZERO) confidence -= 0.3

        // IRR factor
        if (irr > 20) confidence += 0.15
        else if (irr > 10) confidence += 0.1
        else if (irr < 5) confidence -= 0.2

        // Payback factor
        if (paybackPeriod < 2) confidence += 0.1
        else if (paybackPeriod > 5) confidence -= 0.1

        // Profitability index factor
        if (profitabilityIndex > 1.5) confidence += 0.15
        else if (profitabilityIndex > 1.2) confidence += 0.1
        else if (profitabilityIndex < 1.0) confidence -= 0.2

        // Risk adjustment
        confidence *= when (riskLevel) {
            RiskLevel.LOW -> 1.1
            RiskLevel.MEDIUM -> 1.0
            RiskLevel.HIGH -> 0.9
            RiskLevel.VERY_HIGH -> 0.8
        }

        return confidence.coerceIn(0.0, 1.0)
    }

    private fun buildReasoning(
        npv: BigDecimal,
        irr: Double,
        paybackPeriod: Double,
        profitabilityIndex: Double,
        requiredReturn: Double
    ): String {
        return buildString {
            append("Investment Analysis: ")
            if (npv > BigDecimal.ZERO) {
                append("Positive NPV of ${formatCurrency(npv)} indicates value creation. ")
            } else {
                append("Negative NPV of ${formatCurrency(npv)} suggests value destruction. ")
            }

            if (irr > requiredReturn * 100) {
                append("IRR of ${irr.format(2)}% exceeds required return of ${(requiredReturn * 100).format(2)}%. ")
            } else {
                append("IRR of ${irr.format(2)}% is below required return. ")
            }

            append("Payback period is ${paybackPeriod.format(1)} years. ")

            if (profitabilityIndex > 1.2) {
                append("Strong profitability index of ${profitabilityIndex.format(2)}.")
            } else if (profitabilityIndex > 1.0) {
                append("Acceptable profitability index of ${profitabilityIndex.format(2)}.")
            } else {
                append("Poor profitability index of ${profitabilityIndex.format(2)}.")
            }
        }
    }

    private fun identifyRisks(riskLevel: RiskLevel, irr: Double, paybackPeriod: Double): List<String> {
        val risks = mutableListOf<String>()

        when (riskLevel) {
            RiskLevel.HIGH, RiskLevel.VERY_HIGH -> {
                risks.add("High project risk may lead to cost overruns")
                risks.add("Market conditions could negatively impact returns")
            }
            else -> {}
        }

        if (irr < 10) {
            risks.add("Low IRR indicates potential for better investment opportunities")
        }

        if (paybackPeriod > 4) {
            risks.add("Long payback period increases exposure to market changes")
        }

        if (risks.isEmpty()) {
            risks.add("Standard business risks apply")
        }

        return risks
    }

    private fun suggestAlternatives(npv: BigDecimal, riskLevel: RiskLevel): List<String> {
        val alternatives = mutableListOf<String>()

        if (npv < BigDecimal.ZERO) {
            alternatives.add("Consider alternative investments with positive NPV")
            alternatives.add("Reevaluate project costs and revenue projections")
        }

        when (riskLevel) {
            RiskLevel.HIGH, RiskLevel.VERY_HIGH -> {
                alternatives.add("Consider lower-risk investment options")
                alternatives.add("Implement risk mitigation strategies")
            }
            else -> {}
        }

        alternatives.add("Consult with financial advisors")
        alternatives.add("Conduct further market research")

        return alternatives
    }

    private fun formatCurrency(amount: BigDecimal): String {
        return "$${amount.toString()}"
    }

    private fun Double.format(decimals: Int): String {
        return "%.${decimals}f".format(this)
    }
}