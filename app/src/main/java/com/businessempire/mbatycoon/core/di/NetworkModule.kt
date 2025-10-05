package com.businessempire.mbatycoon.core.di

import com.businessempire.mbatycoon.core.data.database.dao.ApiCacheDao
import com.businessempire.mbatycoon.core.data.network.ApiRepository
import com.businessempire.mbatycoon.core.data.network.services.*
import com.businessempire.mbatycoon.core.data.repository.ApiDataRepositoryImpl
import com.businessempire.mbatycoon.core.domain.models.ApiConfig
import com.businessempire.mbatycoon.core.domain.repository.ApiDataRepository
import com.businessempire.mbatycoon.core.utils.ApiCallHandler
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }

    @Provides
    @Singleton
    fun provideApiConfig(): ApiConfig {
        // In a real app, these would come from BuildConfig or secure storage
        return ApiConfig(
            alphaVantageApiKey = "demo", // Replace with actual API key
            newsApiKey = "demo", // Replace with actual API key
            fredApiKey = "demo", // Replace with actual API key
            exchangeRateApiKey = "demo" // Replace with actual API key
        )
    }

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideRateLimitInterceptor(): Interceptor {
        return Interceptor { chain ->
            // Simple rate limiting - in production, use a more sophisticated approach
            Thread.sleep(100) // 100ms delay between requests
            chain.proceed(chain.request())
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        rateLimitInterceptor: Interceptor,
        apiConfig: ApiConfig
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(rateLimitInterceptor)
            .connectTimeout(apiConfig.requestTimeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(apiConfig.requestTimeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(apiConfig.requestTimeoutSeconds, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://www.alphavantage.co/") // Default base URL
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideAlphaVantageService(retrofit: Retrofit): AlphaVantageService {
        return retrofit.create(AlphaVantageService::class.java)
    }

    @Provides
    @Singleton
    fun provideWorldBankService(okHttpClient: OkHttpClient, gson: Gson): WorldBankService {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.worldbank.org/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
        return retrofit.create(WorldBankService::class.java)
    }

    @Provides
    @Singleton
    fun provideNewsApiService(okHttpClient: OkHttpClient, gson: Gson): NewsApiService {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://newsapi.org/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
        return retrofit.create(NewsApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideFredService(okHttpClient: OkHttpClient, gson: Gson): FredService {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.stlouisfed.org/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
        return retrofit.create(FredService::class.java)
    }

    @Provides
    @Singleton
    fun provideExchangeRateService(okHttpClient: OkHttpClient, gson: Gson): ExchangeRateService {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://v6.exchangerate-api.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
        return retrofit.create(ExchangeRateService::class.java)
    }

    @Provides
    @Singleton
    fun provideApiCallHandler(apiConfig: ApiConfig): ApiCallHandler {
        return ApiCallHandler(apiConfig)
    }

    @Provides
    @Singleton
    fun provideApiRepository(
        alphaVantageService: AlphaVantageService,
        worldBankService: WorldBankService,
        newsApiService: NewsApiService,
        fredService: FredService,
        exchangeRateService: ExchangeRateService,
        apiCacheDao: ApiCacheDao,
        apiConfig: ApiConfig,
        apiCallHandler: ApiCallHandler,
        gson: Gson
    ): ApiRepository {
        return ApiRepository(
            alphaVantageService = alphaVantageService,
            worldBankService = worldBankService,
            newsApiService = newsApiService,
            fredService = fredService,
            exchangeRateService = exchangeRateService,
            apiCacheDao = apiCacheDao,
            apiConfig = apiConfig,
            apiCallHandler = apiCallHandler,
            gson = gson
        )
    }

    @Provides
    @Singleton
    fun provideApiDataRepository(
        apiRepository: ApiRepository,
        apiConfig: ApiConfig
    ): ApiDataRepository {
        return ApiDataRepositoryImpl(apiRepository, apiConfig)
    }
}