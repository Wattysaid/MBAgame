package com.businessempire.mbatycoon.core.di

import com.businessempire.mbatycoon.core.data.repository.CompanyRepositoryImpl
import com.businessempire.mbatycoon.core.data.repository.GameStateRepositoryImpl
import com.businessempire.mbatycoon.core.domain.repository.CompanyRepository
import com.businessempire.mbatycoon.core.domain.repository.GameStateRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindCompanyRepository(
        impl: CompanyRepositoryImpl
    ): CompanyRepository

    @Binds
    abstract fun bindGameStateRepository(
        impl: GameStateRepositoryImpl
    ): GameStateRepository
}