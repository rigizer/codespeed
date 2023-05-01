package com.d208.codespeed.data.di

import com.d208.codespeed.data.api.*
import com.d208.codespeed.data.api.AuthApi
import com.d208.codespeed.data.api.InterviewApi
import com.d208.codespeed.data.api.QuestionApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.create
import javax.inject.Named
import javax.inject.Singleton


/**
 * Hilt의 의존성 주입 시기는 컴파일(즉, 컴파일에서 의존성 주입 오류가 나오면 실행이 안된다)
 * API 인터페이스 주입
 * SingletonComponent로 주입을 시작, 앱이 실행될때 바로 주입되는 것
 * */
@InstallIn(SingletonComponent::class)
@Module
internal object ApiModule {
    /**
     * Hilt의 의존성 주입은 2가지로 이루어짐
     * Provides - 객체의 인스턴스 자체를 반환해서 DI 진행
     * binds - 객체의 인터페이스를 반환하여 DI 진행
     * Provides로 모두 통일하여 사용할 수 있지만 Binds로 하면 클래스가 하나 덜 생성됨
     * 정리하자면 객체는 Provides, 인터페이스는 Binds
     * */
    @Provides
    @Singleton
    fun provideAuthApi(
        @Named("NoAuth") retrofit: Retrofit
    ) : AuthApi{
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthApi2(
        @Named("Auth") retrofit: Retrofit
    ) : AuthApi2{
        return retrofit.create(AuthApi2::class.java)
    }

    @Provides
    @Singleton
    fun provideTokenApi(
        @Named("NoAuth") retrofit: Retrofit
    ) : TokenApi{
        return retrofit.create(TokenApi::class.java)
    }

    @Provides
    @Singleton
    fun provideQuestionApi(
        @Named("Auth") retrofit: Retrofit
    ) : QuestionApi{
        return retrofit.create(QuestionApi::class.java)
    }

    @Provides
    @Singleton
    fun provideInterviewApi(
        @Named("NoAuth") retrofit: Retrofit
    ): InterviewApi{
        return retrofit.create(InterviewApi::class.java)
    }

    @Provides
    @Singleton
    fun provideArchiveApi(
        @Named("Auth") retrofit: Retrofit
    ): ArchiveApi {
        return retrofit.create(ArchiveApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUserApi(
        @Named("Auth") retrofit: Retrofit
    ): UserApi{
        return retrofit.create(UserApi::class.java)
    }
}