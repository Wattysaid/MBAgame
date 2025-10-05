package com.businessempire.mbatycoon

import com.businessempire.mbatycoon.core.domain.models.financial.*
import com.businessempire.mbatycoon.game.engine.ProfitLossTracker
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProfitLossTrackerTest {

    private lateinit var pnlTracker: ProfitLossTracker

    @Before
    fun setup() {
        pnlTracker = ProfitLossTracker()
    }

    @Test
    fun `recordTrade updates dashboard correctly`() {
        // Given
        val trade = createTestTrade("TRADE1", BigDecimal(1000))

        // When
        pnlTracker.recordTrade(trade)
        val dashboard = pnlTracker.getCurrentPnLDashboard()

        // Then
        assertEquals(1, dashboard.totalTrades)
        assertEquals(1, dashboard.winningTrades)
        assertEquals(BigDecimal(1000), dashboard.runningTotal)
        assertEquals(BigDecimal(1000), dashboard.bestTrade)
    }

    @Test
    fun `multiple trades calculate correct statistics`() {
        // Given
        val winningTrade = createTestTrade("WIN1", BigDecimal(500))
        val losingTrade = createTestTrade("LOSS1", BigDecimal(-200))
        val anotherWinningTrade = createTestTrade("WIN2", BigDecimal(300))

        // When
        pnlTracker.recordTrade(winningTrade)
        pnlTracker.recordTrade(losingTrade)
        pnlTracker.recordTrade(anotherWinningTrade)
        val dashboard = pnlTracker.getCurrentPnLDashboard()

        // Then
        assertEquals(3, dashboard.totalTrades)
        assertEquals(2, dashboard.winningTrades)
        assertEquals(1, dashboard.losingTrades)
        assertEquals(BigDecimal(600), dashboard.runningTotal)
        assertEquals(BigDecimal(500), dashboard.bestTrade)
        assertEquals(BigDecimal(-200), dashboard.worstTrade)
        assertEquals(BigDecimal(200), dashboard.averageTrade) // (500 - 200 + 300) / 3
    }

    @Test
    fun `updatePosition tracks unrealized P&L correctly`() {
        // Given
        val symbol = "AAPL"
        val quantity = BigDecimal(100)
        val entryPrice = BigDecimal(150)

        // When
        pnlTracker.updatePosition(symbol, quantity, entryPrice)
        val positions = pnlTracker.getOpenPositions()

        // Then
        assertEquals(1, positions.size)
        val position = positions.first()
        assertEquals(symbol, position.symbol)
        assertEquals(quantity, position.quantity)
        assertEquals(entryPrice, position.averageCost)
        assertEquals(BigDecimal(15000), position.marketValue) // 100 * 150
        assertEquals(BigDecimal.ZERO, position.unrealizedPnL)
    }

    @Test
    fun `position update with price change shows unrealized P&L`() {
        // Given
        val symbol = "AAPL"
        val quantity = BigDecimal(100)
        val entryPrice = BigDecimal(150)
        val newPrice = BigDecimal(160)

        // When
        pnlTracker.updatePosition(symbol, quantity, entryPrice)
        pnlTracker.updatePosition(symbol, BigDecimal.ZERO, newPrice) // Price update
        val positions = pnlTracker.getOpenPositions()

        // Then
        val position = positions.first()
        assertEquals(BigDecimal(1000), position.unrealizedPnL) // (160 - 150) * 100
        assertEquals(6.67, position.unrealizedPnLPercent, 0.1) // (10/150) * 100
    }

    @Test
    fun `getProfitLossStatement calculates correct metrics`() {
        // Given
        val trades = listOf(
            createTestTrade("T1", BigDecimal(1000)),
            createTestTrade("T2", BigDecimal(500)),
            createTestTrade("T3", BigDecimal(-200))
        )

        trades.forEach { pnlTracker.recordTrade(it) }

        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = pnlTracker.getProfitLossStatement(period)

        // Then
        assertEquals(BigDecimal(1300), statement.realizedPnL)
        assertEquals(BigDecimal(1500), statement.grossProfit)
        assertEquals(BigDecimal(200), statement.grossLoss)
        assertEquals(BigDecimal(1300), statement.netProfit)
        assertEquals(2.0 / 3.0, statement.winRate, 0.01)
        assertTrue(statement.profitFactor > 7.0) // 1500/200 = 7.5
    }

    @Test
    fun `calculateMaxDrawdown identifies largest peak-to-trough decline`() {
        // Given - sequence that creates a drawdown
        val trades = listOf(
            createTestTrade("T1", BigDecimal(1000)),  // Peak: 1000
            createTestTrade("T2", BigDecimal(500)),   // Peak: 1500
            createTestTrade("T3", BigDecimal(-800)),  // Valley: 700 (1500 - 800)
            createTestTrade("T4", BigDecimal(300))    // Recovery: 1000
        )

        trades.forEach { pnlTracker.recordTrade(it) }

        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = pnlTracker.getProfitLossStatement(period)

        // Then
        assertEquals(BigDecimal(800), statement.maxDrawdown) // 1500 - 700
    }

    @Test
    fun `win rate calculation handles edge cases`() {
        // Given - only losing trades
        val losingTrade = createTestTrade("LOSS", BigDecimal(-100))
        pnlTracker.recordTrade(losingTrade)

        val period = Period(PeriodType.MONTHLY, 2024, 10)

        // When
        val statement = pnlTracker.getProfitLossStatement(period)

        // Then
        assertEquals(0.0, statement.winRate, 0.01)
        assertEquals(0.0, statement.profitFactor, 0.01)
    }

    @Test
    fun `getTradeHistory returns most recent trades up to limit`() {
        // Given
        val trades = (1..10).map { i ->
            createTestTrade("TRADE$i", BigDecimal(i * 100))
        }

        trades.forEach { pnlTracker.recordTrade(it) }

        // When
        val history = pnlTracker.getTradeHistory(5)

        // Then
        assertEquals(5, history.size)
        assertEquals("TRADE10", history.last().id)
        assertEquals("TRADE6", history.first().id)
    }

    private fun createTestTrade(id: String, pnl: BigDecimal): TradeRecord {
        return TradeRecord(
            id = id,
            type = TradeType.BUY,
            entryPrice = BigDecimal(100),
            exitPrice = BigDecimal(100),
            quantity = BigDecimal(10),
            entryTime = LocalDateTime(2024, 10, 1, 9, 0),
            exitTime = LocalDateTime(2024, 10, 1, 16, 0),
            realizedPnL = pnl,
            commissions = BigDecimal(10),
            status = TradeStatus.CLOSED
        )
    }
}