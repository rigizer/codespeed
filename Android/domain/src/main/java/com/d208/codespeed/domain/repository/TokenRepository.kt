package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.model.token.JwtResponseModel

interface TokenRepository {
    suspend fun getJwtByKakaoAPI(accessToken: String, fcmToken: String): NetworkResult<JwtResponseModel>
    suspend fun getJwtByGoogleAPI(accessToken: String, fcmToken: String): NetworkResult<JwtResponseModel>
    suspend fun setJwtToken(jwtModel: JWTModel)
    suspend fun getJwtToken(): JWTModel
    suspend fun clearJwtToken()
}