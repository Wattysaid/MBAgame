package com.businessempire.mbatycoon.game.engine.marketing

import com.businessempire.mbatycoon.core.domain.models.marketing.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt
import kotlin.random.Random

@Singleton
class ABTestingSimulator @Inject constructor() {

    suspend fun runABTest(
        campaignId: String,
        testName: String,
        variable: TestVariable,
        controlVariant: TestVariant,
        testVariant: TestVariant,
        sampleSize: Int,
        durationDays: Int
    ): ABTest {
        val test = ABTest(
            id = "ab_${System.currentTimeMillis()}",
            campaignId = campaignId,
            testName = testName,
            variable = variable,
            controlGroup = controlVariant,
            testGroup = testVariant,
            sampleSize = sampleSize,
            confidenceLevel = 0.95,
            status = ABTestStatus.RUNNING,
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plus(durationDays * 24 * 60 * 60 * 1000L)
        )

        // Simulate test execution
        simulateTestExecution(test, durationDays)

        return test.copy(
            status = ABTestStatus.COMPLETED,
            results = calculateTestResults(test)
        )
    }

    suspend fun runAutomatedABTest(
        campaign: MarketingCampaign,
        variable: TestVariable,
        baseVariant: TestVariant
    ): ABTest {
        // Generate test variant based on variable type
        val testVariant = generateTestVariant(variable, baseVariant)

        return runABTest(
            campaignId = campaign.id,
            testName = "Auto ${variable.name} Test",
            variable = variable,
            controlVariant = baseVariant,
            testVariant = testVariant,
            sampleSize = calculateOptimalSampleSize(campaign),
            durationDays = 7 // Standard test duration
        )
    }

    fun calculateOptimalSampleSize(campaign: MarketingCampaign): Int {
        // Calculate sample size using statistical power analysis
        // Simplified formula: n = (Z^2 * p * (1-p)) / E^2
        val zScore = 1.96 // 95% confidence
        val baselineConversion = 0.05 // 5% baseline conversion rate
        val minimumDetectableEffect = 0.01 // 1% minimum detectable difference
        val power = 0.8

        val numerator = zScore * zScore * baselineConversion * (1 - baselineConversion)
        val denominator = minimumDetectableEffect * minimumDetectableEffect

        return (numerator / denominator).toInt().coerceIn(1000, 10000)
    }

    fun calculateTestResults(test: ABTest): ABTestResults {
        val controlConversion = test.controlGroup.conversions.toDouble() / test.controlGroup.impressions
        val testConversion = test.testGroup.conversions.toDouble() / test.testGroup.impressions

        val improvement = if (controlConversion > 0) {
            ((testConversion - controlConversion) / controlConversion) * 100
        } else 0.0

        val statisticalSignificance = calculateStatisticalSignificance(test)
        val winner = if (improvement > 0 && statisticalSignificance) test.testGroup else test.controlGroup

        val recommendations = generateRecommendations(test, improvement, statisticalSignificance)

        return ABTestResults(
            winner = winner,
            confidence = if (statisticalSignificance) 0.95 else 0.0,
            statisticalSignificance = statisticalSignificance,
            improvement = improvement,
            recommendations = recommendations
        )
    }

    fun getTestSuggestions(campaign: MarketingCampaign): List<ABTestSuggestion> {
        val suggestions = mutableListOf<ABTestSuggestion>()

        // Subject line suggestions for email campaigns
        if (campaign.channels.contains(MarketingChannel.EMAIL)) {
            suggestions.add(ABTestSuggestion(
                variable = TestVariable.SUBJECT_LINE,
                description = "Test different email subject lines to improve open rates",
                expectedImpact = 0.15,
                confidence = 0.8
            ))
        }

        // Creative suggestions for social media
        if (campaign.channels.any { it.name.contains("SOCIAL") }) {
            suggestions.add(ABTestSuggestion(
                variable = TestVariable.CREATIVE,
                description = "Test different ad creatives and visuals",
                expectedImpact = 0.12,
                confidence = 0.75
            ))
        }

        // Offer suggestions for all campaigns
        suggestions.add(ABTestSuggestion(
            variable = TestVariable.OFFER,
            description = "Test different pricing or promotional offers",
            expectedImpact = 0.2,
            confidence = 0.85
        ))

        // Timing suggestions
        suggestions.add(ABTestSuggestion(
            variable = TestVariable.TIMING,
            description = "Test different send times or campaign timing",
            expectedImpact = 0.08,
            confidence = 0.7
        ))

        return suggestions.sortedByDescending { it.expectedImpact }
    }

    fun calculateTestPower(test: ABTest): Double {
        // Calculate statistical power of the test
        val controlRate = test.controlGroup.conversions.toDouble() / test.controlGroup.impressions
        val testRate = test.testGroup.conversions.toDouble() / test.testGroup.impressions
        val effectSize = Math.abs(testRate - controlRate)

        if (effectSize == 0.0) return 0.0

        val sampleSize = test.sampleSize
        val standardError = sqrt((controlRate * (1 - controlRate) / sampleSize) +
                                (testRate * (1 - testRate) / sampleSize))

        val zScore = effectSize / standardError
        // Simplified power calculation
        return Math.min(0.99, 1 - (1 / sqrt(2 * Math.PI)) * Math.exp(-zScore * zScore / 2))
    }

