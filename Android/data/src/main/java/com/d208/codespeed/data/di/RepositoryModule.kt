package com.d208.codespeed.data.di

import com.d208.codespeed.data.repository.ArchiveRepositoryImpl
import com.d208.codespeed.data.repository.AuthRepositoryImpl
import com.d208.codespeed.data.repository.TokenRepositoryImpl
import com.d208.codespeed.data.repository.InterViewRepositoryImpl
import com.d208.codespeed.data.repository.QuestionRepositoryImpl
import com.d208.codespeed.domain.repository.ArchiveRepository
import com.d208.codespeed.domain.repository.AuthRepository
import com.d208.codespeed.domain.repository.TokenRepository
import com.d208.codespeed.domain.repository.InterviewRepository
import com.d208.codespeed.domain.repository.QuestionRepository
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

    @Binds
    @Singleton
    abstract fun bindsQuestionRepository(
        questionRepository: QuestionRepositoryImpl
    ): QuestionRepository

    @Binds
    @Singleton
    abstract fun bindsInterviewRepository(
        interviewRepository: InterViewRepositoryImpl
    ): InterviewRepository

    @Binds
    @Singleton
    abstract fun bindsArchiveRepository(
        archiveRepository: ArchiveRepositoryImpl
    ): ArchiveRepository
}