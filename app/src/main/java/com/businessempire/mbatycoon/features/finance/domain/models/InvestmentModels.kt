package com.businessempire.mbatycoon.features.finance.domain.models

import com.ionspin.kotlin.bignum.decimal.BigDecimal

data class InvestmentProject(
    val id: String,
    val name: String,
    val description: String,
    val initialInvestment: BigDecimal,
    val expectedCashFlows: List<CashFlow>,
    val riskLevel: RiskLevel,
    val projectDuration: Int, // months
    val requiredReturn: Double
)

data class CashFlow(
    val period: Int,
    val amount: BigDecimal,
    val probability: Double = 1.0
)

enum class RiskLevel {
    LOW, MEDIUM, HIGH, VERY_HIGH
}

data class InvestmentAnalysis(
    val project: InvestmentProject,
    val npv: BigDecimal,
    val irr: Double,
    val paybackPeriod: Double,
    val profitabilityIndex: Double,
    val modifiedIrr: Double,
    val sensitivityAnalysis: SensitivityAnalysis,
    val recommendation: InvestmentRecommendation
)

data class SensitivityAnalysis(
    val npvAtVariousRates: Map<Double, BigDecimal>,
    val breakEvenDiscountRate: Double,
    val worstCaseNpv: BigDecimal,
    val bestCaseNpv: BigDecimal,
    val expectedNpv: BigDecimal
)

data class InvestmentRecommendation(
    val shouldInvest: Boolean,
    val confidence: Double,
    val reasoning: String,
    val risks: List<String>,
    val alternatives: List<String>
)