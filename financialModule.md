














## 5. FINANCIAL_MODULE.md
```markdown
# Financial Module - Business Empire: MBA Tycoon

## Financial Systems Implementation

### Step 1: Financial Models
```kotlin
// features/finance/domain/models/FinancialModels.kt
package com.businessempire.mbatycoon.features.finance.domain.models

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

data class FinancialStatement(
    val period: Period,
    val incomeStatement: IncomeStatement,
    val balanceSheet: BalanceSheet,
    val cashFlowStatement: CashFlowStatement,
    val ratios: FinancialRatios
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
)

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
    val total: BigDecimal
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
Step 2: Financial Calculators
kotlin// features/finance/domain/calculators/RatioCalculator.kt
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
Step 3: Investment Analysis
kotlin// features/finance/domain/models/InvestmentModels.kt
package com.businessempire.mbatycoon.features.finance.domain.models

data class InvestmentProject(
    val id: String,
    val name: String,
    val description: String,
    val initialInvestment: BigDecimal,
    val expectedCashFlows: List<CashFlow>,
    val riskLevel: RiskLevel,
    val projectDuration: Int, // months
    val requiredReturn: Double
)

data class CashFlow(
    val period: Int,
    val amount: BigDecimal,
    val probability: Double = 1.0
)

enum class RiskLevel {
    LOW, MEDIUM, HIGH, VERY_HIGH
}

data class InvestmentAnalysis(
    val project: InvestmentProject,
    val npv: BigDecimal,
    val irr: Double,
    val paybackPeriod: Double,
    val profitabilityIndex: Double,
    val modifiedIrr: Double,
    val sensitivityAnalysis: SensitivityAnalysis,
    val recommendation: InvestmentRecommendation
)

data class SensitivityAnalysis(
    val npvAtVariousRates: Map<Double, BigDecimal>,
    val breakEvenDiscountRate: Double,
    val worstCaseNpv: BigDecimal,
    val bestCaseNpv: BigDecimal,
    val expectedNpv: BigDecimal
)

data class InvestmentRecommendation(
    val shouldInvest: Boolean,
    val confidence: Double,
    val reasoning: String,
    val risks: List<String>,
    val alternatives: List<String>
)

// features/finance/domain/calculators/InvestmentCalculator.kt
@Singleton
class InvestmentCalculator @Inject constructor(
    private val financialCalculator: FinancialCalculator
) {
    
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
        }.reduce { acc, value -> acc + value }
        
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
        }.reduce { acc, value -> acc + value }
        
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
        }.reduce { acc, value -> acc + value }
        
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
                append("Strong profitability index of ${profitabilityIndex.format(2)}. ")
            } else if (profitabilityIndex > 1.0) {
                append("Acceptable profitability index of ${profitabilityIndex.format(2)}. ")
            } else {
                append("Poor profitability index of ${profitabilityIndex.format(2)}. ")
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
}
Step 4: Banking and Credit System
kotlin// features/finance/domain/models/BankingModels.kt
package com.businessempire.mbatycoon.features.finance.domain.models

data class CreditFacility(
    val id: String,
    val type: CreditType,
    val lender: String,
    val principalAmount: BigDecimal,
    val outstandingBalance: BigDecimal,
    val interestRate: Double,
    val maturityDate: LocalDateTime,
    val collateral: String?,
    val covenants: List<Covenant>,
    val paymentSchedule: PaymentSchedule
)

enum class CreditType {
    TERM_LOAN,
    REVOLVING_CREDIT,
    OVERDRAFT,
    TRADE_CREDIT,
    ASSET_FINANCING,
    BONDS,
    CONVERTIBLE_DEBT
}

data class Covenant(
    val type: CovenantType,
    val threshold: Double,
    val currentValue: Double,
    val isCompliant: Boolean
)

enum class CovenantType {
    DEBT_TO_EQUITY,
    CURRENT_RATIO,
    INTEREST_COVERAGE,
    MINIMUM_CASH,
    MAX_CAPEX
}

data class PaymentSchedule(
    val frequency: PaymentFrequency,
    val nextPaymentDate: LocalDateTime,
    val paymentAmount: BigDecimal,
    val remainingPayments: Int
)

enum class PaymentFrequency {
    DAILY, WEEKLY, MONTHLY, QUARTERLY, SEMI_ANNUAL, ANNUAL, BULLET
}

data class LoanApplication(
    val amount: BigDecimal,
    val purpose: LoanPurpose,
    val term: Int, // months
    val requestedRate: Double?,
    val collateralOffered: List<CollateralItem>,
    val financials: FinancialStatement
)

enum class LoanPurpose {
    WORKING_CAPITAL,
    EQUIPMENT,
    EXPANSION,
    ACQUISITION,
    DEBT_REFINANCING,
    R_AND_D
}

data class CollateralItem(
    val type: CollateralType,
    val description: String,
    val valuationAmount: BigDecimal,
    val loanToValue: Double
)

enum class CollateralType {
    REAL_ESTATE,
    EQUIPMENT,
    INVENTORY,
    RECEIVABLES,
    INTELLECTUAL_PROPERTY,
    SECURITIES
}

