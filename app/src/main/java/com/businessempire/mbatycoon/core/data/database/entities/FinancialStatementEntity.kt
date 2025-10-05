package com.businessempire.mbatycoon.core.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(
    tableName = "financial_statements",
    foreignKeys = [
        ForeignKey(
            entity = CompanyEntity::class,
            parentColumns = ["id"],
            childColumns = ["companyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["companyId"])]
)
data class FinancialStatementEntity(
    @PrimaryKey
    val id: String,
    val companyId: String,
    val year: Int,
    val quarter: Int,
    val month: Int,
    val revenue: String, // BigDecimal
    val costOfGoodsSold: String, // BigDecimal
    val grossProfit: String, // BigDecimal
    val operatingExpenses: String, // JSON of expenses
    val ebitda: String, // BigDecimal
    val netIncome: String, // BigDecimal
    val totalAssets: String, // BigDecimal
    val totalLiabilities: String, // BigDecimal
    val equity: String, // BigDecimal
    val cashFlow: String, // JSON of cash flow
    val createdAt: LocalDateTime
)