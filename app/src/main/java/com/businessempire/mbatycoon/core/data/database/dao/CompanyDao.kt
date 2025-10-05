package com.businessempire.mbatycoon.core.data.database.dao

import androidx.room.*
import com.businessempire.mbatycoon.core.data.database.entities.CompanyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompanyDao {
    @Query("SELECT * FROM companies WHERE id = :companyId")
    suspend fun getCompany(companyId: String): CompanyEntity?

    @Query("SELECT * FROM companies WHERE id = :companyId")
    fun observeCompany(companyId: String): Flow<CompanyEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(company: CompanyEntity)

    @Update
    suspend fun updateCompany(company: CompanyEntity)

    @Query("UPDATE companies SET cashBalance = :newBalance WHERE id = :companyId")
    suspend fun updateCashBalance(companyId: String, newBalance: String)

    @Query("UPDATE companies SET level = :level, experiencePoints = :xp WHERE id = :companyId")
    suspend fun updateLevelAndXP(companyId: String, level: Int, xp: Int)

    @Delete
    suspend fun deleteCompany(company: CompanyEntity)
}