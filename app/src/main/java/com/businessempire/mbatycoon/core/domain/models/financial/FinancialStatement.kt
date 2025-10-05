package com.businessempire.mbatycoon.core.domain.models.financial

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

data class FinancialStatement(
    val period: Period,
    val incomeStatement: IncomeStatement,
    val balanceSheet: BalanceSheet,
    val cashFlowStatement: CashFlowStatement,
    val ratios: FinancialRatios,
    val generatedAt: LocalDateTime = LocalDateTime.now()
)

data class Period(
    val type: PeriodType,
    val year: Int,
    val quarter: Int? = null,
    val month: Int? = null
)

enum class PeriodType {
    DAILY, WEEKLY, MONTHLY, QUARTERLY, YEARLY
}

data class IncomeStatement(
    val revenue: Revenue,
    val costs: Costs,
    val grossProfit: BigDecimal,
    val operatingExpenses: OperatingExpenses,
    val ebitda: BigDecimal,
    val depreciation: BigDecimal,
    val ebit: BigDecimal,
    val interestExpense: BigDecimal,
    val taxExpense: BigDecimal,
    val netIncome: BigDecimal
) {
    val grossMargin: Double
        get() = if (revenue.total > BigDecimal.ZERO) {
            (grossProfit.divide(revenue.total, 4) * BigDecimal(100)).toDouble()
        } else 0.0

    val operatingMargin: Double
        get() = if (revenue.total > BigDecimal.ZERO) {
            (ebit.divide(revenue.total, 4) * BigDecimal(100)).toDouble()
        } else 0.0

    val netMargin: Double
        get() = if (revenue.total > BigDecimal.ZERO) {
            (netIncome.divide(revenue.total, 4) * BigDecimal(100)).toDouble()
        } else 0.0
}

data class Revenue(
    val productSales: BigDecimal,
    val serviceSales: BigDecimal,
    val recurringRevenue: BigDecimal,
    val otherRevenue: BigDecimal
) {
    val total: BigDecimal
        get() = productSales + serviceSales + recurringRevenue + otherRevenue
}

data class Costs(
    val directMaterials: BigDecimal,
    val directLabor: BigDecimal,
    val manufacturingOverhead: BigDecimal
) {
    val total: BigDecimal
        get() = directMaterials + directLabor + manufacturingOverhead
}

data class OperatingExpenses(
    val salaries: BigDecimal,
    val rent: BigDecimal,
    val marketing: BigDecimal,
    val research: BigDecimal,
    val administrative: BigDecimal,
    val utilities: BigDecimal,
    val other: BigDecimal
) {
    val total: BigDecimal
        get() = salaries + rent + marketing + research +
                administrative + utilities + other
}

data class BalanceSheet(
    val assets: Assets,
    val liabilities: Liabilities,
    val equity: Equity
) {
    val isBalanced: Boolean
        get() = assets.total == (liabilities.total + equity.total)

    val totalLiabilitiesAndEquity: BigDecimal
        get() = liabilities.total + equity.total
}

data class Assets(
    val current: CurrentAssets,
    val fixed: FixedAssets,
    val intangible: IntangibleAssets
) {
    val total: BigDecimal
        get() = current.total + fixed.total + intangible.total
}

data class CurrentAssets(
    val cash: BigDecimal,
    val accountsReceivable: BigDecimal,
    val inventory: BigDecimal,
    val prepaidExpenses: BigDecimal,
    val shortTermInvestments: BigDecimal
) {
    val total: BigDecimal
        get() = cash + accountsReceivable + inventory +
                prepaidExpenses + shortTermInvestments
}

data class FixedAssets(
    val property: BigDecimal,
    val equipment: BigDecimal,
    val vehicles: BigDecimal,
    val accumulatedDepreciation: BigDecimal
) {
    val netFixedAssets: BigDecimal
        get() = property + equipment + vehicles - accumulatedDepreciation
}

data class IntangibleAssets(
    val patents: BigDecimal,
    val trademarks: BigDecimal,
    val goodwill: BigDecimal,
    val software: BigDecimal
) {
    val total: BigDecimal
        get() = patents + trademarks + goodwill + software
}

