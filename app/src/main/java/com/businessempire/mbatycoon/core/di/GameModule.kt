package com.businessempire.mbatycoon.core.di

import com.businessempire.mbatycoon.game.engine.*
import com.businessempire.mbatycoon.game.simulation.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object GameModule {

    @Provides
    @Singleton
    fun provideTimeManager(): TimeManager {
        return TimeManager()
    }

    @Provides
    @Singleton
    fun provideEconomySimulator(): EconomySimulator {
        return EconomySimulator()
    }

    @Provides
    @Singleton
    fun provideMarketSimulator(): MarketSimulator {
        return MarketSimulator()
    }

    @Provides
    @Singleton
    fun provideCompanySimulator(): CompanySimulator {
        return CompanySimulator()
    }

    @Provides
    @Singleton
    fun provideOperationsSimulator(): OperationsSimulator {
        return OperationsSimulator()
    }

    @Provides
    @Singleton
    fun provideMarketingSimulator(): MarketingSimulator {
        return MarketingSimulator()
    }

    @Provides
    @Singleton
    fun provideStrategySimulator(): StrategySimulator {
        return StrategySimulator()
    }

    @Provides
    @Singleton
    fun provideGameEngine(
        timeManager: TimeManager,
        economySimulator: EconomySimulator,
        marketSimulator: MarketSimulator,
        companySimulator: CompanySimulator,
        operationsSimulator: OperationsSimulator,
        marketingSimulator: MarketingSimulator,
        strategySimulator: StrategySimulator
    ): GameEngine {
        return GameEngine(
            timeManager = timeManager,
            economySimulator = economySimulator,
            marketSimulator = marketSimulator,
            companySimulator = companySimulator,
            operationsSimulator = operationsSimulator,
            marketingSimulator = marketingSimulator,
            strategySimulator = strategySimulator
        )
    }
}