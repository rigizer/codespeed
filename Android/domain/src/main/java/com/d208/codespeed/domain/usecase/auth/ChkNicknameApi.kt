package com.d208.codespeed.domain.usecase.auth

import com.d208.codespeed.domain.repository.AuthRepository
import javax.inject.Inject

class ChkNicknameApi @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        nickname: String
    ) = authRepository.chkNickname(nickname)
}