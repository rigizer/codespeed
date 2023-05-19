package com.d208.codespeed.data.di

import android.content.Context
import com.d208.codespeed.data.preferences.AppInfoSharedPreference
import com.d208.codespeed.data.preferences.AuthSharedPreference
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
internal object PreferenceModule {
    @Provides
    @Singleton
    fun providesAuthSharedPreference(@ApplicationContext context: Context): AuthSharedPreference {
        return AuthSharedPreference(context)
    }

    @Provides
    @Singleton
    fun providesAppInfoSharedPreference(@ApplicationContext context: Context): AppInfoSharedPreference {
        return AppInfoSharedPreference(context)
    }
}