package com.businessempire.mbatycoon.core.di

import com.businessempire.mbatycoon.game.engine.CurrencyConverter
import com.businessempire.mbatycoon.game.engine.FinancialCalculator
import com.businessempire.mbatycoon.game.engine.FinancialStatementService
import com.businessempire.mbatycoon.game.engine.ProfitLossTracker
import com.businessempire.mbatycoon.game.engine.TaxCalculator
import com.businessempire.mbatycoon.game.engine.marketing.*
import com.businessempire.mbatycoon.game.engine.operations.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {

    @Provides
    @Singleton
    fun provideFinancialCalculator(): FinancialCalculator {
        return FinancialCalculator()
    }

    @Provides
    @Singleton
    fun provideTaxCalculator(): TaxCalculator {
        return TaxCalculator()
    }

    @Provides
    @Singleton
    fun provideCurrencyConverter(): CurrencyConverter {
        return CurrencyConverter()
    }

    @Provides
    @Singleton
    fun provideProfitLossTracker(): ProfitLossTracker {
        return ProfitLossTracker()
    }

    @Provides
    @Singleton
    fun provideFinancialStatementService(
        financialCalculator: FinancialCalculator,
        taxCalculator: TaxCalculator
    ): FinancialStatementService {
        return FinancialStatementService(financialCalculator, taxCalculator)
    }

    // Marketing Services
    @Provides
    @Singleton
    fun provideCustomerSegmentationEngine(): CustomerSegmentationEngine {
        return CustomerSegmentationEngine()
    }

    @Provides
    @Singleton
    fun provideMarketingAnalyticsEngine(): MarketingAnalyticsEngine {
        return MarketingAnalyticsEngine()
    }

    @Provides
    @Singleton
    fun provideROITrackingSystem(): ROITrackingSystem {
        return ROITrackingSystem()
    }

    @Provides
    @Singleton
    fun provideABTestingSimulator(): ABTestingSimulator {
        return ABTestingSimulator()
    }

    @Provides
    @Singleton
    fun provideBrandValueCalculator(): BrandValueCalculator {
        return BrandValueCalculator()
    }

    @Provides
    @Singleton
    fun provideCampaignManagementSystem(
        customerSegmentationEngine: CustomerSegmentationEngine,
        roiTrackingSystem: ROITrackingSystem
    ): CampaignManagementSystem {
        return CampaignManagementSystem(customerSegmentationEngine, roiTrackingSystem)
    }

    // Operations Services
    @Provides
    @Singleton
    fun provideProductionPlanningSystem(): ProductionPlanningSystem {
        return ProductionPlanningSystem()
    }

    @Provides
    @Singleton
    fun provideInventoryManagementSystem(): InventoryManagementSystem {
        return InventoryManagementSystem()
    }

    @Provides
    @Singleton
    fun provideSupplyChainOptimizationSystem(): SupplyChainOptimizationSystem {
        return SupplyChainOptimizationSystem()
    }

    @Provides
    @Singleton
    fun provideQualityControlSystem(): QualityControlSystem {
        return QualityControlSystem()
    }
}