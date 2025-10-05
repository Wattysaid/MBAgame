package com.businessempire.mbatycoon

import com.businessempire.mbatycoon.core.domain.models.Company
import com.businessempire.mbatycoon.core.domain.models.Industry
import com.businessempire.mbatycoon.game.engine.GameEngine
import com.businessempire.mbatycoon.game.engine.TimeManager
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations

class GameEngineTest {

    @Mock
    private lateinit var timeManager: TimeManager

    private lateinit var gameEngine: GameEngine

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        // Note: In a real test, we'd inject all dependencies
        // For now, testing basic functionality
    }

    @Test
    fun `company creation initializes with correct starting values`() {
        // Given
        val companyName = "Test Corp"
        val industry = Industry.TECHNOLOGY
        val startingCapital = BigDecimal(50000)

        // When
        val company = Company.create(companyName, industry, startingCapital)

        // Then
        assertEquals(companyName, company.name)
        assertEquals(industry, company.industry)
        assertEquals(1, company.level)
        assertEquals(startingCapital, company.cashBalance)
        assertTrue(company.marketShare > 0.0)
        assertTrue(company.employees.isNotEmpty())
        assertEquals(1, company.employeeCount)
    }

    @Test
    fun `company bankruptcy detection works correctly`() {
        // Given
        val bankruptCompany = Company(
            id = "test",
            name = "Bankrupt Corp",
            industry = Industry.TECHNOLOGY,
            level = 1,
            cashBalance = BigDecimal(-1000),
            marketShare = 0.1,
            employees = emptyList(),
            foundedDate = kotlinx.datetime.LocalDateTime(2024, 1, 1, 9, 0, 0),
            lastUpdated = kotlinx.datetime.LocalDateTime(2024, 1, 1, 9, 0, 0),
            totalAssets = BigDecimal(500),
            totalLiabilities = BigDecimal(2000)
        )

        // When & Then
        assertTrue(bankruptCompany.isBankrupt)
    }

    @Test
    fun `company profit calculation works correctly`() {
        // Given
        val profitableCompany = Company(
            id = "test",
            name = "Profitable Corp",
            industry = Industry.TECHNOLOGY,
            level = 1,
            cashBalance = BigDecimal(10000),
            marketShare = 0.1,
            employees = emptyList(),
            foundedDate = kotlinx.datetime.LocalDateTime(2024, 1, 1, 9, 0, 0),
            lastUpdated = kotlinx.datetime.LocalDateTime(2024, 1, 1, 9, 0, 0),
            monthlyRevenue = BigDecimal(15000),
            monthlyExpenses = BigDecimal(12000)
        )

        // When & Then
        assertTrue(profitableCompany.monthlyProfit > BigDecimal.ZERO)
        assertEquals(BigDecimal(3000), profitableCompany.monthlyProfit)
    }

    @Test
    fun `company equity calculation is correct`() {
        // Given
        val company = Company(
            id = "test",
            name = "Test Corp",
            industry = Industry.TECHNOLOGY,
            level = 1,
            cashBalance = BigDecimal(10000),
            marketShare = 0.1,
            employees = emptyList(),
            foundedDate = kotlinx.datetime.LocalDateTime(2024, 1, 1, 9, 0, 0),
            lastUpdated = kotlinx.datetime.LocalDateTime(2024, 1, 1, 9, 0, 0),
            totalAssets = BigDecimal(50000),
            totalLiabilities = BigDecimal(20000)
        )

        // When & Then
        assertEquals(BigDecimal(30000), company.totalEquity)
    }
}