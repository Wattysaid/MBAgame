package com.businessempire.mbatycoon.game.engine

import com.google.common.truth.Truth.assertThat
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import org.junit.Before
import org.junit.Test

class FinancialCalculatorTest {
    
    private lateinit var calculator: FinancialCalculator
    
    @Before
    fun setup() {
        calculator = FinancialCalculator()
    }
    
    @Test
    fun `calculate NPV with positive cash flows returns correct value`() {
        // Given
        val initialInvestment = BigDecimal(10000)
        val cashFlows = listOf(
            BigDecimal(3000),
            BigDecimal(4000),
            BigDecimal(5000)
        )
        val discountRate = 0.1
        
        // When
        val npv = calculator.calculateNPV(initialInvestment, cashFlows, discountRate)
        
        // Then
        assertThat(npv.toDouble()).isWithin(0.01).of(9787.93)
    }
    
    @Test
    fun `calculate NPV with negative result`() {
        // Given
        val initialInvestment = BigDecimal(20000)
        val cashFlows = listOf(
            BigDecimal(2000),
            BigDecimal(3000),
            BigDecimal(4000)
        )
        val discountRate = 0.15
        
        // When
        val npv = calculator.calculateNPV(initialInvestment, cashFlows, discountRate)
        
        // Then
        assertThat(npv.toDouble()).isLessThan(0.0)
    }
    
    @Test
    fun `calculate IRR converges to correct rate`() {
        // Given
        val initialInvestment = BigDecimal(10000)
        val cashFlows = listOf(
            BigDecimal(3000),
            BigDecimal(4000),
            BigDecimal(5000),
            BigDecimal(2000)
        )
        
        // When
        val irr = calculator.calculateIRR(initialInvestment, cashFlows)
        
        // Then
        assertThat(irr).isWithin(0.001).of(0.1644) // 16.44%
    }
    
    @Test
    fun `calculate WACC with typical values`() {
        // Given
        val marketValueEquity = BigDecimal(1000000)
        val marketValueDebt = BigDecimal(500000)
        val costOfEquity = 0.12
        val costOfDebt = 0.06
        val taxRate = 0.25
        
        // When
        val wacc = calculator.calculateWACC(
            marketValueEquity,
            marketValueDebt,
            costOfEquity,
            costOfDebt,
            taxRate
        )
        
        // Then
        assertThat(wacc).isWithin(0.001).of(0.095) // 9.5%
    }
    
    @Test
    fun `calculate break even point`() {
        // Given
        val fixedCosts = BigDecimal(50000)
        val pricePerUnit = BigDecimal(100)
        val variableCostPerUnit = BigDecimal(60)
        
        // When
        val breakEven = calculator.calculateBreakEven(
            fixedCosts,
            pricePerUnit,
            variableCostPerUnit
        )
        
        // Then
        assertThat(breakEven.toDouble()).isWithin(0.01).of(1250.0)
    }
}