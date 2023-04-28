package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.auth.JWTModel

interface AuthRepository {
    suspend fun getJwtByKakao(accessToken : String) : NetworkResult<JWTModel>
    suspend fun clearJwtToken()
}