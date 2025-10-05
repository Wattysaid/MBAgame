package com.businessempire.mbatycoon

import com.businessempire.mbatycoon.core.domain.models.financial.TaxJurisdiction
import com.businessempire.mbatycoon.game.engine.TaxCalculator
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TaxCalculatorTest {

    private lateinit var taxCalculator: TaxCalculator

    @Before
    fun setup() {
        taxCalculator = TaxCalculator()
    }

    @Test
    fun `calculateCorporateTax for US jurisdiction with progressive brackets`() {
        // Given
        val taxableIncome = BigDecimal(150000) // Falls into multiple brackets
        val jurisdiction = TaxJurisdiction.UNITED_STATES

        // When
        val taxCalculation = taxCalculator.calculateCorporateTax(taxableIncome, jurisdiction)

        // Then
        assertEquals(jurisdiction, taxCalculation.jurisdiction)
        assertEquals(taxableIncome, taxCalculation.taxableIncome)
        assertTrue(taxCalculation.taxLiability > BigDecimal.ZERO)
        assertTrue(taxCalculation.effectiveTaxRate > 0.0)
        assertTrue(taxCalculation.marginalTaxRate > 0.0)
    }

    @Test
    fun `calculateCorporateTax for Singapore with flat rate`() {
        // Given
        val taxableIncome = BigDecimal(100000)
        val jurisdiction = TaxJurisdiction.SINGAPORE

        // When
        val taxCalculation = taxCalculator.calculateCorporateTax(taxableIncome, jurisdiction)

        // Then
        assertEquals(0.17, taxCalculation.marginalTaxRate, 0.01) // 17% flat rate
        val expectedTax = taxableIncome * BigDecimal(0.17)
        assertEquals(expectedTax, taxCalculation.taxLiability)
    }

    @Test
    fun `calculateCorporateTax for UAE with zero tax rate`() {
        // Given
        val taxableIncome = BigDecimal(100000)
        val jurisdiction = TaxJurisdiction.UNITED_ARAB_EMIRATES

        // When
        val taxCalculation = taxCalculator.calculateCorporateTax(taxableIncome, jurisdiction)

        // Then
        assertEquals(0.0, taxCalculation.marginalTaxRate, 0.01)
        assertEquals(BigDecimal.ZERO, taxCalculation.taxLiability)
    }

    @Test
    fun `calculateCorporateTax with deductions reduces taxable income`() {
        // Given
        val taxableIncome = BigDecimal(100000)
        val jurisdiction = TaxJurisdiction.UNITED_STATES
        val deductions = listOf(
            com.businessempire.mbatycoon.core.domain.models.financial.TaxDeduction(
                type = com.businessempire.mbatycoon.core.domain.models.financial.DeductionType.BUSINESS_EXPENSES,
                amount = BigDecimal(20000),
                description = "Business expenses"
            )
        )

        // When
        val taxCalculation = taxCalculator.calculateCorporateTax(taxableIncome, jurisdiction, deductions)

        // Then
        assertTrue(taxCalculation.totalDeductions >= BigDecimal(20000))
        assertEquals(taxableIncome - taxCalculation.totalDeductions, taxCalculation.taxableIncome)
    }

    @Test
    fun `getStandardDeductions returns correct amounts for different jurisdictions`() {
        // When & Then
        assertTrue(taxCalculator.getStandardDeductions(TaxJurisdiction.UNITED_STATES) > BigDecimal.ZERO)
        assertTrue(taxCalculator.getStandardDeductions(TaxJurisdiction.UNITED_KINGDOM) > BigDecimal.ZERO)
        assertEquals(BigDecimal.ZERO, taxCalculator.getStandardDeductions(TaxJurisdiction.SINGAPORE))
    }

    @Test
    fun `calculateTaxShield provides correct tax savings`() {
        // Given
        val deductibleExpense = BigDecimal(10000)
        val taxRate = 0.25

        // When
        val taxShield = taxCalculator.calculateTaxShield(deductibleExpense, taxRate)

        // Then
        val expectedShield = deductibleExpense * BigDecimal(taxRate)
        assertEquals(expectedShield, taxShield)
    }

    @Test
    fun `calculateDeferredTax handles temporary differences`() {
        // Given
        val temporaryDifference = BigDecimal(50000)
        val taxRate = 0.30

        // When
        val deferredTax = taxCalculator.calculateDeferredTax(temporaryDifference, taxRate)

        // Then
        val expectedDeferredTax = temporaryDifference * BigDecimal(taxRate)
        assertEquals(expectedDeferredTax, deferredTax)
    }

    @Test
    fun `progressive tax calculation works correctly for US brackets`() {
        // Given - Income that spans multiple brackets
        val taxableIncome = BigDecimal(300000) // Spans multiple US tax brackets
        val jurisdiction = TaxJurisdiction.UNITED_STATES

        // When
        val taxCalculation = taxCalculator.calculateCorporateTax(taxableIncome, jurisdiction)

        // Then
        // First $50,000 at 15%: $7,500
        // Next $50,000 at 25%: $12,500
        // Next $100,000 at 34%: $34,000
        // Next $100,000 at 39%: $39,000
        // Total: $93,000
        val expectedTax = BigDecimal(93000)
        assertEquals(expectedTax, taxCalculation.taxLiability)
    }
}