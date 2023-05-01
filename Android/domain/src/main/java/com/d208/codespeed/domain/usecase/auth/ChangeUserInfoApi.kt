package com.d208.codespeed.domain.usecase.auth

import com.d208.codespeed.domain.repository.AuthRepository
import java.io.File
import javax.inject.Inject

class ChangeUserInfoApi @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        nickname: String?,
        profileImg: File?,
        isBasicProfile: Boolean
    ) = authRepository.changeUserInfo(nickname, profileImg, isBasicProfile)
}