package com.businessempire.mbatycoon.game.engine.marketing

import com.businessempire.mbatycoon.core.domain.models.marketing.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class CustomerSegmentationEngine @Inject constructor() {

    fun segmentCustomers(customers: List<Customer>): List<CustomerSegment> {
        val segments = mutableListOf<CustomerSegment>()

        // RFM Segmentation (Recency, Frequency, Monetary)
        segments.addAll(createRFMSegments(customers))

        // Demographic Segmentation
        segments.addAll(createDemographicSegments(customers))

        // Behavioral Segmentation
        segments.addAll(createBehavioralSegments(customers))

        // Value-based Segmentation
        segments.addAll(createValueSegments(customers))

        return segments.distinctBy { it.id }
    }

    fun assignCustomerToSegment(customer: Customer, segments: List<CustomerSegment>): CustomerSegment? {
        return segments.maxByOrNull { calculateSegmentFitScore(customer, it) }
    }

    fun createCustomSegment(
        name: String,
        description: String,
        criteria: SegmentCriteria,
        customers: List<Customer>
    ): CustomerSegment {
        val matchingCustomers = customers.filter { matchesCriteria(it, criteria) }
        val averageLifetimeValue = matchingCustomers.map { it.lifetimeValue }.average()
        val churnRate = matchingCustomers.map { it.churnProbability }.average()

        return CustomerSegment(
            id = "custom_${System.currentTimeMillis()}",
            name = name,
            description = description,
            criteria = criteria,
            size = matchingCustomers.size,
            averageLifetimeValue = BigDecimal(averageLifetimeValue),
            churnRate = churnRate
        )
    }

    fun predictSegmentGrowth(segment: CustomerSegment, months: Int): SegmentGrowthProjection {
        // Simplified growth prediction based on current metrics
        val baseGrowthRate = when {
            segment.churnRate < 0.1 -> 0.15 // Low churn = high growth
            segment.churnRate < 0.2 -> 0.08 // Medium churn = moderate growth
            else -> 0.02 // High churn = low growth
        }

        val projectedSize = (segment.size * Math.pow(1 + baseGrowthRate, months.toDouble())).toInt()
        val growthRate = (projectedSize - segment.size).toDouble() / segment.size

        return SegmentGrowthProjection(
            segmentId = segment.id,
            currentSize = segment.size,
            projectedSize = projectedSize,
            growthRate = growthRate,
            confidence = 0.75
        )
    }

    private fun createRFMSegments(customers: List<Customer>): List<CustomerSegment> {
        val segments = mutableListOf<CustomerSegment>()

        // Champions (High R, High F, High M)
        val champions = customers.filter {
            it.purchaseFrequency > 2.0 && it.totalSpent > BigDecimal(1000)
        }
        if (champions.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "champions",
                "Champions",
                "High-value, frequent customers",
                champions
            ))
        }

        // Loyal Customers (High F, Medium M)
        val loyal = customers.filter {
            it.purchaseFrequency > 1.5 && it.totalSpent > BigDecimal(500) &&
            it.purchaseFrequency <= 2.0
        }
        if (loyal.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "loyal",
                "Loyal Customers",
                "Regular customers with moderate spending",
                loyal
            ))
        }

        // Potential Loyalists (Medium R, Medium F, Medium M)
        val potential = customers.filter {
            it.purchaseFrequency in 0.5..1.5 && it.totalSpent in BigDecimal(200)..BigDecimal(800)
        }
        if (potential.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "potential",
                "Potential Loyalists",
                "Customers with potential to become loyal",
                potential
            ))
        }

        // At Risk (Low R, High F, High M)
        val atRisk = customers.filter {
            it.purchaseFrequency <= 0.5 && it.totalSpent > BigDecimal(500)
        }
        if (atRisk.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "at_risk",
                "At Risk",
                "High-value customers at risk of churning",
                atRisk
            ))
        }

        return segments
    }

    private fun createDemographicSegments(customers: List<Customer>): List<CustomerSegment> {
        val segments = mutableListOf<CustomerSegment>()

        // Age-based segments
        val young = customers.filter { it.demographics.age in 18..34 }
        if (young.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "young_adults",
                "Young Adults",
                "18-34 year old customers",
                young
            ))
        }

        val middleAged = customers.filter { it.demographics.age in 35..54 }
        if (middleAged.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "middle_aged",
                "Middle Aged",
                "35-54 year old customers",
                middleAged
            ))
        }

        val seniors = customers.filter { it.demographics.age >= 55 }
        if (seniors.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "seniors",
                "Seniors",
                "55+ year old customers",
                seniors
            ))
        }

        // Income-based segments
        val highIncome = customers.filter { it.demographics.income > BigDecimal(100000) }
        if (highIncome.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "high_income",
                "High Income",
                "High-income customers",
                highIncome
            ))
        }

        return segments
    }

    private fun createBehavioralSegments(customers: List<Customer>): List<CustomerSegment> {
        val segments = mutableListOf<CustomerSegment>()

        // High Engagement
        val highEngagement = customers.filter { it.behavior.engagementScore > 0.8 }
        if (highEngagement.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "high_engagement",
                "High Engagement",
                "Highly engaged customers",
                highEngagement
            ))
        }

        // Price Sensitive
        val priceSensitive = customers.filter { it.behavior.priceSensitivity > 0.7 }
        if (priceSensitive.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "price_sensitive",
                "Price Sensitive",
                "Price-sensitive customers",
                priceSensitive
            ))
        }

        // Brand Loyal
        val brandLoyal = customers.filter { it.behavior.brandLoyalty > 0.8 }
        if (brandLoyal.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "brand_loyal",
                "Brand Loyal",
                "Highly brand-loyal customers",
                brandLoyal
            ))
        }

        return segments
    }

    private fun createValueSegments(customers: List<Customer>): List<CustomerSegment> {
        val segments = mutableListOf<CustomerSegment>()

        // High Value
        val highValue = customers.filter { it.lifetimeValue > BigDecimal(2000) }
        if (highValue.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "high_value",
                "High Value",
                "High lifetime value customers",
                highValue
            ))
        }

        // Medium Value
        val mediumValue = customers.filter {
            it.lifetimeValue in BigDecimal(500)..BigDecimal(2000)
        }
        if (mediumValue.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "medium_value",
                "Medium Value",
                "Medium lifetime value customers",
                mediumValue
            ))
        }

        // Low Value
        val lowValue = customers.filter { it.lifetimeValue < BigDecimal(500) }
        if (lowValue.isNotEmpty()) {
            segments.add(createSegmentFromCustomers(
                "low_value",
                "Low Value",
                "Low lifetime value customers",
                lowValue
            ))
        }

        return segments
    }

    private fun createSegmentFromCustomers(
        id: String,
        name: String,
        description: String,
        customers: List<Customer>
    ): CustomerSegment {
        val averageLifetimeValue = customers.map { it.lifetimeValue.toDouble() }.average()
        val churnRate = customers.map { it.churnProbability }.average()

        return CustomerSegment(
            id = id,
            name = name,
            description = description,
            criteria = SegmentCriteria(
                demographicFilters = DemographicFilters(),
                behavioralFilters = BehavioralFilters(),
                valueFilters = ValueFilters()
            ),
            size = customers.size,
            averageLifetimeValue = BigDecimal(averageLifetimeValue),
            churnRate = churnRate
        )
    }

    private fun calculateSegmentFitScore(customer: Customer, segment: CustomerSegment): Double {
        var score = 0.0

        // Demographic fit
        if (matchesDemographicFilters(customer, segment.criteria.demographicFilters)) {
            score += 0.3
        }

        // Behavioral fit
        if (matchesBehavioralFilters(customer, segment.criteria.behavioralFilters)) {
            score += 0.3
        }

        // Value fit
        if (matchesValueFilters(customer, segment.criteria.valueFilters)) {
            score += 0.4
        }

        return score
    }

    private fun matchesCriteria(customer: Customer, criteria: SegmentCriteria): Boolean {
        return matchesDemographicFilters(customer, criteria.demographicFilters) &&
               matchesBehavioralFilters(customer, criteria.behavioralFilters) &&
               matchesValueFilters(customer, criteria.valueFilters)
    }

    private fun matchesDemographicFilters(customer: Customer, filters: DemographicFilters): Boolean {
        val demo = customer.demographics

        filters.ageRange?.let { if (demo.age !in it) return false }
        filters.genders?.let { if (demo.gender !in it) return false }
        filters.incomeRange?.let {
            if (demo.income < it.min || demo.income > it.max) return false
        }
        filters.locations?.let { if (demo.location !in it) return false }
        filters.educationLevels?.let { if (demo.education !in it) return false }

        return true
    }

    private fun matchesBehavioralFilters(customer: Customer, filters: BehavioralFilters): Boolean {
        val behavior = customer.behavior

        filters.loyaltyScoreRange?.let { if (behavior.brandLoyalty !in it) return false }
        filters.engagementScoreRange?.let { if (behavior.engagementScore !in it) return false }
        filters.purchaseFrequencyRange?.let { if (customer.purchaseFrequency !in it) return false }
        filters.preferredChannels?.let {
            if (behavior.preferredChannels.none { channel -> channel in it }) return false
        }

        return true
    }

    private fun matchesValueFilters(customer: Customer, filters: ValueFilters): Boolean {
        filters.lifetimeValueRange?.let {
            if (customer.lifetimeValue < it.min || customer.lifetimeValue > it.max) return false
        }
        filters.totalSpentRange?.let {
            if (customer.totalSpent < it.min || customer.totalSpent > it.max) return false
        }
        filters.churnProbabilityRange?.let {
            if (customer.churnProbability !in it) return false
        }

        return true
    }
}

data class SegmentGrowthProjection(
    val segmentId: String,
    val currentSize: Int,
    val projectedSize: Int,
    val growthRate: Double,
    val confidence: Double
)