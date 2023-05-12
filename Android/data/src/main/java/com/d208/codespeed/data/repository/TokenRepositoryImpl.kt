package com.d208.codespeed.data.repository

import android.util.Log
import com.d208.codespeed.data.api.TokenApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.data.preferences.AuthSharedPreference
import com.d208.codespeed.data.remote.dto.token.JwtRequestDto
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.model.token.JwtResponseModel
import com.d208.codespeed.domain.repository.TokenRepository
import javax.inject.Inject

internal class TokenRepositoryImpl @Inject constructor(
    private val tokenApi: TokenApi,
    private val authSharedPreference: AuthSharedPreference
) : TokenRepository{
    override suspend fun getJwtByKakaoAPI(accessToken: String, fcmToken: String): NetworkResult<JwtResponseModel> {
        Log.d("TAG", "getJwtByKakaoAPI: ${accessToken}")
        return handleApi {
            tokenApi.getJwtByKakaoAPI(
                jwtRequestDto = JwtRequestDto(accessToken, fcmToken)
            ).result.toDomain()
        }
    }

    override suspend fun getJwtByGoogleAPI(
        accessToken: String,
        fcmToken: String
    ): NetworkResult<JwtResponseModel> {
        return handleApi {
            tokenApi.getJwtByGoogleAPI(
                jwtRequestDto = JwtRequestDto(accessToken, fcmToken)
            ).result.toDomain()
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

    override suspend fun clearJwtToken() {
        authSharedPreference.clearAuthPreference()
    }
}