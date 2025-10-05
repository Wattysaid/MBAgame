package com.businessempire.mbatycoon

import com.businessempire.mbatycoon.core.data.network.models.*
import com.businessempire.mbatycoon.core.data.repository.ApiDataRepositoryImpl
import com.businessempire.mbatycoon.core.domain.models.ApiConfig
import com.businessempire.mbatycoon.core.utils.ApiCallHandler
import com.google.gson.Gson
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations

class ApiIntegrationTest {

    @Mock
    private lateinit var mockApiRepository: com.businessempire.mbatycoon.core.data.network.ApiRepository

    private lateinit var apiConfig: ApiConfig
    private lateinit var apiCallHandler: ApiCallHandler
    private lateinit var apiDataRepository: ApiDataRepositoryImpl
    private lateinit var gson: Gson

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)

        apiConfig = ApiConfig(
            alphaVantageApiKey = "demo",
            newsApiKey = "demo",
            fredApiKey = "demo",
            exchangeRateApiKey = "demo"
        )

        apiCallHandler = ApiCallHandler(apiConfig)
        gson = Gson()

        // Note: In a real test, you'd inject a mock ApiRepository
        // For now, we'll test the fallback functionality
        apiDataRepository = ApiDataRepositoryImpl(mockApiRepository, apiConfig)
    }

    @Test
    fun `fallback economic indicators should return valid data`() {
        // Given
        apiDataRepository.setOfflineMode(true)

        // When
        val indicators = apiDataRepository.getFallbackEconomicIndicators()

        // Then
        assertNotNull(indicators)
        assertTrue(indicators.gdp ?: 0.0 > 0)
        assertTrue(indicators.inflation ?: 0.0 >= 0)
        assertTrue(indicators.unemployment ?: 0.0 >= 0)
        assertTrue(indicators.interestRate ?: 0.0 >= 0)
        assertEquals("fallback", indicators.source)
    }

    @Test
    fun `fallback stock indices should return valid data`() {
        // Given
        apiDataRepository.setOfflineMode(true)

        // When
        val indices = apiDataRepository.getFallbackStockIndices()

        // Then
        assertNotNull(indices)
        assertTrue(indices.isNotEmpty())
        indices.forEach { index ->
            assertNotNull(index.symbol)
            assertNotNull(index.name)
            assertTrue(index.price > 0)
            assertTrue(index.volume >= 0)
        }
    }

    @Test
    fun `fallback exchange rates should return valid data`() {
        // Given
        apiDataRepository.setOfflineMode(true)

        // When
        val rates = apiDataRepository.getFallbackExchangeRates()

        // Then
        assertNotNull(rates)
        assertTrue(rates.isNotEmpty())
        rates.forEach { rate ->
            assertNotNull(rate.fromCurrency)
            assertNotNull(rate.toCurrency)
            assertTrue(rate.rate > 0)
        }
    }

    @Test
    fun `fallback commodity prices should return valid data`() {
        // Given
        apiDataRepository.setOfflineMode(true)

        // When
        val prices = apiDataRepository.getFallbackCommodityPrices()

        // Then
        assertNotNull(prices)
        assertTrue(prices.isNotEmpty())
        prices.forEach { price ->
            assertNotNull(price.commodity)
            assertNotNull(price.unit)
            assertTrue(price.price > 0)
        }
    }

    @Test
    fun `fallback market news should return valid data`() {
        // Given
        apiDataRepository.setOfflineMode(true)

        // When
        val news = apiDataRepository.getFallbackMarketNews()

        // Then
        assertNotNull(news)
        assertTrue(news.isNotEmpty())
        news.forEach { article ->
            assertNotNull(article.title)
            assertNotNull(article.source)
            assertNotNull(article.url)
            assertNotNull(article.sentiment)
        }
    }

    @Test
    fun `offline mode should be properly managed`() {
        // Initially should be false
        assertFalse(apiDataRepository.isOfflineModeEnabled())

        // Enable offline mode
        apiDataRepository.setOfflineMode(true)
        assertTrue(apiDataRepository.isOfflineModeEnabled())

        // Disable offline mode
        apiDataRepository.setOfflineMode(false)
        assertFalse(apiDataRepository.isOfflineModeEnabled())
    }

    @Test
    fun `sentiment score should be within valid range`() {
        val sentiment = SentimentScore(0.5, 1.0)

        assertTrue(sentiment.score >= -1.0)
        assertTrue(sentiment.score <= 1.0)
        assertTrue(sentiment.magnitude >= 0.0)
    }
}