package com.businessempire.mbatycoon.core.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant

@Entity(tableName = "api_cache")
data class ApiCacheEntity(
    @PrimaryKey
    val cacheKey: String,
    val dataJson: String,
    val timestamp: Instant,
    val expiresAt: Instant,
    val source: String = "api"
)