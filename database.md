# Database Implementation - Business Empire: MBA Tycoon

## Room Database Setup

### Step 1: Create Type Converters
```kotlin
// core/data/database/converters/Converters.kt
package com.businessempire.mbatycoon.core.data.database.converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toLocalDateTime

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? {
        return value?.let { BigDecimal.parseString(it) }
    }

    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? {
        return value?.toLocalDateTime()
    }

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.let {
            val listType = object : TypeToken<List<String>>() {}.type
            gson.fromJson(it, listType)
        }
    }

    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String>? {
        return value?.let {
            val mapType = object : TypeToken<Map<String, String>>() {}.type
            gson.fromJson(it, mapType)
        }
    }
}

### Step 2: Create Entity Classes
```kotlin
// core/data/database/entities/CompanyEntity.kt
package com.businessempire.mbatycoon.core.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val industry: String,
    val foundedDate: LocalDateTime,
    val cashBalance: String, // BigDecimal as String
    val valuation: String, // BigDecimal as String
    val creditRating: String,
    val marketShare: Float,
    val brandValue: String, // BigDecimal as String
    val level: Int,
    val experiencePoints: Int,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

// core/data/database/entities/FinancialStatementEntity.kt
@Entity(
    tableName = "financial_statements",
    foreignKeys = [
        ForeignKey(
            entity = CompanyEntity::class,
            parentColumns = ["id"],
            childColumns = ["companyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["companyId"])]
)
data class FinancialStatementEntity(
    @PrimaryKey
    val id: String,
    val companyId: String,
    val year: Int,
    val quarter: Int,
    val month: Int,
    val revenue: String, // BigDecimal
    val costOfGoodsSold: String, // BigDecimal
    val grossProfit: String, // BigDecimal
    val operatingExpenses: String, // JSON of expenses
    val ebitda: String, // BigDecimal
    val netIncome: String, // BigDecimal
    val totalAssets: String, // BigDecimal
    val totalLiabilities: String, // BigDecimal
    val equity: String, // BigDecimal
    val cashFlow: String, // JSON of cash flow
    val createdAt: LocalDateTime
)

// core/data/database/entities/EmployeeEntity.kt
@Entity(
    tableName = "employees",
    foreignKeys = [
        ForeignKey(
            entity = CompanyEntity::class,
            parentColumns = ["id"],
            childColumns = ["companyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["companyId", "department"])]
)
data class EmployeeEntity(
    @PrimaryKey
    val id: String,
    val companyId: String,
    val name: String,
    val department: String,
    val position: String,
    val salary: String, // BigDecimal
    val productivity: Float,
    val morale: Float,
    val skills: String, // JSON list of skills
    val contractType: String,
    val hireDate: LocalDateTime,
    val isActive: Boolean = true
)

// core/data/database/entities/GoalEntity.kt
@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val requirements: String, // JSON
    val rewards: String, // JSON
    val progress: Float,
    val isCompleted: Boolean,
    val unlocksAtLevel: Int,
    val completedAt: LocalDateTime?
)

// core/data/database/entities/GameStateEntity.kt
@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey
    val id: String = "main",
    val currentDate: LocalDateTime,
    val gameSpeed: Int,
    val isPaused: Boolean,
    val difficulty: String,
    val tutorialProgress: String, // JSON
    val unlockedFeatures: String, // JSON list
    val totalPlayTime: Long,
    val lastSaveTime: LocalDateTime
)
```

### Step 3: Create DAOs
```kotlin
// core/data/database/dao/CompanyDao.kt
package com.businessempire.mbatycoon.core.data.database.dao

import androidx.room.*
import com.businessempire.mbatycoon.core.data.database.entities.CompanyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompanyDao {
    @Query("SELECT * FROM companies WHERE id = :companyId")
    suspend fun getCompany(companyId: String): CompanyEntity?

    @Query("SELECT * FROM companies WHERE id = :companyId")
    fun observeCompany(companyId: String): Flow<CompanyEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(company: CompanyEntity)

    @Update
    suspend fun updateCompany(company: CompanyEntity)

    @Query("UPDATE companies SET cashBalance = :newBalance WHERE id = :companyId")
    suspend fun updateCashBalance(companyId: String, newBalance: String)

    @Query("UPDATE companies SET level = :level, experiencePoints = :xp WHERE id = :companyId")
    suspend fun updateLevelAndXP(companyId: String, level: Int, xp: Int)

    @Delete
    suspend fun deleteCompany(company: CompanyEntity)
}

// core/data/database/dao/FinancialDao.kt
@Dao
interface FinancialDao {
    @Query("SELECT * FROM financial_statements WHERE companyId = :companyId ORDER BY year DESC, quarter DESC, month DESC LIMIT 1")
    suspend fun getLatestStatement(companyId: String): FinancialStatementEntity?

    @Query("SELECT * FROM financial_statements WHERE companyId = :companyId AND year = :year")
    fun getYearStatements(companyId: String, year: Int): Flow<List<FinancialStatementEntity>>

    @Insert
    suspend fun insertStatement(statement: FinancialStatementEntity)

    @Query("SELECT SUM(CAST(revenue AS REAL)) FROM financial_statements WHERE companyId = :companyId AND year = :year")
    suspend fun getYearlyRevenue(companyId: String, year: Int): Double?

    @Transaction
    @Query("SELECT * FROM financial_statements WHERE companyId = :companyId ORDER BY year DESC, quarter DESC, month DESC LIMIT 12")
    suspend fun getLast12Months(companyId: String): List<FinancialStatementEntity>
}

// core/data/database/dao/EmployeeDao.kt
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

// core/data/database/dao/GoalDao.kt
@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE isCompleted = 0")
    fun getActiveGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE unlocksAtLevel <= :currentLevel AND isCompleted = 0")
    suspend fun getAvailableGoals(currentLevel: Int): List<GoalEntity>

    @Query("UPDATE goals SET progress = :progress WHERE id = :goalId")
    suspend fun updateProgress(goalId: String, progress: Float)

    @Query("UPDATE goals SET isCompleted = 1, completedAt = :completedAt WHERE id = :goalId")
    suspend fun markCompleted(goalId: String, completedAt: LocalDateTime)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<GoalEntity>)
}

// core/data/database/dao/GameStateDao.kt
@Dao
interface GameStateDao {
    @Query("SELECT * FROM game_state WHERE id = 'main'")
    suspend fun getGameState(): GameStateEntity?

    @Query("SELECT * FROM game_state WHERE id = 'main'")
    fun observeGameState(): Flow<GameStateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGameState(state: GameStateEntity)

    @Query("UPDATE game_state SET isPaused = :isPaused WHERE id = 'main'")
    suspend fun setPaused(isPaused: Boolean)

    @Query("UPDATE game_state SET gameSpeed = :speed WHERE id = 'main'")
    suspend fun setGameSpeed(speed: Int)
}

### Step 4: Create Database Class
```kotlin
// core/data/database/GameDatabase.kt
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
        GameStateEntity::class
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
}

### Step 5: Create Repository Implementation
```kotlin
// core/data/repository/CompanyRepositoryImpl.kt
package com.businessempire.mbatycoon.core.data.repository

import com.businessempire.mbatycoon.core.data.database.dao.CompanyDao
import com.businessempire.mbatycoon.core.data.database.entities.CompanyEntity
import com.businessempire.mbatycoon.core.domain.models.Company
import com.businessempire.mbatycoon.core.domain.repository.CompanyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompanyRepositoryImpl @Inject constructor(
    private val companyDao: CompanyDao
) : CompanyRepository {

    override suspend fun createCompany(company: Company) {
        companyDao.insertCompany(company.toEntity())
    }

    override suspend fun getCompany(id: String): Company? {
        return companyDao.getCompany(id)?.toDomainModel()
    }

    override fun observeCompany(id: String): Flow<Company?> {
        return companyDao.observeCompany(id).map { it?.toDomainModel() }
    }

    override suspend fun updateCashBalance(id: String, newBalance: BigDecimal) {
        companyDao.updateCashBalance(id, newBalance.toString())
    }
}

// Extension functions for mapping
private fun Company.toEntity(): CompanyEntity {
    return CompanyEntity(
        id = id,
        name = name,
        industry = industry.name,
        foundedDate = foundedDate,
        cashBalance = cashBalance.toString(),
        valuation = valuation.toString(),
        creditRating = creditRating.name,
        marketShare = marketShare,
        brandValue = brandValue.toString(),
        level = level,
        experiencePoints = experiencePoints,
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )
}

private fun CompanyEntity.toDomainModel(): Company {
    return Company(
        id = id,
        name = name,
        industry = Industry.valueOf(industry),
        foundedDate = foundedDate,
        cashBalance = BigDecimal.parseString(cashBalance),
        valuation = BigDecimal.parseString(valuation),
        creditRating = CreditRating.valueOf(creditRating),
        marketShare = marketShare,
        brandValue = BigDecimal.parseString(brandValue),
        level = level,
        experiencePoints = experiencePoints
    )
}

### Database Module for DI
```kotlin// core/di/DatabaseModule.kt
package com.businessempire.mbatycoon.core.diimport android.content.Context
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
}

### Initial Data Seeding
```kotlin
// core/data/database/DatabaseInitializer.kt
package com.businessempire.mbatycoon.core.data.database

import com.businessempire.mbatycoon.core.data.database.dao.GoalDao
import com.businessempire.mbatycoon.core.data.database.entities.GoalEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseInitializer @Inject constructor(
    private val goalDao: GoalDao
) {
    suspend fun initializeDatabase() {
        // Seed initial goals
        val initialGoals = listOf(
            GoalEntity(
                id = "first_sale",
                name = "Make Your First Sale",
                description = "Generate your first revenue",
                category = "TUTORIAL",
                requirements = """{"type":"REVENUE","target":1}""",
                rewards = """{"capital":10000,"experience":100}""",
                progress = 0f,
                isCompleted = false,
                unlocksAtLevel = 1,
                completedAt = null
            ),
            // Add more initial goals...
        )
        
        goalDao.insertGoals(initialGoals)
}
}

### Testing Database Operations
```kotlin
// test/CompanyDaoTest.kt
@RunWith(AndroidJUnit4::class)
class CompanyDaoTest {
    private lateinit var database: GameDatabase
    private lateinit var companyDao: CompanyDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, GameDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        companyDao = database.companyDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun testInsertAndRetrieveCompany() = runTest {
        val company = CompanyEntity(
            id = "test_id",
            name = "Test Company",
            // ... other fields
        )
        
        companyDao.insertCompany(company)
        val retrieved = companyDao.getCompany("test_id")
        
        assertEquals(company.name, retrieved?.name)
    }
}
```

### Next Steps:
1. Test all DAO operations
2. Implement migration strategies
3. Add database backup functionality
4. Proceed to GAME_ENGINE.md
4. Proceed to GAME_ENGINE.md