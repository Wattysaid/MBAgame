package com.businessempire.mbatycoon.game.engine.marketing

import com.businessempire.mbatycoon.core.domain.models.marketing.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow

@Singleton
class MarketingAnalyticsEngine @Inject constructor() {

    // Customer Lifetime Value (CLV) Calculations
    fun calculateCLV(
        customer: Customer,
        discountRate: Double = 0.1,
        timeHorizonYears: Int = 5
    ): BigDecimal {
        // Historical CLV based on actual customer data
        val historicalCLV = customer.totalSpent

        // Predictive CLV using customer metrics
        val predictiveCLV = calculatePredictiveCLV(
            customer.averageOrderValue,
            customer.purchaseFrequency,
            customer.churnProbability,
            discountRate,
            timeHorizonYears
        )

        // Weighted average of historical and predictive CLV
        return (historicalCLV * BigDecimal(0.6)) + (predictiveCLV * BigDecimal(0.4))
    }

    fun calculatePredictiveCLV(
        averageOrderValue: BigDecimal,
        purchaseFrequency: Double,
        churnProbability: Double,
        discountRate: Double,
        timeHorizonYears: Int
    ): BigDecimal {
        val annualRevenue = averageOrderValue.toDouble() * purchaseFrequency * 12
        val retentionRate = 1.0 - churnProbability

        var clv = 0.0
        for (year in 1..timeHorizonYears) {
            val discountedRevenue = annualRevenue * (retentionRate.pow(year)) / (1 + discountRate).pow(year)
            clv += discountedRevenue
        }

        return BigDecimal(clv)
    }

    fun calculateSegmentCLV(segment: CustomerSegment): BigDecimal {
        return segment.averageLifetimeValue
    }

    // Customer Acquisition Cost (CAC) Calculations
    fun calculateCAC(
        totalMarketingSpend: BigDecimal,
        newCustomersAcquired: Int,
        timePeriodMonths: Int = 12
    ): BigDecimal {
        return if (newCustomersAcquired > 0) {
            totalMarketingSpend / BigDecimal(newCustomersAcquired)
        } else BigDecimal.ZERO
    }

    fun calculateChannelCAC(
        channelSpend: BigDecimal,
        channelConversions: Int
    ): BigDecimal {
        return if (channelConversions > 0) {
            channelSpend / BigDecimal(channelConversions)
        } else BigDecimal.ZERO
    }

    fun calculateBlendedCAC(
        channelMetrics: Map<MarketingChannel, ChannelMetrics>
    ): BigDecimal {
        val totalSpend = channelMetrics.values.sumOf { it.cost }
        val totalConversions = channelMetrics.values.sumOf { it.conversions }

        return if (totalConversions > 0) {
            BigDecimal(totalSpend / totalConversions)
        } else BigDecimal.ZERO
    }

    // Price Elasticity Modeling
    fun calculatePriceElasticity(
        priceChanges: List<PriceChangeData>,
        demandChanges: List<DemandChangeData>
    ): Double {
        require(priceChanges.size == demandChanges.size) { "Price and demand data must have same size" }

        val priceChangesPercent = priceChanges.map { it.percentageChange }
        val demandChangesPercent = demandChanges.map { it.percentageChange }

        // Calculate average elasticity
        var totalElasticity = 0.0
        for (i in priceChangesPercent.indices) {
            if (priceChangesPercent[i] != 0.0) {
                totalElasticity += demandChangesPercent[i] / priceChangesPercent[i]
            }
        }

        return totalElasticity / priceChangesPercent.size
    }

    fun optimizePrice(
        currentPrice: BigDecimal,
        priceElasticity: Double,
        targetMargin: Double,
        costPerUnit: BigDecimal
    ): BigDecimal {
        // Price optimization using elasticity
        val elasticity = priceElasticity.coerceIn(-2.0, -0.1) // Elastic to inelastic range

        // Target price = cost / (1 - margin)
        val targetPriceFromMargin = costPerUnit / BigDecimal(1 - targetMargin)

        // Elasticity-adjusted price
        val elasticityAdjustment = 1 + (elasticity * 0.1) // Small adjustment based on elasticity
        val optimizedPrice = currentPrice * BigDecimal(elasticityAdjustment)

        // Balance between margin target and elasticity
        return (targetPriceFromMargin + optimizedPrice) / BigDecimal(2)
    }

