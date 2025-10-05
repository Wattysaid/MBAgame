package com.businessempire.mbatycoon.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.businessempire.mbatycoon.core.data.database.converters.Converters
import com.businessempire.mbatycoon.core.data.database.dao.*
import com.businessempire.mbatycoon.core.data.database.entities.*

@Database(
    entities = [
        CompanyEntity::class,
        FinancialStatementEntity::class,
        EmployeeEntity::class,
        GoalEntity::class,
        GameStateEntity::class,
        ApiCacheEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class GameDatabase : RoomDatabase() {
    abstract fun companyDao(): CompanyDao
    abstract fun financialDao(): FinancialDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun goalDao(): GoalDao
    abstract fun gameStateDao(): GameStateDao
    abstract fun apiCacheDao(): ApiCacheDao
}