package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.model.auth.UserInfoModel

interface AuthRepository {
    suspend fun getJwtByKakao(accessToken : String) : NetworkResult<JWTModel>
    suspend fun getUserInfoByKakao(accessToken: String): NetworkResult<UserInfoModel>
    suspend fun setJwtToken(jwtModel: JWTModel)
    suspend fun getJwtToken(): JWTModel
}