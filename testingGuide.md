# Testing Guide - Business Empire: MBA Tycoon

## Testing Strategy

### Test Coverage Requirements
- Unit Tests: 80% minimum coverage
- Integration Tests: All critical paths
- UI Tests: Main user flows
- Performance Tests: Key operations under 16ms

## Unit Testing

### Step 1: Setup Test Dependencies
```kotlin
// app/build.gradle.kts
dependencies {
    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("com.google.truth:truth:1.1.5")
    testImplementation("app.cash.turbine:turbine:1.0.0")
    
    // Android Testing
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test:runner:1.5.2")
    androidTestImplementation("androidx.test:rules:1.5.0")
    androidTestImplementation("androidx.hilt:hilt-android-testing:2.48")
    kaptAndroidTest("androidx.hilt:hilt-compiler:2.48")
    
    // Debug
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

### Step 2: Financial Calculator Tests
```kotlin
// test/game/engine/FinancialCalculatorTest.kt
package com.businessempire.mbatycoon.game.engine

import com.google.common.truth.Truth.assertThat
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import org.junit.Before
import org.junit.Test

class FinancialCalculatorTest {
    
    private lateinit var calculator: FinancialCalculator
    
    @Before
    fun setup() {
        calculator = FinancialCalculator()
    }
    
    @Test
    fun `calculate NPV with positive cash flows returns correct value`() {
        // Given
        val initialInvestment = BigDecimal(10000)
        val cashFlows = listOf(
            BigDecimal(3000),
            BigDecimal(4000),
            BigDecimal(5000)
        )
        val discountRate = 0.1
        
        // When
        val npv = calculator.calculateNPV(initialInvestment, cashFlows, discountRate)
        
        // Then
        assertThat(npv.toDouble()).isWithin(0.01).of(9787.93)
    }
    
    @Test
    fun `calculate NPV with negative result`() {
        // Given
        val initialInvestment = BigDecimal(20000)
        val cashFlows = listOf(
            BigDecimal(2000),
            BigDecimal(3000),
            BigDecimal(4000)
        )
        val discountRate = 0.15
        
        // When
        val npv = calculator.calculateNPV(initialInvestment, cashFlows, discountRate)
        
        // Then
        assertThat(npv.toDouble()).isLessThan(0.0)
    }
    
    @Test
    fun `calculate IRR converges to correct rate`() {
        // Given
        val initialInvestment = BigDecimal(10000)
        val cashFlows = listOf(
            BigDecimal(3000),
            BigDecimal(4000),
            BigDecimal(5000),
            BigDecimal(2000)
        )
        
        // When
        val irr = calculator.calculateIRR(initialInvestment, cashFlows)
        
        // Then
        assertThat(irr).isWithin(0.001).of(0.1644) // 16.44%
    }
    
    @Test
    fun `calculate WACC with typical values`() {
        // Given
        val marketValueEquity = BigDecimal(1000000)
        val marketValueDebt = BigDecimal(500000)
        val costOfEquity = 0.12
        val costOfDebt = 0.06
        val taxRate = 0.25
        
        // When
        val wacc = calculator.calculateWACC(
            marketValueEquity,
            marketValueDebt,
            costOfEquity,
            costOfDebt,
            taxRate
        )
        
        // Then
        assertThat(wacc).isWithin(0.001).of(0.095) // 9.5%
    }
    
    @Test
    fun `calculate break even point`() {
        // Given
        val fixedCosts = BigDecimal(50000)
        val pricePerUnit = BigDecimal(100)
        val variableCostPerUnit = BigDecimal(60)
        
        // When
        val breakEven = calculator.calculateBreakEven(
            fixedCosts,
            pricePerUnit,
            variableCostPerUnit
        )
        
        // Then
        assertThat(breakEven.toDouble()).isWithin(0.01).of(1250.0)
    }
}
```

### Step 3: Repository Tests
```kotlin// test/data/repository/CompanyRepositoryTest.kt
package com.businessempire.mbatycoon.core.data.repository

