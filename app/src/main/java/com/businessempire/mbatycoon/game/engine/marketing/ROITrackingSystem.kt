package com.businessempire.mbatycoon.game.engine.marketing

import com.businessempire.mbatycoon.core.domain.models.financial.Period
import com.businessempire.mbatycoon.core.domain.models.financial.PeriodType
import com.businessempire.mbatycoon.core.domain.models.marketing.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ROITrackingSystem @Inject constructor() {

    fun calculateCampaignROI(performance: CampaignPerformance): Double {
        val totalRevenue = performance.revenue.toDouble()
        val totalCost = performance.customerAcquisitionCost.toDouble() * performance.conversions

        return if (totalCost > 0) totalRevenue / totalCost else 0.0
    }

    fun calculateChannelROI(channelMetrics: ChannelMetrics): Double {
        return channelMetrics.roi
    }

    fun calculateOverallROI(
        totalRevenue: BigDecimal,
        totalMarketingSpend: BigDecimal
    ): Double {
        return if (totalMarketingSpend > BigDecimal.ZERO) {
            (totalRevenue / totalMarketingSpend).toDouble()
        } else 0.0
    }

    fun calculateROIPeriod(period: Period, campaigns: List<MarketingCampaign>): ROIAnalysis {
        val periodCampaigns = filterCampaignsByPeriod(campaigns, period)
        val totalRevenue = periodCampaigns.sumOf { it.performance.revenue }
        val totalSpend = periodCampaigns.sumOf { it.spent }

        val channelROI = MarketingChannel.values().associateWith { channel ->
            val channelCampaigns = periodCampaigns.filter { channel in it.channels }
            val channelRevenue = channelCampaigns.sumOf { it.performance.revenue }
            val channelSpend = channelCampaigns.sumOf { it.spent }

            if (channelSpend > BigDecimal.ZERO) {
                (channelRevenue / channelSpend).toDouble()
            } else 0.0
        }

        val campaignROI = periodCampaigns.associate { campaign ->
            campaign.id to calculateCampaignROI(campaign.performance)
        }

        val segmentROI = mutableMapOf<String, Double>()
        // Group campaigns by primary target segment
        periodCampaigns.groupBy { it.targetSegments.firstOrNull()?.id ?: "unknown" }
            .forEach { (segmentId, segmentCampaigns) ->
                val segmentRevenue = segmentCampaigns.sumOf { it.performance.revenue }
                val segmentSpend = segmentCampaigns.sumOf { it.spent }

                segmentROI[segmentId] = if (segmentSpend > BigDecimal.ZERO) {
                    (segmentRevenue / segmentSpend).toDouble()
                } else 0.0
            }

        // Calculate payback period (simplified)
        val monthlyRevenue = totalRevenue.toDouble() / 12 // Assume 12-month period
        val monthlySpend = totalSpend.toDouble() / 12
        val paybackPeriod = if (monthlySpend > 0) totalSpend.toDouble() / monthlyRevenue else 0.0

        return ROIAnalysis(
            overallROI = calculateOverallROI(totalRevenue, totalSpend),
            channelROI = channelROI,
            campaignROI = campaignROI,
            roiBySegment = segmentROI,
            paybackPeriod = paybackPeriod
        )
    }

    fun calculateCustomerAcquisitionROI(
        cac: BigDecimal,
        averageCustomerValue: BigDecimal,
        customerLifespanYears: Int = 3
    ): Double {
        val totalCustomerValue = averageCustomerValue * BigDecimal(customerLifespanYears)

        return if (cac > BigDecimal.ZERO) {
            (totalCustomerValue / cac).toDouble()
        } else 0.0
    }

    fun calculateMarketingAttributionROI(
        attributionResults: AttributionAnalysis,
        totalRevenue: BigDecimal
    ): Map<MarketingChannel, Double> {
        return MarketingChannel.values().associateWith { channel ->
            val attributionWeight = attributionResults.multiTouch[channel] ?: 0.0
            attributionWeight * totalRevenue.toDouble()
        }
    }

    fun generateMarketingAnalytics(
        period: Period,
        customers: List<Customer>,
        campaigns: List<MarketingCampaign>,
        channelMetrics: Map<MarketingChannel, ChannelMetrics>
    ): MarketingAnalytics {
        val customerMetrics = calculateCustomerMetrics(customers, period)
        val campaignMetrics = calculateCampaignMetrics(campaigns, period)
        val roiAnalysis = calculateROIPeriod(period, campaigns)
        val attributionAnalysis = calculateAttributionAnalysis(campaigns, customers)

        return MarketingAnalytics(
            period = period,
            customerMetrics = customerMetrics,
            campaignMetrics = campaignMetrics,
            channelMetrics = channelMetrics,
            roiAnalysis = roiAnalysis,
            attributionModels = attributionAnalysis
        )
    }

    private fun calculateCustomerMetrics(customers: List<Customer>, period: Period): CustomerMetrics {
        val periodCustomers = filterCustomersByPeriod(customers, period)

        val newCustomers = periodCustomers.count { isNewCustomer(it, period) }
        val churnedCustomers = periodCustomers.count { it.churnProbability > 0.5 }
        val retentionRate = 1.0 - (churnedCustomers.toDouble() / periodCustomers.size)
        val churnRate = churnedCustomers.toDouble() / periodCustomers.size

        val averageLifetimeValue = periodCustomers.map { it.lifetimeValue.toDouble() }.average()
        val customerAcquisitionCost = calculateBlendedCAC(channelMetrics = emptyMap()) // Placeholder

        val clvToCacRatio = if (customerAcquisitionCost.toDouble() > 0) {
            averageLifetimeValue / customerAcquisitionCost.toDouble()
        } else 0.0

        // Simplified NPS calculation
        val npsScore = calculateSimpleNPS(periodCustomers)

        return CustomerMetrics(
            totalCustomers = periodCustomers.size,
            newCustomers = newCustomers,
            churnedCustomers = churnedCustomers,
            retentionRate = retentionRate,
            churnRate = churnRate,
            averageLifetimeValue = BigDecimal(averageLifetimeValue),
            customerAcquisitionCost = customerAcquisitionCost,
            clvToCacRatio = clvToCacRatio,
            npsScore = npsScore
        )
    }

    private fun calculateCampaignMetrics(campaigns: List<MarketingCampaign>, period: Period): CampaignMetrics {
        val periodCampaigns = filterCampaignsByPeriod(campaigns, period)

        val totalBudget = periodCampaigns.sumOf { it.budget }
        val totalSpent = periodCampaigns.sumOf { it.spent }
        val averageROI = periodCampaigns.map { calculateCampaignROI(it.performance) }.average()

        val bestCampaign = periodCampaigns.maxByOrNull { calculateCampaignROI(it.performance) }
        val worstCampaign = periodCampaigns.minByOrNull { calculateCampaignROI(it.performance) }

        return CampaignMetrics(
            totalCampaigns = periodCampaigns.size,
            activeCampaigns = periodCampaigns.count { it.status == CampaignStatus.ACTIVE },
            totalBudget = totalBudget,
            totalSpent = totalSpent,
            averageROI = averageROI,
            bestPerformingCampaign = bestCampaign?.name ?: "None",
            worstPerformingCampaign = worstCampaign?.name ?: "None"
        )
    }

    private fun calculateAttributionAnalysis(
        campaigns: List<MarketingCampaign>,
        customers: List<Customer>
    ): AttributionAnalysis {
        // Simplified attribution analysis
        val channelContributions = mutableMapOf<MarketingChannel, Double>()

        // First-touch attribution
        val firstTouch = mutableMapOf<MarketingChannel, Double>()
        customers.forEach { customer ->
            // Assume first campaign touch determines attribution
            val firstChannel = campaigns.find { campaign ->
                campaign.targetSegments.any { segment ->
                    customer.segment.id == segment.id
                }
            }?.channels?.firstOrNull()

            firstChannel?.let {
                firstTouch[it] = (firstTouch[it] ?: 0.0) + customer.lifetimeValue.toDouble()
            }
        }

        // Last-touch attribution (simplified)
        val lastTouch = firstTouch.toMutableMap() // Same as first-touch for simplicity

        // Multi-touch attribution (equal weight)
        val multiTouch = mutableMapOf<MarketingChannel, Double>()
        val totalValue = customers.sumOf { it.lifetimeValue.toDouble() }
        MarketingChannel.values().forEach { channel ->
            multiTouch[channel] = totalValue / MarketingChannel.values().size
        }

        // Algorithmic attribution (placeholder)
        val algorithmic = multiTouch.toMutableMap()

        return AttributionAnalysis(
            firstTouch = firstTouch,
            lastTouch = lastTouch,
            multiTouch = multiTouch,
            algorithmic = algorithmic
        )
    }

    private fun filterCampaignsByPeriod(campaigns: List<MarketingCampaign>, period: Period): List<MarketingCampaign> {
        // Simplified filtering - in real implementation, check campaign dates
        return campaigns
    }

    private fun filterCustomersByPeriod(customers: List<Customer>, period: Period): List<Customer> {
        // Simplified filtering - in real implementation, check customer dates
        return customers
    }

    private fun isNewCustomer(customer: Customer, period: Period): Boolean {
        // Simplified check - in real implementation, check if customer was acquired in period
        return customer.createdAt.date.toEpochDay(java.time.ZoneOffset.UTC) >=
               period.year * 365L // Rough approximation
    }

    private fun calculateSimpleNPS(customers: List<Customer>): Double {
        // Simplified NPS based on loyalty scores
        val promoters = customers.count { it.loyaltyScore >= 0.8 }
        val detractors = customers.count { it.loyaltyScore <= 0.4 }
        val total = customers.size

        return if (total > 0) {
            ((promoters - detractors).toDouble() / total) * 100
        } else 0.0
    }
}