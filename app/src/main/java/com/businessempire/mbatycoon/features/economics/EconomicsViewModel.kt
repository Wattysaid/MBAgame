package com.businessempire.mbatycoon.features.economics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.businessempire.mbatycoon.core.data.repository.ApiDataRepository
import com.businessempire.mbatycoon.game.simulation.EconomySimulator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class EconomicsViewModel @Inject constructor(
    private val economySimulator: EconomySimulator,
    private val apiDataRepository: ApiDataRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EconomicsUiState())
    val uiState: StateFlow<EconomicsUiState> = _uiState.asStateFlow()

    init {
        loadEconomicData()
    }

    private fun loadEconomicData() {
        viewModelScope.launch {
            // Load current economic indicators
            economySimulator.economicIndicators.collect { indicators ->
                _uiState.value = _uiState.value.copy(
                    currentIndicators = EconomicIndicators(
                        gdpGrowth = indicators.gdpGrowth,
                        inflationRate = indicators.inflationRate,
                        unemploymentRate = indicators.unemploymentRate,
                        interestRate = indicators.interestRate
                    ),
                    currencyStrength = generateCurrencyStrength(),
                    forecasts = generateForecasts(),
                    businessImpact = calculateBusinessImpact(indicators)
                )
            }
        }

        // Load real economic data if available
        loadRealEconomicData()
    }

    private fun loadRealEconomicData() {
        viewModelScope.launch {
            try {
                // Try to load real economic data from APIs
                val realData = apiDataRepository.getEconomicIndicators()
                if (realData.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        realEconomicData = realData,
                        dataSource = DataSource.REAL_TIME
                    )
                }
            } catch (e: Exception) {
                // Fall back to simulated data
                _uiState.value = _uiState.value.copy(
                    dataSource = DataSource.SIMULATED
                )
            }
        }
    }

    private fun generateCurrencyStrength(): Map<String, Double> {
        return mapOf(
            "USD" to (85.0 + Random.nextDouble(-5.0, 5.0)),
            "EUR" to (80.0 + Random.nextDouble(-5.0, 5.0)),
            "GBP" to (75.0 + Random.nextDouble(-5.0, 5.0)),
            "JPY" to (70.0 + Random.nextDouble(-5.0, 5.0)),
            "CAD" to (78.0 + Random.nextDouble(-5.0, 5.0)),
            "AUD" to (72.0 + Random.nextDouble(-5.0, 5.0))
        )
    }

    private fun generateForecasts(): List<EconomicForecast> {
        return listOf(
            EconomicForecast(
                period = "Q1 2024",
                gdpGrowth = 2.3,
                inflation = 2.1,
                unemployment = 4.2,
                interestRate = 3.25,
                confidence = 0.75
            ),
            EconomicForecast(
                period = "Q2 2024",
                gdpGrowth = 2.1,
                inflation = 2.3,
                unemployment = 4.1,
                interestRate = 3.25,
                confidence = 0.68
            ),
            EconomicForecast(
                period = "Q3 2024",
                gdpGrowth = 1.9,
                inflation = 2.0,
                unemployment = 4.0,
                interestRate = 3.0,
                confidence = 0.62
            )
        )
    }

    private fun calculateBusinessImpact(indicators: com.businessempire.mbatycoon.game.simulation.EconomicIndicators): BusinessImpact {
        // Calculate how economic conditions affect business performance
        val revenueImpact = indicators.gdpGrowth * 2.0 // GDP growth roughly doubles revenue impact
        val costImpact = indicators.inflationRate * 1.5 // Inflation affects costs
        val demandImpact = (indicators.gdpGrowth - indicators.unemploymentRate) * 1.2
        val netImpact = revenueImpact - costImpact + demandImpact

        return BusinessImpact(
            revenueImpact = revenueImpact,
            costImpact = costImpact,
            demandImpact = demandImpact,
            netImpact = netImpact,
            industryImpacts = generateIndustryImpacts(indicators)
        )
    }

    private fun generateIndustryImpacts(indicators: com.businessempire.mbatycoon.game.simulation.EconomicIndicators): Map<String, Double> {
        return mapOf(
            "Technology" to indicators.gdpGrowth * 1.8,
            "Manufacturing" to indicators.gdpGrowth * 1.2,
            "Retail" to indicators.gdpGrowth * 0.8,
            "Healthcare" to indicators.gdpGrowth * 0.6,
            "Energy" to indicators.gdpGrowth * 0.4 - indicators.inflationRate * 0.2,
            "Finance" to indicators.interestRate * 0.5
        )
    }

    fun runScenarioAnalysis(scenario: EconomicScenario) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAnalyzing = true)

            // Simulate different economic scenarios
            val scenarioResults = when (scenario) {
                EconomicScenario.RECESSION -> simulateRecession()
                EconomicScenario.BOOM -> simulateBoom()
                EconomicScenario.INFLATION_SPIKE -> simulateInflationSpike()
                EconomicScenario.INTEREST_RATE_HIKE -> simulateRateHike()
            }

            _uiState.value = _uiState.value.copy(
                scenarioAnalysis = scenarioResults,
                isAnalyzing = false
            )
        }
    }

    private fun simulateRecession(): ScenarioAnalysis {
        return ScenarioAnalysis(
            scenario = EconomicScenario.RECESSION,
            probability = 0.15,
            impactOnRevenue = -15.0,
            impactOnCosts = -5.0,
            impactOnProfitability = -20.0,
            recommendedActions = listOf(
                "Reduce operational costs",
                "Conserve cash reserves",
                "Focus on core products",
                "Delay expansion plans"
            )
        )
    }

    private fun simulateBoom(): ScenarioAnalysis {
        return ScenarioAnalysis(
            scenario = EconomicScenario.BOOM,
            probability = 0.25,
            impactOnRevenue = 25.0,
            impactOnCosts = 8.0,
            impactOnProfitability = 30.0,
            recommendedActions = listOf(
                "Increase production capacity",
                "Expand marketing budget",
                "Hire additional staff",
                "Invest in growth opportunities"
            )
        )
    }

    private fun simulateInflationSpike(): ScenarioAnalysis {
        return ScenarioAnalysis(
            scenario = EconomicScenario.INFLATION_SPIKE,
            probability = 0.20,
            impactOnRevenue = 5.0,
            impactOnCosts = 15.0,
            impactOnProfitability = -8.0,
            recommendedActions = listOf(
                "Adjust pricing strategies",
                "Negotiate supplier contracts",
                "Implement cost controls",
                "Monitor currency fluctuations"
            )
        )
    }

    private fun simulateRateHike(): ScenarioAnalysis {
        return ScenarioAnalysis(
            scenario = EconomicScenario.INTEREST_RATE_HIKE,
            probability = 0.18,
            impactOnRevenue = -2.0,
            impactOnCosts = 12.0,
            impactOnProfitability = -10.0,
            recommendedActions = listOf(
                "Refinance existing debt",
                "Reduce borrowing",
                "Improve cash flow management",
                "Focus on profitable projects"
            )
        )
    }

    fun refreshEconomicData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)
            loadRealEconomicData()
            _uiState.value = _uiState.value.copy(isRefreshing = false)
        }
    }
}

