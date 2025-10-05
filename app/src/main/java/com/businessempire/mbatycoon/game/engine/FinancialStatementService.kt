package com.businessempire.mbatycoon.game.engine

import com.businessempire.mbatycoon.core.domain.models.Company
import com.businessempire.mbatycoon.core.domain.models.financial.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FinancialStatementService @Inject constructor(
    private val financialCalculator: FinancialCalculator,
    private val taxCalculator: TaxCalculator
) {

    fun generateFinancialStatement(
        company: Company,
        period: Period
    ): FinancialStatement {
        val incomeStatement = generateIncomeStatement(company, period)
        val balanceSheet = generateBalanceSheet(company)
        val cashFlowStatement = generateCashFlowStatement(company, incomeStatement, balanceSheet)

        // Generate ratios using the financial calculator
        val ratios = financialCalculator.calculateFinancialRatios(
            FinancialStatement(
                period = period,
                incomeStatement = incomeStatement,
                balanceSheet = balanceSheet,
                cashFlowStatement = cashFlowStatement,
                ratios = FinancialRatios(
                    liquidity = LiquidityRatios(0.0, 0.0, 0.0, BigDecimal.ZERO),
                    profitability = ProfitabilityRatios(0.0, 0.0, 0.0, 0.0, 0.0, 0.0),
                    leverage = LeverageRatios(0.0, 0.0, 0.0, 0.0),
                    efficiency = EfficiencyRatios(0.0, 0.0, 0.0, 0.0, 0),
                    valuation = ValuationRatios(BigDecimal.ZERO, BigDecimal.ZERO, null, null, null)
                )
            )
        )

        return FinancialStatement(
            period = period,
            incomeStatement = incomeStatement,
            balanceSheet = balanceSheet,
            cashFlowStatement = cashFlowStatement,
            ratios = ratios,
            generatedAt = LocalDateTime.now()
        )
    }

    private fun generateIncomeStatement(company: Company, period: Period): IncomeStatement {
        // Calculate revenue based on company performance
        val revenue = calculateRevenue(company, period)

        // Calculate costs
        val costs = calculateCosts(company, period)

        // Calculate gross profit
        val grossProfit = revenue.total - costs.total

        // Calculate operating expenses
        val operatingExpenses = calculateOperatingExpenses(company, period)

        // Calculate EBITDA (Earnings Before Interest, Taxes, Depreciation, and Amortization)
        val ebitda = grossProfit - operatingExpenses.total

        // Calculate depreciation (simplified)
        val depreciation = calculateDepreciation(company)

        // Calculate EBIT
        val ebit = ebitda - depreciation

        // Calculate interest expense (simplified based on debt)
        val interestExpense = calculateInterestExpense(company)

        // Calculate tax expense (simplified)
        val taxExpense = calculateTaxExpense(ebit - interestExpense)

        // Calculate net income
        val netIncome = ebit - interestExpense - taxExpense

        return IncomeStatement(
            revenue = revenue,
            costs = costs,
            grossProfit = grossProfit,
            operatingExpenses = operatingExpenses,
            ebitda = ebitda,
            depreciation = depreciation,
            ebit = ebit,
            interestExpense = interestExpense,
            taxExpense = taxExpense,
            netIncome = netIncome
        )
    }

    private fun calculateRevenue(company: Company, period: Period): Revenue {
        // Base revenue calculation based on company metrics
        val baseDailyRevenue = when (company.industry) {
            com.businessempire.mbatycoon.core.domain.models.Industry.TECHNOLOGY -> BigDecimal(5000)
            com.businessempire.mbatycoon.core.domain.models.Industry.MANUFACTURING -> BigDecimal(3000)
            com.businessempire.mbatycoon.core.domain.models.Industry.RETAIL -> BigDecimal(2000)
            com.businessempire.mbatycoon.core.domain.models.Industry.SERVICES -> BigDecimal(1500)
            else -> BigDecimal(1000)
        }

        // Apply multipliers
        val marketMultiplier = BigDecimal(1 + (company.marketShare * 10))
        val levelMultiplier = BigDecimal(1 + (company.level * 0.1))
        val employeeMultiplier = BigDecimal(1 + (company.employees.size * 0.01))

        val dailyRevenue = baseDailyRevenue * marketMultiplier * levelMultiplier * employeeMultiplier

        // Calculate period revenue
        val daysInPeriod = when (period.type) {
            PeriodType.DAILY -> 1
            PeriodType.WEEKLY -> 7
            PeriodType.MONTHLY -> 30
            PeriodType.QUARTERLY -> 90
            PeriodType.YEARLY -> 365
        }

        val totalRevenue = dailyRevenue * BigDecimal(daysInPeriod)

        // Distribute revenue across categories (simplified)
        val productSales = totalRevenue * BigDecimal("0.6")
        val serviceSales = totalRevenue * BigDecimal("0.25")
        val recurringRevenue = totalRevenue * BigDecimal("0.1")
        val otherRevenue = totalRevenue * BigDecimal("0.05")

        return Revenue(
            productSales = productSales,
            serviceSales = serviceSales,
            recurringRevenue = recurringRevenue,
            otherRevenue = otherRevenue
        )
    }

    private fun calculateCosts(company: Company, period: Period): Costs {
        // Base costs calculation
        val baseDailyCosts = when (company.industry) {
            com.businessempire.mbatycoon.core.domain.models.Industry.TECHNOLOGY -> BigDecimal(3000)
            com.businessempire.mbatycoon.core.domain.models.Industry.MANUFACTURING -> BigDecimal(2500)
            com.businessempire.mbatycoon.core.domain.models.Industry.RETAIL -> BigDecimal(1500)
            com.businessempire.mbatycoon.core.domain.models.Industry.SERVICES -> BigDecimal(1000)
            else -> BigDecimal(800)
        }

        // Apply multipliers
        val levelMultiplier = BigDecimal(1 + (company.level * 0.05))
        val employeeMultiplier = BigDecimal(1 + (company.employees.size * 0.02))

        val dailyCosts = baseDailyCosts * levelMultiplier * employeeMultiplier

        // Calculate period costs
        val daysInPeriod = when (period.type) {
            PeriodType.DAILY -> 1
            PeriodType.WEEKLY -> 7
            PeriodType.MONTHLY -> 30
            PeriodType.QUARTERLY -> 90
            PeriodType.YEARLY -> 365
        }

        val totalCosts = dailyCosts * BigDecimal(daysInPeriod)

        // Distribute costs (simplified)
        val directMaterials = totalCosts * BigDecimal("0.4")
        val directLabor = totalCosts * BigDecimal("0.4")
        val manufacturingOverhead = totalCosts * BigDecimal("0.2")

        return Costs(
            directMaterials = directMaterials,
            directLabor = directLabor,
            manufacturingOverhead = manufacturingOverhead
        )
    }

    private fun calculateOperatingExpenses(company: Company, period: Period): OperatingExpenses {
        // Calculate monthly expenses and scale to period
        val monthlyExpenses = BigDecimal(company.employees.size * 5000) + // Salaries
                              BigDecimal(company.level * 2000) + // Rent/admin
                              BigDecimal(company.level * 1000) // Marketing

        val monthsInPeriod = when (period.type) {
            PeriodType.DAILY -> 1.0 / 30.0
            PeriodType.WEEKLY -> 7.0 / 30.0
            PeriodType.MONTHLY -> 1.0
            PeriodType.QUARTERLY -> 3.0
            PeriodType.YEARLY -> 12.0
        }

        val totalExpenses = monthlyExpenses * BigDecimal(monthsInPeriod)

        // Distribute expenses
        val salaries = totalExpenses * BigDecimal("0.5")
        val rent = totalExpenses * BigDecimal("0.2")
        val marketing = totalExpenses * BigDecimal("0.15")
        val research = totalExpenses * BigDecimal("0.05")
        val administrative = totalExpenses * BigDecimal("0.05")
        val utilities = totalExpenses * BigDecimal("0.03")
        val other = totalExpenses * BigDecimal("0.02")

        return OperatingExpenses(
            salaries = salaries,
            rent = rent,
            marketing = marketing,
            research = research,
            administrative = administrative,
            utilities = utilities,
            other = other
        )
    }

    private fun calculateDepreciation(company: Company): BigDecimal {
        // Simplified depreciation calculation
        return BigDecimal(company.level * 500)
    }

    private fun calculateInterestExpense(company: Company): BigDecimal {
        // Simplified interest calculation based on assumed debt
        val assumedDebt = BigDecimal(company.level * 100000)
        val interestRate = 0.05 // 5%
        return assumedDebt * BigDecimal(interestRate)
    }

    private fun calculateTaxExpense(profitBeforeTax: BigDecimal): BigDecimal {
        // Use TaxCalculator for jurisdiction-based tax calculation
        // Defaulting to US for now - in full implementation, this would be company-specific
        val taxCalculation = taxCalculator.calculateCorporateTax(
            taxableIncome = profitBeforeTax,
            jurisdiction = TaxJurisdiction.UNITED_STATES
        )
        return taxCalculation.taxLiability
    }

    private fun generateBalanceSheet(company: Company): BalanceSheet {
        // Assets
        val cash = company.cashBalance
        val accountsReceivable = BigDecimal(company.level * 10000)
        val inventory = BigDecimal(company.level * 15000)
        val prepaidExpenses = BigDecimal(company.level * 2000)
        val shortTermInvestments = BigDecimal(company.level * 5000)

        val currentAssets = CurrentAssets(
            cash = cash,
            accountsReceivable = accountsReceivable,
            inventory = inventory,
            prepaidExpenses = prepaidExpenses,
            shortTermInvestments = shortTermInvestments
        )

        val property = BigDecimal(company.level * 50000)
        val equipment = BigDecimal(company.level * 30000)
        val vehicles = BigDecimal(company.level * 10000)
        val accumulatedDepreciation = BigDecimal(company.level * 20000)

        val fixedAssets = FixedAssets(
            property = property,
            equipment = equipment,
            vehicles = vehicles,
            accumulatedDepreciation = accumulatedDepreciation
        )

        val patents = BigDecimal(company.level * 5000)
        val trademarks = BigDecimal(company.level * 3000)
        val goodwill = BigDecimal(company.level * 10000)
        val software = BigDecimal(company.level * 2000)

        val intangibleAssets = IntangibleAssets(
            patents = patents,
            trademarks = trademarks,
            goodwill = goodwill,
            software = software
        )

        val assets = Assets(
            current = currentAssets,
            fixed = fixedAssets,
            intangible = intangibleAssets
        )

        // Liabilities
        val accountsPayable = BigDecimal(company.level * 8000)
        val shortTermDebt = BigDecimal(company.level * 20000)
        val accruedExpenses = BigDecimal(company.level * 3000)
        val deferredRevenue = BigDecimal(company.level * 1000)
        val currentPortionLongTermDebt = BigDecimal(company.level * 5000)

        val currentLiabilities = CurrentLiabilities(
            accountsPayable = accountsPayable,
            shortTermDebt = shortTermDebt,
            accruedExpenses = accruedExpenses,
            deferredRevenue = deferredRevenue,
            currentPortionLongTermDebt = currentPortionLongTermDebt
        )

        val longTermDebt = BigDecimal(company.level * 100000)
        val bonds = BigDecimal(company.level * 50000)
        val pensionObligations = BigDecimal(company.level * 10000)
        val deferredTaxes = BigDecimal(company.level * 5000)

        val longTermLiabilities = LongTermLiabilities(
            longTermDebt = longTermDebt,
            bonds = bonds,
            pensionObligations = pensionObligations,
            deferredTaxes = deferredTaxes
        )

        val liabilities = Liabilities(
            current = currentLiabilities,
            longTerm = longTermLiabilities
        )

        // Equity
        val commonStock = BigDecimal(company.level * 10000)
        val preferredStock = BigDecimal(company.level * 5000)
        val retainedEarnings = company.cashBalance - assets.total + liabilities.total
        val additionalPaidInCapital = BigDecimal(company.level * 20000)

        val equity = Equity(
            commonStock = commonStock,
            preferredStock = preferredStock,
            retainedEarnings = retainedEarnings,
            additionalPaidInCapital = additionalPaidInCapital
        )

        return BalanceSheet(
            assets = assets,
            liabilities = liabilities,
            equity = equity
        )
    }

    private fun generateCashFlowStatement(
        company: Company,
        incomeStatement: IncomeStatement,
        balanceSheet: BalanceSheet
    ): CashFlowStatement {
        // Operating Activities
        val netIncome = incomeStatement.netIncome
        val depreciation = incomeStatement.depreciation
        val changesInWorkingCapital = BigDecimal(company.level * 1000) // Simplified
        val otherAdjustments = BigDecimal(company.level * 500)

        val operatingCashFlow = OperatingCashFlow(
            netIncome = netIncome,
            depreciation = depreciation,
            changesInWorkingCapital = changesInWorkingCapital,
            otherAdjustments = otherAdjustments
        )

        // Investing Activities
        val capitalExpenditures = BigDecimal(company.level * 10000)
        val acquisitions = BigDecimal(company.level * 5000)
        val assetSales = BigDecimal(company.level * 2000)
        val investmentChanges = BigDecimal(company.level * 1000)

        val investingCashFlow = InvestingCashFlow(
            capitalExpenditures = capitalExpenditures,
            acquisitions = acquisitions,
            assetSales = assetSales,
            investmentChanges = investmentChanges
        )

        // Financing Activities
        val debtIssuance = BigDecimal(company.level * 15000)
        val debtRepayment = BigDecimal(company.level * 8000)
        val equityIssuance = BigDecimal(company.level * 5000)
        val dividends = BigDecimal(company.level * 2000)
        val shareRepurchase = BigDecimal(company.level * 1000)

        val financingCashFlow = FinancingCashFlow(
            debtIssuance = debtIssuance,
            debtRepayment = debtRepayment,
            equityIssuance = equityIssuance,
            dividends = dividends,
            shareRepurchase = shareRepurchase
        )

        val beginningCash = company.cashBalance - operatingCashFlow.net - investingCashFlow.net - financingCashFlow.net
        val endingCash = company.cashBalance

        return CashFlowStatement(
            operatingActivities = operatingCashFlow,
            investingActivities = investingCashFlow,
            financingActivities = financingCashFlow,
            beginningCash = beginningCash,
            endingCash = endingCash
        )
    }
}