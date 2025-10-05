# Game Engine Implementation - Business Empire: MBA Tycoon

## Core Game Engine

### Step 1: Time Manager
```kotlin
// game/engine/TimeManager.kt
package com.businessempire.mbatycoon.game.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimeManager @Inject constructor() {
    private val _currentDate = MutableStateFlow(
        LocalDateTime(2024, 1, 1, 0, 0, 0)
    )
    val currentDate: StateFlow<LocalDateTime> = _currentDate.asStateFlow()

    private val _gameSpeed = MutableStateFlow(GameSpeed.NORMAL)
    val gameSpeed: StateFlow<GameSpeed> = _gameSpeed.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    fun advance(hours: Int = 24) {
        if (!_isPaused.value) {
            _currentDate.value = _currentDate.value.toInstant(TimeZone.UTC)
                .plus(hours, DateTimeUnit.HOUR, TimeZone.UTC)
                .toLocalDateTime(TimeZone.UTC)
        }
    }

    fun setGameSpeed(speed: GameSpeed) {
        _gameSpeed.value = speed
    }

    fun pause() {
        _isPaused.value = true
    }

    fun resume() {
        _isPaused.value = false
    }

    fun getCurrentSeason(): Season {
        return when (_currentDate.value.monthNumber) {
            in 3..5 -> Season.SPRING
            in 6..8 -> Season.SUMMER
            in 9..11 -> Season.FALL
            else -> Season.WINTER
        }
    }

    fun isEndOfMonth(): Boolean {
        val tomorrow = _currentDate.value.toInstant(TimeZone.UTC)
            .plus(1, DateTimeUnit.DAY, TimeZone.UTC)
            .toLocalDateTime(TimeZone.UTC)
        return tomorrow.dayOfMonth == 1
    }

    fun isEndOfQuarter(): Boolean {
        return _currentDate.value.dayOfMonth == 1 && 
               _currentDate.value.monthNumber % 3 == 1
        }
}

enum class GameSpeed(val tickDelayMs: Long) {
    PAUSED(Long.MAX_VALUE),
    NORMAL(1000),    // 1 second = 1 day
    FAST(200),       // 0.2 seconds = 1 day
    VERY_FAST(100)   // 0.1 seconds = 1 day
}

enum class Season {
    SPRING, SUMMER, FALL, WINTER
}

### Step 2: Main Game Engine
```kotlin
// game/engine/GameEngine.kt
package com.businessempire.mbatycoon.game.engine

