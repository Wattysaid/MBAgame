package com.businessempire.mbatycoon.game.engine

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import com.ionspin.kotlin.bignum.decimal.RoundingMode
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow

@Singleton
class FinancialCalculator @Inject constructor() {

    private val decimalMode = DecimalMode(
        decimalPrecision = 10,
        roundingMode = RoundingMode.ROUND_HALF_UP
    )

    fun calculateNPV(
        initialInvestment: BigDecimal,
        cashFlows: List<BigDecimal>,
        discountRate: Double
    ): BigDecimal {
        var npv = -initialInvestment

        cashFlows.forEachIndexed { index, cashFlow ->
            val denominator = (1 + discountRate).pow(index + 1)
            val presentValue = cashFlow.divide(
                BigDecimal.fromDouble(denominator),
                decimalMode
            )
            npv += presentValue
        }

        return npv
    }

    fun calculateIRR(
        initialInvestment: BigDecimal,
        cashFlows: List<BigDecimal>,
        maxIterations: Int = 100,
        precision: Double = 0.00001
    ): Double {
        var rate = 0.1

        for (i in 0 until maxIterations) {
            val npv = calculateNPV(initialInvestment, cashFlows, rate)
            val npvPrime = calculateNPVDerivative(
                initialInvestment,
                cashFlows,
                rate
            )

            if (npvPrime == BigDecimal.ZERO) break

            val newRate = rate - (npv.divide(npvPrime, decimalMode)).toDouble()

            if (kotlin.math.abs(newRate - rate) < precision) {
                return newRate
            }

            rate = newRate
        }

        return rate
    }

    private fun calculateNPVDerivative(
        initialInvestment: BigDecimal,
        cashFlows: List<BigDecimal>,
        rate: Double
    ): BigDecimal {
        var derivative = BigDecimal.ZERO

        cashFlows.forEachIndexed { index, cashFlow ->
            val t = index + 1
            val denominator = (1 + rate).pow(t + 1)
            val term = cashFlow.multiply(BigDecimal.fromInt(-t))
                .divide(BigDecimal.fromDouble(denominator), decimalMode)
            derivative += term
        }

        return derivative
    }

    fun calculateWACC(
        marketValueEquity: BigDecimal,
        marketValueDebt: BigDecimal,
        costOfEquity: Double,
        costOfDebt: Double,
        taxRate: Double
    ): Double {
        val totalValue = marketValueEquity + marketValueDebt

        if (totalValue == BigDecimal.ZERO) return 0.0

        val equityWeight = marketValueEquity.divide(totalValue, decimalMode).toDouble()
        val debtWeight = marketValueDebt.divide(totalValue, decimalMode).toDouble()

        return (equityWeight * costOfEquity) +
               (debtWeight * costOfDebt * (1 - taxRate))
    }

    fun calculatePaybackPeriod(
        initialInvestment: BigDecimal,
        cashFlows: List<BigDecimal>
    ): Double {
        var cumulativeCashFlow = BigDecimal.ZERO
        var periods = 0.0

        for ((index, cashFlow) in cashFlows.withIndex()) {
            cumulativeCashFlow += cashFlow

            if (cumulativeCashFlow >= initialInvestment) {
                val previousCumulative = cumulativeCashFlow - cashFlow
                val remainingAmount = initialInvestment - previousCumulative
                val fraction = remainingAmount.divide(cashFlow, decimalMode).toDouble()
                periods = index + fraction
                break
            }
        }

        return if (periods == 0.0) cashFlows.size.toDouble() else periods
    }

    fun calculateROI(
        gain: BigDecimal,
        cost: BigDecimal
    ): Double {
        if (cost == BigDecimal.ZERO) return 0.0
        return ((gain - cost).divide(cost, decimalMode) * BigDecimal(100)).toDouble()
    }

    fun calculateBreakEven(
        fixedCosts: BigDecimal,
        pricePerUnit: BigDecimal,
        variableCostPerUnit: BigDecimal
    ): BigDecimal {
        val contributionMargin = pricePerUnit - variableCostPerUnit

        if (contributionMargin <= BigDecimal.ZERO) {
            return BigDecimal.ZERO // Cannot break even
        }

        return fixedCosts.divide(contributionMargin, decimalMode)
    }

