package com.businessempire.mbatycoon.core.domain.models.marketing

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

// Customer Models
data class Customer(
    val id: String,
    val name: String,
    val email: String,
    val demographics: Demographics,
    val behavior: CustomerBehavior,
    val lifetimeValue: BigDecimal,
    val acquisitionCost: BigDecimal,
    val churnProbability: Double,
    val loyaltyScore: Double,
    val segment: CustomerSegment,
    val journeyStage: JourneyStage,
    val firstPurchaseDate: LocalDateTime,
    val lastPurchaseDate: LocalDateTime,
    val totalPurchases: Int,
    val totalSpent: BigDecimal,
    val averageOrderValue: BigDecimal,
    val purchaseFrequency: Double, // purchases per month
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

data class Demographics(
    val age: Int,
    val gender: Gender,
    val income: BigDecimal,
    val location: String,
    val occupation: String,
    val education: EducationLevel
)

enum class Gender {
    MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY
}

enum class EducationLevel {
    HIGH_SCHOOL, ASSOCIATE, BACHELOR, MASTER, DOCTORATE, OTHER
}

data class CustomerBehavior(
    val preferredChannels: List<MarketingChannel>,
    val priceSensitivity: Double, // 0.0 = not sensitive, 1.0 = very sensitive
    val brandLoyalty: Double, // 0.0 = no loyalty, 1.0 = very loyal
    val engagementScore: Double, // 0.0 = no engagement, 1.0 = highly engaged
    val responseRate: Double, // percentage of campaigns responded to
    val seasonalPreferences: Map<Season, Double>, // preference scores by season
    val purchaseTriggers: List<PurchaseTrigger>
)

enum class Season {
    SPRING, SUMMER, FALL, WINTER
}

enum class PurchaseTrigger {
    PROMOTION, LOYALTY_REWARD, SOCIAL_PROOF, URGENCY, PERSONALIZATION, RECOMMENDATION
}

// Segmentation Models
data class CustomerSegment(
    val id: String,
    val name: String,
    val description: String,
    val criteria: SegmentCriteria,
    val size: Int,
    val averageLifetimeValue: BigDecimal,
    val churnRate: Double,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

data class SegmentCriteria(
    val demographicFilters: DemographicFilters,
    val behavioralFilters: BehavioralFilters,
    val valueFilters: ValueFilters
)

data class DemographicFilters(
    val ageRange: IntRange? = null,
    val genders: List<Gender>? = null,
    val incomeRange: BigDecimalRange? = null,
    val locations: List<String>? = null,
    val educationLevels: List<EducationLevel>? = null
)

data class BehavioralFilters(
    val loyaltyScoreRange: DoubleRange? = null,
    val engagementScoreRange: DoubleRange? = null,
    val purchaseFrequencyRange: DoubleRange? = null,
    val preferredChannels: List<MarketingChannel>? = null
)

data class ValueFilters(
    val lifetimeValueRange: BigDecimalRange? = null,
    val totalSpentRange: BigDecimalRange? = null,
    val churnProbabilityRange: DoubleRange? = null
)

data class BigDecimalRange(
    val min: BigDecimal,
    val max: BigDecimal
)

// Campaign Models
data class MarketingCampaign(
    val id: String,
    val name: String,
    val description: String,
    val type: CampaignType,
    val status: CampaignStatus,
    val channels: List<MarketingChannel>,
    val targetSegments: List<CustomerSegment>,
    val budget: BigDecimal,
    val spent: BigDecimal,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime,
    val goals: CampaignGoals,
    val performance: CampaignPerformance,
    val abTest: ABTest? = null,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class CampaignType {
    ACQUISITION, RETENTION, BRAND_AWARENESS, PRODUCT_LAUNCH, SEASONAL, REACTIVATION
}

enum class CampaignStatus {
    DRAFT, ACTIVE, PAUSED, COMPLETED, CANCELLED
}

enum class MarketingChannel {
    SOCIAL_ORGANIC, SOCIAL_PAID, EMAIL, CONTENT, SEO, SEM, TRADITIONAL_ADS,
    INFLUENCER, REFERRAL, EVENT, DIRECT_MAIL, PARTNERSHIPS
}

data class CampaignGoals(
    val targetImpressions: Int,
    val targetClicks: Int,
    val targetConversions: Int,
    val targetRevenue: BigDecimal,
    val targetROI: Double
)

data class CampaignPerformance(
    val impressions: Int,
    val clicks: Int,
    val conversions: Int,
    val revenue: BigDecimal,
    val costPerAcquisition: BigDecimal,
    val returnOnInvestment: Double,
    val clickThroughRate: Double,
    val conversionRate: Double,
    val customerAcquisitionCost: BigDecimal,
    val lastUpdated: LocalDateTime = LocalDateTime.now()
)

// A/B Testing Models
data class ABTest(
    val id: String,
    val campaignId: String,
    val testName: String,
    val variable: TestVariable,
    val controlGroup: TestVariant,
    val testGroup: TestVariant,
    val sampleSize: Int,
    val confidenceLevel: Double,
    val status: ABTestStatus,
    val results: ABTestResults? = null,
    val startDate: LocalDateTime,
    val endDate: LocalDateTime? = null
)

enum class TestVariable {
    SUBJECT_LINE, CREATIVE, OFFER, TIMING, CHANNEL, TARGETING
}

data class TestVariant(
    val name: String,
    val description: String,
    val impressions: Int = 0,
    val clicks: Int = 0,
    val conversions: Int = 0,
    val revenue: BigDecimal = BigDecimal.ZERO
)

enum class ABTestStatus {
    RUNNING, COMPLETED, CANCELLED
}

data class ABTestResults(
    val winner: TestVariant,
    val confidence: Double,
    val statisticalSignificance: Boolean,
    val improvement: Double, // percentage improvement
    val recommendations: String
)

// Analytics Models
data class MarketingAnalytics(
    val period: com.businessempire.mbatycoon.core.domain.models.financial.Period,
    val customerMetrics: CustomerMetrics,
    val campaignMetrics: CampaignMetrics,
    val channelMetrics: Map<MarketingChannel, ChannelMetrics>,
    val roiAnalysis: ROIAnalysis,
    val attributionModels: AttributionAnalysis,
    val generatedAt: LocalDateTime = LocalDateTime.now()
)

data class CustomerMetrics(
    val totalCustomers: Int,
    val newCustomers: Int,
    val churnedCustomers: Int,
    val retentionRate: Double,
    val churnRate: Double,
    val averageLifetimeValue: BigDecimal,
    val customerAcquisitionCost: BigDecimal,
    val clvToCacRatio: Double,
    val npsScore: Double
)

data class CampaignMetrics(
    val totalCampaigns: Int,
    val activeCampaigns: Int,
    val totalBudget: BigDecimal,
    val totalSpent: BigDecimal,
    val averageROI: Double,
    val bestPerformingCampaign: String,
    val worstPerformingCampaign: String
)

data class ChannelMetrics(
    val impressions: Int,
    val clicks: Int,
    val conversions: Int,
    val revenue: BigDecimal,
    val cost: BigDecimal,
    val roi: Double,
    val cac: BigDecimal,
    val ctr: Double,
    val cvr: Double
)

data class ROIAnalysis(
    val overallROI: Double,
    val channelROI: Map<MarketingChannel, Double>,
    val campaignROI: Map<String, Double>,
    val paybackPeriod: Double, // in months
    val roiBySegment: Map<String, Double>
)

data class AttributionAnalysis(
    val firstTouch: Map<MarketingChannel, Double>,
    val lastTouch: Map<MarketingChannel, Double>,
    val multiTouch: Map<MarketingChannel, Double>,
    val algorithmic: Map<MarketingChannel, Double>
)

// Journey Mapping
enum class JourneyStage {
    AWARENESS, CONSIDERATION, PURCHASE, RETENTION, ADVOCACY
}

data class CustomerJourney(
    val customerId: String,
    val stages: List<JourneyStage>,
    val touchpoints: List<JourneyTouchpoint>,
    val conversionProbability: Double,
    val timeToConversion: Int, // days
    val journeyValue: BigDecimal
)

data class JourneyTouchpoint(
    val channel: MarketingChannel,
    val timestamp: LocalDateTime,
    val action: TouchpointAction,
    val value: BigDecimal = BigDecimal.ZERO
)

enum class TouchpointAction {
    IMPRESSION, CLICK, CONVERSION, PURCHASE, ENGAGEMENT, SHARE
}

// Brand and Competitive Models
data class BrandMetrics(
    val brandValue: BigDecimal,
    val brandAwareness: Double, // percentage
    val brandLoyalty: Double, // score out of 5
    val brandEquity: BigDecimal,
    val marketShare: Double,
    val competitivePosition: CompetitivePosition,
    val lastUpdated: LocalDateTime = LocalDateTime.now()
)

enum class CompetitivePosition {
    MARKET_LEADER, STRONG, COMPETITIVE, WEAK, NICHE
}

data class CompetitiveAnalysis(
    val competitors: List<Competitor>,
    val marketShare: Map<String, Double>,
    val pricingComparison: PricingComparison,
    val featureComparison: FeatureComparison,
    val swotAnalysis: SWOTAnalysis
)

data class Competitor(
    val id: String,
    val name: String,
    val marketShare: Double,
    val brandValue: BigDecimal,
    val pricingStrategy: PricingStrategy,
    val targetSegments: List<String>
)

enum class PricingStrategy {
    PREMIUM, VALUE, DISCOUNT, PENETRATION, SKIMMING
}

data class PricingComparison(
    val competitorPrices: Map<String, BigDecimal>,
    val priceElasticity: Double,
    val optimalPrice: BigDecimal,
    val priceSensitivity: Double
)

data class FeatureComparison(
    val features: Map<String, List<String>>,
    val uniqueSellingPoints: List<String>,
    val competitiveAdvantages: List<String>
)

data class SWOTAnalysis(
    val strengths: List<String>,
    val weaknesses: List<String>,
    val opportunities: List<String>,
    val threats: List<String>
)