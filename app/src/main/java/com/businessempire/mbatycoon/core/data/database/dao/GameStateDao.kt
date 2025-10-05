package com.businessempire.mbatycoon.core.data.database.dao

import androidx.room.*
import com.businessempire.mbatycoon.core.data.database.entities.GameStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameStateDao {
    @Query("SELECT * FROM game_state WHERE id = 'main'")
    suspend fun getGameState(): GameStateEntity?

    @Query("SELECT * FROM game_state WHERE id = 'main'")
    fun observeGameState(): Flow<GameStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGameState(state: GameStateEntity)

    @Query("UPDATE game_state SET isPaused = :isPaused WHERE id = 'main'")
    suspend fun setPaused(isPaused: Boolean)

    @Query("UPDATE game_state SET gameSpeed = :speed WHERE id = 'main'")
    suspend fun setGameSpeed(speed: Int)
}