    private suspend fun simulateTestExecution(test: ABTest, durationDays: Int) {
        // Simulate daily data collection
        for (day in 1..durationDays) {
            // Simulate traffic split (50/50)
            val dailyImpressions = test.sampleSize / durationDays
            val controlImpressions = dailyImpressions / 2
            val testImpressions = dailyImpressions / 2

            // Simulate conversions with some variance
            val controlConversions = simulateConversions(controlImpressions, test.controlGroup)
            val testConversions = simulateConversions(testImpressions, test.testGroup)

            // Update test variants with daily data
            test.controlGroup = test.controlGroup.copy(
                impressions = test.controlGroup.impressions + controlImpressions,
                clicks = test.controlGroup.clicks + (controlImpressions * 0.02).toInt(),
                conversions = test.controlGroup.conversions + controlConversions
            )

            test.testGroup = test.testGroup.copy(
                impressions = test.testGroup.impressions + testImpressions,
                clicks = test.testGroup.clicks + (testImpressions * 0.025).toInt(), // Slightly better CTR
                conversions = test.testGroup.conversions + testConversions
            )

            // Simulate delay between days
            delay(100L)
        }
    }

    private fun simulateConversions(impressions: Int, variant: TestVariant): Int {
        // Base conversion rate
        var conversionRate = 0.03 // 3% base

        // Adjust based on variant (simplified)
        when (variant.name.lowercase()) {
            "control" -> conversionRate *= 1.0
            "test" -> conversionRate *= 1.1 // 10% improvement
            else -> conversionRate *= 0.95 // Slight degradation for unknown variants
        }

        // Add random variance
        conversionRate *= (0.8 + Random.nextDouble() * 0.4) // ±20% variance

        return (impressions * conversionRate).toInt()
    }

    private fun generateTestVariant(variable: TestVariable, baseVariant: TestVariant): TestVariant {
        return when (variable) {
            TestVariable.SUBJECT_LINE -> TestVariant(
                name = "Optimized Subject",
                description = "More compelling subject line with urgency and personalization"
            )
            TestVariable.CREATIVE -> TestVariant(
                name = "New Creative",
                description = "Updated visuals with better call-to-action"
            )
            TestVariable.OFFER -> TestVariant(
                name = "Discount Offer",
                description = "10% discount offer vs standard pricing"
            )
            TestVariable.TIMING -> TestVariant(
                name = "Evening Send",
                description = "Send campaign in the evening instead of morning"
            )
            TestVariable.CHANNEL -> TestVariant(
                name = "Alternative Channel",
                description = "Test campaign on different marketing channel"
            )
            TestVariable.TARGETING -> TestVariant(
                name = "Refined Targeting",
                description = "More specific audience targeting"
            )
        }
    }

    private fun calculateStatisticalSignificance(test: ABTest): Boolean {
        // Simplified chi-square test for proportions
        val controlConversions = test.controlGroup.conversions
        val controlImpressions = test.controlGroup.impressions
        val testConversions = test.testGroup.conversions
        val testImpressions = test.testGroup.impressions

        if (controlImpressions == 0 || testImpressions == 0) return false

        val controlRate = controlConversions.toDouble() / controlImpressions
        val testRate = testConversions.toDouble() / testImpressions

        val pooledRate = (controlConversions + testConversions).toDouble() /
                        (controlImpressions + testImpressions)

        val se = sqrt(pooledRate * (1 - pooledRate) * (1.0/controlImpressions + 1.0/testImpressions))
        val zScore = Math.abs(testRate - controlRate) / se

        return zScore > 1.96 // 95% confidence level
    }

    private fun generateRecommendations(
        test: ABTest,
        improvement: Double,
        isSignificant: Boolean
    ): String {
        return when {
            isSignificant && improvement > 10 -> {
                "Strong positive result! Implement the test variant immediately. " +
                "Expected improvement: ${String.format("%.1f", improvement)}%"
            }
            isSignificant && improvement > 0 -> {
                "Positive result with statistical significance. " +
                "Consider implementing the test variant. " +
                "Improvement: ${String.format("%.1f", improvement)}%"
            }
            isSignificant && improvement < 0 -> {
                "Test variant performed worse. Stick with the control. " +
                "Decline: ${String.format("%.1f", Math.abs(improvement))}%"
            }
            else -> {
                "Results are inconclusive. Consider running the test longer or with larger sample size. " +
                "Current improvement: ${String.format("%.1f", improvement)}%"
            }
        }
    }
}

data class ABTestSuggestion(
    val variable: TestVariable,
    val description: String,
    val expectedImpact: Double,
    val confidence: Double
)