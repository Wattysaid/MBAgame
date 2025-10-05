package com.businessempire.mbatycoon.core.domain.models

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

data class Company(
    val id: String,
    val name: String,
    val industry: Industry,
    val level: Int,
    val cashBalance: BigDecimal,
    val marketShare: Double,
    val employees: List<Employee>,
    val foundedDate: LocalDateTime,
    val lastUpdated: LocalDateTime,
    val reputation: Double = 0.5,
    val brandValue: BigDecimal = BigDecimal.ZERO,
    val totalAssets: BigDecimal = BigDecimal.ZERO,
    val totalLiabilities: BigDecimal = BigDecimal.ZERO,
    val monthlyRevenue: BigDecimal = BigDecimal.ZERO,
    val monthlyExpenses: BigDecimal = BigDecimal.ZERO,
    val valuation: BigDecimal = BigDecimal.ZERO,
    val creditRating: CreditRating = CreditRating.AAA,
    val experiencePoints: Int = 0
) {
    val totalEquity: BigDecimal
        get() = totalAssets - totalLiabilities

    val isBankrupt: Boolean
        get() = cashBalance < BigDecimal.ZERO && totalEquity < BigDecimal.ZERO

    val employeeCount: Int
        get() = employees.size

    val averageEmployeeSalary: BigDecimal
        get() = if (employees.isNotEmpty()) {
            employees.map { BigDecimal.fromDouble(it.salary) }.reduce { acc, salary -> acc + salary } / BigDecimal.fromInt(employees.size)
        } else BigDecimal.ZERO

    val monthlyProfit: BigDecimal
        get() = monthlyRevenue - monthlyExpenses

    companion object {
        fun create(
            name: String,
            industry: Industry,
            startingCapital: BigDecimal,
            founder: String = "Player"
        ): Company {
            val now = LocalDateTime(2024, 1, 1, 9, 0, 0)
            return Company(
                id = generateId(),
                name = name,
                industry = industry,
                level = 1,
                cashBalance = startingCapital,
                marketShare = 0.001, // 0.1% initial market share
                employees = listOf(
                    Employee(
                        id = "founder",
                        name = founder,
                        role = "CEO",
                        salary = 120000.0,
                        experience = 10
                    )
                ),
                foundedDate = now,
                lastUpdated = now,
                totalAssets = startingCapital,
                reputation = 0.3, // Start with neutral reputation
                valuation = startingCapital,
                brandValue = BigDecimal(10000)
            )
        }

        private fun generateId(): String = "company_${System.currentTimeMillis()}"
    }
}

data class Employee(
    val id: String,
    val name: String,
    val role: String,
    val salary: Double,
    val experience: Int,
    val productivity: Double = 1.0,
    val morale: Double = 0.8,
    val skills: List<String> = emptyList()
)

enum class Industry {
    TECHNOLOGY,
    MANUFACTURING,
    RETAIL,
    SERVICES,
    HEALTHCARE,
    FINANCE,
    ENERGY,
    TRANSPORTATION,
    REAL_ESTATE,
    ENTERTAINMENT
}

enum class CreditRating {
    AAA, AA, A, BBB, BB, B, CCC, CC, C, D
}

data class Product(
    val id: String,
    val name: String,
    val price: BigDecimal,
    val unitCost: BigDecimal,
    val quality: Quality,
    val dailySales: Int,
    val developmentCost: BigDecimal,
    val marketFit: Double
)

data class Customer(
    val id: String,
    val name: String,
    val loyalty: Double,
    val lifetimeValue: BigDecimal,
    val acquisitionCost: BigDecimal
)

enum class Quality {
    LOW, MEDIUM, HIGH, PREMIUM
}