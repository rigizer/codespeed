package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.AuthApi
import com.d208.codespeed.data.preferences.AuthSharedPreference
import com.d208.codespeed.domain.repository.AuthRepository
import javax.inject.Inject

internal class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val authSharedPreference: AuthSharedPreference
) : AuthRepository{
}