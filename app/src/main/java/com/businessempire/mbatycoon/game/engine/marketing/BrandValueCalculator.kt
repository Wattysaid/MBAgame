package com.businessempire.mbatycoon.game.engine.marketing

import com.businessempire.mbatycoon.core.domain.models.marketing.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BrandValueCalculator @Inject constructor() {

    fun calculateBrandValue(
        revenue: BigDecimal,
        brandAwareness: Double,
        brandLoyalty: Double,
        marketShare: Double,
        competitivePosition: CompetitivePosition,
        marketingSpend: BigDecimal,
        customerLifetimeValue: BigDecimal
    ): BrandMetrics {
        // Interbrand-style brand valuation methodology
        val earnings = calculateBrandEarnings(revenue, brandLoyalty, marketShare)
        val brandStrengthMultiplier = calculateBrandStrengthMultiplier(
            brandAwareness, brandLoyalty, competitivePosition
        )
        val brandValue = earnings * BigDecimal(brandStrengthMultiplier)

        // Calculate brand equity components
        val brandEquity = calculateBrandEquity(
            brandValue, customerLifetimeValue, marketingSpend
        )

        return BrandMetrics(
            brandValue = brandValue,
            brandAwareness = brandAwareness,
            brandLoyalty = brandLoyalty,
            brandEquity = brandEquity,
            marketShare = marketShare,
            competitivePosition = competitivePosition,
            lastUpdated = LocalDateTime.now()
        )
    }

    fun calculateBrandStrengthIndex(
        awareness: Double,
        loyalty: Double,
        perceivedQuality: Double = 0.7, // Default assumption
        associations: Double = 0.6, // Default assumption
        marketPosition: CompetitivePosition
    ): Double {
        // Weighted brand strength calculation
        val awarenessWeight = 0.25
        val loyaltyWeight = 0.30
        val qualityWeight = 0.20
        val associationsWeight = 0.15
        val positionWeight = 0.10

        val positionScore = when (marketPosition) {
            CompetitivePosition.MARKET_LEADER -> 1.0
            CompetitivePosition.STRONG -> 0.8
            CompetitivePosition.COMPETITIVE -> 0.6
            CompetitivePosition.WEAK -> 0.4
            CompetitivePosition.NICHE -> 0.5
        }

        return (awareness * awarenessWeight) +
               (loyalty * loyaltyWeight) +
               (perceivedQuality * qualityWeight) +
               (associations * associationsWeight) +
               (positionScore * positionWeight)
    }

    fun forecastBrandValueGrowth(
        currentBrandValue: BigDecimal,
        marketingInvestment: BigDecimal,
        marketGrowthRate: Double,
        brandStrengthIndex: Double,
        years: Int
    ): BrandValueForecast {
        val growthData = mutableListOf<BigDecimal>()
        var projectedValue = currentBrandValue

        for (year in 1..years) {
            // Brand value growth influenced by marketing spend and market conditions
            val marketingMultiplier = calculateMarketingImpactMultiplier(marketingInvestment, currentBrandValue)
            val strengthMultiplier = 1 + (brandStrengthIndex - 0.5) * 0.1 // ±10% based on strength
            val marketMultiplier = 1 + marketGrowthRate

            val annualGrowth = marketingMultiplier * strengthMultiplier * marketMultiplier
            projectedValue *= BigDecimal(annualGrowth)

            growthData.add(projectedValue)
        }

        return BrandValueForecast(
            currentValue = currentBrandValue,
            projectedValue = projectedValue,
            growthRate = ((projectedValue - currentBrandValue) / currentBrandValue).toDouble(),
            forecastYears = years,
            annualGrowthData = growthData,
            confidence = calculateForecastConfidence(brandStrengthIndex, marketingInvestment)
        )
    }

    fun calculateBrandPremium(
        brandedPrice: BigDecimal,
        genericPrice: BigDecimal,
        brandValue: BigDecimal
    ): BrandPremiumAnalysis {
        val pricePremium = if (genericPrice > BigDecimal.ZERO) {
            ((brandedPrice - genericPrice) / genericPrice).toDouble()
        } else 0.0

        val valuePremium = if (brandValue > BigDecimal.ZERO) {
            (brandedPrice / brandValue).toDouble()
        } else 0.0

        return BrandPremiumAnalysis(
            pricePremium = pricePremium,
            valuePremium = valuePremium,
            premiumSustainability = calculatePremiumSustainability(pricePremium, brandValue),
            calculatedAt = LocalDateTime.now()
        )
    }

    fun performCompetitiveAnalysis(
        companyBrand: BrandMetrics,
        competitors: List<Competitor>
    ): CompetitiveAnalysis {
        val marketShareMap = competitors.associate { it.name to it.marketShare } +
                            ("Company" to companyBrand.marketShare)

        val pricingComparison = PricingComparison(
            competitorPrices = competitors.associate { it.name to BigDecimal(100) }, // Placeholder
            priceElasticity = -1.5, // Assume elastic market
            optimalPrice = BigDecimal(120), // Placeholder
            priceSensitivity = 0.7
        )

        val featureComparison = FeatureComparison(
            features = mapOf(
                "Company" to listOf("Quality", "Service", "Innovation"),
                "Competitor A" to listOf("Price", "Distribution"),
                "Competitor B" to listOf("Quality", "Brand")
            ),
            uniqueSellingPoints = listOf("Superior Customer Service", "Innovation"),
            competitiveAdvantages = listOf("Strong Brand Loyalty", "Market Position")
        )

        val swotAnalysis = SWOTAnalysis(
            strengths = listOf("Strong brand recognition", "Loyal customer base", "Quality products"),
            weaknesses = listOf("Higher price point", "Limited market reach"),
            opportunities = listOf("Market expansion", "New product lines", "Digital transformation"),
            threats = listOf("Increasing competition", "Economic downturn", "Changing consumer preferences")
        )

        return CompetitiveAnalysis(
            competitors = competitors,
            marketShare = marketShareMap,
            pricingComparison = pricingComparison,
            featureComparison = featureComparison,
            swotAnalysis = swotAnalysis
        )
    }

    private fun calculateBrandEarnings(
        revenue: BigDecimal,
        brandLoyalty: Double,
        marketShare: Double
    ): BigDecimal {
        // Estimate brand-specific earnings
        val brandContributionMultiplier = 0.3 + (brandLoyalty * 0.4) + (marketShare * 0.3)
        return revenue * BigDecimal(brandContributionMultiplier)
    }

    private fun calculateBrandStrengthMultiplier(
        awareness: Double,
        loyalty: Double,
        position: CompetitivePosition
    ): Double {
        val awarenessMultiplier = 0.5 + (awareness * 0.5)
        val loyaltyMultiplier = 0.7 + (loyalty * 0.6)
        val positionMultiplier = when (position) {
            CompetitivePosition.MARKET_LEADER -> 1.5
            CompetitivePosition.STRONG -> 1.2
            CompetitivePosition.COMPETITIVE -> 1.0
            CompetitivePosition.WEAK -> 0.8
            CompetitivePosition.NICHE -> 1.1
        }

        return awarenessMultiplier * loyaltyMultiplier * positionMultiplier
    }

    private fun calculateBrandEquity(
        brandValue: BigDecimal,
        customerLifetimeValue: BigDecimal,
        marketingSpend: BigDecimal
    ): BigDecimal {
        // Brand equity as a combination of brand value and customer relationships
        val customerEquity = customerLifetimeValue * BigDecimal(1000) // Assume 1000 customers
        val marketingEquity = marketingSpend * BigDecimal(0.1) // 10% of marketing spend contributes to equity

        return brandValue + customerEquity + marketingEquity
    }

    private fun calculateMarketingImpactMultiplier(
        marketingInvestment: BigDecimal,
        currentBrandValue: BigDecimal
    ): Double {
        val investmentRatio = if (currentBrandValue > BigDecimal.ZERO) {
            (marketingInvestment / currentBrandValue).toDouble()
        } else 1.0

        // S-curve response to marketing investment
        return 1 + (investmentRatio / (1 + investmentRatio)) * 0.2 // Max 20% growth from marketing
    }

    private fun calculateForecastConfidence(
        brandStrengthIndex: Double,
        marketingInvestment: BigDecimal
    ): Double {
        // Confidence based on brand strength and investment level
        val strengthConfidence = brandStrengthIndex * 0.6
        val investmentConfidence = if (marketingInvestment > BigDecimal(10000)) 0.3 else 0.1

        return (strengthConfidence + investmentConfidence + 0.1).coerceIn(0.0, 1.0)
    }

    private fun calculatePremiumSustainability(
        pricePremium: Double,
        brandValue: BigDecimal
    ): Double {
        // Sustainability based on price premium and brand strength
        val premiumScore = (pricePremium * 0.4).coerceIn(0.0, 0.4)
        val valueScore = if (brandValue > BigDecimal(100000)) 0.6 else 0.3

        return premiumScore + valueScore
    }
}

data class BrandValueForecast(
    val currentValue: BigDecimal,
    val projectedValue: BigDecimal,
    val growthRate: Double,
    val forecastYears: Int,
    val annualGrowthData: List<BigDecimal>,
    val confidence: Double
)

data class BrandPremiumAnalysis(
    val pricePremium: Double,
    val valuePremium: Double,
    val premiumSustainability: Double,
    val calculatedAt: LocalDateTime
)