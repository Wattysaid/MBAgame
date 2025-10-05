package com.businessempire.mbatycoon.game.engine

import com.businessempire.mbatycoon.core.domain.models.Company
import com.businessempire.mbatycoon.core.domain.models.financial.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import com.ionspin.kotlin.bignum.decimal.RoundingMode
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.plus
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class BankingService @Inject constructor(
    private val financialCalculator: FinancialCalculator
) {

    private val decimalMode = DecimalMode(
        decimalPrecision = 4,
        roundingMode = RoundingMode.ROUND_HALF_UP
    )

    fun applyForLoan(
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
                        creditScore.score >= getMinimumScore(application.purpose)

        return if (isApproved) {
            val monthlyPayment = financialCalculator.calculateLoanPayment(
                application.amount,
                offeredRate,
                application.term
            )

            val covenants = generateCovenants(application.financials)

            LoanApplicationResult.Approved(
                amount = application.amount,
                rate = offeredRate,
                term = application.term,
                monthlyPayment = monthlyPayment,
                fees = calculateLoanFees(application.amount),
                covenants = covenants,
                conditions = generateConditions(application.purpose)
            )
        } else {
            LoanApplicationResult.Declined(
                reason = determineDeclineReason(creditScore, maxLoanAmount, application),
                suggestions = generateImprovementSuggestions(creditScore, application.financials),
                alternativeOptions = suggestAlternatives(application.purpose)
            )
        }
    }

    private fun calculateCreditScore(
        company: Company,
        financials: FinancialStatement
    ): CreditScore {
        var score = 500 // Base score

        // Financial metrics (40%)
        val ratios = financials.ratios

        // Liquidity ratios
        score += when {
            ratios.liquidity.currentRatio > 2.0 -> 50
            ratios.liquidity.currentRatio > 1.5 -> 30
            ratios.liquidity.currentRatio > 1.0 -> 10
            else -> -20
        }

        // Leverage ratios
        score += when {
            ratios.leverage.debtToEquity < 0.5 -> 50
            ratios.leverage.debtToEquity < 1.0 -> 30
            ratios.leverage.debtToEquity < 1.5 -> 10
            else -> -20
        }

        // Profitability ratios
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
            com.businessempire.mbatycoon.core.domain.models.Industry.TECHNOLOGY -> 40
            com.businessempire.mbatycoon.core.domain.models.Industry.HEALTHCARE -> 35
            com.businessempire.mbatycoon.core.domain.models.Industry.FINANCE -> 35
            com.businessempire.mbatycoon.core.domain.models.Industry.MANUFACTURING -> 25
            com.businessempire.mbatycoon.core.domain.models.Industry.RETAIL -> 20
            else -> 15
        }

        // Market factors (20%)
        score += when {
            company.marketShare > 0.1 -> 30 // >10% market share
            company.marketShare > 0.05 -> 20 // >5% market share
            company.marketShare > 0.01 -> 10 // >1% market share
            else -> 0
        }

        score += when (company.creditRating) {
            com.businessempire.mbatycoon.core.domain.models.CreditRating.AAA -> 40
            com.businessempire.mbatycoon.core.domain.models.CreditRating.AA -> 30
            com.businessempire.mbatycoon.core.domain.models.CreditRating.A -> 20
            com.businessempire.mbatycoon.core.domain.models.CreditRating.BBB -> 10
            else -> -20
        }

        // Random variation (±50 points)
        score += Random.nextInt(-50, 51)

        val finalScore = score.coerceIn(300, 850)
        val rating = when {
            finalScore >= 740 -> CreditRating.EXCELLENT
            finalScore >= 670 -> CreditRating.GOOD
            finalScore >= 580 -> CreditRating.FAIR
            else -> CreditRating.POOR
        }

        val factors = mapOf(
            "Liquidity" to (ratios.liquidity.currentRatio * 100).toInt(),
            "Leverage" to ((1 / (ratios.leverage.debtToEquity + 0.01)) * 100).toInt(),
            "Profitability" to ratios.profitability.netMargin.toInt(),
            "Company Level" to company.level,
            "Market Share" to (company.marketShare * 1000).toInt()
        )

        val recommendations = generateCreditRecommendations(rating, factors)

        return CreditScore(
            score = finalScore,
            rating = rating,
            factors = factors,
            recommendations = recommendations
        )
    }

    private fun determineInterestRate(
        creditScore: CreditScore,
        purpose: LoanPurpose,
        collateral: List<CollateralItem>
    ): Double {
        // Base rate based on credit score
        val baseRate = when (creditScore.rating) {
            CreditRating.EXCELLENT -> 0.045 // 4.5%
            CreditRating.GOOD -> 0.065 // 6.5%
            CreditRating.FAIR -> 0.085 // 8.5%
            CreditRating.POOR -> 0.125 // 12.5%
        }

        // Purpose adjustment
        val purposeMultiplier = when (purpose) {
            LoanPurpose.WORKING_CAPITAL -> 1.0
            LoanPurpose.EQUIPMENT -> 1.1
            LoanPurpose.EXPANSION -> 1.15
            LoanPurpose.ACQUISITION -> 1.25
            LoanPurpose.R_AND_D -> 1.2
            else -> 1.0
        }

        // Collateral adjustment
        val collateralAdjustment = if (collateral.isNotEmpty()) {
            val totalLtv = collateral.sumOf { it.loanToValue } / collateral.size
            when {
                totalLtv < 0.5 -> -0.01 // Reduce rate for good collateral
                totalLtv < 0.7 -> 0.0
                else -> 0.01 // Increase rate for weak collateral
            }
        } else 0.02 // No collateral penalty

        return (baseRate * purposeMultiplier + collateralAdjustment).coerceIn(0.03, 0.25)
    }

    private fun calculateMaxLoanAmount(
        financials: FinancialStatement,
        rate: Double
    ): BigDecimal {
        val assets = financials.balanceSheet.assets.total
        val liabilities = financials.balanceSheet.liabilities.total
        val equity = financials.balanceSheet.equity.total

        // Debt capacity based on various ratios
        val debtToEquityCapacity = equity * BigDecimal("2.0") // Max 2:1 debt-to-equity
        val debtToAssetsCapacity = assets * BigDecimal("0.6") // Max 60% debt-to-assets
        val cashFlowCapacity = calculateCashFlowCapacity(financials, rate)

        // Return the minimum of all capacity calculations
        return minOf(debtToEquityCapacity, debtToAssetsCapacity, cashFlowCapacity)
            .coerceAtLeast(BigDecimal.ZERO)
    }

    private fun calculateCashFlowCapacity(
        financials: FinancialStatement,
        rate: Double
    ): BigDecimal {
        // Simplified debt service coverage ratio calculation
        val operatingCashFlow = financials.cashFlowStatement.operatingActivities.net
        val existingDebtService = BigDecimal("10000") // Placeholder for existing debt payments

        val availableCashFlow = operatingCashFlow - existingDebtService
        val requiredDscr = 1.25 // Minimum debt service coverage ratio

        if (availableCashFlow <= BigDecimal.ZERO) return BigDecimal.ZERO

        // Estimate loan amount based on cash flow capacity
        // This is a simplified calculation
        return availableCashFlow * BigDecimal.fromDouble(requiredDscr / (rate / 12))
    }

    private fun getMinimumScore(purpose: LoanPurpose): Int {
        return when (purpose) {
            LoanPurpose.WORKING_CAPITAL -> 550
            LoanPurpose.EQUIPMENT -> 580
            LoanPurpose.EXPANSION -> 620
            LoanPurpose.ACQUISITION -> 680
            LoanPurpose.R_AND_D -> 650
            else -> 600
        }
    }

    private fun calculateLoanFees(amount: BigDecimal): BigDecimal {
        // 1-2% origination fee
        return amount * BigDecimal.fromDouble(Random.nextDouble(0.01, 0.02))
    }

    private fun generateCovenants(financials: FinancialStatement): List<Covenant> {
        return listOf(
            Covenant(
                type = CovenantType.CURRENT_RATIO,
                threshold = 1.2,
                currentValue = financials.ratios.liquidity.currentRatio,
                isCompliant = financials.ratios.liquidity.currentRatio >= 1.2,
                description = "Maintain current ratio above 1.2:1"
            ),
            Covenant(
                type = CovenantType.DEBT_TO_EQUITY,
                threshold = 2.0,
                currentValue = financials.ratios.leverage.debtToEquity,
                isCompliant = financials.ratios.leverage.debtToEquity <= 2.0,
                description = "Keep debt-to-equity ratio below 2.0:1"
            ),
            Covenant(
                type = CovenantType.INTEREST_COVERAGE,
                threshold = 3.0,
                currentValue = financials.ratios.leverage.interestCoverage,
                isCompliant = financials.ratios.leverage.interestCoverage >= 3.0,
                description = "Maintain interest coverage ratio above 3.0x"
            )
        )
    }

    private fun generateConditions(purpose: LoanPurpose): List<String> {
        val conditions = mutableListOf<String>()

        conditions.add("Provide quarterly financial statements")
        conditions.add("Maintain required insurance coverage")

        when (purpose) {
            LoanPurpose.EQUIPMENT -> {
                conditions.add("Equipment must be pledged as collateral")
                conditions.add("Provide equipment purchase contracts")
            }
            LoanPurpose.REAL_ESTATE -> {
                conditions.add("Property appraisal required")
                conditions.add("Title insurance mandatory")
            }
            LoanPurpose.ACQUISITION -> {
                conditions.add("Due diligence report required")
                conditions.add("Legal opinion on transaction")
            }
        }

        return conditions
    }

    private fun determineDeclineReason(
        creditScore: CreditScore,
        maxLoanAmount: BigDecimal,
        application: LoanApplication
    ): String {
        return when {
            creditScore.score < getMinimumScore(application.purpose) ->
                "Insufficient credit score (${creditScore.score}) for ${application.purpose.name.lowercase()} loan"
            application.amount > maxLoanAmount ->
                "Requested amount exceeds borrowing capacity (${formatCurrency(maxLoanAmount)})"
            else -> "Loan application does not meet bank lending criteria"
        }
    }

    private fun generateImprovementSuggestions(
        creditScore: CreditScore,
        financials: FinancialStatement
    ): List<String> {
        val suggestions = mutableListOf<String>()

        if (financials.ratios.liquidity.currentRatio < 1.2) {
            suggestions.add("Improve liquidity by reducing inventory or collecting receivables faster")
        }

        if (financials.ratios.leverage.debtToEquity > 2.0) {
            suggestions.add("Reduce leverage by paying down existing debt or increasing equity")
        }

        if (financials.ratios.profitability.netMargin < 5.0) {
            suggestions.add("Focus on improving profitability through cost control or revenue growth")
        }

        if (creditScore.score < 650) {
            suggestions.add("Build credit history by maintaining good payment records")
            suggestions.add("Consider smaller loan amounts to establish credit")
        }

        suggestions.add("Provide additional collateral to improve loan terms")
        suggestions.add("Consider alternative financing options like venture capital")

        return suggestions
    }

    private fun suggestAlternatives(purpose: LoanPurpose): List<String> {
        return when (purpose) {
            LoanPurpose.WORKING_CAPITAL -> listOf(
                "Line of credit with lower initial amount",
                "Invoice financing",
                "Business credit cards"
            )
            LoanPurpose.EQUIPMENT -> listOf(
                "Equipment leasing",
                "SBA loans",
                "Vendor financing"
            )
            LoanPurpose.EXPANSION -> listOf(
                "Venture capital investment",
                "Angel investor funding",
                "Crowdfunding campaigns"
            )
            else -> listOf(
                "Alternative lenders",
                "Government loan programs",
                "Equity financing"
            )
        }
    }

    private fun generateCreditRecommendations(
        rating: CreditRating,
        factors: Map<String, Int>
    ): List<String> {
        val recommendations = mutableListOf<String>()

        when (rating) {
            CreditRating.POOR -> {
                recommendations.add("Focus on improving financial ratios")
                recommendations.add("Consider credit counseling services")
                recommendations.add("Start with smaller financing amounts")
            }
            CreditRating.FAIR -> {
                recommendations.add("Continue improving liquidity and profitability")
                recommendations.add("Consider providing additional collateral")
                recommendations.add("Explore SBA loan programs")
            }
            CreditRating.GOOD -> {
                recommendations.add("Maintain strong financial performance")
                recommendations.add("Consider larger financing opportunities")
            }
            CreditRating.EXCELLENT -> {
                recommendations.add("Access to premium financing terms available")
                recommendations.add("Consider investment banking services")
            }
        }

        return recommendations
    }

    private fun formatCurrency(amount: BigDecimal): String {
        return "$${amount.toString()}"
    }
}