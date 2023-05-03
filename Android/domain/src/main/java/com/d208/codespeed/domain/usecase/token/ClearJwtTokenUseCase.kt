package com.d208.codespeed.domain.usecase.token

import com.d208.codespeed.domain.repository.TokenRepository
import javax.inject.Inject

class ClearJwtTokenUseCase @Inject constructor(
    private val tokenRepository: TokenRepository
) {
    suspend operator fun invoke() = tokenRepository.clearJwtToken()
}