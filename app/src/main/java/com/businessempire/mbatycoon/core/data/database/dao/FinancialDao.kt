package com.businessempire.mbatycoon.core.data.database.dao

import androidx.room.*
import com.businessempire.mbatycoon.core.data.database.entities.FinancialStatementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinancialDao {
    @Query("SELECT * FROM financial_statements WHERE companyId = :companyId ORDER BY year DESC, quarter DESC, month DESC LIMIT 1")
    suspend fun getLatestStatement(companyId: String): FinancialStatementEntity?

    @Query("SELECT * FROM financial_statements WHERE companyId = :companyId AND year = :year")
    fun getYearStatements(companyId: String, year: Int): Flow<List<FinancialStatementEntity>>

    @Insert
    suspend fun insertStatement(statement: FinancialStatementEntity)

    @Query("SELECT SUM(CAST(revenue AS REAL)) FROM financial_statements WHERE companyId = :companyId AND year = :year")
    suspend fun getYearlyRevenue(companyId: String, year: Int): Double?

    @Transaction
    @Query("SELECT * FROM financial_statements WHERE companyId = :companyId ORDER BY year DESC, quarter DESC, month DESC LIMIT 12")
    suspend fun getLast12Months(companyId: String): List<FinancialStatementEntity>
}