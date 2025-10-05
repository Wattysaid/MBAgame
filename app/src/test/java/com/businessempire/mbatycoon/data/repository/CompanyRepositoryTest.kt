package com.businessempire.mbatycoon.core.data.repository

import app.cash.turbine.test
import com.businessempire.mbatycoon.core.data.database.dao.CompanyDao
import com.businessempire.mbatycoon.core.data.database.entities.CompanyEntity
import com.businessempire.mbatycoon.core.domain.models.Company
import com.google.common.truth.Truth.assertThat
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class CompanyRepositoryTest {
    
    private lateinit var companyDao: CompanyDao
    private lateinit var repository: CompanyRepositoryImpl
    
    @Before
    fun setup() {
        companyDao = mockk()
        repository = CompanyRepositoryImpl(companyDao)
    }
    
    @Test
    fun `create company saves to database`() = runTest {
        // Given
        val company = Company(
            id = "test_id",
            name = "Test Company",
            industry = Industry.TECHNOLOGY,
            // ... other fields
        )
        coEvery { companyDao.insertCompany(any()) } just Runs
        
        // When
        repository.createCompany(company)
        
        // Then
        coVerify { companyDao.insertCompany(any()) }
    }
    
    @Test
    fun `observe company emits updates`() = runTest {
        // Given
        val entity = CompanyEntity(
            id = "test_id",
            name = "Test Company",
            // ... other fields
        )
        every { companyDao.observeCompany("test_id") } returns flowOf(entity)
        
        // When & Then
        repository.observeCompany("test_id").test {
            val company = awaitItem()
            assertThat(company).isNotNull()
            assertThat(company?.name).isEqualTo("Test Company")
            awaitComplete()
        }
    }
    
    @Test
    fun `update cash balance calls dao`() = runTest {
        // Given
        val companyId = "test_id"
        val newBalance = BigDecimal(50000)
        coEvery { companyDao.updateCashBalance(any(), any()) } just Runs
        
        // When
        repository.updateCashBalance(companyId, newBalance)
        
        // Then
        coVerify { 
            companyDao.updateCashBalance(companyId, "50000")
        }
    }
}