package com.businessempire.mbatycoon.core.domain.repository

import com.businessempire.mbatycoon.core.data.network.models.*
import kotlinx.coroutines.flow.Flow

interface ApiDataRepository {

    // Economic Indicators
    fun getEconomicIndicators(): Flow<Result<EconomicIndicators>>

    // Stock Market Data
    fun getStockIndices(): Flow<Result<List<StockIndex>>>

    // Exchange Rates
    fun getExchangeRates(base: String = "USD"): Flow<Result<List<ExchangeRate>>>

    // Commodity Prices
    fun getCommodityPrices(): Flow<Result<List<CommodityPrice>>>

    // Market News
    fun getMarketNews(): Flow<Result<List<MarketNews>>>

    // Cache Management
    suspend fun clearCache()
    suspend fun cleanupExpiredCache()

    // Offline Mode Support
    fun isOfflineModeEnabled(): Boolean
    fun setOfflineMode(enabled: Boolean)

    // Fallback Data (for when APIs are unavailable)
    fun getFallbackEconomicIndicators(): EconomicIndicators
    fun getFallbackStockIndices(): List<StockIndex>
    fun getFallbackExchangeRates(): List<ExchangeRate>
    fun getFallbackCommodityPrices(): List<CommodityPrice>
    fun getFallbackMarketNews(): List<MarketNews>
}