    fun calculateCompoundInterest(
        principal: BigDecimal,
        rate: Double,
        time: Int,
        compoundingPeriodsPerYear: Int = 12
    ): BigDecimal {
        val r = rate / compoundingPeriodsPerYear
        val n = compoundingPeriodsPerYear * time

        val multiplier = (1 + r).pow(n)
        return principal.multiply(BigDecimal.fromDouble(multiplier))
    }

    fun calculateDepreciation(
        cost: BigDecimal,
        salvageValue: BigDecimal,
        usefulLife: Int,
        method: DepreciationMethod = DepreciationMethod.STRAIGHT_LINE
    ): BigDecimal {
        return when (method) {
            DepreciationMethod.STRAIGHT_LINE -> {
                (cost - salvageValue).divide(BigDecimal.fromInt(usefulLife), decimalMode)
            }
            DepreciationMethod.DOUBLE_DECLINING -> {
                val straightLineRate = BigDecimal.ONE.divide(BigDecimal.fromInt(usefulLife), decimalMode)
                val doubleRate = straightLineRate * BigDecimal(2)
                cost.multiply(doubleRate)
            }
        }
    }

    fun calculateLoanPayment(
        principal: BigDecimal,
        annualRate: Double,
        termMonths: Int
    ): BigDecimal {
        val monthlyRate = annualRate / 12

        if (monthlyRate == 0.0) {
            return principal.divide(BigDecimal.fromInt(termMonths), decimalMode)
        }

        val factor = (1 + monthlyRate).pow(termMonths)
        return principal.multiply(
            BigDecimal.fromDouble(monthlyRate * factor / (factor - 1))
        )
    }