data class EconomicsUiState(
    val currentIndicators: EconomicIndicators? = null,
    val currencyStrength: Map<String, Double> = emptyMap(),
    val forecasts: List<EconomicForecast> = emptyList(),
    val businessImpact: BusinessImpact? = null,
    val realEconomicData: List<EconomicDataPoint> = emptyList(),
    val scenarioAnalysis: ScenarioAnalysis? = null,
    val dataSource: DataSource = DataSource.SIMULATED,
    val isAnalyzing: Boolean = false,
    val isRefreshing: Boolean = false
)

data class EconomicIndicators(
    val gdpGrowth: Float,
    val inflationRate: Float,
    val unemploymentRate: Float,
    val interestRate: Float
)

data class EconomicForecast(
    val period: String,
    val gdpGrowth: Double,
    val inflation: Double,
    val unemployment: Double,
    val interestRate: Double,
    val confidence: Double
)

data class BusinessImpact(
    val revenueImpact: Double,
    val costImpact: Double,
    val demandImpact: Double,
    val netImpact: Double,
    val industryImpacts: Map<String, Double>
)

data class ScenarioAnalysis(
    val scenario: EconomicScenario,
    val probability: Double,
    val impactOnRevenue: Double,
    val impactOnCosts: Double,
    val impactOnProfitability: Double,
    val recommendedActions: List<String>
)

data class EconomicDataPoint(
    val indicator: String,
    val value: Double,
    val date: String,
    val source: String
)

enum class EconomicScenario {
    RECESSION, BOOM, INFLATION_SPIKE, INTEREST_RATE_HIKE
}

enum class DataSource {
    REAL_TIME, SIMULATED
}