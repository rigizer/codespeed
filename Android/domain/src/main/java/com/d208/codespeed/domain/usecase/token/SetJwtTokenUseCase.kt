package com.d208.codespeed.domain.usecase.token

import com.d208.codespeed.domain.model.auth.JWTModel
import com.d208.codespeed.domain.repository.TokenRepository
import javax.inject.Inject

class SetJwtTokenUseCase @Inject constructor(
    private val tokenRepository: TokenRepository
) {
    suspend operator fun invoke(jwtModel: JWTModel) = tokenRepository.setJwtToken(jwtModel)
}