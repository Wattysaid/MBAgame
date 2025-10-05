package com.businessempire.mbatycoon.core.data.network.models

import com.google.gson.annotations.SerializedName
import kotlinx.datetime.LocalDateTime

// Alpha Vantage API Models
data class AlphaVantageGlobalQuote(
    @SerializedName("Global Quote")
    val globalQuote: GlobalQuoteData
)

data class GlobalQuoteData(
    @SerializedName("01. symbol")
    val symbol: String,
    @SerializedName("02. open")
    val open: String,
    @SerializedName("03. high")
    val high: String,
    @SerializedName("04. low")
    val low: String,
    @SerializedName("05. price")
    val price: String,
    @SerializedName("06. volume")
    val volume: String,
    @SerializedName("07. latest trading day")
    val latestTradingDay: String,
    @SerializedName("08. previous close")
    val previousClose: String,
    @SerializedName("09. change")
    val change: String,
    @SerializedName("10. change percent")
    val changePercent: String
)

data class AlphaVantageTimeSeries(
    @SerializedName("Meta Data")
    val metaData: TimeSeriesMetaData,
    @SerializedName("Time Series (Daily)")
    val timeSeries: Map<String, TimeSeriesData>
)

data class TimeSeriesMetaData(
    @SerializedName("1. Information")
    val information: String,
    @SerializedName("2. Symbol")
    val symbol: String,
    @SerializedName("3. Last Refreshed")
    val lastRefreshed: String,
    @SerializedName("4. Output Size")
    val outputSize: String,
    @SerializedName("5. Time Zone")
    val timeZone: String
)

data class TimeSeriesData(
    @SerializedName("1. open")
    val open: String,
    @SerializedName("2. high")
    val high: String,
    @SerializedName("3. low")
    val low: String,
    @SerializedName("4. close")
    val close: String,
    @SerializedName("5. volume")
    val volume: String
)

// World Bank API Models
data class WorldBankIndicatorResponse(
    val indicator: WorldBankIndicator,
    val country: WorldBankCountry,
    val countryiso3code: String,
    val date: String,
    val value: Double?,
    val unit: String,
    val obs_status: String,
    val decimal: Int
)

data class WorldBankIndicator(
    val id: String,
    val value: String
)

data class WorldBankCountry(
    val id: String,
    val value: String
)

// News API Models
data class NewsApiResponse(
    val status: String,
    val totalResults: Int,
    val articles: List<NewsArticle>
)

data class NewsArticle(
    val source: NewsSource,
    val author: String?,
    val title: String,
    val description: String?,
    val url: String,
    val urlToImage: String?,
    val publishedAt: String,
    val content: String?
)

data class NewsSource(
    val id: String?,
    val name: String
)

// FRED API Models (Federal Reserve Economic Data)
data class FredSeriesResponse(
    val realtime_start: String,
    val realtime_end: String,
    val observation_start: String,
    val observation_end: String,
    val units: String,
    val output_type: Int,
    val file_type: String,
    val order_by: String,
    val sort_order: String,
    val count: Int,
    val offset: Int,
    val limit: Int,
    val observations: List<FredObservation>
)

data class FredObservation(
    val realtime_start: String,
    val realtime_end: String,
    val date: String,
    val value: String
)

// Exchange Rate API Models
data class ExchangeRateResponse(
    val result: String,
    val documentation: String,
    val terms_of_use: String,
    val time_last_update_unix: Long,
    val time_last_update_utc: String,
    val time_next_update_unix: Long,
    val time_next_update_utc: String,
    val base_code: String,
    val conversion_rates: Map<String, Double>
)

// Commodity Price API Models (using Alpha Vantage or similar)
data class CommodityPriceResponse(
    @SerializedName("Global Quote")
    val globalQuote: CommodityQuoteData
)

data class CommodityQuoteData(
    @SerializedName("01. symbol")
    val symbol: String,
    @SerializedName("02. open")
    val open: String,
    @SerializedName("03. high")
    val high: String,
    @SerializedName("04. low")
    val low: String,
    @SerializedName("05. price")
    val price: String,
    @SerializedName("06. volume")
    val volume: String,
    @SerializedName("07. latest trading day")
    val latestTradingDay: String,
    @SerializedName("08. previous close")
    val previousClose: String,
    @SerializedName("09. change")
    val change: String,
    @SerializedName("10. change percent")
    val changePercent: String
)

// Unified API Response Models for Game Integration
data class EconomicIndicators(
    val gdp: Double?,
    val inflation: Double?,
    val unemployment: Double?,
    val interestRate: Double?,
    val timestamp: LocalDateTime,
    val source: String
)

data class StockIndex(
    val symbol: String,
    val name: String,
    val price: Double,
    val change: Double,
    val changePercent: Double,
    val volume: Long,
    val timestamp: LocalDateTime
)

data class ExchangeRate(
    val fromCurrency: String,
    val toCurrency: String,
    val rate: Double,
    val timestamp: LocalDateTime
)

data class CommodityPrice(
    val commodity: String,
    val price: Double,
    val unit: String,
    val change: Double,
    val changePercent: Double,
    val timestamp: LocalDateTime
)

data class MarketNews(
    val title: String,
    val description: String,
    val source: String,
    val url: String,
    val publishedAt: LocalDateTime,
    val sentiment: SentimentScore
)

data class SentimentScore(
    val score: Double, // -1.0 to 1.0 (negative to positive)
    val magnitude: Double
)

// API Error Models
data class ApiError(
    val code: String,
    val message: String,
    val timestamp: LocalDateTime
)

// Cache Models
data class CachedApiResponse<T>(
    val data: T,
    val timestamp: LocalDateTime,
    val expiresAt: LocalDateTime,
    val source: String
)