package com.businessempire.mbatycoon.game.engine

import com.businessempire.mbatycoon.core.domain.models.financial.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfitLossTracker @Inject constructor() {

    private val _pnlDashboard = MutableStateFlow(PnLDashboard(
        currentPnL = BigDecimal.ZERO,
        dailyPnL = BigDecimal.ZERO,
        weeklyPnL = BigDecimal.ZERO,
        monthlyPnL = BigDecimal.ZERO,
        yearToDatePnL = BigDecimal.ZERO,
        runningTotal = BigDecimal.ZERO,
        bestTrade = BigDecimal.ZERO,
        worstTrade = BigDecimal.ZERO,
        averageTrade = BigDecimal.ZERO,
        totalTrades = 0,
        winningTrades = 0,
        losingTrades = 0,
        alerts = emptyList()
    ))
    val pnlDashboard: StateFlow<PnLDashboard> = _pnlDashboard.asStateFlow()

    private val tradeRecords = mutableListOf<TradeRecord>()
    private val openPositions = mutableMapOf<String, PnLPosition>()
    private val alerts = mutableListOf<PnLAlert>()

    fun recordTrade(trade: TradeRecord) {
        tradeRecords.add(trade)
        updatePnLDashboard()
        checkAlerts()
    }

    fun updatePosition(symbol: String, quantity: BigDecimal, price: BigDecimal) {
        val existingPosition = openPositions[symbol]

        if (existingPosition != null) {
            // Update existing position
            val newQuantity = existingPosition.quantity + quantity
            val newAverageCost = if (newQuantity > BigDecimal.ZERO) {
                ((existingPosition.averageCost * existingPosition.quantity) + (price * quantity)) / newQuantity
            } else {
                BigDecimal.ZERO
            }

            if (newQuantity == BigDecimal.ZERO) {
                // Position closed
                openPositions.remove(symbol)
            } else {
                val newPosition = existingPosition.copy(
                    quantity = newQuantity,
                    averageCost = newAverageCost,
                    currentPrice = price,
                    marketValue = newQuantity * price,
                    unrealizedPnL = (price - newAverageCost) * newQuantity,
                    unrealizedPnLPercent = if (newAverageCost > BigDecimal.ZERO) {
                        ((price - newAverageCost) / newAverageCost * BigDecimal(100)).toDouble()
                    } else 0.0,
                    lastUpdated = LocalDateTime.now()
                )
                openPositions[symbol] = newPosition
            }
        } else if (quantity > BigDecimal.ZERO) {
            // New position
            val newPosition = PnLPosition(
                symbol = symbol,
                quantity = quantity,
                averageCost = price,
                currentPrice = price,
                marketValue = quantity * price,
                unrealizedPnL = BigDecimal.ZERO,
                unrealizedPnLPercent = 0.0,
                lastUpdated = LocalDateTime.now()
            )
            openPositions[symbol] = newPosition
        }

        updatePnLDashboard()
    }

    fun getProfitLossStatement(period: Period): ProfitLossStatement {
        val periodTrades = filterTradesByPeriod(tradeRecords, period)
        val closedTrades = periodTrades.filter { it.status == TradeStatus.CLOSED }

        val realizedPnL = closedTrades.sumOf { it.realizedPnL }
        val unrealizedPnL = openPositions.values.sumOf { it.unrealizedPnL }
        val totalPnL = realizedPnL + unrealizedPnL

        val grossProfit = closedTrades.filter { it.realizedPnL > BigDecimal.ZERO }.sumOf { it.realizedPnL }
        val grossLoss = closedTrades.filter { it.realizedPnL < BigDecimal.ZERO }.sumOf { it.realizedPnL }.abs()
        val netProfit = grossProfit - grossLoss

        val winningTrades = closedTrades.count { it.realizedPnL > BigDecimal.ZERO }
        val totalClosedTrades = closedTrades.size
        val winRate = if (totalClosedTrades > 0) winningTrades.toDouble() / totalClosedTrades else 0.0

        val profitFactor = if (grossLoss > BigDecimal.ZERO) {
            (grossProfit / grossLoss).toDouble()
        } else if (grossProfit > BigDecimal.ZERO) {
            Double.MAX_VALUE
        } else {
            0.0
        }

        val maxDrawdown = calculateMaxDrawdown(closedTrades)
        val sharpeRatio = calculateSharpeRatio(closedTrades)

        return ProfitLossStatement(
            period = period,
            realizedPnL = realizedPnL,
            unrealizedPnL = unrealizedPnL,
            totalPnL = totalPnL,
            grossProfit = grossProfit,
            grossLoss = grossLoss,
            netProfit = netProfit,
            winRate = winRate,
            profitFactor = profitFactor,
            maxDrawdown = maxDrawdown,
            sharpeRatio = sharpeRatio,
            trades = periodTrades
        )
    }

    fun getCurrentPnLDashboard(): PnLDashboard {
        return _pnlDashboard.value
    }

    fun getOpenPositions(): List<PnLPosition> {
        return openPositions.values.toList()
    }

    fun getTradeHistory(limit: Int = 100): List<TradeRecord> {
        return tradeRecords.takeLast(limit)
    }

    fun clearAlerts() {
        alerts.clear()
        updatePnLDashboard()
    }

    private fun updatePnLDashboard() {
        val closedTrades = tradeRecords.filter { it.status == TradeStatus.CLOSED }
        val currentPnL = openPositions.values.sumOf { it.unrealizedPnL }

        val dailyTrades = filterTradesByPeriod(closedTrades, Period(PeriodType.DAILY, 2024, 10, 5))
        val weeklyTrades = filterTradesByPeriod(closedTrades, Period(PeriodType.WEEKLY, 2024, 40))
        val monthlyTrades = filterTradesByPeriod(closedTrades, Period(PeriodType.MONTHLY, 2024, 10))
        val yearlyTrades = filterTradesByPeriod(closedTrades, Period(PeriodType.YEARLY, 2024))

        val dailyPnL = dailyTrades.sumOf { it.realizedPnL }
        val weeklyPnL = weeklyTrades.sumOf { it.realizedPnL }
        val monthlyPnL = monthlyTrades.sumOf { it.realizedPnL }
        val yearToDatePnL = yearlyTrades.sumOf { it.realizedPnL }
        val runningTotal = closedTrades.sumOf { it.realizedPnL }

        val tradePnLs = closedTrades.map { it.realizedPnL }
        val bestTrade = tradePnLs.maxOrNull() ?: BigDecimal.ZERO
        val worstTrade = tradePnLs.minOrNull() ?: BigDecimal.ZERO
        val averageTrade = if (tradePnLs.isNotEmpty()) tradePnLs.average() else BigDecimal.ZERO

        val winningTrades = closedTrades.count { it.realizedPnL > BigDecimal.ZERO }
        val losingTrades = closedTrades.count { it.realizedPnL < BigDecimal.ZERO }

        _pnlDashboard.value = PnLDashboard(
            currentPnL = currentPnL,
            dailyPnL = dailyPnL,
            weeklyPnL = weeklyPnL,
            monthlyPnL = monthlyPnL,
            yearToDatePnL = yearToDatePnL,
            runningTotal = runningTotal,
            bestTrade = bestTrade,
            worstTrade = worstTrade,
            averageTrade = averageTrade,
            totalTrades = closedTrades.size,
            winningTrades = winningTrades,
            losingTrades = losingTrades,
            alerts = alerts.toList(),
            lastUpdated = LocalDateTime.now()
        )
    }

    private fun checkAlerts() {
        val dashboard = _pnlDashboard.value

        // Check for drawdown warning (10% loss)
        val drawdownThreshold = BigDecimal(-10000)
        if (dashboard.runningTotal < drawdownThreshold) {
            addAlert(
                AlertType.DRAWDOWN_WARNING,
                "Portfolio drawdown exceeds 10%",
                drawdownThreshold,
                dashboard.runningTotal
            )
        }

        // Check win rate drop (below 40%)
        val minWinRate = 0.4
        if (dashboard.totalTrades > 10 && dashboard.winRate < minWinRate) {
            addAlert(
                AlertType.WIN_RATE_DROP,
                "Win rate dropped below 40%",
                BigDecimal(minWinRate * 100),
                BigDecimal(dashboard.winRate * 100)
            )
        }

        // Check for profit target (50% gain)
        val profitTarget = BigDecimal(50000)
        if (dashboard.runningTotal > profitTarget) {
            addAlert(
                AlertType.PROFIT_TARGET,
                "Profit target of $50,000 reached",
                profitTarget,
                dashboard.runningTotal
            )
        }
    }

    private fun addAlert(type: AlertType, message: String, threshold: BigDecimal, currentValue: BigDecimal) {
        // Avoid duplicate alerts of the same type
        if (alerts.none { it.type == type }) {
            alerts.add(PnLAlert(type, message, threshold, currentValue))
        }
    }

    private fun filterTradesByPeriod(trades: List<TradeRecord>, period: Period): List<TradeRecord> {
        // Simplified period filtering - in a real implementation, this would check actual dates
        return when (period.type) {
            PeriodType.DAILY -> trades // Return all for demo
            PeriodType.WEEKLY -> trades
            PeriodType.MONTHLY -> trades
            PeriodType.QUARTERLY -> trades
            PeriodType.YEARLY -> trades
        }
    }

    private fun calculateMaxDrawdown(trades: List<TradeRecord>): BigDecimal {
        if (trades.isEmpty()) return BigDecimal.ZERO

        var peak = BigDecimal.ZERO
        var maxDrawdown = BigDecimal.ZERO
        var runningTotal = BigDecimal.ZERO

        for (trade in trades.sortedBy { it.exitTime }) {
            runningTotal += trade.realizedPnL

            if (runningTotal > peak) {
                peak = runningTotal
            }

            val drawdown = peak - runningTotal
            if (drawdown > maxDrawdown) {
                maxDrawdown = drawdown
            }
        }

        return maxDrawdown
    }

    private fun calculateSharpeRatio(trades: List<TradeRecord>): Double {
        if (trades.size < 2) return 0.0

        val returns = trades.map { it.realizedPnL.toDouble() }
        val avgReturn = returns.average()
        val variance = returns.map { (it - avgReturn) * (it - avgReturn) }.average()
        val stdDev = kotlin.math.sqrt(variance)

        // Assume risk-free rate of 2%
        val riskFreeRate = 0.02

        return if (stdDev > 0) (avgReturn - riskFreeRate) / stdDev else 0.0
    }

    private fun List<TradeRecord>.sumOf(selector: (TradeRecord) -> BigDecimal): BigDecimal {
        return this.fold(BigDecimal.ZERO) { acc, trade -> acc + selector(trade) }
    }

    private fun List<BigDecimal>.average(): BigDecimal {
        return if (this.isEmpty()) BigDecimal.ZERO else this.reduce { acc, value -> acc + value } / BigDecimal(this.size)
    }
}