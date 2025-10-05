package com.businessempire.mbatycoon.core.domain.models.financial

import com.ionspin.kotlin.bignum.decimal.BigDecimal

data class CurrencyConversion(
    val fromCurrency: Currency,
    val toCurrency: Currency,
    val amount: BigDecimal,
    val exchangeRate: BigDecimal,
    val convertedAmount: BigDecimal,
    val fee: BigDecimal = BigDecimal.ZERO,
    val timestamp: kotlinx.datetime.LocalDateTime = kotlinx.datetime.LocalDateTime.now()
)

data class ExchangeRate(
    val baseCurrency: Currency,
    val targetCurrency: Currency,
    val rate: BigDecimal,
    val inverseRate: BigDecimal,
    val lastUpdated: kotlinx.datetime.LocalDateTime,
    val source: String
)

enum class Currency(val code: String, val symbol: String, val name: String) {
    USD("USD", "$", "US Dollar"),
    EUR("EUR", "€", "Euro"),
    GBP("GBP", "£", "British Pound"),
    JPY("JPY", "¥", "Japanese Yen"),
    CAD("CAD", "C$", "Canadian Dollar"),
    AUD("AUD", "A$", "Australian Dollar"),
    CHF("CHF", "Fr.", "Swiss Franc"),
    CNY("CNY", "¥", "Chinese Yuan"),
    SEK("SEK", "kr", "Swedish Krona"),
    NZD("NZD", "NZ$", "New Zealand Dollar"),
    SGD("SGD", "S$", "Singapore Dollar"),
    HKD("HKD", "HK$", "Hong Kong Dollar"),
    NOK("NOK", "kr", "Norwegian Krone"),
    KRW("KRW", "₩", "South Korean Won"),
    TRY("TRY", "₺", "Turkish Lira"),
    INR("INR", "₹", "Indian Rupee"),
    BRL("BRL", "R$", "Brazilian Real"),
    ZAR("ZAR", "R", "South African Rand"),
    MXN("MXN", "$", "Mexican Peso"),
    RUB("RUB", "₽", "Russian Ruble"),
    AED("AED", "د.إ", "UAE Dirham")
}

data class CurrencyPosition(
    val currency: Currency,
    val amount: BigDecimal,
    val averageCost: BigDecimal = BigDecimal.ZERO,
    val unrealizedGains: BigDecimal = BigDecimal.ZERO
)

data class MultiCurrencyBalance(
    val baseCurrency: Currency,
    val positions: Map<Currency, CurrencyPosition>,
    val totalValueInBase: BigDecimal,
    val lastUpdated: kotlinx.datetime.LocalDateTime = kotlinx.datetime.LocalDateTime.now()
)