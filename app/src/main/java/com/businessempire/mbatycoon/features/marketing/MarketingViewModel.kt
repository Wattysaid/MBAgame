package com.businessempire.mbatycoon.features.marketing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.businessempire.mbatycoon.core.domain.models.marketing.*
import com.businessempire.mbatycoon.game.engine.marketing.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class MarketingViewModel @Inject constructor(
    private val campaignManagementSystem: CampaignManagementSystem,
    private val customerSegmentationEngine: CustomerSegmentationEngine,
    private val marketingAnalyticsEngine: MarketingAnalyticsEngine,
    private val roiTrackingSystem: ROITrackingSystem,
    private val abTestingSimulator: ABTestingSimulator,
    private val brandValueCalculator: BrandValueCalculator
) : ViewModel() {

    private val _uiState = MutableStateFlow(MarketingUiState())
    val uiState: StateFlow<MarketingUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                // Load sample data - in real app, this would come from repository
                val sampleCustomers = generateSampleCustomers()
                val segments = customerSegmentationEngine.segmentCustomers(sampleCustomers)
                val campaigns = generateSampleCampaigns()
                val analytics = generateSampleAnalytics()

                _uiState.value = _uiState.value.copy(
                    customers = sampleCustomers,
                    segments = segments,
                    campaigns = campaigns,
                    analytics = analytics,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to load marketing data: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    fun createCampaign(
        name: String,
        type: CampaignType,
        channels: List<MarketingChannel>,
        budget: BigDecimal,
        durationDays: Int
    ) {
        viewModelScope.launch {
            try {
                val targetSegments = _uiState.value.segments.take(2) // Use top 2 segments
                val goals = CampaignGoals(
                    targetImpressions = (budget.toDouble() * 50).toInt(),
                    targetClicks = (budget.toDouble() * 5).toInt(),
                    targetConversions = (budget.toDouble() * 0.5).toInt(),
                    targetRevenue = budget * BigDecimal(3),
                    targetROI = 3.0
                )

                val campaign = campaignManagementSystem.createCampaign(
                    name = name,
                    description = "Auto-generated campaign",
                    type = type,
                    channels = channels,
                    targetSegments = targetSegments,
                    budget = budget,
                    durationDays = durationDays,
                    goals = goals
                )

                val updatedCampaigns = _uiState.value.campaigns + campaign
                _uiState.value = _uiState.value.copy(campaigns = updatedCampaigns)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to create campaign: ${e.message}")
            }
        }
    }

    fun launchCampaign(campaignId: String) {
        viewModelScope.launch {
            try {
                campaignManagementSystem.launchCampaign(campaignId)

                // Update campaign status in UI state
                val updatedCampaigns = _uiState.value.campaigns.map { campaign ->
                    if (campaign.id == campaignId) {
                        campaign.copy(status = CampaignStatus.ACTIVE)
                    } else campaign
                }
                _uiState.value = _uiState.value.copy(campaigns = updatedCampaigns)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to launch campaign: ${e.message}")
            }
        }
    }

    fun runABTest(campaignId: String, variable: TestVariable) {
        viewModelScope.launch {
            try {
                val campaign = _uiState.value.campaigns.find { it.id == campaignId }
                if (campaign != null) {
                    val baseVariant = TestVariant(
                        name = "Control",
                        description = "Current campaign setup"
                    )

                    val abTest = abTestingSimulator.runAutomatedABTest(campaign, variable, baseVariant)

                    val updatedCampaigns = _uiState.value.campaigns.map { camp ->
                        if (camp.id == campaignId) {
                            camp.copy(abTest = abTest)
                        } else camp
                    }
                    _uiState.value = _uiState.value.copy(campaigns = updatedCampaigns)
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to run A/B test: ${e.message}")
            }
        }
    }

    fun calculateBrandValue() {
        viewModelScope.launch {
            try {
                val revenue = BigDecimal(100000) // Sample revenue
                val brandAwareness = 0.65
                val brandLoyalty = 0.75
                val marketShare = 0.08
                val competitivePosition = CompetitivePosition.STRONG
                val marketingSpend = BigDecimal(25000)
                val customerLifetimeValue = BigDecimal(1200)

                val brandMetrics = brandValueCalculator.calculateBrandValue(
                    revenue = revenue,
                    brandAwareness = brandAwareness,
                    brandLoyalty = brandLoyalty,
                    marketShare = marketShare,
                    competitivePosition = competitivePosition,
                    marketingSpend = marketingSpend,
                    customerLifetimeValue = customerLifetimeValue
                )

                _uiState.value = _uiState.value.copy(brandMetrics = brandMetrics)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to calculate brand value: ${e.message}")
            }
        }
    }

    fun getCampaignROI(campaignId: String): Double {
        return campaignManagementSystem.getCampaignROI(campaignId)
    }

    fun getChannelPerformance(channel: MarketingChannel): ChannelMetrics {
        return campaignManagementSystem.getChannelPerformance(channel)
    }

    fun getABTestSuggestions(campaignId: String): List<ABTestSuggestion> {
        val campaign = _uiState.value.campaigns.find { it.id == campaignId }
        return if (campaign != null) {
            abTestingSimulator.getTestSuggestions(campaign)
        } else emptyList()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun generateSampleCustomers(): List<Customer> {
        return listOf(
            Customer(
                id = "cust_1",
                name = "John Smith",
                email = "john@example.com",
                demographics = Demographics(35, Gender.MALE, BigDecimal(75000), "New York", "Engineer", EducationLevel.BACHELOR),
                behavior = CustomerBehavior(
                    preferredChannels = listOf(MarketingChannel.EMAIL, MarketingChannel.SOCIAL_ORGANIC),
                    priceSensitivity = 0.3,
                    brandLoyalty = 0.8,
                    engagementScore = 0.7,
                    responseRate = 0.15
                ),
                lifetimeValue = BigDecimal(2500),
                acquisitionCost = BigDecimal(150),
                churnProbability = 0.1,
                loyaltyScore = 0.8,
                segment = CustomerSegment("temp", "temp", "temp", SegmentCriteria(
                    DemographicFilters(), BehavioralFilters(), ValueFilters()
                ), 1, BigDecimal(2500), 0.1),
                journeyStage = JourneyStage.RETENTION,
                firstPurchaseDate = LocalDateTime(2023, 1, 15, 10, 0),
                lastPurchaseDate = LocalDateTime(2024, 9, 1, 14, 30),
                totalPurchases = 12,
                totalSpent = BigDecimal(2400),
                averageOrderValue = BigDecimal(200),
                purchaseFrequency = 1.2
            ),
            Customer(
                id = "cust_2",
                name = "Sarah Johnson",
                email = "sarah@example.com",
                demographics = Demographics(28, Gender.FEMALE, BigDecimal(65000), "Los Angeles", "Marketing", EducationLevel.BACHELOR),
                behavior = CustomerBehavior(
                    preferredChannels = listOf(MarketingChannel.SOCIAL_PAID, MarketingChannel.INFLUENCER),
                    priceSensitivity = 0.6,
                    brandLoyalty = 0.6,
                    engagementScore = 0.8,
                    responseRate = 0.25
                ),
                lifetimeValue = BigDecimal(1800),
                acquisitionCost = BigDecimal(200),
                churnProbability = 0.2,
                loyaltyScore = 0.6,
                segment = CustomerSegment("temp2", "temp2", "temp2", SegmentCriteria(
                    DemographicFilters(), BehavioralFilters(), ValueFilters()
                ), 1, BigDecimal(1800), 0.2),
                journeyStage = JourneyStage.PURCHASE,
                firstPurchaseDate = LocalDateTime(2023, 6, 10, 9, 15),
                lastPurchaseDate = LocalDateTime(2024, 8, 20, 16, 45),
                totalPurchases = 8,
                totalSpent = BigDecimal(1600),
                averageOrderValue = BigDecimal(200),
                purchaseFrequency = 1.5
            )
        )
    }

    private fun generateSampleCampaigns(): List<MarketingCampaign> {
        val sampleSegment = CustomerSegment(
            id = "sample_segment",
            name = "High Value Customers",
            description = "Customers with high lifetime value",
            criteria = SegmentCriteria(
                DemographicFilters(),
                BehavioralFilters(),
                ValueFilters()
            ),
            size = 1000,
            averageLifetimeValue = BigDecimal(2000),
            churnRate = 0.15
        )

        return listOf(
            MarketingCampaign(
                id = "camp_1",
                name = "Q4 Email Campaign",
                description = "End of year promotional campaign",
                type = CampaignType.SEASONAL,
                status = CampaignStatus.ACTIVE,
                channels = listOf(MarketingChannel.EMAIL, MarketingChannel.SOCIAL_PAID),
                targetSegments = listOf(sampleSegment),
                budget = BigDecimal(10000),
                spent = BigDecimal(7500),
                startDate = LocalDateTime(2024, 10, 1, 0, 0),
                endDate = LocalDateTime(2024, 12, 31, 23, 59),
                goals = CampaignGoals(50000, 2500, 250, BigDecimal(50000), 3.0),
                performance = CampaignPerformance(
                    impressions = 45000,
                    clicks = 2250,
                    conversions = 180,
                    revenue = BigDecimal(36000),
                    costPerAcquisition = BigDecimal(41.67),
                    returnOnInvestment = 3.6,
                    clickThroughRate = 0.05,
                    conversionRate = 0.08,
                    customerAcquisitionCost = BigDecimal(41.67)
                )
            )
        )
    }

    private fun generateSampleAnalytics(): MarketingAnalytics {
        val period = com.businessempire.mbatycoon.core.domain.models.financial.Period(
            com.businessempire.mbatycoon.core.domain.models.financial.PeriodType.MONTHLY,
            2024, 10
        )

        return MarketingAnalytics(
            period = period,
            customerMetrics = CustomerMetrics(
                totalCustomers = 5000,
                newCustomers = 450,
                churnedCustomers = 125,
                retentionRate = 0.975,
                churnRate = 0.025,
                averageLifetimeValue = BigDecimal(1800),
                customerAcquisitionCost = BigDecimal(120),
                clvToCacRatio = 15.0,
                npsScore = 45.0
            ),
            campaignMetrics = CampaignMetrics(
                totalCampaigns = 12,
                activeCampaigns = 3,
                totalBudget = BigDecimal(150000),
                totalSpent = BigDecimal(120000),
                averageROI = 2.8,
                bestPerformingCampaign = "Holiday Sale",
                worstPerformingCampaign = "Awareness Campaign"
            ),
            channelMetrics = mapOf(
                MarketingChannel.EMAIL to ChannelMetrics(100000, 5000, 400, BigDecimal(80000), 30000.0, 2.67, 75.0, 0.05, 0.08),
                MarketingChannel.SOCIAL_PAID to ChannelMetrics(200000, 8000, 320, BigDecimal(64000), 45000.0, 1.42, 140.63, 0.04, 0.04)
            ),
            roiAnalysis = ROIAnalysis(
                overallROI = 2.4,
                channelROI = mapOf(
                    MarketingChannel.EMAIL to 2.67,
                    MarketingChannel.SOCIAL_PAID to 1.42,
                    MarketingChannel.SEO to 4.2
                ),
                campaignROI = mapOf("camp_1" to 3.6, "camp_2" to 2.1),
                roiBySegment = mapOf("high_value" to 3.2, "medium_value" to 2.1),
                paybackPeriod = 4.2
            ),
            attributionModels = AttributionAnalysis(
                firstTouch = mapOf(MarketingChannel.EMAIL to 0.4, MarketingChannel.SOCIAL_PAID to 0.6),
                lastTouch = mapOf(MarketingChannel.EMAIL to 0.7, MarketingChannel.SOCIAL_PAID to 0.3),
                multiTouch = mapOf(MarketingChannel.EMAIL to 0.5, MarketingChannel.SOCIAL_PAID to 0.5),
                algorithmic = mapOf(MarketingChannel.EMAIL to 0.55, MarketingChannel.SOCIAL_PAID to 0.45)
            )
        )
    }
}

data class MarketingUiState(
    val customers: List<Customer> = emptyList(),
    val segments: List<CustomerSegment> = emptyList(),
    val campaigns: List<MarketingCampaign> = emptyList(),
    val analytics: MarketingAnalytics? = null,
    val brandMetrics: BrandMetrics? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)