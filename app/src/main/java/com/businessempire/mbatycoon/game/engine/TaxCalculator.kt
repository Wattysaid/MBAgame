package com.businessempire.mbatycoon.game.engine

import com.businessempire.mbatycoon.core.domain.models.financial.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaxCalculator @Inject constructor() {

    private val taxSchedules = initializeTaxSchedules()

    fun calculateCorporateTax(
        taxableIncome: BigDecimal,
        jurisdiction: TaxJurisdiction,
        deductions: List<TaxDeduction> = emptyList()
    ): TaxCalculation {
        val schedule = taxSchedules[jurisdiction] ?: getDefaultSchedule()

        // Calculate total deductions
        val totalDeductions = deductions.sumOf { it.amount } + schedule.standardDeduction

        // Calculate taxable income after deductions
        val adjustedTaxableIncome = (taxableIncome - totalDeductions).coerceAtLeast(BigDecimal.ZERO)

        // Calculate tax liability using progressive brackets
        val taxLiability = calculateProgressiveTax(adjustedTaxableIncome, schedule.brackets)

        // Calculate effective and marginal tax rates
        val effectiveTaxRate = if (taxableIncome > BigDecimal.ZERO) {
            (taxLiability.divide(taxableIncome, 4) * BigDecimal(100)).toDouble()
        } else 0.0

        val marginalTaxRate = getMarginalTaxRate(adjustedTaxableIncome, schedule.brackets)

        return TaxCalculation(
            jurisdiction = jurisdiction,
            taxableIncome = taxableIncome,
            taxBrackets = schedule.brackets,
            deductions = deductions,
            totalDeductions = totalDeductions,
            taxLiability = taxLiability,
            effectiveTaxRate = effectiveTaxRate,
            marginalTaxRate = marginalTaxRate
        )
    }

    fun calculatePersonalTax(
        taxableIncome: BigDecimal,
        jurisdiction: TaxJurisdiction,
        filingStatus: FilingStatus = FilingStatus.SINGLE,
        deductions: List<TaxDeduction> = emptyList()
    ): TaxCalculation {
        // For simplicity, using corporate tax rates for personal tax
        // In a full implementation, this would have separate personal tax brackets
        return calculateCorporateTax(taxableIncome, jurisdiction, deductions)
    }

    fun getStandardDeductions(jurisdiction: TaxJurisdiction): BigDecimal {
        return taxSchedules[jurisdiction]?.standardDeduction ?: BigDecimal(10000)
    }

    fun getTaxBrackets(jurisdiction: TaxJurisdiction): List<TaxBracket> {
        return taxSchedules[jurisdiction]?.brackets ?: getDefaultSchedule().brackets
    }

    fun calculateDeferredTax(
        temporaryDifference: BigDecimal,
        taxRate: Double
    ): BigDecimal {
        return temporaryDifference * BigDecimal(taxRate)
    }

    fun calculateTaxShield(
        deductibleExpense: BigDecimal,
        taxRate: Double
    ): BigDecimal {
        return deductibleExpense * BigDecimal(taxRate)
    }

    private fun calculateProgressiveTax(
        taxableIncome: BigDecimal,
        brackets: List<TaxBracket>
    ): BigDecimal {
        var remainingIncome = taxableIncome
        var totalTax = BigDecimal.ZERO

        for (bracket in brackets.sortedBy { it.minIncome }) {
            if (remainingIncome <= BigDecimal.ZERO) break

            val bracketMax = bracket.maxIncome ?: BigDecimal("999999999") // Very large number for open-ended brackets
            val taxableInBracket = minOf(remainingIncome, bracketMax - bracket.minIncome)

            if (taxableInBracket > BigDecimal.ZERO) {
                val taxInBracket = taxableInBracket * BigDecimal(bracket.rate)
                totalTax += taxInBracket
                remainingIncome -= taxableInBracket
            }
        }

        return totalTax
    }

    private fun getMarginalTaxRate(
        taxableIncome: BigDecimal,
        brackets: List<TaxBracket>
    ): Double {
        return brackets.sortedBy { it.minIncome }
            .lastOrNull { taxableIncome >= it.minIncome }
            ?.rate ?: 0.0
    }

    private fun initializeTaxSchedules(): Map<TaxJurisdiction, TaxRateSchedule> {
        return mapOf(
            TaxJurisdiction.UNITED_STATES to TaxRateSchedule(
                jurisdiction = TaxJurisdiction.UNITED_STATES,
                brackets = listOf(
                    TaxBracket(BigDecimal.ZERO, BigDecimal(50000), 0.15),
                    TaxBracket(BigDecimal(50000), BigDecimal(100000), 0.25),
                    TaxBracket(BigDecimal(100000), BigDecimal(200000), 0.34),
                    TaxBracket(BigDecimal(200000), BigDecimal(500000), 0.39),
                    TaxBracket(BigDecimal(500000), null, 0.40)
                ),
                standardDeduction = BigDecimal(10000),
                corporateTaxRate = 0.21,
                lastUpdated = LocalDateTime(2024, 1, 1, 0, 0, 0)
            ),

            TaxJurisdiction.UNITED_KINGDOM to TaxRateSchedule(
                jurisdiction = TaxJurisdiction.UNITED_KINGDOM,
                brackets = listOf(
                    TaxBracket(BigDecimal.ZERO, BigDecimal(50000), 0.19),
                    TaxBracket(BigDecimal(50000), null, 0.25)
                ),
                standardDeduction = BigDecimal(12000),
                corporateTaxRate = 0.25,
                lastUpdated = LocalDateTime(2024, 1, 1, 0, 0, 0)
            ),

            TaxJurisdiction.GERMANY to TaxRateSchedule(
                jurisdiction = TaxJurisdiction.GERMANY,
                brackets = listOf(
                    TaxBracket(BigDecimal.ZERO, BigDecimal(30000), 0.15),
                    TaxBracket(BigDecimal(30000), BigDecimal(70000), 0.25),
                    TaxBracket(BigDecimal(70000), BigDecimal(150000), 0.35),
                    TaxBracket(BigDecimal(150000), null, 0.45)
                ),
                standardDeduction = BigDecimal(8000),
                corporateTaxRate = 0.30,
                lastUpdated = LocalDateTime(2024, 1, 1, 0, 0, 0)
            ),

            TaxJurisdiction.JAPAN to TaxRateSchedule(
                jurisdiction = TaxJurisdiction.JAPAN,
                brackets = listOf(
                    TaxBracket(BigDecimal.ZERO, BigDecimal(8000000), 0.15),
                    TaxBracket(BigDecimal(8000000), BigDecimal(16000000), 0.20),
                    TaxBracket(BigDecimal(16000000), BigDecimal(32000000), 0.26),
                    TaxBracket(BigDecimal(32000000), null, 0.33)
                ),
                standardDeduction = BigDecimal(650000),
                corporateTaxRate = 0.23,
                lastUpdated = LocalDateTime(2024, 1, 1, 0, 0, 0)
            ),

            TaxJurisdiction.CANADA to TaxRateSchedule(
                jurisdiction = TaxJurisdiction.CANADA,
                brackets = listOf(
                    TaxBracket(BigDecimal.ZERO, BigDecimal(50000), 0.15),
                    TaxBracket(BigDecimal(50000), BigDecimal(100000), 0.20),
                    TaxBracket(BigDecimal(100000), BigDecimal(165000), 0.26),
                    TaxBracket(BigDecimal(165000), null, 0.29)
                ),
                standardDeduction = BigDecimal(15000),
                corporateTaxRate = 0.27,
                lastUpdated = LocalDateTime(2024, 1, 1, 0, 0, 0)
            ),

            TaxJurisdiction.AUSTRALIA to TaxRateSchedule(
                jurisdiction = TaxJurisdiction.AUSTRALIA,
                brackets = listOf(
                    TaxBracket(BigDecimal.ZERO, BigDecimal(50000), 0.25),
                    TaxBracket(BigDecimal(50000), BigDecimal(200000), 0.30),
                    TaxBracket(BigDecimal(200000), null, 0.35)
                ),
                standardDeduction = BigDecimal(20000),
                corporateTaxRate = 0.30,
                lastUpdated = LocalDateTime(2024, 1, 1, 0, 0, 0)
            ),

            TaxJurisdiction.SINGAPORE to TaxRateSchedule(
                jurisdiction = TaxJurisdiction.SINGAPORE,
                brackets = listOf(
                    TaxBracket(BigDecimal.ZERO, null, 0.17)
                ),
                standardDeduction = BigDecimal(0),
                corporateTaxRate = 0.17,
                lastUpdated = LocalDateTime(2024, 1, 1, 0, 0, 0)
            ),

            TaxJurisdiction.UNITED_ARAB_EMIRATES to TaxRateSchedule(
                jurisdiction = TaxJurisdiction.UNITED_ARAB_EMIRATES,
                brackets = listOf(
                    TaxBracket(BigDecimal.ZERO, null, 0.0)
                ),
                standardDeduction = BigDecimal(0),
                corporateTaxRate = 0.0,
                lastUpdated = LocalDateTime(2024, 1, 1, 0, 0, 0)
            )
        )
    }

    private fun getDefaultSchedule(): TaxRateSchedule {
        return TaxRateSchedule(
            jurisdiction = TaxJurisdiction.UNITED_STATES,
            brackets = listOf(
                TaxBracket(BigDecimal.ZERO, BigDecimal(100000), 0.25),
                TaxBracket(BigDecimal(100000), null, 0.35)
            ),
            standardDeduction = BigDecimal(10000),
            corporateTaxRate = 0.25,
            lastUpdated = LocalDateTime(2024, 1, 1, 0, 0, 0)
        )
    }

    enum class FilingStatus {
        SINGLE,
        MARRIED_FILING_JOINTLY,
        MARRIED_FILING_SEPARATELY,
        HEAD_OF_HOUSEHOLD
    }
}