    // Market Share Simulation
    fun simulateMarketShare(
        currentShare: Double,
        marketingSpend: BigDecimal,
        competitorSpend: BigDecimal,
        marketGrowthRate: Double,
        timePeriodMonths: Int
    ): MarketShareProjection {
        val monthlyGrowth = marketGrowthRate / 12
        var projectedShare = currentShare

        for (month in 1..timePeriodMonths) {
            // Market share change based on relative marketing spend
            val spendRatio = marketingSpend.toDouble() / competitorSpend.toDouble()
            val shareChange = (spendRatio - 1.0) * 0.01 * (1 + monthlyGrowth) // 1% max change per month

            projectedShare = (projectedShare + shareChange).coerceIn(0.0, 1.0)
        }

        return MarketShareProjection(
            currentShare = currentShare,
            projectedShare = projectedShare,
            growthRate = (projectedShare - currentShare) / currentShare,
            confidence = 0.7
        )
    }

    // Viral Coefficient Calculations
    fun calculateViralCoefficient(
        invitesSent: Int,
        invitesAccepted: Int,
        conversionRate: Double = 0.1
    ): Double {
        return if (invitesSent > 0) {
            (invitesAccepted.toDouble() / invitesSent) * conversionRate
        } else 0.0
    }

    fun calculateViralGrowth(
        initialUsers: Int,
        viralCoefficient: Double,
        timePeriods: Int
    ): ViralGrowthProjection {
        var totalUsers = initialUsers.toDouble()
        val growthData = mutableListOf<Double>()

        for (period in 1..timePeriods) {
            totalUsers *= (1 + viralCoefficient)
            growthData.add(totalUsers)
        }

        return ViralGrowthProjection(
            initialUsers = initialUsers,
            finalUsers = totalUsers.toInt(),
            growthRate = (totalUsers - initialUsers) / initialUsers,
            periods = timePeriods,
            growthData = growthData
        )
    }

    // Churn Prediction Models
    fun predictChurnProbability(
        customer: Customer,
        historicalData: List<CustomerChurnData>
    ): Double {
        // Simple logistic regression-based prediction
        var riskScore = 0.0

        // Recency factor
        val daysSinceLastPurchase = java.time.LocalDate.now().toEpochDay() -
                                  customer.lastPurchaseDate.date.toEpochDay(java.time.ZoneOffset.UTC)
        riskScore += when {
            daysSinceLastPurchase > 90 -> 0.4
            daysSinceLastPurchase > 60 -> 0.2
            daysSinceLastPurchase > 30 -> 0.1
            else -> 0.0
        }

        // Frequency factor
        riskScore += when {
            customer.purchaseFrequency < 0.5 -> 0.3
            customer.purchaseFrequency < 1.0 -> 0.1
            else -> 0.0
        }

        // Loyalty factor
        riskScore += (1.0 - customer.loyaltyScore) * 0.2

        // Engagement factor
        riskScore += (1.0 - customer.behavior.engagementScore) * 0.2

        // Apply sigmoid function for probability
        return 1.0 / (1.0 + Math.E.pow(-riskScore))
    }

    fun calculateChurnRate(
        customersAtStart: Int,
        customersAtEnd: Int,
        newCustomers: Int
    ): Double {
        val customersLost = customersAtStart - (customersAtEnd - newCustomers)
        return if (customersAtStart > 0) customersLost.toDouble() / customersAtStart else 0.0
    }

    // NPS Score System
    fun calculateNPS(responses: List<NPSResponse>): NPSResult {
        val promoters = responses.count { it.score >= 9 }
        val passives = responses.count { it.score in 7..8 }
        val detractors = responses.count { it.score <= 6 }

        val totalResponses = responses.size
        val npsScore = if (totalResponses > 0) {
            ((promoters - detractors).toDouble() / totalResponses) * 100
        } else 0.0

        return NPSResult(
            npsScore = npsScore,
            promoters = promoters,
            passives = passives,
            detractors = detractors,
            totalResponses = totalResponses,
            responseRate = responses.size.toDouble() / 1000, // Assuming 1000 customers surveyed
            calculatedAt = LocalDateTime.now()
        )
    }