// features/finance/domain/services/BankingService.kt
@Singleton
class BankingService @Inject constructor(
    private val creditRepository: CreditRepository,
    private val financialRepository: FinancialRepository,
    private val riskAssessment: RiskAssessmentService
) {
    
    suspend fun applyForLoan(
        application: LoanApplication,
        company: Company
    ): LoanApplicationResult {
        // Assess creditworthiness
        val creditScore = calculateCreditScore(company, application.financials)
        
        // Determine loan terms
        val offeredRate = determineInterestRate(
            creditScore,
            application.purpose,
            application.collateralOffered
        )
        
        // Check loan capacity
        val maxLoanAmount = calculateMaxLoanAmount(
            application.financials,
            offeredRate
        )
        
        val isApproved = application.amount <= maxLoanAmount &&
                        creditScore >= getMinimumScore(application.purpose)
        
        return if (isApproved) {
            LoanApplicationResult.Approved(
                amount = application.amount,
                rate = offeredRate,
                term = application.term,
                monthlyPayment = calculateMonthlyPayment(
                    application.amount,
                    offeredRate,
                    application.term
                ),
                fees = calculateLoanFees(application.amount),
                covenants = generateCovenants(application.financials)
            )
        } else {
            LoanApplicationResult.Declined(
                reason = determineDeclineReason(creditScore, maxLoanAmount, application),
                suggestions = generateImprovementSuggestions(creditScore, application.financials)
            )
        }
    }
    
    private fun calculateCreditScore(
        company: Company,
        financials: FinancialStatement
    ): Int {
        var score = 500 // Base score
        
        // Financial metrics (40%)
        val ratios = financials.ratios
        score += when {
            ratios.liquidity.currentRatio > 2.0 -> 50
            ratios.liquidity.currentRatio > 1.5 -> 30
            ratios.liquidity.currentRatio > 1.0 -> 10
            else -> -20
        }
        
        score += when {
            ratios.leverage.debtToEquity < 0.5 -> 50
            ratios.leverage.debtToEquity < 1.0 -> 30
            ratios.leverage.debtToEquity < 1.5 -> 10
            else -> -20
        }
        
        score += when {
            ratios.profitability.netMargin > 15 -> 40
            ratios.profitability.netMargin > 10 -> 25
            ratios.profitability.netMargin > 5 -> 15
            ratios.profitability.netMargin > 0 -> 5
            else -> -30
        }
        
        // Business factors (30%)
        score += when (company.level) {
            in 1..5 -> 10
            in 6..10 -> 20
            in 11..20 -> 35
            else -> 50
        }
        
        score += when (company.industry) {
            Industry.TECHNOLOGY -> 40
            Industry.HEALTHCARE -> 35
            Industry.FINANCE -> 35
            Industry.MANUFACTURING -> 25
            Industry.RETAIL -> 20
            else -> 15
        }
        
        // Payment history (30%)
        val paymentHistory = creditRepository.getPaymentHistory(company.id)
        score += calculatePaymentHistoryScore(paymentHistory)
        
        return score.coerceIn(300, 850)
    }
    
    private fun calculateMonthlyPayment(
        principal: BigDecimal,
        annualRate: Double,
        termMonths: Int
    ): BigDecimal {
        val monthlyRate = annualRate / 12
        val factor = (1 + monthlyRate).pow(termMonths)
        
        return principal.multiply(
            BigDecimal.fromDouble(monthlyRate * factor / (factor - 1))
        )
    }
}
Step 5: Financial Dashboard ViewModel
kotlin// features/finance/presentation/FinanceViewModel.kt
package com.businessempire.mbatycoon.features.finance.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.businessempire.mbatycoon.features.finance.domain.models.*
import com.businessempire.mbatycoon.features.finance.domain.services.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FinanceViewModel @Inject constructor(
    private val financialRepository: FinancialRepository,
    private val bankingService: BankingService,
    private val investmentCalculator: InvestmentCalculator,
    private val budgetService: BudgetService
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()
    
    init {
        loadFinancialData()
    }
    
    private fun loadFinancialData() {
        viewModelScope.launch {
            combine(
                financialRepository.getCurrentStatement(),
                financialRepository.getCreditFacilities(),
                financialRepository.getInvestmentProjects(),
                financialRepository.getBudgets()
            ) { statement, facilities, projects, budgets ->
                FinanceUiState(
                    financialStatement = statement,
                    creditFacilities = facilities,
                    investmentProjects = projects,
                    budgets = budgets,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
    
    fun analyzeInvestment(project: InvestmentProject) {
        viewModelScope.launch {
            val analysis = investmentCalculator.analyzeInvestment(project)
            _uiState.update { state ->
                state.copy(
                    currentAnalysis = analysis,
                    showAnalysisDialog = true
                )
            }
        }
    }
    
    fun applyForLoan(application: LoanApplication) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingLoan = true) }
            
            val company = // Get current company
            val result = bankingService.applyForLoan(application, company)
            
            _uiState.update { state ->
                state.copy(
                    loanApplicationResult = result,
                    isProcessingLoan = false,
                    showLoanResultDialog = true
                )
            }
        }
    }
    
    fun createBudget(budget: Budget) {
        viewModelScope.launch {
            budgetService.createBudget(budget)
            // Refresh will happen automatically through Flow
        }
    }
    
    fun exportFinancialStatements() {
        viewModelScope.launch {
            val statements = financialRepository.getYearStatements()
            // Generate PDF or CSV export
            exportService.exportStatements(statements)
        }
    }
}

data class FinanceUiState(
    val financialStatement: FinancialStatement? = null,
    val creditFacilities: List<CreditFacility> = emptyList(),
    val investmentProjects: List<InvestmentProject> = emptyList(),
    val budgets: List<Budget> = emptyList(),
    val currentAnalysis: InvestmentAnalysis? = null,
    val loanApplicationResult: LoanApplicationResult? = null,
    val isLoading: Boolean = true,
    val isProcessingLoan: Boolean = false,
    val showAnalysisDialog: Boolean = false,
    val showLoanResultDialog: Boolean = false,
    val error: String? = null
)
Next Steps:

Implement budget tracking system
Add financial forecasting
Create tax calculation system
Implement dividend policy
Proceed to MARKETING_MODULE.md