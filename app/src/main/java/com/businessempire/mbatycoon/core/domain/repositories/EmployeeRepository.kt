package com.businessempire.mbatycoon.core.domain.repositories

import com.businessempire.mbatycoon.core.domain.models.Employee

interface EmployeeRepository {
    suspend fun getActiveEmployees(companyId: String): List<Employee>
    suspend fun hireEmployee(employee: Employee)
    suspend fun fireEmployee(employeeId: String)
    suspend fun updateEmployee(employee: Employee)
}