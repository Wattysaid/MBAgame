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