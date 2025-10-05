package com.businessempire.mbatycoon.core.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey
    val id: String = "main",
    val currentDate: LocalDateTime,
    val gameSpeed: Int,
    val isPaused: Boolean,
    val difficulty: String,
    val tutorialProgress: String, // JSON
    val unlockedFeatures: String, // JSON list
    val totalPlayTime: Long,
    val lastSaveTime: LocalDateTime
)