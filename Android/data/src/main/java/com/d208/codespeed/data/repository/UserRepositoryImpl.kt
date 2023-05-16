package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.UserApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.data.preferences.AuthSharedPreference
import com.d208.codespeed.data.remote.dto.user.LogoutRequestDto
import com.d208.codespeed.data.remote.dto.user.UserInfoRequestDto
import com.d208.codespeed.data.util.getMultipartData
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.user.UserModel
import com.d208.codespeed.domain.repository.UserRepository
import java.io.File
import javax.inject.Inject

internal class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi,
    private val authSharedPreference: AuthSharedPreference
): UserRepository {
    override suspend fun getUserInfo(): NetworkResult<UserModel> {
        return handleApi {
            userApi.getUserInfo().result.toDomain()
        }
    }

    override suspend fun chkNickname(nickname: String): NetworkResult<Boolean> {
        return handleApi {
            userApi.chkNickname(nickname).result
        }
    }

    override suspend fun changeUserInfo(
        nickname: String?,
        profileImg: File?,
        isBasicProfile: Boolean
    ): NetworkResult<Boolean> {
        return handleApi {
            userApi.changeUserInfo(
                getMultipartData("profileImg", profileImg),
                userInfo = UserInfoRequestDto(
                    nickname,
                    isBasicProfile
                )
            ).result
        }
    }

    override suspend fun logout(
        accessToken: String,
        refreshToken: String
    ): NetworkResult<Boolean> {
        return handleApi {
            userApi.logout(
                logoutRequestDto = LogoutRequestDto(accessToken, refreshToken)
            ).result
        }
    }

    override suspend fun deleteAccount(): NetworkResult<Int> {
        return handleApi {
            userApi.deleteAccount().result
        }
    }
}