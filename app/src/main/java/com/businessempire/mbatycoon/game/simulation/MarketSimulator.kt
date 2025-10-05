package com.businessempire.mbatycoon.game.simulation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class MarketSimulator @Inject constructor() {
    private val _marketConditions = MutableStateFlow(MarketConditions.normal())
    val marketConditions: StateFlow<MarketConditions> = _marketConditions

    private var economicCyclePosition = 0
    private val cycleLength = 48 // months

    fun simulate() {
        // Update economic cycle
        economicCyclePosition = (economicCyclePosition + 1) % cycleLength
        val cyclePhase = getCurrentPhase()
        val baseConditions = getBaseConditions(cyclePhase)

        // Add random variations
        val conditions = applyRandomVariations(baseConditions)

        // Apply news events impact
        val finalConditions = applyNewsImpact(conditions)

        _marketConditions.value = finalConditions
    }

    private fun getCurrentPhase(): EconomicPhase {
        val position = economicCyclePosition.toFloat() / cycleLength
        return when {
            position < 0.25f -> EconomicPhase.EXPANSION
            position < 0.5f -> EconomicPhase.PEAK
            position < 0.75f -> EconomicPhase.CONTRACTION
            else -> EconomicPhase.TROUGH
        }
    }

    private fun getBaseConditions(phase: EconomicPhase): MarketConditions {
        return when (phase) {
            EconomicPhase.EXPANSION -> MarketConditions(
                demandMultiplier = 1.2f,
                supplyMultiplier = 1.0f,
                priceInflation = 0.02f,
                creditAvailability = 0.9f,
                consumerConfidence = 0.8f,
                competitionIntensity = 0.7f
            )
            EconomicPhase.PEAK -> MarketConditions(
                demandMultiplier = 1.1f,
                supplyMultiplier = 1.2f,
                priceInflation = 0.04f,
                creditAvailability = 0.7f,
                consumerConfidence = 0.7f,
                competitionIntensity = 0.9f
            )
            EconomicPhase.CONTRACTION -> MarketConditions(
                demandMultiplier = 0.8f,
                supplyMultiplier = 1.1f,
                priceInflation = -0.01f,
                creditAvailability = 0.5f,
                consumerConfidence = 0.4f,
                competitionIntensity = 1.0f
            )
            EconomicPhase.TROUGH -> MarketConditions(
                demandMultiplier = 0.9f,
                supplyMultiplier = 0.9f,
                priceInflation = 0.0f,
                creditAvailability = 0.6f,
                consumerConfidence = 0.5f,
                competitionIntensity = 0.8f
            )
        }
    }

    private fun applyRandomVariations(conditions: MarketConditions): MarketConditions {
        return conditions.copy(
            demandMultiplier = conditions.demandMultiplier *
                (1 + Random.nextFloat() * 0.1f - 0.05f),
            consumerConfidence = (conditions.consumerConfidence *
                (1 + Random.nextFloat() * 0.2f - 0.1f)).coerceIn(0f, 1f)
        )
    }

    private fun applyNewsImpact(conditions: MarketConditions): MarketConditions {
        // Placeholder
        return conditions
    }

    suspend fun recalculateMarketShares() {
        // Recalculate market share based on performance
    }
}

data class MarketConditions(
    val demandMultiplier: Float,
    val supplyMultiplier: Float,
    val priceInflation: Float,
    val creditAvailability: Float,
    val consumerConfidence: Float,
    val competitionIntensity: Float
) {
    companion object {
        fun normal() = MarketConditions(
            demandMultiplier = 1.0f,
            supplyMultiplier = 1.0f,
            priceInflation = 0.02f,
            creditAvailability = 0.7f,
            consumerConfidence = 0.6f,
            competitionIntensity = 0.8f
        )
    }
}

enum class EconomicPhase {
    EXPANSION, PEAK, CONTRACTION, TROUGH
}