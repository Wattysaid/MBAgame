package com.businessempire.mbatycoon.core.data.database

import com.businessempire.mbatycoon.core.data.database.dao.GoalDao
import com.businessempire.mbatycoon.core.data.database.entities.GoalEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseInitializer @Inject constructor(
    private val goalDao: GoalDao
) {
    suspend fun initializeDatabase() {
        // Seed initial goals
        val initialGoals = listOf(
            GoalEntity(
                id = "first_sale",
                name = "Make Your First Sale",
                description = "Generate your first revenue",
                category = "TUTORIAL",
                requirements = """{"type":"REVENUE","target":1}""",
                rewards = """{"capital":10000,"experience":100}""",
                progress = 0f,
                isCompleted = false,
                unlocksAtLevel = 1,
                completedAt = null
            ),
            // Add more initial goals...
        )
        
        goalDao.insertGoals(initialGoals)
    }
}