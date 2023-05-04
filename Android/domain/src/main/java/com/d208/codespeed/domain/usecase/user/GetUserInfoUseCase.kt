package com.d208.codespeed.domain.usecase.user

import com.d208.codespeed.domain.repository.UserRepository
import javax.inject.Inject

class GetUserInfoUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke() = userRepository.getUserInfo()
}