package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.user.UserModel
import java.io.File

interface UserRepository {
    suspend fun getUserInfo(): NetworkResult<UserModel>
    suspend fun chkNickname(nickname: String): NetworkResult<Boolean>
    suspend fun changeUserInfo(nickname: String?, profileImg: File?, isBasicProfile: Boolean): NetworkResult<Boolean>
    suspend fun logout(accessToken: String, refreshToken: String): NetworkResult<Boolean>
    suspend fun deleteAccount(): NetworkResult<Int>
}