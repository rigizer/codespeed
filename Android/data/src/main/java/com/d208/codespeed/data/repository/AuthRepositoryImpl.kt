package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.AuthApi
import com.d208.codespeed.data.api.AuthApi2
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.preferences.AuthSharedPreference
import com.d208.codespeed.data.remote.dto.auth.UserInfoRequestDto
import com.d208.codespeed.data.util.getMultipartData
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.repository.AuthRepository
import java.io.File
import javax.inject.Inject

internal class AuthRepositoryImpl @Inject constructor(
    private val authApi2: AuthApi2,
    private val authApi: AuthApi,
    private val authSharedPreference: AuthSharedPreference
) : AuthRepository{
    override suspend fun chkNickname(nickname: String): NetworkResult<Boolean> {
        return handleApi {
            authApi2.chkNickname(nickname).result
        }
    }

    override suspend fun changeUserInfo(
        nickname: String?,
        profileImg: File?,
        isBasicProfile: Boolean
    ): NetworkResult<Boolean> {
        return handleApi {
            authApi2.changeUserInfo(
                getMultipartData("", profileImg),
                userInfo = UserInfoRequestDto(
                    nickname,
                    isBasicProfile
                )
            ).result
        }
    }
}