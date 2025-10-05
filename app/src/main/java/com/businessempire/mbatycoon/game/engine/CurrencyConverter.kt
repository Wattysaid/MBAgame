package com.businessempire.mbatycoon.game.engine

import com.businessempire.mbatycoon.core.domain.models.financial.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import com.ionspin.kotlin.bignum.decimal.RoundingMode
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class CurrencyConverter @Inject constructor() {

    private val decimalMode = DecimalMode(
        decimalPrecision = 6,
        roundingMode = RoundingMode.ROUND_HALF_UP
    )

    // In a real implementation, this would fetch from an API like exchangerate-api.com
    private val exchangeRates = initializeExchangeRates()

    fun convert(
        amount: BigDecimal,
        fromCurrency: Currency,
        toCurrency: Currency,
        includeFee: Boolean = true
    ): CurrencyConversion {
        if (fromCurrency == toCurrency) {
            return CurrencyConversion(
                fromCurrency = fromCurrency,
                toCurrency = toCurrency,
                amount = amount,
                exchangeRate = BigDecimal.ONE,
                convertedAmount = amount,
                fee = BigDecimal.ZERO
            )
        }

        val exchangeRate = getExchangeRate(fromCurrency, toCurrency)
        val convertedAmount = amount.multiply(exchangeRate, decimalMode)

        val fee = if (includeFee) {
            calculateConversionFee(amount, fromCurrency, toCurrency)
        } else {
            BigDecimal.ZERO
        }

        val finalAmount = convertedAmount - fee

        return CurrencyConversion(
            fromCurrency = fromCurrency,
            toCurrency = toCurrency,
            amount = amount,
            exchangeRate = exchangeRate,
            convertedAmount = finalAmount,
            fee = fee
        )
    }

    fun getExchangeRate(fromCurrency: Currency, toCurrency: Currency): BigDecimal {
        if (fromCurrency == toCurrency) return BigDecimal.ONE

        // Try direct rate first
        val directKey = "${fromCurrency.code}_${toCurrency.code}"
        exchangeRates[directKey]?.let { return it.rate }

        // Try inverse rate
        val inverseKey = "${toCurrency.code}_${fromCurrency.code}"
        exchangeRates[inverseKey]?.let { return it.inverseRate }

        // Try cross via USD
        val usdToFrom = getUSDRate(fromCurrency)
        val usdToTo = getUSDRate(toCurrency)

        return if (usdToFrom != null && usdToTo != null) {
            usdToTo.divide(usdToFrom, decimalMode)
        } else {
            BigDecimal.ONE // Fallback
        }
    }

    fun updateExchangeRates(newRates: Map<String, BigDecimal>) {
        // In a real implementation, this would update from external API
        // For now, just simulate rate fluctuations
        newRates.forEach { (key, newRate) ->
            exchangeRates[key]?.let { existing ->
                val updatedRate = ExchangeRate(
                    baseCurrency = existing.baseCurrency,
                    targetCurrency = existing.targetCurrency,
                    rate = newRate,
                    inverseRate = BigDecimal.ONE.divide(newRate, decimalMode),
                    lastUpdated = LocalDateTime.now(),
                    source = "API_UPDATE"
                )
                exchangeRates[key] = updatedRate
            }
        }
    }

    fun simulateMarketVolatility() {
        // Simulate daily exchange rate movements
        exchangeRates.forEach { (key, rate) ->
            // Random movement between -2% and +2%
            val changePercent = (Random.nextDouble() - 0.5) * 0.04
            val newRate = rate.rate * BigDecimal(1 + changePercent)

            exchangeRates[key] = rate.copy(
                rate = newRate,
                inverseRate = BigDecimal.ONE.divide(newRate, decimalMode),
                lastUpdated = LocalDateTime.now()
            )
        }
    }

    fun calculateCurrencyExposure(
        positions: Map<Currency, BigDecimal>,
        baseCurrency: Currency
    ): Map<Currency, BigDecimal> {
        return positions.mapValues { (currency, amount) ->
            if (currency == baseCurrency) {
                amount
            } else {
                convert(amount, currency, baseCurrency, includeFee = false).convertedAmount
            }
        }
    }

    fun calculateHedgeRatio(
        exposedAmount: BigDecimal,
        hedgeCurrency: Currency,
        baseCurrency: Currency
    ): BigDecimal {
        val exchangeRate = getExchangeRate(hedgeCurrency, baseCurrency)
        return exposedAmount.divide(exchangeRate, decimalMode)
    }

    fun getCurrencyStrengthIndex(currency: Currency): Double {
        // Simplified currency strength calculation
        // In reality, this would compare against a basket of currencies
        val usdRate = getUSDRate(currency) ?: return 0.0
        return usdRate.toDouble()
    }

    private fun getUSDRate(currency: Currency): BigDecimal? {
        if (currency == Currency.USD) return BigDecimal.ONE

        val usdKey = "USD_${currency.code}"
        return exchangeRates[usdKey]?.rate
    }

    private fun calculateConversionFee(
        amount: BigDecimal,
        fromCurrency: Currency,
        toCurrency: Currency
    ): BigDecimal {
        // Simplified fee structure
        val baseFee = BigDecimal("0.01") // 1% base fee
        val minimumFee = BigDecimal("10") // Minimum fee
        val maximumFee = BigDecimal("1000") // Maximum fee

        val calculatedFee = amount.multiply(baseFee, decimalMode)
        return maxOf(minimumFee, minOf(calculatedFee, maximumFee))
    }

    private fun initializeExchangeRates(): MutableMap<String, ExchangeRate> {
        val rates = mutableMapOf<String, ExchangeRate>()
        val now = LocalDateTime.now()

        // USD as base currency rates (approximate real-world rates as of 2024)
        rates["USD_EUR"] = ExchangeRate(Currency.USD, Currency.EUR, BigDecimal("0.85"), BigDecimal("1.176"), now, "INITIAL")
        rates["USD_GBP"] = ExchangeRate(Currency.USD, Currency.GBP, BigDecimal("0.73"), BigDecimal("1.370"), now, "INITIAL")
        rates["USD_JPY"] = ExchangeRate(Currency.USD, Currency.JPY, BigDecimal("110.0"), BigDecimal("0.00909"), now, "INITIAL")
        rates["USD_CAD"] = ExchangeRate(Currency.USD, Currency.CAD, BigDecimal("1.25"), BigDecimal("0.800"), now, "INITIAL")
        rates["USD_AUD"] = ExchangeRate(Currency.USD, Currency.AUD, BigDecimal("1.35"), BigDecimal("0.741"), now, "INITIAL")
        rates["USD_CHF"] = ExchangeRate(Currency.USD, Currency.CHF, BigDecimal("0.92"), BigDecimal("1.087"), now, "INITIAL")
        rates["USD_CNY"] = ExchangeRate(Currency.USD, Currency.CNY, BigDecimal("6.45"), BigDecimal("0.155"), now, "INITIAL")
        rates["USD_SEK"] = ExchangeRate(Currency.USD, Currency.SEK, BigDecimal("8.50"), BigDecimal("0.118"), now, "INITIAL")
        rates["USD_NZD"] = ExchangeRate(Currency.USD, Currency.NZD, BigDecimal("1.40"), BigDecimal("0.714"), now, "INITIAL")
        rates["USD_SGD"] = ExchangeRate(Currency.USD, Currency.SGD, BigDecimal("1.32"), BigDecimal("0.758"), now, "INITIAL")
        rates["USD_HKD"] = ExchangeRate(Currency.USD, Currency.HKD, BigDecimal("7.80"), BigDecimal("0.128"), now, "INITIAL")
        rates["USD_NOK"] = ExchangeRate(Currency.USD, Currency.NOK, BigDecimal("8.20"), BigDecimal("0.122"), now, "INITIAL")
        rates["USD_KRW"] = ExchangeRate(Currency.USD, Currency.KRW, BigDecimal("1180.0"), BigDecimal("0.000847"), now, "INITIAL")
        rates["USD_TRY"] = ExchangeRate(Currency.USD, Currency.TRY, BigDecimal("8.50"), BigDecimal("0.118"), now, "INITIAL")
        rates["USD_INR"] = ExchangeRate(Currency.USD, Currency.INR, BigDecimal("74.5"), BigDecimal("0.0134"), now, "INITIAL")
        rates["USD_BRL"] = ExchangeRate(Currency.USD, Currency.BRL, BigDecimal("4.95"), BigDecimal("0.202"), now, "INITIAL")
        rates["USD_ZAR"] = ExchangeRate(Currency.USD, Currency.ZAR, BigDecimal("15.2"), BigDecimal("0.0658"), now, "INITIAL")
        rates["USD_MXN"] = ExchangeRate(Currency.USD, Currency.MXN, BigDecimal("16.8"), BigDecimal("0.0595"), now, "INITIAL")
        rates["USD_RUB"] = ExchangeRate(Currency.USD, Currency.RUB, BigDecimal("65.0"), BigDecimal("0.0154"), now, "INITIAL")
        rates["USD_AED"] = ExchangeRate(Currency.USD, Currency.AED, BigDecimal("3.67"), BigDecimal("0.272"), now, "INITIAL")

        return rates
    }
}