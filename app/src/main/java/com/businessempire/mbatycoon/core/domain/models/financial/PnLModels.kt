package com.businessempire.mbatycoon.core.domain.models.financial

import com.ionspin.kotlin.bignum.decimal.BigDecimal

data class ProfitLossStatement(
    val period: Period,
    val realizedPnL: BigDecimal,
    val unrealizedPnL: BigDecimal,
    val totalPnL: BigDecimal,
    val grossProfit: BigDecimal,
    val grossLoss: BigDecimal,
    val netProfit: BigDecimal,
    val winRate: Double,
    val profitFactor: Double,
    val maxDrawdown: BigDecimal,
    val sharpeRatio: Double,
    val trades: List<TradeRecord>,
    val lastUpdated: kotlinx.datetime.LocalDateTime = kotlinx.datetime.LocalDateTime.now()
)

data class TradeRecord(
    val id: String,
    val type: TradeType,
    val entryPrice: BigDecimal,
    val exitPrice: BigDecimal?,
    val quantity: BigDecimal,
    val entryTime: kotlinx.datetime.LocalDateTime,
    val exitTime: kotlinx.datetime.LocalDateTime?,
    val realizedPnL: BigDecimal,
    val commissions: BigDecimal,
    val status: TradeStatus
)

enum class TradeType {
    BUY, SELL, SHORT, COVER
}

enum class TradeStatus {
    OPEN, CLOSED, CANCELLED
}

data class PnLDashboard(
    val currentPnL: BigDecimal,
    val dailyPnL: BigDecimal,
    val weeklyPnL: BigDecimal,
    val monthlyPnL: BigDecimal,
    val yearToDatePnL: BigDecimal,
    val runningTotal: BigDecimal,
    val bestTrade: BigDecimal,
    val worstTrade: BigDecimal,
    val averageTrade: BigDecimal,
    val totalTrades: Int,
    val winningTrades: Int,
    val losingTrades: Int,
    val alerts: List<PnLAlert>,
    val lastUpdated: kotlinx.datetime.LocalDateTime = kotlinx.datetime.LocalDateTime.now()
)

data class PnLAlert(
    val type: AlertType,
    val message: String,
    val threshold: BigDecimal,
    val currentValue: BigDecimal,
    val timestamp: kotlinx.datetime.LocalDateTime = kotlinx.datetime.LocalDateTime.now()
)

enum class AlertType {
    DRAWDOWN_WARNING,
    PROFIT_TARGET,
    LOSS_LIMIT,
    WIN_RATE_DROP,
    VOLATILITY_SPIKE
}

data class PnLPosition(
    val symbol: String,
    val quantity: BigDecimal,
    val averageCost: BigDecimal,
    val currentPrice: BigDecimal,
    val marketValue: BigDecimal,
    val unrealizedPnL: BigDecimal,
    val unrealizedPnLPercent: Double,
    val lastUpdated: kotlinx.datetime.LocalDateTime = kotlinx.datetime.LocalDateTime.now()
)