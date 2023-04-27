package com.d208.codespeed.domain.usecase.auth

import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.repository.AuthRepository
import javax.inject.Inject

class GetJwtTokenUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): JWTModel = authRepository.getJwtToken()
}