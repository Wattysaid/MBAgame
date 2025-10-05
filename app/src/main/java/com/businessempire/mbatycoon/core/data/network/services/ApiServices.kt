package com.businessempire.mbatycoon.core.data.network.services

import com.businessempire.mbatycoon.core.data.network.models.*
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

// Alpha Vantage API Service
interface AlphaVantageService {

    @GET("query")
    suspend fun getGlobalQuote(
        @Query("function") function: String = "GLOBAL_QUOTE",
        @Query("symbol") symbol: String,
        @Query("apikey") apiKey: String
    ): Response<AlphaVantageGlobalQuote>

    @GET("query")
    suspend fun getTimeSeriesDaily(
        @Query("function") function: String = "TIME_SERIES_DAILY",
        @Query("symbol") symbol: String,
        @Query("outputsize") outputSize: String = "compact",
        @Query("apikey") apiKey: String
    ): Response<AlphaVantageTimeSeries>

    @GET("query")
    suspend fun getCommodityPrice(
        @Query("function") function: String = "GLOBAL_QUOTE",
        @Query("symbol") symbol: String, // e.g., "WTI" for oil, "GC=F" for gold
        @Query("apikey") apiKey: String
    ): Response<CommodityPriceResponse>
}

// World Bank API Service
interface WorldBankService {

    @GET("v2/country/{country}/indicator/{indicator}")
    suspend fun getIndicatorData(
        @retrofit2.http.Path("country") country: String = "USA",
        @retrofit2.http.Path("indicator") indicator: String,
        @Query("format") format: String = "json",
        @Query("date") date: String? = null,
        @Query("per_page") perPage: Int = 1
    ): Response<List<List<WorldBankIndicatorResponse>>>

    companion object {
        // Common indicators
        const val GDP = "NY.GDP.MKTP.CD" // GDP (current US$)
        const val INFLATION = "FP.CPI.TOTL.ZG" // Inflation, consumer prices (annual %)
        const val UNEMPLOYMENT = "SL.UEM.TOTL.ZS" // Unemployment, total (% of total labor force)
        const val INTEREST_RATE = "FR.INR.LEND" // Lending interest rate (%)
    }
}

// News API Service
interface NewsApiService {

    @GET("v2/top-headlines")
    suspend fun getTopHeadlines(
        @Query("country") country: String = "us",
        @Query("category") category: String = "business",
        @Query("apiKey") apiKey: String,
        @Query("pageSize") pageSize: Int = 20
    ): Response<NewsApiResponse>

    @GET("v2/everything")
    suspend fun searchNews(
        @Query("q") query: String,
        @Query("language") language: String = "en",
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("apiKey") apiKey: String,
        @Query("pageSize") pageSize: Int = 20
    ): Response<NewsApiResponse>
}

// FRED API Service (Federal Reserve Economic Data)
interface FredService {

    @GET("fred/series/observations")
    suspend fun getSeriesObservations(
        @Query("series_id") seriesId: String,
        @Query("api_key") apiKey: String,
        @Query("file_type") fileType: String = "json",
        @Query("limit") limit: Int = 1,
        @Query("sort_order") sortOrder: String = "desc"
    ): Response<FredSeriesResponse>

    companion object {
        // Common FRED series IDs
        const val FEDERAL_FUNDS_RATE = "FEDFUNDS" // Effective Federal Funds Rate
        const val TREASURY_10Y = "DGS10" // 10-Year Treasury Constant Maturity Rate
        const val CPI = "CPIAUCSL" // Consumer Price Index for All Urban Consumers
        const val UNEMPLOYMENT_RATE = "UNRATE" // Unemployment Rate
        const val GDP = "GDP" // Gross Domestic Product
    }
}

// Exchange Rate API Service
interface ExchangeRateService {

    @GET("v6/latest/{base}")
    suspend fun getLatestRates(
        @retrofit2.http.Path("base") base: String = "USD",
        @Query("apikey") apiKey: String
    ): Response<ExchangeRateResponse>

    @GET("v6/pair/{from}/{to}")
    suspend fun getPairRate(
        @retrofit2.http.Path("from") from: String,
        @retrofit2.http.Path("to") to: String,
        @Query("apikey") apiKey: String
    ): Response<ExchangeRateResponse>
}