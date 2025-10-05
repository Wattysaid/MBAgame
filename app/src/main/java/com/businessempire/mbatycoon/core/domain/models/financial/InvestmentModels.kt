package com.businessempire.mbatycoon.core.domain.models.financial

import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime

data class InvestmentProject(
    val id: String,
    val name: String,
    val description: String,
    val initialInvestment: BigDecimal,
    val expectedCashFlows: List<CashFlow>,
    val riskLevel: RiskLevel,
    val projectDuration: Int, // months
    val requiredReturn: Double,
    val category: InvestmentCategory,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

data class CashFlow(
    val period: Int,
    val amount: BigDecimal,
    val probability: Double = 1.0,
    val description: String = ""
)

enum class RiskLevel {
    LOW, MEDIUM, HIGH, VERY_HIGH
}

enum class InvestmentCategory {
    EQUIPMENT,
    FACILITY,
    MARKETING,
    R_AND_D,
    ACQUISITION,
    EXPANSION,
    DIGITAL_TRANSFORMATION,
    SUSTAINABILITY
}

data class InvestmentAnalysis(
    val project: InvestmentProject,
    val npv: BigDecimal,
    val irr: Double,
    val paybackPeriod: Double,
    val profitabilityIndex: Double,
    val modifiedIrr: Double,
    val sensitivityAnalysis: SensitivityAnalysis,
    val recommendation: InvestmentRecommendation,
    val analyzedAt: LocalDateTime = LocalDateTime.now()
)

data class SensitivityAnalysis(
    val npvAtVariousRates: Map<Double, BigDecimal>,
    val breakEvenDiscountRate: Double,
    val worstCaseNpv: BigDecimal,
    val bestCaseNpv: BigDecimal,
    val expectedNpv: BigDecimal,
    val riskAdjustedNpv: BigDecimal
)

data class InvestmentRecommendation(
    val shouldInvest: Boolean,
    val confidence: Double, // 0.0 to 1.0
    val reasoning: String,
    val risks: List<String>,
    val alternatives: List<String>,
    val keyMetrics: Map<String, String>
)