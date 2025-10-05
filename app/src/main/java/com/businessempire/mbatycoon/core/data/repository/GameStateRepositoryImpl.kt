package com.businessempire.mbatycoon.core.data.repository

import com.businessempire.mbatycoon.core.data.database.dao.GameStateDao
import com.businessempire.mbatycoon.core.data.database.entities.GameStateEntity
import com.businessempire.mbatycoon.core.domain.models.Difficulty
import com.businessempire.mbatycoon.core.domain.models.GameSpeed
import com.businessempire.mbatycoon.core.domain.models.GameState
import com.businessempire.mbatycoon.core.domain.repository.GameStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameStateRepositoryImpl @Inject constructor(
    private val gameStateDao: GameStateDao
) : GameStateRepository {

    override suspend fun saveGameState(gameState: GameState) {
        gameStateDao.saveGameState(gameState.toEntity())
    }

    override suspend fun getGameState(): GameState? {
        return gameStateDao.getGameState()?.toDomainModel()
    }

    override fun observeGameState(): Flow<GameState?> {
        return gameStateDao.observeGameState().map { it?.toDomainModel() }
    }

    override suspend fun setPaused(isPaused: Boolean) {
        val currentState = gameStateDao.getGameState()
        currentState?.let {
            val updatedState = it.copy(isPaused = isPaused)
            gameStateDao.updateGameState(updatedState)
        }
    }

    override suspend fun setGameSpeed(speed: GameSpeed) {
        val currentState = gameStateDao.getGameState()
        currentState?.let {
            val updatedState = it.copy(gameSpeed = speed)
            gameStateDao.updateGameState(updatedState)
        }
    }
}

// Extension functions for mapping
private fun GameState.toEntity(): GameStateEntity {
    return GameStateEntity(
        id = "main",
        currentDate = currentDate,
        gameSpeed = gameSpeed,
        isPaused = isPaused,
        difficulty = difficulty.name,
        companyId = companyId,
        tutorialProgress = tutorialProgress,
        unlockedFeatures = unlockedFeatures,
        totalPlayTime = totalPlayTime,
        lastSaveTime = lastSaveTime
    )
}

private fun GameStateEntity.toDomainModel(): GameState {
    return GameState(
        currentDate = currentDate,
        gameSpeed = gameSpeed,
        isPaused = isPaused,
        difficulty = Difficulty.valueOf(difficulty),
        companyId = companyId,
        tutorialProgress = tutorialProgress,
        unlockedFeatures = unlockedFeatures,
        totalPlayTime = totalPlayTime,
        lastSaveTime = lastSaveTime
    )
}