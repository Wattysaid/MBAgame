package com.businessempire.mbatycoon.core.data.database.dao

import androidx.room.*
import com.businessempire.mbatycoon.core.data.database.entities.GoalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE isCompleted = 0")
    fun getActiveGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE unlocksAtLevel <= :currentLevel AND isCompleted = 0")
    suspend fun getAvailableGoals(currentLevel: Int): List<GoalEntity>

    @Query("UPDATE goals SET progress = :progress WHERE id = :goalId")
    suspend fun updateProgress(goalId: String, progress: Float)

    @Query("UPDATE goals SET isCompleted = 1, completedAt = :completedAt WHERE id = :goalId")
    suspend fun markCompleted(goalId: String, completedAt: LocalDateTime)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<GoalEntity>)
}