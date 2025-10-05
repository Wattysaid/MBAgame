package com.businessempire.mbatycoon.features.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.businessempire.mbatycoon.core.domain.models.*
import com.businessempire.mbatycoon.core.domain.repository.CompanyRepository
import com.businessempire.mbatycoon.core.domain.repository.GameStateRepository
import com.businessempire.mbatycoon.features.overview.components.Metric
import com.businessempire.mbatycoon.game.engine.GameEngine
import com.businessempire.mbatycoon.game.engine.TimeManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OverviewViewModel @Inject constructor(
    private val gameEngine: GameEngine,
    private val timeManager: TimeManager,
    private val companyRepository: CompanyRepository,
    private val gameStateRepository: GameStateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OverviewUiState())
    val uiState: StateFlow<OverviewUiState> = _uiState.asStateFlow()

    init {
        loadGameData()
    }

    private fun loadGameData() {
        viewModelScope.launch {
            gameStateRepository.observeGameState().collect { gameState ->
                val companyId = gameState?.companyId ?: ""
                val companyFlow = if (companyId.isNotEmpty()) {
                    companyRepository.observeCompany(companyId)
                } else {
                    flowOf(null)
                }

                combine(
                    timeManager.currentDate,
                    timeManager.gameSpeed,
                    timeManager.isPaused,
                    companyFlow
                ) { currentDate, gameSpeed, isPaused, company ->
                    val metrics = createMetrics(company)
                    OverviewUiState(
                        currentDate = currentDate,
                        gameSpeed = gameSpeed,
                        isPaused = isPaused,
                        companyName = company?.name ?: "No Company",
                        cashBalance = company?.cashBalance ?: BigDecimal.ZERO,
                        season = timeManager.getCurrentSeason(),
                        keyMetrics = metrics
                    )
                }.collect { state ->
                    _uiState.value = state
                }
            }
        }
    }

    private fun createMetrics(company: Company?): List<Metric> {
        // TODO: Calculate actual trends based on historical data
        return listOf(
            Metric("Cash Balance", formatCurrency(company?.cashBalance ?: BigDecimal.ZERO), 0.0f),
            Metric("Market Share", "${(company?.marketShare ?: 0f) * 100}%", 0.0f),
            Metric("Company Level", "${company?.level ?: 1}", 0.0f),
            Metric("Brand Value", formatCurrency(company?.brandValue ?: BigDecimal.ZERO), 0.0f)
        )
    }

    fun togglePause() {
        if (timeManager.isPaused.value) {
            gameEngine.resumeGame()
        } else {
            gameEngine.pauseGame()
        }
    }

    fun setGameSpeed(speed: GameSpeed) {
        gameEngine.setGameSpeed(speed)
    }

    fun startNewGame() {
        // TODO: Show new game dialog and start game
        gameEngine.startNewGame(
            companyName = "My Company",
            industry = Industry.TECHNOLOGY,
            difficulty = Difficulty.NORMAL
        )
    }

    fun saveGame() {
        gameEngine.saveGame()
    }

    fun handleNotification(notification: Notification) {
        viewModelScope.launch {
            // TODO: Implement notification handling logic
            // Remove notification from list or mark as read
            val updatedNotifications = _uiState.value.notifications.filter { it.id != notification.id }
            _uiState.value = _uiState.value.copy(notifications = updatedNotifications)
        }
    }

    fun performAction(action: QuickAction) {
        viewModelScope.launch {
            // TODO: Implement quick action execution
            when (action.id) {
                "hire_employee" -> { /* Navigate to HR */ }
                "launch_campaign" -> { /* Navigate to Marketing */ }
                "new_investment" -> { /* Navigate to Finance */ }
                "optimize_production" -> { /* Navigate to Operations */ }
                else -> { /* Unknown action */ }
            }
        }
    }

    private fun formatCurrency(amount: BigDecimal): String {
        return "$${amount.toString()}"
    }
}

data class OverviewUiState(
    val currentDate: LocalDateTime = LocalDateTime(2024, 1, 1, 0, 0, 0),
    val gameSpeed: GameSpeed = GameSpeed.NORMAL,
    val isPaused: Boolean = false,
    val companyName: String = "No Company",
    val cashBalance: BigDecimal = BigDecimal.ZERO,
    val season: Season = Season.WINTER,
    val keyMetrics: List<Metric> = emptyList(),
    val notifications: List<Notification> = emptyList(),
    val quickActions: List<QuickAction> = listOf(
        QuickAction("hire_employee", "Hire Employee"),
        QuickAction("launch_campaign", "Launch Campaign"),
        QuickAction("new_investment", "New Investment"),
        QuickAction("optimize_production", "Optimize Production")
    )
)

data class Notification(val id: String, val message: String, val type: String = "info")
data class QuickAction(val id: String, val label: String)