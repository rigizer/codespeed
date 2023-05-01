package com.d208.codespeed.data.repository

import com.d208.codespeed.data.api.UserApi
import com.d208.codespeed.data.api.handleApi
import com.d208.codespeed.data.mapper.toDomain
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.user.UserModel
import com.d208.codespeed.domain.repository.UserRepository
import javax.inject.Inject

internal class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi
): UserRepository {
    override suspend fun getUserInfo(): NetworkResult<UserModel> {
        return handleApi {
            userApi.getUserInfo().result.toDomain()
        }
    }
}