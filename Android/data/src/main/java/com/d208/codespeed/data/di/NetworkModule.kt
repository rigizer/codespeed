package com.d208.codespeed.data.di

import com.d208.codespeed.data.BuildConfig
import com.d208.codespeed.data.api.AuthApi
import com.d208.codespeed.data.remote.interceptor.AuthInterceptor
import com.d208.codespeed.data.preferences.AuthSharedPreference
import com.d208.codespeed.data.remote.interceptor.AuthRefreshInterceptor
import com.d208.codespeed.data.remote.interceptor.BearerInterceptor
import com.d208.codespeed.data.remote.interceptor.TokenMaskingLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    // 로컬 서버, 싸피 서버 URL
    private const val BASE_URL = "https://code-speed.com/api/v1/"           // 배포서버
//    private const val BASE_URL = "https://develop.code-speed.com/api/v1/"   // 개발서버
//    private const val BASE_URL = "http://192.168.100.163:8081/api/v1/"      // 용준로컬
//    private const val BASE_URL = "http://192.168.100.80:8081/api/v1/"       // 재용로컬

    @Provides
    @Singleton
    @Named("NoAuthHttpClient")
    fun provideHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .readTimeout(5, TimeUnit.SECONDS)
            .connectTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .addDebugLogging()
            .build()
    }

    @Provides
    @Singleton
    @Named("AuthHttpClient")
    fun provideAuthHttpClient(
        bearerInterceptor: BearerInterceptor,
        authInterceptor: AuthInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .readTimeout(60, TimeUnit.SECONDS)
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addNetworkInterceptor(authInterceptor)
            .addInterceptor(bearerInterceptor)
            .addDebugLogging()
            .build()
    }

    @Provides
    @Singleton
    @Named("RefreshHttpClient")
    fun provideRefreshHttpClient(
        refreshInterceptor: AuthRefreshInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .readTimeout(5, TimeUnit.SECONDS)
            .connectTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .addNetworkInterceptor(refreshInterceptor)
            .addDebugLogging()
            .build()
    }

    @Provides
    @Singleton
    fun provideBearerInterceptor(
        authApi: AuthApi,
        authSharedPreference: AuthSharedPreference
    ) : BearerInterceptor{
        return BearerInterceptor(authApi, authSharedPreference)
    }

    @Provides
    @Singleton
    fun provideXAccessTokenInterceptor(
        authSharedPreference: AuthSharedPreference
    ) : AuthInterceptor {
        return AuthInterceptor(authSharedPreference)
    }

    @Provides
    @Singleton
    fun provideXRefreshTokenInterceptor(
        authSharedPreference: AuthSharedPreference
    ): AuthRefreshInterceptor {
        return AuthRefreshInterceptor(authSharedPreference)
    }

    @Provides
    @Singleton
    @Named("NoAuth")
    fun provideRetrofit(
        @Named("NoAuthHttpClient") okHttpClient: OkHttpClient
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()


    @Provides
    @Singleton
    @Named("Auth")
    fun provideAuthRetrofit(
        @Named("AuthHttpClient") okHttpClient: OkHttpClient
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()

    @Provides
    @Singleton
    @Named("Refresh")
    fun provideRefreshRetrofit(
        @Named("RefreshHttpClient") okHttpClient: OkHttpClient
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()

    // HTTP 로그는 debug 빌드에서만 출력하고 토큰은 가림
    private fun OkHttpClient.Builder.addDebugLogging(): OkHttpClient.Builder {
        if (BuildConfig.DEBUG) {
            addInterceptor(
                HttpLoggingInterceptor(TokenMaskingLogger()).apply {
                    level = HttpLoggingInterceptor.Level.BODY
                    redactHeader("Authorization")
                }
            )
        }
        return this
    }
}