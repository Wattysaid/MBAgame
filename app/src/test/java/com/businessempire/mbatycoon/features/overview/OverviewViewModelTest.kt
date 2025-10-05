package com.businessempire.mbatycoon.features.overview

import app.cash.turbine.test
import com.businessempire.mbatycoon.core.domain.repository.CompanyRepository
import com.businessempire.mbatycoon.game.engine.GameEngine
import com.google.common.truth.Truth.assertThat
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OverviewViewModelTest {
    
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()
    
    private lateinit var companyRepository: CompanyRepository
    private lateinit var gameEngine: GameEngine
    private lateinit var viewModel: OverviewViewModel
    
    @Before
    fun setup() {
        companyRepository = mockk()
        gameEngine = mockk()
        
        every { gameEngine.notifications } returns flow { }
        every { gameEngine.engineState } returns MutableStateFlow(EngineState.RUNNING)
        coEvery { companyRepository.observeCompany(any()) } returns flowOf(mockCompany())
        
        viewModel = OverviewViewModel(
            companyRepository = companyRepository,
            gameEngine = gameEngine
        )
    }
    
    @Test
    fun `initial state is loading`() = runTest {
        assertThat(viewModel.uiState.value.isLoading).isTrue()
    }
    
    @Test
    fun `toggle pause changes game state`() = runTest {
        // Given
        coEvery { gameEngine.pauseGame() } just Runs
        coEvery { gameEngine.resumeGame() } just Runs
        
        // When
        viewModel.togglePause()
        
        // Then
        coVerify { gameEngine.pauseGame() }
        
        // When
        viewModel.togglePause()
        
        // Then
        coVerify { gameEngine.resumeGame() }
    }
    
    @Test
    fun `set game speed updates engine`() = runTest {
        // Given
        val speed = GameSpeed.FAST
        coEvery { gameEngine.setGameSpeed(speed) } just Runs
        
        // When
        viewModel.setGameSpeed(speed)
        
        // Then
        coVerify { gameEngine.setGameSpeed(speed) }
    }
    
    @Test
    fun `notifications are collected and displayed`() = runTest {
        // Given
        val notification = GameNotification(
            title = "Test",
            message = "Test notification",
            type = NotificationType.INFO
        )
        
        val notificationFlow = flow {
            emit(notification)
        }
        
        every { gameEngine.notifications } returns notificationFlow
        
        // When
        viewModel = OverviewViewModel(companyRepository, gameEngine)
        
        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.notifications).contains(notification)
        }
    }
    
    private fun mockCompany() = Company(
        id = "test",
        name = "Test Company",
        industry = Industry.TECHNOLOGY,
        // ... other fields with default values
    )
}

// Test helper for Dispatchers
class MainDispatcherRule(
    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }
    
    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}