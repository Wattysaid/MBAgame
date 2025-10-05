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