    // Attribution Modeling
    fun calculateAttributionWeights(
        customerJourney: CustomerJourney,
        model: AttributionModel = AttributionModel.LINEAR
    ): Map<MarketingChannel, Double> {
        val touchpoints = customerJourney.touchpoints
        val weights = mutableMapOf<MarketingChannel, Double>()

        when (model) {
            AttributionModel.FIRST_TOUCH -> {
                val firstTouchpoint = touchpoints.minByOrNull { it.timestamp }
                firstTouchpoint?.let { weights[it.channel] = 1.0 }
            }
            AttributionModel.LAST_TOUCH -> {
                val lastTouchpoint = touchpoints.maxByOrNull { it.timestamp }
                lastTouchpoint?.let { weights[it.channel] = 1.0 }
            }
            AttributionModel.LINEAR -> {
                val uniqueChannels = touchpoints.map { it.channel }.distinct()
                val weight = 1.0 / uniqueChannels.size
                uniqueChannels.forEach { weights[it] = weight }
            }
            AttributionModel.TIME_DECAY -> {
                val totalWeight = touchpoints.size.toDouble()
                touchpoints.forEachIndexed { index, touchpoint ->
                    val position = index + 1
                    weights[touchpoint.channel] = (weights[touchpoint.channel] ?: 0.0) +
                                                 (2.0 * position / (totalWeight * (totalWeight + 1)))
                }
            }
            AttributionModel.POSITION_BASED -> {
                val firstWeight = 0.4
                val lastWeight = 0.4
                val middleWeight = 0.2

                if (touchpoints.size == 1) {
                    weights[touchpoints[0].channel] = 1.0
                } else {
                    // First touch
                    weights[touchpoints[0].channel] = (weights[touchpoints[0].channel] ?: 0.0) + firstWeight

                    // Last touch
                    weights[touchpoints.last().channel] = (weights[touchpoints.last().channel] ?: 0.0) + lastWeight

                    // Middle touches
                    if (touchpoints.size > 2) {
                        val middleTouches = touchpoints.subList(1, touchpoints.size - 1)
                        val middleWeightPerTouch = middleWeight / middleTouches.size
                        middleTouches.forEach { touchpoint ->
                            weights[touchpoint.channel] = (weights[touchpoint.channel] ?: 0.0) + middleWeightPerTouch
                        }
                    }
                }
            }
        }

        return weights
    }

    fun calculateMultiTouchAttribution(
        journeys: List<CustomerJourney>
    ): Map<MarketingChannel, Double> {
        val channelContributions = mutableMapOf<MarketingChannel, Double>()
        var totalValue = 0.0

        journeys.forEach { journey ->
            val attribution = calculateAttributionWeights(journey, AttributionModel.LINEAR)
            val journeyValue = journey.journeyValue.toDouble()

            attribution.forEach { (channel, weight) ->
                channelContributions[channel] = (channelContributions[channel] ?: 0.0) + (weight * journeyValue)
            }

            totalValue += journeyValue
        }

        // Convert to percentages
        return channelContributions.mapValues { (_, contribution) ->
            if (totalValue > 0) contribution / totalValue else 0.0
        }
    }
}

// Supporting data classes
data class PriceChangeData(
    val oldPrice: BigDecimal,
    val newPrice: BigDecimal,
    val percentageChange: Double = ((newPrice - oldPrice) / oldPrice).toDouble()
)

data class DemandChangeData(
    val oldDemand: Int,
    val newDemand: Int,
    val percentageChange: Double = ((newDemand - oldDemand).toDouble() / oldDemand)
)

data class MarketShareProjection(
    val currentShare: Double,
    val projectedShare: Double,
    val growthRate: Double,
    val confidence: Double
)

data class ViralGrowthProjection(
    val initialUsers: Int,
    val finalUsers: Int,
    val growthRate: Double,
    val periods: Int,
    val growthData: List<Double>
)

data class CustomerChurnData(
    val customerId: String,
    val churned: Boolean,
    val daysSinceLastPurchase: Int,
    val purchaseFrequency: Double,
    val loyaltyScore: Double,
    val engagementScore: Double
)

data class NPSResponse(
    val customerId: String,
    val score: Int, // 0-10
    val feedback: String? = null,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

data class NPSResult(
    val npsScore: Double,
    val promoters: Int,
    val passives: Int,
    val detractors: Int,
    val totalResponses: Int,
    val responseRate: Double,
    val calculatedAt: LocalDateTime
)

enum class AttributionModel {
    FIRST_TOUCH,
    LAST_TOUCH,
    LINEAR,
    TIME_DECAY,
    POSITION_BASED
}