import com.businessempire.mbatycoon.core.domain.repository.CompanyRepository
import com.businessempire.mbatycoon.core.domain.repository.GameStateRepository
import com.businessempire.mbatycoon.game.events.EventSystem
import com.businessempire.mbatycoon.game.goals.GoalManager
import com.businessempire.mbatycoon.game.simulation.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameEngine @Inject constructor(
    private val timeManager: TimeManager,
    private val eventSystem: EventSystem,
    private val economySimulator: EconomySimulator,
    private val companySimulator: CompanySimulator,
    private val marketSimulator: MarketSimulator,
    private val goalManager: GoalManager,
    private val companyRepository: CompanyRepository,
    private val gameStateRepository: GameStateRepository
) {
    private val gameScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var gameLoop: Job? = null

    private val _engineState = MutableStateFlow(EngineState.STOPPED)
    val engineState: StateFlow<EngineState> = _engineState.asStateFlow()

    private val _notifications = MutableSharedFlow<GameNotification>()
    val notifications: SharedFlow<GameNotification> = _notifications

    fun startNewGame(
    companyName: String,
    industry: Industry,
    difficulty: Difficulty
) {
    gameScope.launch {
        // Initialize company
        val company = Company.create(
            name = companyName,
            industry = industry,
            startingCapital = getStartingCapital(difficulty)
        )
        companyRepository.createCompany(company)
        
        // Initialize game state
        val gameState = GameState.initial(difficulty)
        gameStateRepository.saveGameState(gameState)
        
        // Initialize goals
        goalManager.initializeGoals()
        
        // Start game loop
        startGameLoop(company.id)
        
        _engineState.value = EngineState.RUNNING
    }
}

fun loadGame(saveId: String) {
    gameScope.launch {
        val gameState = gameStateRepository.loadGameState(saveId)
        if (gameState != null) {
            timeManager.setCurrentDate(gameState.currentDate)
            startGameLoop(gameState.companyId)
            _engineState.value = EngineState.RUNNING
        }
    }
}

private fun startGameLoop(companyId: String) {
    gameLoop?.cancel()
    gameLoop = gameScope.launch {
        while (isActive) {
            val speed = timeManager.gameSpeed.value
            
            if (speed != GameSpeed.PAUSED) {
                // Process game tick
                processTick(companyId)
                
                // Advance time
                timeManager.advance()
                
                // Check for special time events
                checkTimeEvents()
            }
            
            // Delay based on game speed
            delay(speed.tickDelayMs)
        }
    }
}

private suspend fun processTick(companyId: String) {
    // Update simulations
    economySimulator.simulate()
    marketSimulator.simulate()
    val company = companyRepository.getCompany(companyId) ?: return
    
    // Process company operations
    val dailyResult = companySimulator.processDaily(company)
    
    // Update company state
    companyRepository.updateCompany(dailyResult.updatedCompany)
    
    // Check and trigger events
    eventSystem.checkAndTriggerEvents(company, timeManager.currentDate.value)
    
    // Update goals
    goalManager.updateProgress(company)
    
    // Generate notifications if needed
    if (dailyResult.notifications.isNotEmpty()) {
        dailyResult.notifications.forEach {
            _notifications.emit(it)
        }
    }
}

private suspend fun checkTimeEvents() {
    if (timeManager.isEndOfMonth()) {
        processMonthEnd()
    }
    if (timeManager.isEndOfQuarter()) {
        processQuarterEnd()
    }
}

private suspend fun processMonthEnd() {
    gameScope.launch {
        // Generate monthly financial statements
        companySimulator.generateMonthlyStatements()
        
        // Pay salaries and expenses
        companySimulator.processMonthlyExpenses()
        
        // Update employee morale
        companySimulator.updateEmployeeMorale()
        
        // Check loan payments
        companySimulator.processLoanPayments()
        
        _notifications.emit(
            GameNotification(
                title = "Month End",
                message = "Monthly reports are ready",
                type = NotificationType.INFO
            )
        )
    }
}private suspend fun processQuarterEnd() {
    gameScope.launch {
        // Generate quarterly reports
        companySimulator.generateQuarterlyReports()        // Update market share
        marketSimulator.recalculateMarketShares()        // Trigger investor relations events
        eventSystem.triggerInvestorEvents()        _notifications.emit(
            GameNotification(
                title = "Quarter End",
                message = "Quarterly results published",
                type = NotificationType.IMPORTANT
            )
        )
    }
    }

    fun pauseGame() {
        timeManager.pause()
        _engineState.value = EngineState.PAUSED
    }

    fun resumeGame() {
        timeManager.resume()
        _engineState.value = EngineState.RUNNING
    }

    fun setGameSpeed(speed: GameSpeed) {
        timeManager.setGameSpeed(speed)
    }

    fun saveGame() {
    gameScope.launch {
        gameStateRepository.saveCurrentState()
        _notifications.emit(
            GameNotification(
                title = "Game Saved",
                message = "Your progress has been saved",
                type = NotificationType.SUCCESS
            )
        )
    }
}

fun stopEngine() {
    gameLoop?.cancel()
    gameScope.cancel()
    _engineState.value = EngineState.STOPPED
}

private fun getStartingCapital(difficulty: Difficulty): BigDecimal {
        return when (difficulty) {
            Difficulty.TUTORIAL -> BigDecimal(100000)
            Difficulty.EASY -> BigDecimal(75000)
            Difficulty.NORMAL -> BigDecimal(50000)
            Difficulty.HARD -> BigDecimal(25000)
            Difficulty.REALISTIC -> BigDecimal(10000)
        }
    }
}

enum class EngineState {
    STOPPED, RUNNING, PAUSED, ERROR
}

data class GameNotification(
    val title: String,
    val message: String,
    val type: NotificationType,
    val actionId: String? = null
)

enum class NotificationType {
    INFO, SUCCESS, WARNING, ERROR, IMPORTANT
}

