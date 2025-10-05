package com.businessempire.mbatycoon.core.data.network

import com.businessempire.mbatycoon.core.data.database.dao.ApiCacheDao
import com.businessempire.mbatycoon.core.data.network.models.*
import com.businessempire.mbatycoon.core.data.network.services.*
import com.businessempire.mbatycoon.core.domain.models.ApiConfig
import com.businessempire.mbatycoon.core.utils.ApiCallHandler
import com.google.gson.Gson
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@Singleton
class ApiRepository @Inject constructor(
    private val alphaVantageService: AlphaVantageService,
    private val worldBankService: WorldBankService,
    private val newsApiService: NewsApiService,
    private val fredService: FredService,
    private val exchangeRateService: ExchangeRateService,
    private val apiCacheDao: ApiCacheDao,
    private val apiConfig: ApiConfig,
    private val apiCallHandler: ApiCallHandler,
    private val gson: Gson = Gson()
) {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // Economic Indicators
    fun getEconomicIndicators(): Flow<Result<EconomicIndicators>> = flow {
        try {
            val cacheKey = "economic_indicators"
            val cached = getCachedData<EconomicIndicators>(cacheKey)

            if (cached != null) {
                emit(Result.success(cached))
                return@flow
            }

            // Fetch from multiple sources
            val gdp = getGDP()
            val inflation = getInflation()
            val unemployment = getUnemployment()
            val interestRate = getInterestRate()

            val indicators = EconomicIndicators(
                gdp = gdp.getOrNull(),
                inflation = inflation.getOrNull(),
                unemployment = unemployment.getOrNull(),
                interestRate = interestRate.getOrNull(),
                timestamp = Clock.System.now().toLocalDateTime(TimeZone.UTC),
                source = "multiple"
            )

            cacheData(cacheKey, indicators, 6.hours)
            emit(Result.success(indicators))

        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    // Stock Market Data
    fun getStockIndices(): Flow<Result<List<StockIndex>>> = flow {
        try {
            val indices = listOf("SPY", "QQQ", "IWM", "VTI") // Major indices ETFs
            val stockData = mutableListOf<StockIndex>()

            for (symbol in indices) {
                val cacheKey = "stock_$symbol"
                val cached = getCachedData<StockIndex>(cacheKey)

                if (cached != null) {
                    stockData.add(cached)
                } else {
                    val result = getStockQuote(symbol)
                    result.getOrNull()?.let {
                        stockData.add(it)
                        cacheData(cacheKey, it, 15.minutes)
                    }
                }
            }

            emit(Result.success(stockData))

        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    // Exchange Rates
    fun getExchangeRates(base: String = "USD"): Flow<Result<List<ExchangeRate>>> = flow {
        try {
            val cacheKey = "exchange_rates_$base"
            val cached = getCachedData<List<ExchangeRate>>(cacheKey)

            if (cached != null) {
                emit(Result.success(cached))
                return@flow
            }

            val response = apiCallHandler.executeWithRetry {
                exchangeRateService.getLatestRates(base, apiConfig.exchangeRateApiKey)
            }

            val rates = response.getOrNull()?.conversion_rates?.map { (currency, rate) ->
                ExchangeRate(
                    fromCurrency = base,
                    toCurrency = currency,
                    rate = rate,
                    timestamp = Clock.System.now().toLocalDateTime(TimeZone.UTC)
                )
            } ?: emptyList()

            cacheData(cacheKey, rates, 1.hours)
            emit(Result.success(rates))

        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    // Commodity Prices
    fun getCommodityPrices(): Flow<Result<List<CommodityPrice>>> = flow {
        try {
            val commodities = mapOf(
                "GC=F" to "Gold",
                "SI=F" to "Silver",
                "CL=F" to "Crude Oil",
                "NG=F" to "Natural Gas"
            )

            val prices = mutableListOf<CommodityPrice>()

            for ((symbol, name) in commodities) {
                val cacheKey = "commodity_$symbol"
                val cached = getCachedData<CommodityPrice>(cacheKey)

                if (cached != null) {
                    prices.add(cached)
                } else {
                    val result = getCommodityPrice(symbol, name)
                    result.getOrNull()?.let {
                        prices.add(it)
                        cacheData(cacheKey, it, 30.minutes)
                    }
                }
            }

            emit(Result.success(prices))

        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    // Market News
    fun getMarketNews(): Flow<Result<List<MarketNews>>> = flow {
        try {
            val cacheKey = "market_news"
            val cached = getCachedData<List<MarketNews>>(cacheKey)

            if (cached != null) {
                emit(Result.success(cached))
                return@flow
            }

            val response = apiCallHandler.executeWithRetry {
                newsApiService.getTopHeadlines(
                    category = "business",
                    apiKey = apiConfig.newsApiKey
                )
            }

            val news = response.getOrNull()?.articles?.map { article ->
                MarketNews(
                    title = article.title,
                    description = article.description ?: "",
                    source = article.source.name,
                    url = article.url,
                    publishedAt = parseDateTime(article.publishedAt),
                    sentiment = analyzeSentiment(article.title + " " + (article.description ?: ""))
                )
            } ?: emptyList()

            cacheData(cacheKey, news, 1.hours)
            emit(Result.success(news))

        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    // Private helper methods
    private suspend fun getGDP(): Result<Double?> {
        return apiCallHandler.executeWithRetry {
            worldBankService.getIndicatorData(
                indicator = WorldBankService.GDP
            )
        }.map { response ->
            response.firstOrNull()?.firstOrNull()?.value
        }
    }

    private suspend fun getInflation(): Result<Double?> {
        return apiCallHandler.executeWithRetry {
            worldBankService.getIndicatorData(
                indicator = WorldBankService.INFLATION
            )
        }.map { response ->
            response.firstOrNull()?.firstOrNull()?.value
        }
    }

    private suspend fun getUnemployment(): Result<Double?> {
        return apiCallHandler.executeWithRetry {
            worldBankService.getIndicatorData(
                indicator = WorldBankService.UNEMPLOYMENT
            )
        }.map { response ->
            response.firstOrNull()?.firstOrNull()?.value
        }
    }

    private suspend fun getInterestRate(): Result<Double?> {
        return apiCallHandler.executeWithRetry {
            fredService.getSeriesObservations(
                seriesId = FredService.FEDERAL_FUNDS_RATE,
                apiKey = apiConfig.fredApiKey
            )
        }.map { response ->
            response.observations.firstOrNull()?.value?.toDoubleOrNull()
        }
    }

    private suspend fun getStockQuote(symbol: String): Result<StockIndex> {
        return apiCallHandler.executeWithRetry {
            alphaVantageService.getGlobalQuote(
                symbol = symbol,
                apiKey = apiConfig.alphaVantageApiKey
            )
        }.map { response ->
            response.globalQuote.let { quote ->
                StockIndex(
                    symbol = symbol,
                    name = getStockName(symbol),
                    price = quote.price.toDoubleOrNull() ?: 0.0,
                    change = quote.change.toDoubleOrNull() ?: 0.0,
                    changePercent = quote.changePercent.replace("%", "").toDoubleOrNull() ?: 0.0,
                    volume = quote.volume.toLongOrNull() ?: 0,
                    timestamp = Clock.System.now().toLocalDateTime(TimeZone.UTC)
                )
            }
        }
    }

    private suspend fun getCommodityPrice(symbol: String, name: String): Result<CommodityPrice> {
        return apiCallHandler.executeWithRetry {
            alphaVantageService.getCommodityPrice(
                symbol = symbol,
                apiKey = apiConfig.alphaVantageApiKey
            )
        }.map { response ->
            response.globalQuote.let { quote ->
                CommodityPrice(
                    commodity = name,
                    price = quote.price.toDoubleOrNull() ?: 0.0,
                    unit = getCommodityUnit(symbol),
                    change = quote.change.toDoubleOrNull() ?: 0.0,
                    changePercent = quote.changePercent.replace("%", "").toDoubleOrNull() ?: 0.0,
                    timestamp = Clock.System.now().toLocalDateTime(TimeZone.UTC)
                )
            }
        }
    }

    // Utility methods

    private suspend inline fun <reified T> getCachedData(key: String): T? {
        val cached = apiCacheDao.getCacheEntry(key) ?: return null

        // Check if cache is expired
        val now = Clock.System.now()
        if (now > cached.expiresAt) {
            apiCacheDao.deleteCacheEntry(key)
            return null
        }

        return try {
            gson.fromJson(cached.dataJson, T::class.java)
        } catch (e: Exception) {
            null
        }
    }

    private suspend inline fun <reified T> cacheData(key: String, data: T, duration: kotlin.time.Duration) {
        val json = gson.toJson(data)
        val expiresAt = Clock.System.now() + duration

        val cacheEntity = ApiCacheEntity(
            cacheKey = key,
            dataJson = json,
            timestamp = Clock.System.now(),
            expiresAt = expiresAt
        )

        apiCacheDao.insertCacheEntry(cacheEntity)
    }

    private fun getStockName(symbol: String): String {
        return when (symbol) {
            "SPY" -> "S&P 500 ETF"
            "QQQ" -> "Nasdaq 100 ETF"
            "IWM" -> "Russell 2000 ETF"
            "VTI" -> "Total Stock Market ETF"
            else -> symbol
        }
    }

    private fun getCommodityUnit(symbol: String): String {
        return when (symbol) {
            "GC=F" -> "USD per Troy Ounce"
            "SI=F" -> "USD per Troy Ounce"
            "CL=F" -> "USD per Barrel"
            "NG=F" -> "USD per MMBtu"
            else -> "USD"
        }
    }

    private fun parseDateTime(dateString: String): kotlinx.datetime.LocalDateTime {
        return try {
            // Parse ISO date string
            Instant.parse(dateString).toLocalDateTime(TimeZone.UTC)
        } catch (e: Exception) {
            Clock.System.now().toLocalDateTime(TimeZone.UTC)
        }
    }

    private fun analyzeSentiment(text: String): SentimentScore {
        // Simple sentiment analysis - in a real implementation, you'd use ML/NLP
        val positiveWords = setOf("rise", "gain", "increase", "growth", "profit", "bull", "up", "strong")
        val negativeWords = setOf("fall", "drop", "decrease", "loss", "decline", "bear", "down", "weak")

        val words = text.lowercase().split("\\W+".toRegex())
        var positiveCount = 0
        var negativeCount = 0

        words.forEach { word ->
            if (positiveWords.contains(word)) positiveCount++
            if (negativeWords.contains(word)) negativeCount++
        }

        val score = if (positiveCount + negativeCount > 0) {
            (positiveCount - negativeCount).toDouble() / (positiveCount + negativeCount)
        } else 0.0

        return SentimentScore(
            score = score,
            magnitude = (positiveCount + negativeCount).toDouble()
        )
    }

    fun clearCache() {
        scope.launch {
            apiCacheDao.clearAllCache()
        }
    }

    fun cleanupExpiredCache() {
        scope.launch {
            val now = Clock.System.now()
            apiCacheDao.deleteExpiredEntries(now)
        }
    }
}