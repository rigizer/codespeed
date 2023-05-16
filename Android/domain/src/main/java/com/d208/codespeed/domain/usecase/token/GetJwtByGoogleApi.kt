package com.d208.codespeed.domain.usecase.token

import com.d208.codespeed.domain.repository.TokenRepository
import javax.inject.Inject

class GetJwtByGoogleApi @Inject constructor(
    private val tokenRepository: TokenRepository
) {
    suspend operator fun invoke(
        accessToken: String,
        fcmToken: String
    ) = tokenRepository.getJwtByGoogleAPI(accessToken, fcmToken)
}