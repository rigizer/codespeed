package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.AuthApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.data.preferences.AuthSharedPreference
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.model.auth.UserInfoModel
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

    override suspend fun getUserInfoByKakao(accessToken: String): NetworkResult<UserInfoModel> {
        return handleApi {
            authApi.getUserInfoByKakao(accessToken).result.toDomain()
        }
    }

    override suspend fun setJwtToken(jwtModel: JWTModel) {
        authSharedPreference.accessToken = jwtModel.accessToken
        authSharedPreference.refreshToken = jwtModel.refreshToken
    }

    override suspend fun getJwtToken(): JWTModel {
        return JWTModel(
            authSharedPreference.accessToken,
            authSharedPreference.refreshToken
        )
    }
}