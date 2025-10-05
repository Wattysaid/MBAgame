package com.businessempire.mbatycoon.game.engine

import com.businessempire.mbatycoon.core.domain.models.*
import com.businessempire.mbatycoon.core.domain.repository.CompanyRepository
import com.businessempire.mbatycoon.core.domain.repository.GameStateRepository
import com.businessempire.mbatycoon.game.events.EventSystem
import com.businessempire.mbatycoon.game.goals.GoalManager
import com.businessempire.mbatycoon.game.simulation.CompanySimulator
import com.businessempire.mbatycoon.game.simulation.EconomySimulator
import com.businessempire.mbatycoon.game.simulation.MarketSimulator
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
            val gameState = gameStateRepository.getGameState()
            if (gameState != null) {
                timeManager.setCurrentDate(gameState.currentDate)
                timeManager.setGameSpeed(gameState.gameSpeed)
                timeManager.pause()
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
    }

    private suspend fun processQuarterEnd() {
        gameScope.launch {
            // Generate quarterly reports
            companySimulator.generateQuarterlyReports()
            // Update market share
            marketSimulator.recalculateMarketShares()
            // Trigger investor relations events
            eventSystem.triggerInvestorEvents()
            _notifications.emit(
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