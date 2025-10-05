package com.businessempire.mbatycoon.core.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(
    tableName = "employees",
    foreignKeys = [
        ForeignKey(
            entity = CompanyEntity::class,
            parentColumns = ["id"],
            childColumns = ["companyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["companyId", "department"])]
)
data class EmployeeEntity(
    @PrimaryKey
    val id: String,
    val companyId: String,
    val name: String,
    val department: String,
    val position: String,
    val salary: String, // BigDecimal
    val productivity: Float,
    val morale: Float,
    val skills: String, // JSON list of skills
    val contractType: String,
    val hireDate: LocalDateTime,
    val isActive: Boolean = true
)