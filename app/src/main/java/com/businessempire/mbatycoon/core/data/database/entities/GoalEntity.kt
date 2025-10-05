package com.businessempire.mbatycoon.core.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val requirements: String, // JSON
    val rewards: String, // JSON
    val progress: Float,
    val isCompleted: Boolean,
    val unlocksAtLevel: Int,
    val completedAt: LocalDateTime?
)