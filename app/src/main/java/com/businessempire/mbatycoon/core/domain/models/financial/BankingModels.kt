package com.businessempire.mbatycoon.core.domain.models.financial

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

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
    val paymentSchedule: PaymentSchedule,
    val status: CreditStatus = CreditStatus.ACTIVE,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class CreditType {
    TERM_LOAN,
    REVOLVING_CREDIT,
    OVERDRAFT,
    TRADE_CREDIT,
    ASSET_FINANCING,
    BONDS,
    CONVERTIBLE_DEBT,
    VENTURE_DEBT
}

enum class CreditStatus {
    ACTIVE,
    PAID_OFF,
    DEFAULTED,
    RESTRUCTURED
}

data class Covenant(
    val type: CovenantType,
    val threshold: Double,
    val currentValue: Double,
    val isCompliant: Boolean,
    val description: String
)

enum class CovenantType {
    DEBT_TO_EQUITY,
    CURRENT_RATIO,
    INTEREST_COVERAGE,
    MINIMUM_CASH,
    MAX_CAPEX,
    MAX_LEVERAGE,
    MIN_PROFITABILITY
}

data class PaymentSchedule(
    val frequency: PaymentFrequency,
    val nextPaymentDate: LocalDateTime,
    val paymentAmount: BigDecimal,
    val remainingPayments: Int,
    val totalPayments: Int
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
    val businessPlan: String,
    val financials: FinancialStatement,
    val submittedAt: LocalDateTime = LocalDateTime.now()
)

enum class LoanPurpose {
    WORKING_CAPITAL,
    EQUIPMENT,
    EXPANSION,
    ACQUISITION,
    DEBT_REFINANCING,
    R_AND_D,
    MARKETING,
    INVENTORY,
    REAL_ESTATE
}

data class CollateralItem(
    val type: CollateralType,
    val description: String,
    val valuationAmount: BigDecimal,
    val loanToValue: Double,
    val condition: String
)

enum class CollateralType {
    REAL_ESTATE,
    EQUIPMENT,
    INVENTORY,
    RECEIVABLES,
    INTELLECTUAL_PROPERTY,
    SECURITIES,
    VEHICLES,
    CASH_DEPOSITS
}

sealed class LoanApplicationResult {
    data class Approved(
        val amount: BigDecimal,
        val rate: Double,
        val term: Int,
        val monthlyPayment: BigDecimal,
        val fees: BigDecimal,
        val covenants: List<Covenant>,
        val conditions: List<String>
    ) : LoanApplicationResult()

    data class Declined(
        val reason: String,
        val suggestions: List<String>,
        val alternativeOptions: List<String>
    ) : LoanApplicationResult()

    data class Pending(
        val estimatedDecisionDate: LocalDateTime,
        val additionalRequirements: List<String>
    ) : LoanApplicationResult()
}

data class CreditScore(
    val score: Int, // 300-850
    val rating: CreditRating,
    val factors: Map<String, Int>,
    val recommendations: List<String>,
    val calculatedAt: LocalDateTime = LocalDateTime.now()
)

enum class CreditRating {
    POOR, FAIR, GOOD, EXCELLENT
}