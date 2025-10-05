package com.businessempire.mbatycoon

import com.businessempire.mbatycoon.core.domain.models.Company
import com.businessempire.mbatycoon.core.domain.models.Industry
import com.businessempire.mbatycoon.game.engine.FinancialCalculator
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class PerformanceTest {

    private lateinit var financialCalculator: FinancialCalculator

    @Before
    fun setup() {
        financialCalculator = FinancialCalculator()
    }

    @Test
    fun `financial calculations complete within acceptable time limits`() {
        // Given
        val initialInvestment = BigDecimal(100000)
        val cashFlows = List(20) { BigDecimal(15000 + it * 1000) } // 20 cash flows

        val startTime = System.nanoTime()

        // When
        val npv = financialCalculator.calculateNPV(initialInvestment, cashFlows, 0.10)
        val irr = financialCalculator.calculateIRR(initialInvestment, cashFlows)

        val endTime = System.nanoTime()
        val durationMs = (endTime - startTime) / 1_000_000.0

        // Then
        assertTrue("NPV calculation should be positive", npv > BigDecimal.ZERO)
        assertTrue("IRR should be reasonable", irr in 0.0..1.0)
        assertTrue("Calculation should complete within 100ms", durationMs < 100.0)
    }

    @Test
    fun `large dataset processing maintains performance`() {
        // Given
        val largeCashFlows = List(100) { BigDecimal(10000) }

        val startTime = System.nanoTime()

        // When
        val npv = financialCalculator.calculateNPV(BigDecimal(500000), largeCashFlows, 0.08)

        val endTime = System.nanoTime()
        val durationMs = (endTime - startTime) / 1_000_000.0

        // Then
        assertTrue("Large dataset processing should complete within 200ms", durationMs < 200.0)
        assertNotNull("NPV should be calculated", npv)
    }

    @Test
    fun `memory usage remains stable during repeated calculations`() {
        // Given
        val runtime = Runtime.getRuntime()
        val initialMemory = runtime.totalMemory() - runtime.freeMemory()

        // When - Perform multiple calculations
        repeat(100) {
            val cashFlows = List(10) { BigDecimal(10000 + it * 1000) }
            financialCalculator.calculateNPV(BigDecimal(50000), cashFlows, 0.10)
        }

        val finalMemory = runtime.totalMemory() - runtime.freeMemory()
        val memoryIncrease = finalMemory - initialMemory

        // Then
        assertTrue("Memory increase should be minimal (< 10MB)", memoryIncrease < 10_000_000)
    }

    @Test
    fun `concurrent calculations don't cause race conditions`() {
        // Given
        val cashFlows = List(10) { BigDecimal(12000) }
        val results = mutableListOf<BigDecimal>()

        // When - Run calculations concurrently
        val threads = List(10) {
            Thread {
                val npv = financialCalculator.calculateNPV(BigDecimal(100000), cashFlows, 0.08)
                synchronized(results) {
                    results.add(npv)
                }
            }
        }

        threads.forEach { it.start() }
        threads.forEach { it.join() }

        // Then
        assertEquals("All calculations should complete", 10, results.size)
        results.forEach { result ->
            assertTrue("Each result should be valid", result > BigDecimal.ZERO)
        }
    }

    @Test
    fun `edge case calculations handle extreme values gracefully`() {
        // Given - Extreme financial values
        val hugeInvestment = BigDecimal("1000000000") // 1 billion
        val tinyCashFlows = List(5) { BigDecimal("0.01") }

        // When
        val npv = financialCalculator.calculateNPV(hugeInvestment, tinyCashFlows, 0.05)

        // Then
        assertTrue("Should handle extreme values without crashing", npv < BigDecimal.ZERO)
    }

    @Test
    fun `break even analysis performs efficiently for large ranges`() {
        // Given
        val fixedCosts = BigDecimal(100000)
        val priceRange = BigDecimal(50)..BigDecimal(200) step BigDecimal(10)

        val startTime = System.nanoTime()

        // When
        val breakEvenPoints = priceRange.map { price ->
            financialCalculator.calculateBreakEven(fixedCosts, price, BigDecimal(30))
        }

        val endTime = System.nanoTime()
        val durationMs = (endTime - startTime) / 1_000_000.0

        // Then
        assertTrue("Break-even analysis should complete within 50ms", durationMs < 50.0)
        assertTrue("Should calculate multiple break-even points", breakEvenPoints.size > 10)
        breakEvenPoints.forEach { point ->
            assertTrue("Break-even should be positive", point > BigDecimal.ZERO)
        }
    }
}