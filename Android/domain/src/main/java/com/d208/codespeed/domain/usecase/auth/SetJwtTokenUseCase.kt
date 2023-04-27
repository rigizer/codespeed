package com.d208.codespeed.domain.usecase.auth

import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.repository.AuthRepository
import javax.inject.Inject

class SetJwtTokenUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(jwtModel: JWTModel) = authRepository.setJwtToken(jwtModel)
}