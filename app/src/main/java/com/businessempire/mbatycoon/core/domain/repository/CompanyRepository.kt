package com.businessempire.mbatycoon.core.domain.repository

import com.businessempire.mbatycoon.core.domain.models.Company
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.coroutines.flow.Flow

interface CompanyRepository {
    suspend fun createCompany(company: Company)
    suspend fun getCompany(id: String): Company?
    fun observeCompany(id: String): Flow<Company?>
    suspend fun updateCashBalance(id: String, newBalance: BigDecimal)
    suspend fun updateCompany(company: Company)
    suspend fun deleteCompany(id: String)
}