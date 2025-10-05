package com.businessempire.mbatycoon.game.simulation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class EconomySimulator @Inject constructor() {

    private val _economicIndicators = MutableStateFlow(EconomicIndicators())
    val economicIndicators: StateFlow<EconomicIndicators> = _economicIndicators

    fun simulate() {
        val current = _economicIndicators.value

        // Simulate economic changes
        val gdpGrowth = (Random.nextFloat() - 0.5f) * 0.02f // ±1% random change
        val inflation = 0.02f + (Random.nextFloat() - 0.5f) * 0.01f // Base 2% ±0.5%
        val unemployment = maxOf(0.03f, current.unemploymentRate + (Random.nextFloat() - 0.5f) * 0.005f)
        val interestRate = maxOf(0.01f, current.interestRate + (Random.nextFloat() - 0.5f) * 0.0025f)

        _economicIndicators.value = current.copy(
            gdpGrowth = gdpGrowth,
            inflationRate = inflation,
            unemploymentRate = unemployment,
            interestRate = interestRate
        )
    }
}

data class EconomicIndicators(
    val gdpGrowth: Float = 0.025f, // 2.5%
    val inflationRate: Float = 0.02f, // 2%
    val unemploymentRate: Float = 0.045f, // 4.5%
    val interestRate: Float = 0.035f // 3.5%
)