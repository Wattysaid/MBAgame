package com.businessempire.mbatycoon.core.data.repository

import com.businessempire.mbatycoon.core.data.database.dao.CompanyDao
import com.businessempire.mbatycoon.core.data.database.entities.CompanyEntity
import com.businessempire.mbatycoon.core.domain.models.Company
import com.businessempire.mbatycoon.core.domain.repository.CompanyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompanyRepositoryImpl @Inject constructor(
    private val companyDao: CompanyDao
) : CompanyRepository {

    override suspend fun createCompany(company: Company) {
        companyDao.insertCompany(company.toEntity())
    }

    override suspend fun getCompany(id: String): Company? {
        return companyDao.getCompany(id)?.toDomainModel()
    }

    override fun observeCompany(id: String): Flow<Company?> {
        return companyDao.observeCompany(id).map { it?.toDomainModel() }
    }

    override suspend fun updateCashBalance(id: String, newBalance: BigDecimal) {
        companyDao.updateCashBalance(id, newBalance.toString())
    }
}

// Extension functions for mapping
private fun Company.toEntity(): CompanyEntity {
    return CompanyEntity(
        id = id,
        name = name,
        industry = industry.name,
        foundedDate = foundedDate,
        cashBalance = cashBalance.toString(),
        valuation = valuation.toString(),
        creditRating = creditRating.name,
        marketShare = marketShare,
        brandValue = brandValue.toString(),
        level = level,
        experiencePoints = experiencePoints,
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )
}

private fun CompanyEntity.toDomainModel(): Company {
    return Company(
        id = id,
        name = name,
        industry = Industry.valueOf(industry),
        foundedDate = foundedDate,
        cashBalance = BigDecimal.parseString(cashBalance),
        valuation = BigDecimal.parseString(valuation),
        creditRating = CreditRating.valueOf(creditRating),
        marketShare = marketShare,
        brandValue = BigDecimal.parseString(brandValue),
        level = level,
        experiencePoints = experiencePoints
    )
}