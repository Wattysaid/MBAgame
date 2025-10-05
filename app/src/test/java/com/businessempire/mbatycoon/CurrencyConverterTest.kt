package com.businessempire.mbatycoon

import com.businessempire.mbatycoon.core.domain.models.financial.Currency
import com.businessempire.mbatycoon.game.engine.CurrencyConverter
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CurrencyConverterTest {

    private lateinit var currencyConverter: CurrencyConverter

    @Before
    fun setup() {
        currencyConverter = CurrencyConverter()
    }

    @Test
    fun `convert same currency returns same amount`() {
        // Given
        val amount = BigDecimal(1000)
        val currency = Currency.USD

        // When
        val conversion = currencyConverter.convert(amount, currency, currency)

        // Then
        assertEquals(amount, conversion.convertedAmount)
        assertEquals(BigDecimal.ONE, conversion.exchangeRate)
        assertEquals(BigDecimal.ZERO, conversion.fee)
    }

    @Test
    fun `convert USD to EUR applies correct exchange rate`() {
        // Given
        val amount = BigDecimal(1000)
        val usdRate = currencyConverter.getExchangeRate(Currency.USD, Currency.EUR)

        // When
        val conversion = currencyConverter.convert(amount, Currency.USD, Currency.EUR, includeFee = false)

        // Then
        val expectedAmount = amount.multiply(usdRate)
        assertEquals(expectedAmount, conversion.convertedAmount)
        assertEquals(usdRate, conversion.exchangeRate)
    }

    @Test
    fun `convert with fee includes conversion fee`() {
        // Given
        val amount = BigDecimal(10000)

        // When
        val conversionWithFee = currencyConverter.convert(amount, Currency.USD, Currency.EUR, includeFee = true)
        val conversionWithoutFee = currencyConverter.convert(amount, Currency.USD, Currency.EUR, includeFee = false)

        // Then
        assertTrue(conversionWithFee.fee > BigDecimal.ZERO)
        assertTrue(conversionWithFee.convertedAmount < conversionWithoutFee.convertedAmount)
    }

    @Test
    fun `getExchangeRate returns consistent rates for inverse conversions`() {
        // Given
        val usdToEur = currencyConverter.getExchangeRate(Currency.USD, Currency.EUR)
        val eurToUsd = currencyConverter.getExchangeRate(Currency.EUR, Currency.USD)

        // When & Then
        val product = usdToEur.multiply(eurToUsd)
        assertTrue(product > BigDecimal("0.99") && product < BigDecimal("1.01")) // Should be approximately 1
    }

    @Test
    fun `calculateCurrencyExposure converts all positions to base currency`() {
        // Given
        val positions = mapOf(
            Currency.USD to BigDecimal(1000),
            Currency.EUR to BigDecimal(500),
            Currency.GBP to BigDecimal(300)
        )
        val baseCurrency = Currency.USD

        // When
        val exposures = currencyConverter.calculateCurrencyExposure(positions, baseCurrency)

        // Then
        assertEquals(BigDecimal(1000), exposures[Currency.USD]) // No conversion needed
        assertTrue(exposures[Currency.EUR] != BigDecimal(500)) // Should be converted
        assertTrue(exposures[Currency.GBP] != BigDecimal(300)) // Should be converted
    }

    @Test
    fun `calculateHedgeRatio provides correct hedge amount`() {
        // Given
        val exposedAmount = BigDecimal(100000)
        val hedgeCurrency = Currency.EUR
        val baseCurrency = Currency.USD

        // When
        val hedgeRatio = currencyConverter.calculateHedgeRatio(exposedAmount, hedgeCurrency, baseCurrency)

        // Then
        val exchangeRate = currencyConverter.getExchangeRate(hedgeCurrency, baseCurrency)
        val expectedHedge = exposedAmount.divide(exchangeRate)
        assertEquals(expectedHedge, hedgeRatio)
    }

    @Test
    fun `getCurrencyStrengthIndex returns positive values`() {
        // When & Then
        assertTrue(currencyConverter.getCurrencyStrengthIndex(Currency.USD) >= 0.0)
        assertTrue(currencyConverter.getCurrencyStrengthIndex(Currency.EUR) >= 0.0)
        assertTrue(currencyConverter.getCurrencyStrengthIndex(Currency.JPY) >= 0.0)
    }

    @Test
    fun `simulateMarketVolatility changes exchange rates slightly`() {
        // Given
        val initialUsdToEur = currencyConverter.getExchangeRate(Currency.USD, Currency.EUR)

        // When
        currencyConverter.simulateMarketVolatility()
        val afterUsdToEur = currencyConverter.getExchangeRate(Currency.USD, Currency.EUR)

        // Then
        // Rates should change but not drastically (within ±2% in the simulation)
        val change = (afterUsdToEur - initialUsdToEur).abs()
        val changePercent = change.divide(initialUsdToEur).toDouble()
        assertTrue(changePercent < 0.05) // Less than 5% change
    }

    @Test
    fun `conversion fee is within reasonable bounds`() {
        // Given
        val smallAmount = BigDecimal(100)
        val largeAmount = BigDecimal(100000)

        // When
        val smallConversion = currencyConverter.convert(smallAmount, Currency.USD, Currency.EUR)
        val largeConversion = currencyConverter.convert(largeAmount, Currency.USD, Currency.EUR)

        // Then
        assertTrue(smallConversion.fee >= BigDecimal(10)) // Minimum fee
        assertTrue(largeConversion.fee <= BigDecimal(1000)) // Maximum fee
        assertTrue(largeConversion.fee > smallConversion.fee) // Larger amount has higher fee
    }
}