data class Liabilities(
    val current: CurrentLiabilities,
    val longTerm: LongTermLiabilities
) {
    val total: BigDecimal
        get() = current.total + longTerm.total
}

data class CurrentLiabilities(
    val accountsPayable: BigDecimal,
    val shortTermDebt: BigDecimal,
    val accruedExpenses: BigDecimal,
    val deferredRevenue: BigDecimal,
    val currentPortionLongTermDebt: BigDecimal
) {
    val total: BigDecimal
        get() = accountsPayable + shortTermDebt + accruedExpenses +
                deferredRevenue + currentPortionLongTermDebt
}

data class LongTermLiabilities(
    val longTermDebt: BigDecimal,
    val bonds: BigDecimal,
    val pensionObligations: BigDecimal,
    val deferredTaxes: BigDecimal
) {
    val total: BigDecimal
        get() = longTermDebt + bonds + pensionObligations + deferredTaxes
}

data class Equity(
    val commonStock: BigDecimal,
    val preferredStock: BigDecimal,
    val retainedEarnings: BigDecimal,
    val additionalPaidInCapital: BigDecimal
) {
    val total: BigDecimal
        get() = commonStock + preferredStock +
                retainedEarnings + additionalPaidInCapital
}

data class CashFlowStatement(
    val operatingActivities: OperatingCashFlow,
    val investingActivities: InvestingCashFlow,
    val financingActivities: FinancingCashFlow,
    val beginningCash: BigDecimal,
    val endingCash: BigDecimal
) {
    val netCashFlow: BigDecimal
        get() = operatingActivities.net + investingActivities.net +
                financingActivities.net
}

data class OperatingCashFlow(
    val netIncome: BigDecimal,
    val depreciation: BigDecimal,
    val changesInWorkingCapital: BigDecimal,
    val otherAdjustments: BigDecimal
) {
    val net: BigDecimal
        get() = netIncome + depreciation +
                changesInWorkingCapital + otherAdjustments
}

data class InvestingCashFlow(
    val capitalExpenditures: BigDecimal,
    val acquisitions: BigDecimal,
    val assetSales: BigDecimal,
    val investmentChanges: BigDecimal
) {
    val net: BigDecimal
        get() = -capitalExpenditures - acquisitions +
                assetSales + investmentChanges
}

data class FinancingCashFlow(
    val debtIssuance: BigDecimal,
    val debtRepayment: BigDecimal,
    val equityIssuance: BigDecimal,
    val dividends: BigDecimal,
    val shareRepurchase: BigDecimal
) {
    val net: BigDecimal
        get() = debtIssuance - debtRepayment +
                equityIssuance - dividends - shareRepurchase
}

data class FinancialRatios(
    val liquidity: LiquidityRatios,
    val profitability: ProfitabilityRatios,
    val leverage: LeverageRatios,
    val efficiency: EfficiencyRatios,
    val valuation: ValuationRatios
)

data class LiquidityRatios(
    val currentRatio: Double,
    val quickRatio: Double,
    val cashRatio: Double,
    val workingCapital: BigDecimal
)

data class ProfitabilityRatios(
    val grossMargin: Double,
    val operatingMargin: Double,
    val netMargin: Double,
    val roe: Double, // Return on Equity
    val roa: Double, // Return on Assets
    val roic: Double // Return on Invested Capital
)

data class LeverageRatios(
    val debtToEquity: Double,
    val debtToAssets: Double,
    val interestCoverage: Double,
    val debtServiceCoverage: Double
)

data class EfficiencyRatios(
    val assetTurnover: Double,
    val inventoryTurnover: Double,
    val receivablesTurnover: Double,
    val payablesTurnover: Double,
    val cashConversionCycle: Int
)

data class ValuationRatios(
    val bookValue: BigDecimal,
    val earningsPerShare: BigDecimal,
    val priceToEarnings: Double?,
    val priceToBook: Double?,
    val enterpriseValue: BigDecimal?
)