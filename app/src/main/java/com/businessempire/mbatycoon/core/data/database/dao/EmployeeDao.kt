package com.businessempire.mbatycoon.core.data.database.dao

import androidx.room.*
import com.businessempire.mbatycoon.core.data.database.entities.EmployeeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees WHERE companyId = :companyId AND isActive = 1")
    fun getActiveEmployees(companyId: String): Flow<List<EmployeeEntity>>

    @Query("SELECT COUNT(*) FROM employees WHERE companyId = :companyId AND isActive = 1")
    suspend fun getEmployeeCount(companyId: String): Int

    @Query("SELECT * FROM employees WHERE id = :employeeId")
    suspend fun getEmployee(employeeId: String): EmployeeEntity?

    @Insert
    suspend fun hireEmployee(employee: EmployeeEntity)

    @Update
    suspend fun updateEmployee(employee: EmployeeEntity)

    @Query("UPDATE employees SET isActive = 0 WHERE id = :employeeId")
    suspend fun fireEmployee(employeeId: String)

    @Query("UPDATE employees SET morale = morale * :multiplier WHERE companyId = :companyId")
    suspend fun updateCompanyMorale(companyId: String, multiplier: Float)

    @Query("SELECT AVG(productivity) FROM employees WHERE companyId = :companyId AND isActive = 1")
    suspend fun getAverageProductivity(companyId: String): Float?
}