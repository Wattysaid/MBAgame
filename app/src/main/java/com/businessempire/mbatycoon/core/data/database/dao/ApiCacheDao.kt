package com.businessempire.mbatycoon.core.data.database.dao

import androidx.room.*
import com.businessempire.mbatycoon.core.data.database.entities.ApiCacheEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant

@Dao
interface ApiCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCacheEntry(entry: ApiCacheEntity)

    @Query("SELECT * FROM api_cache WHERE cacheKey = :key")
    suspend fun getCacheEntry(key: String): ApiCacheEntity?

    @Query("DELETE FROM api_cache WHERE cacheKey = :key")
    suspend fun deleteCacheEntry(key: String)

    @Query("DELETE FROM api_cache WHERE expiresAt < :now")
    suspend fun deleteExpiredEntries(now: Instant)

    @Query("DELETE FROM api_cache")
    suspend fun clearAllCache()

    @Query("SELECT COUNT(*) FROM api_cache")
    fun getCacheSize(): Flow<Int>

    @Query("SELECT * FROM api_cache ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentEntries(limit: Int = 50): Flow<List<ApiCacheEntity>>

    @Query("SELECT cacheKey FROM api_cache WHERE expiresAt < :now")
    suspend fun getExpiredKeys(now: Instant): List<String>
}