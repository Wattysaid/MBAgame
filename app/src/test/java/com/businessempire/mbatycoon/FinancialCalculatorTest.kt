package com.businessempire.mbatycoon

import com.businessempire.mbatycoon.game.engine.FinancialCalculator
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FinancialCalculatorTest {

    private lateinit var calculator: FinancialCalculator

    @Before
    fun setup() {
        calculator = FinancialCalculator()
    }

    @Test
    fun testCalculateNPV() {
        val initialInvestment = BigDecimal(1000)
        val cashFlows = listOf(
            BigDecimal(300),
            BigDecimal(400),
            BigDecimal(500),
            BigDecimal(600)
        )
        val discountRate = 0.1

        val npv = calculator.calculateNPV(initialInvestment, cashFlows, discountRate)

        // NPV should be positive for this investment
        assertTrue("NPV should be positive", npv > BigDecimal.ZERO)
    }

    @Test
    fun testCalculatePaybackPeriod() {
        val initialInvestment = BigDecimal(1000)
        val cashFlows = listOf(
            BigDecimal(300),
            BigDecimal(400),
            BigDecimal(500),
            BigDecimal(600)
        )

        val paybackPeriod = calculator.calculatePaybackPeriod(initialInvestment, cashFlows)

        // Payback should be between 2 and 3 years
        assertTrue("Payback period should be reasonable", paybackPeriod in 2.0..3.0)
    }

    @Test
    fun testCalculateROI() {
        val gain = BigDecimal(500)
        val cost = BigDecimal(1000)

        val roi = calculator.calculateROI(gain, cost)

        assertEquals("ROI should be 50%", 50.0, roi, 0.1)
    }

    @Test
    fun testCalculateBreakEven() {
        val fixedCosts = BigDecimal(10000)
        val pricePerUnit = BigDecimal(50)
        val variableCostPerUnit = BigDecimal(30)

        val breakEven = calculator.calculateBreakEven(fixedCosts, pricePerUnit, variableCostPerUnit)

        // Break-even should be 500 units (10000 / (50-30))
        assertEquals("Break-even should be 500 units", BigDecimal(500), breakEven)
    }

    @Test
    fun testCalculateLoanPayment() {
        val principal = BigDecimal(10000)
        val annualRate = 0.06 // 6%
        val termMonths = 60

        val monthlyPayment = calculator.calculateLoanPayment(principal, annualRate, termMonths)

        // Monthly payment should be reasonable
        assertTrue("Monthly payment should be positive", monthlyPayment > BigDecimal.ZERO)
        assertTrue("Monthly payment should be less than principal", monthlyPayment < principal)
    }
}