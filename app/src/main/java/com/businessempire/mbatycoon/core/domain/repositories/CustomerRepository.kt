package com.businessempire.mbatycoon.core.domain.repositories

import com.businessempire.mbatycoon.core.domain.models.Customer

interface CustomerRepository {
    suspend fun getActiveCustomers(companyId: String): List<Customer>
    suspend fun addCustomer(customer: Customer)
    suspend fun removeCustomer(customerId: String)
}