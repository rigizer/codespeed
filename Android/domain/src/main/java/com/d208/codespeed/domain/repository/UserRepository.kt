package com.d208.codespeed.domain.repository

import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.user.UserModel

interface UserRepository {
    suspend fun getUserInfo(): NetworkResult<UserModel>
}