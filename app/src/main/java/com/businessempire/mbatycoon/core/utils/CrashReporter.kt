package com.businessempire.mbatycoon.core.utils

import android.content.Context
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CrashReporter @Inject constructor(
    private val context: Context
) {

    private val crashlytics = FirebaseCrashlytics.getInstance()

    init {
        // Configure crash reporting
        crashlytics.setCrashlyticsCollectionEnabled(true)
        crashlytics.setCustomKey("app_version", "1.0.0")
        crashlytics.setCustomKey("build_type", "debug")
    }

    fun logException(throwable: Throwable, context: String = "") {
        Log.e(TAG, "Exception in $context", throwable)

        // Add custom context
        crashlytics.setCustomKey("error_context", context)
        crashlytics.setCustomKey("error_timestamp",
            Clock.System.now().toLocalDateTime(TimeZone.UTC).toString())

        // Record the exception
        crashlytics.recordException(throwable)
    }

    fun logError(message: String, context: String = "") {
        Log.e(TAG, "Error in $context: $message")

        crashlytics.setCustomKey("error_message", message)
        crashlytics.setCustomKey("error_context", context)
        crashlytics.setCustomKey("error_timestamp",
            Clock.System.now().toLocalDateTime(TimeZone.UTC).toString())

        crashlytics.log("Error: $message in $context")
    }

    fun setUserId(userId: String) {
        crashlytics.setUserId(userId)
    }

    fun setGameState(companyId: String, level: Int, cashBalance: String) {
        crashlytics.setCustomKey("company_id", companyId)
        crashlytics.setCustomKey("company_level", level)
        crashlytics.setCustomKey("cash_balance", cashBalance)
    }

    fun logGameEvent(event: String, parameters: Map<String, String> = emptyMap()) {
        val message = "Game Event: $event with params: ${parameters.entries.joinToString()}"
        Log.i(TAG, message)
        crashlytics.log(message)

        // Set custom keys for important events
        parameters.forEach { (key, value) ->
            crashlytics.setCustomKey("event_$key", value)
        }
    }

    fun logPerformanceMetric(metricName: String, value: Long, unit: String = "ms") {
        crashlytics.setCustomKey("perf_$metricName", "$value$unit")
        Log.d(TAG, "Performance: $metricName = $value$unit")
    }

    companion object {
        private const val TAG = "CrashReporter"
    }
}