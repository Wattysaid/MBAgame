package com.businessempire.mbatycoon.core.domain.repositories

import com.businessempire.mbatycoon.core.domain.models.Product

interface ProductRepository {
    suspend fun getActiveProducts(companyId: String): List<Product>
    suspend fun addProduct(product: Product)
    suspend fun updateProduct(product: Product)
    suspend fun removeProduct(productId: String)
}