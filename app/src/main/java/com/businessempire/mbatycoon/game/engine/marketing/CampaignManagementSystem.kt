package com.businessempire.mbatycoon.game.engine.marketing

import com.businessempire.mbatycoon.core.domain.models.marketing.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random
import kotlin.time.Duration.Companion.days

@Singleton
class CampaignManagementSystem @Inject constructor(
    private val customerSegmentationEngine: CustomerSegmentationEngine,
    private val roiTrackingSystem: ROITrackingSystem
) {

    private val activeCampaigns = mutableListOf<MarketingCampaign>()
    private val campaignResults = mutableMapOf<String, CampaignPerformance>()

    suspend fun createCampaign(
        name: String,
        description: String,
        type: CampaignType,
        channels: List<MarketingChannel>,
        targetSegments: List<CustomerSegment>,
        budget: BigDecimal,
        durationDays: Int,
        goals: CampaignGoals
    ): MarketingCampaign {
        val campaign = MarketingCampaign(
            id = "camp_${System.currentTimeMillis()}",
            name = name,
            description = description,
            type = type,
            status = CampaignStatus.DRAFT,
            channels = channels,
            targetSegments = targetSegments,
            budget = budget,
            spent = BigDecimal.ZERO,
            startDate = LocalDateTime.now(),
            endDate = LocalDateTime.now().plus(durationDays.days),
            goals = goals,
            performance = CampaignPerformance(
                impressions = 0,
                clicks = 0,
                conversions = 0,
                revenue = BigDecimal.ZERO,
                costPerAcquisition = BigDecimal.ZERO,
                returnOnInvestment = 0.0,
                clickThroughRate = 0.0,
                conversionRate = 0.0,
                customerAcquisitionCost = BigDecimal.ZERO
            )
        )

        activeCampaigns.add(campaign)
        return campaign
    }

    suspend fun launchCampaign(campaignId: String) {
        val campaign = activeCampaigns.find { it.id == campaignId } ?: return

        val updatedCampaign = campaign.copy(status = CampaignStatus.ACTIVE)
        activeCampaigns[activeCampaigns.indexOf(campaign)] = updatedCampaign

        // Simulate campaign execution
        simulateCampaignExecution(updatedCampaign)
    }

    suspend fun pauseCampaign(campaignId: String) {
        val campaign = activeCampaigns.find { it.id == campaignId } ?: return
        val updatedCampaign = campaign.copy(status = CampaignStatus.PAUSED)
        activeCampaigns[activeCampaigns.indexOf(campaign)] = updatedCampaign
    }

    suspend fun cancelCampaign(campaignId: String) {
        val campaign = activeCampaigns.find { it.id == campaignId } ?: return
        val updatedCampaign = campaign.copy(status = CampaignStatus.CANCELLED)
        activeCampaigns[activeCampaigns.indexOf(campaign)] = updatedCampaign
    }

    fun getActiveCampaigns(): List<MarketingCampaign> {
        return activeCampaigns.filter { it.status == CampaignStatus.ACTIVE }
    }

    fun getCampaignPerformance(campaignId: String): CampaignPerformance? {
        return campaignResults[campaignId]
    }

    fun getCampaignROI(campaignId: String): Double {
        val performance = campaignResults[campaignId] ?: return 0.0
        return roiTrackingSystem.calculateCampaignROI(performance)
    }

    fun optimizeCampaignBudget(campaignId: String): BigDecimal {
        val campaign = activeCampaigns.find { it.id == campaignId } ?: return BigDecimal.ZERO
        val performance = campaignResults[campaignId] ?: return campaign.budget

        // Simple optimization: increase budget for high-performing campaigns
        val roi = getCampaignROI(campaignId)
        return when {
            roi > 3.0 -> campaign.budget * BigDecimal(1.5) // High ROI, increase budget
            roi > 1.5 -> campaign.budget * BigDecimal(1.2) // Good ROI, moderate increase
            roi > 1.0 -> campaign.budget // Break-even, maintain budget
            else -> campaign.budget * BigDecimal(0.8) // Poor ROI, reduce budget
        }
    }

    fun getChannelPerformance(channel: MarketingChannel): ChannelMetrics {
        val channelCampaigns = activeCampaigns.filter { channel in it.channels }
        val totalSpent = channelCampaigns.sumOf { it.spent }
        val totalRevenue = channelCampaigns.sumOf { campaignResults[it.id]?.revenue ?: BigDecimal.ZERO }
        val totalImpressions = channelCampaigns.sumOf { campaignResults[it.id]?.impressions ?: 0 }
        val totalClicks = channelCampaigns.sumOf { campaignResults[it.id]?.clicks ?: 0 }
        val totalConversions = channelCampaigns.sumOf { campaignResults[it.id]?.conversions ?: 0 }

        return ChannelMetrics(
            impressions = totalImpressions,
            clicks = totalClicks,
            conversions = totalConversions,
            revenue = totalRevenue,
            cost = totalSpent.toDouble(),
            roi = if (totalSpent > BigDecimal.ZERO) (totalRevenue / totalSpent).toDouble() else 0.0,
            cac = if (totalConversions > 0) (totalSpent / BigDecimal(totalConversions)).toDouble() else 0.0,
            ctr = if (totalImpressions > 0) totalClicks.toDouble() / totalImpressions else 0.0,
            cvr = if (totalClicks > 0) totalConversions.toDouble() / totalClicks else 0.0
        )
    }

    private suspend fun simulateCampaignExecution(campaign: MarketingCampaign) {
        val totalDuration = campaign.endDate.toInstant(TimeZone.UTC)
            .minus(campaign.startDate.toInstant(TimeZone.UTC)).inWholeDays

        var currentDay = 0
        val dailyBudget = campaign.budget / BigDecimal(totalDuration)

        while (currentDay < totalDuration && campaign.status == CampaignStatus.ACTIVE) {
            // Simulate daily campaign activity
            val dailyPerformance = simulateDailyPerformance(campaign, dailyBudget)
            updateCampaignPerformance(campaign.id, dailyPerformance)

            // Simulate realistic delay between marketing spend and results
            delay((1..3).random() * 1000L) // 1-3 seconds delay

            currentDay++
        }

        // Mark campaign as completed
        val index = activeCampaigns.indexOf(campaign)
        if (index >= 0) {
            activeCampaigns[index] = campaign.copy(status = CampaignStatus.COMPLETED)
        }
    }

    private fun simulateDailyPerformance(campaign: MarketingCampaign, dailyBudget: BigDecimal): CampaignPerformance {
        // Base performance multipliers by channel
        val channelMultipliers = mapOf(
            MarketingChannel.SOCIAL_ORGANIC to 1.0,
            MarketingChannel.SOCIAL_PAID to 2.5,
            MarketingChannel.EMAIL to 3.0,
            MarketingChannel.CONTENT to 1.5,
            MarketingChannel.SEO to 1.2,
            MarketingChannel.SEM to 4.0,
            MarketingChannel.TRADITIONAL_ADS to 2.0,
            MarketingChannel.INFLUENCER to 3.5,
            MarketingChannel.REFERRAL to 5.0,
            MarketingChannel.EVENT to 2.8,
            MarketingChannel.DIRECT_MAIL to 1.8,
            MarketingChannel.PARTNERSHIPS to 2.2
        )

        // Segment size affects reach
        val totalTargetSize = campaign.targetSegments.sumOf { it.size }
        val reachMultiplier = when {
            totalTargetSize > 10000 -> 1.5
            totalTargetSize > 5000 -> 1.2
            totalTargetSize > 1000 -> 1.0
            else -> 0.8
        }

        // Campaign type affects conversion rates
        val typeMultipliers = mapOf(
            CampaignType.ACQUISITION to 1.0,
            CampaignType.RETENTION to 1.3,
            CampaignType.BRAND_AWARENESS to 0.8,
            CampaignType.PRODUCT_LAUNCH to 1.2,
            CampaignType.SEASONAL to 1.1,
            CampaignType.REACTIVATION to 1.4
        )

        val baseImpressions = (dailyBudget.toDouble() * 100).toInt() // $1 = 100 impressions
        val baseClicks = (baseImpressions * 0.02).toInt() // 2% CTR
        val baseConversions = (baseClicks * 0.05).toInt() // 5% CVR

        // Apply multipliers
        val channelMultiplier = campaign.channels.map { channelMultipliers[it] ?: 1.0 }.average()
        val typeMultiplier = typeMultipliers[campaign.type] ?: 1.0

        val finalImpressions = (baseImpressions * channelMultiplier * reachMultiplier).toInt()
        val finalClicks = (baseClicks * channelMultiplier * typeMultiplier).toInt()
        val finalConversions = (baseConversions * typeMultiplier).toInt()

        // Revenue simulation (simplified)
        val averageOrderValue = BigDecimal(150) // Assume $150 AOV
        val revenue = averageOrderValue * BigDecimal(finalConversions)

        val costPerAcquisition = if (finalConversions > 0) {
            dailyBudget / BigDecimal(finalConversions)
        } else BigDecimal.ZERO

        val roi = if (dailyBudget > BigDecimal.ZERO) {
            (revenue / dailyBudget).toDouble()
        } else 0.0

        val ctr = if (finalImpressions > 0) finalClicks.toDouble() / finalImpressions else 0.0
        val cvr = if (finalClicks > 0) finalConversions.toDouble() / finalClicks else 0.0

        return CampaignPerformance(
            impressions = finalImpressions,
            clicks = finalClicks,
            conversions = finalConversions,
            revenue = revenue,
            costPerAcquisition = costPerAcquisition,
            returnOnInvestment = roi,
            clickThroughRate = ctr,
            conversionRate = cvr,
            customerAcquisitionCost = costPerAcquisition
        )
    }

    private fun updateCampaignPerformance(campaignId: String, dailyPerformance: CampaignPerformance) {
        val currentPerformance = campaignResults[campaignId] ?: CampaignPerformance(
            impressions = 0,
            clicks = 0,
            conversions = 0,
            revenue = BigDecimal.ZERO,
            costPerAcquisition = BigDecimal.ZERO,
            returnOnInvestment = 0.0,
            clickThroughRate = 0.0,
            conversionRate = 0.0,
            customerAcquisitionCost = BigDecimal.ZERO
        )

        val updatedPerformance = CampaignPerformance(
            impressions = currentPerformance.impressions + dailyPerformance.impressions,
            clicks = currentPerformance.clicks + dailyPerformance.clicks,
            conversions = currentPerformance.conversions + dailyPerformance.conversions,
            revenue = currentPerformance.revenue + dailyPerformance.revenue,
            costPerAcquisition = if (currentPerformance.conversions + dailyPerformance.conversions > 0) {
                (currentPerformance.revenue + dailyPerformance.revenue) /
                BigDecimal(currentPerformance.conversions + dailyPerformance.conversions)
            } else BigDecimal.ZERO,
            returnOnInvestment = calculateOverallROI(currentPerformance, dailyPerformance),
            clickThroughRate = calculateOverallCTR(currentPerformance, dailyPerformance),
            conversionRate = calculateOverallCVR(currentPerformance, dailyPerformance),
            customerAcquisitionCost = currentPerformance.customerAcquisitionCost // Keep existing CAC
        )

        campaignResults[campaignId] = updatedPerformance
    }

    private fun calculateOverallROI(existing: CampaignPerformance, new: CampaignPerformance): Double {
        val totalRevenue = existing.revenue + new.revenue
        val totalCost = existing.customerAcquisitionCost * BigDecimal(existing.conversions) +
                       new.customerAcquisitionCost * BigDecimal(new.conversions)

        return if (totalCost > BigDecimal.ZERO) (totalRevenue / totalCost).toDouble() else 0.0
    }

    private fun calculateOverallCTR(existing: CampaignPerformance, new: CampaignPerformance): Double {
        val totalClicks = existing.clicks + new.clicks
        val totalImpressions = existing.impressions + new.impressions

        return if (totalImpressions > 0) totalClicks.toDouble() / totalImpressions else 0.0
    }

    private fun calculateOverallCVR(existing: CampaignPerformance, new: CampaignPerformance): Double {
        val totalConversions = existing.conversions + new.conversions
        val totalClicks = existing.clicks + new.clicks

        return if (totalClicks > 0) totalConversions.toDouble() / totalClicks else 0.0
    }
}