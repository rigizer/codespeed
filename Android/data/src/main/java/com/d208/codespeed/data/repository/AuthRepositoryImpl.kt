package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.AuthApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.data.preferences.AuthSharedPreference
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.repository.AuthRepository
import javax.inject.Inject

internal class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val authSharedPreference: AuthSharedPreference
) : AuthRepository{
    override suspend fun getJwtByKakao(accessToken: String): NetworkResult<JWTModel> {
        authSharedPreference.refreshToken = "11"
        return handleApi {
            authApi.getJwtByKakao(accessToken).result.toDomain()
        }
    }

    override suspend fun clearJwtToken() {
        authSharedPreference.clearAuthPreference()
    }
}