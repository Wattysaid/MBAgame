package com.businessempire.mbatycoon.core.utils

import com.businessempire.mbatycoon.core.domain.models.ApiConfig
import kotlinx.coroutines.delay
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class ApiCallHandler @Inject constructor(
    private val apiConfig: ApiConfig
) {

    private val rateLimiter = RateLimiter()

    suspend fun <T> executeWithRetry(
        apiCall: suspend () -> Response<T>
    ): Result<T> {
        // Check rate limit
        rateLimiter.acquire()

        var lastException: Exception? = null

        repeat(apiConfig.maxRetries) { attempt ->
            try {
                val response = apiCall()

                return if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        Result.success(body)
                    } else {
                        Result.failure(IOException("Response body is null"))
                    }
                } else {
                    when (response.code()) {
                        429 -> { // Rate limited
                            if (attempt < apiConfig.maxRetries - 1) {
                                delay(getBackoffDelay(attempt))
                                return@repeat
                            }
                            Result.failure(ApiException.RateLimitException("API rate limit exceeded"))
                        }
                        401 -> Result.failure(ApiException.AuthenticationException("Invalid API key"))
                        403 -> Result.failure(ApiException.AuthorizationException("API access forbidden"))
                        404 -> Result.failure(ApiException.NotFoundException("API endpoint not found"))
                        in 500..599 -> {
                            if (attempt < apiConfig.maxRetries - 1) {
                                delay(getBackoffDelay(attempt))
                                return@repeat
                            }
                            Result.failure(ApiException.ServerException("Server error: ${response.code()}"))
                        }
                        else -> Result.failure(ApiException.HttpException("HTTP ${response.code()}: ${response.message()}"))
                    }
                }

            } catch (e: Exception) {
                lastException = e

                when (e) {
                    is SocketTimeoutException -> {
                        if (attempt < apiConfig.maxRetries - 1) {
                            delay(getBackoffDelay(attempt))
                            return@repeat
                        }
                    }
                    is UnknownHostException -> {
                        // Network is unavailable, don't retry
                        return Result.failure(ApiException.NetworkException("Network unavailable", e))
                    }
                    is IOException -> {
                        if (attempt < apiConfig.maxRetries - 1) {
                            delay(getBackoffDelay(attempt))
                            return@repeat
                        }
                    }
                    else -> {
                        // Don't retry for other exceptions
                        return Result.failure(ApiException.UnknownException("Unexpected error", e))
                    }
                }
            }
        }

        return Result.failure(lastException ?: ApiException.UnknownException("All retry attempts failed"))
    }

    private fun getBackoffDelay(attempt: Int): Long {
        // Exponential backoff: baseDelay * 2^attempt + jitter
        val baseDelay = apiConfig.retryDelayMs
        val exponentialDelay = baseDelay * (1L shl attempt) // 2^attempt
        val jitter = (Math.random() * 1000).toLong() // Add up to 1 second of jitter
        return exponentialDelay + jitter
    }

    private class RateLimiter {
        private var lastRequestTime = 0L
        private val minIntervalMs = 100L // Minimum 100ms between requests

        suspend fun acquire() {
            val currentTime = System.currentTimeMillis()
            val timeSinceLastRequest = currentTime - lastRequestTime

            if (timeSinceLastRequest < minIntervalMs) {
                delay(minIntervalMs - timeSinceLastRequest)
            }

            lastRequestTime = System.currentTimeMillis()
        }
    }
}

// Custom API exceptions
sealed class ApiException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class NetworkException(message: String, cause: Throwable? = null) : ApiException(message, cause)
    class AuthenticationException(message: String) : ApiException(message)
    class AuthorizationException(message: String) : ApiException(message)
    class RateLimitException(message: String) : ApiException(message)
    class NotFoundException(message: String) : ApiException(message)
    class ServerException(message: String) : ApiException(message)
    class HttpException(message: String) : ApiException(message)
    class UnknownException(message: String, cause: Throwable? = null) : ApiException(message, cause)
}