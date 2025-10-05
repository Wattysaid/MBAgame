package com.businessempire.mbatycoon.features.finance.domain.calculators

import com.businessempire.mbatycoon.features.finance.domain.models.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import com.ionspin.kotlin.bignum.decimal.RoundingMode
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow

@Singleton
class InvestmentCalculator @Inject constructor() {

    private val decimalMode = DecimalMode(
        decimalPrecision = 4,
        roundingMode = RoundingMode.ROUND_HALF_UP
    )

    fun analyzeInvestment(project: InvestmentProject): InvestmentAnalysis {
        val cashFlows = project.expectedCashFlows.map { it.amount }

        // Calculate NPV
        val npv = calculateNPV(
            project.initialInvestment,
            cashFlows,
            project.requiredReturn
        )

        // Calculate IRR
        val irr = calculateIRR(
            project.initialInvestment,
            cashFlows
        )

        // Calculate Payback Period
        val paybackPeriod = calculatePaybackPeriod(
            project.initialInvestment,
            cashFlows
        )

        // Calculate Profitability Index
        val pvOfCashFlows = cashFlows.mapIndexed { index, cf ->
            cf.divide(
                BigDecimal.fromDouble((1 + project.requiredReturn).pow(index + 1)),
                decimalMode
            )
        }.fold(BigDecimal.ZERO) { acc, value -> acc + value }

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

    fun calculateNPV(
        initialInvestment: BigDecimal,
        cashFlows: List<BigDecimal>,
        discountRate: Double
    ): BigDecimal {
        var npv = -initialInvestment

        cashFlows.forEachIndexed { index, cf ->
            val discountedValue = cf.divide(
                BigDecimal.fromDouble((1 + discountRate).pow(index + 1)),
                decimalMode
            )
            npv += discountedValue
        }

        return npv
    }

    fun calculateIRR(
        initialInvestment: BigDecimal,
        cashFlows: List<BigDecimal>
    ): Double {
        // Simplified IRR calculation using Newton-Raphson method
        var rate = 0.1 // Initial guess
        val maxIterations = 100
        val tolerance = 0.0001

        for (i in 0 until maxIterations) {
            var npv = -initialInvestment.toDouble()
            var dNpv = 0.0

            cashFlows.forEachIndexed { index, cf ->
                val time = index + 1
                val discountedCf = cf.toDouble() / (1 + rate).pow(time)
                val derivative = -time * cf.toDouble() / (1 + rate).pow(time + 1)

                npv += discountedCf
                dNpv += derivative
            }

            if (dNpv == 0.0) break

            val newRate = rate - npv / dNpv
            if (kotlin.math.abs(newRate - rate) < tolerance) {
                return newRate * 100 // Return as percentage
            }
            rate = newRate
        }

        return rate * 100
    }

    fun calculatePaybackPeriod(
        initialInvestment: BigDecimal,
        cashFlows: List<BigDecimal>
    ): Double {
        var cumulativeCashFlow = BigDecimal.ZERO
        var remainingInvestment = initialInvestment
        var years = 0.0

        for ((index, cf) in cashFlows.withIndex()) {
            cumulativeCashFlow += cf

            if (cumulativeCashFlow >= initialInvestment) {
                // Calculate fractional year for payback
                val excess = cumulativeCashFlow - initialInvestment
                val partialYear = if (cf > BigDecimal.ZERO) {
                    excess.divide(cf, decimalMode).toDouble()
                } else 0.0

                years = index + 1 - partialYear
                break
            }
        }

        return years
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
        }.fold(BigDecimal.ZERO) { acc, value -> acc + value }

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
        }.fold(BigDecimal.ZERO) { acc, value -> acc + value }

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
            calculateNPV(
                initialInvestment,
                cashFlows.map { it.amount },
                rate
            )
        }

        // Calculate worst and best case scenarios
        val worstCase = cashFlows.map {
            it.amount.multiply(BigDecimal("0.7")) // 30% reduction
        }
        val worstCaseNpv = calculateNPV(
            initialInvestment, worstCase, baseRate
        )

        val bestCase = cashFlows.map {
            it.amount.multiply(BigDecimal("1.3")) // 30% increase
        }
        val bestCaseNpv = calculateNPV(
            initialInvestment, bestCase, baseRate
        )

        // Expected value considering probabilities
        val expectedCashFlows = cashFlows.map {
            it.amount.multiply(BigDecimal.fromDouble(it.probability))
        }
        val expectedNpv = calculateNPV(
            initialInvestment, expectedCashFlows, baseRate
        )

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
            expectedNpv = expectedNpv
        )
    }

    private fun findBreakEvenRate(
        initialInvestment: BigDecimal,
        cashFlows: List<BigDecimal>
    ): Double {
        // Binary search for break-even rate
        var low = 0.0
        var high = 1.0
        val tolerance = 0.0001

        while (high - low > tolerance) {
            val mid = (low + high) / 2
            val npv = calculateNPV(initialInvestment, cashFlows, mid)

            if (npv > BigDecimal.ZERO) {
                low = mid
            } else {
                high = mid
            }
        }

        return (low + high) / 2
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

        val reasoning = buildString {
            append("Investment Analysis: ")
            if (npv > BigDecimal.ZERO) {
                append("Positive NPV indicates value creation. ")
            } else {
                append("Negative NPV suggests value destruction. ")
            }

            if (irr > requiredReturn * 100) {
                append("IRR of ${"%.2f".format(irr)}% exceeds required return. ")
            } else {
                append("IRR of ${"%.2f".format(irr)}% is below required return. ")
            }

            append("Payback period is ${"%.1f".format(paybackPeriod)} years. ")

            if (profitabilityIndex > 1.2) {
                append("Strong profitability index. ")
            } else if (profitabilityIndex > 1.0) {
                append("Acceptable profitability index. ")
            } else {
                append("Poor profitability index. ")
            }
        }

        val risks = identifyRisks(riskLevel, irr, paybackPeriod)
        val alternatives = suggestAlternatives(npv, riskLevel)

        return InvestmentRecommendation(
            shouldInvest = shouldInvest,
            confidence = confidence,
            reasoning = reasoning,
            risks = risks,
            alternatives = alternatives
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
        confidence += if (npv > BigDecimal("100000")) 0.2 else if (npv > BigDecimal.ZERO) 0.1 else -0.2

        // IRR factor
        confidence += if (irr > 20) 0.15 else if (irr > 10) 0.1 else -0.1

        // Payback factor
        confidence += if (paybackPeriod < 3) 0.1 else if (paybackPeriod < 5) 0.05 else -0.1

        // Profitability index factor
        confidence += if (profitabilityIndex > 1.5) 0.15 else if (profitabilityIndex > 1.2) 0.1 else -0.1

        // Risk adjustment
        confidence *= when (riskLevel) {
            RiskLevel.LOW -> 1.1
            RiskLevel.MEDIUM -> 1.0
            RiskLevel.HIGH -> 0.9
            RiskLevel.VERY_HIGH -> 0.7
        }

        return confidence.coerceIn(0.0, 1.0)
    }

    private fun identifyRisks(riskLevel: RiskLevel, irr: Double, paybackPeriod: Double): List<String> {
        val risks = mutableListOf<String>()

        when (riskLevel) {
            RiskLevel.HIGH, RiskLevel.VERY_HIGH -> {
                risks.add("High project risk level increases uncertainty")
            }
            else -> {}
        }

        if (irr < 10) {
            risks.add("Low IRR indicates marginal returns")
        }

        if (paybackPeriod > 5) {
            risks.add("Long payback period increases exposure to risk")
        }

        return risks
    }

    private fun suggestAlternatives(npv: BigDecimal, riskLevel: RiskLevel): List<String> {
        val alternatives = mutableListOf<String>()

        if (npv <= BigDecimal.ZERO) {
            alternatives.add("Consider alternative investments with positive NPV")
        }

        when (riskLevel) {
            RiskLevel.HIGH, RiskLevel.VERY_HIGH -> {
                alternatives.add("Diversify investment portfolio to reduce risk")
                alternatives.add("Consider lower-risk investment options")
            }
            else -> {}
        }

        return alternatives
    }
}