### Step 3: Company Simulator
```kotlin
// game/simulation/CompanySimulator.kt
package com.businessempire.mbatycoon.game.simulation

import com.businessempire.mbatycoon.core.domain.models.*
import com.businessempire.mbatycoon.core.domain.repository.*
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class CompanySimulator @Inject constructor(
    private val financialCalculator: FinancialCalculator,
    private val employeeRepository: EmployeeRepository,
    private val customerRepository: CustomerRepository,
    private val productRepository: ProductRepository,
    private val marketDataRepository: MarketDataRepository
) {
    suspend fun processDaily(company: Company): DailyResult {
        val notifications = mutableListOf<GameNotification>()
        var updatedCompany = company
        
        // Calculate daily revenue
        val revenue = calculateDailyRevenue(company)
        
        // Calculate daily costs
        val costs = calculateDailyCosts(company)
        
        // Calculate profit
        val profit = revenue - costs
        
        // Update cash balance
        val newCashBalance = company.cashBalance + profit
        
        // Check for cash crisis
    if (newCashBalance < BigDecimal.ZERO) {
        notifications.add(
            GameNotification(
                title = "Cash Crisis!",
                message = "Your company is out of cash",
                type = NotificationType.ERROR
            )
        )
    }    // Update company
    updatedCompany = company.copy(
        cashBalance = newCashBalance
    )    // Calculate and update metrics
    updateDailyMetrics(updatedCompany, revenue, costs)    return DailyResult(
        updatedCompany = updatedCompany,
        revenue = revenue,
        costs = costs,
        profit = profit,
        notifications = notifications
    )
    }

    private suspend fun calculateDailyRevenue(company: Company): BigDecimal {
        val products = productRepository.getActiveProducts(company.id)
        val customers = customerRepository.getActiveCustomers(company.id)
        val marketDemand = marketDataRepository.getCurrentDemandMultiplier()
        
        var totalRevenue = BigDecimal.ZERO
        
        products.forEach { product ->
        val baseRevenue = product.price * BigDecimal(product.dailySales)
        val demandAdjusted = baseRevenue * BigDecimal(marketDemand)
        val qualityMultiplier = calculateQualityMultiplier(product)
        val marketingBoost = calculateMarketingBoost(company.id)        val productRevenue = demandAdjusted * qualityMultiplier * marketingBoost
        totalRevenue += productRevenue
    }    // Add service revenue if applicable
    val serviceRevenue = calculateServiceRevenue(company)
    totalRevenue += serviceRevenue    // Apply seasonal adjustments
    val seasonalMultiplier = getSeasonalMultiplier(company.industry)
    totalRevenue *= seasonalMultiplier    return totalRevenue
}private suspend fun calculateDailyCosts(company: Company): BigDecimal {
    val employees = employeeRepository.getActiveEmployees(company.id)    // Calculate daily salary costs (monthly salary / 30)
    val salaryCosts = employees.sumOf { it.salary } / BigDecimal(30)    // Fixed costs (rent, utilities, etc.)
    val fixedCosts = calculateFixedCosts(company)    // Variable costs based on production
    val variableCosts = calculateVariableCosts(company)    // Marketing costs
    val marketingCosts = calculateDailyMarketingCosts(company.id)    return salaryCosts + fixedCosts + variableCosts + marketingCosts
}private fun calculateQualityMultiplier(product: Product): BigDecimal {
    return when (product.quality) {
        Quality.LOW -> BigDecimal("0.8")
        Quality.MEDIUM -> BigDecimal("1.0")
        Quality.HIGH -> BigDecimal("1.2")
        Quality.PREMIUM -> BigDecimal("1.5")
    }
}private suspend fun calculateMarketingBoost(companyId: String): BigDecimal {
    // This would check active marketing campaigns and their effectiveness
    // Simplified for now
    return BigDecimal("1.1")
}private fun calculateFixedCosts(company: Company): BigDecimal {
    val baseCosts = when (company.industry) {
        Industry.TECHNOLOGY -> BigDecimal(500)
        Industry.MANUFACTURING -> BigDecimal(2000)
        Industry.RETAIL -> BigDecimal(1500)
        Industry.SERVICES -> BigDecimal(300)
        else -> BigDecimal(1000)
    }    // Scale with company size
    val sizeMultiplier = BigDecimal(1 + (company.level * 0.1))
    return baseCosts * sizeMultiplier
}private suspend fun calculateVariableCosts(company: Company): BigDecimal {
    // Calculate based on production/sales volume
    val products = productRepository.getActiveProducts(company.id)
    return products.sumOf { 
        it.unitCost * BigDecimal(it.dailySales) 
    }
}private suspend fun calculateDailyMarketingCosts(companyId: String): BigDecimal {
    // Would check active campaigns
    return BigDecimal(100) // Placeholder
}private fun getSeasonalMultiplier(industry: Industry): BigDecimal {
    val season = timeManager.getCurrentSeason()
    return when (industry) {
        Industry.RETAIL -> when (season) {
            Season.WINTER -> BigDecimal("1.3") // Holiday season
            Season.SUMMER -> BigDecimal("0.9")
            else -> BigDecimal("1.0")
        }
        else -> BigDecimal("1.0")
    }
}suspend fun generateMonthlyStatements() {
    // Generate P&L, Balance Sheet, Cash Flow
}suspend fun processMonthlyExpenses() {
    // Pay recurring expenses
}suspend fun updateEmployeeMorale() {
    // Update based on various factors
}suspend fun processLoanPayments() {
    // Handle debt servicing
}
}data class DailyResult(
val updatedCompany: Company,
val revenue: BigDecimal,
val costs: BigDecimal,
val profit: BigDecimal,
val notifications: List<GameNotification>
)

### Step 4: Financial Calculator
```kotlin// game/engine/FinancialCalculator.kt
package com.businessempire.mbatycoon.game.engineimport com.ionspin.kotlin.bignum.decimal.BigDecimal
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import com.ionspin.kotlin.bignum.decimal.RoundingMode
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow@Singleton
class FinancialCalculator @Inject constructor() {private val decimalMode = DecimalMode(
    decimalPrecision = 10,
    roundingMode = RoundingMode.ROUND_HALF_UP
)fun calculateNPV(
    initialInvestment: BigDecimal,
    cashFlows: List<BigDecimal>,
    discountRate: Double
): BigDecimal {
    var npv = -initialInvestment    cashFlows.forEachIndexed { index, cashFlow ->
        val denominator = (1 + discountRate).pow(index + 1)
        val presentValue = cashFlow.divide(
            BigDecimal.fromDouble(denominator),
            decimalMode
        )
        npv += presentValue
    }    return npv
}fun calculateIRR(
    initialInvestment: BigDecimal,
    cashFlows: List<BigDecimal>,
    maxIterations: Int = 100,
    precision: Double = 0.00001
): Double {
    var rate = 0.1    for (i in 0 until maxIterations) {
        val npv = calculateNPV(initialInvestment, cashFlows, rate)
        val npvPrime = calculateNPVDerivative(
            initialInvestment,
            cashFlows,
            rate
        )        if (npvPrime == BigDecimal.ZERO) break        val newRate = rate - (npv.divide(npvPrime, decimalMode)).toDouble()        if (kotlin.math.abs(newRate - rate) < precision) {
            return newRate
        }
        rate = newRate
    }    return rate
}private fun calculateNPVDerivative(
    initialInvestment: BigDecimal,
    cashFlows: List<BigDecimal>,
    rate: Double
): BigDecimal {
    var derivative = BigDecimal.ZERO    cashFlows.forEachIndexed { index, cashFlow ->
        val t = index + 1
        val denominator = (1 + rate).pow(t + 1)
        val term = cashFlow.multiply(BigDecimal.fromInt(-t))
            .divide(BigDecimal.fromDouble(denominator), decimalMode)
        derivative += term
    }    return derivative
}fun calculateWACC(
    marketValueEquity: BigDecimal,
    marketValueDebt: BigDecimal,
    costOfEquity: Double,
    costOfDebt: Double,
    taxRate: Double
): Double {
    val totalValue = marketValueEquity + marketValueDebt    if (totalValue == BigDecimal.ZERO) return 0.0    val equityWeight = marketValueEquity.divide(totalValue, decimalMode).toDouble()
    val debtWeight = marketValueDebt.divide(totalValue, decimalMode).toDouble()    return (equityWeight * costOfEquity) + 
           (debtWeight * costOfDebt * (1 - taxRate))
}fun calculatePaybackPeriod(
    initialInvestment: BigDecimal,
    cashFlows: List<BigDecimal>
): Double {
    var cumulativeCashFlow = BigDecimal.ZERO
    var periods = 0.0    for ((index, cashFlow) in cashFlows.withIndex()) {
        cumulativeCashFlow += cashFlow        if (cumulativeCashFlow >= initialInvestment) {
            val previousCumulative = cumulativeCashFlow - cashFlow
            val remainingAmount = initialInvestment - previousCumulative
            val fraction = remainingAmount.divide(cashFlow, decimalMode).toDouble()
            periods = index + fraction
            break
        }
    }    return if (periods == 0.0) cashFlows.size.toDouble() else periods
}fun calculateROI(
    gain: BigDecimal,
    cost: BigDecimal
): Double {
    if (cost == BigDecimal.ZERO) return 0.0    return ((gain - cost).divide(cost, decimalMode) * BigDecimal(100)).toDouble()
}fun calculateBreakEven(
    fixedCosts: BigDecimal,
    pricePerUnit: BigDecimal,
    variableCostPerUnit: BigDecimal
): BigDecimal {
    val contributionMargin = pricePerUnit - variableCostPerUnit    if (contributionMargin <= BigDecimal.ZERO) {
        return BigDecimal.ZERO // Cannot break even
    }    return fixedCosts.divide(contributionMargin, decimalMode)
}fun calculateCompoundInterest(
    principal: BigDecimal,
    rate: Double,
    time: Int,
    compoundingPeriodsPerYear: Int = 12
): BigDecimal {
    val r = rate / compoundingPeriodsPerYear
    val n = compoundingPeriodsPerYear * time    val multiplier = (1 + r).pow(n)
    return principal.multiply(BigDecimal.fromDouble(multiplier))
}
}