import app.cash.turbine.test
import com.businessempire.mbatycoon.core.data.database.dao.CompanyDao
import com.businessempire.mbatycoon.core.data.database.entities.CompanyEntity
import com.businessempire.mbatycoon.core.domain.models.Company
import com.google.common.truth.Truth.assertThat
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class CompanyRepositoryTest {
    
    private lateinit var companyDao: CompanyDao
    private lateinit var repository: CompanyRepositoryImpl
    
    @Before
    fun setup() {
        companyDao = mockk()
        repository = CompanyRepositoryImpl(companyDao)
    }
    
    @Test
    fun `create company saves to database`() = runTest {
        // Given
        val company = Company(
            id = "test_id",
            name = "Test Company",
            industry = Industry.TECHNOLOGY,
            // ... other fields
        )
        coEvery { companyDao.insertCompany(any()) } just Runs
        
        // When
        repository.createCompany(company)
        
        // Then
        coVerify { companyDao.insertCompany(any()) }
    }
    
    @Test
    fun `observe company emits updates`() = runTest {
        // Given
        val entity = CompanyEntity(
            id = "test_id",
            name = "Test Company",
            // ... other fields
        )
        every { companyDao.observeCompany("test_id") } returns flowOf(entity)
        
        // When & Then
        repository.observeCompany("test_id").test {
            val company = awaitItem()
            assertThat(company).isNotNull()
            assertThat(company?.name).isEqualTo("Test Company")
            awaitComplete()
        }
    }
    
    @Test
    fun `update cash balance calls dao`() = runTest {
        // Given
        val companyId = "test_id"
        val newBalance = BigDecimal(50000)
        coEvery { companyDao.updateCashBalance(any(), any()) } just Runs
        
        // When
        repository.updateCashBalance(companyId, newBalance)
        
        // Then
        coVerify { 
            companyDao.updateCashBalance(companyId, "50000")
        }
    }
}
```

### Step 4: ViewModel Tests
```kotlin// test/features/overview/OverviewViewModelTest.kt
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
```

### Step 5: UI Tests
```kotlin// androidTest/features/overview/OverviewScreenTest.kt
package com.businessempire.mbatycoon.features.overview

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.businessempire.mbatycoon.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class OverviewScreenTest {
    
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)
    
    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()
    
    @Before
    fun setup() {
        hiltRule.inject()
    }
    
    @Test
    fun overview_screen_displays_metrics() {
        composeTestRule.apply {
            // Check if metrics are displayed
            onNodeWithText("Revenue").assertIsDisplayed()
            onNodeWithText("Profit").assertIsDisplayed()
            onNodeWithText("Employees").assertIsDisplayed()
            onNodeWithText("Market Share").assertIsDisplayed()
        }
    }
    
    @Test
    fun time_controls_work_correctly() {
        composeTestRule.apply {
            // Find pause button and click
            onNodeWithContentDescription("Pause").performClick()
            
            // Verify play button appears
            onNodeWithContentDescription("Play").assertIsDisplayed()
            
            // Click play button
            onNodeWithContentDescription("Play").performClick()
            
            // Verify pause button appears again
            onNodeWithContentDescription("Pause").assertIsDisplayed()
        }
    }
    
    @Test
    fun navigation_to_finance_screen() {
        composeTestRule.apply {
            // Click on Finance tab
            onNodeWithText("Finance").performClick()
            
            // Verify Finance screen is displayed
            onNodeWithText("Income Statement").assertIsDisplayed()
        }
    }
    
    @Test
    fun metric_cards_show_trends() {
        composeTestRule.apply {
            // Find a metric card
            onNode(
                hasText("Revenue") and hasAnyChild(hasContentDescription("Trending"))
            ).assertExists()
        }
    }
    
    @Test
    fun notifications_are_displayed() {
        composeTestRule.apply {
            // Assuming there's a notification
            onNodeWithText("Notifications", useUnmergedTree = true)
                .assertIsDisplayed()
        }
    }
}
```

### Step 6: Performance Tests
```kotlin// androidTest/performance/GameEnginePerformanceTest.kt
package com.businessempire.mbatycoon.performance

import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.measureRepeated
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.businessempire.mbatycoon.game.engine.FinancialCalculator
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameEnginePerformanceTest {
    
    @get:Rule
    val benchmarkRule = BenchmarkRule()
    
    @Test
    fun benchmark_npv_calculation() {
        val calculator = FinancialCalculator()
        val initialInvestment = BigDecimal(100000)
        val cashFlows = List(10) { BigDecimal(15000) }
        val discountRate = 0.1
        
        benchmarkRule.measureRepeated {
            calculator.calculateNPV(initialInvestment, cashFlows, discountRate)
        }
    }
    
    @Test
    fun benchmark_game_tick() {
        // Measure time for complete game tick
        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                // Setup
                val engine = setupGameEngine()
            }
            
            // Measure
            engine.processTick()
        }
    }
    
    @Test
    fun benchmark_database_query() {
        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                // Setup database
                val dao = setupDao()
            }
            
            // Measure query performance
            dao.getCompany("test_id")
        }
    }
}
```

### Step 7: Integration Tests
```kotlin// androidTest/integration/GameFlowTest.kt
package com.businessempire.mbatycoon.integration

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.businessempire.mbatycoon.core.data.database.GameDatabase
import com.businessempire.mbatycoon.game.engine.GameEngine
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class GameFlowTest {
    
    @Inject
    lateinit var gameEngine: GameEngine
    
    @Inject
    lateinit var database: GameDatabase
    
    @Test
    fun complete_game_flow_new_game_to_first_month() = runTest {
        // Start new game
        gameEngine.startNewGame(
            companyName = "Test Company",
            industry = Industry.TECHNOLOGY,
            difficulty = Difficulty.NORMAL
        )
        
        // Verify company is created
        val company = database.companyDao().getCompany("test_id")
        assertThat(company).isNotNull()
        
        // Run game for 30 days
        repeat(30) {
            gameEngine.processTick()
        }
        
        // Verify month-end processing
        val statements = database.financialDao().getLatestStatement("test_id")
        assertThat(statements).isNotNull()
        
        // Verify goals are tracked
        val goals = database.goalDao().getActiveGoals()
        assertThat(goals).isNotEmpty()
    }
}
```

## Testing Checklist

### Unit Tests
- [ ] All calculators tested with edge cases
- [ ] Repository methods tested with mocks
- [ ] ViewModels tested with fake repositories
- [ ] Utility functions have 100% coverage
- [ ] Error cases are tested

### Integration Tests
- [ ] Database operations work correctly
- [ ] Navigation between screens works
- [ ] Game engine integrates with repositories
- [ ] API calls are properly mocked
- [ ] Save/Load functionality works

### UI Tests
- [ ] All screens render correctly
- [ ] User interactions work as expected
- [ ] Navigation flows are tested
- [ ] Dialogs and popups appear correctly
- [ ] Accessibility is verified

### Performance Tests
- [ ] Game loop runs at 60 FPS
- [ ] Database queries < 16ms
- [ ] UI scrolling is smooth
- [ ] Memory usage stays under limit
- [ ] No memory leaks detected

### Manual Testing
- [ ] Test on minimum SDK device
- [ ] Test on various screen sizes
- [ ] Test orientation changes
- [ ] Test with poor network
- [ ] Test battery usage
- [ ] Test app backgrounding/foregrounding

## Next Steps

- Set up CI/CD pipeline
- Configure test reporting
- Add mutation testing
- Implement screenshot testing
- Create automated test suite