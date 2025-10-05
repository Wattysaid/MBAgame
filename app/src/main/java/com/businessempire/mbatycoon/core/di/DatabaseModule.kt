package com.businessempire.mbatycoon.core.di

import android.content.Context
import androidx.room.Room
import com.businessempire.mbatycoon.core.data.database.GameDatabase
import com.businessempire.mbatycoon.core.data.database.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideGameDatabase(
        @ApplicationContext context: Context
    ): GameDatabase {
        return Room.databaseBuilder(
            context,
            GameDatabase::class.java,
            "game_database"
        )
        .fallbackToDestructiveMigration() // Remove in production
        .build()
    }

    @Provides
    fun provideCompanyDao(database: GameDatabase): CompanyDao = database.companyDao()

    @Provides
    fun provideFinancialDao(database: GameDatabase): FinancialDao = database.financialDao()

    @Provides
    fun provideEmployeeDao(database: GameDatabase): EmployeeDao = database.employeeDao()

    @Provides
    fun provideGoalDao(database: GameDatabase): GoalDao = database.goalDao()

    @Provides
    fun provideGameStateDao(database: GameDatabase): GameStateDao = database.gameStateDao()

    @Provides
    @Singleton
    fun provideCompanyRepository(
        companyDao: CompanyDao,
        financialDao: FinancialDao
    ): CompanyRepository {
        return CompanyRepositoryImpl(companyDao, financialDao)
    }

    @Provides
    @Singleton
    fun provideGameStateRepository(
        gameStateDao: GameStateDao
    ): GameStateRepository {
        return GameStateRepositoryImpl(gameStateDao)
    }

    @Provides
    @Singleton
    fun provideEmployeeRepository(
        employeeDao: EmployeeDao
    ): EmployeeRepository {
        return EmployeeRepositoryImpl(employeeDao)
    }

    @Provides
    @Singleton
    fun provideGoalRepository(
        goalDao: GoalDao
    ): GoalRepository {
        return GoalRepositoryImpl(goalDao)
    }
}