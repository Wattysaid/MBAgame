package com.businessempire.mbatycoon.core.di

import android.content.Context
import androidx.room.Room
import com.businessempire.mbatycoon.core.data.database.GameDatabase
import com.businessempire.mbatycoon.core.data.database.dao.ApiCacheDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGameDatabase(
        @ApplicationContext context: Context
    ): GameDatabase {
        return Room.databaseBuilder(
            context,
            GameDatabase::class.java,
            "game_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideApiCacheDao(database: GameDatabase): ApiCacheDao {
        return database.apiCacheDao()
    }
}