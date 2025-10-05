package com.businessempire.mbatycoon

import com.businessempire.mbatycoon.core.domain.models.Company
import com.businessempire.mbatycoon.core.domain.models.Employee
import com.businessempire.mbatycoon.core.domain.models.Industry
import com.businessempire.mbatycoon.core.domain.models.financial.Period
import com.businessempire.mbatycoon.core.domain.models.financial.PeriodType
import com.businessempire.mbatycoon.game.engine.FinancialCalculator
import com.businessempire.mbatycoon.game.engine.FinancialStatementService
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FinancialStatementServiceTest {

    private lateinit var financialCalculator: FinancialCalculator
    private lateinit var financialStatementService: FinancialStatementService

    @Before
    fun setup() {
        financialCalculator = FinancialCalculator()
        financialStatementService = FinancialStatementService(financialCalculator)
    }

    @Test
    fun `generateFinancialStatement creates valid financial statement with ratios`() {
        // Given
        val company = createTestCompany()
        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = financialStatementService.generateFinancialStatement(company, period)

        // Then
        assertNotNull(statement)
        assertEquals(period, statement.period)
        assertNotNull(statement.incomeStatement)
        assertNotNull(statement.balanceSheet)
        assertNotNull(statement.cashFlowStatement)
        assertNotNull(statement.ratios)

        // Verify ratios are calculated
        assertTrue(statement.ratios.liquidity.currentRatio >= 0.0)
        assertTrue(statement.ratios.profitability.grossMargin >= 0.0)
        assertTrue(statement.ratios.leverage.debtToEquity >= 0.0)
        assertTrue(statement.ratios.efficiency.assetTurnover >= 0.0)
    }

    @Test
    fun `income statement calculations are correct for technology company`() {
        // Given
        val company = createTestCompany(industry = Industry.TECHNOLOGY, level = 5)
        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = financialStatementService.generateFinancialStatement(company, period)
        val income = statement.incomeStatement

        // Then
        assertTrue(income.revenue.total > BigDecimal.ZERO)
        assertTrue(income.costs.total > BigDecimal.ZERO)
        assertEquals(income.revenue.total - income.costs.total, income.grossProfit)
        assertTrue(income.netIncome <= income.ebit) // After interest and taxes
    }

    @Test
    fun `balance sheet balances correctly`() {
        // Given
        val company = createTestCompany()
        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = financialStatementService.generateFinancialStatement(company, period)
        val balance = statement.balanceSheet

        // Then
        assertTrue(balance.isBalanced)
        assertEquals(balance.assets.total, balance.totalLiabilitiesAndEquity)
    }

    @Test
    fun `cash flow statement net cash flow matches balance change`() {
        // Given
        val company = createTestCompany()
        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = financialStatementService.generateFinancialStatement(company, period)
        val cashFlow = statement.cashFlowStatement

        // Then
        val calculatedNetCashFlow = cashFlow.operatingActivities.net +
                                   cashFlow.investingActivities.net +
                                   cashFlow.financingActivities.net

        assertEquals(calculatedNetCashFlow, cashFlow.netCashFlow)
        assertEquals(cashFlow.endingCash - cashFlow.beginningCash, cashFlow.netCashFlow)
    }

    @Test
    fun `liquidity ratios calculated correctly`() {
        // Given
        val company = createTestCompany()
        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = financialStatementService.generateFinancialStatement(company, period)
        val liquidity = statement.ratios.liquidity

        // Then
        assertTrue(liquidity.currentRatio >= 0.0)
        assertTrue(liquidity.quickRatio >= 0.0)
        assertTrue(liquidity.cashRatio >= 0.0)
        assertTrue(liquidity.quickRatio <= liquidity.currentRatio) // Quick ratio should be <= current ratio
    }

    @Test
    fun `profitability ratios calculated correctly`() {
        // Given
        val company = createTestCompany()
        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = financialStatementService.generateFinancialStatement(company, period)
        val profitability = statement.ratios.profitability

        // Then
        assertTrue(profitability.grossMargin in 0.0..100.0)
        assertTrue(profitability.operatingMargin in -100.0..100.0)
        assertTrue(profitability.netMargin in -100.0..100.0)
        assertTrue(profitability.roa >= 0.0)
        assertTrue(profitability.roe >= 0.0)
        assertTrue(profitability.roic >= 0.0)
    }

    @Test
    fun `leverage ratios calculated correctly`() {
        // Given
        val company = createTestCompany()
        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = financialStatementService.generateFinancialStatement(company, period)
        val leverage = statement.ratios.leverage

        // Then
        assertTrue(leverage.debtToEquity >= 0.0)
        assertTrue(leverage.debtToAssets >= 0.0)
        assertTrue(leverage.interestCoverage >= 0.0)
        assertTrue(leverage.debtServiceCoverage >= 0.0)
    }

    @Test
    fun `efficiency ratios calculated correctly`() {
        // Given
        val company = createTestCompany()
        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = financialStatementService.generateFinancialStatement(company, period)
        val efficiency = statement.ratios.efficiency

        // Then
        assertTrue(efficiency.assetTurnover >= 0.0)
        assertTrue(efficiency.inventoryTurnover >= 0.0)
        assertTrue(efficiency.receivablesTurnover >= 0.0)
        assertTrue(efficiency.payablesTurnover >= 0.0)
        assertTrue(efficiency.cashConversionCycle >= -365 && efficiency.cashConversionCycle <= 365)
    }

    @Test
    fun `valuation ratios calculated correctly`() {
        // Given
        val company = createTestCompany()
        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = financialStatementService.generateFinancialStatement(company, period)
        val valuation = statement.ratios.valuation

        // Then
        assertTrue(valuation.bookValue >= BigDecimal.ZERO)
        assertTrue(valuation.earningsPerShare >= BigDecimal.ZERO)
        // Price-based ratios may be null if earnings are zero
    }

    private fun createTestCompany(
        industry: Industry = Industry.TECHNOLOGY,
        level: Int = 3,
        marketShare: Double = 0.1,
        cashBalance: BigDecimal = BigDecimal(100000)
    ): Company {
        return Company(
            id = "test-company",
            name = "Test Company",
            industry = industry,
            level = level,
            cashBalance = cashBalance,
            marketShare = marketShare,
            employees = listOf(
                Employee("emp1", "John Doe", "Manager", 80000.0, 5),
                Employee("emp2", "Jane Smith", "Developer", 70000.0, 3)
            ),
            foundedDate = kotlinx.datetime.LocalDateTime(2020, 1, 1, 0, 0, 0),
            lastUpdated = kotlinx.datetime.LocalDateTime(2024, 10, 1, 0, 0, 0)
        )
    }
}