### Step 5: Market Simulator
```kotlin// game/simulation/MarketSimulator.kt
package com.businessempire.mbatycoon.game.simulationimport com.businessempire.mbatycoon.core.domain.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random@Singleton
class MarketSimulator @Inject constructor() {private val _marketConditions = MutableStateFlow(MarketConditions.normal())
val marketConditions: StateFlow<MarketConditions> = _marketConditionsprivate var economicCyclePosition = 0
private val cycleLength = 48 // monthsfun simulate() {
    // Update economic cycle
    economicCyclePosition = (economicCyclePosition + 1) % cycleLength    val cyclePhase = getCurrentPhase()
    val baseConditions = getBaseConditions(cyclePhase)    // Add random variations
    val conditions = applyRandomVariations(baseConditions)    // Apply news events impact
    val finalConditions = applyNewsImpact(conditions)    _marketConditions.value = finalConditions
}private fun getCurrentPhase(): EconomicPhase {
    val position = economicCyclePosition.toFloat() / cycleLength
    return when {
        position < 0.25f -> EconomicPhase.EXPANSION
        position < 0.5f -> EconomicPhase.PEAK
        position < 0.75f -> EconomicPhase.CONTRACTION
        else -> EconomicPhase.TROUGH
    }
}private fun getBaseConditions(phase: EconomicPhase): MarketConditions {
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
}private fun applyRandomVariations(conditions: MarketConditions): MarketConditions {
    return conditions.copy(
        demandMultiplier = conditions.demandMultiplier * 
            (1 + Random.nextFloat() * 0.1f - 0.05f),
        consumerConfidence = (conditions.consumerConfidence * 
            (1 + Random.nextFloat() * 0.2f - 0.1f)).coerceIn(0f, 1f)
    )
}private fun applyNewsImpact(conditions: MarketConditions): MarketConditions {
    // This would check for active news events and their impact
    return conditions
}suspend fun recalculateMarketShares() {
    // Recalculate market share based on performance
}
}data class MarketConditions(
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
```

### Next Steps:
1. Implement Event System
2. Implement Goal System
3. Add Economy Simulator
4. Create save/load functionality
5. Proceed to UI_SCREENS.md