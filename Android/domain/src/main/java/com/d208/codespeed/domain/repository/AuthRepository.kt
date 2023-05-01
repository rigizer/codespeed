package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import java.io.File

interface AuthRepository {
    suspend fun chkNickname(nickname: String): NetworkResult<Boolean>
    suspend fun changeUserInfo(nickname: String?, profileImg: File?, isBasicProfile: Boolean): NetworkResult<Boolean>
}