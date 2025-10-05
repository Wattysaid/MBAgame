package com.businessempire.mbatycoon.core.domain.models.financial

import com.ionspin.kotlin.bignum.decimal.BigDecimal

data class TaxCalculation(
    val jurisdiction: TaxJurisdiction,
    val taxableIncome: BigDecimal,
    val taxBrackets: List<TaxBracket>,
    val deductions: List<TaxDeduction>,
    val totalDeductions: BigDecimal,
    val taxLiability: BigDecimal,
    val effectiveTaxRate: Double,
    val marginalTaxRate: Double
)

data class TaxBracket(
    val minIncome: BigDecimal,
    val maxIncome: BigDecimal?,
    val rate: Double,
    val taxAmount: BigDecimal = BigDecimal.ZERO
)

data class TaxDeduction(
    val type: DeductionType,
    val amount: BigDecimal,
    val description: String
)

enum class DeductionType {
    STANDARD_DEDUCTION,
    BUSINESS_EXPENSES,
    DEPRECIATION,
    INTEREST_EXPENSE,
    CHARITABLE_CONTRIBUTIONS,
    EMPLOYEE_BENEFITS,
    RESEARCH_AND_DEVELOPMENT,
    OTHER
}

enum class TaxJurisdiction {
    UNITED_STATES,
    UNITED_KINGDOM,
    GERMANY,
    JAPAN,
    CANADA,
    AUSTRALIA,
    SINGAPORE,
    UNITED_ARAB_EMIRATES
}

data class TaxRateSchedule(
    val jurisdiction: TaxJurisdiction,
    val brackets: List<TaxBracket>,
    val standardDeduction: BigDecimal,
    val corporateTaxRate: Double,
    val lastUpdated: kotlinx.datetime.LocalDateTime
)