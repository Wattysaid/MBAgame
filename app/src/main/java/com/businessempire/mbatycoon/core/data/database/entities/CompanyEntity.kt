package com.businessempire.mbatycoon.core.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val industry: String,
    val foundedDate: LocalDateTime,
    val cashBalance: String, // BigDecimal as String
    val valuation: String, // BigDecimal as String
    val creditRating: String,
    val marketShare: Float,
    val brandValue: String, // BigDecimal as String
    val level: Int,
    val experiencePoints: Int,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)