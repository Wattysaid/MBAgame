package com.businessempire.mbatycoon.core.domain.models

import kotlinx.datetime.LocalDateTime

data class GameState(
    val currentDate: LocalDateTime,
    val gameSpeed: GameSpeed,
    val isPaused: Boolean,
    val difficulty: Difficulty,
    val companyId: String,
    val tutorialProgress: Map<String, Boolean>,
    val unlockedFeatures: List<String>,
    val totalPlayTime: Long,
    val lastSaveTime: LocalDateTime
) {
    companion object {
        fun initial(difficulty: Difficulty): GameState {
            return GameState(
                currentDate = LocalDateTime(2024, 1, 1, 0, 0, 0),
                gameSpeed = GameSpeed.NORMAL,
                isPaused = false,
                difficulty = difficulty,
                companyId = "",
                tutorialProgress = emptyMap(),
                unlockedFeatures = listOf("overview", "finance"),
                totalPlayTime = 0L,
                lastSaveTime = LocalDateTime.now()
            )
        }
    }
}

enum class GameSpeed(val tickDelayMs: Long) {
    PAUSED(Long.MAX_VALUE),
    NORMAL(1000),    // 1 second = 1 day
    FAST(200),       // 0.2 seconds = 1 day
    VERY_FAST(100)   // 0.1 seconds = 1 day
}

enum class Difficulty {
    TUTORIAL,
    EASY,
    NORMAL,
    HARD,
    REALISTIC
}