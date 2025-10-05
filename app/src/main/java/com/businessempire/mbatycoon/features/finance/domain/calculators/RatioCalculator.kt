package com.businessempire.mbatycoon.features.finance.domain.calculators

import com.businessempire.mbatycoon.features.finance.domain.models.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import com.ionspin.kotlin.bignum.decimal.RoundingMode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RatioCalculator @Inject constructor() {

    private val decimalMode = DecimalMode(
        decimalPrecision = 4,
        roundingMode = RoundingMode.ROUND_HALF_UP
    )

    fun calculateLiquidityRatios(
        currentAssets: CurrentAssets,
        currentLiabilities: CurrentLiabilities
    ): LiquidityRatios {
        val current = if (currentLiabilities.total > BigDecimal.ZERO) {
            currentAssets.total.divide(currentLiabilities.total, decimalMode).toDouble()
        } else 0.0

        val quickAssets = currentAssets.total - currentAssets.inventory
        val quick = if (currentLiabilities.total > BigDecimal.ZERO) {
            quickAssets.divide(currentLiabilities.total, decimalMode).toDouble()
        } else 0.0

        val cash = if (currentLiabilities.total > BigDecimal.ZERO) {
            currentAssets.cash.divide(currentLiabilities.total, decimalMode).toDouble()
        } else 0.0

        val workingCapital = currentAssets.total - currentLiabilities.total

        return LiquidityRatios(
            currentRatio = current,
            quickRatio = quick,
            cashRatio = cash,
            workingCapital = workingCapital
        )
    }

    fun calculateProfitabilityRatios(
        incomeStatement: IncomeStatement,
        balanceSheet: BalanceSheet
    ): ProfitabilityRatios {
        val revenue = incomeStatement.revenue.total

        val grossMargin = if (revenue > BigDecimal.ZERO) {
            incomeStatement.grossProfit.divide(revenue, decimalMode).toDouble() * 100
        } else 0.0

        val operatingMargin = if (revenue > BigDecimal.ZERO) {
            incomeStatement.ebit.divide(revenue, decimalMode).toDouble() * 100
        } else 0.0

        val netMargin = if (revenue > BigDecimal.ZERO) {
            incomeStatement.netIncome.divide(revenue, decimalMode).toDouble() * 100
        } else 0.0

        val roe = if (balanceSheet.equity.total > BigDecimal.ZERO) {
            incomeStatement.netIncome.divide(
                balanceSheet.equity.total, decimalMode
            ).toDouble() * 100
        } else 0.0

        val roa = if (balanceSheet.assets.total > BigDecimal.ZERO) {
            incomeStatement.netIncome.divide(
                balanceSheet.assets.total, decimalMode
            ).toDouble() * 100
        } else 0.0

        val investedCapital = balanceSheet.equity.total +
                              balanceSheet.liabilities.longTerm.total
        val roic = if (investedCapital > BigDecimal.ZERO) {
            incomeStatement.ebit.multiply(BigDecimal("0.75")) // After tax
                .divide(investedCapital, decimalMode).toDouble() * 100
        } else 0.0

        return ProfitabilityRatios(
            grossMargin = grossMargin,
            operatingMargin = operatingMargin,
            netMargin = netMargin,
            roe = roe,
            roa = roa,
            roic = roic
        )
    }

    fun calculateLeverageRatios(
        balanceSheet: BalanceSheet,
        incomeStatement: IncomeStatement
    ): LeverageRatios {
        val totalDebt = balanceSheet.liabilities.current.shortTermDebt +
                        balanceSheet.liabilities.longTerm.total

        val debtToEquity = if (balanceSheet.equity.total > BigDecimal.ZERO) {
            totalDebt.divide(balanceSheet.equity.total, decimalMode).toDouble()
        } else 0.0

        val debtToAssets = if (balanceSheet.assets.total > BigDecimal.ZERO) {
            totalDebt.divide(balanceSheet.assets.total, decimalMode).toDouble()
        } else 0.0

        val interestCoverage = if (incomeStatement.interestExpense > BigDecimal.ZERO) {
            incomeStatement.ebit.divide(
                incomeStatement.interestExpense, decimalMode
            ).toDouble()
        } else Double.POSITIVE_INFINITY

        val debtService = incomeStatement.interestExpense +
                         balanceSheet.liabilities.current.currentPortionLongTermDebt
        val debtServiceCoverage = if (debtService > BigDecimal.ZERO) {
            incomeStatement.ebitda.divide(debtService, decimalMode).toDouble()
        } else Double.POSITIVE_INFINITY

        return LeverageRatios(
            debtToEquity = debtToEquity,
            debtToAssets = debtToAssets,
            interestCoverage = interestCoverage,
            debtServiceCoverage = debtServiceCoverage
        )
    }

    fun calculateEfficiencyRatios(
        incomeStatement: IncomeStatement,
        balanceSheet: BalanceSheet,
        previousBalanceSheet: BalanceSheet?
    ): EfficiencyRatios {
        val revenue = incomeStatement.revenue.total
        val cogs = incomeStatement.costs.total

        val avgAssets = if (previousBalanceSheet != null) {
            (balanceSheet.assets.total + previousBalanceSheet.assets.total) / BigDecimal(2)
        } else {
            balanceSheet.assets.total
        }

        val assetTurnover = if (avgAssets > BigDecimal.ZERO) {
            revenue.divide(avgAssets, decimalMode).toDouble()
        } else 0.0

        val avgInventory = if (previousBalanceSheet != null) {
            (balanceSheet.assets.current.inventory +
             previousBalanceSheet.assets.current.inventory) / BigDecimal(2)
        } else {
            balanceSheet.assets.current.inventory
        }

        val inventoryTurnover = if (avgInventory > BigDecimal.ZERO) {
            cogs.divide(avgInventory, decimalMode).toDouble()
        } else 0.0

        val avgReceivables = if (previousBalanceSheet != null) {
            (balanceSheet.assets.current.accountsReceivable +
             previousBalanceSheet.assets.current.accountsReceivable) / BigDecimal(2)
        } else {
            balanceSheet.assets.current.accountsReceivable
        }

        val receivablesTurnover = if (avgReceivables > BigDecimal.ZERO) {
            revenue.divide(avgReceivables, decimalMode).toDouble()
        } else 0.0

        val avgPayables = if (previousBalanceSheet != null) {
            (balanceSheet.liabilities.current.accountsPayable +
             previousBalanceSheet.liabilities.current.accountsPayable) / BigDecimal(2)
        } else {
            balanceSheet.liabilities.current.accountsPayable
        }

        val payablesTurnover = if (avgPayables > BigDecimal.ZERO) {
            cogs.divide(avgPayables, decimalMode).toDouble()
        } else 0.0

        val daysInventory = if (inventoryTurnover > 0) {
            (365 / inventoryTurnover).toInt()
        } else 0

        val daysReceivables = if (receivablesTurnover > 0) {
            (365 / receivablesTurnover).toInt()
        } else 0

        val daysPayables = if (payablesTurnover > 0) {
            (365 / payablesTurnover).toInt()
        } else 0

        val cashConversionCycle = daysInventory + daysReceivables - daysPayables

        return EfficiencyRatios(
            assetTurnover = assetTurnover,
            inventoryTurnover = inventoryTurnover,
            receivablesTurnover = receivablesTurnover,
            payablesTurnover = payablesTurnover,
            cashConversionCycle = cashConversionCycle
        )
    }
}