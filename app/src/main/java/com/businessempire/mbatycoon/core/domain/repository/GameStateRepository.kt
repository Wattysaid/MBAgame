package com.businessempire.mbatycoon.core.domain.repository

import com.businessempire.mbatycoon.core.domain.models.GameState
import com.businessempire.mbatycoon.core.domain.models.GameSpeed
import kotlinx.coroutines.flow.Flow

interface GameStateRepository {
    suspend fun saveGameState(gameState: GameState)
    suspend fun getGameState(): GameState?
    fun observeGameState(): Flow<GameState?>
    suspend fun setPaused(isPaused: Boolean)
    suspend fun setGameSpeed(speed: GameSpeed)
}