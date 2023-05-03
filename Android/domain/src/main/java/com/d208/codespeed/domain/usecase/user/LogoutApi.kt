package com.d208.codespeed.domain.usecase.user

import com.d208.codespeed.domain.repository.UserRepository
import javax.inject.Inject

class LogoutApi @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        accessToken: String,
        refreshToken: String
    ) = userRepository.logout(accessToken, refreshToken)
}