    fun calculateFinancialRatios(financials: com.businessempire.mbatycoon.core.domain.models.financial.FinancialStatement): com.businessempire.mbatycoon.core.domain.models.financial.FinancialRatios {
        val income = financials.incomeStatement
        val balance = financials.balanceSheet

        // Liquidity Ratios
        val currentRatio = if (balance.liabilities.current.total > BigDecimal.ZERO) {
            balance.assets.current.total.divide(balance.liabilities.current.total, decimalMode).toDouble()
        } else 0.0

        val quickRatio = if (balance.liabilities.current.total > BigDecimal.ZERO) {
            val quickAssets = balance.assets.current.cash +
                           balance.assets.current.accountsReceivable +
                           balance.assets.current.shortTermInvestments
            quickAssets.divide(balance.liabilities.current.total, decimalMode).toDouble()
        } else 0.0

        val cashRatio = if (balance.liabilities.current.total > BigDecimal.ZERO) {
            balance.assets.current.cash.divide(balance.liabilities.current.total, decimalMode).toDouble()
        } else 0.0

        val workingCapital = balance.assets.current.total - balance.liabilities.current.total

        val liquidityRatios = com.businessempire.mbatycoon.core.domain.models.financial.LiquidityRatios(
            currentRatio = currentRatio,
            quickRatio = quickRatio,
            cashRatio = cashRatio,
            workingCapital = workingCapital
        )

        // Profitability Ratios
        val grossMargin = income.grossMargin
        val operatingMargin = income.operatingMargin
        val netMargin = income.netMargin

        val roe = if (balance.equity.total > BigDecimal.ZERO) {
            (income.netIncome.divide(balance.equity.total, decimalMode) * BigDecimal(100)).toDouble()
        } else 0.0

        val roa = if (balance.assets.total > BigDecimal.ZERO) {
            (income.netIncome.divide(balance.assets.total, decimalMode) * BigDecimal(100)).toDouble()
        } else 0.0

        val roic = if (balance.equity.total + balance.liabilities.total > BigDecimal.ZERO) {
            val investedCapital = balance.equity.total + balance.liabilities.total
            (income.ebit.divide(investedCapital, decimalMode) * BigDecimal(100)).toDouble()
        } else 0.0

        val profitabilityRatios = com.businessempire.mbatycoon.core.domain.models.financial.ProfitabilityRatios(
            grossMargin = grossMargin,
            operatingMargin = operatingMargin,
            netMargin = netMargin,
            roe = roe,
            roa = roa,
            roic = roic
        )

        // Leverage Ratios
        val debtToEquity = if (balance.equity.total > BigDecimal.ZERO) {
            balance.liabilities.total.divide(balance.equity.total, decimalMode).toDouble()
        } else 0.0

        val debtToAssets = if (balance.assets.total > BigDecimal.ZERO) {
            balance.liabilities.total.divide(balance.assets.total, decimalMode).toDouble()
        } else 0.0

        val interestCoverage = if (income.interestExpense > BigDecimal.ZERO) {
            income.ebit.divide(income.interestExpense, decimalMode).toDouble()
        } else 0.0

        val debtServiceCoverage = if (income.interestExpense > BigDecimal.ZERO) {
            val totalDebtService = income.interestExpense + BigDecimal("10000") // Placeholder for principal payments
            financials.cashFlowStatement.operatingActivities.net.divide(totalDebtService, decimalMode).toDouble()
        } else 0.0

        val leverageRatios = com.businessempire.mbatycoon.core.domain.models.financial.LeverageRatios(
            debtToEquity = debtToEquity,
            debtToAssets = debtToAssets,
            interestCoverage = interestCoverage,
            debtServiceCoverage = debtServiceCoverage
        )

        // Efficiency Ratios
        val assetTurnover = if (balance.assets.total > BigDecimal.ZERO) {
            income.revenue.total.divide(balance.assets.total, decimalMode).toDouble()
        } else 0.0

        val inventoryTurnover = if (balance.assets.current.inventory > BigDecimal.ZERO) {
            income.costs.total.divide(balance.assets.current.inventory, decimalMode).toDouble()
        } else 0.0

        val receivablesTurnover = if (balance.assets.current.accountsReceivable > BigDecimal.ZERO) {
            income.revenue.total.divide(balance.assets.current.accountsReceivable, decimalMode).toDouble()
        } else 0.0

        val payablesTurnover = if (balance.liabilities.current.accountsPayable > BigDecimal.ZERO) {
            income.costs.total.divide(balance.liabilities.current.accountsPayable, decimalMode).toDouble()
        } else 0.0

        // Cash Conversion Cycle = DIO + DSO - DPO
        val daysInventoryOutstanding = if (inventoryTurnover > 0) 365.0 / inventoryTurnover else 0.0
        val daysSalesOutstanding = if (receivablesTurnover > 0) 365.0 / receivablesTurnover else 0.0
        val daysPayableOutstanding = if (payablesTurnover > 0) 365.0 / payablesTurnover else 0.0
        val cashConversionCycle = daysInventoryOutstanding + daysSalesOutstanding - daysPayableOutstanding

        val efficiencyRatios = com.businessempire.mbatycoon.core.domain.models.financial.EfficiencyRatios(
            assetTurnover = assetTurnover,
            inventoryTurnover = inventoryTurnover,
            receivablesTurnover = receivablesTurnover,
            payablesTurnover = payablesTurnover,
            cashConversionCycle = cashConversionCycle.toInt()
        )

        // Valuation Ratios
        val bookValue = balance.equity.total
        val earningsPerShare = if (BigDecimal("1000000") > BigDecimal.ZERO) { // Placeholder for shares outstanding
            income.netIncome.divide(BigDecimal("1000000"), decimalMode)
        } else BigDecimal.ZERO

        val priceToEarnings = if (earningsPerShare > BigDecimal.ZERO) {
            (BigDecimal("50") / earningsPerShare).toDouble() // Placeholder for stock price
        } else null

        val priceToBook = if (bookValue > BigDecimal.ZERO) {
            (BigDecimal("50") / bookValue).toDouble() // Placeholder for stock price
        } else null

        val enterpriseValue = balance.equity.total + balance.liabilities.total - balance.assets.current.cash

        val valuationRatios = com.businessempire.mbatycoon.core.domain.models.financial.ValuationRatios(
            bookValue = bookValue,
            earningsPerShare = earningsPerShare,
            priceToEarnings = priceToEarnings,
            priceToBook = priceToBook,
            enterpriseValue = enterpriseValue
        )

        return com.businessempire.mbatycoon.core.domain.models.financial.FinancialRatios(
            liquidity = liquidityRatios,
            profitability = profitabilityRatios,
            leverage = leverageRatios,
            efficiency = efficiencyRatios,
            valuation = valuationRatios
        )
    }
}

enum class DepreciationMethod {
    STRAIGHT_LINE,
    DOUBLE_DECLINING
}