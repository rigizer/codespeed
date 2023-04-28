package com.d208.codespeed.data.di

import com.d208.codespeed.data.repository.AuthRepositoryImpl
import com.d208.codespeed.data.repository.TokenRepositoryImpl
import com.d208.codespeed.domain.repository.AuthRepository
import com.d208.codespeed.domain.repository.TokenRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
internal abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindsAuthRepository(
        authRepository: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindsTokenRepository(
        tokenRepository: TokenRepositoryImpl
    ): TokenRepository
}