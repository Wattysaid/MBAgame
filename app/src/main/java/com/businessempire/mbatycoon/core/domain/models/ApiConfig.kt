package com.businessempire.mbatycoon.core.domain.models

data class ApiConfig(
    val alphaVantageApiKey: String,
    val worldBankApiKey: String = "", // World Bank doesn't require API key
    val newsApiKey: String,
    val fredApiKey: String,
    val exchangeRateApiKey: String,
    val enableCaching: Boolean = true,
    val cacheExpirationHours: Int = 24,
    val enableOfflineMode: Boolean = true,
    val maxRetries: Int = 3,
    val retryDelayMs: Long = 1000,
    val requestTimeoutSeconds: Long = 30
)