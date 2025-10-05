package com.businessempire.mbatycoon.core.data.repository

import com.businessempire.mbatycoon.core.data.network.ApiRepository
import com.businessempire.mbatycoon.core.data.network.models.*
import com.businessempire.mbatycoon.core.domain.models.ApiConfig
import com.businessempire.mbatycoon.core.domain.repository.ApiDataRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiDataRepositoryImpl @Inject constructor(
    private val apiRepository: ApiRepository,
    private val apiConfig: ApiConfig
) : ApiDataRepository {

    private var offlineMode = false

    override fun getEconomicIndicators(): Flow<Result<EconomicIndicators>> {
        return if (offlineMode) {
            kotlinx.coroutines.flow.flow {
                emit(Result.success(getFallbackEconomicIndicators()))
            }
        } else {
            apiRepository.getEconomicIndicators().map { result ->
                result.recoverCatching { getFallbackEconomicIndicators() }
            }
        }
    }

    override fun getStockIndices(): Flow<Result<List<StockIndex>>> {
        return if (offlineMode) {
            kotlinx.coroutines.flow.flow {
                emit(Result.success(getFallbackStockIndices()))
            }
        } else {
            apiRepository.getStockIndices().map { result ->
                result.recoverCatching { getFallbackStockIndices() }
            }
        }
    }

    override fun getExchangeRates(base: String): Flow<Result<List<ExchangeRate>>> {
        return if (offlineMode) {
            kotlinx.coroutines.flow.flow {
                emit(Result.success(getFallbackExchangeRates()))
            }
        } else {
            apiRepository.getExchangeRates(base).map { result ->
                result.recoverCatching { getFallbackExchangeRates() }
            }
        }
    }

    override fun getCommodityPrices(): Flow<Result<List<CommodityPrice>>> {
        return if (offlineMode) {
            kotlinx.coroutines.flow.flow {
                emit(Result.success(getFallbackCommodityPrices()))
            }
        } else {
            apiRepository.getCommodityPrices().map { result ->
                result.recoverCatching { getFallbackCommodityPrices() }
            }
        }
    }

    override fun getMarketNews(): Flow<Result<List<MarketNews>>> {
        return if (offlineMode) {
            kotlinx.coroutines.flow.flow {
                emit(Result.success(getFallbackMarketNews()))
            }
        } else {
            apiRepository.getMarketNews().map { result ->
                result.recoverCatching { getFallbackMarketNews() }
            }
        }
    }

    override suspend fun clearCache() {
        apiRepository.clearCache()
    }

    override suspend fun cleanupExpiredCache() {
        apiRepository.cleanupExpiredCache()
    }

    override fun isOfflineModeEnabled(): Boolean = offlineMode

    override fun setOfflineMode(enabled: Boolean) {
        offlineMode = enabled
    }

    override fun getFallbackEconomicIndicators(): EconomicIndicators {
        return EconomicIndicators(
            gdp = 25000000000000.0, // ~25 trillion USD (approximate US GDP)
            inflation = 2.5, // 2.5% (target inflation)
            unemployment = 4.0, // 4.0% (approximate natural rate)
            interestRate = 5.25, // Federal Funds Rate
            timestamp = Clock.System.now().toLocalDateTime(TimeZone.UTC),
            source = "fallback"
        )
    }

    override fun getFallbackStockIndices(): List<StockIndex> {
        val now = Clock.System.now().toLocalDateTime(TimeZone.UTC)
        return listOf(
            StockIndex(
                symbol = "SPY",
                name = "S&P 500 ETF",
                price = 450.0,
                change = 2.50,
                changePercent = 0.56,
                volume = 50000000,
                timestamp = now
            ),
            StockIndex(
                symbol = "QQQ",
                name = "Nasdaq 100 ETF",
                price = 380.0,
                change = -1.20,
                changePercent = -0.31,
                volume = 30000000,
                timestamp = now
            ),
            StockIndex(
                symbol = "IWM",
                name = "Russell 2000 ETF",
                price = 180.0,
                change = 0.80,
                changePercent = 0.45,
                volume = 20000000,
                timestamp = now
            )
        )
    }

    override fun getFallbackExchangeRates(): List<ExchangeRate> {
        val now = Clock.System.now().toLocalDateTime(TimeZone.UTC)
        return listOf(
            ExchangeRate("USD", "EUR", 0.85, now),
            ExchangeRate("USD", "GBP", 0.73, now),
            ExchangeRate("USD", "JPY", 110.0, now),
            ExchangeRate("USD", "CAD", 1.25, now),
            ExchangeRate("USD", "AUD", 1.35, now),
            ExchangeRate("USD", "CHF", 0.92, now)
        )
    }

    override fun getFallbackCommodityPrices(): List<CommodityPrice> {
        val now = Clock.System.now().toLocalDateTime(TimeZone.UTC)
        return listOf(
            CommodityPrice(
                commodity = "Gold",
                price = 1950.0,
                unit = "USD per Troy Ounce",
                change = 15.0,
                changePercent = 0.78,
                timestamp = now
            ),
            CommodityPrice(
                commodity = "Crude Oil",
                price = 78.0,
                unit = "USD per Barrel",
                change = -2.50,
                changePercent = -3.10,
                timestamp = now
            ),
            CommodityPrice(
                commodity = "Natural Gas",
                price = 2.80,
                unit = "USD per MMBtu",
                change = 0.10,
                changePercent = 3.70,
                timestamp = now
            )
        )
    }

    override fun getFallbackMarketNews(): List<MarketNews> {
        val now = Clock.System.now().toLocalDateTime(TimeZone.UTC)
        return listOf(
            MarketNews(
                title = "Market Update: Tech Stocks Show Resilience",
                description = "Technology sector demonstrates strong performance despite economic headwinds.",
                source = "Business News",
                url = "https://example.com/tech-resilience",
                publishedAt = now,
                sentiment = SentimentScore(0.3, 1.0)
            ),
            MarketNews(
                title = "Federal Reserve Signals Potential Rate Cuts",
                description = "Central bank indicates possible monetary policy adjustments in coming months.",
                source = "Financial Times",
                url = "https://example.com/fed-signals",
                publishedAt = now,
                sentiment = SentimentScore(0.1, 1.0)
            ),
            MarketNews(
                title = "Global Supply Chain Pressures Ease",
                description = "Manufacturing indices show improvement in supply chain efficiency.",
                source = "Economic Report",
                url = "https://example.com/supply-chain",
                publishedAt = now,
                sentiment = SentimentScore(0.4, 1.0)
            )
        )
    }
}