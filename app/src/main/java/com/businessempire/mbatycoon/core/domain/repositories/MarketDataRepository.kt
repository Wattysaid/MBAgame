package com.businessempire.mbatycoon.core.domain.repositories

interface MarketDataRepository {
    suspend fun getCurrentDemandMultiplier(): Float
    suspend fun getCurrentSupplyMultiplier(): Float
}